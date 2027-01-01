package com.example.engine

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.View
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.SearchEngine
import java.io.ByteArrayInputStream
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class WebViewCallbacks(
    val onPageStarted: (tabId: String, url: String) -> Unit,
    val onPageFinished: (tabId: String, url: String, title: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    val onTitleChanged: (tabId: String, title: String) -> Unit,
    val onIconReceived: (tabId: String, icon: Bitmap) -> Unit,
    val onProgressChanged: (tabId: String, progress: Int) -> Unit,
    val onTrackerBlocked: (tabId: String) -> Unit,
    val onDownloadRequested: (tabId: String, url: String, userAgent: String, contentDisposition: String, mimeType: String, contentLength: Long) -> Unit,
    val onSslErrorPrompt: (tabId: String, host: String, onProceed: () -> Unit, onCancel: () -> Unit) -> Unit,
    val onPermissionPrompt: (tabId: String, origin: String, resources: List<String>, onGrant: () -> Unit, onDeny: () -> Unit) -> Unit,
    val onPageLoadError: (tabId: String, description: String) -> Unit,
    val onOpenNewTabRequest: (url: String) -> Unit,
    val onHttpsBlocked: (tabId: String, attemptedUrl: String) -> Unit
)

data class TabEngineConfig(
    val isPrivate: Boolean,
    val trackingProtection: Boolean,
    val blockThirdPartyCookies: Boolean,
    val httpsOnly: Boolean,
    val javaScriptEnabled: Boolean,
    val desktopUserAgent: Boolean
)

/**
 * Manages real Android WebView instances across tabs with pooling, background suspension,
 * thread-safe tracker blocking, cookie/privacy controls, and download interception.
 */
class WebViewEngineController(
    private val context: Context,
    private val callbacks: WebViewCallbacks
) : BrowserEngineActions {

    private val webViews = LinkedHashMap<String, WebView>(8, 0.75f, true)
    private val tabConfigs = ConcurrentHashMap<String, TabEngineConfig>()
    private val suspendedTabs = mutableSetOf<String>()

    private val desktopUa =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    fun getOrCreateWebView(
        tabId: String,
        initialUrl: String?,
        config: TabEngineConfig,
        maxActiveWebViews: Int,
        protectedTabIds: Set<String> = emptySet()
    ): WebView {
        val existing = webViews[tabId]
        if (existing != null) {
            applyConfig(tabId, existing, config)
            if (suspendedTabs.remove(tabId)) {
                existing.onResume()
            }
            if (!initialUrl.isNullOrBlank() && !initialUrl.startsWith("omni://") && existing.url.isNullOrBlank()) {
                existing.loadUrl(initialUrl)
            }
            return existing
        }

        evictIfNeeded(maxActiveWebViews, protectedTabIds + tabId)

        val webView = createConfiguredWebView(tabId, config)
        webViews[tabId] = webView
        suspendedTabs.remove(tabId)

        if (!initialUrl.isNullOrBlank() && !initialUrl.startsWith("omni://")) {
            webView.loadUrl(initialUrl)
        }
        return webView
    }

    fun getExistingWebView(tabId: String): WebView? = webViews[tabId]

    fun captureTabPreview(tabId: String): Bitmap? {
        val view = webViews[tabId] ?: return null
        if (view.width <= 0 || view.height <= 0) return null
        return try {
            val targetW = 360
            val aspect = view.height.toFloat() / view.width.toFloat()
            val targetH = (targetW * aspect).toInt().coerceIn(180, 320)
            val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565)
            val canvas = android.graphics.Canvas(bitmap)
            val scaleX = targetW.toFloat() / view.width.toFloat()
            val scaleY = targetH.toFloat() / view.height.toFloat()
            canvas.scale(scaleX, scaleY)
            view.draw(canvas)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    fun isSuspended(tabId: String): Boolean = suspendedTabs.contains(tabId)

    fun suspendInactiveTabs(activeTabIds: Set<String>) {
        webViews.forEach { (id, view) ->
            if (id in activeTabIds) {
                if (suspendedTabs.remove(id)) {
                    view.onResume()
                }
            } else if (suspendedTabs.add(id)) {
                view.onPause()
            }
        }
    }

    fun evictIfNeeded(maxActiveWebViews: Int, protectedTabIds: Set<String> = emptySet()) {
        while (webViews.size >= maxActiveWebViews && webViews.isNotEmpty()) {
            val candidate = webViews.entries.firstOrNull { it.key !in protectedTabIds }?.key ?: break
            destroyTab(candidate, clearPrivateState = tabConfigs[candidate]?.isPrivate == true)
            suspendedTabs.add(candidate)
        }
    }

    fun updateAllConfigs(configProvider: (tabId: String) -> TabEngineConfig?) {
        webViews.forEach { (id, view) ->
            val cfg = configProvider(id) ?: return@forEach
            applyConfig(id, view, cfg)
        }
    }

    fun destroyTab(tabId: String, clearPrivateState: Boolean) {
        val view = webViews.remove(tabId)
        tabConfigs.remove(tabId)
        suspendedTabs.remove(tabId)
        if (view != null) {
            view.stopLoading()
            if (clearPrivateState) {
                view.clearHistory()
                view.clearFormData()
                view.clearCache(true)
            }
            view.loadUrl("about:blank")
            view.removeAllViews()
            view.destroy()
        }
        syncGlobalCookiePolicy()
    }

    fun destroyAll() {
        val keys = webViews.keys.toList()
        keys.forEach { destroyTab(it, clearPrivateState = false) }
    }

    fun clearAllBrowsingCacheAndCookies(clearCookies: Boolean, clearCache: Boolean, clearFormData: Boolean) {
        if (clearCookies) {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
            WebStorage.getInstance().deleteAllData()
        }
        webViews.values.forEach { view ->
            if (clearCache) view.clearCache(true)
            if (clearFormData) view.clearFormData()
            view.clearHistory()
        }
    }

    override fun loadUrl(tabId: String, url: String) {
        webViews[tabId]?.let { view ->
            if (suspendedTabs.remove(tabId)) view.onResume()
            view.loadUrl(url)
        }
    }

    override fun goBack(tabId: String) {
        webViews[tabId]?.takeIf { it.canGoBack() }?.goBack()
    }

    override fun goForward(tabId: String) {
        webViews[tabId]?.takeIf { it.canGoForward() }?.goForward()
    }

    override fun reload(tabId: String) {
        webViews[tabId]?.reload()
    }

    override fun stopLoading(tabId: String) {
        webViews[tabId]?.stopLoading()
    }

    override fun findInPage(tabId: String, query: String) {
        if (query.isBlank()) {
            clearFind(tabId)
        } else {
            webViews[tabId]?.findAllAsync(query)
        }
    }

    override fun clearFind(tabId: String) {
        webViews[tabId]?.clearMatches()
    }

    override fun findNext(tabId: String, forward: Boolean) {
        webViews[tabId]?.findNext(forward)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createConfiguredWebView(tabId: String, initialConfig: TabEngineConfig): WebView {
        val webView = WebView(context).apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isFocusable = true
            isFocusableInTouchMode = true
        }
        applyConfig(tabId, webView, initialConfig)

        webView.setDownloadListener { url, userAgent, contentDisposition, mimeType, contentLength ->
            callbacks.onDownloadRequested(tabId, url, userAgent, contentDisposition, mimeType, contentLength)
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                // Read config from ConcurrentHashMap instead of view.tag to stay thread-safe.
                val cfg = tabConfigs[tabId] ?: initialConfig
                if (cfg.trackingProtection && request != null && !request.isForMainFrame) {
                    if (TrackerBlocklist.isTrackerUrl(request.url?.toString())) {
                        callbacks.onTrackerBlocked(tabId)
                        return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                    }
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val targetUri = request?.url ?: return false
                val scheme = targetUri.scheme?.lowercase(Locale.ROOT) ?: return false
                val cfg = tabConfigs[tabId] ?: initialConfig
                if (scheme == "http" && cfg.httpsOnly) {
                    val upgraded = targetUri.buildUpon().scheme("https").build().toString()
                    callbacks.onHttpsBlocked(tabId, upgraded)
                    view?.loadUrl(upgraded)
                    return true
                }
                // Block non-web schemes (javascript:, file:, intent:, data:) at top level.
                return scheme != "http" && scheme != "https" && scheme != "about"
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                if (!url.isNullOrBlank() && url != "about:blank") {
                    callbacks.onPageStarted(tabId, url)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (!url.isNullOrBlank() && url != "about:blank") {
                    callbacks.onPageFinished(
                        tabId,
                        url,
                        view?.title.orEmpty(),
                        view?.canGoBack() ?: false,
                        view?.canGoForward() ?: false
                    )
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    callbacks.onPageLoadError(tabId, error?.description?.toString() ?: "Unable to load page")
                }
            }

            override fun onReceivedSslError(
                view: WebView?,
                handler: SslErrorHandler?,
                error: SslError?
            ) {
                val host = error?.url?.let { runCatching { URI(it).host }.getOrNull() } ?: "this site"
                callbacks.onSslErrorPrompt(
                    tabId,
                    host,
                    { handler?.proceed() },
                    { handler?.cancel() }
                )
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                    callbacks.onTitleChanged(tabId, title)
                }
            }

            override fun onReceivedIcon(view: WebView?, icon: Bitmap?) {
                if (icon != null) {
                    callbacks.onIconReceived(tabId, icon)
                }
            }

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                callbacks.onProgressChanged(tabId, newProgress)
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                val hitResult = view?.hitTestResult
                val targetUrl = hitResult?.extra
                if (!targetUrl.isNullOrBlank()) {
                    callbacks.onOpenNewTabRequest(targetUrl)
                    return false
                }
                if (view != null && isUserGesture) {
                    val hrefMsg = Handler(Looper.getMainLooper()) { msg ->
                        val url = msg.data?.getString("url")
                        if (!url.isNullOrBlank()) {
                            callbacks.onOpenNewTabRequest(url)
                        }
                        true
                    }.obtainMessage()
                    view.requestFocusNodeHref(hrefMsg)
                }
                return false
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                callbacks.onPermissionPrompt(
                    tabId,
                    origin ?: "This website",
                    listOf("Location"),
                    { callback?.invoke(origin, true, false) },
                    { callback?.invoke(origin, false, false) }
                )
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                if (request == null) return
                val labels = request.resources.map { res ->
                    when (res) {
                        PermissionRequest.RESOURCE_VIDEO_CAPTURE -> "Camera"
                        PermissionRequest.RESOURCE_AUDIO_CAPTURE -> "Microphone"
                        PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID -> "Protected Media"
                        else -> res
                    }
                }
                callbacks.onPermissionPrompt(
                    tabId,
                    request.origin?.host ?: "This website",
                    labels,
                    { request.grant(request.resources) },
                    { request.deny() }
                )
            }
        }

        return webView
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun applyConfig(tabId: String, webView: WebView, config: TabEngineConfig) {
        tabConfigs[tabId] = config
        webView.settings.apply {
            javaScriptEnabled = config.javaScriptEnabled
            domStorageEnabled = !config.isPrivate
            databaseEnabled = !config.isPrivate
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = config.desktopUserAgent
            loadWithOverviewMode = config.desktopUserAgent
            setSupportZoom(true)
            setSupportMultipleWindows(true)
            mediaPlaybackRequiresUserGesture = true
            mixedContentMode = if (config.httpsOnly) {
                WebSettings.MIXED_CONTENT_NEVER_ALLOW
            } else {
                WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
            cacheMode = if (config.isPrivate) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
            allowFileAccess = false
            allowContentAccess = true
            userAgentString = if (config.desktopUserAgent) {
                desktopUa
            } else {
                WebSettings.getDefaultUserAgent(context)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                safeBrowsingEnabled = true
            }
        }
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptThirdPartyCookies(
            webView,
            !config.isPrivate && !config.blockThirdPartyCookies
        )
        syncGlobalCookiePolicy()
    }

    private fun syncGlobalCookiePolicy() {
        // CookieManager.setAcceptCookie is process-wide; only disable when every open WebView is private.
        val hasRegularWebView = tabConfigs.values.any { !it.isPrivate }
        val allowCookies = hasRegularWebView || tabConfigs.isEmpty()
        CookieManager.getInstance().setAcceptCookie(allowCookies)
    }

    companion object {
        fun normalizeInputToUrl(rawInput: String, searchEngine: SearchEngine): String {
            val trimmed = rawInput.trim()
            if (trimmed.isEmpty()) return "omni://home"
            if (trimmed == "omni://home") return trimmed
            if (trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.startsWith("http://", ignoreCase = true)
            ) {
                return trimmed
            }
            val looksLikeHost = !trimmed.contains(' ') &&
                trimmed.contains('.') &&
                !trimmed.startsWith(".") &&
                !trimmed.endsWith(".")
            return if (looksLikeHost) {
                "https://$trimmed"
            } else {
                val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
                String.format(searchEngine.searchUrlTemplate, encoded)
            }
        }

        fun upgradeHttpToHttps(url: String): String {
            return if (url.startsWith("http://", ignoreCase = true)) {
                "https://" + url.substring(7)
            } else {
                url
            }
        }

        fun extractDisplayHost(url: String): String {
            if (url.isBlank() || url == "omni://home") return "New tab"
            return try {
                val uri = URI(url)
                uri.host?.removePrefix("www.") ?: url
            } catch (_: Exception) {
                url
            }
        }
    }
}
