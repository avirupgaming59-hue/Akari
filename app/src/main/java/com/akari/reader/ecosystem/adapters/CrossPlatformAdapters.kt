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
import com.akari.reader.ecosystem.InstalledExtensionState
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URLEncoder

/**
 * Group B: Cross-platform & Multi-format Extension Ecosystems
 * (Mangayomi, Aidoku, Paperback, Suwayomi, HakuNeko, FMD2).
 */
class MangayomiAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.MANGAYOMI,
        stableId = "mangayomi",
        displayName = "Mangayomi",
        adapterVersion = "1.5.0",
        originalPlatform = "Flutter / Dart + QuickJS",
        packageFormat = "index.json (itemType 0=Manga, 1=Anime, 2=Novel)",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "Mangayomi index.json + HTTPS JSON/HTML Bridge",
        supportedContentTypes = setOf(
            ExtensionContentType.MANGA,
            ExtensionContentType.WEBTOON,
            ExtensionContentType.NOVEL,
            ExtensionContentType.ANIME,
        ),
        installMethod = "JSON source manifest install",
        updateMechanism = "index.json version check",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Apache-2.0",
        redistributionNotes = "Apache-2.0 upstream; consumes declarative JSON index metadata.",
        executionBoundaryNote = "Safe HTTPS JSON/HTML protocol bridge without arbitrary QuickJS evaluation",
        defaultRepoIndexUrl = "https://extensions.akari.local/mangayomi/index.json",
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
        EcosystemProtocolParsers.parseMangayomiIndex(rawPayload)
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        installedAsSources().ifEmpty {
            listOf(
                EcosystemSource(
                    id = "mangayomi.bridge",
                    ecosystem = ExtensionEcosystem.MANGAYOMI,
                    name = "Mangayomi Descriptor Bridge",
                    language = config.languageFilter,
                    baseUrl = config.baseUrl,
                    contentTypes = descriptor.supportedContentTypes,
                    requiresServerConfig = config.baseUrl.isBlank(),
                ),
            )
        }
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Mangayomi bridge HTTPS URL to search" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(descriptor.ecosystem, "$clean/search?query=$enc", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).let {
            if (it is JsonArray) it else it.jsonObject["list"]?.jsonArray ?: JsonArray(emptyList())
        }
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["link"]?.jsonPrimitive?.contentOrNull ?: o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val title = o["name"]?.jsonPrimitive?.contentOrNull ?: o["title"]?.jsonPrimitive?.contentOrNull ?: id
            val itemType = o["itemType"]?.jsonPrimitive?.intOrNull ?: 0
            val cType = when (itemType) {
                1 -> ExtensionContentType.ANIME
                2 -> ExtensionContentType.NOVEL
                else -> ExtensionContentType.MANGA
            }
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.MANGAYOMI,
                sourceId = sourceId,
                title = title,
                url = if (id.startsWith("http")) id else "$clean$id",
                coverUrl = o["imageUrl"]?.jsonPrimitive?.contentOrNull,
                contentType = cType,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Mangayomi bridge HTTPS URL to fetch chapters/episodes" }
        val raw = http.getString(descriptor.ecosystem, "$clean/detail?url=${URLEncoder.encode(item.id, "UTF-8")}", config).getOrThrow()
        val obj = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonObject
        val chs = obj["chapters"]?.jsonArray ?: JsonArray(emptyList())
        chs.mapIndexedNotNull { idx, el ->
            val c = el as? JsonObject ?: return@mapIndexedNotNull null
            val url = c["url"]?.jsonPrimitive?.contentOrNull ?: return@mapIndexedNotNull null
            EcosystemContentUnit(
                id = url,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.MANGAYOMI,
                title = c["name"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}",
                number = (idx + 1).toFloat(),
                url = if (url.startsWith("http")) url else "$clean$url",
                contentType = item.contentType,
                streamUrl = c["streamUrl"]?.jsonPrimitive?.contentOrNull,
                inlineText = c["text"]?.jsonPrimitive?.contentOrNull,
                pageUrls = c["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            )
        }
    }
}

class AidokuAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.AIDOKU,
        stableId = "aidoku",
        displayName = "Aidoku",
        adapterVersion = "1.3.0",
        originalPlatform = "iOS / macOS (Swift + WASM .aix)",
        packageFormat = "index.min.json + .aix ZIP (Payload/source.json)",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "Aidoku index.min.json + .aix Manifest Inspector + HTTPS Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
        installMethod = ".aix ZIP manifest inspection & safe metadata install",
        updateMechanism = "index.min.json version check",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "MIT",
        redistributionNotes = "MIT upstream; .aix WASM binaries are inspected for metadata only and never executed directly.",
        executionBoundaryNote = "Parses Aidoku index.min.json & .aix Payload/source.json safely; delegates source calls to HTTPS bridge",
        defaultRepoIndexUrl = "https://extensions.akari.local/aidoku/index.min.json",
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
        EcosystemProtocolParsers.parseAidokuIndex(rawPayload)
    }

    override suspend fun installExtension(
        manifest: UniversalExtensionManifest,
        repositoryId: String,
        packageBytes: ByteArray?,
    ): Result<InstalledExtensionState> {
        val verifiedManifest = if (packageBytes != null) {
            EcosystemProtocolParsers.inspectAidokuAixPackage(packageBytes).getOrElse { return Result.failure(it) }
        } else {
            manifest
        }
        return super.installExtension(verifiedManifest, repositoryId, packageBytes)
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        installedAsSources().ifEmpty {
            listOf(
                EcosystemSource(
                    id = "aidoku.bridge",
                    ecosystem = ExtensionEcosystem.AIDOKU,
                    name = "Aidoku (.aix) Bridge",
                    language = config.languageFilter,
                    baseUrl = config.baseUrl,
                    contentTypes = descriptor.supportedContentTypes,
                    requiresServerConfig = config.baseUrl.isBlank(),
                ),
            )
        }
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Aidoku HTTPS bridge URL to search titles" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(descriptor.ecosystem, "$clean/search?query=$enc", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonObject["manga"]?.jsonArray ?: JsonArray(emptyList())
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.AIDOKU,
                sourceId = sourceId,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                url = "$clean/manga/$id",
                coverUrl = o["cover"]?.jsonPrimitive?.contentOrNull,
                author = o["author"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Aidoku HTTPS bridge URL to fetch chapters" }
        val raw = http.getString(descriptor.ecosystem, "$clean/manga/${item.id}/chapters", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: "$idx"
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.AIDOKU,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}",
                number = o["chapterNum"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: (idx + 1).toFloat(),
                url = "$clean/manga/${item.id}/chapters/$id/pages",
                contentType = ExtensionContentType.MANGA,
                pageUrls = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            )
        }
    }
}

class PaperbackAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.PAPERBACK,
        stableId = "paperback",
        displayName = "Paperback",
        adapterVersion = "1.2.0",
        originalPlatform = "iOS (TypeScript)",
        packageFormat = "versioning.json source repository",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "Paperback versioning.json + HTTPS REST Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
        installMethod = "versioning.json repository manifest install",
        updateMechanism = "versioning.json source version comparison",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-3.0 (Clean-room versioning.json schema parser)",
        redistributionNotes = "Clean-room JSON schema client; no iOS Paperback JS bundles executed.",
        executionBoundaryNote = "Parses Paperback versioning.json natively and resolves titles over HTTPS bridge",
        defaultRepoIndexUrl = "https://extensions.akari.local/paperback/versioning.json",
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
        EcosystemProtocolParsers.parsePaperbackVersioning(rawPayload)
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        installedAsSources().ifEmpty {
            listOf(
                EcosystemSource(
                    id = "paperback.bridge",
                    ecosystem = ExtensionEcosystem.PAPERBACK,
                    name = "Paperback Versioning Bridge",
                    language = "en",
                    baseUrl = config.baseUrl,
                    contentTypes = descriptor.supportedContentTypes,
                    requiresServerConfig = config.baseUrl.isBlank(),
                ),
            )
        }
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Paperback HTTPS bridge URL to search" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(descriptor.ecosystem, "$clean/search?title=$enc", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonObject["results"]?.jsonArray ?: JsonArray(emptyList())
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.PAPERBACK,
                sourceId = sourceId,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                url = "$clean/manga/$id",
                coverUrl = o["image"]?.jsonPrimitive?.contentOrNull,
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Paperback HTTPS bridge URL to list chapters" }
        val raw = http.getString(descriptor.ecosystem, "$clean/manga/${item.id}/chapters", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: "$idx"
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.PAPERBACK,
                title = o["name"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}",
                number = o["chapNum"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: (idx + 1).toFloat(),
                url = "$clean/chapter/$id",
                contentType = ExtensionContentType.MANGA,
                pageUrls = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            )
        }
    }
}

class SuwayomiAdapter(http: EcosystemHttpClient) : BaseMihonLineageAdapter(http, "Suwayomi") {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.SUWAYOMI,
        stableId = "suwayomi",
        displayName = "Suwayomi",
        adapterVersion = "1.6.0",
        originalPlatform = "Self-hosted Desktop / Docker Server (JVM)",
        packageFormat = "Live Suwayomi Server REST v1 & GraphQL API",
        runtimeType = EcosystemRuntimeType.SERVER_API_CLIENT,
        sourceProtocol = "Suwayomi Server REST API (/api/v1/...)",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
        installMethod = "Server-managed extension list (/api/v1/extension/list)",
        updateMechanism = "Server-side extension update status",
        authMode = EcosystemAuthMode.SERVER_CREDENTIALS,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "MPL-2.0",
        redistributionNotes = "MPL-2.0 upstream server; Akari acts as a clean REST client.",
        executionBoundaryNote = "Live HTTPS/LAN REST client communicating with user's Suwayomi server",
        defaultRepoIndexUrl = "https://extensions.akari.local/suwayomi/index.json",
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseMihonLineageIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.SUWAYOMI,
            contentTypes = descriptor.supportedContentTypes,
            extraCaps = setOf(ExtensionCapability.PAGE_RESOLUTION, ExtensionCapability.DOWNLOAD),
        )
    }
}

class HakunekoAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.HAKUNEKO,
        stableId = "hakuneko",
        displayName = "HakuNeko",
        adapterVersion = "1.2.0",
        originalPlatform = "Desktop (Electron / TypeScript connectors)",
        packageFormat = "Connector registry JSON + HTTP/HTML connector bridge",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "HakuNeko Connector Descriptor + HTTPS Bridge",
        supportedContentTypes = setOf(
            ExtensionContentType.MANGA,
            ExtensionContentType.COMIC,
            ExtensionContentType.NOVEL,
            ExtensionContentType.ANIME,
        ),
        installMethod = "Connector metadata registration",
        updateMechanism = "Connector manifest version comparison",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Unlicense / MIT",
        redistributionNotes = "Uses connector JSON metadata only; no Electron/Node.js runtime bundled.",
        executionBoundaryNote = "Declarative connector metadata & HTTPS bridge into Manga, Novel, and Video players",
        defaultRepoIndexUrl = "https://extensions.akari.local/hakuneko/connectors.json",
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
            ecosystem = ExtensionEcosystem.HAKUNEKO,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        installedAsSources().ifEmpty {
            listOf(
                EcosystemSource(
                    id = "hakuneko.bridge",
                    ecosystem = ExtensionEcosystem.HAKUNEKO,
                    name = "HakuNeko Connector Bridge",
                    language = "en",
                    baseUrl = config.baseUrl,
                    contentTypes = descriptor.supportedContentTypes,
                    requiresServerConfig = config.baseUrl.isBlank(),
                ),
            )
        }
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure HakuNeko connector bridge HTTPS URL to search" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(descriptor.ecosystem, "$clean/connectors/$sourceId/search?q=$enc", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.HAKUNEKO,
                sourceId = sourceId,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                url = "$clean/media/$id",
                coverUrl = o["cover"]?.jsonPrimitive?.contentOrNull,
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure HakuNeko connector bridge HTTPS URL to fetch chapters" }
        val raw = http.getString(descriptor.ecosystem, "$clean/media/${item.id}/chapters", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: "$idx"
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.HAKUNEKO,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}",
                number = (idx + 1).toFloat(),
                url = "$clean/chapters/$id",
                contentType = item.contentType,
                pageUrls = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
                inlineText = o["text"]?.jsonPrimitive?.contentOrNull,
                streamUrl = o["streamUrl"]?.jsonPrimitive?.contentOrNull,
            )
        }
    }
}

class Fmd2Adapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.FMD2,
        stableId = "fmd2",
        displayName = "Free Manga Downloader 2",
        adapterVersion = "1.1.0",
        originalPlatform = "Windows Desktop (Pascal + Lua modules)",
        packageFormat = "FMD2 module registry JSON",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "FMD2 Module Manifest + HTTPS Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
        installMethod = "Module descriptor installation",
        updateMechanism = "Module version comparison",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-2.0 (Metadata & HTTPS bridge only — no Windows/Lua binary execution)",
        redistributionNotes = "No Windows Pascal/Lua binaries included; pure HTTPS JSON bridge.",
        executionBoundaryNote = "Safe module metadata parser & HTTPS REST bridge",
        defaultRepoIndexUrl = "https://extensions.akari.local/fmd2/modules.json",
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
            ecosystem = ExtensionEcosystem.FMD2,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        installedAsSources().ifEmpty {
            listOf(
                EcosystemSource(
                    id = "fmd2.bridge",
                    ecosystem = ExtensionEcosystem.FMD2,
                    name = "FMD2 Module Bridge",
                    language = "en",
                    baseUrl = config.baseUrl,
                    contentTypes = descriptor.supportedContentTypes,
                    requiresServerConfig = config.baseUrl.isBlank(),
                ),
            )
        }
    }

    override suspend fun search(sourceId: String, query: String, config: EcosystemRuntimeConfig): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure FMD2 HTTPS bridge URL to search" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(descriptor.ecosystem, "$clean/search?q=$enc", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.FMD2,
                sourceId = sourceId,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: id,
                url = "$clean/series/$id",
                coverUrl = o["cover"]?.jsonPrimitive?.contentOrNull,
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure FMD2 HTTPS bridge URL to list chapters" }
        val raw = http.getString(descriptor.ecosystem, "$clean/series/${item.id}/chapters", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: "$idx"
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.FMD2,
                title = o["title"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}",
                number = (idx + 1).toFloat(),
                url = "$clean/chapter/$id",
                contentType = ExtensionContentType.MANGA,
                pageUrls = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            )
        }
    }
}
