package com.akari.reader.ecosystem.adapters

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
import com.akari.reader.ecosystem.EcosystemPage
import com.akari.reader.ecosystem.EcosystemProtocolParsers
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import com.akari.reader.ecosystem.EcosystemRuntimeType
import com.akari.reader.ecosystem.EcosystemSource
import com.akari.reader.ecosystem.EcosystemVideoStream
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URLEncoder

/**
 * Group E & F: Anime, Video, Hybrid Streaming, Media Servers & Open APIs
 * (Aniyomi, CloudStream, Miru, Dantotsu, Seanime, Stremio Addon, Jellyfin, MangaDex API, Web API/RSS-Atom).
 */
class AniyomiAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.ANIYOMI,
        stableId = "aniyomi",
        displayName = "Aniyomi",
        adapterVersion = "1.6.0",
        protocolVersion = "index.min.json + stream-v1",
        originalPlatform = "Android (Kotlin, Mihon Anime/Manga fork)",
        packageFormat = "index.min.json + HTTPS/HLS stream bridge",
        runtimeType = EcosystemRuntimeType.STREAM_MANIFEST_RESOLVER,
        sourceProtocol = "Aniyomi index.min.json + HTTPS Video/Manga Bridge",
        supportedContentTypes = setOf(ExtensionContentType.ANIME, ExtensionContentType.MANGA),
        installMethod = "Repository manifest install",
        updateMechanism = "index.min.json semver check",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Apache-2.0",
        redistributionNotes = "Apache-2.0 upstream; manifest validation + Media3 HLS/MP4 playback without foreign DEX execution.",
        executionBoundaryNote = "Bridges Aniyomi Anime & Manga sources into Akari Manga Reader and Media3 Anime Player",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Aniyomi HTTPS Bridge URL or Repository Index URL"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.STREAM_RESOLUTION,
        ExtensionCapability.ANIME_PLAYBACK,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseMihonLineageIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.ANIYOMI,
            contentTypes = descriptor.supportedContentTypes,
            extraCaps = setOf(ExtensionCapability.STREAM_RESOLUTION, ExtensionCapability.ANIME_PLAYBACK, ExtensionCapability.PAGE_RESOLUTION),
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        probeBridgeOrIndexSources(config, "aniyomi.bridge", "Aniyomi Anime & Manga Bridge", "/search?q=a")
    }

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Aniyomi bridge HTTPS URL to search anime or manga" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(ExtensionEcosystem.ANIYOMI, "$clean/search?q=$enc&page=${page.coerceAtLeast(1)}", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val typeStr = o["type"]?.jsonPrimitive?.contentOrNull?.lowercase() ?: "anime"
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.ANIYOMI,
                sourceId = sourceId,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                url = "$clean/media/$id",
                coverUrl = o["cover"]?.jsonPrimitive?.contentOrNull,
                contentType = if (typeStr == "manga") ExtensionContentType.MANGA else ExtensionContentType.ANIME,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Aniyomi bridge HTTPS URL to list episodes or chapters" }
        val raw = http.getString(ExtensionEcosystem.ANIYOMI, "$clean/media/${item.id}/episodes", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: "$idx"
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.ANIYOMI,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: "Episode ${idx + 1}",
                number = o["number"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: (idx + 1).toFloat(),
                url = "$clean/episode/$id",
                contentType = item.contentType,
                streamUrl = o["streamUrl"]?.jsonPrimitive?.contentOrNull,
                pageUrls = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            )
        }
    }
}

class CloudStreamAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.CLOUDSTREAM,
        stableId = "cloudstream",
        displayName = "CloudStream",
        adapterVersion = "1.5.0",
        protocolVersion = "repo.json + stream-v1",
        originalPlatform = "Android (Kotlin .cs3 plugins)",
        packageFormat = "repo.json + plugins.json (HTTP/HLS stream bridge)",
        runtimeType = EcosystemRuntimeType.STREAM_MANIFEST_RESOLVER,
        sourceProtocol = "CloudStream repo.json + HLS/MP4 Stream Resolver",
        supportedContentTypes = setOf(ExtensionContentType.ANIME),
        installMethod = "Repository plugins.json manifest install",
        updateMechanism = "plugins.json version check",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-3.0 (Clean-room repo.json parser & Media3 player — no .cs3 DEX loading)",
        redistributionNotes = "Validates CloudStream plugin metadata only; never loads external .cs3 DEX archives.",
        executionBoundaryNote = "Safe HTTPS stream protocol resolver routed into Akari Media3 Video Player",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("CloudStream HTTPS Bridge URL or repo.json URL"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.STREAM_RESOLUTION,
        ExtensionCapability.ANIME_PLAYBACK,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseCloudStreamRepo(rawPayload)
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        probeBridgeOrIndexSources(config, "cloudstream.bridge", "CloudStream Video Bridge", "/search?q=a")
    }

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure CloudStream stream bridge HTTPS URL to search" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(ExtensionEcosystem.CLOUDSTREAM, "$clean/search?q=$enc&page=${page.coerceAtLeast(1)}", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["url"]?.jsonPrimitive?.contentOrNull ?: o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.CLOUDSTREAM,
                sourceId = sourceId,
                title = o["name"]?.jsonPrimitive?.contentOrNull ?: o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                url = "$clean/load?url=${URLEncoder.encode(id, "UTF-8")}",
                coverUrl = o["posterUrl"]?.jsonPrimitive?.contentOrNull,
                contentType = ExtensionContentType.ANIME,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure CloudStream stream bridge HTTPS URL to list episodes" }
        val raw = http.getString(ExtensionEcosystem.CLOUDSTREAM, item.url, config).getOrThrow()
        val obj = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonObject
        val eps = obj["episodes"]?.jsonArray ?: JsonArray(emptyList())
        eps.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val epUrl = o["data"]?.jsonPrimitive?.contentOrNull ?: o["url"]?.jsonPrimitive?.contentOrNull ?: return@mapIndexedNotNull null
            EcosystemContentUnit(
                id = epUrl,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.CLOUDSTREAM,
                title = o["name"]?.jsonPrimitive?.contentOrNull ?: "Episode ${idx + 1}",
                number = o["episode"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: (idx + 1).toFloat(),
                url = "$clean/links?data=${URLEncoder.encode(epUrl, "UTF-8")}",
                contentType = ExtensionContentType.ANIME,
                streamUrl = o["streamUrl"]?.jsonPrimitive?.contentOrNull,
            )
        }
    }

    override suspend fun onResolveAnimeStreams(unit: EcosystemContentUnit, config: EcosystemRuntimeConfig): Result<List<EcosystemVideoStream>> = runCatching {
        if (!unit.streamUrl.isNullOrBlank()) {
            return@runCatching listOf(EcosystemVideoStream("Primary Stream", unit.streamUrl))
        }
        val raw = http.getString(ExtensionEcosystem.CLOUDSTREAM, unit.url, config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val stream = o["url"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            EcosystemVideoStream(
                label = o["name"]?.jsonPrimitive?.contentOrNull ?: "CloudStream Link",
                streamUrl = stream,
                mimeType = if (stream.contains(".m3u8", true)) "application/x-mpegURL" else "video/mp4",
                subtitleUrl = o["subtitleUrl"]?.jsonPrimitive?.contentOrNull,
                qualityHeight = o["quality"]?.jsonPrimitive?.intOrNull,
            )
        }.also { require(it.isNotEmpty()) { "No playable streams returned for episode" } }
    }
}

class MiruAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.MIRU,
        stableId = "miru",
        displayName = "Miru",
        adapterVersion = "1.5.0",
        protocolVersion = "miru-index-v1",
        originalPlatform = "Cross-platform (Flutter + JS extensions)",
        packageFormat = "Miru index.json (type: manga / fikushon / bangumi)",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "Miru index.json + Multi-Content HTTPS Bridge",
        supportedContentTypes = setOf(
            ExtensionContentType.MANGA,
            ExtensionContentType.WEBTOON,
            ExtensionContentType.NOVEL,
            ExtensionContentType.LIGHT_NOVEL,
            ExtensionContentType.ANIME,
        ),
        installMethod = "Miru index.json manifest install",
        updateMechanism = "index.json semver check",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-3.0 (Clean-room index.json parser — no arbitrary JS eval)",
        redistributionNotes = "Reads Miru index.json package metadata and bridges across Manga, Novel, and Anime.",
        executionBoundaryNote = "Routes Miru content types into Manga Reader, Novel Reader, or Media3 Anime Player",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Miru HTTPS Bridge URL or index.json URL"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.NOVEL_CONTENT,
        ExtensionCapability.STREAM_RESOLUTION,
        ExtensionCapability.ANIME_PLAYBACK,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseMiruIndex(rawPayload)
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        probeBridgeOrIndexSources(config, "miru.bridge", "Miru Multi-Media Bridge", "/search?kw=a")
    }

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Miru HTTPS bridge URL to search" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(ExtensionEcosystem.MIRU, "$clean/search?kw=$enc&page=${page.coerceAtLeast(1)}", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val url = o["url"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val typeStr = o["type"]?.jsonPrimitive?.contentOrNull?.lowercase() ?: "manga"
            val cType = when (typeStr) {
                "bangumi", "anime" -> ExtensionContentType.ANIME
                "fikushon", "novel" -> ExtensionContentType.NOVEL
                else -> ExtensionContentType.MANGA
            }
            EcosystemMediaItem(
                id = url,
                ecosystem = ExtensionEcosystem.MIRU,
                sourceId = sourceId,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: url,
                url = "$clean/detail?url=${URLEncoder.encode(url, "UTF-8")}",
                coverUrl = o["cover"]?.jsonPrimitive?.contentOrNull,
                contentType = cType,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Miru HTTPS bridge URL to load units" }
        val raw = http.getString(ExtensionEcosystem.MIRU, item.url, config).getOrThrow()
        val obj = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonObject
        val episodes = obj["episodes"]?.jsonArray ?: JsonArray(emptyList())
        episodes.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val uUrl = o["url"]?.jsonPrimitive?.contentOrNull ?: return@mapIndexedNotNull null
            EcosystemContentUnit(
                id = uUrl,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.MIRU,
                title = o["name"]?.jsonPrimitive?.contentOrNull ?: "Unit ${idx + 1}",
                number = (idx + 1).toFloat(),
                url = uUrl,
                contentType = item.contentType,
                pageUrls = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
                inlineText = o["text"]?.jsonPrimitive?.contentOrNull,
                streamUrl = o["streamUrl"]?.jsonPrimitive?.contentOrNull,
            )
        }
    }
}

class DantotsuAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.DANTOTSU,
        stableId = "dantotsu",
        displayName = "Dantotsu",
        adapterVersion = "1.4.0",
        protocolVersion = "anilist-bridge-v1",
        originalPlatform = "Android (Kotlin, AniList + Aniyomi client)",
        packageFormat = "AniList GraphQL + Aniyomi/Mihon index.min.json",
        runtimeType = EcosystemRuntimeType.STREAM_MANIFEST_RESOLVER,
        sourceProtocol = "AniList GraphQL + HTTPS Extension Bridge",
        supportedContentTypes = setOf(ExtensionContentType.ANIME, ExtensionContentType.MANGA, ExtensionContentType.NOVEL),
        installMethod = "Repository manifest install + AniList metadata sync",
        updateMechanism = "Repository index semver check",
        authMode = EcosystemAuthMode.OAUTH_OR_TOKEN,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-3.0 (Clean-room AniList GraphQL & HTTPS bridge)",
        redistributionNotes = "Uses public AniList metadata schema & repository index parsing without foreign DEX loading.",
        executionBoundaryNote = "Combines AniList-compatible metadata with Akari Reader & Media3 Player handoff",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Dantotsu HTTPS Bridge URL or Repository Index URL"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.NOVEL_CONTENT,
        ExtensionCapability.STREAM_RESOLUTION,
        ExtensionCapability.ANIME_PLAYBACK,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseMihonLineageIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.DANTOTSU,
            contentTypes = descriptor.supportedContentTypes,
            extraCaps = setOf(ExtensionCapability.STREAM_RESOLUTION, ExtensionCapability.ANIME_PLAYBACK, ExtensionCapability.NOVEL_CONTENT),
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        probeBridgeOrIndexSources(config, "dantotsu.bridge", "Dantotsu Bridge", "/search?q=a")
    }

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Dantotsu HTTPS bridge URL to search" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(ExtensionEcosystem.DANTOTSU, "$clean/search?q=$enc&page=${page.coerceAtLeast(1)}", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val typeStr = o["type"]?.jsonPrimitive?.contentOrNull?.lowercase() ?: "anime"
            val cType = when (typeStr) {
                "manga" -> ExtensionContentType.MANGA
                "novel" -> ExtensionContentType.NOVEL
                else -> ExtensionContentType.ANIME
            }
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.DANTOTSU,
                sourceId = sourceId,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                url = "$clean/media/$id",
                coverUrl = o["cover"]?.jsonPrimitive?.contentOrNull,
                contentType = cType,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Dantotsu HTTPS bridge URL to load units" }
        val raw = http.getString(ExtensionEcosystem.DANTOTSU, "$clean/media/${item.id}/units", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: "$idx"
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.DANTOTSU,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: "Unit ${idx + 1}",
                number = (idx + 1).toFloat(),
                url = o["url"]?.jsonPrimitive?.contentOrNull ?: "$clean/unit/$id",
                contentType = item.contentType,
                streamUrl = o["streamUrl"]?.jsonPrimitive?.contentOrNull,
                inlineText = o["text"]?.jsonPrimitive?.contentOrNull,
                pageUrls = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            )
        }
    }
}

class SeanimeAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.SEANIME,
        stableId = "seanime",
        displayName = "Seanime",
        adapterVersion = "1.4.0",
        protocolVersion = "Seanime REST v1",
        originalPlatform = "Self-hosted Desktop / Server (Go)",
        packageFormat = "Seanime REST v1 API (/api/v1/...)",
        runtimeType = EcosystemRuntimeType.SERVER_API_CLIENT,
        sourceProtocol = "Seanime HTTPS REST API",
        supportedContentTypes = setOf(ExtensionContentType.ANIME, ExtensionContentType.MANGA),
        installMethod = "Server endpoint registration",
        updateMechanism = "Live Seanime server sync",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "GPL-3.0 (Standard HTTP REST client — zero Go server code bundled)",
        redistributionNotes = "Pure HTTP REST client connecting to user's Seanime server.",
        executionBoundaryNote = "Live HTTPS/LAN REST client routing Anime to Media3 Player and Manga to Akari Reader",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Seanime Server HTTPS/LAN URL"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.STREAM_RESOLUTION,
        ExtensionCapability.ANIME_PLAYBACK,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.SEANIME,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/')
            http.getString(ExtensionEcosystem.SEANIME, "$clean/api/v1/library/collection", config).getOrThrow()
        }
        listOf(
            EcosystemSource(
                id = "seanime.server",
                ecosystem = ExtensionEcosystem.SEANIME,
                name = "Seanime Server",
                language = "en",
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
        require(clean.isNotBlank()) { "Configure Seanime server URL to search" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(ExtensionEcosystem.SEANIME, "$clean/api/v1/library/collection?search=$enc&page=${page.coerceAtLeast(1)}", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).let {
            if (it is JsonArray) it else it.jsonObject["items"]?.jsonArray ?: JsonArray(emptyList())
        }
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val typeStr = o["type"]?.jsonPrimitive?.contentOrNull?.lowercase() ?: "anime"
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.SEANIME,
                sourceId = sourceId,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                url = "$clean/api/v1/media/$id",
                coverUrl = o["cover"]?.jsonPrimitive?.contentOrNull,
                contentType = if (typeStr == "manga") ExtensionContentType.MANGA else ExtensionContentType.ANIME,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Seanime server URL to load episodes" }
        val raw = http.getString(ExtensionEcosystem.SEANIME, "$clean/api/v1/media/${item.id}/episodes", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: "$idx"
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.SEANIME,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: "Episode ${idx + 1}",
                number = (idx + 1).toFloat(),
                url = "$clean/api/v1/mediastream/$id",
                contentType = item.contentType,
                streamUrl = o["streamUrl"]?.jsonPrimitive?.contentOrNull ?: "$clean/api/v1/mediastream/$id/master.m3u8",
                pageUrls = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            )
        }
    }
}

class StremioAddonAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.STREMIO_ADDON,
        stableId = "stremio_addon",
        displayName = "Stremio Addon HTTP",
        adapterVersion = "1.5.0",
        protocolVersion = "Stremio HTTP v1",
        originalPlatform = "Cross-platform Open HTTP Addon Spec",
        packageFormat = "manifest.json + /catalog + /meta + /stream JSON",
        runtimeType = EcosystemRuntimeType.STREAM_MANIFEST_RESOLVER,
        sourceProtocol = "Stremio Addon HTTP JSON Protocol",
        supportedContentTypes = setOf(ExtensionContentType.ANIME),
        installMethod = "Addon manifest.json URL registration",
        updateMechanism = "manifest.json version comparison",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "MIT / Open Spec",
        redistributionNotes = "Standard HTTP JSON client implementing Stremio's public addon protocol.",
        executionBoundaryNote = "Live HTTPS Stremio addon client feeding directly into Akari Media3 Player",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Stremio Addon manifest.json HTTPS URL"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.STREAM_RESOLUTION,
        ExtensionCapability.ANIME_PLAYBACK,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        val trimmed = rawPayload.trimStart()
        if (trimmed.startsWith("[")) {
            EcosystemProtocolParsers.parseGenericDescriptorIndex(
                raw = rawPayload,
                ecosystem = ExtensionEcosystem.STREMIO_ADDON,
                contentTypes = descriptor.supportedContentTypes,
                capabilities = declaredCapabilities,
            )
        } else {
            listOf(EcosystemProtocolParsers.parseStremioManifest(rawPayload))
        }
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/').removeSuffix("/manifest.json")
            val raw = http.getString(ExtensionEcosystem.STREMIO_ADDON, "$clean/manifest.json", config).getOrThrow()
            val manifest = EcosystemProtocolParsers.parseStremioManifest(raw)
            return@runCatching listOf(
                EcosystemSource(
                    id = manifest.id,
                    ecosystem = ExtensionEcosystem.STREMIO_ADDON,
                    name = manifest.name,
                    language = manifest.language,
                    baseUrl = clean,
                    contentTypes = setOf(ExtensionContentType.ANIME),
                ),
            )
        }
        installedAsSources().ifEmpty {
            listOf(
                EcosystemSource(
                    id = "stremio.addon",
                    ecosystem = ExtensionEcosystem.STREMIO_ADDON,
                    name = "Stremio HTTP Addon",
                    language = "en",
                    baseUrl = config.baseUrl,
                    contentTypes = setOf(ExtensionContentType.ANIME),
                    requiresServerConfig = true,
                ),
            )
        }
    }

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/').removeSuffix("/manifest.json")
        require(clean.isNotBlank()) { "Configure Stremio Addon HTTPS base URL to browse catalog" }
        val url = if (query.isBlank()) {
            "$clean/catalog/series/top.json"
        } else {
            "$clean/catalog/series/top/search=${URLEncoder.encode(query, "UTF-8")}.json"
        }
        val raw = http.getString(ExtensionEcosystem.STREMIO_ADDON, url, config).getOrThrow()
        EcosystemProtocolParsers.parseStremioCatalog(raw, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/').removeSuffix("/manifest.json")
        require(clean.isNotBlank()) { "Configure Stremio Addon HTTPS base URL to load episodes" }
        val parts = item.id.split(":", limit = 2)
        val type = if (parts.size == 2) parts[0] else "series"
        val id = if (parts.size == 2) parts[1] else item.id
        val raw = http.getString(ExtensionEcosystem.STREMIO_ADDON, "$clean/meta/$type/$id.json", config).getOrThrow()
        EcosystemProtocolParsers.parseStremioMetaUnits(raw, item.id)
    }

    override suspend fun onResolveAnimeStreams(unit: EcosystemContentUnit, config: EcosystemRuntimeConfig): Result<List<EcosystemVideoStream>> = runCatching {
        if (!unit.streamUrl.isNullOrBlank()) {
            return@runCatching listOf(EcosystemVideoStream("Direct Stream", unit.streamUrl))
        }
        val clean = config.baseUrl.trimEnd('/').removeSuffix("/manifest.json")
        require(clean.isNotBlank()) { "Configure Stremio Addon HTTPS base URL to resolve stream" }
        val raw = http.getString(ExtensionEcosystem.STREMIO_ADDON, "$clean/stream/series/${unit.id}.json", config).getOrThrow()
        EcosystemProtocolParsers.parseStremioStreams(raw).also {
            require(it.isNotEmpty()) { "Addon returned no playable stream URLs" }
        }
    }
}

class JellyfinAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.JELLYFIN,
        stableId = "jellyfin",
        displayName = "Jellyfin",
        adapterVersion = "1.6.0",
        protocolVersion = "Jellyfin REST v1",
        originalPlatform = "Self-hosted Media Server (.NET)",
        packageFormat = "Jellyfin REST API (/Items, /Shows, /Videos)",
        runtimeType = EcosystemRuntimeType.SERVER_API_CLIENT,
        sourceProtocol = "Jellyfin HTTPS REST API + X-Emby-Token",
        supportedContentTypes = setOf(ExtensionContentType.ANIME, ExtensionContentType.MANGA, ExtensionContentType.NOVEL),
        installMethod = "Server endpoint & token registration",
        updateMechanism = "Live Jellyfin library sync",
        authMode = EcosystemAuthMode.SERVER_CREDENTIALS,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "GPL-2.0 (Standard HTTP REST client — zero server code linked)",
        redistributionNotes = "Pure HTTP REST client interacting with user's Jellyfin server.",
        executionBoundaryNote = "Live HTTPS/LAN REST client supporting HLS playback and book/comic libraries",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Jellyfin Server HTTPS/LAN URL", "X-Emby-Token / Access Token"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.NOVEL_CONTENT,
        ExtensionCapability.STREAM_RESOLUTION,
        ExtensionCapability.ANIME_PLAYBACK,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.JELLYFIN,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    private fun jellyfinHeaders(config: EcosystemRuntimeConfig): Map<String, String> =
        if (config.apiToken.isNotBlank()) mapOf("X-Emby-Token" to config.apiToken.trim()) else emptyMap()

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/')
            http.getString(ExtensionEcosystem.JELLYFIN, "$clean/Items?Limit=1&Recursive=true", config, jellyfinHeaders(config)).getOrThrow()
        }
        listOf(
            EcosystemSource(
                id = "jellyfin.server",
                ecosystem = ExtensionEcosystem.JELLYFIN,
                name = "Jellyfin Server",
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
        require(clean.isNotBlank()) { "Configure Jellyfin server URL to search items" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val startIndex = ((page - 1).coerceAtLeast(0)) * 20
        val raw = http.getString(
            ecosystem = ExtensionEcosystem.JELLYFIN,
            url = "$clean/Items?SearchTerm=$enc&Recursive=true&StartIndex=$startIndex&Limit=20",
            config = config,
            headers = jellyfinHeaders(config),
        ).getOrThrow()
        EcosystemProtocolParsers.parseJellyfinItems(raw, clean, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Jellyfin server URL to load episodes" }
        val raw = http.getString(
            ecosystem = ExtensionEcosystem.JELLYFIN,
            url = "$clean/Shows/${item.id}/Episodes",
            config = config,
            headers = jellyfinHeaders(config),
        ).getOrThrow()
        val obj = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonObject
        val items = obj["Items"]?.jsonArray ?: JsonArray(emptyList())
        items.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["Id"]?.jsonPrimitive?.contentOrNull ?: return@mapIndexedNotNull null
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.JELLYFIN,
                title = o["Name"]?.jsonPrimitive?.contentOrNull ?: "Episode ${idx + 1}",
                number = o["IndexNumber"]?.jsonPrimitive?.intOrNull?.toFloat() ?: (idx + 1).toFloat(),
                url = "$clean/Videos/$id/master.m3u8",
                contentType = item.contentType,
                streamUrl = "$clean/Videos/$id/master.m3u8",
            )
        }
    }

    override suspend fun authenticate(credentials: EcosystemCredentials): Result<AuthSession> = runCatching {
        val clean = credentials.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Jellyfin Server URL is required" }
        val cfg = EcosystemRuntimeConfig(
            baseUrl = clean,
            apiToken = credentials.secretOrToken,
            allowLocalLanHttp = credentials.allowLocalLanHttp,
        )
        http.getString(ExtensionEcosystem.JELLYFIN, "$clean/Items?Limit=1&Recursive=true", cfg, jellyfinHeaders(cfg)).getOrThrow()
        AuthSession(true, "Jellyfin Server authenticated")
    }
}

class MangaDexApiAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.MANGADEX_API,
        stableId = "mangadex_api",
        displayName = "MangaDex Official API v5",
        adapterVersion = "2.1.0",
        protocolVersion = "MangaDex v5",
        originalPlatform = "Public HTTPS REST API (api.mangadex.org)",
        packageFormat = "MangaDex v5 JSON (/manga, /feed, /at-home)",
        runtimeType = EcosystemRuntimeType.SERVER_API_CLIENT,
        sourceProtocol = "MangaDex REST API v5 (HTTPS JSON)",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.WEBTOON),
        installMethod = "Built-in public HTTPS REST integration",
        updateMechanism = "Live MangaDex v5 chapter feed",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "Public MangaDex v5 API",
        redistributionNotes = "Direct official REST API client respecting MangaDex v5 attribution & limits.",
        executionBoundaryNote = "Live HTTPS JSON client resolving MangaDex search, feeds, and At-Home pages",
        officialApiBaseUrl = "https://api.mangadex.org",
        requiresUserConfiguration = false,
        requiredConfiguration = emptyList(),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.FILTERS,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.MANGADEX_API,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        val base = config.baseUrl.ifBlank { "https://api.mangadex.org" }.trimEnd('/')
        http.getString(ExtensionEcosystem.MANGADEX_API, "$base/manga?limit=1", config).getOrThrow()
        listOf(
            EcosystemSource(
                id = "mangadex.v5",
                ecosystem = ExtensionEcosystem.MANGADEX_API,
                name = "MangaDex (API v5)",
                language = config.languageFilter,
                baseUrl = base,
                contentTypes = descriptor.supportedContentTypes,
                requiresServerConfig = false,
            ),
        )
    }

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val base = config.baseUrl.ifBlank { "https://api.mangadex.org" }.trimEnd('/')
        val enc = URLEncoder.encode(query, "UTF-8")
        val offset = ((page - 1).coerceAtLeast(0)) * 20
        val url = "$base/manga?title=$enc&limit=20&offset=$offset&includes[]=cover_art"
        val raw = http.getString(ExtensionEcosystem.MANGADEX_API, url, config).getOrThrow()
        EcosystemProtocolParsers.parseMangaDexSearch(raw, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val base = config.baseUrl.ifBlank { "https://api.mangadex.org" }.trimEnd('/')
        val lang = config.languageFilter.ifBlank { "en" }
        val url = "$base/manga/${item.id}/feed?translatedLanguage[]=$lang&order[chapter]=desc&limit=50"
        val raw = http.getString(ExtensionEcosystem.MANGADEX_API, url, config).getOrThrow()
        EcosystemProtocolParsers.parseMangaDexFeed(raw, item.id)
    }

    override suspend fun onResolveMangaPages(unit: EcosystemContentUnit, config: EcosystemRuntimeConfig): Result<List<EcosystemPage>> = runCatching {
        if (unit.pageUrls.isNotEmpty()) {
            return@runCatching unit.pageUrls.mapIndexed { i, u -> EcosystemPage(i, u) }
        }
        val targetUrl = if (config.baseUrl.isNotBlank() && unit.url.startsWith("https://api.mangadex.org")) {
            config.baseUrl.trimEnd('/') + unit.url.removePrefix("https://api.mangadex.org")
        } else {
            unit.url
        }
        val raw = http.getString(ExtensionEcosystem.MANGADEX_API, targetUrl, config).getOrThrow()
        EcosystemProtocolParsers.parseMangaDexAtHomePages(raw).also {
            require(it.isNotEmpty()) { "No MangaDex At-Home pages returned" }
        }
    }
}

class WebApiRssAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.WEB_API,
        stableId = "web_api",
        displayName = "Web API / RSS & Atom",
        adapterVersion = "2.1.0",
        protocolVersion = "RSS 2.0 / Atom 1.0 / JSON Feed 1.1",
        originalPlatform = "Open Web Syndication & JSON Feed Standards",
        packageFormat = "RSS 2.0 / Atom 1.0 XML / JSON Feed 1.1 / Local SAF CBZ-TXT",
        runtimeType = EcosystemRuntimeType.ARCHIVE_AND_FEED_ENGINE,
        sourceProtocol = "HTTPS RSS 2.0, Atom XML, JSON Feed 1.1, Local Archives",
        supportedContentTypes = setOf(
            ExtensionContentType.MANGA,
            ExtensionContentType.COMIC,
            ExtensionContentType.WEBTOON,
            ExtensionContentType.NOVEL,
            ExtensionContentType.LIGHT_NOVEL,
            ExtensionContentType.ANIME,
        ),
        installMethod = "Feed URL / Web API manifest registration",
        updateMechanism = "Feed polling",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.NATIVE,
        licenseId = "Open Standards (RSS 2.0 / RFC 4287 Atom / JSON Feed 1.1)",
        redistributionNotes = "Native Akari syndication & local SAF archive parser.",
        executionBoundaryNote = "Native XmlPullParser + JSON Feed + SAF CBZ/TXT engine",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("HTTPS RSS 2.0 / Atom 1.0 / JSON Feed 1.1 URL"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.NOVEL_CONTENT,
        ExtensionCapability.STREAM_RESOLUTION,
        ExtensionCapability.ANIME_PLAYBACK,
        ExtensionCapability.DOWNLOAD,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        val trimmed = rawPayload.trimStart()
        if (trimmed.startsWith("<")) {
            EcosystemProtocolParsers.parseRssOrAtomFeed(rawPayload, "web_api.feed").mapIndexed { idx, item ->
                UniversalExtensionManifest(
                    id = "webapi.feed.${idx + 1}",
                    name = item.title,
                    version = "1.0.0",
                    ecosystem = ExtensionEcosystem.WEB_API,
                    contentTypes = setOf(item.contentType),
                    capabilities = declaredCapabilities,
                    compatibility = CompatibilityLevel.NATIVE,
                )
            }
        } else if (trimmed.startsWith("{") && rawPayload.contains("\"items\"")) {
            EcosystemProtocolParsers.parseRssOrAtomFeed(rawPayload, "web_api.feed").mapIndexed { idx, item ->
                UniversalExtensionManifest(
                    id = "webapi.feed.${idx + 1}",
                    name = item.title,
                    version = "1.0.0",
                    ecosystem = ExtensionEcosystem.WEB_API,
                    contentTypes = setOf(item.contentType),
                    capabilities = declaredCapabilities,
                    compatibility = CompatibilityLevel.NATIVE,
                )
            }
        } else {
            EcosystemProtocolParsers.parseGenericDescriptorIndex(
                raw = rawPayload,
                ecosystem = ExtensionEcosystem.WEB_API,
                contentTypes = descriptor.supportedContentTypes,
                capabilities = declaredCapabilities,
            )
        }
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        val clean = config.baseUrl.trim()
        if (clean.isNotBlank()) {
            val raw = http.getString(ExtensionEcosystem.WEB_API, clean, config).getOrThrow()
            EcosystemProtocolParsers.parseRssOrAtomFeed(raw, "webapi.feed")
        }
        listOf(
            EcosystemSource(
                id = "webapi.feed",
                ecosystem = ExtensionEcosystem.WEB_API,
                name = "RSS / Atom / JSON Feed",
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
        val clean = config.baseUrl.trim()
        require(clean.isNotBlank()) { "Configure an HTTPS RSS, Atom, or JSON Feed URL to fetch entries" }
        val raw = http.getString(ExtensionEcosystem.WEB_API, clean, config).getOrThrow()
        val parsed = EcosystemProtocolParsers.parseRssOrAtomFeed(raw, sourceId)
        if (query.isBlank()) parsed else parsed.filter {
            it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> =
        Result.success(
            listOf(
                EcosystemContentUnit(
                    id = item.id,
                    mediaId = item.id,
                    ecosystem = ExtensionEcosystem.WEB_API,
                    title = item.title,
                    number = 1f,
                    url = item.url,
                    contentType = item.contentType,
                    inlineText = item.description.takeIf { it.isNotBlank() },
                ),
            ),
        )
}
