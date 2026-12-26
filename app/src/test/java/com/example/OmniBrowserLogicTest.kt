package com.example

import com.example.data.BrowserMode
import com.example.data.DownloadHelper
import com.example.data.SearchEngine
import com.example.engine.BrowserEngineRegistry
import com.example.engine.TrackerBlocklist
import com.example.engine.WebViewEngineController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OmniBrowserLogicTest {

    @Test
    fun normalizeUrl_upgradesBareDomainToHttps() {
        val result = WebViewEngineController.normalizeInputToUrl("wikipedia.org", SearchEngine.DUCKDUCKGO)
        assertEquals("https://wikipedia.org", result)
    }

    @Test
    fun normalizeUrl_preservesExplicitHttp() {
        val result = WebViewEngineController.normalizeInputToUrl("http://example.org/test", SearchEngine.GOOGLE)
        assertEquals("http://example.org/test", result)
    }

    @Test
    fun normalizeUrl_turnsSearchQueryIntoEngineUrl() {
        val result = WebViewEngineController.normalizeInputToUrl("android tablets", SearchEngine.DUCKDUCKGO)
        assertTrue(result.startsWith("https://duckduckgo.com/?q="))
        assertTrue(result.contains("android+tablets"))
    }

    @Test
    fun trackerBlocklist_blocksKnownTrackersAndAllowsNormalSites() {
        assertTrue(TrackerBlocklist.isTrackerUrl("https://www.google-analytics.com/analytics.js"))
        assertTrue(TrackerBlocklist.isTrackerUrl("https://sub.doubleclick.net/pixel"))
        assertFalse(TrackerBlocklist.isTrackerUrl("https://en.wikipedia.org/wiki/Android"))
    }

    @Test
    fun downloadHelper_flagsRiskyFileExtensions() {
        assertTrue(DownloadHelper.isPotentiallyRiskyFile("installer.apk"))
        assertTrue(DownloadHelper.isPotentiallyRiskyFile("script.sh"))
        assertFalse(DownloadHelper.isPotentiallyRiskyFile("manual.pdf"))
        assertFalse(DownloadHelper.isPotentiallyRiskyFile("photo.png"))
    }

    @Test
    fun browserModes_allEightModesAndHonestEngineDisclosurePresent() {
        assertEquals(8, BrowserMode.entries.size)
        assertTrue(BrowserMode.DUCKDUCKGO.defaultPrivate)
        assertTrue(BrowserEngineRegistry.activeEngine.isAvailable)
        assertEquals("Android System WebView", BrowserEngineRegistry.activeEngine.displayName)
    }
}
