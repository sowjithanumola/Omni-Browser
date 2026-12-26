package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.omniDataStore: DataStore<Preferences> by preferencesDataStore(name = "omnibrowser_prefs")

enum class AppThemeMode(val id: String, val label: String) {
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
    SYSTEM("system", "System");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

data class BrowserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val activeMode: BrowserMode = BrowserMode.EDGE,
    val searchEngine: SearchEngine = SearchEngine.BING,
    val compactMode: Boolean = false,
    val useVerticalTabs: Boolean = false,
    val trackingProtectionEnabled: Boolean = true,
    val blockThirdPartyCookies: Boolean = true,
    val httpsOnlyEnabled: Boolean = false,
    val javaScriptEnabled: Boolean = true,
    val desktopUserAgent: Boolean = true,
    val maxActiveWebViews: Int = 5,
    val aiAssistantEnabled: Boolean = true
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACTIVE_MODE = stringPreferencesKey("active_mode")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val COMPACT_MODE = booleanPreferencesKey("compact_mode")
        val VERTICAL_TABS = booleanPreferencesKey("vertical_tabs")
        val TRACKING_PROTECTION = booleanPreferencesKey("tracking_protection")
        val BLOCK_THIRD_PARTY_COOKIES = booleanPreferencesKey("block_third_party_cookies")
        val HTTPS_ONLY = booleanPreferencesKey("https_only")
        val JS_ENABLED = booleanPreferencesKey("js_enabled")
        val DESKTOP_UA = booleanPreferencesKey("desktop_ua")
        val MAX_ACTIVE_WEBVIEWS = intPreferencesKey("max_active_webviews")
        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
    }

    val preferences: Flow<BrowserPreferences> = context.omniDataStore.data.map { prefs ->
        val mode = BrowserMode.fromId(prefs[Keys.ACTIVE_MODE])
        BrowserPreferences(
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
            activeMode = mode,
            searchEngine = SearchEngine.fromId(prefs[Keys.SEARCH_ENGINE] ?: mode.defaultSearchEngine.id),
            compactMode = prefs[Keys.COMPACT_MODE] ?: false,
            useVerticalTabs = prefs[Keys.VERTICAL_TABS] ?: false,
            trackingProtectionEnabled = prefs[Keys.TRACKING_PROTECTION] ?: mode.trackingProtectionDefault,
            blockThirdPartyCookies = prefs[Keys.BLOCK_THIRD_PARTY_COOKIES] ?: mode.blockThirdPartyCookiesDefault,
            httpsOnlyEnabled = prefs[Keys.HTTPS_ONLY] ?: mode.httpsOnlyDefault,
            javaScriptEnabled = prefs[Keys.JS_ENABLED] ?: true,
            desktopUserAgent = prefs[Keys.DESKTOP_UA] ?: true,
            maxActiveWebViews = (prefs[Keys.MAX_ACTIVE_WEBVIEWS] ?: 5).coerceIn(2, 10),
            aiAssistantEnabled = prefs[Keys.AI_ENABLED] ?: true
        )
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.omniDataStore.edit { it[Keys.THEME_MODE] = themeMode.id }
    }

    suspend fun applyMode(mode: BrowserMode) {
        context.omniDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_MODE] = mode.id
            prefs[Keys.SEARCH_ENGINE] = mode.defaultSearchEngine.id
            prefs[Keys.TRACKING_PROTECTION] = mode.trackingProtectionDefault
            prefs[Keys.BLOCK_THIRD_PARTY_COOKIES] = mode.blockThirdPartyCookiesDefault
            prefs[Keys.HTTPS_ONLY] = mode.httpsOnlyDefault
        }
    }

    suspend fun setSearchEngine(engine: SearchEngine) {
        context.omniDataStore.edit { it[Keys.SEARCH_ENGINE] = engine.id }
    }

    suspend fun setCompactMode(enabled: Boolean) {
        context.omniDataStore.edit { it[Keys.COMPACT_MODE] = enabled }
    }

    suspend fun setUseVerticalTabs(enabled: Boolean) {
        context.omniDataStore.edit { it[Keys.VERTICAL_TABS] = enabled }
    }

    suspend fun setTrackingProtection(enabled: Boolean) {
        context.omniDataStore.edit { it[Keys.TRACKING_PROTECTION] = enabled }
    }

    suspend fun setBlockThirdPartyCookies(blocked: Boolean) {
        context.omniDataStore.edit { it[Keys.BLOCK_THIRD_PARTY_COOKIES] = blocked }
    }

    suspend fun setHttpsOnly(enabled: Boolean) {
        context.omniDataStore.edit { it[Keys.HTTPS_ONLY] = enabled }
    }

    suspend fun setJavaScriptEnabled(enabled: Boolean) {
        context.omniDataStore.edit { it[Keys.JS_ENABLED] = enabled }
    }

    suspend fun setDesktopUserAgent(enabled: Boolean) {
        context.omniDataStore.edit { it[Keys.DESKTOP_UA] = enabled }
    }

    suspend fun setMaxActiveWebViews(limit: Int) {
        context.omniDataStore.edit { it[Keys.MAX_ACTIVE_WEBVIEWS] = limit.coerceIn(2, 10) }
    }

    suspend fun setAiAssistantEnabled(enabled: Boolean) {
        context.omniDataStore.edit { it[Keys.AI_ENABLED] = enabled }
    }
}
