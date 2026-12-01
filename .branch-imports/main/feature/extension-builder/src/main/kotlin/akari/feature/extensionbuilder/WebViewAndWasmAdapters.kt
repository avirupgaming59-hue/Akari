package akari.feature.extensionbuilder

import android.annotation.SuppressLint
import android.content.Context
import android.net.http.SslError
import android.os.Build
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import akari.core.media.CatalogMediaItem
import akari.core.media.CatalogSeriesDetail
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.core.media.RuntimeKind
import akari.feature.webintelligence.destroyWebViewSafely
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayInputStream
import java.io.File
import kotlin.coroutines.resume

class IsolatedWebViewRuntimeAdapter(
    private val appContext: Context,
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
    private val domFallback: DeclarativeJsoupRuntimeAdapter,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "isolated_webview"
    override val kind = RuntimeKind.ISOLATED_WEBVIEW

    override suspend fun initialize(): Result<String> = withContext(Dispatchers.Main) {
        runCatching {
            val isRobolectric = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
            val pkg = runCatching { WebViewCompat.getCurrentWebViewPackage(appContext) }.getOrNull()
            if (!isRobolectric && pkg == null) {
                error("No Android System WebView provider is available on this device.")
            }
            val safeBrowsing = WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)
            val wv = WebView(appContext)
            configureHardenedSettings(wv)
            destroyWebViewSafely(wv)
            val providerLabel = pkg?.let { "${it.packageName} ${it.versionName.orEmpty()}".trim() } ?: "Robolectric-WebView"
            "Isolated WebView ready ($providerLabel, SafeBrowsing=$safeBrowsing, file/storage/cookies disabled)"
        }
    }

    override suspend fun verifyHealth(): Result<String> = initialize()

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureHardenedSettings(webView: WebView) {
        webView.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = false
            domStorageEnabled = false
            databaseEnabled = false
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
        runCatching {
            webView.clearCache(true)
            webView.clearHistory()
            webView.clearFormData()
        }
    }

    suspend fun evaluateInIsolatedWebView(htmlBody: String, jsExpression: String): Result<String> = runCatching {
        withTimeout(6_000L) {
            withContext(Dispatchers.Main) {
                val inner = suspendCancellableCoroutine<Result<String>> { cont ->
                    val webView = WebView(appContext).apply {
                        configureHardenedSettings(this)
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?) = true

                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?,
                            ): WebResourceResponse? {
                                val reqUrl = request?.url?.toString().orEmpty()
                                if (reqUrl == SANDBOX_ORIGIN) return null
                                // Block all external subresource requests from untrusted HTML
                                return WebResourceResponse(
                                    "text/plain",
                                    "utf-8",
                                    ByteArrayInputStream(ByteArray(0)),
                                )
                            }

                            override fun onReceivedSslError(
                                view: WebView?,
                                handler: SslErrorHandler?,
                                error: SslError?,
                            ) {
                                handler?.cancel()
                                destroyWebViewSafely(view)
                                if (cont.isActive) {
                                    cont.resume(Result.failure(SecurityException("SSL certificate error blocked in isolated WebView.")))
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                if (view == null) {
                                    if (cont.isActive) cont.resume(Result.failure(IllegalStateException("WebView destroyed before page finish.")))
                                    return
                                }
                                view.evaluateJavascript(jsExpression) { res ->
                                    destroyWebViewSafely(view)
                                    if (cont.isActive) cont.resume(Result.success(res.orEmpty()))
                                }
                            }

                            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                                val crashed = detail?.didCrash() ?: true
                                destroyWebViewSafely(view)
                                if (cont.isActive) {
                                    cont.resume(
                                        Result.failure(
                                            IllegalStateException("Isolated WebView renderer process terminated (didCrash=$crashed)."),
                                        ),
                                    )
                                }
                                return true
                            }
                        }
                    }
                    cont.invokeOnCancellation { destroyWebViewSafely(webView) }
                    // Strict CSP blocks inline <script> inside untrusted htmlBody; only trusted host evaluateJavascript runs.
                    val sanitizedHtml = htmlBody.replace(Regex("</script", RegexOption.IGNORE_CASE), "<\\/script")
                    val cspDoc = """
                        <!doctype html><html><head>
                        <meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'none'; style-src 'unsafe-inline';">
                        </head><body>$sanitizedHtml</body></html>
                    """.trimIndent()
                    webView.loadDataWithBaseURL(SANDBOX_ORIGIN, cspDoc, "text/html", "UTF-8", null)
                }
                inner.getOrThrow()
            }
        }
    }

    override suspend fun search(
        manifest: ExtensionManifest,
        query: String,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val searchUrl = domFallback.buildSearchUrl(manifest, query)
        val html = sandbox.fetchBoundedText(manifest, searchUrl)
        return domFallback.parseCatalogFromHtml(manifest, html, searchUrl, preferredMediaType)
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem> =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        domFallback.fetchDetails(manifest, item)

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        domFallback.extractContentPreview(manifest, chapterUrl)

    companion object {
        private const val SANDBOX_ORIGIN = "https://sandbox.akari.invalid/"
    }
}

data class WasmInspectionResult(
    val validHeader: Boolean,
    val wasmVersion: Int,
    val sizeBytes: Int,
    val sectionIds: List<Int>,
    val importModules: List<String>,
    val summary: String,
)

class WasmSandboxRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "wasm_sandbox_bridge"
    override val kind = RuntimeKind.WASM_SANDBOX_BRIDGE

    override suspend fun initialize(): Result<String> = verifyHealth()

    override suspend fun verifyHealth(): Result<String> = runCatching {
        val validMinimal = byteArrayOf(0x00, 0x61, 0x73, 0x6D, 0x01, 0x00, 0x00, 0x00)
        val invalidZip = byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x00, 0x00, 0x00, 0x00)
        check(validateWasmHeader(validMinimal)) { "Valid WASM header self-test failed" }
        check(!validateWasmHeader(invalidZip)) { "Invalid WASM header rejection self-test failed" }
        val inspection = inspectWasmModule(validMinimal)
        check(inspection.validHeader && inspection.wasmVersion == 1) { "WASM section inspector self-test failed" }
        "WASM binary validator verified (validation-only; in-app WASI/Aidoku execution unsupported)."
    }

    fun validateWasmHeader(bytes: ByteArray): Boolean =
        bytes.size in 8..MAX_WASM_BYTES &&
            bytes[0] == 0x00.toByte() &&
            bytes[1] == 0x61.toByte() &&
            bytes[2] == 0x73.toByte() &&
            bytes[3] == 0x6D.toByte() &&
            bytes[4] == 0x01.toByte() &&
            bytes[5] == 0x00.toByte() &&
            bytes[6] == 0x00.toByte() &&
            bytes[7] == 0x00.toByte()

    fun inspectWasmModule(bytes: ByteArray): WasmInspectionResult {
        if (!validateWasmHeader(bytes)) {
            return WasmInspectionResult(
                validHeader = false,
                wasmVersion = -1,
                sizeBytes = bytes.size,
                sectionIds = emptyList(),
                importModules = emptyList(),
                summary = "Invalid WASM magic/version header or exceeds 8 MB cap.",
            )
        }
        val sections = mutableListOf<Int>()
        val imports = mutableListOf<String>()
        var offset = 8
        while (offset < bytes.size) {
            val sectionId = bytes[offset].toInt() and 0xFF
            offset++
            val (sectionLen, nextOffset) = readVarUInt32(bytes, offset) ?: break
            offset = nextOffset
            if (sectionLen < 0 || offset + sectionLen > bytes.size) break
            sections += sectionId
            if (sectionId == 2) {
                parseImportModuleNames(bytes, offset, offset + sectionLen, imports)
            }
            offset += sectionLen
        }
        val hostNote = if (imports.isNotEmpty()) {
            "Requires external host imports: ${imports.distinct().joinToString()}"
        } else {
            "No external import table detected"
        }
        return WasmInspectionResult(
            validHeader = true,
            wasmVersion = 1,
            sizeBytes = bytes.size,
            sectionIds = sections,
            importModules = imports.distinct(),
            summary = "WASM v1 (${bytes.size} bytes, ${sections.size} sections). $hostNote. Validation-only in AKARI.",
        )
    }

    private fun parseImportModuleNames(bytes: ByteArray, start: Int, end: Int, out: MutableList<String>) {
        var pos = start
        val (count, afterCount) = readVarUInt32(bytes, pos) ?: return
        pos = afterCount
        val capped = count.coerceAtMost(128)
        for (i in 0 until capped) {
            val (modLen, afterModLen) = readVarUInt32(bytes, pos) ?: return
            pos = afterModLen
            if (modLen < 0 || pos + modLen > end) return
            val modName = String(bytes, pos, modLen, Charsets.UTF_8)
            out += modName
            pos += modLen
            val (fieldLen, afterFieldLen) = readVarUInt32(bytes, pos) ?: return
            pos = afterFieldLen
            if (fieldLen < 0 || pos + fieldLen >= end) return
            pos += fieldLen
            val kind = bytes[pos].toInt() and 0xFF
            pos++
            when (kind) {
                0 -> pos = readVarUInt32(bytes, pos)?.second ?: return // func typeidx
                1 -> { // table
                    if (pos + 2 > end) return
                    pos++
                    val flags = bytes[pos].toInt() and 0xFF
                    pos++
                    pos = readVarUInt32(bytes, pos)?.second ?: return
                    if ((flags and 1) == 1) pos = readVarUInt32(bytes, pos)?.second ?: return
                }
                2 -> { // mem
                    if (pos + 1 > end) return
                    val flags = bytes[pos].toInt() and 0xFF
                    pos++
                    pos = readVarUInt32(bytes, pos)?.second ?: return
                    if ((flags and 1) == 1) pos = readVarUInt32(bytes, pos)?.second ?: return
                }
                3 -> { // global
                    if (pos + 2 > end) return
                    pos += 2
                }
                else -> return
            }
        }
    }

    private fun readVarUInt32(bytes: ByteArray, start: Int): Pair<Int, Int>? {
        var result = 0
        var shift = 0
        var pos = start
        while (pos < bytes.size && shift < 35) {
            val b = bytes[pos].toInt() and 0xFF
            pos++
            result = result or ((b and 0x7F) shl shift)
            if ((b and 0x80) == 0) return result to pos
            shift += 7
        }
        return null
    }

    override suspend fun search(manifest: ExtensionManifest, query: String, preferredMediaType: MediaType): List<CatalogMediaItem> {
        val dir = sandbox.resolvePrivateStorageDir(manifest.id, manifest.version)
        val wasmFile = File(dir, "module.wasm")
        if (wasmFile.exists()) {
            val bytes = wasmFile.readBytes()
            val inspection = inspectWasmModule(bytes)
            if (!inspection.validHeader) {
                throw SecurityException("Invalid WASM binary in ${manifest.name}: ${inspection.summary}")
            }
        }
        throw UnsupportedOperationException(
            "In-app WASM/WASI execution is not supported (validation-only). Connect a Sumidoku companion server for Aidoku WASM execution.",
        )
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem> =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        throw UnsupportedOperationException("In-app WASM/WASI execution is not supported (validation-only).")

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        throw UnsupportedOperationException("In-app WASM/WASI execution is not supported (validation-only).")

    companion object {
        private const val MAX_WASM_BYTES = 8 * 1024 * 1024
    }
}
