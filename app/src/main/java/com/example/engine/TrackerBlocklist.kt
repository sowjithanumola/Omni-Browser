package com.example.engine

import java.net.URI
import java.util.Locale

/**
 * Compact host-based tracker and ad filter applied when Tracking Protection is active.
 */
object TrackerBlocklist {
    private val blockedHosts = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "google-analytics.com",
        "googletagmanager.com",
        "adservice.google.com",
        "connect.facebook.net",
        "analytics.tiktok.com",
        "ads-twitter.com",
        "scorecardresearch.com",
        "quantserve.com",
        "taboola.com",
        "outbrain.com",
        "criteo.com",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "hotjar.com",
        "mixpanel.com",
        "amplitude.com",
        "branch.io",
        "appsflyer.com",
        "adjust.com",
        "chartbeat.com",
        "segment.io",
        "fullstory.com",
        "mouseflow.com",
        "clarity.ms",
        "bat.bing.com",
        "adnxs.com",
        "casalemedia.com",
        "advertising.com",
        "moatads.com"
    )

    fun isTrackerUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val host = try {
            URI(url).host?.lowercase(Locale.ROOT) ?: return false
        } catch (_: Exception) {
            return false
        }
        return blockedHosts.any { blocked -> host == blocked || host.endsWith(".$blocked") }
    }
}
