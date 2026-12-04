package akari.feature.extensionbuilder

import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.media.CatalogChapterItem
import akari.core.media.CatalogMediaItem
import akari.core.media.CatalogSeriesDetail
import akari.core.media.ExtensionManifest
import akari.core.media.MangaChapterPageSpec
import akari.core.media.MediaType
import akari.core.media.RuntimeKind
import com.dokar.quickjs.QuickJs
import com.dokar.quickjs.binding.define
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.select.Selector
import java.net.URI
import java.net.URLEncoder

class DeclarativeJsoupRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "declarative_jsoup"
    override val kind = RuntimeKind.DECLARATIVE_JSOUP

    override suspend fun initialize(): Result<String> = verifyHealth()

    override suspend fun verifyHealth(): Result<String> = runCatching {
        val doc = Jsoup.parse(
            "<html><body><article><h1 class='t'>Health</h1><a href='/ch/1'>Ch 1</a></article></body></html>",
            "https://example.org/manga",
        )
        val title = doc.select("article h1.t").text()
        val resolved = doc.selectFirst("article a")?.absUrl("href").orEmpty()
        check(title == "Health") { "Selector text mismatch" }
        check(resolved == "https://example.org/ch/1") { "Relative URL resolution mismatch: $resolved" }
        // Ensure malformed HTML never crashes parser
        val malformed = Jsoup.parse("<div><p>Unclosed<span>Test", "https://example.org")
        check(malformed.text().contains("Unclosed")) { "Malformed HTML recovery failed" }
        "Declarative Jsoup CSS & relative-URL engine verified."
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

    suspend fun fetchLatest(
        manifest: ExtensionManifest,
        preferredMediaType: MediaType,
        maxPages: Int = 4,
    ): List<CatalogMediaItem> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val collected = mutableListOf<CatalogMediaItem>()
        val visited = hashSetOf<String>()
        var nextUrl: String? = manifest.baseUrl
        val limit = maxPages.coerceIn(1, 6)
        while (!nextUrl.isNullOrBlank() && visited.size < limit && visited.add(nextUrl)) {
            val html = sandbox.fetchBoundedText(manifest, nextUrl)
            collected += parseCatalogFromHtml(manifest, html, nextUrl, preferredMediaType)
            val doc = Jsoup.parse(html, nextUrl)
            val candidateNext = doc.selectFirst("a[rel=next], .next a, a.next")?.absUrl("href")
            nextUrl = candidateNext?.takeIf { isSafePublicUrl(it) && it !in visited }
        }
        return collected.distinctBy { it.title to it.detailUrl }
    }

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val html = sandbox.fetchBoundedText(manifest, item.detailUrl)
        val doc = Jsoup.parse(html, item.detailUrl)
        val descSel = manifest.detailSelector.ifBlank { "meta[name=description], p" }
        val desc = safeSelect(doc, descSel)
            .firstOrNull()?.let { it.attr("content").ifBlank { it.text() } }
            ?.take(800).orEmpty().ifBlank { item.summary }
        val chapterSel = manifest.chapterSelector.ifBlank { "a[href*='chapter'], a[href*='episode'], a[href]" }
        val chapters = safeSelect(doc, chapterSel)
            .mapIndexedNotNull { idx, el ->
                val href = el.absUrl("href").takeIf { isSafePublicUrl(it) } ?: return@mapIndexedNotNull null
                val title = el.text().trim().ifBlank { "Entry ${idx + 1}" }
                CatalogChapterItem(
                    id = "${item.id}_ch_${idx + 1}",
                    title = title,
                    number = (idx + 1).toFloat(),
                    url = href,
                )
            }
            .distinctBy { it.url }
            .take(200)
        return CatalogSeriesDetail(item = item, description = desc, chapters = chapters)
    }

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val html = sandbox.fetchBoundedText(manifest, chapterUrl)
        return extractContentPreviewFromHtml(manifest, html, chapterUrl)
    }

    fun extractContentPreviewFromHtml(
        manifest: ExtensionManifest,
        html: String,
        chapterUrl: String,
    ): List<String> {
        val rawSel = manifest.contentSelector.trim()
        if (rawSel.startsWith("regex:", ignoreCase = true)) {
            val pattern = rawSel.substringAfter(":").trim()
            if (pattern.isNotBlank()) {
                val regex = runCatching { Regex(pattern) }.getOrNull()
                if (regex != null) {
                    return regex.findAll(html)
                        .take(120)
                        .mapNotNull { m ->
                            val raw = m.groupValues.getOrNull(1)?.takeIf { it.isNotBlank() } ?: m.value
                            val abs = resolveRelativeAgainstBase(chapterUrl, raw.trim())
                            if (isSafePublicUrl(abs)) abs else null
                        }
                        .distinct()
                        .toList()
                }
            }
        }
        val doc = Jsoup.parse(html, chapterUrl)
        val sel = rawSel.ifBlank {
            "article p, img[src], img[data-src], img[data-lazy-src], img[data-original], video[src], video source[src], source[src], iframe[src]"
        }
        return safeSelect(doc, sel).take(120).mapNotNull { el ->
            when (el.tagName().lowercase()) {
                "img", "video", "source", "iframe" -> resolveImageOrMediaSrc(el)
                "a" -> el.absUrl("href").takeIf { isSafePublicUrl(it) } ?: el.text().trim().takeIf { it.isNotBlank() }
                else -> el.text().trim().takeIf { it.isNotBlank() }
            }
        }
    }

    fun extractChapterImageManifest(
        manifest: ExtensionManifest,
        chapterId: String,
        libraryEntryId: String,
        chapterUrl: String,
        html: String,
    ): List<MangaChapterPageSpec> {
        val now = System.currentTimeMillis()
        val urls = extractContentPreviewFromHtml(manifest, html, chapterUrl)
            .filter { isSafePublicUrl(it) }
            .distinct()
        return urls.mapIndexed { idx, imgUrl ->
            MangaChapterPageSpec(
                id = "${chapterId}_page_$idx",
                chapterId = chapterId,
                libraryEntryId = libraryEntryId,
                pageIndex = idx,
                imageUrl = imgUrl,
                refererUrl = chapterUrl,
                updatedAt = now,
            )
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
        val coverSel = manifest.coverSelector.ifBlank { "img[src], img[data-src], img[data-original]" }
        val cards = safeSelect(doc, listSel).take(40)
        return cards.mapIndexedNotNull { idx, el ->
            val titleEl = safeSelectFirst(el, titleSel) ?: safeSelectFirst(el, "a")
            val title = titleEl?.text()?.trim()?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            val rawLink = safeSelectFirst(el, "a[href]")?.absUrl("href")
                ?: el.absUrl("href")
            val link = rawLink.takeIf { isSafePublicUrl(it) } ?: baseUrl
            val coverEl = safeSelectFirst(el, coverSel)
            val cover = coverEl?.let { resolveImageOrMediaSrc(it) }
            CatalogMediaItem(
                id = "${manifest.id}_${title.hashCode()}_$idx",
                title = title,
                author = manifest.name,
                coverUrl = cover,
                detailUrl = link,
                summary = safeSelectFirst(el, "p")?.text()?.take(180).orEmpty(),
                mediaType = mediaType,
                sourceExtensionId = manifest.id,
                ecosystemId = manifest.ecosystem,
            )
        }.distinctBy { it.title to it.detailUrl }
    }

    fun buildSearchUrl(manifest: ExtensionManifest, query: String): String {
        val encoded = URLEncoder.encode(query.trim(), Charsets.UTF_8.name())
        val template = manifest.searchSelector.trim()
        val rawUrl = when {
            template.contains("{query}") -> {
                val replaced = template.replace("{query}", encoded)
                resolveRelativeAgainstBase(manifest.baseUrl, replaced)
            }
            query.isBlank() -> manifest.baseUrl
            manifest.baseUrl.contains("?") -> "${manifest.baseUrl}&q=$encoded"
            else -> "${manifest.baseUrl.trimEnd('/')}/?s=$encoded"
        }
        return when (val check = NetworkSecurityUtils.validatePublicHttpsUrl(rawUrl)) {
            is UrlValidationResult.Valid -> check.normalizedUrl
            is UrlValidationResult.Rejected -> throw SecurityException("Blocked search URL: ${check.reason}")
        }
    }

    private fun resolveRelativeAgainstBase(baseUrl: String, candidate: String): String {
        if (candidate.startsWith("https://") || candidate.startsWith("http://")) return candidate
        return runCatching { URI(baseUrl).resolve(candidate).toString() }.getOrDefault(candidate)
    }

    private fun resolveImageOrMediaSrc(el: org.jsoup.nodes.Element): String? {
        val candidates = listOf(
            el.absUrl("data-src"),
            el.absUrl("data-lazy-src"),
            el.absUrl("data-original"),
            el.absUrl("src"),
        )
        return candidates.firstOrNull { isSafePublicUrl(it) }
    }

    private fun isSafePublicUrl(url: String): Boolean =
        url.isNotBlank() && NetworkSecurityUtils.validatePublicHttpsUrl(url) is UrlValidationResult.Valid

    private fun safeSelect(root: org.jsoup.nodes.Element, css: String): org.jsoup.select.Elements =
        try {
            root.select(css)
        } catch (err: Selector.SelectorParseException) {
            throw IllegalArgumentException("Invalid CSS selector '$css': ${err.localizedMessage}", err)
        }

    private fun safeSelectFirst(root: org.jsoup.nodes.Element, css: String): org.jsoup.nodes.Element? =
        try {
            root.selectFirst(css)
        } catch (err: Selector.SelectorParseException) {
            throw IllegalArgumentException("Invalid CSS selector '$css': ${err.localizedMessage}", err)
        }

    companion object {
        /**
         * Maps pure declarative CSS rules from a Legado bookSource.json entry into an AKARI manifest.
         * Sources requiring Rhino Java reflection or @js: scripts are flagged with warnings.
         */
        fun mapLegadoBookSource(obj: JSONObject): Pair<ExtensionManifest?, String?> {
            val name = obj.optString("bookSourceName").trim()
            val url = obj.optString("bookSourceUrl").trim()
            if (name.isBlank() || url.isBlank()) return null to "Missing bookSourceName or bookSourceUrl"

            val searchRule = obj.optJSONObject("ruleSearch")
            val infoRule = obj.optJSONObject("ruleBookInfo")
            val tocRule = obj.optJSONObject("ruleToc")
            val contentRule = obj.optJSONObject("ruleContent")

            val allRules = listOfNotNull(
                obj.optString("searchUrl"),
                searchRule?.optString("bookList"),
                searchRule?.optString("name"),
                tocRule?.optString("chapterList"),
                contentRule?.optString("content"),
            )
            val usesJs = allRules.any { it.contains("@js:", ignoreCase = true) || it.contains("<js>", ignoreCase = true) }

            val listSel = sanitizeLegadoCss(searchRule?.optString("bookList"), "article, .book-item, li")
            val titleSel = sanitizeLegadoCss(searchRule?.optString("name"), "h1, h2, .title, a")
            val coverSel = sanitizeLegadoCss(searchRule?.optString("coverUrl"), "img[src]")
            val detailSel = sanitizeLegadoCss(infoRule?.optString("intro"), "p, .intro, .description")
            val tocSel = sanitizeLegadoCss(tocRule?.optString("chapterList"), "a[href*='chapter'], .chapters a")
            val contentSel = sanitizeLegadoCss(contentRule?.optString("content"), "article p, #content p, .content")

            val safeId = "legado_${name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "source" }}"
            val rawSearchUrl = obj.optString("searchUrl").substringBefore(",").trim()
                .replace("{{key}}", "{query}")

            val manifest = ExtensionManifest(
                id = safeId,
                name = name,
                version = "1.0.0",
                ecosystem = "LEGADO_BOOKSOURCE",
                mediaTypes = listOf(MediaType.NOVEL),
                baseUrl = url,
                permissions = listOf(
                    ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS,
                    ExtensionPermissionManager.PERM_DOM_EXTRACT,
                ),
                scriptBody = "// Mapped from Legado BookSource CSS rules",
                runtimeId = "declarative_jsoup",
                installSource = "SAF_IMPORT",
                searchSelector = rawSearchUrl,
                listSelector = listSel,
                titleSelector = titleSel,
                coverSelector = coverSel,
                detailSelector = detailSel,
                chapterSelector = tocSel,
                contentSelector = contentSel,
            )
            val warning = if (usesJs) {
                "Legado source '$name' contains @js/<js> rules; only declarative CSS rules were mapped."
            } else null
            return manifest to warning
        }

        private fun sanitizeLegadoCss(raw: String?, fallback: String): String {
            if (raw.isNullOrBlank()) return fallback
            val stripped = raw.substringBefore("@").substringBefore("##").trim()
                .removePrefix("class.").let { if (raw.trim().startsWith("class.")) ".$it" else it }
                .removePrefix("id.").let { if (raw.trim().startsWith("id.")) "#$it" else it }
            return stripped.ifBlank { fallback }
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
            qjs.use { engine ->
                engine.memoryLimit = 16L * 1024L * 1024L
                engine.maxStackSize = 512L * 1024L
                val result = engine.evaluate<String>(
                    """
                    (function() {
                        'use strict';
                        globalThis.eval = undefined;
                        globalThis.Function = undefined;
                        const sum = 21 + 21;
                        return JSON.stringify({ sum: sum, evalType: typeof eval });
                    })();
                    """.trimIndent(),
                )
                val obj = JSONObject(result)
                check(obj.optInt("sum") == 42) { "QuickJS arithmetic check failed" }
                check(obj.optString("evalType") == "undefined") { "QuickJS eval neutralization failed" }
                "QuickJS ES2023 Sandbox initialized (16MB heap, 512KB stack, eval disabled)"
            }
        }
    }

    override suspend fun verifyHealth(): Result<String> = withContext(Dispatchers.Default) {
        runCatching {
            val initMsg = initialize().getOrThrow()
            val probe = ExtensionManifest(
                id = "health_probe",
                name = "Health Probe",
                version = "1.0.0",
                ecosystem = "AKARI_JS",
                mediaTypes = listOf(MediaType.MANGA),
                baseUrl = "https://example.org",
                permissions = listOf(ExtensionPermissionManager.PERM_DOM_EXTRACT),
                scriptBody = """
                    const akariSource = {
                        id: "health_probe",
                        listSelector: "article",
                        titleSelector: "h2",
                        chapterSelector: "a.ch",
                        parseSearch: function(q) {
                            return akariDom.selectItems("article", "h2", "a.ch", "", "");
                        }
                    };
                """.trimIndent(),
                isApprovedByUser = true,
                isEnabled = true,
                runtimeId = "quickjs_sandbox",
            )
            val jsonOut = evaluateSandboxedScript(
                manifest = probe,
                htmlContext = "<html><body><article><h2>Verify Title</h2><a class='ch' href='/c1'>Ch 1</a></article></body></html>",
                query = "verify",
            ).getOrThrow()
            val obj = JSONObject(jsonOut)
            check(obj.optString("titles").contains("Verify Title")) { "QuickJS DOM bridge check failed" }
            "$initMsg · DOM bridge verified"
        }
    }

    suspend fun evaluateSandboxedScript(
        manifest: ExtensionManifest,
        htmlContext: String,
        query: String = "",
        operation: String = "search",
    ): Result<String> = sandbox.executeBounded(timeoutMs = 5_000L) {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        val validation = ExtensionSecurityValidator.validate(manifest)
        if (!validation.isValid) {
            throw SecurityException("Manifest blocked by security validator: ${validation.errors.joinToString("; ")}")
        }
        withContext(Dispatchers.Default) {
            runCatching {
                val qjs = QuickJs.create(Dispatchers.Default)
                qjs.use { engine ->
                    engine.memoryLimit = 16L * 1024L * 1024L
                    engine.maxStackSize = 512L * 1024L
                    val doc = Jsoup.parse(htmlContext, manifest.baseUrl)
                    engine.define("akariDom") {
                        function<String>("selectText") { args ->
                            val css = args.firstOrNull()?.toString().orEmpty()
                            if (css.isBlank()) "" else runCatching {
                                doc.select(css).take(15).joinToString(" | ") { it.text().trim() }
                            }.getOrDefault("")
                        }
                        function<String>("selectAttr") { args ->
                            val first = args.firstOrNull()?.toString().orEmpty()
                            val second = args.getOrNull(1)?.toString()
                            val (css, attr) = if (second != null) {
                                first to second
                            } else {
                                val parts = first.split("::", limit = 2)
                                parts.getOrNull(0).orEmpty() to (parts.getOrNull(1) ?: "href")
                            }
                            if (css.isBlank()) "" else runCatching {
                                doc.select(css).take(15).joinToString(" | ") {
                                    it.absUrl(attr).ifBlank { it.attr(attr) }
                                }
                            }.getOrDefault("")
                        }
                        function<String>("selectItems") { args ->
                            val listCss = args.getOrNull(0)?.toString().orEmpty().ifBlank { "article" }
                            val titleCss = args.getOrNull(1)?.toString().orEmpty().ifBlank { "h1, h2, a" }
                            val linkCss = args.getOrNull(2)?.toString().orEmpty().ifBlank { "a[href]" }
                            val coverCss = args.getOrNull(3)?.toString().orEmpty()
                            val summaryCss = args.getOrNull(4)?.toString().orEmpty()
                            val arr = JSONArray()
                            runCatching {
                                doc.select(listCss).take(40).forEach { el ->
                                    val t = el.selectFirst(titleCss)?.text()?.trim().orEmpty()
                                    if (t.isNotBlank()) {
                                        val link = (el.selectFirst(linkCss)?.absUrl("href") ?: el.absUrl("href"))
                                            .takeIf { NetworkSecurityUtils.validatePublicHttpsUrl(it) is UrlValidationResult.Valid }
                                            ?: manifest.baseUrl
                                        val cover = if (coverCss.isNotBlank()) {
                                            el.selectFirst(coverCss)?.absUrl("src")
                                                ?.takeIf { NetworkSecurityUtils.validatePublicHttpsUrl(it) is UrlValidationResult.Valid }
                                        } else null
                                        val sum = if (summaryCss.isNotBlank()) {
                                            el.selectFirst(summaryCss)?.text()?.take(180).orEmpty()
                                        } else ""
                                        arr.put(
                                            JSONObject().apply {
                                                put("title", t)
                                                put("url", link)
                                                if (cover != null) put("cover", cover)
                                                if (sum.isNotBlank()) put("summary", sum)
                                            },
                                        )
                                    }
                                }
                            }
                            arr.toString()
                        }
                    }

                    val qId = JSONObject.quote(manifest.id)
                    val qList = JSONObject.quote(manifest.listSelector)
                    val qTitle = JSONObject.quote(manifest.titleSelector)
                    val qChap = JSONObject.quote(manifest.chapterSelector)
                    val qContent = JSONObject.quote(manifest.contentSelector)
                    val qQuery = JSONObject.quote(query)
                    val qOp = JSONObject.quote(operation)

                    val wrapped = """
                        globalThis.eval = undefined;
                        globalThis.Function = undefined;
                        ${manifest.scriptBody}
                        (function() {
                            const fallbackId = $qId;
                            const fallbackList = $qList;
                            const fallbackTitle = $qTitle;
                            const fallbackChap = $qChap;
                            const fallbackContent = $qContent;
                            const queryStr = $qQuery;
                            const op = $qOp;
                            if (typeof akariSource !== 'undefined') {
                                const listSel = akariSource.listSelector || fallbackList;
                                const titleSel = akariSource.titleSelector || fallbackTitle;
                                const chapSel = akariSource.chapterSelector || fallbackChap;
                                const contentSel = akariSource.contentSelector || fallbackContent;
                                let customResult = null;
                                if (op === 'search' && typeof akariSource.parseSearch === 'function') {
                                    customResult = akariSource.parseSearch(queryStr);
                                } else if (op === 'details' && typeof akariSource.parseDetails === 'function') {
                                    customResult = akariSource.parseDetails(queryStr);
                                } else if (op === 'pages' && typeof akariSource.parsePages === 'function') {
                                    customResult = akariSource.parsePages(queryStr);
                                }
                                return JSON.stringify({
                                    id: akariSource.id || fallbackId,
                                    listSelector: listSel,
                                    titleSelector: titleSel,
                                    chapterSelector: chapSel,
                                    contentSelector: contentSel,
                                    titles: akariDom.selectText(titleSel || "h1, h2, a"),
                                    customResult: customResult,
                                    query: queryStr
                                });
                            }
                            return JSON.stringify({ status: "executed", titles: akariDom.selectText("h1, h2, a") });
                        })();
                    """.trimIndent()
                    engine.evaluate<String>(wrapped)
                }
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
        val evalResult = evaluateSandboxedScript(manifest, html, query, operation = "search").getOrThrow()
        val obj = JSONObject(evalResult)

        // If custom parseSearch returned structured JSON items, parse & validate them
        val customRaw = obj.opt("customResult")
        val customJsonStr = when (customRaw) {
            is JSONArray -> customRaw.toString()
            is String -> customRaw.trim()
            else -> ""
        }
        if (customJsonStr.startsWith("[")) {
            val arr = JSONArray(customJsonStr)
            val parsed = (0 until minOf(arr.length(), 40)).mapNotNull { idx ->
                val item = arr.optJSONObject(idx) ?: return@mapNotNull null
                val title = item.optString("title").trim().ifBlank { return@mapNotNull null }
                val rawUrl = item.optString("url").ifBlank { searchUrl }
                val validUrl = (NetworkSecurityUtils.validatePublicHttpsUrl(rawUrl) as? UrlValidationResult.Valid)?.normalizedUrl
                    ?: searchUrl
                val cover = item.optString("cover").takeIf {
                    it.isNotBlank() && NetworkSecurityUtils.validatePublicHttpsUrl(it) is UrlValidationResult.Valid
                }
                CatalogMediaItem(
                    id = "${manifest.id}_${title.hashCode()}_$idx",
                    title = title,
                    author = item.optString("author").ifBlank { manifest.name },
                    coverUrl = cover,
                    detailUrl = validUrl,
                    summary = item.optString("summary").take(180),
                    mediaType = preferredMediaType,
                    sourceExtensionId = manifest.id,
                    ecosystemId = manifest.ecosystem,
                )
            }
            if (parsed.isNotEmpty()) return parsed
        }

        val resolvedManifest = manifest.copy(
            listSelector = obj.optString("listSelector", manifest.listSelector).ifBlank { manifest.listSelector },
            titleSelector = obj.optString("titleSelector", manifest.titleSelector).ifBlank { manifest.titleSelector },
            chapterSelector = obj.optString("chapterSelector", manifest.chapterSelector).ifBlank { manifest.chapterSelector },
            contentSelector = obj.optString("contentSelector", manifest.contentSelector).ifBlank { manifest.contentSelector },
        )
        return domFallback.parseCatalogFromHtml(resolvedManifest, html, searchUrl, preferredMediaType)
    }

    override suspend fun fetchPopular(
        manifest: ExtensionManifest,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> = search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val html = sandbox.fetchBoundedText(manifest, item.detailUrl)
        val evalResult = evaluateSandboxedScript(manifest, html, item.detailUrl, operation = "details").getOrNull()
        val resolvedManifest = evalResult?.let {
            runCatching {
                val obj = JSONObject(it)
                manifest.copy(
                    chapterSelector = obj.optString("chapterSelector", manifest.chapterSelector).ifBlank { manifest.chapterSelector },
                )
            }.getOrDefault(manifest)
        } ?: manifest
        // Parse directly from already-fetched HTML via Jsoup using QuickJS-resolved selectors
        val doc = Jsoup.parse(html, item.detailUrl)
        val descSel = resolvedManifest.detailSelector.ifBlank { "meta[name=description], p" }
        val desc = runCatching {
            doc.select(descSel).firstOrNull()?.let { it.attr("content").ifBlank { it.text() } }
        }.getOrNull()?.take(800).orEmpty().ifBlank { item.summary }
        val chapSel = resolvedManifest.chapterSelector.ifBlank { "a[href*='chapter'], a[href*='episode'], a[href]" }
        val chapters = runCatching {
            doc.select(chapSel).mapIndexedNotNull { idx, el ->
                val href = el.absUrl("href")
                if (NetworkSecurityUtils.validatePublicHttpsUrl(href) !is UrlValidationResult.Valid) return@mapIndexedNotNull null
                CatalogChapterItem(
                    id = "${item.id}_ch_${idx + 1}",
                    title = el.text().trim().ifBlank { "Entry ${idx + 1}" },
                    number = (idx + 1).toFloat(),
                    url = href,
                )
            }.distinctBy { it.url }.take(200)
        }.getOrDefault(emptyList())
        return CatalogSeriesDetail(item = item, description = desc, chapters = chapters)
    }

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val html = sandbox.fetchBoundedText(manifest, chapterUrl)
        val evalResult = evaluateSandboxedScript(manifest, html, chapterUrl, operation = "pages").getOrNull()
        val contentSel = evalResult?.let {
            runCatching { JSONObject(it).optString("contentSelector").ifBlank { manifest.contentSelector } }.getOrNull()
        } ?: manifest.contentSelector
        val doc = Jsoup.parse(html, chapterUrl)
        val sel = contentSel.ifBlank {
            "article p, img[src], img[data-src], video[src], video source[src], source[src], iframe[src]"
        }
        return runCatching {
            doc.select(sel).take(80).mapNotNull { el ->
                when (el.tagName().lowercase()) {
                    "img", "video", "source", "iframe" -> listOf(
                        el.absUrl("data-src"),
                        el.absUrl("data-lazy-src"),
                        el.absUrl("data-original"),
                        el.absUrl("src"),
                    ).firstOrNull { NetworkSecurityUtils.validatePublicHttpsUrl(it) is UrlValidationResult.Valid }
                    "a" -> el.absUrl("href").takeIf {
                        NetworkSecurityUtils.validatePublicHttpsUrl(it) is UrlValidationResult.Valid
                    } ?: el.text().trim().takeIf { it.isNotBlank() }
                    else -> el.text().trim().takeIf { it.isNotBlank() }
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun extractChapterImageManifest(
        manifest: ExtensionManifest,
        chapterId: String,
        libraryEntryId: String,
        chapterUrl: String,
        html: String,
    ): List<MangaChapterPageSpec> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_DOM_EXTRACT)
        val evalResult = evaluateSandboxedScript(manifest, html, chapterUrl, operation = "pages").getOrNull()
        val resolvedManifest = evalResult?.let {
            runCatching {
                val obj = JSONObject(it)
                val customSel = obj.optString("contentSelector").ifBlank { manifest.contentSelector }
                manifest.copy(contentSelector = customSel)
            }.getOrDefault(manifest)
        } ?: manifest
        return domFallback.extractChapterImageManifest(
            manifest = resolvedManifest,
            chapterId = chapterId,
            libraryEntryId = libraryEntryId,
            chapterUrl = chapterUrl,
            html = html,
        )
    }
}
