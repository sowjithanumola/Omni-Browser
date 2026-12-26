package com.example.viewmodel

import android.graphics.Bitmap
import com.example.data.BrowserMode
import java.util.UUID

enum class PanelSlot {
    PRIMARY,
    SECONDARY
}

enum class DrawerDestination(val label: String) {
    BROWSER("Browser"),
    MODES("Profiles & Modes"),
    BOOKMARKS("Favorites"),
    HISTORY("History"),
    DOWNLOADS("Downloads"),
    PRIVACY("Privacy & Vault"),
    SETTINGS("Settings")
}

data class TabGroup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: Long,
    val isCollapsed: Boolean = false
)

data class TabItem(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "omni://home",
    val title: String = "New tab",
    val modeId: String = BrowserMode.EDGE.id,
    val isPrivate: Boolean = false,
    val isPinned: Boolean = false,
    val groupId: String? = null,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val blockedTrackers: Int = 0,
    val loadError: String? = null,
    val isSuspended: Boolean = false,
    val lastActiveAt: Long = System.currentTimeMillis()
) {
    val isHome: Boolean get() = url.isBlank() || url == "omni://home"
    val isSecureHttps: Boolean get() = url.startsWith("https://", ignoreCase = true)
    val isInsecureHttp: Boolean get() = url.startsWith("http://", ignoreCase = true)
}

data class SslPromptState(
    val tabId: String,
    val host: String,
    val onProceed: () -> Unit,
    val onCancel: () -> Unit
)

data class PermissionPromptState(
    val tabId: String,
    val origin: String,
    val resources: List<String>,
    val onGrant: () -> Unit,
    val onDeny: () -> Unit
)

data class PendingDownloadPrompt(
    val url: String,
    val fileName: String,
    val mimeType: String,
    val userAgent: String,
    val contentLength: Long,
    val isRisky: Boolean
)

data class SplitWorkspaceState(
    val enabled: Boolean = false,
    val primaryTabId: String = "",
    val secondaryTabId: String = "",
    val activePanel: PanelSlot = PanelSlot.PRIMARY,
    val splitRatio: Float = 0.5f,
    val stackVertically: Boolean = false
)

data class FloatingWindowState(
    val enabled: Boolean = false,
    val tabId: String = ""
)

data class BrowserUiState(
    val destination: DrawerDestination = DrawerDestination.BROWSER,
    val tabs: List<TabItem> = emptyList(),
    val tabGroups: List<TabGroup> = emptyList(),
    val activeTabId: String = "",
    val tabSearchQuery: String = "",
    val sidebarVisible: Boolean = false,
    val tabOverviewVisible: Boolean = false,
    val bookmarksFlyoutVisible: Boolean = false,
    val downloadsFlyoutVisible: Boolean = false,
    val aiPanelVisible: Boolean = false,
    val findInPageVisible: Boolean = false,
    val findInPageQuery: String = "",
    val splitState: SplitWorkspaceState = SplitWorkspaceState(),
    val floatingState: FloatingWindowState = FloatingWindowState(),
    val faviconsByTab: Map<String, Bitmap> = emptyMap(),
    val faviconsByHost: Map<String, Bitmap> = emptyMap(),
    val tabPreviews: Map<String, Bitmap> = emptyMap(),
    val sslPrompt: SslPromptState? = null,
    val permissionPrompt: PermissionPromptState? = null,
    val pendingDownload: PendingDownloadPrompt? = null,
    val statusMessage: String? = null
) {
    val activeTab: TabItem?
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.firstOrNull()

    val primaryTab: TabItem?
        get() = tabs.firstOrNull { it.id == splitState.primaryTabId } ?: activeTab

    val secondaryTab: TabItem?
        get() = tabs.firstOrNull { it.id == splitState.secondaryTabId }

    val floatingTab: TabItem?
        get() = tabs.firstOrNull { it.id == floatingState.tabId }

    val focusedTab: TabItem?
        get() = if (splitState.enabled && splitState.activePanel == PanelSlot.SECONDARY) {
            secondaryTab ?: primaryTab
        } else {
            primaryTab
        }
}
