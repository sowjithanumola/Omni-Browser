package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiAssistantRepository
import com.example.ai.AiResponseState
import com.example.data.AppThemeMode
import com.example.data.BookmarkEntity
import com.example.data.BrowserMode
import com.example.data.BrowserPreferences
import com.example.data.BrowserRepository
import com.example.data.ClosedTabEntity
import com.example.data.DownloadEntity
import com.example.data.DownloadHelper
import com.example.data.DownloadStatus
import com.example.data.HistoryEntity
import com.example.data.PreferencesRepository
import com.example.data.ResearchNoteEntity
import com.example.data.SavedCredentialEntity
import com.example.data.SearchEngine
import com.example.data.SecureCredentialStore
import com.example.data.ShortcutEntity
import com.example.engine.TabEngineConfig
import com.example.engine.WebViewCallbacks
import com.example.engine.WebViewEngineController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class BrowserViewModel(
    application: Application,
    private val repository: BrowserRepository,
    private val prefsRepository: PreferencesRepository,
    private val aiRepository: AiAssistantRepository
) : AndroidViewModel(application) {

    val preferences: StateFlow<BrowserPreferences> = prefsRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BrowserPreferences()
    )

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recentHistory: StateFlow<List<HistoryEntity>> = repository.recentHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val frequentSites: StateFlow<List<HistoryEntity>> = repository.frequentSites.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val shortcuts: StateFlow<List<ShortcutEntity>> = repository.shortcuts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val downloads: StateFlow<List<DownloadEntity>> = repository.downloads.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val closedTabs: StateFlow<List<ClosedTabEntity>> = repository.closedTabs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val credentials: StateFlow<List<SavedCredentialEntity>> = repository.credentials.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val researchNotes: StateFlow<List<ResearchNoteEntity>> = repository.researchNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val initialTab = TabItem(
        url = "omni://home",
        title = "New tab",
        modeId = BrowserMode.EDGE.id
    )

    private val _uiState = MutableStateFlow(
        BrowserUiState(
            tabs = listOf(initialTab),
            tabGroups = listOf(
                TabGroup(name = "Research", colorHex = 0xFF0EA5E9),
                TabGroup(name = "Reading", colorHex = 0xFF14B8A6)
            ),
            activeTabId = initialTab.id,
            splitState = SplitWorkspaceState(primaryTabId = initialTab.id)
        )
    )
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private val _aiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiState: StateFlow<AiResponseState> = _aiState.asStateFlow()

    private var aiJob: Job? = null

    val engineController: WebViewEngineController = WebViewEngineController(
        context = application.applicationContext,
        callbacks = WebViewCallbacks(
            onPageStarted = { tabId, url ->
                updateTab(tabId) {
                    it.copy(url = url, isLoading = true, progress = 10, loadError = null)
                }
            },
            onPageFinished = { tabId, url, title, canGoBack, canGoForward ->
                val tab = _uiState.value.tabs.firstOrNull { it.id == tabId }
                updateTab(tabId) {
                    it.copy(
                        url = url,
                        title = title.ifBlank { WebViewEngineController.extractDisplayHost(url) },
                        isLoading = false,
                        progress = 100,
                        canGoBack = canGoBack,
                        canGoForward = canGoForward,
                        loadError = null
                    )
                }
                if (tab != null && !tab.isPrivate) {
                    viewModelScope.launch(Dispatchers.IO) {
                        repository.recordHistory(
                            title = title.ifBlank { WebViewEngineController.extractDisplayHost(url) },
                            url = url,
                            modeId = tab.modeId
                        )
                    }
                }
                engineController.captureTabPreview(tabId)?.let { preview ->
                    _uiState.update { it.copy(tabPreviews = it.tabPreviews + (tabId to preview)) }
                }
            },
            onTitleChanged = { tabId, title ->
                updateTab(tabId) { it.copy(title = title) }
            },
            onIconReceived = { tabId, icon ->
                val tabUrl = _uiState.value.tabs.firstOrNull { it.id == tabId }?.url.orEmpty()
                val host = WebViewEngineController.extractDisplayHost(tabUrl)
                _uiState.update { state ->
                    state.copy(
                        faviconsByTab = state.faviconsByTab + (tabId to icon),
                        faviconsByHost = if (host.isNotBlank() && host != "Start Page") {
                            state.faviconsByHost + (host to icon)
                        } else {
                            state.faviconsByHost
                        }
                    )
                }
            },
            onProgressChanged = { tabId, progress ->
                updateTab(tabId) { it.copy(progress = progress, isLoading = progress in 1..99) }
            },
            onTrackerBlocked = { tabId ->
                updateTab(tabId) { it.copy(blockedTrackers = it.blockedTrackers + 1) }
            },
            onDownloadRequested = { _, url, userAgent, contentDisposition, mimeType, contentLength ->
                val inferredMime = DownloadHelper.inferMimeType(url, mimeType)
                val fileName = DownloadHelper.inferFileName(url, contentDisposition, inferredMime)
                val risky = DownloadHelper.isPotentiallyRiskyFile(fileName)
                _uiState.update {
                    it.copy(
                        pendingDownload = PendingDownloadPrompt(
                            url = url,
                            fileName = fileName,
                            mimeType = inferredMime,
                            userAgent = userAgent,
                            contentLength = contentLength,
                            isRisky = risky
                        )
                    )
                }
            },
            onSslErrorPrompt = { tabId, host, onProceed, onCancel ->
                _uiState.update {
                    it.copy(sslPrompt = SslPromptState(tabId, host, onProceed, onCancel))
                }
            },
            onPermissionPrompt = { tabId, origin, resources, onGrant, onDeny ->
                _uiState.update {
                    it.copy(permissionPrompt = PermissionPromptState(tabId, origin, resources, onGrant, onDeny))
                }
            },
            onPageLoadError = { tabId, description ->
                updateTab(tabId) { it.copy(isLoading = false, loadError = description) }
            },
            onOpenNewTabRequest = { url ->
                createNewTab(url = url, isPrivate = _uiState.value.focusedTab?.isPrivate ?: false)
            },
            onHttpsBlocked = { _, upgradedUrl ->
                showStatus("Upgraded request to HTTPS: ${WebViewEngineController.extractDisplayHost(upgradedUrl)}")
            }
        )
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureDefaultShortcuts()
        }
        viewModelScope.launch {
            preferences.collect { prefs ->
                _uiState.update { current ->
                    current.copy(sidebarVisible = prefs.useVerticalTabs)
                }
                engineController.updateAllConfigs { tabId ->
                    val tab = _uiState.value.tabs.firstOrNull { it.id == tabId } ?: return@updateAllConfigs null
                    buildEngineConfig(tab, prefs)
                }
            }
        }
        startDownloadPolling()
    }

    fun buildEngineConfig(tab: TabItem, prefs: BrowserPreferences = preferences.value): TabEngineConfig {
        return TabEngineConfig(
            isPrivate = tab.isPrivate,
            trackingProtection = tab.isPrivate || prefs.trackingProtectionEnabled,
            blockThirdPartyCookies = tab.isPrivate || prefs.blockThirdPartyCookies,
            httpsOnly = prefs.httpsOnlyEnabled,
            javaScriptEnabled = prefs.javaScriptEnabled,
            desktopUserAgent = prefs.desktopUserAgent
        )
    }

    private fun startDownloadPolling() {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val active = repository.getActiveDownloads()
                if (active.isNotEmpty()) {
                    val ctx = getApplication<Application>()
                    active.forEach { entry ->
                        val snap = DownloadHelper.queryStatus(ctx, entry.downloadManagerId)
                        if (snap != null) {
                            repository.updateDownload(
                                entry.copy(
                                    status = snap.status.name,
                                    downloadedBytes = snap.downloadedBytes,
                                    totalBytes = snap.totalBytes,
                                    localUri = snap.localUri ?: entry.localUri
                                )
                            )
                        }
                    }
                }
                delay(1500L)
            }
        }
    }

    private fun updateTab(tabId: String, transform: (TabItem) -> TabItem) {
        _uiState.update { state ->
            state.copy(tabs = state.tabs.map { if (it.id == tabId) transform(it) else it })
        }
    }

    private fun syncSuspendedTabs() {
        val state = _uiState.value
        val activeIds = buildSet {
            add(state.activeTabId)
            if (state.splitState.enabled) {
                if (state.splitState.primaryTabId.isNotBlank()) add(state.splitState.primaryTabId)
                if (state.splitState.secondaryTabId.isNotBlank()) add(state.splitState.secondaryTabId)
            }
            if (state.floatingState.enabled && state.floatingState.tabId.isNotBlank()) {
                add(state.floatingState.tabId)
            }
        }
        engineController.suspendInactiveTabs(activeIds)
        _uiState.update { current ->
            current.copy(
                tabs = current.tabs.map { tab ->
                    tab.copy(isSuspended = engineController.isSuspended(tab.id))
                }
            )
        }
    }

    fun showStatus(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun navigateTo(destination: DrawerDestination) {
        _uiState.update { it.copy(destination = destination) }
    }

    fun toggleSidebar() {
        val next = !_uiState.value.sidebarVisible
        _uiState.update { it.copy(sidebarVisible = next) }
        viewModelScope.launch { prefsRepository.setUseVerticalTabs(next) }
    }

    fun toggleTabOverview() {
        val opening = !_uiState.value.tabOverviewVisible
        if (opening) {
            val captured = _uiState.value.tabs.mapNotNull { tab ->
                if (tab.isHome) null
                else engineController.captureTabPreview(tab.id)?.let { tab.id to it }
            }.toMap()
            _uiState.update {
                it.copy(
                    tabOverviewVisible = true,
                    bookmarksFlyoutVisible = false,
                    downloadsFlyoutVisible = false,
                    tabPreviews = it.tabPreviews + captured
                )
            }
        } else {
            _uiState.update { it.copy(tabOverviewVisible = false) }
        }
    }

    fun toggleBookmarksFlyout() {
        _uiState.update {
            it.copy(
                bookmarksFlyoutVisible = !it.bookmarksFlyoutVisible,
                downloadsFlyoutVisible = false,
                tabOverviewVisible = false
            )
        }
    }

    fun toggleDownloadsFlyout() {
        _uiState.update {
            it.copy(
                downloadsFlyoutVisible = !it.downloadsFlyoutVisible,
                bookmarksFlyoutVisible = false,
                tabOverviewVisible = false
            )
        }
    }

    fun closeAllFlyouts() {
        _uiState.update {
            it.copy(
                bookmarksFlyoutVisible = false,
                downloadsFlyoutVisible = false,
                tabOverviewVisible = false
            )
        }
    }

    fun toggleAiPanel() {
        _uiState.update { it.copy(aiPanelVisible = !it.aiPanelVisible) }
    }

    fun toggleFindInPage() {
        _uiState.update {
            val next = !it.findInPageVisible
            if (!next) {
                it.focusedTab?.let { tab -> engineController.clearFind(tab.id) }
            }
            it.copy(findInPageVisible = next, findInPageQuery = if (next) it.findInPageQuery else "")
        }
    }

    fun updateFindQuery(query: String) {
        _uiState.update { it.copy(findInPageQuery = query) }
        _uiState.value.focusedTab?.let { engineController.findInPage(it.id, query) }
    }

    fun findNext(forward: Boolean) {
        _uiState.value.focusedTab?.let { engineController.findNext(it.id, forward) }
    }

    fun switchBrowserMode(mode: BrowserMode) {
        viewModelScope.launch {
            prefsRepository.applyMode(mode)
            val focused = _uiState.value.focusedTab
            if (focused != null) {
                updateTab(focused.id) {
                    it.copy(
                        modeId = mode.id,
                        isPrivate = if (mode.defaultPrivate) true else it.isPrivate
                    )
                }
            }
            showStatus("Switched to ${mode.displayName} mode (Android System WebView)")
        }
    }

    fun createNewTab(
        url: String = "omni://home",
        isPrivate: Boolean = preferences.value.activeMode.defaultPrivate,
        groupId: String? = null,
        openInSplitSecondary: Boolean = false
    ): TabItem {
        val mode = preferences.value.activeMode
        val normalizedUrl = if (url == "omni://home") {
            "omni://home"
        } else {
            WebViewEngineController.normalizeInputToUrl(url, preferences.value.searchEngine)
        }
        val tab = TabItem(
            url = normalizedUrl,
            title = if (normalizedUrl == "omni://home") {
                if (isPrivate) "Private Start Page" else "Start Page"
            } else {
                WebViewEngineController.extractDisplayHost(normalizedUrl)
            },
            modeId = mode.id,
            isPrivate = isPrivate,
            groupId = groupId
        )
        _uiState.update { state ->
            val updatedTabs = state.tabs + tab
            if (openInSplitSecondary) {
                state.copy(
                    tabs = updatedTabs,
                    destination = DrawerDestination.BROWSER,
                    splitState = state.splitState.copy(
                        enabled = true,
                        primaryTabId = state.splitState.primaryTabId.ifBlank { state.activeTabId },
                        secondaryTabId = tab.id,
                        activePanel = PanelSlot.SECONDARY
                    )
                )
            } else {
                state.copy(
                    tabs = updatedTabs,
                    activeTabId = tab.id,
                    destination = DrawerDestination.BROWSER,
                    splitState = state.splitState.copy(
                        primaryTabId = if (!state.splitState.enabled || state.splitState.activePanel == PanelSlot.PRIMARY) {
                            tab.id
                        } else {
                            state.splitState.primaryTabId
                        },
                        secondaryTabId = if (state.splitState.enabled && state.splitState.activePanel == PanelSlot.SECONDARY) {
                            tab.id
                        } else {
                            state.splitState.secondaryTabId
                        }
                    )
                )
            }
        }
        syncSuspendedTabs()
        return tab
    }

    fun selectTab(tabId: String) {
        _uiState.update { state ->
            if (state.splitState.enabled) {
                val updatedSplit = if (state.splitState.activePanel == PanelSlot.SECONDARY) {
                    state.splitState.copy(secondaryTabId = tabId)
                } else {
                    state.splitState.copy(primaryTabId = tabId)
                }
                state.copy(
                    activeTabId = tabId,
                    destination = DrawerDestination.BROWSER,
                    splitState = updatedSplit
                )
            } else {
                state.copy(
                    activeTabId = tabId,
                    destination = DrawerDestination.BROWSER,
                    splitState = state.splitState.copy(primaryTabId = tabId)
                )
            }
        }
        updateTab(tabId) { it.copy(lastActiveAt = System.currentTimeMillis(), isSuspended = false) }
        syncSuspendedTabs()
    }

    fun closeTab(tabId: String) {
        val state = _uiState.value
        val target = state.tabs.firstOrNull { it.id == tabId } ?: return
        if (!target.isPrivate && !target.isHome) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.recordClosedTab(target.title, target.url, target.modeId)
            }
        }
        engineController.destroyTab(tabId, clearPrivateState = target.isPrivate)
        val remaining = state.tabs.filterNot { it.id == tabId }
        if (remaining.isEmpty()) {
            val replacement = TabItem(
                url = "omni://home",
                title = "Start Page",
                modeId = preferences.value.activeMode.id,
                isPrivate = preferences.value.activeMode.defaultPrivate
            )
            _uiState.update {
                it.copy(
                    tabs = listOf(replacement),
                    activeTabId = replacement.id,
                    splitState = SplitWorkspaceState(primaryTabId = replacement.id),
                    floatingState = FloatingWindowState()
                )
            }
        } else {
            val nextActive = if (state.activeTabId == tabId) remaining.last().id else state.activeTabId
            val nextPrimary = if (state.splitState.primaryTabId == tabId) nextActive else state.splitState.primaryTabId
            val nextSecondary = if (state.splitState.secondaryTabId == tabId) "" else state.splitState.secondaryTabId
            val splitStillOn = state.splitState.enabled && nextSecondary.isNotBlank() && nextSecondary != nextPrimary
            val floatStillOn = state.floatingState.enabled && state.floatingState.tabId != tabId
            _uiState.update {
                it.copy(
                    tabs = remaining,
                    activeTabId = nextActive,
                    splitState = it.splitState.copy(
                        enabled = splitStillOn,
                        primaryTabId = nextPrimary,
                        secondaryTabId = nextSecondary,
                        activePanel = if (!splitStillOn) PanelSlot.PRIMARY else it.splitState.activePanel
                    ),
                    floatingState = if (floatStillOn) it.floatingState else FloatingWindowState()
                )
            }
        }
        syncSuspendedTabs()
    }

    fun duplicateTab(tabId: String) {
        val source = _uiState.value.tabs.firstOrNull { it.id == tabId } ?: return
        createNewTab(url = source.url, isPrivate = source.isPrivate, groupId = source.groupId)
    }

    fun togglePinTab(tabId: String) {
        updateTab(tabId) { it.copy(isPinned = !it.isPinned) }
    }

    fun assignTabToGroup(tabId: String, groupId: String?) {
        updateTab(tabId) { it.copy(groupId = groupId) }
    }

    fun createTabGroup(name: String, colorHex: Long) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        _uiState.update {
            it.copy(tabGroups = it.tabGroups + TabGroup(name = clean, colorHex = colorHex))
        }
    }

    fun toggleGroupCollapsed(groupId: String) {
        _uiState.update { state ->
            state.copy(
                tabGroups = state.tabGroups.map {
                    if (it.id == groupId) it.copy(isCollapsed = !it.isCollapsed) else it
                }
            )
        }
    }

    fun moveTab(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val list = state.tabs.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) {
                return@update state
            }
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            state.copy(tabs = list)
        }
    }

    fun updateTabSearchQuery(query: String) {
        _uiState.update { it.copy(tabSearchQuery = query) }
    }

    fun reopenClosedTab(closed: ClosedTabEntity) {
        createNewTab(url = closed.url, isPrivate = false)
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeClosedTab(closed.id)
        }
    }

    fun loadUrlInPanel(panel: PanelSlot, rawInput: String) {
        val targetTab = when (panel) {
            PanelSlot.PRIMARY -> _uiState.value.primaryTab
            PanelSlot.SECONDARY -> _uiState.value.secondaryTab
        } ?: _uiState.value.activeTab ?: return
        loadUrlInTab(targetTab.id, rawInput)
    }

    fun loadUrlInTab(tabId: String, rawInput: String) {
        val normalized = WebViewEngineController.normalizeInputToUrl(rawInput, preferences.value.searchEngine)
        if (normalized == "omni://home") {
            updateTab(tabId) {
                it.copy(url = "omni://home", title = if (it.isPrivate) "Private Start Page" else "Start Page", isLoading = false, loadError = null)
            }
            return
        }
        val finalUrl = if (preferences.value.httpsOnlyEnabled && normalized.startsWith("http://", ignoreCase = true)) {
            "https://" + normalized.removePrefix("http://")
        } else {
            normalized
        }
        updateTab(tabId) {
            it.copy(url = finalUrl, title = WebViewEngineController.extractDisplayHost(finalUrl), isLoading = true, loadError = null)
        }
        _uiState.update { it.copy(destination = DrawerDestination.BROWSER) }
        engineController.loadUrl(tabId, finalUrl)
    }

    fun goBack(tabId: String) = engineController.goBack(tabId)
    fun goForward(tabId: String) = engineController.goForward(tabId)
    fun reload(tabId: String) = engineController.reload(tabId)
    fun stopLoading(tabId: String) = engineController.stopLoading(tabId)

    fun toggleSplitScreen() {
        val state = _uiState.value
        if (state.splitState.enabled) {
            _uiState.update {
                it.copy(
                    splitState = it.splitState.copy(enabled = false, activePanel = PanelSlot.PRIMARY)
                )
            }
        } else {
            val primaryId = state.activeTabId.ifBlank { state.tabs.firstOrNull()?.id.orEmpty() }
            val other = state.tabs.firstOrNull { it.id != primaryId }
            val secondaryId = other?.id ?: run {
                val created = TabItem(
                    url = "omni://home",
                    title = "Split Start Page",
                    modeId = preferences.value.activeMode.id,
                    isPrivate = preferences.value.activeMode.defaultPrivate
                )
                _uiState.update { it.copy(tabs = it.tabs + created) }
                created.id
            }
            _uiState.update {
                it.copy(
                    destination = DrawerDestination.BROWSER,
                    splitState = it.splitState.copy(
                        enabled = true,
                        primaryTabId = primaryId,
                        secondaryTabId = secondaryId,
                        activePanel = PanelSlot.PRIMARY
                    )
                )
            }
        }
        syncSuspendedTabs()
    }

    fun openTabInSplit(tabId: String) {
        val state = _uiState.value
        val primaryId = if (state.activeTabId == tabId) {
            state.tabs.firstOrNull { it.id != tabId }?.id ?: tabId
        } else {
            state.activeTabId
        }
        _uiState.update {
            it.copy(
                destination = DrawerDestination.BROWSER,
                splitState = it.splitState.copy(
                    enabled = true,
                    primaryTabId = primaryId,
                    secondaryTabId = tabId,
                    activePanel = PanelSlot.SECONDARY
                )
            )
        }
        syncSuspendedTabs()
    }

    fun setActivePanel(panel: PanelSlot) {
        _uiState.update { state ->
            val focusedId = if (panel == PanelSlot.SECONDARY && state.splitState.secondaryTabId.isNotBlank()) {
                state.splitState.secondaryTabId
            } else {
                state.splitState.primaryTabId
            }
            state.copy(
                activeTabId = focusedId,
                splitState = state.splitState.copy(activePanel = panel)
            )
        }
    }

    fun updateSplitRatio(ratio: Float) {
        _uiState.update {
            it.copy(splitState = it.splitState.copy(splitRatio = ratio.coerceIn(0.28f, 0.72f)))
        }
    }

    fun toggleSplitOrientation() {
        _uiState.update {
            it.copy(splitState = it.splitState.copy(stackVertically = !it.splitState.stackVertically))
        }
    }

    fun swapSplitPanels() {
        _uiState.update {
            it.copy(
                splitState = it.splitState.copy(
                    primaryTabId = it.splitState.secondaryTabId,
                    secondaryTabId = it.splitState.primaryTabId
                )
            )
        }
    }

    fun toggleFloatingWindow() {
        val state = _uiState.value
        if (state.floatingState.enabled) {
            _uiState.update { it.copy(floatingState = FloatingWindowState()) }
        } else {
            val targetId = state.tabs.firstOrNull { it.id != state.activeTabId }?.id
                ?: createNewTab(url = "omni://home").id
            _uiState.update {
                it.copy(floatingState = FloatingWindowState(enabled = true, tabId = targetId))
            }
        }
        syncSuspendedTabs()
    }

    fun promoteFloatingTabToMain() {
        val floatingId = _uiState.value.floatingState.tabId
        if (floatingId.isNotBlank()) {
            _uiState.update { it.copy(floatingState = FloatingWindowState()) }
            selectTab(floatingId)
        }
    }

    fun toggleBookmarkForFocusedTab() {
        val tab = _uiState.value.focusedTab ?: return
        if (tab.isHome) {
            showStatus("Open a website before adding a bookmark.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val added = repository.toggleBookmark(tab.title, tab.url, tab.modeId)
            showStatus(if (added) "Bookmark saved" else "Bookmark removed")
        }
    }

    fun addManualBookmark(title: String, url: String, folder: String) {
        val normalized = WebViewEngineController.normalizeInputToUrl(url, preferences.value.searchEngine)
        viewModelScope.launch(Dispatchers.IO) {
            repository.addBookmark(title, normalized, folder.ifBlank { "General" }, preferences.value.activeMode.id)
            showStatus("Bookmark added")
        }
    }

    fun deleteBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch(Dispatchers.IO) { repository.deleteBookmark(bookmark) }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch(Dispatchers.IO) { repository.deleteHistoryItem(id) }
    }

    fun addShortcut(title: String, url: String, colorHex: Long) {
        if (title.isBlank() || url.isBlank()) return
        val normalized = WebViewEngineController.normalizeInputToUrl(url, preferences.value.searchEngine)
        viewModelScope.launch(Dispatchers.IO) {
            repository.addShortcut(title, normalized, colorHex)
            showStatus("Shortcut added")
        }
    }

    fun deleteShortcut(id: Long) {
        viewModelScope.launch(Dispatchers.IO) { repository.deleteShortcut(id) }
    }

    fun confirmPendingDownload() {
        val prompt = _uiState.value.pendingDownload ?: return
        _uiState.update { it.copy(pendingDownload = null) }
        enqueueDownload(prompt.url, prompt.fileName, prompt.mimeType, prompt.userAgent)
    }

    fun dismissPendingDownload() {
        _uiState.update { it.copy(pendingDownload = null) }
    }

    fun startManualDownload(rawUrl: String) {
        val normalized = rawUrl.trim()
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            showStatus("Enter a valid HTTP or HTTPS download URL.")
            return
        }
        val mime = DownloadHelper.inferMimeType(normalized, null)
        val fileName = DownloadHelper.inferFileName(normalized, null, mime)
        enqueueDownload(normalized, fileName, mime, null)
    }

    private fun enqueueDownload(url: String, fileName: String, mimeType: String, userAgent: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val dmId = DownloadHelper.enqueueDownload(
                    context = getApplication(),
                    url = url,
                    fileName = fileName,
                    mimeType = mimeType,
                    userAgent = userAgent
                )
                repository.insertDownload(
                    DownloadEntity(
                        downloadManagerId = dmId,
                        fileName = fileName,
                        url = url,
                        mimeType = mimeType,
                        status = DownloadStatus.QUEUED.name
                    )
                )
                showStatus("Download started: $fileName")
            } catch (e: Exception) {
                Log.e("BrowserViewModel", "Failed to enqueue download", e)
                showStatus("Could not start download: ${e.localizedMessage ?: "unknown error"}")
            }
        }
    }

    fun cancelDownload(entry: DownloadEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            DownloadHelper.cancelDownload(getApplication(), entry.downloadManagerId)
            repository.updateDownload(entry.copy(status = DownloadStatus.CANCELLED.name))
        }
    }

    fun deleteDownload(entry: DownloadEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (entry.downloadManagerId > 0L) {
                DownloadHelper.cancelDownload(getApplication(), entry.downloadManagerId)
            }
            repository.deleteDownload(entry.id)
        }
    }

    fun openDownload(entry: DownloadEntity) {
        val uri = entry.localUri
        if (uri.isNullOrBlank()) {
            showStatus("File path is not ready yet.")
            return
        }
        val opened = DownloadHelper.openDownloadedFile(getApplication(), uri, entry.mimeType)
        if (!opened) {
            showStatus("No app found to open ${entry.fileName}")
        }
    }

    fun saveCredential(domain: String, username: String, passwordPlain: String) {
        if (domain.isBlank() || username.isBlank() || passwordPlain.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val encrypted = SecureCredentialStore.encrypt(passwordPlain)
                repository.saveCredential(
                    SavedCredentialEntity(
                        domain = domain.trim(),
                        username = username.trim(),
                        encryptedPasswordBase64 = encrypted.cipherTextBase64,
                        ivBase64 = encrypted.ivBase64
                    )
                )
                showStatus("Credential encrypted and saved")
            } catch (e: Exception) {
                Log.e("BrowserViewModel", "Keystore encryption failed", e)
                showStatus("Encryption unavailable on this device")
            }
        }
    }

    fun decryptCredentialPassword(entity: SavedCredentialEntity): String? {
        return try {
            SecureCredentialStore.decrypt(entity.encryptedPasswordBase64, entity.ivBase64)
        } catch (e: Exception) {
            Log.e("BrowserViewModel", "Keystore decryption failed", e)
            null
        }
    }

    fun deleteCredential(id: Long) {
        viewModelScope.launch(Dispatchers.IO) { repository.deleteCredential(id) }
    }

    fun clearBrowsingData(
        clearHistory: Boolean,
        clearCookies: Boolean,
        clearCache: Boolean,
        clearFormData: Boolean,
        clearClosedTabs: Boolean,
        clearNotes: Boolean
    ) {
        engineController.clearAllBrowsingCacheAndCookies(clearCookies, clearCache, clearFormData)
        viewModelScope.launch(Dispatchers.IO) {
            if (clearHistory) repository.clearHistory()
            if (clearClosedTabs) repository.clearClosedTabs()
            if (clearNotes) repository.clearResearchNotes()
            showStatus("Selected browsing data cleared")
        }
    }

    fun dismissSslPrompt(proceed: Boolean) {
        val prompt = _uiState.value.sslPrompt ?: return
        _uiState.update { it.copy(sslPrompt = null) }
        if (proceed) prompt.onProceed() else prompt.onCancel()
    }

    fun dismissPermissionPrompt(grant: Boolean) {
        val prompt = _uiState.value.permissionPrompt ?: return
        _uiState.update { it.copy(permissionPrompt = null) }
        if (grant) prompt.onGrant() else prompt.onDeny()
    }

    // Preferences setters
    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    fun setSearchEngine(engine: SearchEngine) = viewModelScope.launch { prefsRepository.setSearchEngine(engine) }
    fun setCompactMode(enabled: Boolean) = viewModelScope.launch { prefsRepository.setCompactMode(enabled) }
    fun setUseVerticalTabs(enabled: Boolean) = viewModelScope.launch { prefsRepository.setUseVerticalTabs(enabled) }
    fun setTrackingProtection(enabled: Boolean) = viewModelScope.launch { prefsRepository.setTrackingProtection(enabled) }
    fun setBlockThirdPartyCookies(blocked: Boolean) = viewModelScope.launch { prefsRepository.setBlockThirdPartyCookies(blocked) }
    fun setHttpsOnly(enabled: Boolean) = viewModelScope.launch { prefsRepository.setHttpsOnly(enabled) }
    fun setJavaScriptEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepository.setJavaScriptEnabled(enabled) }
    fun setDesktopUserAgent(enabled: Boolean) = viewModelScope.launch { prefsRepository.setDesktopUserAgent(enabled) }
    fun setMaxActiveWebViews(limit: Int) = viewModelScope.launch { prefsRepository.setMaxActiveWebViews(limit) }
    fun setAiAssistantEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepository.setAiAssistantEnabled(enabled)
        if (!enabled) _uiState.update { it.copy(aiPanelVisible = false) }
    }

    // Optional AI Assistant actions
    fun runAiTask(
        taskLabel: String,
        instruction: String,
        useSelectionOnly: Boolean = false
    ) {
        val tab = _uiState.value.focusedTab
        if (tab == null || tab.isHome) {
            launchAiPrompt(taskLabel, instruction)
            return
        }
        engineController.extractPageText(tab.id) { title, url, text, selection ->
            val contextBlock = if (useSelectionOnly && selection.isNotBlank()) {
                "Selected text from $title ($url):\n$selection"
            } else if (text.isNotBlank()) {
                "Page title: $title\nURL: $url\nPage excerpt:\n$text"
            } else {
                "Page title: ${tab.title}\nURL: ${tab.url}\n(No readable page text was extracted.)"
            }
            launchAiPrompt(taskLabel, "$instruction\n\n$contextBlock")
        }
    }

    fun launchAiPrompt(taskLabel: String, prompt: String) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            aiRepository.streamPrompt(prompt, taskLabel).collect { state ->
                _aiState.value = state
            }
        }
    }

    fun saveAiResultAsNote(category: String) {
        val state = _aiState.value
        val (content, label) = when (state) {
            is AiResponseState.Success -> state.text to state.taskLabel
            is AiResponseState.Streaming -> state.text to state.taskLabel
            else -> return
        }
        val tab = _uiState.value.focusedTab
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveResearchNote(
                ResearchNoteEntity(
                    title = tab?.title?.ifBlank { label } ?: label,
                    sourceUrl = tab?.url.orEmpty(),
                    content = content,
                    category = category
                )
            )
            showStatus("Saved to Research Notes")
        }
    }

    fun deleteResearchNote(id: Long) {
        viewModelScope.launch(Dispatchers.IO) { repository.deleteResearchNote(id) }
    }

    fun clearAiOutput() {
        aiJob?.cancel()
        _aiState.value = AiResponseState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        engineController.destroyAll()
    }
}

class BrowserViewModelFactory(
    private val application: Application,
    private val repository: BrowserRepository,
    private val prefsRepository: PreferencesRepository,
    private val aiRepository: AiAssistantRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BrowserViewModel(application, repository, prefsRepository, aiRepository) as T
    }
}
