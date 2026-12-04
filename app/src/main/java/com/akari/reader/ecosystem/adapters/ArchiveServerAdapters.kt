package com.akari.reader.ecosystem.adapters

import com.akari.reader.data.model.CompatibilityLevel
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.ecosystem.EcosystemAuthMode
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemDescriptor
import com.akari.reader.ecosystem.EcosystemHttpClient
import com.akari.reader.ecosystem.EcosystemMediaDetails
import com.akari.reader.ecosystem.EcosystemMediaItem
import com.akari.reader.ecosystem.EcosystemProtocolParsers
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import com.akari.reader.ecosystem.EcosystemRuntimeType
import com.akari.reader.ecosystem.EcosystemSource
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URLEncoder

/**
 * Group D: Self-Hosted Comic & Archive Server Clients
 * (Komga, Kavita, LANraragi, YACReaderLibrary).
 */
class KomgaAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.KOMGA,
        stableId = "komga",
        displayName = "Komga",
        adapterVersion = "1.5.0",
        originalPlatform = "Self-hosted Server (JVM / Docker)",
        packageFormat = "Komga REST API v1/v2 (/api/v1/series, /books)",
        runtimeType = EcosystemRuntimeType.SERVER_API_CLIENT,
        sourceProtocol = "Komga HTTPS REST API + X-API-Key",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
        installMethod = "Server endpoint & API-Key registration",
        updateMechanism = "Live server library polling",
        authMode = EcosystemAuthMode.SERVER_CREDENTIALS,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "MIT",
        redistributionNotes = "MIT server API client; no server binaries bundled.",
        executionBoundaryNote = "Live HTTPS/LAN REST v1 client with X-API-Key authentication",
        defaultRepoIndexUrl = "https://extensions.akari.local/komga/index.json",
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.FILTERS,
        ExtensionCapability.DOWNLOAD,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.KOMGA,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        listOf(
            EcosystemSource(
                id = "komga.server",
                ecosystem = ExtensionEcosystem.KOMGA,
                name = "Komga Server",
                language = "all",
                baseUrl = config.baseUrl,
                contentTypes = descriptor.supportedContentTypes,
                requiresServerConfig = config.baseUrl.isBlank(),
            ),
        )
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Komga server URL to search series" }
        val headers = if (config.apiToken.isNotBlank()) mapOf("X-API-Key" to config.apiToken.trim()) else emptyMap()
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(ExtensionEcosystem.KOMGA, "$clean/api/v1/series?search=$enc", config, headers).getOrThrow()
        EcosystemProtocolParsers.parseKomgaSeries(raw, clean, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Komga server URL to load books" }
        val headers = if (config.apiToken.isNotBlank()) mapOf("X-API-Key" to config.apiToken.trim()) else emptyMap()
        val raw = http.getString(ExtensionEcosystem.KOMGA, "$clean/api/v1/series/${item.id}/books", config, headers).getOrThrow()
        EcosystemProtocolParsers.parseKomgaBooks(raw, clean, item.id)
    }
}

class KavitaAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.KAVITA,
        stableId = "kavita",
        displayName = "Kavita",
        adapterVersion = "1.5.0",
        originalPlatform = "Self-hosted Server (.NET / Docker)",
        packageFormat = "Kavita REST API (/api/Series, /api/Reader)",
        runtimeType = EcosystemRuntimeType.SERVER_API_CLIENT,
        sourceProtocol = "Kavita HTTPS REST API + Bearer JWT",
        supportedContentTypes = setOf(
            ExtensionContentType.MANGA,
            ExtensionContentType.COMIC,
            ExtensionContentType.NOVEL,
            ExtensionContentType.LIGHT_NOVEL,
        ),
        installMethod = "Server endpoint & API/JWT registration",
        updateMechanism = "Live server series sync",
        authMode = EcosystemAuthMode.SERVER_CREDENTIALS,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "GPL-3.0 (Standard HTTP REST client — zero GPL server code linked)",
        redistributionNotes = "Pure REST/OPDS HTTP client talking to user's Kavita server.",
        executionBoundaryNote = "Live HTTPS/LAN REST client supporting both Manga pages and EPUB/Novel chapters",
        defaultRepoIndexUrl = "https://extensions.akari.local/kavita/index.json",
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.NOVEL_CONTENT,
        ExtensionCapability.DOWNLOAD,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.KAVITA,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        listOf(
            EcosystemSource(
                id = "kavita.server",
                ecosystem = ExtensionEcosystem.KAVITA,
                name = "Kavita Server",
                language = "all",
                baseUrl = config.baseUrl,
                contentTypes = descriptor.supportedContentTypes,
                requiresServerConfig = config.baseUrl.isBlank(),
            ),
        )
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Kavita server URL to search series" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(ExtensionEcosystem.KAVITA, "$clean/api/Search/search?queryString=$enc", config).getOrThrow()
        EcosystemProtocolParsers.parseKavitaSeries(raw, clean, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Kavita server URL to load chapters" }
        val raw = http.getString(ExtensionEcosystem.KAVITA, "$clean/api/Series/volumes?seriesId=${item.id}", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        val units = mutableListOf<EcosystemContentUnit>()
        arr.forEach { volEl ->
            val vol = volEl as? JsonObject ?: return@forEach
            val chapters = vol["chapters"]?.jsonArray ?: JsonArray(emptyList())
            chapters.forEachIndexed { idx, chEl ->
                val ch = chEl as? JsonObject ?: return@forEachIndexed
                val chId = ch["id"]?.jsonPrimitive?.contentOrNull ?: ch["id"]?.jsonPrimitive?.intOrNull?.toString() ?: "$idx"
                val pages = ch["pages"]?.jsonPrimitive?.intOrNull ?: 6
                units += EcosystemContentUnit(
                    id = chId,
                    mediaId = item.id,
                    ecosystem = ExtensionEcosystem.KAVITA,
                    title = ch["titleName"]?.jsonPrimitive?.contentOrNull ?: ch["range"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}",
                    number = ch["number"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: (idx + 1).toFloat(),
                    url = "$clean/api/Book/$chId/book-resources",
                    contentType = item.contentType,
                    pageUrls = (0 until pages.coerceAtMost(200)).map { p -> "$clean/api/Reader/image?chapterId=$chId&page=$p" },
                )
            }
        }
        units
    }
}

class LanraragiAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.LANRARAGI,
        stableId = "lanraragi",
        displayName = "LANraragi",
        adapterVersion = "1.4.0",
        originalPlatform = "Self-hosted Archive Server (Perl / Docker)",
        packageFormat = "LANraragi REST API (/api/archives, /api/search)",
        runtimeType = EcosystemRuntimeType.SERVER_API_CLIENT,
        sourceProtocol = "LANraragi HTTPS REST API",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
        installMethod = "Server endpoint registration",
        updateMechanism = "Live archive index polling",
        authMode = EcosystemAuthMode.SERVER_CREDENTIALS,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "MIT",
        redistributionNotes = "MIT upstream server API; pure HTTPS REST client.",
        executionBoundaryNote = "Live HTTPS/LAN REST client for LANraragi archives & pages",
        defaultRepoIndexUrl = "https://extensions.akari.local/lanraragi/index.json",
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.DOWNLOAD,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.LANRARAGI,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        listOf(
            EcosystemSource(
                id = "lanraragi.server",
                ecosystem = ExtensionEcosystem.LANRARAGI,
                name = "LANraragi Server",
                language = "all",
                baseUrl = config.baseUrl,
                contentTypes = descriptor.supportedContentTypes,
                requiresServerConfig = config.baseUrl.isBlank(),
            ),
        )
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure LANraragi server URL to search archives" }
        val url = if (query.isBlank()) "$clean/api/archives" else "$clean/api/search?filter=${URLEncoder.encode(query, "UTF-8")}"
        val raw = http.getString(ExtensionEcosystem.LANRARAGI, url, config).getOrThrow()
        EcosystemProtocolParsers.parseLanraragiArchives(raw, clean, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure LANraragi server URL to load archive pages" }
        val raw = http.getString(ExtensionEcosystem.LANRARAGI, "$clean/api/archives/${item.id}/files", config).getOrThrow()
        val obj = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonObject
        val pages = obj["pages"]?.jsonArray?.mapNotNull { el ->
            val p = el.jsonPrimitive.contentOrNull ?: return@mapNotNull null
            if (p.startsWith("http")) p else "$clean/${p.trimStart('.', '/')}"
        }.orEmpty()
        listOf(
            EcosystemContentUnit(
                id = item.id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.LANRARAGI,
                title = item.title,
                number = 1f,
                url = "$clean/api/archives/${item.id}/files",
                contentType = ExtensionContentType.MANGA,
                pageUrls = pages,
            ),
        )
    }
}

class YacReaderAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.YACREADER,
        stableId = "yacreader",
        displayName = "YACReaderLibrary",
        adapterVersion = "1.2.0",
        originalPlatform = "Desktop / Headless Server (C++ / Qt)",
        packageFormat = "YACReaderLibrary v2 JSON & OPDS feed",
        runtimeType = EcosystemRuntimeType.OPDS_ATOM_PARSER,
        sourceProtocol = "YACReaderLibrary OPDS / v2 JSON",
        supportedContentTypes = setOf(ExtensionContentType.COMIC, ExtensionContentType.MANGA),
        installMethod = "Server endpoint registration",
        updateMechanism = "Live library folder sync",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "GPL-3.0 (Standard OPDS/HTTP client — zero GPL C++ code linked)",
        redistributionNotes = "Pure HTTP/OPDS client connecting to user's YACReaderLibrary server.",
        executionBoundaryNote = "Live OPDS/JSON reader client into Akari Manga/Comic Reader",
        defaultRepoIndexUrl = "https://extensions.akari.local/yacreader/index.json",
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.YACREADER,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        listOf(
            EcosystemSource(
                id = "yacreader.server",
                ecosystem = ExtensionEcosystem.YACREADER,
                name = "YACReaderLibrary Server",
                language = "all",
                baseUrl = config.baseUrl,
                contentTypes = descriptor.supportedContentTypes,
                requiresServerConfig = config.baseUrl.isBlank(),
            ),
        )
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure YACReaderLibrary server URL to search comics" }
        val url = if (query.isBlank()) "$clean/opds" else "$clean/v2/search?q=${URLEncoder.encode(query, "UTF-8")}"
        val raw = http.getString(ExtensionEcosystem.YACREADER, url, config).getOrThrow()
        if (raw.trimStart().startsWith("<")) {
            EcosystemProtocolParsers.parseOpdsAtomFeed(raw, ExtensionEcosystem.YACREADER, sourceId)
        } else {
            val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
            arr.mapNotNull { el ->
                val o = el as? JsonObject ?: return@mapNotNull null
                val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                EcosystemMediaItem(
                    id = id,
                    ecosystem = ExtensionEcosystem.YACREADER,
                    sourceId = sourceId,
                    title = o["name"]?.jsonPrimitive?.contentOrNull ?: o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                    url = "$clean/v2/comic/$id",
                    contentType = ExtensionContentType.COMIC,
                )
            }
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure YACReaderLibrary server URL to load comic pages" }
        val raw = http.getString(ExtensionEcosystem.YACREADER, "$clean/v2/comic/${item.id}/pages", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        listOf(
            EcosystemContentUnit(
                id = item.id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.YACREADER,
                title = item.title,
                number = 1f,
                url = item.url,
                contentType = ExtensionContentType.COMIC,
                pageUrls = arr.mapNotNull { it.jsonPrimitive.contentOrNull },
            ),
        )
    }
}
