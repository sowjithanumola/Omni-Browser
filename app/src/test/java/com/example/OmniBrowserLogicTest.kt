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

    @Test
    fun upgradeHttpToHttps_handlesMixedCaseAndPreservesHttps() {
        assertEquals("https://example.org/path", WebViewEngineController.upgradeHttpToHttps("HTTP://example.org/path"))
        assertEquals("https://example.org/a", WebViewEngineController.upgradeHttpToHttps("http://example.org/a"))
        assertEquals("https://example.org/b", WebViewEngineController.upgradeHttpToHttps("https://example.org/b"))
        assertEquals("omni://home", WebViewEngineController.upgradeHttpToHttps("omni://home"))
    }

    @Test
    fun isHttpOrHttpsUrl_trimsAndValidatesScheme() {
        assertTrue(DownloadHelper.isHttpOrHttpsUrl("https://example.com/file.pdf"))
        assertTrue(DownloadHelper.isHttpOrHttpsUrl("  HTTP://EXAMPLE.COM/archive.zip  "))
        assertFalse(DownloadHelper.isHttpOrHttpsUrl("data:text/html,<script>alert(1)</script>"))
        assertFalse(DownloadHelper.isHttpOrHttpsUrl("file:///etc/passwd"))
        assertFalse(DownloadHelper.isHttpOrHttpsUrl("javascript:void(0)"))
        assertFalse(DownloadHelper.isHttpOrHttpsUrl("   "))
    }

    @Test
    fun extractDisplayHost_handlesHomeAndStandardUrls() {
        assertEquals("New tab", WebViewEngineController.extractDisplayHost("omni://home"))
        assertEquals("New tab", WebViewEngineController.extractDisplayHost(""))
        assertEquals("example.org", WebViewEngineController.extractDisplayHost("https://www.example.org/page"))
        assertEquals("sub.domain.org", WebViewEngineController.extractDisplayHost("http://sub.domain.org:8080/x"))
    }

    @Test
    fun fileCategoryLabel_supportsCommonMediaFormats() {
        assertEquals("Image", DownloadHelper.fileCategoryLabel("application/octet-stream", "photo.jpeg"))
        assertEquals("Image", DownloadHelper.fileCategoryLabel("application/octet-stream", "banner.WEBP"))
        assertEquals("Video", DownloadHelper.fileCategoryLabel("application/octet-stream", "clip.webm"))
        assertEquals("Audio", DownloadHelper.fileCategoryLabel("application/octet-stream", "track.wav"))
    }
}
