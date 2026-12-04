package com.akari.reader.ecosystem

import com.akari.reader.data.model.CompatibilityLevel
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.UniversalExtensionManifest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.ByteArrayInputStream
import java.io.StringReader
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Real format & protocol parsers for all 33 third-party ecosystems.
 * Zero reflection, zero dynamic code loading, bounded memory parsing.
 */
object EcosystemProtocolParsers {

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun JsonObject.str(vararg keys: String): String? {
        for (k in keys) {
            val v = this[k]?.jsonPrimitive?.contentOrNull?.trim()
            if (!v.isNullOrEmpty()) return v
        }
        return null
    }

    private fun JsonObject.intVal(vararg keys: String): Int? {
        for (k in keys) {
            val v = this[k]?.jsonPrimitive?.intOrNull
            if (v != null) return v
        }
        return null
    }

    private fun JsonObject.boolVal(vararg keys: String): Boolean? {
        for (k in keys) {
            val v = this[k]?.jsonPrimitive?.booleanOrNull
            if (v != null) return v
        }
        return null
    }

    private fun normalizeSemver(raw: String?): String {
        if (raw.isNullOrBlank()) return "1.0.0"
        val cleaned = raw.trim().removePrefix("v")
        val parts = cleaned.split('.')
        return when (parts.size) {
            1 -> "${parts[0].toIntOrNull() ?: 1}.0.0"
            2 -> "${parts[0].toIntOrNull() ?: 1}.${parts[1].toIntOrNull() ?: 0}.0"
            else -> cleaned
        }
    }

    /**
     * Parses Mihon / Aniyomi / TachiyomiSY / TachiyomiJ2K / Yokai / Komikku / Tachimanga
     * repository `index.min.json` arrays (or wrapped {"extensions":[...]}).
     */
    fun parseMihonLineageIndex(
        raw: String,
        ecosystem: ExtensionEcosystem,
        contentTypes: Set<ExtensionContentType>,
        extraCaps: Set<ExtensionCapability> = emptySet(),
    ): List<UniversalExtensionManifest> {
        val root = json.parseToJsonElement(raw)
        val arr = when (root) {
            is JsonArray -> root
            is JsonObject -> root["extensions"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val pkg = obj.str("pkg", "id") ?: return@mapNotNull null
            val name = obj.str("name")?.removePrefix("Tachiyomi: ")?.removePrefix("Aniyomi: ") ?: pkg
            val version = normalizeSemver(obj.str("version"))
            val lang = obj.str("lang") ?: "all"
            UniversalExtensionManifest(
                id = pkg,
                name = name,
                version = version,
                ecosystem = ecosystem,
                contentTypes = contentTypes,
                capabilities = setOf(
                    ExtensionCapability.CATALOGUE,
                    ExtensionCapability.SEARCH,
                    ExtensionCapability.METADATA,
                    ExtensionCapability.CHAPTER_LIST,
                    ExtensionCapability.READER_HANDOFF,
                ) + extraCaps,
                permissions = setOf("network.https", "bridge.suwayomi"),
                language = lang,
                compatibility = if (ecosystem == ExtensionEcosystem.MIHON) CompatibilityLevel.NATIVE else CompatibilityLevel.BRIDGED,
            )
        }
    }

    fun parseMangayomiIndex(raw: String): List<UniversalExtensionManifest> {
        val arr = when (val root = json.parseToJsonElement(raw)) {
            is JsonArray -> root
            is JsonObject -> root["extensions"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val id = obj.str("pkg", "id", "name")?.lowercase()?.replace(Regex("[^a-z0-9._-]+"), ".") ?: return@mapNotNull null
            val name = obj.str("name") ?: id
            val itemType = obj.intVal("itemType") ?: 0
            val cTypes = when (itemType) {
                1 -> setOf(ExtensionContentType.ANIME)
                2 -> setOf(ExtensionContentType.NOVEL, ExtensionContentType.LIGHT_NOVEL)
                else -> setOf(ExtensionContentType.MANGA, ExtensionContentType.WEBTOON)
            }
            val caps = buildSet {
                add(ExtensionCapability.CATALOGUE)
                add(ExtensionCapability.SEARCH)
                add(ExtensionCapability.CHAPTER_LIST)
                add(ExtensionCapability.READER_HANDOFF)
                if (itemType == 1) {
                    add(ExtensionCapability.STREAM_RESOLUTION)
                    add(ExtensionCapability.ANIME_PLAYBACK)
                } else if (itemType == 2) {
                    add(ExtensionCapability.NOVEL_CONTENT)
                } else {
                    add(ExtensionCapability.PAGE_RESOLUTION)
                }
            }
            UniversalExtensionManifest(
                id = id,
                name = name,
                version = normalizeSemver(obj.str("version")),
                ecosystem = ExtensionEcosystem.MANGAYOMI,
                contentTypes = cTypes,
                capabilities = caps,
                permissions = setOf("network.https", "descriptor.eval"),
                language = obj.str("lang") ?: "en",
                compatibility = CompatibilityLevel.BRIDGED,
            )
        }
    }

    fun parseAidokuIndex(raw: String): List<UniversalExtensionManifest> {
        val root = json.parseToJsonElement(raw)
        val arr = when (root) {
            is JsonArray -> root
            is JsonObject -> root["sources"]?.jsonArray ?: root["extensions"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val id = obj.str("id") ?: return@mapNotNull null
            val name = obj.str("name") ?: id
            UniversalExtensionManifest(
                id = id,
                name = name,
                version = normalizeSemver(obj.str("version")),
                ecosystem = ExtensionEcosystem.AIDOKU,
                contentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
                capabilities = setOf(
                    ExtensionCapability.CATALOGUE,
                    ExtensionCapability.SEARCH,
                    ExtensionCapability.METADATA,
                    ExtensionCapability.CHAPTER_LIST,
                    ExtensionCapability.PAGE_RESOLUTION,
                    ExtensionCapability.READER_HANDOFF,
                ),
                permissions = setOf("network.https", "manifest.aix"),
                language = obj.str("lang") ?: "en",
                compatibility = CompatibilityLevel.BRIDGED,
            )
        }
    }

    private const val MAX_AIX_PACKAGE_BYTES = 16 * 1024 * 1024
    private const val MAX_MANIFEST_ENTRY_BYTES = 2 * 1024 * 1024
    private const val MAX_ZIP_ENTRIES = 256

    /**
     * Safely inspects an Aidoku .aix ZIP package to extract its JSON source manifest
     * without loading or executing WASM bytecode, blocking ZIP slip traversal and zip bombs.
     */
    fun inspectAidokuAixPackage(bytes: ByteArray): Result<UniversalExtensionManifest> = runCatching {
        require(bytes.size <= MAX_AIX_PACKAGE_BYTES) { "Archive exceeds 16 MB safety limit" }
        var sourceJson: String? = null
        var entryCount = 0
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                entryCount++
                require(entryCount <= MAX_ZIP_ENTRIES) { "Archive exceeds maximum ZIP entry limit ($MAX_ZIP_ENTRIES)" }
                val name = entry.name
                if (name.contains("..") || name.startsWith("/") || name.startsWith("\\")) {
                    throw SecurityException("Blocked unsafe ZIP path traversal entry: $name")
                }
                if (!entry.isDirectory && name.endsWith("source.json", ignoreCase = true)) {
                    val out = java.io.ByteArrayOutputStream()
                    val buf = ByteArray(4096)
                    var total = 0
                    while (true) {
                        val read = zip.read(buf)
                        if (read < 0) break
                        total += read
                        require(total <= MAX_MANIFEST_ENTRY_BYTES) { "Manifest entry exceeds 2 MB safety limit" }
                        out.write(buf, 0, read)
                    }
                    sourceJson = out.toByteArray().decodeToString()
                    break
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        val raw = sourceJson ?: error("Archive does not contain Payload/source.json")
        val obj = json.parseToJsonElement(raw).jsonObject
        val info = obj["info"]?.jsonObject ?: obj
        val id = info.str("id") ?: error("Missing Aidoku source info.id")
        val name = info.str("name") ?: id
        val version = normalizeSemver(info.str("version"))
        UniversalExtensionManifest(
            id = id,
            name = name,
            version = version,
            ecosystem = ExtensionEcosystem.AIDOKU,
            contentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
            capabilities = setOf(
                ExtensionCapability.CATALOGUE,
                ExtensionCapability.SEARCH,
                ExtensionCapability.CHAPTER_LIST,
                ExtensionCapability.PAGE_RESOLUTION,
                ExtensionCapability.READER_HANDOFF,
            ),
            permissions = setOf("network.https", "manifest.aix"),
            language = info.str("lang") ?: "en",
            compatibility = CompatibilityLevel.BRIDGED,
        )
    }

    fun parsePaperbackVersioning(raw: String): List<UniversalExtensionManifest> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val sources = obj["sources"]?.jsonArray ?: JsonArray(emptyList())
        return sources.mapNotNull { el ->
            val src = el as? JsonObject ?: return@mapNotNull null
            val id = src.str("id") ?: return@mapNotNull null
            val name = src.str("name") ?: id
            UniversalExtensionManifest(
                id = "paperback.$id",
                name = name,
                version = normalizeSemver(src.str("version")),
                ecosystem = ExtensionEcosystem.PAPERBACK,
                contentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
                capabilities = setOf(
                    ExtensionCapability.CATALOGUE,
                    ExtensionCapability.SEARCH,
                    ExtensionCapability.METADATA,
                    ExtensionCapability.CHAPTER_LIST,
                    ExtensionCapability.PAGE_RESOLUTION,
                    ExtensionCapability.READER_HANDOFF,
                ),
                permissions = setOf("network.https", "paperback.versioning"),
                language = src.str("lang") ?: "en",
                compatibility = CompatibilityLevel.BRIDGED,
            )
        }
    }

    fun parseLnReaderPlugins(raw: String): List<UniversalExtensionManifest> {
        val arr = when (val root = json.parseToJsonElement(raw)) {
            is JsonArray -> root
            is JsonObject -> root["plugins"]?.jsonArray ?: root["extensions"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val id = obj.str("id") ?: return@mapNotNull null
            val name = obj.str("name") ?: id
            UniversalExtensionManifest(
                id = "lnreader.$id",
                name = name,
                version = normalizeSemver(obj.str("version")),
                ecosystem = ExtensionEcosystem.LNREADER,
                contentTypes = setOf(ExtensionContentType.LIGHT_NOVEL, ExtensionContentType.NOVEL),
                capabilities = setOf(
                    ExtensionCapability.CATALOGUE,
                    ExtensionCapability.SEARCH,
                    ExtensionCapability.METADATA,
                    ExtensionCapability.CHAPTER_LIST,
                    ExtensionCapability.NOVEL_CONTENT,
                    ExtensionCapability.DOWNLOAD,
                    ExtensionCapability.READER_HANDOFF,
                ),
                permissions = setOf("network.https"),
                language = obj.str("lang") ?: "en",
                compatibility = CompatibilityLevel.BRIDGED,
            )
        }
    }

    fun parseShosetsuIndex(raw: String): List<UniversalExtensionManifest> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val scripts = obj["scripts"]?.jsonArray ?: obj["extensions"]?.jsonArray ?: JsonArray(emptyList())
        return scripts.mapNotNull { el ->
            val item = el as? JsonObject ?: return@mapNotNull null
            val id = item.str("id", "fileName") ?: return@mapNotNull null
            val name = item.str("name") ?: id
            UniversalExtensionManifest(
                id = "shosetsu.$id",
                name = name,
                version = normalizeSemver(item.str("ver", "version")),
                ecosystem = ExtensionEcosystem.SHOSETSU,
                contentTypes = setOf(ExtensionContentType.LIGHT_NOVEL, ExtensionContentType.NOVEL),
                capabilities = setOf(
                    ExtensionCapability.CATALOGUE,
                    ExtensionCapability.SEARCH,
                    ExtensionCapability.CHAPTER_LIST,
                    ExtensionCapability.NOVEL_CONTENT,
                    ExtensionCapability.READER_HANDOFF,
                ),
                permissions = setOf("network.https", "lua.metadata"),
                language = item.str("lang") ?: "en",
                compatibility = CompatibilityLevel.BRIDGED,
            )
        }
    }

    fun parseCloudStreamRepo(raw: String): List<UniversalExtensionManifest> {
        val root = json.parseToJsonElement(raw)
        if (root is JsonObject && root["plugins"] == null && root["pluginLists"] != null) {
            val name = root.str("name") ?: "CloudStream Repository"
            val id = name.lowercase().replace(Regex("[^a-z0-9._-]+"), ".").trim('.')
            return listOf(
                UniversalExtensionManifest(
                    id = "cs3.repo.$id",
                    name = name,
                    version = normalizeSemver(root.str("manifestVersion")),
                    ecosystem = ExtensionEcosystem.CLOUDSTREAM,
                    contentTypes = setOf(ExtensionContentType.ANIME),
                    capabilities = setOf(
                        ExtensionCapability.CATALOGUE,
                        ExtensionCapability.SEARCH,
                        ExtensionCapability.METADATA,
                        ExtensionCapability.CHAPTER_LIST,
                        ExtensionCapability.STREAM_RESOLUTION,
                        ExtensionCapability.ANIME_PLAYBACK,
                    ),
                    permissions = setOf("network.https", "media3.stream"),
                    language = "en",
                    compatibility = CompatibilityLevel.BRIDGED,
                ),
            )
        }
        val arr = when (root) {
            is JsonArray -> root
            is JsonObject -> root["plugins"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val id = obj.str("internalName", "id", "name")?.lowercase()?.replace(Regex("[^a-z0-9._-]+"), ".")
                ?: return@mapNotNull null
            val name = obj.str("name", "internalName") ?: id
            UniversalExtensionManifest(
                id = "cs3.$id",
                name = name,
                version = normalizeSemver(obj.str("version")),
                ecosystem = ExtensionEcosystem.CLOUDSTREAM,
                contentTypes = setOf(ExtensionContentType.ANIME),
                capabilities = setOf(
                    ExtensionCapability.CATALOGUE,
                    ExtensionCapability.SEARCH,
                    ExtensionCapability.METADATA,
                    ExtensionCapability.CHAPTER_LIST,
                    ExtensionCapability.STREAM_RESOLUTION,
                    ExtensionCapability.ANIME_PLAYBACK,
                ),
                permissions = setOf("network.https", "media3.stream"),
                language = obj.str("language", "lang") ?: "en",
                compatibility = CompatibilityLevel.BRIDGED,
            )
        }
    }

    fun parseMiruIndex(raw: String): List<UniversalExtensionManifest> {
        val arr = when (val root = json.parseToJsonElement(raw)) {
            is JsonArray -> root
            is JsonObject -> root["extensions"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val id = obj.str("package", "id") ?: return@mapNotNull null
            val name = obj.str("name") ?: id
            val typeStr = obj.str("type")?.lowercase() ?: "manga"
            val cTypes = when (typeStr) {
                "bangumi", "anime" -> setOf(ExtensionContentType.ANIME)
                "fikushon", "novel" -> setOf(ExtensionContentType.NOVEL, ExtensionContentType.LIGHT_NOVEL)
                else -> setOf(ExtensionContentType.MANGA, ExtensionContentType.WEBTOON)
            }
            val caps = buildSet {
                add(ExtensionCapability.CATALOGUE)
                add(ExtensionCapability.SEARCH)
                add(ExtensionCapability.CHAPTER_LIST)
                add(ExtensionCapability.READER_HANDOFF)
                if (ExtensionContentType.ANIME in cTypes) {
                    add(ExtensionCapability.STREAM_RESOLUTION)
                    add(ExtensionCapability.ANIME_PLAYBACK)
                } else if (ExtensionContentType.NOVEL in cTypes) {
                    add(ExtensionCapability.NOVEL_CONTENT)
                } else {
                    add(ExtensionCapability.PAGE_RESOLUTION)
                }
            }
            UniversalExtensionManifest(
                id = id,
                name = name,
                version = normalizeSemver(obj.str("version")),
                ecosystem = ExtensionEcosystem.MIRU,
                contentTypes = cTypes,
                capabilities = caps,
                permissions = setOf("network.https"),
                language = obj.str("lang") ?: "en",
                compatibility = CompatibilityLevel.BRIDGED,
            )
        }
    }

    fun parseGenericDescriptorIndex(
        raw: String,
        ecosystem: ExtensionEcosystem,
        contentTypes: Set<ExtensionContentType>,
        capabilities: Set<ExtensionCapability>,
    ): List<UniversalExtensionManifest> {
        val root = json.parseToJsonElement(raw)
        val arr = when (root) {
            is JsonArray -> root
            is JsonObject -> root["extensions"]?.jsonArray
                ?: root["sources"]?.jsonArray
                ?: root["connectors"]?.jsonArray
                ?: root["providers"]?.jsonArray
                ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return arr.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val rawId = obj.str("id", "pkg", "domain", "name") ?: return@mapNotNull null
            val id = rawId.lowercase().replace(Regex("[^a-z0-9._-]+"), ".").trim('.')
            val name = obj.str("name", "title") ?: id
            UniversalExtensionManifest(
                id = "${ecosystem.stableId}.$id",
                name = name,
                version = normalizeSemver(obj.str("version")),
                ecosystem = ecosystem,
                contentTypes = contentTypes,
                capabilities = capabilities,
                permissions = setOf("network.https"),
                language = obj.str("lang", "language") ?: "en",
                compatibility = CompatibilityLevel.BRIDGED,
            )
        }
    }

    fun parseStremioManifest(raw: String): UniversalExtensionManifest {
        val obj = json.parseToJsonElement(raw).jsonObject
        val id = obj.str("id") ?: error("Stremio manifest missing id")
        val name = obj.str("name") ?: id
        val version = normalizeSemver(obj.str("version"))
        return UniversalExtensionManifest(
            id = id,
            name = name,
            version = version,
            ecosystem = ExtensionEcosystem.STREMIO_ADDON,
            contentTypes = setOf(ExtensionContentType.ANIME),
            capabilities = setOf(
                ExtensionCapability.CATALOGUE,
                ExtensionCapability.SEARCH,
                ExtensionCapability.METADATA,
                ExtensionCapability.CHAPTER_LIST,
                ExtensionCapability.STREAM_RESOLUTION,
                ExtensionCapability.ANIME_PLAYBACK,
            ),
            permissions = setOf("network.https", "media3.stream"),
            language = "en",
            compatibility = CompatibilityLevel.REMOTE,
        )
    }

    fun parseStremioCatalog(raw: String, sourceId: String): List<EcosystemMediaItem> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val metas = obj["metas"]?.jsonArray ?: JsonArray(emptyList())
        return metas.mapNotNull { el ->
            val m = el as? JsonObject ?: return@mapNotNull null
            val id = m.str("id") ?: return@mapNotNull null
            val title = m.str("name") ?: id
            val type = m.str("type") ?: "series"
            EcosystemMediaItem(
                id = "$type:$id",
                ecosystem = ExtensionEcosystem.STREMIO_ADDON,
                sourceId = sourceId,
                title = title,
                url = "stremio://$type/$id",
                coverUrl = m.str("poster"),
                description = m.str("description").orEmpty(),
                contentType = ExtensionContentType.ANIME,
                status = "Ongoing",
            )
        }
    }

    fun parseStremioMetaUnits(raw: String, mediaId: String): List<EcosystemContentUnit> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val meta = obj["meta"]?.jsonObject ?: return emptyList()
        val videos = meta["videos"]?.jsonArray ?: JsonArray(emptyList())
        return videos.mapIndexedNotNull { index, el ->
            val v = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = v.str("id") ?: return@mapIndexedNotNull null
            val epNum = v.intVal("episode", "number")?.toFloat() ?: (index + 1).toFloat()
            val title = v.str("title", "name") ?: "Episode ${epNum.toInt()}"
            EcosystemContentUnit(
                id = id,
                mediaId = mediaId,
                ecosystem = ExtensionEcosystem.STREMIO_ADDON,
                title = title,
                number = epNum,
                url = id,
                contentType = ExtensionContentType.ANIME,
            )
        }
    }

    fun parseStremioStreams(raw: String): List<EcosystemVideoStream> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val streams = obj["streams"]?.jsonArray ?: JsonArray(emptyList())
        return streams.mapNotNull { el ->
            val s = el as? JsonObject ?: return@mapNotNull null
            val url = s.str("url") ?: return@mapNotNull null
            val label = s.str("title", "name") ?: "Direct Stream"
            val mime = if (url.contains(".m3u8", ignoreCase = true)) "application/x-mpegURL" else "video/mp4"
            val firstSub = s["subtitles"]?.jsonArray?.firstOrNull() as? JsonObject
            EcosystemVideoStream(
                label = label,
                streamUrl = url,
                mimeType = mime,
                subtitleUrl = firstSub?.str("url"),
                subtitleLang = firstSub?.str("lang"),
            )
        }
    }

    private fun newSafeXmlBuilder() = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
        runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
        runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
        runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        isExpandEntityReferences = false
    }.newDocumentBuilder()

    private fun Element.firstChildText(vararg localNames: String): String {
        val nodes = childNodes
        for (i in 0 until nodes.length) {
            val n = nodes.item(i) as? Element ?: continue
            val local = n.localName ?: n.tagName.substringAfter(':')
            if (local in localNames) {
                val txt = n.textContent?.trim().orEmpty()
                if (txt.isNotEmpty()) return txt
            }
        }
        return ""
    }

    fun parseOpdsAtomFeed(raw: String, ecosystem: ExtensionEcosystem, sourceId: String): List<EcosystemMediaItem> {
        val doc = newSafeXmlBuilder().parse(InputSource(StringReader(raw)))
        val entries = doc.getElementsByTagNameNS("*", "entry").let { nsList ->
            if (nsList.length > 0) nsList else doc.getElementsByTagName("entry")
        }
        val items = mutableListOf<EcosystemMediaItem>()
        for (i in 0 until entries.length) {
            val entry = entries.item(i) as? Element ?: continue
            val id = entry.firstChildText("id")
            val title = entry.firstChildText("title")
            if (title.isBlank()) continue
            val summary = entry.firstChildText("summary", "content")
            var author = ""
            val authorNodes = entry.getElementsByTagNameNS("*", "author").let {
                if (it.length > 0) it else entry.getElementsByTagName("author")
            }
            if (authorNodes.length > 0) {
                author = (authorNodes.item(0) as? Element)?.firstChildText("name").orEmpty()
            }
            var linkHref = ""
            var coverHref: String? = null
            val links = entry.getElementsByTagNameNS("*", "link").let {
                if (it.length > 0) it else entry.getElementsByTagName("link")
            }
            for (l in 0 until links.length) {
                val link = links.item(l) as? Element ?: continue
                val rel = link.getAttribute("rel").orEmpty()
                val href = link.getAttribute("href").orEmpty()
                if (rel.contains("image") || rel.contains("thumbnail")) {
                    if (coverHref == null && href.isNotBlank()) coverHref = href
                } else if (href.isNotBlank() && linkHref.isBlank()) {
                    linkHref = href
                }
            }
            items += EcosystemMediaItem(
                id = id.ifBlank { linkHref.ifBlank { title } },
                ecosystem = ecosystem,
                sourceId = sourceId,
                title = title,
                url = linkHref.ifBlank { id },
                coverUrl = coverHref,
                author = author,
                description = summary,
                contentType = if (linkHref.endsWith(".cbz", true)) ExtensionContentType.MANGA else ExtensionContentType.NOVEL,
            )
        }
        return items
    }

    fun parseRssOrAtomFeed(raw: String, sourceId: String): List<EcosystemMediaItem> {
        val trimmed = raw.trimStart()
        if (trimmed.startsWith("{")) {
            val obj = json.parseToJsonElement(raw).jsonObject
            val arr = obj["items"]?.jsonArray ?: JsonArray(emptyList())
            return arr.mapNotNull { el ->
                val item = el as? JsonObject ?: return@mapNotNull null
                val title = item.str("title") ?: return@mapNotNull null
                val url = item.str("url", "id") ?: return@mapNotNull null
                EcosystemMediaItem(
                    id = item.str("id") ?: url,
                    ecosystem = ExtensionEcosystem.WEB_API,
                    sourceId = sourceId,
                    title = title,
                    url = url,
                    coverUrl = item.str("image", "banner_image"),
                    description = item.str("summary", "content_text").orEmpty(),
                    contentType = ExtensionContentType.NOVEL,
                )
            }
        }
        val doc = newSafeXmlBuilder().parse(InputSource(StringReader(raw)))
        val items = mutableListOf<EcosystemMediaItem>()
        val atomEntries = doc.getElementsByTagNameNS("*", "entry").let {
            if (it.length > 0) it else doc.getElementsByTagName("entry")
        }
        if (atomEntries.length > 0) {
            return parseOpdsAtomFeed(raw, ExtensionEcosystem.WEB_API, sourceId)
        }
        val rssItems = doc.getElementsByTagName("item")
        for (i in 0 until rssItems.length) {
            val el = rssItems.item(i) as? Element ?: continue
            val title = el.firstChildText("title")
            val link = el.firstChildText("link")
            val desc = el.firstChildText("description", "summary")
            if (title.isNotBlank()) {
                items += EcosystemMediaItem(
                    id = link.ifBlank { title },
                    ecosystem = ExtensionEcosystem.WEB_API,
                    sourceId = sourceId,
                    title = title,
                    url = link,
                    description = desc,
                    contentType = ExtensionContentType.NOVEL,
                )
            }
        }
        return items
    }

    fun parseKomgaSeries(raw: String, baseUrl: String, sourceId: String): List<EcosystemMediaItem> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val content = obj["content"]?.jsonArray ?: JsonArray(emptyList())
        return content.mapNotNull { el ->
            val s = el as? JsonObject ?: return@mapNotNull null
            val id = s.str("id") ?: return@mapNotNull null
            val meta = s["metadata"]?.jsonObject
            val title = meta?.str("title") ?: s.str("name") ?: id
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.KOMGA,
                sourceId = sourceId,
                title = title,
                url = "${baseUrl.trimEnd('/')}/api/v1/series/$id",
                coverUrl = "${baseUrl.trimEnd('/')}/api/v1/series/$id/thumbnail",
                description = meta?.str("summary").orEmpty(),
                contentType = ExtensionContentType.MANGA,
                status = meta?.str("status") ?: "Ongoing",
            )
        }
    }

    fun parseKomgaBooks(raw: String, baseUrl: String, mediaId: String): List<EcosystemContentUnit> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val content = obj["content"]?.jsonArray ?: JsonArray(emptyList())
        return content.mapIndexedNotNull { idx, el ->
            val b = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = b.str("id") ?: return@mapIndexedNotNull null
            val meta = b["metadata"]?.jsonObject
            val title = meta?.str("title") ?: b.str("name") ?: "Book ${idx + 1}"
            val num = meta?.str("number")?.toFloatOrNull() ?: b.intVal("number")?.toFloat() ?: (idx + 1).toFloat()
            val pageCount = b["media"]?.jsonObject?.intVal("pagesCount") ?: 6
            val cleanBase = baseUrl.trimEnd('/')
            EcosystemContentUnit(
                id = id,
                mediaId = mediaId,
                ecosystem = ExtensionEcosystem.KOMGA,
                title = title,
                number = num,
                url = "$cleanBase/api/v1/books/$id",
                contentType = ExtensionContentType.MANGA,
                pageUrls = (1..pageCount.coerceAtMost(200)).map { p -> "$cleanBase/api/v1/books/$id/pages/$p" },
            )
        }
    }

    fun parseKavitaSeries(raw: String, baseUrl: String, sourceId: String): List<EcosystemMediaItem> {
        val arr = when (val root = json.parseToJsonElement(raw)) {
            is JsonArray -> root
            is JsonObject -> root["series"]?.jsonArray ?: root["result"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        val cleanBase = baseUrl.trimEnd('/')
        return arr.mapNotNull { el ->
            val s = el as? JsonObject ?: return@mapNotNull null
            val id = s.str("id", "seriesId") ?: s.intVal("id", "seriesId")?.toString() ?: return@mapNotNull null
            val title = s.str("name", "localizedName") ?: id
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.KAVITA,
                sourceId = sourceId,
                title = title,
                url = "$cleanBase/api/Series/$id",
                coverUrl = "$cleanBase/api/Image/series-cover?seriesId=$id",
                description = s.str("summary").orEmpty(),
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    fun parseLanraragiArchives(raw: String, baseUrl: String, sourceId: String): List<EcosystemMediaItem> {
        val root = json.parseToJsonElement(raw)
        val arr = when (root) {
            is JsonArray -> root
            is JsonObject -> root["data"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        val cleanBase = baseUrl.trimEnd('/')
        return arr.mapNotNull { el ->
            val a = el as? JsonObject ?: return@mapNotNull null
            val arcid = a.str("arcid") ?: return@mapNotNull null
            val title = a.str("title") ?: arcid
            val tags = a.str("tags").orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
            EcosystemMediaItem(
                id = arcid,
                ecosystem = ExtensionEcosystem.LANRARAGI,
                sourceId = sourceId,
                title = title,
                url = "$cleanBase/api/archives/$arcid/metadata",
                coverUrl = "$cleanBase/api/archives/$arcid/thumbnail",
                genres = tags.take(8),
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    fun parseJellyfinItems(raw: String, baseUrl: String, sourceId: String): List<EcosystemMediaItem> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val items = obj["Items"]?.jsonArray ?: JsonArray(emptyList())
        val cleanBase = baseUrl.trimEnd('/')
        return items.mapNotNull { el ->
            val it = el as? JsonObject ?: return@mapNotNull null
            val id = it.str("Id") ?: return@mapNotNull null
            val name = it.str("Name") ?: id
            val typeStr = it.str("Type")?.lowercase().orEmpty()
            val cType = when {
                typeStr.contains("book") -> ExtensionContentType.NOVEL
                typeStr.contains("comic") -> ExtensionContentType.MANGA
                else -> ExtensionContentType.ANIME
            }
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.JELLYFIN,
                sourceId = sourceId,
                title = name,
                url = "$cleanBase/Items/$id",
                coverUrl = "$cleanBase/Items/$id/Images/Primary",
                description = it.str("Overview").orEmpty(),
                contentType = cType,
            )
        }
    }

    fun parseMangaDexSearch(raw: String, sourceId: String): List<EcosystemMediaItem> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val data = obj["data"]?.jsonArray ?: JsonArray(emptyList())
        return data.mapNotNull { el ->
            val item = el as? JsonObject ?: return@mapNotNull null
            val id = item.str("id") ?: return@mapNotNull null
            val attrs = item["attributes"]?.jsonObject ?: JsonObject(emptyMap())
            val titleObj = attrs["title"]?.jsonObject
            val title = titleObj?.str("en", "ja-ro", "ja")
                ?: titleObj?.values?.firstOrNull()?.jsonPrimitive?.contentOrNull
                ?: id
            val descObj = attrs["description"]?.jsonObject
            val desc = descObj?.str("en").orEmpty()
            val coverRel = item["relationships"]?.jsonArray?.firstOrNull {
                (it as? JsonObject)?.str("type") == "cover_art"
            } as? JsonObject
            val coverFile = coverRel?.get("attributes")?.jsonObject?.str("fileName")
            val coverUrl = coverFile?.let { "https://uploads.mangadex.org/covers/$id/$it.256.jpg" }
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.MANGADEX_API,
                sourceId = sourceId,
                title = title,
                url = "https://api.mangadex.org/manga/$id",
                coverUrl = coverUrl,
                description = desc,
                contentType = ExtensionContentType.MANGA,
                status = attrs.str("status")?.replaceFirstChar { c -> c.uppercase() } ?: "Ongoing",
            )
        }
    }

    fun parseMangaDexFeed(raw: String, mediaId: String): List<EcosystemContentUnit> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val data = obj["data"]?.jsonArray ?: JsonArray(emptyList())
        return data.mapIndexedNotNull { idx, el ->
            val item = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = item.str("id") ?: return@mapIndexedNotNull null
            val attrs = item["attributes"]?.jsonObject ?: JsonObject(emptyMap())
            val chStr = attrs.str("chapter")
            val chNum = chStr?.toFloatOrNull() ?: (idx + 1).toFloat()
            val chTitle = attrs.str("title")
            val label = buildString {
                if (chStr != null) append("Ch. $chStr") else append("Chapter ${idx + 1}")
                if (!chTitle.isNullOrBlank()) append(": $chTitle")
            }
            EcosystemContentUnit(
                id = id,
                mediaId = mediaId,
                ecosystem = ExtensionEcosystem.MANGADEX_API,
                title = label,
                number = chNum,
                url = "https://api.mangadex.org/at-home/server/$id",
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    fun parseMangaDexAtHomePages(raw: String): List<EcosystemPage> {
        val obj = json.parseToJsonElement(raw).jsonObject
        val baseUrl = obj.str("baseUrl")?.trimEnd('/') ?: return emptyList()
        val chObj = obj["chapter"]?.jsonObject ?: return emptyList()
        val hash = chObj.str("hash") ?: return emptyList()
        val files = chObj["data"]?.jsonArray ?: chObj["dataSaver"]?.jsonArray ?: return emptyList()
        val folder = if (chObj["data"] != null) "data" else "data-saver"
        return files.mapIndexedNotNull { idx, el ->
            val file = el.jsonPrimitive.contentOrNull ?: return@mapIndexedNotNull null
            EcosystemPage(index = idx, imageUrl = "$baseUrl/$folder/$hash/$file")
        }
    }

    fun parseSuwayomiMangaList(raw: String, baseUrl: String, sourceId: String): List<EcosystemMediaItem> {
        val root = json.parseToJsonElement(raw)
        val arr = when (root) {
            is JsonArray -> root
            is JsonObject -> root["mangaList"]?.jsonArray ?: root["nodes"]?.jsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        val cleanBase = baseUrl.trimEnd('/')
        return arr.mapNotNull { el ->
            val m = el as? JsonObject ?: return@mapNotNull null
            val id = m.str("id") ?: m.intVal("id")?.toString() ?: return@mapNotNull null
            val title = m.str("title") ?: id
            val thumb = m.str("thumbnailUrl")?.let { if (it.startsWith("http")) it else "$cleanBase$it" }
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.SUWAYOMI,
                sourceId = sourceId,
                title = title,
                url = "$cleanBase/api/v1/manga/$id",
                coverUrl = thumb,
                author = m.str("author").orEmpty(),
                description = m.str("description").orEmpty(),
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    fun extractHtmlParagraphs(html: String): String {
        val cleaned = html
            .replace(Regex("(?is)<script[^>]*>.*?</script>"), " ")
            .replace(Regex("(?is)<style[^>]*>.*?</style>"), " ")
            .replace(Regex("(?i)<br\\s*/?>"), "\n")
            .replace(Regex("(?i)</p>"), "\n\n")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
        return cleaned.lines()
            .map { it.trim().replace(Regex("\\s+"), " ") }
            .filter { it.isNotEmpty() }
            .joinToString("\n\n")
    }

    fun extractHtmlImageUrls(html: String, baseUrl: String): List<String> {
        val regex = Regex("""(?i)<img[^>]+src\s*=\s*["']([^"']+)["']""")
        val cleanBase = baseUrl.trimEnd('/')
        return regex.findAll(html).mapNotNull { match ->
            val raw = match.groupValues[1].trim()
            when {
                raw.startsWith("https://", true) -> raw
                raw.startsWith("http://", true) && cleanBase.startsWith("http://") -> raw
                raw.startsWith("/") -> "$cleanBase$raw"
                else -> null
            }
        }.distinct().toList()
    }
}
