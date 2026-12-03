package akari.feature.webintelligence

import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import android.annotation.SuppressLint
import android.content.Context
import android.net.http.SslError
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.net.URI
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

data class DomSnapshot(
    val finalUrl: String,
    val html: String,
    val imageUrls: List<String>,
    val title: String,
)

data class HybridFetchResult(
    val finalUrl: String,
    val html: String,
    val usedWebViewFallback: Boolean,
    val imageUrls: List<String>,
    val report: WebStructureReport,
)

/**
 * Hardened single-shot JavaScript bridge used exclusively by [WebViewCompatibilityEngine].
 * Enforces payload cap, JSON validation, SSRF URL verification, and host origin matching.
 */
class AkariDomBridge(
    private val expectedHost: String,
    private val allowPrivateLan: Boolean = false,
    private val maxPayloadBytes: Int = MAX_BRIDGE_PAYLOAD_BYTES,
    private val onResult: (Result<DomSnapshot>) -> Unit,
) {
    private val consumed = AtomicBoolean(false)

    fun hasConsumed(): Boolean = consumed.get()

    @JavascriptInterface
    fun submitDomSnapshot(jsonPayload: String?) {
        if (!consumed.compareAndSet(false, true)) return

        if (jsonPayload.isNullOrBlank()) {
            onResult(Result.failure(IllegalArgumentException("DOM bridge received empty payload.")))
            return
        }
        if (jsonPayload.length > maxPayloadBytes) {
            onResult(Result.failure(SecurityException("DOM bridge payload exceeded $maxPayloadBytes byte cap.")))
            return
        }

        val parsed = runCatching {
            val obj = JSONObject(jsonPayload)
            val snapshotUrl = obj.optString("url").trim()
            val check = NetworkSecurityUtils.validatePublicHttpsUrl(
                rawUrl = snapshotUrl,
                allowPrivateLanForSelfHosted = allowPrivateLan,
            )
            val validUrl = when (check) {
                is UrlValidationResult.Valid -> check.normalizedUrl
                is UrlValidationResult.Rejected -> throw SecurityException("DOM bridge URL rejected: ${check.reason}")
            }
            val actualHost = URI(validUrl).host?.lowercase().orEmpty()
            val expectedNormalized = expectedHost.trim().lowercase()
            val hostMatches = actualHost == expectedNormalized ||
                actualHost.endsWith(".$expectedNormalized")
            if (expectedNormalized.isNotBlank() && !hostMatches) {
                throw SecurityException("DOM bridge host mismatch: expected '$expectedNormalized' got '$actualHost'.")
            }

            val html = obj.optString("html")
            if (html.isBlank()) {
                throw IllegalArgumentException("DOM snapshot contained empty HTML.")
            }

            val imagesArr = obj.optJSONArray("imageUrls")
            val validImages = buildList {
                if (imagesArr != null) {
                    val cap = minOf(imagesArr.length(), 200)
                    for (i in 0 until cap) {
                        val candidate = imagesArr.optString(i).trim()
                        val imgCheck = NetworkSecurityUtils.validatePublicHttpsUrl(
                            rawUrl = candidate,
                            allowPrivateLanForSelfHosted = allowPrivateLan,
                        )
                        if (imgCheck is UrlValidationResult.Valid) {
                            add(imgCheck.normalizedUrl)
                        }
                    }
                }
            }.distinct()

            DomSnapshot(
                finalUrl = validUrl,
                html = html,
                imageUrls = validImages,
                title = obj.optString("title").trim(),
            )
        }
        onResult(parsed)
    }

    companion object {
        const val BRIDGE_NAME = "AkariDomBridge"
        const val MAX_BRIDGE_PAYLOAD_BYTES = 2_000_000
    }
}

/**
 * Controlled WebView fallback engine (Architecture Option C).
 * Strictly limited to headless DOM extraction for JS-hydrated SPAs and lazy-loaded reader pages.
 */
class WebViewCompatibilityEngine(
    private val appContext: Context,
    private val analyzer: WebIntelligenceAnalyzer = WebIntelligenceAnalyzer(),
) {

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    suspend fun fetchDomWithWebView(
        url: String,
        allowPrivateLan: Boolean = false,
        scrollForLazyImages: Boolean = true,
        timeoutMs: Long = 10_000L,
    ): Result<DomSnapshot> {
        val urlCheck = NetworkSecurityUtils.validatePublicHttpsUrl(
            rawUrl = url,
            allowPrivateLanForSelfHosted = allowPrivateLan,
        )
        val validUrl = when (urlCheck) {
            is UrlValidationResult.Valid -> urlCheck.normalizedUrl
            is UrlValidationResult.Rejected -> return Result.failure(SecurityException(urlCheck.reason))
        }
        val expectedHost = runCatching { URI(validUrl).host?.lowercase().orEmpty() }.getOrDefault("")

        return runCatching {
            withTimeout(timeoutMs) {
                withContext(Dispatchers.Main) {
                    suspendCancellableCoroutine<Result<DomSnapshot>> { cont ->
                        var webView: WebView? = null
                        val finished = AtomicBoolean(false)

                        fun finishOnce(result: Result<DomSnapshot>) {
                            if (finished.compareAndSet(false, true)) {
                                destroyWebViewSafely(webView)
                                webView = null
                                if (cont.isActive) cont.resume(result)
                            }
                        }

                        val bridge = AkariDomBridge(
                            expectedHost = expectedHost,
                            allowPrivateLan = allowPrivateLan,
                        ) { snapResult ->
                            finishOnce(snapResult)
                        }

                        val created = WebView(appContext).apply {
                            configureEphemeralDomSettings(this)
                            addJavascriptInterface(bridge, AkariDomBridge.BRIDGE_NAME)
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean {
                                    val next = request?.url?.toString().orEmpty()
                                    val check = NetworkSecurityUtils.validatePublicHttpsUrl(
                                        rawUrl = next,
                                        allowPrivateLanForSelfHosted = allowPrivateLan,
                                    )
                                    return check is UrlValidationResult.Rejected
                                }

                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): WebResourceResponse? {
                                    val reqUrl = request?.url?.toString().orEmpty()
                                    val check = NetworkSecurityUtils.validatePublicHttpsUrl(
                                        rawUrl = reqUrl,
                                        allowPrivateLanForSelfHosted = allowPrivateLan,
                                    )
                                    if (check is UrlValidationResult.Rejected) {
                                        return WebResourceResponse(
                                            "text/plain",
                                            "utf-8",
                                            ByteArrayInputStream(ByteArray(0)),
                                        )
                                    }
                                    return null
                                }

                                override fun onReceivedSslError(
                                    view: WebView?,
                                    handler: SslErrorHandler?,
                                    error: SslError?,
                                ) {
                                    handler?.cancel()
                                    finishOnce(Result.failure(SecurityException("SSL certificate error blocked during WebView fallback.")))
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?,
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        val msg = error?.description?.toString()?.ifBlank { "WebView load failed" }
                                            ?: "WebView load failed"
                                        finishOnce(Result.failure(IllegalStateException(msg)))
                                    }
                                }

                                override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                                    if (view == null || finished.get()) return
                                    val script = buildExtractionScript(scrollForLazyImages)
                                    view.evaluateJavascript(script, null)
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?,
                                ): Boolean {
                                    finishOnce(
                                        Result.failure(
                                            IllegalStateException("WebView renderer process terminated during DOM fallback."),
                                        ),
                                    )
                                    return true
                                }
                            }
                        }
                        webView = created
                        cont.invokeOnCancellation {
                            destroyWebViewSafely(webView)
                            webView = null
                        }
                        created.loadUrl(validUrl)
                    }.getOrThrow()
                }
            }
        }
    }

    suspend fun fetchHybridHtml(
        url: String,
        nativeFetcher: suspend (String) -> String,
        forceWebViewFallback: Boolean = false,
        allowPrivateLan: Boolean = false,
    ): Result<HybridFetchResult> {
        val urlCheck = NetworkSecurityUtils.validatePublicHttpsUrl(
            rawUrl = url,
            allowPrivateLanForSelfHosted = allowPrivateLan,
        )
        val validUrl = when (urlCheck) {
            is UrlValidationResult.Valid -> urlCheck.normalizedUrl
            is UrlValidationResult.Rejected -> return Result.failure(SecurityException(urlCheck.reason))
        }

        if (!forceWebViewFallback) {
            val nativeRes = runCatching { nativeFetcher(validUrl) }
            if (nativeRes.isSuccess) {
                val html = nativeRes.getOrThrow()
                val report = analyzer.analyzeHtml(validUrl, html)
                if (!report.requiresWebViewFallback) {
                    return Result.success(
                        HybridFetchResult(
                            finalUrl = validUrl,
                            html = html,
                            usedWebViewFallback = false,
                            imageUrls = report.extractedImageUrls,
                            report = report,
                        ),
                    )
                }
            }
        }

        val wvRes = fetchDomWithWebView(
            url = validUrl,
            allowPrivateLan = allowPrivateLan,
            scrollForLazyImages = true,
        )
        return wvRes.map { snap ->
            val report = analyzer.analyzeHtml(snap.finalUrl, snap.html)
            val mergedImages = (snap.imageUrls + report.extractedImageUrls).distinct()
            HybridFetchResult(
                finalUrl = snap.finalUrl,
                html = snap.html,
                usedWebViewFallback = true,
                imageUrls = mergedImages,
                report = report.copy(extractedImageUrls = mergedImages),
            )
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureEphemeralDomSettings(webView: WebView) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            setGeolocationEnabled(false)
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            safeBrowsingEnabled = true
            cacheMode = WebSettings.LOAD_NO_CACHE
        }
        runCatching {
            CookieManager.getInstance().apply {
                setAcceptCookie(false)
                setAcceptThirdPartyCookies(webView, false)
            }
        }
    }

    private fun buildExtractionScript(scroll: Boolean): String = """
        (function() {
            try {
                if ($scroll && document.body) {
                    window.scrollTo(0, document.body.scrollHeight || 0);
                }
                setTimeout(function() {
                    try {
                        var imgs = [];
                        var nodes = document.querySelectorAll('img');
                        for (var i = 0; i < nodes.length && imgs.length < 200; i++) {
                            var n = nodes[i];
                            var cand = n.currentSrc || n.getAttribute('src') || n.getAttribute('data-src') || n.getAttribute('data-lazy-src') || n.getAttribute('data-original') || '';
                            if (cand && cand.indexOf('https://') === 0) {
                                imgs.push(cand);
                            }
                        }
                        var payload = JSON.stringify({
                            url: location.href,
                            title: document.title || '',
                            html: document.documentElement ? document.documentElement.outerHTML : '',
                            imageUrls: imgs
                        });
                        if (window.${AkariDomBridge.BRIDGE_NAME}) {
                            window.${AkariDomBridge.BRIDGE_NAME}.submitDomSnapshot(payload);
                        }
                    } catch (e) {}
                }, ${if (scroll) 350 else 100});
            } catch (e) {}
        })();
    """.trimIndent()
}
