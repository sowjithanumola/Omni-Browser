package com.example.engine

enum class BrowserEngineType(val id: String) {
    ANDROID_WEBVIEW("android_webview"),
    GECKOVIEW_FUTURE("geckoview_planned")
}

enum class EngineCapability {
    HARDWARE_ACCELERATION,
    TRACKING_FILTER_INTERCEPT,
    COOKIE_CONTROLS,
    HTTPS_ENFORCEMENT,
    JS_TEXT_EXTRACTION,
    FIND_IN_PAGE,
    DOWNLOAD_LISTENER,
    DESKTOP_USER_AGENT
}

data class BrowserEngineDescriptor(
    val type: BrowserEngineType,
    val displayName: String,
    val vendorNote: String,
    val isAvailable: Boolean,
    val capabilities: Set<EngineCapability>,
    val transparencyNote: String
)

/**
 * Registry describing available and planned browser rendering engines.
 * Only genuinely integrated engines are marked available.
 */
object BrowserEngineRegistry {
    val activeEngine = BrowserEngineDescriptor(
        type = BrowserEngineType.ANDROID_WEBVIEW,
        displayName = "Android System WebView",
        vendorNote = "Chromium-based system rendering engine",
        isAvailable = true,
        capabilities = EngineCapability.entries.toSet(),
        transparencyNote = "All eight browser modes currently share Android System WebView. Switching modes changes themes, start pages, search engines, tab organization, and privacy settings without claiming to swap the underlying engine."
    )

    val plannedEngines: List<BrowserEngineDescriptor> = listOf(
        BrowserEngineDescriptor(
            type = BrowserEngineType.GECKOVIEW_FUTURE,
            displayName = "GeckoView Integration Slot",
            vendorNote = "Mozilla Gecko engine adapter (not bundled)",
            isAvailable = false,
            capabilities = emptySet(),
            transparencyNote = "Engine interface is structured so a standalone GeckoView adapter can be added in a future build without rewriting tab or multitasking UI."
        )
    )
}

/**
 * Abstraction for any rendering engine implementation powering a tab.
 */
interface BrowserEngineActions {
    fun loadUrl(tabId: String, url: String)
    fun goBack(tabId: String)
    fun goForward(tabId: String)
    fun reload(tabId: String)
    fun stopLoading(tabId: String)
    fun findInPage(tabId: String, query: String)
    fun clearFind(tabId: String)
    fun findNext(tabId: String, forward: Boolean)
    fun extractPageText(tabId: String, onResult: (title: String, url: String, text: String, selection: String) -> Unit)
}
