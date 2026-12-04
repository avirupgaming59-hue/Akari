package com.akari.reader.ecosystem.adapters

import java.util.Base64
import com.akari.reader.data.model.CompatibilityLevel
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.ecosystem.AuthSession
import com.akari.reader.ecosystem.EcosystemAuthMode
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemCredentials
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
        adapterVersion = "1.6.0",
        protocolVersion = "Komga REST v1",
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
        executionBoundaryNote = "Live HTTPS/LAN REST v1 client with X-API-Key or Basic authentication",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Komga Server HTTPS/LAN URL", "X-API-Key or Username/Password"),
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

    private fun komgaHeaders(config: EcosystemRuntimeConfig): Map<String, String> = when {
        config.apiToken.isNotBlank() && config.username.isBlank() -> mapOf("X-API-Key" to config.apiToken.trim())
        config.username.isNotBlank() && config.apiToken.isNotBlank() -> basicAuthHeader(config.username, config.apiToken)
        else -> emptyMap()
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/')
            http.getString(
                ecosystem = ExtensionEcosystem.KOMGA,
                url = "$clean/api/v1/series?size=1",
                config = config,
                headers = komgaHeaders(config),
            ).getOrThrow()
        }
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

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Komga server URL to search series" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val komgaPage = (page - 1).coerceAtLeast(0)
        val raw = http.getString(
            ecosystem = ExtensionEcosystem.KOMGA,
            url = "$clean/api/v1/series?search=$enc&page=$komgaPage&size=20",
            config = config,
            headers = komgaHeaders(config),
        ).getOrThrow()
        EcosystemProtocolParsers.parseKomgaSeries(raw, clean, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Komga server URL to load books" }
        val raw = http.getString(
            ecosystem = ExtensionEcosystem.KOMGA,
            url = "$clean/api/v1/series/${item.id}/books",
            config = config,
            headers = komgaHeaders(config),
        ).getOrThrow()
        EcosystemProtocolParsers.parseKomgaBooks(raw, clean, item.id)
    }

    override suspend fun authenticate(credentials: EcosystemCredentials): Result<AuthSession> = runCatching {
        val clean = credentials.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Komga Server URL is required" }
        val cfg = EcosystemRuntimeConfig(
            baseUrl = clean,
            username = credentials.username,
            apiToken = credentials.secretOrToken,
            allowLocalLanHttp = credentials.allowLocalLanHttp,
        )
        http.getString(ExtensionEcosystem.KOMGA, "$clean/api/v1/series?size=1", cfg, komgaHeaders(cfg)).getOrThrow()
        AuthSession(true, "Komga Server authenticated")
    }
}

class KavitaAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.KAVITA,
        stableId = "kavita",
        displayName = "Kavita",
        adapterVersion = "1.6.0",
        protocolVersion = "Kavita REST v1",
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
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Kavita Server HTTPS/LAN URL", "Bearer JWT or API Key"),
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
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/')
            http.getString(ExtensionEcosystem.KAVITA, "$clean/api/Search/search?queryString=a", config).getOrThrow()
        }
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

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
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

    override suspend fun authenticate(credentials: EcosystemCredentials): Result<AuthSession> = runCatching {
        val clean = credentials.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Kavita Server URL is required" }
        val cfg = EcosystemRuntimeConfig(
            baseUrl = clean,
            username = credentials.username,
            apiToken = credentials.secretOrToken,
            allowLocalLanHttp = credentials.allowLocalLanHttp,
        )
        if (credentials.username.isNotBlank() && credentials.secretOrToken.isNotBlank()) {
            val payload = """{"username":"${credentials.username}","password":"${credentials.secretOrToken}"}"""
            val resp = http.postJson(ExtensionEcosystem.KAVITA, "$clean/api/Account/login", cfg, payload).getOrThrow()
            val token = EcosystemProtocolParsers.json.parseToJsonElement(resp).jsonObject["token"]?.jsonPrimitive?.contentOrNull
            require(!token.isNullOrBlank()) { "Kavita login did not return a JWT token" }
            AuthSession(true, "Kavita JWT session verified")
        } else {
            http.getString(ExtensionEcosystem.KAVITA, "$clean/api/Search/search?queryString=a", cfg).getOrThrow()
            AuthSession(true, "Kavita API token verified")
        }
    }
}

class LanraragiAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.LANRARAGI,
        stableId = "lanraragi",
        displayName = "LANraragi",
        adapterVersion = "1.5.0",
        protocolVersion = "LANraragi REST v1",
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
        executionBoundaryNote = "Live HTTPS/LAN REST client for LANraragi archives & pages (Base64 Bearer API key)",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("LANraragi Server HTTPS/LAN URL", "Optional API Key"),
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

    private fun lanraragiHeaders(config: EcosystemRuntimeConfig): Map<String, String> {
        val key = config.apiToken.trim()
        if (key.isBlank()) return emptyMap()
        val b64 = Base64.getEncoder().encodeToString(key.toByteArray())
        return mapOf("Authorization" to "Bearer $b64")
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/')
            http.getString(ExtensionEcosystem.LANRARAGI, "$clean/api/archives?start=0", config, lanraragiHeaders(config)).getOrThrow()
        }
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

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure LANraragi server URL to search archives" }
        val start = ((page - 1).coerceAtLeast(0)) * 25
        val url = if (query.isBlank()) {
            "$clean/api/archives?start=$start"
        } else {
            "$clean/api/search?filter=${URLEncoder.encode(query, "UTF-8")}&start=$start"
        }
        val raw = http.getString(ExtensionEcosystem.LANRARAGI, url, config, lanraragiHeaders(config)).getOrThrow()
        EcosystemProtocolParsers.parseLanraragiArchives(raw, clean, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure LANraragi server URL to load archive pages" }
        val raw = http.getString(
            ecosystem = ExtensionEcosystem.LANRARAGI,
            url = "$clean/api/archives/${item.id}/files",
            config = config,
            headers = lanraragiHeaders(config),
        ).getOrThrow()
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

    override suspend fun authenticate(credentials: EcosystemCredentials): Result<AuthSession> = runCatching {
        val clean = credentials.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "LANraragi Server URL is required" }
        val cfg = EcosystemRuntimeConfig(
            baseUrl = clean,
            apiToken = credentials.secretOrToken,
            allowLocalLanHttp = credentials.allowLocalLanHttp,
        )
        http.getString(ExtensionEcosystem.LANRARAGI, "$clean/api/archives?start=0", cfg, lanraragiHeaders(cfg)).getOrThrow()
        AuthSession(true, "LANraragi Server authenticated")
    }
}

class YacReaderAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.YACREADER,
        stableId = "yacreader",
        displayName = "YACReaderLibrary",
        adapterVersion = "1.3.0",
        protocolVersion = "v2 JSON + OPDS",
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
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("YACReaderLibrary Server HTTPS/LAN URL"),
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
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/')
            http.getString(ExtensionEcosystem.YACREADER, "$clean/v2/search?q=a", config).getOrThrow()
        }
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

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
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
