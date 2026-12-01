package akari.feature.extensionbuilder

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import akari.core.common.KeystoreCryptoVault
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.media.CatalogChapterItem
import akari.core.media.CatalogMediaItem
import akari.core.media.CatalogSeriesDetail
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.core.media.RuntimeKind
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.File
import java.io.StringReader
import java.net.URI
import java.net.URLEncoder
import java.util.zip.ZipInputStream

data class OpdsFeedPage(
    val items: List<CatalogMediaItem>,
    val nextPageUrl: String? = null,
)

class OpdsAtomRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "opds_atom_parser"
    override val kind = RuntimeKind.OPDS_ATOM_PARSER

    override suspend fun initialize(): Result<String> = verifyHealth()

    override suspend fun verifyHealth(): Result<String> = runCatching {
        val sampleAtom = """
            <?xml version="1.0" encoding="utf-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <link rel="next" href="/feeds/page2"/>
              <entry>
                <id>urn:sample:1</id>
                <title>Sample OPDS Novel</title>
                <author><name>A. Author</name></author>
                <link rel="http://opds-spec.org/acquisition" type="application/epub+zip" href="/books/1.epub"/>
                <link rel="http://opds-spec.org/image" type="image/jpeg" href="/covers/1.jpg"/>
              </entry>
            </feed>
        """.trimIndent()
        val stub = ExtensionManifest(
            id = "opds_health",
            name = "OPDS Health",
            ecosystem = "OPDS_ATOM",
            baseUrl = "https://example.org/feeds/opds",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS),
            isApprovedByUser = true,
            isEnabled = true,
        )
        val page = parseOpdsAtomXml(stub, sampleAtom, stub.baseUrl, "", MediaType.NOVEL)
        check(page.items.size == 1 && page.items.first().detailUrl == "https://example.org/books/1.epub") {
            "OPDS Atom acquisition link resolution failed"
        }
        check(page.nextPageUrl == "https://example.org/feeds/page2") {
            "OPDS Atom pagination link failed"
        }
        val opds2 = """{"metadata":{"title":"Catalog"},"publications":[{"metadata":{"title":"OPDS2 Book","author":"B. Writer"},"links":[{"rel":"http://opds-spec.org/acquisition","type":"application/epub+zip","href":"https://example.org/b2.epub"}]}]}"""
        val page2 = parseOpds2Json(stub, opds2, stub.baseUrl, "", MediaType.NOVEL)
        check(page2.items.size == 1 && page2.items.first().title == "OPDS2 Book") {
            "OPDS 2.0 JSON check failed"
        }
        "OPDS 1.2 Atom XML (XXE-safe) & OPDS 2.0 JSON parser verified."
    }

    override suspend fun search(
        manifest: ExtensionManifest,
        query: String,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> = fetchPage(manifest, query, manifest.baseUrl, preferredMediaType).items

    suspend fun fetchPage(
        manifest: ExtensionManifest,
        query: String,
        pageUrl: String,
        preferredMediaType: MediaType,
    ): OpdsFeedPage {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val targetUrl = buildOpdsQueryUrl(manifest, query, pageUrl)
        val payload = sandbox.fetchBoundedText(manifest, targetUrl)
        val trimmed = payload.trimStart()
        return if (trimmed.startsWith("{")) {
            parseOpds2Json(manifest, trimmed, targetUrl, query, preferredMediaType)
        } else {
            parseOpdsAtomXml(manifest, payload, targetUrl, query, preferredMediaType)
        }
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem> =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        return CatalogSeriesDetail(
            item = item,
            description = item.summary.ifBlank { "OPDS catalog publication" },
            chapters = listOf(
                CatalogChapterItem("${item.id}_acq", "Acquisition Link (${item.detailUrl.substringAfterLast('/', "EPUB")})", 1f, item.detailUrl),
            ),
        )
    }

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        listOf("OPDS Acquisition URL: $chapterUrl")

    private fun buildOpdsQueryUrl(manifest: ExtensionManifest, query: String, pageUrl: String): String {
        val template = manifest.searchSelector.trim()
        if (query.isNotBlank() && (template.contains("{query}") || template.contains("{searchTerms}"))) {
            val enc = URLEncoder.encode(query.trim(), Charsets.UTF_8.name())
            val replaced = template.replace("{query}", enc).replace("{searchTerms}", enc)
            return resolveUrl(manifest.baseUrl, replaced) ?: manifest.baseUrl
        }
        return pageUrl
    }

    fun parseOpdsAtomXml(
        manifest: ExtensionManifest,
        xml: String,
        feedUrl: String,
        query: String,
        preferredMediaType: MediaType,
    ): OpdsFeedPage {
        // Block DOCTYPE / entity expansion attempts explicitly (XXE guard)
        if (xml.contains("<!DOCTYPE", ignoreCase = true) || xml.contains("<!ENTITY", ignoreCase = true)) {
            throw SecurityException("Blocked XML DOCTYPE/ENTITY declaration in OPDS feed.")
        }
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = true
            runCatching { setFeature("http://xmlpull.org/v1/doc/features.html#process-docdecl", false) }
        }
        val parser = factory.newPullParser().apply {
            setInput(StringReader(xml))
        }

        val items = mutableListOf<CatalogMediaItem>()
        var nextPageUrl: String? = null
        var inEntry = false
        var inAuthor = false
        var entryId = ""
        var title = ""
        var author = ""
        var summary = ""
        var acqLink: String? = null
        var fallbackLink: String? = null
        var coverLink: String? = null
        var currentTag = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && items.size < 60) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.orEmpty().lowercase()
                    currentTag = tag
                    when (tag) {
                        "entry" -> {
                            inEntry = true
                            entryId = ""
                            title = ""
                            author = ""
                            summary = ""
                            acqLink = null
                            fallbackLink = null
                            coverLink = null
                        }
                        "author" -> if (inEntry) inAuthor = true
                        "link" -> {
                            val rel = parser.getAttributeValue(null, "rel").orEmpty()
                            val type = parser.getAttributeValue(null, "type").orEmpty()
                            val href = parser.getAttributeValue(null, "href").orEmpty()
                            val resolved = resolveUrl(feedUrl, href)
                            if (resolved != null) {
                                if (!inEntry && rel.equals("next", ignoreCase = true)) {
                                    nextPageUrl = resolved
                                } else if (inEntry) {
                                    when {
                                        rel.contains("acquisition", true) ||
                                            type.contains("epub", true) ||
                                            type.contains("cbz", true) -> if (acqLink == null) acqLink = resolved
                                        rel.contains("image", true) || type.startsWith("image/", true) ->
                                            if (coverLink == null) coverLink = resolved
                                        rel.contains("subsection", true) || type.contains("atom", true) ->
                                            if (fallbackLink == null) fallbackLink = resolved
                                        else -> if (fallbackLink == null) fallbackLink = resolved
                                    }
                                }
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    val text = parser.text.orEmpty()
                    if (inEntry && text.isNotBlank()) {
                        when {
                            currentTag == "id" && entryId.isBlank() -> entryId += text
                            currentTag == "title" -> title += text
                            inAuthor && currentTag == "name" -> author += text
                            currentTag == "summary" || currentTag == "content" -> summary += text
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty().lowercase()
                    if (tag == "author") inAuthor = false
                    if (tag == "entry" && inEntry) {
                        inEntry = false
                        val cleanTitle = title.trim()
                        if (cleanTitle.isNotBlank() &&
                            (query.isBlank() || cleanTitle.contains(query, ignoreCase = true))
                        ) {
                            items += CatalogMediaItem(
                                id = entryId.trim().ifBlank { "${manifest.id}_opds_${items.size}" },
                                title = cleanTitle,
                                author = author.trim().ifBlank { "OPDS Feed" },
                                coverUrl = coverLink,
                                detailUrl = acqLink ?: fallbackLink ?: feedUrl,
                                summary = summary.trim().take(200),
                                mediaType = preferredMediaType,
                                sourceExtensionId = manifest.id,
                                ecosystemId = manifest.ecosystem,
                            )
                        }
                    }
                    currentTag = ""
                }
            }
            event = parser.next()
        }
        return OpdsFeedPage(items = items, nextPageUrl = nextPageUrl)
    }

    fun parseOpds2Json(
        manifest: ExtensionManifest,
        rawJson: String,
        feedUrl: String,
        query: String,
        preferredMediaType: MediaType,
    ): OpdsFeedPage {
        val root = JSONObject(rawJson)
        val pubs = root.optJSONArray("publications") ?: root.optJSONArray("navigation") ?: JSONArray()
        val links = root.optJSONArray("links")
        var nextPage: String? = null
        if (links != null) {
            for (i in 0 until links.length()) {
                val l = links.optJSONObject(i) ?: continue
                if (l.optString("rel").equals("next", ignoreCase = true)) {
                    nextPage = resolveUrl(feedUrl, l.optString("href"))
                    break
                }
            }
        }
        val items = (0 until minOf(pubs.length(), 60)).mapNotNull { idx ->
            val pub = pubs.optJSONObject(idx) ?: return@mapNotNull null
            val meta = pub.optJSONObject("metadata") ?: pub
            val title = meta.optString("title").trim().ifBlank { return@mapNotNull null }
            if (query.isNotBlank() && !title.contains(query, ignoreCase = true)) return@mapNotNull null
            val pubLinks = pub.optJSONArray("links")
            var acq: String? = null
            if (pubLinks != null) {
                for (j in 0 until pubLinks.length()) {
                    val l = pubLinks.optJSONObject(j) ?: continue
                    val href = resolveUrl(feedUrl, l.optString("href")) ?: continue
                    if (l.optString("rel").contains("acquisition", true) || acq == null) {
                        acq = href
                    }
                }
            }
            val images = pub.optJSONArray("images")
            val cover = if (images != null && images.length() > 0) {
                resolveUrl(feedUrl, images.optJSONObject(0)?.optString("href").orEmpty())
            } else null
            CatalogMediaItem(
                id = meta.optString("identifier").ifBlank { "${manifest.id}_opds2_$idx" },
                title = title,
                author = meta.optString("author").ifBlank { "OPDS 2.0" },
                coverUrl = cover,
                detailUrl = acq ?: feedUrl,
                summary = meta.optString("description").take(200),
                mediaType = preferredMediaType,
                sourceExtensionId = manifest.id,
                ecosystemId = manifest.ecosystem,
            )
        }
        return OpdsFeedPage(items = items, nextPageUrl = nextPage)
    }

    private fun resolveUrl(baseUrl: String, href: String): String? {
        val trimmed = href.trim()
        if (trimmed.isBlank()) return null
        val resolved = if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            trimmed
        } else {
            runCatching { URI(baseUrl).resolve(trimmed).toString() }.getOrNull() ?: return null
        }
        return (NetworkSecurityUtils.validatePublicHttpsUrl(resolved) as? UrlValidationResult.Valid)?.normalizedUrl
    }
}

class RepoJsonRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "repo_json_adapter"
    override val kind = RuntimeKind.REPO_JSON_ADAPTER

    override suspend fun initialize(): Result<String> = verifyHealth()

    override suspend fun verifyHealth(): Result<String> = runCatching {
        val sample = """{"extensions":[{"id":"ext_1","name":"Sample Repo Source","version":"1.2.0","url":"https://example.org/src"}]}"""
        val stub = ExtensionManifest(
            id = "repo_health",
            name = "Repo Health",
            ecosystem = "KOTATSU_PARSERS",
            baseUrl = "https://example.org/index.json",
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS),
            isApprovedByUser = true,
            isEnabled = true,
        )
        val parsed = parseJsonCatalog(stub, sample, "", MediaType.MANGA)
        check(parsed.size == 1 && parsed.first().title == "Sample Repo Source") { "JSON repo parsing check failed" }
        val malformed = runCatching { parseJsonCatalogStrict(stub, "{not-valid-json", "", MediaType.MANGA) }
        check(malformed.isFailure) { "Malformed JSON must fail cleanly" }
        "JSON repository index parser & schema validator verified (catalog-only)."
    }

    override suspend fun search(
        manifest: ExtensionManifest,
        query: String,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val raw = sandbox.fetchBoundedText(manifest, manifest.baseUrl)
        return parseJsonCatalogStrict(manifest, raw, query, preferredMediaType)
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem> =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        CatalogSeriesDetail(
            item = item,
            description = buildString {
                append(item.summary.ifBlank { "Catalog metadata entry from ${manifest.ecosystem}." })
                append("\n\nNote: Repository JSON entries describe upstream sources; native APK/JVM/Lua/.cs3 plugins are not executed in-app.")
            },
            chapters = listOf(CatalogChapterItem("${item.id}_meta", "Upstream Source Metadata", 1f, item.detailUrl)),
        )

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        listOf("Repository Metadata Endpoint (Catalog Only): $chapterUrl")

    fun parseJsonCatalog(
        manifest: ExtensionManifest,
        rawJson: String,
        query: String,
        mediaType: MediaType,
    ): List<CatalogMediaItem> = runCatching {
        parseJsonCatalogStrict(manifest, rawJson, query, mediaType)
    }.getOrDefault(emptyList())

    fun parseJsonCatalogStrict(
        manifest: ExtensionManifest,
        rawJson: String,
        query: String,
        mediaType: MediaType,
    ): List<CatalogMediaItem> {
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
                    ?: throw IllegalArgumentException("JSON object does not contain a recognized repository array key.")
            }
            else -> throw IllegalArgumentException("Response is not valid JSON array or object.")
        }
        return (0 until minOf(arr.length(), 60)).mapNotNull { idx ->
            val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
            val attr = obj.optJSONObject("attributes")
            val titleMap = attr?.optJSONObject("title")
            val title = obj.optString("name")
                .ifBlank { obj.optString("bookSourceName") }
                .ifBlank { obj.optString("title") }
                .ifBlank { obj.optString("pkg") }
                .ifBlank { titleMap?.optString("en").orEmpty() }
                .trim()
                .ifBlank { return@mapNotNull null }
            if (query.isNotBlank() && !title.contains(query, ignoreCase = true)) {
                return@mapNotNull null
            }
            val itemId = obj.optString("id").ifBlank { "${manifest.id}_$idx" }
            val candidateUrl = obj.optString("url")
                .ifBlank { obj.optString("bookSourceUrl") }
                .ifBlank { obj.optString("baseUrl") }
            val detailUrl = (NetworkSecurityUtils.validatePublicHttpsUrl(candidateUrl) as? UrlValidationResult.Valid)?.normalizedUrl
                ?: manifest.baseUrl
            val rawCover = obj.optString("poster")
                .ifBlank { obj.optString("cover") }
                .ifBlank { obj.optString("icon") }
            val cover = (NetworkSecurityUtils.validatePublicHttpsUrl(rawCover) as? UrlValidationResult.Valid)?.normalizedUrl
            val ver = obj.optString("version").ifBlank { obj.optString("ver") }
            val desc = listOfNotNull(
                ver.takeIf { it.isNotBlank() }?.let { "v$it" },
                obj.optString("lang").takeIf { it.isNotBlank() },
                obj.optString("description").takeIf { it.isNotBlank() },
            ).joinToString(" · ").take(180)
            CatalogMediaItem(
                id = itemId,
                title = title,
                author = obj.optString("author", obj.optString("bookSourceGroup", manifest.name)),
                coverUrl = cover,
                detailUrl = detailUrl,
                summary = desc,
                mediaType = mediaType,
                sourceExtensionId = manifest.id,
                ecosystemId = manifest.ecosystem,
            )
        }
    }
}

class CompanionServerRuntimeAdapter(
    private val sandbox: ExtensionSandbox,
    private val permissionManager: ExtensionPermissionManager,
    private val cryptoVault: KeystoreCryptoVault? = null,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "companion_server_bridge"
    override val kind = RuntimeKind.COMPANION_SERVER_BRIDGE

    override suspend fun initialize(): Result<String> =
        Result.success("Companion HTTP client initialized (awaiting user-configured Suwayomi/Sumidoku HTTPS endpoint).")

    override suspend fun verifyHealth(): Result<String> =
        Result.success("Companion HTTPS/LAN REST bridge ready (no active server endpoint configured).")

    suspend fun verifyServerEndpoint(manifest: ExtensionManifest): Result<String> = runCatching {
        val headers = validateAndBuildHeaders(manifest)
        val allowLan = ExtensionPermissionManager.PERM_COMPANION_LAN in manifest.permissions
        val probeUrl = when (manifest.ecosystem) {
            "SUWAYOMI_SERVER" -> "${manifest.baseUrl.trimEnd('/')}/api/v1/settings/about"
            "SUMIDOKU_SERVER" -> "${manifest.baseUrl.trimEnd('/')}/api/health"
            else -> manifest.baseUrl
        }
        val body = sandbox.fetchBoundedText(
            manifest = manifest,
            url = probeUrl,
            allowPrivateLan = allowLan,
            extraHeaders = headers,
            retries = 0,
        )
        "Connected to ${manifest.name} (${body.length} bytes response)"
    }

    override suspend fun search(
        manifest: ExtensionManifest,
        query: String,
        preferredMediaType: MediaType,
    ): List<CatalogMediaItem> {
        val headers = validateAndBuildHeaders(manifest)
        val allowLan = ExtensionPermissionManager.PERM_COMPANION_LAN in manifest.permissions
        val base = manifest.baseUrl.trimEnd('/')
        val endpoint = when (manifest.ecosystem) {
            "SUWAYOMI_SERVER" -> if (query.isBlank()) "$base/api/v1/category/0" else "$base/api/v1/manga?query=${URLEncoder.encode(query, "UTF-8")}"
            "SUMIDOKU_SERVER" -> if (query.isBlank()) "$base/api/manga" else "$base/api/manga?q=${URLEncoder.encode(query, "UTF-8")}"
            else -> manifest.baseUrl
        }
        val body = sandbox.fetchBoundedText(
            manifest = manifest,
            url = endpoint,
            allowPrivateLan = allowLan,
            extraHeaders = headers,
            retries = 1,
        )
        val arr = when {
            body.trimStart().startsWith("[") -> JSONArray(body)
            body.trimStart().startsWith("{") -> {
                val root = JSONObject(body)
                root.optJSONArray("content") ?: root.optJSONArray("items") ?: root.optJSONArray("manga") ?: JSONArray()
            }
            else -> throw IllegalStateException("Unexpected non-JSON response from companion server.")
        }
        return (0 until minOf(arr.length(), 40)).mapNotNull { idx ->
            val o = arr.optJSONObject(idx) ?: return@mapNotNull null
            val title = o.optString("title").ifBlank { o.optString("name") }.trim().ifBlank { return@mapNotNull null }
            if (query.isNotBlank() && !title.contains(query, ignoreCase = true)) return@mapNotNull null
            val itemId = o.optString("id", "srv_$idx")
            val detailEndpoint = when (manifest.ecosystem) {
                "SUWAYOMI_SERVER" -> "$base/api/v1/manga/$itemId"
                "SUMIDOKU_SERVER" -> "$base/api/manga/$itemId"
                else -> base
            }
            val cover = o.optString("thumbnailUrl").ifBlank { o.optString("coverUrl") }
                .takeIf { it.isNotBlank() }
                ?.let { raw ->
                    val resolved = if (raw.startsWith("https://")) raw else "$base/${raw.trimStart('/')}"
                    (NetworkSecurityUtils.validatePublicHttpsUrl(resolved, allowPrivateLanForSelfHosted = allowLan) as? UrlValidationResult.Valid)?.normalizedUrl
                }
            CatalogMediaItem(
                id = itemId,
                title = title,
                author = o.optString("author").ifBlank { manifest.name },
                coverUrl = cover,
                detailUrl = detailEndpoint,
                summary = o.optString("description").ifBlank { o.optString("summary", "Hosted on ${manifest.name}") }.take(200),
                mediaType = preferredMediaType,
                sourceExtensionId = manifest.id,
                ecosystemId = manifest.ecosystem,
            )
        }
    }

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem> =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail {
        val headers = validateAndBuildHeaders(manifest)
        val allowLan = ExtensionPermissionManager.PERM_COMPANION_LAN in manifest.permissions
        val base = manifest.baseUrl.trimEnd('/')
        val chaptersUrl = when (manifest.ecosystem) {
            "SUWAYOMI_SERVER" -> "$base/api/v1/manga/${item.id}/chapters"
            "SUMIDOKU_SERVER" -> "$base/api/manga/${item.id}/chapters"
            else -> item.detailUrl
        }
        val chapters = runCatching {
            val raw = sandbox.fetchBoundedText(manifest, chaptersUrl, allowPrivateLan = allowLan, extraHeaders = headers, retries = 1)
            val arr = if (raw.trimStart().startsWith("[")) JSONArray(raw) else JSONObject(raw).optJSONArray("chapters") ?: JSONArray()
            (0 until minOf(arr.length(), 100)).mapNotNull { idx ->
                val ch = arr.optJSONObject(idx) ?: return@mapNotNull null
                val chId = ch.optString("id", "${idx + 1}")
                val chName = ch.optString("name").ifBlank { ch.optString("title", "Chapter ${idx + 1}") }
                val chNum = ch.optDouble("chapterNumber", (idx + 1).toDouble()).toFloat()
                CatalogChapterItem(
                    id = "${item.id}_ch_$chId",
                    title = chName,
                    number = chNum,
                    url = "$base/api/v1/manga/${item.id}/chapter/$chId",
                )
            }
        }.getOrElse {
            listOf(CatalogChapterItem("${item.id}_srv_1", "Open from Companion Server", 1f, item.detailUrl))
        }
        return CatalogSeriesDetail(
            item = item,
            description = item.summary,
            chapters = chapters,
        )
    }

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        listOf("Companion endpoint: $chapterUrl")

    private fun validateAndBuildHeaders(manifest: ExtensionManifest): Map<String, String> {
        permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
        val host = runCatching { URI(manifest.baseUrl).host.orEmpty() }.getOrDefault("")
        val isLanHost = NetworkSecurityUtils.isPrivateOrLoopbackHost(host)
        if (isLanHost) {
            permissionManager.requirePermission(manifest, ExtensionPermissionManager.PERM_COMPANION_LAN)
        }
        val headers = mutableMapOf<String, String>()
        val token = cryptoVault?.readSecret("companion_token_${manifest.id}")?.trim().orEmpty()
        if (token.isNotEmpty()) {
            headers["Authorization"] = if (token.startsWith("Bearer ", true) || token.startsWith("Basic ", true)) {
                token
            } else {
                "Bearer $token"
            }
        }
        return headers
    }
}

data class ApkInspectionSummary(
    val isValidZip: Boolean,
    val packageName: String?,
    val versionName: String?,
    val versionCode: Long,
    val hasAndroidManifest: Boolean,
    val hasDexBytecode: Boolean,
    val hasNativeLibs: Boolean,
    val entryCount: Int,
    val summary: String,
)

class ApkMetadataRuntimeAdapter(
    private val appContext: Context,
) : ExtensionRuntimeAdapter {
    override val runtimeId = "apk_metadata_inspector"
    override val kind = RuntimeKind.APK_METADATA_INSPECTOR

    override suspend fun initialize(): Result<String> = verifyHealth()

    override suspend fun verifyHealth(): Result<String> = runCatching {
        checkNotNull(appContext.packageManager) { "PackageManager unavailable" }
        val syntheticZip = java.io.ByteArrayOutputStream().apply {
            java.util.zip.ZipOutputStream(this).use { zos ->
                zos.putNextEntry(java.util.zip.ZipEntry("AndroidManifest.xml"))
                zos.write("<manifest/>".toByteArray())
                zos.closeEntry()
            }
        }.toByteArray()
        val zipCheck = inspectApkBytesReadOnly(syntheticZip)
        check(zipCheck.isValidZip && zipCheck.hasAndroidManifest) { "Read-only APK ZIP inspection check failed" }
        "Read-only APK ZIP & PackageManager inspector verified (DEX loading disabled)."
    }

    fun inspectApkBytesReadOnly(apkBytes: ByteArray): ApkInspectionSummary {
        if (apkBytes.isEmpty() || apkBytes.size > MAX_APK_BYTES) {
            return ApkInspectionSummary(
                isValidZip = false,
                packageName = null,
                versionName = null,
                versionCode = 0L,
                hasAndroidManifest = false,
                hasDexBytecode = false,
                hasNativeLibs = false,
                entryCount = 0,
                summary = "APK exceeds 24 MB cap or is empty.",
            )
        }
        var hasManifest = false
        var hasDex = false
        var hasSo = false
        var count = 0
        var totalUncompressed = 0L
        val validZip = runCatching {
            ZipInputStream(ByteArrayInputStream(apkBytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    count++
                    if (count > MAX_APK_ENTRIES) error("APK exceeds entry cap")
                    val name = entry.name.replace('\\', '/')
                    if (name.contains("..") || name.startsWith("/")) error("Unsafe APK entry path")
                    if (name == "AndroidManifest.xml") hasManifest = true
                    if (name.endsWith(".dex")) hasDex = true
                    if (name.endsWith(".so")) hasSo = true
                    if (!entry.isDirectory) {
                        val buf = ByteArray(8192)
                        while (true) {
                            val r = zis.read(buf)
                            if (r <= 0) break
                            totalUncompressed += r
                            if (totalUncompressed > MAX_APK_UNCOMPRESSED) error("APK decompression cap exceeded")
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
            true
        }.getOrDefault(false)

        return ApkInspectionSummary(
            isValidZip = validZip,
            packageName = null,
            versionName = null,
            versionCode = 0L,
            hasAndroidManifest = hasManifest,
            hasDexBytecode = hasDex,
            hasNativeLibs = hasSo,
            entryCount = count,
            summary = if (validZip) {
                "APK archive ($count entries, DEX=$hasDex, nativeLibs=$hasSo)"
            } else {
                "Corrupt or unsafe APK ZIP structure"
            },
        )
    }

    fun inspectApkFileReadOnly(apkFile: File): String? = runCatching {
        if (!apkFile.exists() || apkFile.length() > MAX_APK_BYTES) return@runCatching null
        val pm = appContext.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
        }
        info?.let {
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) it.longVersionCode else @Suppress("DEPRECATION") it.versionCode.toLong()
            "${it.packageName} v${it.versionName ?: "unknown"} ($code)"
        }
    }.getOrNull()

    override suspend fun search(manifest: ExtensionManifest, query: String, preferredMediaType: MediaType): List<CatalogMediaItem> =
        throw UnsupportedOperationException(
            "${manifest.ecosystem} uses Android APK DEX code which is blocked inside AKARI for security/Play policy. Connect a Suwayomi-Server companion or rebuild this source via AI Extension Builder.",
        )

    override suspend fun fetchPopular(manifest: ExtensionManifest, preferredMediaType: MediaType): List<CatalogMediaItem> =
        search(manifest, "", preferredMediaType)

    override suspend fun fetchDetails(manifest: ExtensionManifest, item: CatalogMediaItem): CatalogSeriesDetail =
        throw UnsupportedOperationException("APK DEX execution is disabled in AKARI.")

    override suspend fun extractContentPreview(manifest: ExtensionManifest, chapterUrl: String): List<String> =
        throw UnsupportedOperationException("APK DEX execution is disabled in AKARI.")

    companion object {
        private const val MAX_APK_BYTES = 24 * 1024 * 1024
        private const val MAX_APK_UNCOMPRESSED = 32 * 1024 * 1024L
        private const val MAX_APK_ENTRIES = 1024
    }
}
