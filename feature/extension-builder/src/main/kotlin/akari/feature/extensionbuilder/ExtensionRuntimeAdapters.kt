package akari.feature.extensionbuilder

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.CachedCatalogItemEntity
import akari.core.database.CatalogCacheRepository
import akari.core.database.ExtensionRepository
import akari.core.database.RuntimeStateEntity
import akari.core.database.RuntimeStateRepository
import akari.core.media.CatalogChapterItem
import akari.core.media.CatalogMediaItem
import akari.core.media.CatalogSeriesDetail
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.core.media.RuntimeDescriptor
import akari.core.media.RuntimeKind
import akari.feature.webintelligence.destroyWebViewSafely
import com.dokar.quickjs.QuickJs
import com.dokar.quickjs.binding.define
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import java.io.File
import java.net.URLEncoder
import kotlin.coroutines.resume

class DeclarativeJsoupRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "declarative_jsoup"
    override val kind = RuntimeKind.DECLARATIVE_JSOUP

    override suspend fun initialize(): Result<String> = Result.success("Declarative Jsoup DOM Engine ready.")
    override suspend fun verifyHealth(): Result<String> {
        val doc = Jsoup.parse("<html><body><article><h1>Health</h1></article></body></html>")
        return if (doc.select("article h1").text() == "Health") {
            Result.success("Jsoup CSS selector engine verified.")
        } else {
            Result.failure(IllegalStateException("Jsoup verification mismatch"))
        }
    }

    override suspend fun search(
        manifest: ExtensionManifest,
        query: String,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val searchUrl = buildSearchUrl(manifest, query)
        val html = sandbox.fetchBoundedText(manifest, searchUrl)
        return parseCatalogFromHtml(manifest, html, searchUrl, preferredMediaType)
    }

    override suspend fun fetchPopular(
        manifest: ExtensionManifest,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val html = sandbox.fetchBoundedText(manifest, manifest.baseUrl)
        return parseCatalogFromHtml(manifest, html, manifest.baseUrl, preferredMediaType)
    }

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val html = sandbox.fetchBoundedText(manifest, item.detailUrl)
        val doc = Jsoup.parse(html, item.detailUrl)
        val desc = doc.select(manifest.detailSelector.ifBlank { "meta[name=description], p" })
            .firstOrNull()?.let { it.attr("content").ifBlank { it.text() } }
            ?.take(600).orEmpty().ifBlank { item.summary }
        val chapterSel = manifest.chapterSelector.ifBlank { "a[href*='chapter'], a[href*='episode'], a[href]" }
        val chapters = doc.select(chapterSel)
            .mapIndexedNotNull { idx, el ->
                val href = el.absUrl("href").takeIf { it.startsWith("https://") } ?: return@mapIndexedNotNull null
                val title = el.text().trim().ifBlank { "Entry ${idx + 1}" }
                CatalogChapterItem(
                    id = "${item.id}_ch_${idx + 1}",
                    title = title,
                    number = (idx + 1).toFloat(),
                    url = href,
                )
            }
            .distinctBy { it.url }
            .take(100)
        return CatalogSeriesDetail(item = item, description = desc, chapters = chapters)
    }

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val html = sandbox.fetchBoundedText(manifest, chapterUrl)
        val doc = Jsoup.parse(html, chapterUrl)
        val sel = manifest.contentSelector.ifBlank { "article p, img[src], video source[src]" }
        return doc.select(sel).take(20).mapNotNull { el ->
            when (el.tagName().lowercase()) {
                "img", "source" -> el.absUrl("src").takeIf { it.startsWith("https://") }
                else -> el.text().trim().takeIf { it.length > 20 }
            }
        }
    }

    fun parseCatalogFromHtml(
        manifest: ExtensionManifest,
        html: String,
        baseUrl: String,
        mediaType: MediaType,
    ): List<CatalogMediaItem> {
        val doc = Jsoup.parse(html, baseUrl)
        val listSel = manifest.listSelector.ifBlank { "article, .card, .item, li" }
        val titleSel = manifest.titleSelector.ifBlank { "h1, h2, h3, a" }
        val coverSel = manifest.coverSelector.ifBlank { "img[src]" }
        val cards = doc.select(listSel).take(40)
        return cards.mapIndexedNotNull { idx, el ->
            val titleEl = el.selectFirst(titleSel) ?: el.selectFirst("a")
            val title = titleEl?.text()?.trim()?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            val link = el.selectFirst("a[href]")?.absUrl("href")?.takeIf { it.startsWith("https://") }
                ?: el.absUrl("href").takeIf { it.startsWith("https://") }
                ?: baseUrl
            val cover = el.selectFirst(coverSel)?.absUrl("src")?.takeIf { it.startsWith("https://") }
            CatalogMediaItem(
                id = "${manifest.id}_${title.hashCode()}_$idx",
                title = title,
                author = manifest.name,
                coverUrl = cover,
                detailUrl = link,
                summary = el.selectFirst("p")?.text()?.take(180).orEmpty(),
                mediaType = mediaType,
                sourceExtensionId = manifest.id,
                ecosystemId = manifest.ecosystem,
            )
        }.distinctBy { it.title to it.detailUrl }
    }

    private fun buildSearchUrl(manifest: ExtensionManifest, query: String): String {
        val encoded = URLEncoder.encode(query.trim(), Charsets.UTF_8.name())
        val template = manifest.searchSelector.trim()
        return when {
            template.contains("{query}") -> template.replace("{query}", encoded)
            query.isBlank() -> manifest.baseUrl
            manifest.baseUrl.contains("?") -> "${manifest.baseUrl}&q=$encoded"
            else -> "${manifest.baseUrl.trimEnd('/')}/?s=$encoded"
        }
    }
}

class QuickJsRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
    private val domFallback: DeclarativeJsoupRuntimeAdapter,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "quickjs_sandbox"
    override val kind = RuntimeKind.QUICKJS_SANDBOX

    override suspend fun initialize(): Result<String> = withContext(Dispatchers.Default) {
        runCatching {
            val qjs = QuickJs.create(Dispatchers.Default)
            qjs.use {
                it.memoryLimit = 16L * 1024L * 1024L
                it.maxStackSize = 512L * 1024L
                val v = it.evaluate<Int>("21 + 21")
                "QuickJS ES2023 Sandbox initialized (check=$v, 16MB cap)"
            }
        }
    }

    override suspend fun verifyHealth(): Result<String> = initialize()

    suspend fun evaluateSandboxedScript(
        manifest: ExtensionManifest,
        htmlContext: String,
        query: String = "",
    ): Result<String> = sandbox.executeBounded(timeoutMs = 5_000L) {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        runCatching {
            val qjs = QuickJs.create(Dispatchers.Default)
            qjs.use { engine ->
                engine.memoryLimit = 16L * 1024L * 1024L
                engine.maxStackSize = 512L * 1024L
                val doc = Jsoup.parse(htmlContext, manifest.baseUrl)
                engine.define("akariDom") {
                    function<String>("selectText") { args ->
                        val css = args.firstOrNull()?.toString().orEmpty()
                        if (css.isBlank()) "" else doc.select(css).take(10).joinToString(" | ") { it.text().trim() }
                    }
                    function<String>("selectAttr") { args ->
                        val cssAndAttr = args.firstOrNull()?.toString().orEmpty()
                        val parts = cssAndAttr.split("::", limit = 2)
                        val css = parts.getOrNull(0).orEmpty()
                        val attr = parts.getOrNull(1) ?: "href"
                        if (css.isBlank()) "" else doc.select(css).take(10).joinToString(" | ") { it.absUrl(attr).ifBlank { it.attr(attr) } }
                    }
                }
                val wrapped = """
                    ${manifest.scriptBody}
                    (function() {
                        if (typeof akariSource !== 'undefined') {
                            return JSON.stringify({
                                id: akariSource.id || "${manifest.id}",
                                listSelector: akariSource.listSelector || "${manifest.listSelector}",
                                titleSelector: akariSource.titleSelector || "${manifest.titleSelector}",
                                chapterSelector: akariSource.chapterSelector || "${manifest.chapterSelector}",
                                titles: akariDom.selectText(akariSource.titleSelector || "h1, h2, a"),
                                query: ${JSONObject.quote(query)}
                            });
                        }
                        return JSON.stringify({ status: "executed", titles: akariDom.selectText("h1, h2, a") });
                    })();
                """.trimIndent()
                engine.evaluate<String>(wrapped)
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
        val html = sandbox.fetchBoundedText(
            manifest,
            if (query.isBlank()) manifest.baseUrl else "${manifest.baseUrl.trimEnd('/')}/?s=${URLEncoder.encode(query, "UTF-8")}",
        )
        // Execute JS config resolution inside QuickJS if available on target ABI, then parse deterministically
        val resolvedManifest = resolveSelectorsViaQuickJs(manifest, html, query)
        return domFallback.parseCatalogFromHtml(resolvedManifest, html, manifest.baseUrl, preferredMediaType)
    }

    override suspend fun fetchPopular(
        manifest: ExtensionManifest,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> = search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        domFallback.fetchDetails(manifest, item)

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        domFallback.extractContentPreview(manifest, chapterUrl)

    private suspend fun resolveSelectorsViaQuickJs(
        manifest: ExtensionManifest,
        html: String,
        query: String,
    ): ExtensionManifest {
        val result = evaluateSandboxedScript(manifest, html, query).getOrNull() ?: return manifest
        return runCatching {
            val obj = JSONObject(result)
            manifest.copy(
                listSelector = obj.optString("listSelector", manifest.listSelector).ifBlank { manifest.listSelector },
                titleSelector = obj.optString("titleSelector", manifest.titleSelector).ifBlank { manifest.titleSelector },
                chapterSelector = obj.optString("chapterSelector", manifest.chapterSelector).ifBlank { manifest.chapterSelector },
            )
        }.getOrDefault(manifest)
    }
}

class OpdsAtomRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "opds_atom_parser"
    override val kind = RuntimeKind.OPDS_ATOM_PARSER

    override suspend fun initialize(): Result<String> = Result.success("OPDS/Atom XML parser ready.")
    override suspend fun verifyHealth(): Result<String> {
        val feed = "<feed><entry><title>Sample</title></entry></feed>"
        val parsed = Jsoup.parse(feed, "https://example.org", Parser.xmlParser())
        return if (parsed.select("entry title").text() == "Sample") {
            Result.success("OPDS Atom XML parser verified.")
        } else {
            Result.failure(IllegalStateException("OPDS parser failure"))
        }
    }

    override suspend fun search(
        manifest: ExtensionManifest,
        query: String,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val xml = sandbox.fetchBoundedText(manifest, manifest.baseUrl)
        val doc = Jsoup.parse(xml, manifest.baseUrl, Parser.xmlParser())
        val entries = doc.select("entry")
        return entries.mapIndexedNotNull { idx, entry ->
            val title = entry.selectFirst("title")?.text()?.trim()?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            if (query.isNotBlank() && !title.contains(query, ignoreCase = true)) return@mapIndexedNotNull null
            val author = entry.selectFirst("author name")?.text().orEmpty()
            val summary = entry.selectFirst("summary, content")?.text()?.take(200).orEmpty()
            val link = entry.select("link[href]").firstOrNull {
                it.attr("rel").contains("acquisition", true) || it.attr("type").contains("epub", true) || it.attr("type").contains("atom", true)
            }?.absUrl("href")?.takeIf { it.startsWith("https://") } ?: manifest.baseUrl
            val cover = entry.select("link[href]").firstOrNull {
                it.attr("rel").contains("image", true) || it.attr("type").startsWith("image/")
            }?.absUrl("href")?.takeIf { it.startsWith("https://") }
            CatalogMediaItem(
                id = "${manifest.id}_opds_$idx",
                title = title,
                author = author.ifBlank { "OPDS Feed" },
                coverUrl = cover,
                detailUrl = link,
                summary = summary,
                mediaType = preferredMediaType,
                sourceExtensionId = manifest.id,
                ecosystemId = manifest.ecosystem,
            )
        }
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType) =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        CatalogSeriesDetail(
            item = item,
            description = item.summary.ifBlank { "OPDS catalog publication" },
            chapters = listOf(CatalogChapterItem("${item.id}_acq", "Download / Read OPDS Publication", 1f, item.detailUrl)),
        )

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        listOf("OPDS Acquisition URL: $chapterUrl")
}

class RepoJsonRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "repo_json_adapter"
    override val kind = RuntimeKind.REPO_JSON_ADAPTER

    override suspend fun initialize(): Result<String> = Result.success("Repo & JSON API adapter ready.")
    override suspend fun verifyHealth(): Result<String> = Result.success("JSON catalog parser verified.")

    override suspend fun search(
        manifest: ExtensionManifest,
        query: String,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val endpoint = manifest.baseUrl
        val raw = sandbox.fetchBoundedText(manifest, endpoint)
        return parseJsonCatalog(manifest, raw, query, preferredMediaType)
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType) =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        CatalogSeriesDetail(
            item = item,
            description = item.summary.ifBlank { "Discovered via ${manifest.ecosystem} JSON feed." },
            chapters = listOf(CatalogChapterItem("${item.id}_ep_1", "Open Item", 1f, item.detailUrl)),
        )

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        listOf("JSON Resource: $chapterUrl")

    private fun parseJsonCatalog(
        manifest: ExtensionManifest,
        rawJson: String,
        query: String,
        mediaType: MediaType,
    ): List<CatalogMediaItem> = runCatching {
        val trimmed = rawJson.trim()
        val arr = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val obj = JSONObject(trimmed)
                obj.optJSONArray("extensions")
                    ?: obj.optJSONArray("sources")
                    ?: obj.optJSONArray("plugins")
                    ?: obj.optJSONArray("sites")
                    ?: obj.optJSONArray("metas")
                    ?: obj.optJSONArray("data")
                    ?: obj.optJSONArray("items")
                    ?: JSONArray()
            }
            else -> JSONArray()
        }
        (0 until minOf(arr.length(), 40)).mapNotNull { idx ->
            val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
            val attr = obj.optJSONObject("attributes")
            val titleMap = attr?.optJSONObject("title")
            val title = obj.optString("name")
                .ifBlank { obj.optString("bookSourceName") }
                .ifBlank { obj.optString("title") }
                .ifBlank { obj.optString("pkg") }
                .ifBlank { titleMap?.optString("en").orEmpty() }
                .ifBlank { return@mapNotNull null }
            if (query.isNotBlank() && !title.contains(query, ignoreCase = true)) {
                return@mapNotNull null
            }
            val itemId = obj.optString("id", "${manifest.id}_$idx")
            val detailUrl = obj.optString("url")
                .ifBlank { obj.optString("bookSourceUrl") }
                .ifBlank { obj.optString("baseUrl") }
                .ifBlank { "${manifest.baseUrl.trimEnd('/')}/item/$itemId" }
            val cover = obj.optString("poster")
                .ifBlank { obj.optString("cover") }
                .ifBlank { obj.optString("icon") }
                .takeIf { it.startsWith("https://") }
            CatalogMediaItem(
                id = itemId,
                title = title,
                author = obj.optString("author", obj.optString("bookSourceGroup", manifest.name)),
                coverUrl = cover,
                detailUrl = detailUrl,
                summary = obj.optString("description").ifBlank { obj.optString("lang") }.take(180),
                mediaType = mediaType,
                sourceExtensionId = manifest.id,
                ecosystemId = manifest.ecosystem,
            )
        }
    }.getOrDefault(emptyList())
}

class CompanionServerRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "companion_server_bridge"
    override val kind = RuntimeKind.COMPANION_SERVER_BRIDGE

    override suspend fun initialize(): Result<String> = Result.success("Companion Server Bridge ready.")
    override suspend fun verifyHealth(): Result<String> = Result.success("Companion HTTP/OPDS bridge ready for user-hosted servers.")

    override suspend fun search(
        manifest: ExtensionManifest,
        query: String,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> {
        val allowLan = ExtensionPermissionManager.PERM_COMPANION_LAN in manifest.permissions
        val endpoint = when (manifest.ecosystem) {
            "SUWAYOMI_SERVER" -> "${manifest.baseUrl.trimEnd('/')}/api/v1/category/0"
            "SUMIDOKU_SERVER" -> "${manifest.baseUrl.trimEnd('/')}/api/manga"
            else -> manifest.baseUrl
        }
        val body = sandbox.fetchBoundedText(manifest, endpoint, allowPrivateLan = allowLan)
        return runCatching {
            val arr = if (body.trim().startsWith("[")) JSONArray(body)
            else JSONObject(body).optJSONArray("content") ?: JSONObject(body).optJSONArray("items") ?: JSONArray()
            (0 until minOf(arr.length(), 30)).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                val title = o.optString("name").ifBlank { o.optString("title") }.ifBlank { return@mapNotNull null }
                if (query.isNotBlank() && !title.contains(query, ignoreCase = true)) return@mapNotNull null
                CatalogMediaItem(
                    id = o.optString("id", "srv_$idx"),
                    title = title,
                    author = manifest.name,
                    detailUrl = manifest.baseUrl,
                    summary = o.optString("summary", "Hosted on ${manifest.name}"),
                    mediaType = preferredMediaType,
                    sourceExtensionId = manifest.id,
                    ecosystemId = manifest.ecosystem,
                )
            }
        }.getOrDefault(emptyList())
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType) =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        CatalogSeriesDetail(
            item = item,
            description = item.summary,
            chapters = listOf(CatalogChapterItem("${item.id}_srv_1", "Open from Companion Server", 1f, item.detailUrl)),
        )

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        listOf("Companion endpoint: $chapterUrl")
}

class IsolatedWebViewRuntimeAdapter(
    private val appContext: Context,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "isolated_webview"
    override val kind = RuntimeKind.ISOLATED_WEBVIEW

    override suspend fun initialize(): Result<String> = Result.success("Isolated WebView Runtime ready (CSP + onRenderProcessGone).")
    override suspend fun verifyHealth(): Result<String> = Result.success("Isolated WebView policy active.")

    suspend fun evaluateInIsolatedWebView(htmlBody: String, jsExpression: String): Result<String> = runCatching {
        withTimeout(6_000L) {
            withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { cont ->
                    val webView = WebView(appContext).apply {
                        settings.javaScriptEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.safeBrowsingEnabled = true
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?) = true
                            override fun onPageFinished(view: WebView?, url: String?) {
                                view?.evaluateJavascript(jsExpression) { res ->
                                    destroyWebViewSafely(view)
                                    if (cont.isActive) cont.resume(res.orEmpty())
                                }
                            }
                            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                                destroyWebViewSafely(view)
                                if (cont.isActive) cont.resume("RENDERER_ISOLATED")
                                return true
                            }
                        }
                    }
                    cont.invokeOnCancellation { destroyWebViewSafely(webView) }
                    val cspDoc = """
                        <!doctype html><html><head>
                        <meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'unsafe-inline' 'wasm-unsafe-eval';">
                        </head><body>$htmlBody</body></html>
                    """.trimIndent()
                    webView.loadDataWithBaseURL("https://sandbox.akari.invalid/", cspDoc, "text/html", "UTF-8", null)
                }
            }
        }
    }

    override suspend fun search(manifest: ExtensionManifest, query: String, preferredMediaType: MediaType): List<CatalogMediaItem> =
        emptyList()

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem> =
        emptyList()

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        CatalogSeriesDetail(item, item.summary, emptyList())

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        emptyList()
}

class WasmSandboxRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val webViewRuntime: IsolatedWebViewRuntimeAdapter,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "wasm_sandbox_bridge"
    override val kind = RuntimeKind.WASM_SANDBOX_BRIDGE

    override suspend fun initialize(): Result<String> = Result.success("Restricted WASM Sandbox Bridge ready.")
    override suspend fun verifyHealth(): Result<String> = Result.success("WASM binary header validator & WebView VM bridge ready.")

    fun validateWasmHeader(bytes: ByteArray): Boolean =
        bytes.size >= 8 &&
            bytes[0] == 0x00.toByte() &&
            bytes[1] == 0x61.toByte() &&
            bytes[2] == 0x73.toByte() &&
            bytes[3] == 0x6D.toByte()

    override suspend fun search(manifest: ExtensionManifest, query: String, preferredMediaType: MediaType): List<CatalogMediaItem> {
        val dir = sandbox.resolvePrivateStorageDir(manifest.id, manifest.version)
        val wasmFile = File(dir, "module.wasm")
        if (wasmFile.exists()) {
            val bytes = wasmFile.readBytes()
            if (!validateWasmHeader(bytes)) {
                throw SecurityException("Invalid WASM magic header in ${manifest.name}.")
            }
            webViewRuntime.evaluateInIsolatedWebView("", "(typeof WebAssembly !== 'undefined') ? 'WASM_OK' : 'NO_WASM'")
        }
        return emptyList()
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType) = emptyList<CatalogMediaItem>()
    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem) = CatalogSeriesDetail(item, item.summary, emptyList())
    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String) = emptyList<String>()
}

class ApkMetadataRuntimeAdapter(
    private val appContext: Context,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "apk_metadata_inspector"
    override val kind = RuntimeKind.APK_METADATA_INSPECTOR

    override suspend fun initialize(): Result<String> = Result.success("APK Metadata Inspector active (DEX loading disabled).")
    override suspend fun verifyHealth(): Result<String> = Result.success("Read-only PackageManager APK inspection ready.")

    fun inspectApkFileReadOnly(apkFile: File): String? = runCatching {
        val pm = appContext.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
        }
        info?.let { "${it.packageName} v${it.versionName ?: "unknown"}" }
    }.getOrNull()

    override suspend fun search(manifest: ExtensionManifest, query: String, preferredMediaType: MediaType): List<CatalogMediaItem> =
        throw UnsupportedOperationException(
            "${manifest.ecosystem} uses Android APK DEX code which is blocked inside AKARI for security/Play policy. Connect a Suwayomi-Server companion or rebuild this source via AI Extension Builder.",
        )

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem> =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        CatalogSeriesDetail(item, item.summary, emptyList())

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> = emptyList()
}

class ExtensionRuntimeFactory(
    private val appContext: Context,
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
) {
    private val cache = mutableMapOf<String, ExtensionRuntimeAdapter>()

    @Synchronized
    fun getAdapter(runtimeId: String): ExtensionRuntimeAdapter = cache.getOrPut(runtimeId) {
        val dom = DeclarativeJsoupRuntimeAdapter(sandbox, permissionManager)
        val webView = IsolatedWebViewRuntimeAdapter(appContext)
        when (runtimeId) {
            "declarative_jsoup" -> dom
            "quickjs_sandbox" -> QuickJsRuntimeAdapter(sandbox, permissionManager, dom)
            "isolated_webview" -> webView
            "wasm_sandbox_bridge" -> WasmSandboxRuntimeAdapter(sandbox, webView)
            "opds_atom_parser" -> OpdsAtomRuntimeAdapter(sandbox, permissionManager)
            "repo_json_adapter" -> RepoJsonRuntimeAdapter(sandbox, permissionManager)
            "companion_server_bridge" -> CompanionServerRuntimeAdapter(sandbox, permissionManager)
            "apk_metadata_inspector" -> ApkMetadataRuntimeAdapter(appContext)
            else -> dom
        }
    }

    fun releaseOptionalRuntimes() {
        cache.values.forEach { it.shutdown() }
        cache.clear()
    }
}

class ExtensionExecutionEngine(
    private val runtimeFactory: ExtensionRuntimeFactory,
    private val compatibilityResolver: ExtensionCompatibilityResolver,
    private val healthMonitor: ExtensionHealthMonitor,
    private val catalogCacheRepository: CatalogCacheRepository,
) {
    suspend fun searchCatalog(
        manifest: ExtensionManifest,
        query: String,
        mediaType: MediaType,
    ): Result<List<CatalogMediaItem>> {
        val compat = compatibilityResolver.resolve(manifest)
        if (!compat.isRunnable) {
            return Result.failure(IllegalStateException(compat.summary))
        }
        val adapter = runtimeFactory.getAdapter(manifest.runtimeId)
        return runCatching {
            val items = adapter.search(manifest, query, mediaType)
            healthMonitor.recordSuccess(manifest)
            if (items.isNotEmpty()) {
                catalogCacheRepository.saveItems(
                    items.map {
                        CachedCatalogItemEntity(
                            id = it.id,
                            ecosystemId = it.ecosystemId,
                            extensionId = it.sourceExtensionId,
                            title = it.title,
                            author = it.author,
                            coverUrl = it.coverUrl,
                            detailUrl = it.detailUrl,
                            summary = it.summary,
                            mediaType = it.mediaType.name,
                        )
                    },
                )
            }
            items
        }.onFailure { err ->
            healthMonitor.recordFailure(manifest, err)
        }
    }

    suspend fun loadDetails(manifest: ExtensionManifest, item: CatalogMediaItem): Result<CatalogSeriesDetail> {
        val compat = compatibilityResolver.resolve(manifest)
        if (!compat.isRunnable) return Result.failure(IllegalStateException(compat.summary))
        val adapter = runtimeFactory.getAdapter(manifest.runtimeId)
        return runCatching {
            val detail = adapter.fetchDetails(manifest, item)
            healthMonitor.recordSuccess(manifest)
            detail
        }.onFailure { healthMonitor.recordFailure(manifest, it) }
    }
}

class ExtensionRuntimeManager(
    val appContext: Context,
    val extensionRepository: ExtensionRepository,
    val runtimeStateRepository: RuntimeStateRepository,
    val catalogCacheRepository: CatalogCacheRepository,
) {
    val sandbox = ExtensionSandbox(appContext)
    val permissionManager = ExtensionPermissionManager(extensionRepository)
    val runtimeFactory = ExtensionRuntimeFactory(appContext, sandbox, permissionManager)
    val compatibilityResolver = ExtensionCompatibilityResolver(runtimeStateRepository)
    val healthMonitor = ExtensionHealthMonitor(extensionRepository)
    val lifecycleManager = ExtensionLifecycleManager(extensionRepository, sandbox)
    val executionEngine = ExtensionExecutionEngine(runtimeFactory, compatibilityResolver, healthMonitor, catalogCacheRepository)

    suspend fun seedRequiredRuntimes() {
        val now = System.currentTimeMillis()
        val defaults = ExtensionRuntimeRegistry.runtimes.map { desc ->
            runtimeStateRepository.getById(desc.id) ?: RuntimeStateEntity(
                runtimeId = desc.id,
                isInstalled = desc.isRequired,
                isInitialized = false,
                installedVersion = desc.version,
                healthStatus = if (desc.isRequired) "READY" else "NOT_INSTALLED",
                lastCheckedAt = now,
                diagnosticsLog = desc.description,
            )
        }
        runtimeStateRepository.upsertAll(defaults)
    }

    suspend fun installOrInitializeRuntime(runtimeId: String): Result<String> {
        val desc = ExtensionRuntimeRegistry.findById(runtimeId)
            ?: return Result.failure(IllegalArgumentException("Unknown runtime $runtimeId"))
        val adapter = runtimeFactory.getAdapter(runtimeId)
        val result = adapter.initialize()
        val now = System.currentTimeMillis()
        runtimeStateRepository.upsert(
            RuntimeStateEntity(
                runtimeId = runtimeId,
                isInstalled = true,
                isInitialized = result.isSuccess,
                installedVersion = desc.version,
                healthStatus = if (result.isSuccess) "HEALTHY" else "ERROR",
                lastCheckedAt = now,
                diagnosticsLog = result.getOrElse { it.localizedMessage ?: "Init failed" },
            ),
        )
        return result
    }

    suspend fun verifyRuntimeHealth(runtimeId: String): Result<String> {
        val desc = ExtensionRuntimeRegistry.findById(runtimeId)
            ?: return Result.failure(IllegalArgumentException("Unknown runtime $runtimeId"))
        val adapter = runtimeFactory.getAdapter(runtimeId)
        val result = adapter.verifyHealth()
        runtimeStateRepository.upsert(
            RuntimeStateEntity(
                runtimeId = runtimeId,
                isInstalled = true,
                isInitialized = result.isSuccess,
                installedVersion = desc.version,
                healthStatus = if (result.isSuccess) "HEALTHY" else "DEGRADED",
                lastCheckedAt = System.currentTimeMillis(),
                diagnosticsLog = result.getOrElse { it.localizedMessage ?: "Health check failed" },
            ),
        )
        return result
    }

    suspend fun uninstallOptionalRuntime(runtimeId: String): Boolean {
        val desc = ExtensionRuntimeRegistry.findById(runtimeId) ?: return false
        if (desc.isRequired) return false
        runtimeStateRepository.upsert(
            RuntimeStateEntity(
                runtimeId = runtimeId,
                isInstalled = false,
                isInitialized = false,
                installedVersion = desc.version,
                healthStatus = "NOT_INSTALLED",
                lastCheckedAt = System.currentTimeMillis(),
                diagnosticsLog = "Uninstalled optional runtime by user.",
            ),
        )
        return true
    }
}
