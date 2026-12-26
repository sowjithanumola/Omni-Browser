package com.example.data

import androidx.compose.ui.graphics.Color

enum class SearchEngine(
    val id: String,
    val displayName: String,
    val baseUrl: String,
    val searchUrlTemplate: String,
    val homeUrl: String
) {
    GOOGLE(
        id = "google",
        displayName = "Google",
        baseUrl = "https://www.google.com",
        searchUrlTemplate = "https://www.google.com/search?q=%s",
        homeUrl = "https://www.google.com"
    ),
    DUCKDUCKGO(
        id = "duckduckgo",
        displayName = "DuckDuckGo",
        baseUrl = "https://duckduckgo.com",
        searchUrlTemplate = "https://duckduckgo.com/?q=%s",
        homeUrl = "https://duckduckgo.com"
    ),
    BING(
        id = "bing",
        displayName = "Bing",
        baseUrl = "https://www.bing.com",
        searchUrlTemplate = "https://www.bing.com/search?q=%s",
        homeUrl = "https://www.bing.com"
    ),
    BRAVE(
        id = "brave",
        displayName = "Brave Search",
        baseUrl = "https://search.brave.com",
        searchUrlTemplate = "https://search.brave.com/search?q=%s",
        homeUrl = "https://search.brave.com"
    ),
    STARTPAGE(
        id = "startpage",
        displayName = "Startpage",
        baseUrl = "https://www.startpage.com",
        searchUrlTemplate = "https://www.startpage.com/do/search?q=%s",
        homeUrl = "https://www.startpage.com"
    ),
    ECOSIA(
        id = "ecosia",
        displayName = "Ecosia",
        baseUrl = "https://www.ecosia.org",
        searchUrlTemplate = "https://www.ecosia.org/search?q=%s",
        homeUrl = "https://www.ecosia.org"
    ),
    WIKIPEDIA(
        id = "wikipedia",
        displayName = "Wikipedia",
        baseUrl = "https://en.wikipedia.org",
        searchUrlTemplate = "https://en.wikipedia.org/wiki/Special:Search?search=%s",
        homeUrl = "https://en.wikipedia.org"
    );

    companion object {
        fun fromId(id: String?): SearchEngine =
            entries.firstOrNull { it.id == id } ?: DUCKDUCKGO
    }
}

enum class TabLayoutStyle(val label: String) {
    HORIZONTAL_COMPACT("Compact Rail"),
    VERTICAL_SIDEBAR("Vertical Sidebar"),
    WORKSPACE_SPACES("Workspace Groups")
}

enum class BrowserMode(
    val id: String,
    val displayName: String,
    val shortName: String,
    val tagline: String,
    val accentHex: Long,
    val accentContainerHex: Long,
    val onAccentHex: Long,
    val surfaceTintHex: Long,
    val defaultSearchEngine: SearchEngine,
    val trackingProtectionDefault: Boolean,
    val blockThirdPartyCookiesDefault: Boolean,
    val httpsOnlyDefault: Boolean,
    val defaultPrivate: Boolean,
    val defaultTabLayout: TabLayoutStyle,
    val startPageFocus: String,
    val engineLabel: String = "Android System WebView (Chromium)"
) {
    CHROME(
        id = "chrome",
        displayName = "Chrome-Inspired",
        shortName = "Chrome",
        tagline = "Clean speed, fast omnibox, and organized groups",
        accentHex = 0xFF3B82F6,
        accentContainerHex = 0xFF172554,
        onAccentHex = 0xFFFFFFFF,
        surfaceTintHex = 0xFF0F172A,
        defaultSearchEngine = SearchEngine.GOOGLE,
        trackingProtectionDefault = false,
        blockThirdPartyCookiesDefault = false,
        httpsOnlyDefault = false,
        defaultPrivate = false,
        defaultTabLayout = TabLayoutStyle.HORIZONTAL_COMPACT,
        startPageFocus = "Speed dial and quick search"
    ),
    FIREFOX(
        id = "firefox",
        displayName = "Firefox-Inspired",
        shortName = "Firefox",
        tagline = "Independent spirit with strict tracker blocking",
        accentHex = 0xFFF97316,
        accentContainerHex = 0xFF431407,
        onAccentHex = 0xFF0B0D12,
        surfaceTintHex = 0xFF14110F,
        defaultSearchEngine = SearchEngine.DUCKDUCKGO,
        trackingProtectionDefault = true,
        blockThirdPartyCookiesDefault = true,
        httpsOnlyDefault = true,
        defaultPrivate = false,
        defaultTabLayout = TabLayoutStyle.VERTICAL_SIDEBAR,
        startPageFocus = "Reading shortcuts and tracker shield"
    ),
    EDGE(
        id = "edge",
        displayName = "Edge-Inspired",
        shortName = "Edge",
        tagline = "Tablet multitasking with vertical tabs and split view",
        accentHex = 0xFF0EA5E9,
        accentContainerHex = 0xFF0C2D48,
        onAccentHex = 0xFF0B0D12,
        surfaceTintHex = 0xFF0C151D,
        defaultSearchEngine = SearchEngine.BING,
        trackingProtectionDefault = true,
        blockThirdPartyCookiesDefault = true,
        httpsOnlyDefault = false,
        defaultPrivate = false,
        defaultTabLayout = TabLayoutStyle.VERTICAL_SIDEBAR,
        startPageFocus = "Productivity panes and side tools"
    ),
    BRAVE(
        id = "brave",
        displayName = "Brave-Inspired",
        shortName = "Brave",
        tagline = "Aggressive shields, minimal clutter, HTTPS upgrade",
        accentHex = 0xFFEA580C,
        accentContainerHex = 0xFF451A03,
        onAccentHex = 0xFFFFFFFF,
        surfaceTintHex = 0xFF15100E,
        defaultSearchEngine = SearchEngine.BRAVE,
        trackingProtectionDefault = true,
        blockThirdPartyCookiesDefault = true,
        httpsOnlyDefault = true,
        defaultPrivate = false,
        defaultTabLayout = TabLayoutStyle.HORIZONTAL_COMPACT,
        startPageFocus = "Shields status and clean launchpad"
    ),
    OPERA(
        id = "opera",
        displayName = "Opera-Inspired",
        shortName = "Opera",
        tagline = "Expressive sidebar flow with rapid media multitasking",
        accentHex = 0xFFE11D48,
        accentContainerHex = 0xFF4C0519,
        onAccentHex = 0xFFFFFFFF,
        surfaceTintHex = 0xFF160E12,
        defaultSearchEngine = SearchEngine.GOOGLE,
        trackingProtectionDefault = true,
        blockThirdPartyCookiesDefault = false,
        httpsOnlyDefault = false,
        defaultPrivate = false,
        defaultTabLayout = TabLayoutStyle.VERTICAL_SIDEBAR,
        startPageFocus = "Visual speed dial grid"
    ),
    VIVALDI(
        id = "vivaldi",
        displayName = "Vivaldi-Inspired",
        shortName = "Vivaldi",
        tagline = "Power-user panels, tiling tabs, and deep controls",
        accentHex = 0xFFEF4444,
        accentContainerHex = 0xFF450A0A,
        onAccentHex = 0xFFFFFFFF,
        surfaceTintHex = 0xFF140F10,
        defaultSearchEngine = SearchEngine.STARTPAGE,
        trackingProtectionDefault = true,
        blockThirdPartyCookiesDefault = true,
        httpsOnlyDefault = true,
        defaultPrivate = false,
        defaultTabLayout = TabLayoutStyle.WORKSPACE_SPACES,
        startPageFocus = "Tiled workspace overview"
    ),
    ARC(
        id = "arc",
        displayName = "Arc-Inspired",
        shortName = "Arc",
        tagline = "Calm vertical workspace sidebar with pinned spaces",
        accentHex = 0xFF14B8A6,
        accentContainerHex = 0xFF042F2E,
        onAccentHex = 0xFF042F2E,
        surfaceTintHex = 0xFF0C1514,
        defaultSearchEngine = SearchEngine.GOOGLE,
        trackingProtectionDefault = true,
        blockThirdPartyCookiesDefault = false,
        httpsOnlyDefault = false,
        defaultPrivate = false,
        defaultTabLayout = TabLayoutStyle.WORKSPACE_SPACES,
        startPageFocus = "Focused workspace canvas"
    ),
    DUCKDUCKGO(
        id = "duckduckgo",
        displayName = "DuckDuckGo-Inspired",
        shortName = "Private",
        tagline = "Zero-history private sessions with strict defaults",
        accentHex = 0xFFEAB308,
        accentContainerHex = 0xFF422006,
        onAccentHex = 0xFF090C10,
        surfaceTintHex = 0xFF13120D,
        defaultSearchEngine = SearchEngine.DUCKDUCKGO,
        trackingProtectionDefault = true,
        blockThirdPartyCookiesDefault = true,
        httpsOnlyDefault = true,
        defaultPrivate = true,
        defaultTabLayout = TabLayoutStyle.HORIZONTAL_COMPACT,
        startPageFocus = "Ephemeral private browsing"
    );

    val accentColor: Color get() = Color(accentHex)
    val accentContainerColor: Color get() = Color(accentContainerHex)
    val onAccentColor: Color get() = Color(onAccentHex)
    val surfaceTintColor: Color get() = Color(surfaceTintHex)

    companion object {
        fun fromId(id: String?): BrowserMode =
            entries.firstOrNull { it.id == id } ?: EDGE
    }
}
