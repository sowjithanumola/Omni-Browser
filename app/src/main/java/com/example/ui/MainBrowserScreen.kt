package com.example.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ViewSidebar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BookmarkEntity
import com.example.data.BrowserPreferences
import com.example.data.ClosedTabEntity
import com.example.data.DownloadStatus
import com.example.data.HistoryEntity
import com.example.data.ShortcutEntity
import com.example.ui.components.AiAssistantPanel
import com.example.ui.components.BrowserSecurityDialogs
import com.example.ui.components.DownloadsFlyoutPanel
import com.example.ui.components.EdgeTabStrip
import com.example.ui.components.EdgeToolbar
import com.example.ui.components.FavoritesFlyoutPanel
import com.example.ui.components.FindInPageBar
import com.example.ui.components.FloatingBrowserWindow
import com.example.ui.components.HomeDashboard
import com.example.ui.components.SplitScreenWorkspace
import com.example.ui.components.TabPreviewOverview
import com.example.ui.components.VerticalTabSidebar
import com.example.ui.components.WebViewPane
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.BrowserModesScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PrivacySecurityScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalEdgeColors
import com.example.ui.theme.OmniBrowserTheme
import com.example.viewmodel.BrowserViewModel
import com.example.viewmodel.DrawerDestination
import com.example.viewmodel.TabItem

@Composable
fun MainBrowserScreen(
    viewModel: BrowserViewModel,
    isInPipMode: Boolean,
    addressFocusTrigger: Int,
    onEnterPip: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val recentHistory by viewModel.recentHistory.collectAsStateWithLifecycle()
    val frequentSites by viewModel.frequentSites.collectAsStateWithLifecycle()
    val shortcuts by viewModel.shortcuts.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val closedTabs by viewModel.closedTabs.collectAsStateWithLifecycle()
    val credentials by viewModel.credentials.collectAsStateWithLifecycle()
    val researchNotes by viewModel.researchNotes.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()

    val focusedTab = uiState.focusedTab
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatus()
        }
    }

    val isFocusedBookmarked = remember(bookmarks, focusedTab?.url) {
        focusedTab != null && !focusedTab.isHome && bookmarks.any { it.url == focusedTab.url }
    }

    val hasActiveDownloads = remember(downloads) {
        downloads.any {
            it.status == DownloadStatus.RUNNING.name || it.status == DownloadStatus.QUEUED.name
        }
    }

    // Back button closes flyouts or tab preview overview before leaving the app
    BackHandler(
        enabled = uiState.tabOverviewVisible || uiState.bookmarksFlyoutVisible || uiState.downloadsFlyoutVisible
    ) {
        viewModel.closeAllFlyouts()
    }

    OmniBrowserTheme(
        themeMode = prefs.themeMode,
        activeMode = prefs.activeMode,
        isPrivateSession = focusedTab?.isPrivate == true
    ) {
        val edge = LocalEdgeColors.current
        val view = LocalView.current

        SideEffect {
            if (!view.isInEditMode) {
                val window = (view.context as? Activity)?.window ?: return@SideEffect
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !edge.isDark
                controller.isAppearanceLightNavigationBars = !edge.isDark
            }
        }

        // Picture-in-Picture minimal content mode
        if (isInPipMode && focusedTab != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(edge.pageCanvas)
            ) {
                TabSurfaceContent(
                    tab = focusedTab,
                    viewModel = viewModel,
                    prefs = prefs,
                    shortcuts = shortcuts,
                    frequentSites = frequentSites,
                    bookmarks = bookmarks,
                    recentHistory = recentHistory,
                    closedTabs = closedTabs,
                    faviconsByHost = uiState.faviconsByHost,
                    onNavigate = { viewModel.loadUrlInTab(focusedTab.id, it) }
                )
            }
            return@OmniBrowserTheme
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(edge.chromeFrame)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            containerColor = edge.chromeFrame,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val isWideLayout = maxWidth >= 840.dp
                val isTabletSidebarDocked = maxWidth >= 900.dp
                val isAiDocked = maxWidth >= 1040.dp
                val showDockedVerticalTabs = isTabletSidebarDocked && prefs.useVerticalTabs && uiState.destination == DrawerDestination.BROWSER
                val showHorizontalTabStrip = !showDockedVerticalTabs && uiState.destination == DrawerDestination.BROWSER

                Row(modifier = Modifier.fillMaxSize()) {
                    // Docked Edge-style vertical tab pane on wide tablets when enabled
                    AnimatedVisibility(
                        visible = showDockedVerticalTabs,
                        enter = slideInHorizontally { -it } + fadeIn(),
                        exit = slideOutHorizontally { -it } + fadeOut()
                    ) {
                        Row(modifier = Modifier.fillMaxHeight()) {
                            Column(
                                modifier = Modifier
                                    .width(268.dp)
                                    .fillMaxHeight()
                                    .background(edge.chromeFrame)
                            ) {
                                DockedVerticalTabsHeader(
                                    tabCount = uiState.tabs.size,
                                    isPrivate = focusedTab?.isPrivate == true,
                                    onToggleVerticalTabs = { viewModel.setUseVerticalTabs(false) },
                                    onOpenTabOverview = viewModel::toggleTabOverview
                                )
                                HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
                                Box(modifier = Modifier.weight(1f)) {
                                    VerticalTabSidebar(
                                        tabs = uiState.tabs,
                                        tabGroups = uiState.tabGroups,
                                        activeTabId = uiState.activeTabId,
                                        faviconsByTab = uiState.faviconsByTab,
                                        searchQuery = uiState.tabSearchQuery,
                                        closedTabs = closedTabs,
                                        onSearchQueryChange = viewModel::updateTabSearchQuery,
                                        onSelectTab = viewModel::selectTab,
                                        onCloseTab = viewModel::closeTab,
                                        onPinTab = viewModel::togglePinTab,
                                        onDuplicateTab = viewModel::duplicateTab,
                                        onOpenTabInSplit = viewModel::openTabInSplit,
                                        onAssignTabToGroup = viewModel::assignTabToGroup,
                                        onMoveTab = viewModel::moveTab,
                                        onCreateTab = { viewModel.createNewTab() },
                                        onCreateGroup = viewModel::createTabGroup,
                                        onToggleGroupCollapsed = viewModel::toggleGroupCollapsed,
                                        onReopenClosedTab = viewModel::reopenClosedTab
                                    )
                                }
                            }
                            VerticalDivider(thickness = 1.dp, color = edge.divider)
                        }
                    }

                    // Main Browser / Screen Content Area
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(edge.pageCanvas)
                    ) {
                        when (uiState.destination) {
                            DrawerDestination.BROWSER -> {
                                if (showHorizontalTabStrip) {
                                    EdgeTabStrip(
                                        tabs = uiState.tabs,
                                        activeTabId = uiState.activeTabId,
                                        faviconsByTab = uiState.faviconsByTab,
                                        compactMode = prefs.compactMode,
                                        isWideLayout = isWideLayout,
                                        useVerticalTabs = prefs.useVerticalTabs,
                                        isPrivate = focusedTab?.isPrivate == true,
                                        onSelectTab = viewModel::selectTab,
                                        onCloseTab = viewModel::closeTab,
                                        onNewTab = { viewModel.createNewTab() },
                                        onToggleVerticalTabs = viewModel::toggleSidebar,
                                        onOpenTabOverview = viewModel::toggleTabOverview
                                    )
                                }

                                EdgeToolbar(
                                    searchEngine = prefs.searchEngine,
                                    focusedTab = focusedTab,
                                    isBookmarked = isFocusedBookmarked,
                                    compactMode = prefs.compactMode,
                                    isWideLayout = isWideLayout,
                                    hasActiveDownloads = hasActiveDownloads,
                                    splitScreenEnabled = uiState.splitState.enabled,
                                    floatingWindowEnabled = uiState.floatingState.enabled,
                                    bookmarksFlyoutOpen = uiState.bookmarksFlyoutVisible,
                                    downloadsFlyoutOpen = uiState.downloadsFlyoutVisible,
                                    aiAssistantEnabled = prefs.aiAssistantEnabled,
                                    aiPanelVisible = uiState.aiPanelVisible,
                                    desktopUserAgent = prefs.desktopUserAgent,
                                    useVerticalTabs = prefs.useVerticalTabs,
                                    addressFocusTrigger = addressFocusTrigger,
                                    onBack = { focusedTab?.let { viewModel.goBack(it.id) } },
                                    onForward = { focusedTab?.let { viewModel.goForward(it.id) } },
                                    onReloadOrStop = {
                                        focusedTab?.let {
                                            if (it.isLoading) viewModel.stopLoading(it.id)
                                            else viewModel.reload(it.id)
                                        }
                                    },
                                    onHome = { focusedTab?.let { viewModel.loadUrlInTab(it.id, "omni://home") } },
                                    onSubmitUrl = { raw ->
                                        focusedTab?.let { viewModel.loadUrlInTab(it.id, raw) }
                                    },
                                    onToggleBookmark = viewModel::toggleBookmarkForFocusedTab,
                                    onToggleBookmarksFlyout = viewModel::toggleBookmarksFlyout,
                                    onToggleDownloadsFlyout = viewModel::toggleDownloadsFlyout,
                                    onToggleSplit = viewModel::toggleSplitScreen,
                                    onToggleFloating = viewModel::toggleFloatingWindow,
                                    onEnterPip = onEnterPip,
                                    onToggleAiPanel = viewModel::toggleAiPanel,
                                    onToggleFindInPage = viewModel::toggleFindInPage,
                                    onToggleDesktopUa = { viewModel.setDesktopUserAgent(!prefs.desktopUserAgent) },
                                    onToggleVerticalTabs = viewModel::toggleSidebar,
                                    onOpenDestination = { dest ->
                                        viewModel.closeAllFlyouts()
                                        viewModel.navigateTo(dest)
                                    },
                                    onNewPrivateTab = { viewModel.createNewTab(isPrivate = true) }
                                )

                                if (uiState.findInPageVisible) {
                                    FindInPageBar(
                                        query = uiState.findInPageQuery,
                                        onQueryChange = viewModel::updateFindQuery,
                                        onFindPrev = { viewModel.findNext(false) },
                                        onFindNext = { viewModel.findNext(true) },
                                        onClose = viewModel::toggleFindInPage
                                    )
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    val primary = uiState.primaryTab
                                    val secondary = uiState.secondaryTab
                                    if (uiState.splitState.enabled && primary != null && secondary != null) {
                                        SplitScreenWorkspace(
                                            splitState = uiState.splitState,
                                            primaryTab = primary,
                                            secondaryTab = secondary,
                                            faviconsByTab = uiState.faviconsByTab,
                                            onSelectPanel = viewModel::setActivePanel,
                                            onUpdateRatio = viewModel::updateSplitRatio,
                                            onSwapPanels = viewModel::swapSplitPanels,
                                            onToggleOrientation = viewModel::toggleSplitOrientation,
                                            onCloseSplit = viewModel::toggleSplitScreen,
                                            onPanelBack = { viewModel.goBack(it.id) },
                                            onPanelReload = { viewModel.reload(it.id) },
                                            onPanelNavigate = { slot, url -> viewModel.loadUrlInPanel(slot, url) }
                                        ) { tab, slot ->
                                            TabSurfaceContent(
                                                tab = tab,
                                                viewModel = viewModel,
                                                prefs = prefs,
                                                shortcuts = shortcuts,
                                                frequentSites = frequentSites,
                                                bookmarks = bookmarks,
                                                recentHistory = recentHistory,
                                                closedTabs = closedTabs,
                                                faviconsByHost = uiState.faviconsByHost,
                                                onNavigate = { viewModel.loadUrlInPanel(slot, it) }
                                            )
                                        }
                                    } else if (focusedTab != null) {
                                        TabSurfaceContent(
                                            tab = focusedTab,
                                            viewModel = viewModel,
                                            prefs = prefs,
                                            shortcuts = shortcuts,
                                            frequentSites = frequentSites,
                                            bookmarks = bookmarks,
                                            recentHistory = recentHistory,
                                            closedTabs = closedTabs,
                                            faviconsByHost = uiState.faviconsByHost,
                                            onNavigate = { viewModel.loadUrlInTab(focusedTab.id, it) }
                                        )
                                    }
                                }
                            }

                            DrawerDestination.MODES -> {
                                BrowserModesScreen(
                                    activeMode = prefs.activeMode,
                                    onSelectMode = { mode ->
                                        viewModel.switchBrowserMode(mode)
                                        viewModel.navigateTo(DrawerDestination.BROWSER)
                                    },
                                    onBack = { viewModel.navigateTo(DrawerDestination.BROWSER) }
                                )
                            }

                            DrawerDestination.BOOKMARKS -> {
                                BookmarksScreen(
                                    bookmarks = bookmarks,
                                    faviconsByHost = uiState.faviconsByHost,
                                    onOpenUrl = { url ->
                                        val tab = uiState.focusedTab
                                        if (tab != null) viewModel.loadUrlInTab(tab.id, url)
                                        else viewModel.createNewTab(url = url)
                                        viewModel.navigateTo(DrawerDestination.BROWSER)
                                    },
                                    onOpenInSplit = { url ->
                                        viewModel.createNewTab(url = url, openInSplitSecondary = true)
                                        viewModel.navigateTo(DrawerDestination.BROWSER)
                                    },
                                    onAddBookmark = viewModel::addManualBookmark,
                                    onDeleteBookmark = viewModel::deleteBookmark,
                                    onBack = { viewModel.navigateTo(DrawerDestination.BROWSER) }
                                )
                            }

                            DrawerDestination.HISTORY -> {
                                HistoryScreen(
                                    history = recentHistory,
                                    closedTabs = closedTabs,
                                    faviconsByHost = uiState.faviconsByHost,
                                    onOpenUrl = { url ->
                                        val tab = uiState.focusedTab
                                        if (tab != null) viewModel.loadUrlInTab(tab.id, url)
                                        else viewModel.createNewTab(url = url)
                                        viewModel.navigateTo(DrawerDestination.BROWSER)
                                    },
                                    onOpenInSplit = { url ->
                                        viewModel.createNewTab(url = url, openInSplitSecondary = true)
                                        viewModel.navigateTo(DrawerDestination.BROWSER)
                                    },
                                    onReopenClosedTab = { closed ->
                                        viewModel.reopenClosedTab(closed)
                                        viewModel.navigateTo(DrawerDestination.BROWSER)
                                    },
                                    onDeleteHistoryItem = viewModel::deleteHistoryItem,
                                    onClearHistory = {
                                        viewModel.clearBrowsingData(
                                            clearHistory = true,
                                            clearCookies = false,
                                            clearCache = false,
                                            clearFormData = false,
                                            clearClosedTabs = false,
                                            clearNotes = false
                                        )
                                    },
                                    onBack = { viewModel.navigateTo(DrawerDestination.BROWSER) }
                                )
                            }

                            DrawerDestination.DOWNLOADS -> {
                                DownloadsScreen(
                                    downloads = downloads,
                                    onStartDownload = viewModel::startManualDownload,
                                    onOpenDownload = viewModel::openDownload,
                                    onCancelDownload = viewModel::cancelDownload,
                                    onDeleteDownload = viewModel::deleteDownload,
                                    onBack = { viewModel.navigateTo(DrawerDestination.BROWSER) }
                                )
                            }

                            DrawerDestination.PRIVACY -> {
                                PrivacySecurityScreen(
                                    preferences = prefs,
                                    credentials = credentials,
                                    onToggleTrackingProtection = viewModel::setTrackingProtection,
                                    onToggleBlockThirdPartyCookies = viewModel::setBlockThirdPartyCookies,
                                    onToggleHttpsOnly = viewModel::setHttpsOnly,
                                    onToggleJavaScript = viewModel::setJavaScriptEnabled,
                                    onClearBrowsingData = viewModel::clearBrowsingData,
                                    onSaveCredential = viewModel::saveCredential,
                                    onDecryptPassword = viewModel::decryptCredentialPassword,
                                    onDeleteCredential = viewModel::deleteCredential,
                                    onBack = { viewModel.navigateTo(DrawerDestination.BROWSER) }
                                )
                            }

                            DrawerDestination.SETTINGS -> {
                                SettingsScreen(
                                    preferences = prefs,
                                    onSelectThemeMode = viewModel::setThemeMode,
                                    onSelectSearchEngine = viewModel::setSearchEngine,
                                    onToggleCompactMode = viewModel::setCompactMode,
                                    onToggleVerticalTabs = viewModel::setUseVerticalTabs,
                                    onToggleDesktopUa = viewModel::setDesktopUserAgent,
                                    onChangeMaxActiveWebViews = viewModel::setMaxActiveWebViews,
                                    onToggleAiAssistant = viewModel::setAiAssistantEnabled,
                                    onBack = { viewModel.navigateTo(DrawerDestination.BROWSER) }
                                )
                            }
                        }
                    }

                    // Docked AI Assistant side panel on wide tablets
                    if (isAiDocked && prefs.aiAssistantEnabled) {
                        AnimatedVisibility(
                            visible = uiState.aiPanelVisible,
                            enter = slideInHorizontally { it } + fadeIn(),
                            exit = slideOutHorizontally { it } + fadeOut()
                        ) {
                            Row(modifier = Modifier.fillMaxHeight()) {
                                VerticalDivider(thickness = 1.dp, color = edge.divider)
                                AiAssistantPanel(
                                    focusedTab = focusedTab,
                                    aiState = aiState,
                                    researchNotes = researchNotes,
                                    onRunTask = viewModel::runAiTask,
                                    onSaveNote = viewModel::saveAiResultAsNote,
                                    onDeleteNote = viewModel::deleteResearchNote,
                                    onClearOutput = viewModel::clearAiOutput,
                                    onClose = viewModel::toggleAiPanel
                                )
                            }
                        }
                    }
                }

                // Overlay vertical tab sidebar on portrait/narrow screens when toggled
                if (!isTabletSidebarDocked && uiState.sidebarVisible && uiState.destination == DrawerDestination.BROWSER) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { viewModel.toggleSidebar() }
                    )
                    VerticalTabSidebar(
                        tabs = uiState.tabs,
                        tabGroups = uiState.tabGroups,
                        activeTabId = uiState.activeTabId,
                        faviconsByTab = uiState.faviconsByTab,
                        searchQuery = uiState.tabSearchQuery,
                        closedTabs = closedTabs,
                        modifier = Modifier.align(Alignment.CenterStart),
                        onSearchQueryChange = viewModel::updateTabSearchQuery,
                        onSelectTab = {
                            viewModel.selectTab(it)
                            viewModel.toggleSidebar()
                        },
                        onCloseTab = viewModel::closeTab,
                        onPinTab = viewModel::togglePinTab,
                        onDuplicateTab = viewModel::duplicateTab,
                        onOpenTabInSplit = {
                            viewModel.openTabInSplit(it)
                            viewModel.toggleSidebar()
                        },
                        onAssignTabToGroup = viewModel::assignTabToGroup,
                        onMoveTab = viewModel::moveTab,
                        onCreateTab = {
                            viewModel.createNewTab()
                            viewModel.toggleSidebar()
                        },
                        onCreateGroup = viewModel::createTabGroup,
                        onToggleGroupCollapsed = viewModel::toggleGroupCollapsed,
                        onReopenClosedTab = {
                            viewModel.reopenClosedTab(it)
                            viewModel.toggleSidebar()
                        }
                    )
                }

                // Favorites & Downloads toolbar flyouts
                if (uiState.bookmarksFlyoutVisible || uiState.downloadsFlyoutVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { viewModel.closeAllFlyouts() }
                    )
                    val flyoutTopPadding = if (showHorizontalTabStrip) {
                        if (prefs.compactMode) 88.dp else 98.dp
                    } else {
                        if (prefs.compactMode) 48.dp else 54.dp
                    }
                    if (uiState.bookmarksFlyoutVisible) {
                        FavoritesFlyoutPanel(
                            bookmarks = bookmarks,
                            faviconsByHost = uiState.faviconsByHost,
                            canBookmarkCurrentPage = focusedTab != null && !focusedTab.isHome,
                            isCurrentBookmarked = isFocusedBookmarked,
                            onToggleCurrentBookmark = viewModel::toggleBookmarkForFocusedTab,
                            onOpenUrl = { url ->
                                focusedTab?.let { viewModel.loadUrlInTab(it.id, url) }
                                    ?: viewModel.createNewTab(url = url)
                            },
                            onDeleteBookmark = viewModel::deleteBookmark,
                            onManageAll = { viewModel.navigateTo(DrawerDestination.BOOKMARKS) },
                            onDismiss = viewModel::closeAllFlyouts,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = flyoutTopPadding, end = 12.dp)
                        )
                    } else if (uiState.downloadsFlyoutVisible) {
                        DownloadsFlyoutPanel(
                            downloads = downloads,
                            onOpenDownload = viewModel::openDownload,
                            onCancelDownload = viewModel::cancelDownload,
                            onManageAll = { viewModel.navigateTo(DrawerDestination.DOWNLOADS) },
                            onDismiss = viewModel::closeAllFlyouts,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = flyoutTopPadding, end = 12.dp)
                        )
                    }
                }

                // Overlay AI panel on portrait/narrow screens
                if (!isAiDocked && prefs.aiAssistantEnabled && uiState.aiPanelVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { viewModel.toggleAiPanel() }
                    )
                    AiAssistantPanel(
                        focusedTab = focusedTab,
                        aiState = aiState,
                        researchNotes = researchNotes,
                        onRunTask = viewModel::runAiTask,
                        onSaveNote = viewModel::saveAiResultAsNote,
                        onDeleteNote = viewModel::deleteResearchNote,
                        onClearOutput = viewModel::clearAiOutput,
                        onClose = viewModel::toggleAiPanel,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                // Draggable floating browser window overlay
                val floatTab = uiState.floatingTab
                if (uiState.floatingState.enabled && floatTab != null && uiState.destination == DrawerDestination.BROWSER) {
                    FloatingBrowserWindow(
                        tab = floatTab,
                        onPromoteToMain = viewModel::promoteFloatingTabToMain,
                        onClose = viewModel::toggleFloatingWindow
                    ) {
                        TabSurfaceContent(
                            tab = floatTab,
                            viewModel = viewModel,
                            prefs = prefs,
                            shortcuts = shortcuts,
                            frequentSites = frequentSites,
                            bookmarks = bookmarks,
                            recentHistory = recentHistory,
                            closedTabs = closedTabs,
                            faviconsByHost = uiState.faviconsByHost,
                            onNavigate = { viewModel.loadUrlInTab(floatTab.id, it) }
                        )
                    }
                }

                // Full-screen Tab Preview Overview with live WebView thumbnails
                AnimatedVisibility(
                    visible = uiState.tabOverviewVisible,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    TabPreviewOverview(
                        tabs = uiState.tabs,
                        activeTabId = uiState.activeTabId,
                        faviconsByTab = uiState.faviconsByTab,
                        tabPreviews = uiState.tabPreviews,
                        onSelectTab = viewModel::selectTab,
                        onCloseTab = viewModel::closeTab,
                        onPinTab = viewModel::togglePinTab,
                        onOpenInSplit = viewModel::openTabInSplit,
                        onNewTab = { viewModel.createNewTab() },
                        onNewPrivateTab = { viewModel.createNewTab(isPrivate = true) },
                        onDismiss = viewModel::closeAllFlyouts
                    )
                }
            }
        }

        BrowserSecurityDialogs(
            sslPrompt = uiState.sslPrompt,
            permissionPrompt = uiState.permissionPrompt,
            pendingDownload = uiState.pendingDownload,
            onDismissSsl = viewModel::dismissSslPrompt,
            onDismissPermission = viewModel::dismissPermissionPrompt,
            onConfirmDownload = viewModel::confirmPendingDownload,
            onDismissDownload = viewModel::dismissPendingDownload
        )
    }
}

@Composable
private fun DockedVerticalTabsHeader(
    tabCount: Int,
    isPrivate: Boolean,
    onToggleVerticalTabs: () -> Unit,
    onOpenTabOverview: () -> Unit
) {
    val edge = LocalEdgeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(start = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleVerticalTabs,
                modifier = Modifier.testTag("collapse_vertical_tabs_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ViewSidebar,
                    contentDescription = "Switch to horizontal tabs",
                    tint = edge.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = if (isPrivate) "InPrivate" else "Tabs",
                style = MaterialTheme.typography.titleSmall,
                color = if (isPrivate) edge.accent else edge.textPrimary
            )
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onOpenTabOverview)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("vertical_tab_overview_button"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, edge.textSecondary)
            ) {
                Text(
                    text = if (tabCount > 99) "99+" else tabCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = edge.textPrimary,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun TabSurfaceContent(
    tab: TabItem,
    viewModel: BrowserViewModel,
    prefs: BrowserPreferences,
    shortcuts: List<ShortcutEntity>,
    frequentSites: List<HistoryEntity>,
    bookmarks: List<BookmarkEntity>,
    recentHistory: List<HistoryEntity>,
    closedTabs: List<ClosedTabEntity>,
    faviconsByHost: Map<String, android.graphics.Bitmap>,
    onNavigate: (String) -> Unit
) {
    if (tab.isHome) {
        HomeDashboard(
            activeMode = prefs.activeMode,
            isPrivate = tab.isPrivate,
            searchEngine = prefs.searchEngine,
            shortcuts = shortcuts,
            frequentSites = frequentSites,
            bookmarks = bookmarks,
            recentHistory = recentHistory,
            closedTabs = closedTabs,
            faviconsByHost = faviconsByHost,
            onSearchOrOpenUrl = onNavigate,
            onSelectSearchEngine = viewModel::setSearchEngine,
            onAddShortcut = viewModel::addShortcut,
            onDeleteShortcut = viewModel::deleteShortcut,
            onReopenClosedTab = viewModel::reopenClosedTab
        )
    } else {
        WebViewPane(
            tab = tab,
            preferences = prefs,
            engineController = viewModel.engineController,
            buildConfig = { viewModel.buildEngineConfig(it, prefs) },
            onRetry = { viewModel.reload(tab.id) },
            onGoHome = { viewModel.loadUrlInTab(tab.id, "omni://home") }
        )
    }
}
