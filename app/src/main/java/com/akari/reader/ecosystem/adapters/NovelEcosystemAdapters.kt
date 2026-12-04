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
import com.akari.reader.ecosystem.EcosystemProtocolParsers
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import com.akari.reader.ecosystem.EcosystemRuntimeType
import com.akari.reader.ecosystem.EcosystemSource
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URLEncoder

/**
 * Group C: Light Novel & Publication Ecosystems
 * (LNReader, IReader, Shosetsu, QuickNovel, Ranobe, OPDS, Calibre Content Server).
 */
abstract class BaseNovelEcosystemAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.NOVEL_CONTENT,
        ExtensionCapability.DOWNLOAD,
        ExtensionCapability.READER_HANDOFF,
    )

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        probeBridgeOrIndexSources(
            config = config,
            defaultId = "${descriptor.stableId}.default",
            defaultName = "${descriptor.displayName} Bridge",
            searchProbeSuffix = "/search?q=a",
        )
    }

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure ${descriptor.displayName} HTTPS endpoint URL to search novels" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(descriptor.ecosystem, "$clean/search?q=$enc&page=${page.coerceAtLeast(1)}", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).let {
            if (it is JsonArray) it else it.jsonObject["novels"]?.jsonArray ?: it.jsonObject["results"]?.jsonArray ?: JsonArray(emptyList())
        }
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: o["path"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val title = o["name"]?.jsonPrimitive?.contentOrNull ?: o["title"]?.jsonPrimitive?.contentOrNull ?: id
            EcosystemMediaItem(
                id = id,
                ecosystem = descriptor.ecosystem,
                sourceId = sourceId,
                title = title,
                url = o["url"]?.jsonPrimitive?.contentOrNull ?: "$clean/novel/$id",
                coverUrl = o["cover"]?.jsonPrimitive?.contentOrNull,
                author = o["author"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                description = o["summary"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                contentType = ExtensionContentType.LIGHT_NOVEL,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure ${descriptor.displayName} HTTPS endpoint URL to load chapters" }
        val raw = http.getString(descriptor.ecosystem, "$clean/novel/${item.id}/chapters", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).let {
            if (it is JsonArray) it else it.jsonObject["chapters"]?.jsonArray ?: JsonArray(emptyList())
        }
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: o["path"]?.jsonPrimitive?.contentOrNull ?: "$idx"
            val chUrl = o["url"]?.jsonPrimitive?.contentOrNull ?: "$clean/chapter/$id"
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = descriptor.ecosystem,
                title = o["name"]?.jsonPrimitive?.contentOrNull ?: o["title"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}",
                number = o["chapterNumber"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: (idx + 1).toFloat(),
                url = chUrl,
                contentType = ExtensionContentType.LIGHT_NOVEL,
                inlineText = o["content"]?.jsonPrimitive?.contentOrNull,
            )
        }
    }
}

class LnReaderAdapter(http: EcosystemHttpClient) : BaseNovelEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.LNREADER,
        stableId = "lnreader",
        displayName = "LNReader",
        adapterVersion = "2.1.0",
        protocolVersion = "plugins.min.json-v2",
        originalPlatform = "Android / React Native (TypeScript/JS)",
        packageFormat = "plugins.min.json + HTML novel chapter bridge",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "LNReader plugins.min.json + HTTPS HTML Text Parser",
        supportedContentTypes = setOf(ExtensionContentType.LIGHT_NOVEL, ExtensionContentType.NOVEL),
        installMethod = "Plugin JSON manifest installation",
        updateMechanism = "plugins.min.json version check",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-3.0 (Clean-room plugins.min.json & HTML text parser — zero JS bundle copy)",
        redistributionNotes = "Reads plugins.min.json metadata only; extracts clean novel paragraphs into Akari Novel Reader.",
        executionBoundaryNote = "Reference Novel ecosystem: safe HTTPS HTML paragraph parser into Akari Novel Reader",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("LNReader HTTPS Bridge URL or plugins.min.json URL"),
        isReferenceImplementation = true,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseLnReaderPlugins(rawPayload)
    }
}

class IReaderAdapter(http: EcosystemHttpClient) : BaseNovelEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.IREADER,
        stableId = "ireader",
        displayName = "IReader",
        adapterVersion = "1.5.0",
        protocolVersion = "index.min.json",
        originalPlatform = "Android / Kotlin Multiplatform",
        packageFormat = "IReader index.min.json + HTML/JSON novel source",
        runtimeType = EcosystemRuntimeType.MIHON_INDEX_AND_BRIDGE,
        sourceProtocol = "IReader Catalogue JSON + HTTPS Novel Bridge",
        supportedContentTypes = setOf(ExtensionContentType.LIGHT_NOVEL, ExtensionContentType.NOVEL),
        installMethod = "Repository manifest install",
        updateMechanism = "Catalogue semver comparison",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Apache-2.0",
        redistributionNotes = "Apache-2.0 upstream; manifest-only installation without foreign DEX loading.",
        executionBoundaryNote = "Bridges IReader novel catalog schemas directly into Akari Novel Reader",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("IReader HTTPS Bridge URL or Repository Index URL"),
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.IREADER,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }
}

class ShosetsuAdapter(http: EcosystemHttpClient) : BaseNovelEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.SHOSETSU,
        stableId = "shosetsu",
        displayName = "Shosetsu",
        adapterVersion = "1.4.0",
        protocolVersion = "scripts-index-v1",
        originalPlatform = "Android (Kotlin + Lua extensions)",
        packageFormat = "Shosetsu index.json (scripts array)",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "Shosetsu index.json + HTTPS Novel Text Bridge",
        supportedContentTypes = setOf(ExtensionContentType.LIGHT_NOVEL, ExtensionContentType.NOVEL),
        installMethod = "Repository scripts JSON manifest install",
        updateMechanism = "index.json script version comparison",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-3.0 (Clean-room index.json schema parser)",
        redistributionNotes = "Parses Shosetsu index.json scripts schema safely; never runs unverified native Lua FFI.",
        executionBoundaryNote = "Parses Shosetsu index.json scripts metadata and resolves novel chapters via HTTPS bridge",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Shosetsu HTTPS Bridge URL or scripts index.json URL"),
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseShosetsuIndex(rawPayload)
    }
}

class QuickNovelAdapter(http: EcosystemHttpClient) : BaseNovelEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.QUICKNOVEL,
        stableId = "quicknovel",
        displayName = "QuickNovel",
        adapterVersion = "1.3.0",
        protocolVersion = "provider-v1",
        originalPlatform = "Android (Kotlin)",
        packageFormat = "QuickNovel provider descriptor JSON",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "QuickNovel Provider Registry + HTTPS Novel Reader Bridge",
        supportedContentTypes = setOf(ExtensionContentType.LIGHT_NOVEL, ExtensionContentType.NOVEL),
        installMethod = "Provider descriptor install",
        updateMechanism = "Provider version comparison",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-3.0 (Clean-room HTTP text parser)",
        redistributionNotes = "Clean-room HTTP provider descriptor; outputs directly into Akari Novel Reader.",
        executionBoundaryNote = "Safe HTTPS HTML/JSON novel extraction without bundled third-party code",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("QuickNovel HTTPS Bridge URL"),
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.QUICKNOVEL,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }
}

class RanobeAdapter(http: EcosystemHttpClient) : BaseNovelEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.RANOBE,
        stableId = "ranobe",
        displayName = "Ranobe",
        adapterVersion = "1.3.0",
        protocolVersion = "sources-v1",
        originalPlatform = "Android (Java / Kotlin)",
        packageFormat = "Ranobe JSON source registry",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "Ranobe Source Registry + HTTPS Novel Text Parser",
        supportedContentTypes = setOf(ExtensionContentType.LIGHT_NOVEL, ExtensionContentType.NOVEL),
        installMethod = "JSON source manifest install",
        updateMechanism = "Source registry semver check",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Apache-2.0 / MIT",
        redistributionNotes = "Descriptor-only catalog sync; clean HTML-to-Novel paragraph rendering.",
        executionBoundaryNote = "Safe HTTPS JSON/HTML bridge into Akari Novel Reader",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Ranobe HTTPS Bridge URL"),
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.RANOBE,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }
}

class OpdsAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.OPDS,
        stableId = "opds",
        displayName = "OPDS Catalog",
        adapterVersion = "1.6.0",
        protocolVersion = "OPDS 1.2 / 2.0",
        originalPlatform = "Open Publication Standard (Web / Cross-platform)",
        packageFormat = "OPDS 1.2 Atom XML & OPDS 2.0 JSON",
        runtimeType = EcosystemRuntimeType.OPDS_ATOM_PARSER,
        sourceProtocol = "OPDS 1.2 Atom XML / OPDS 2.0 JSON",
        supportedContentTypes = setOf(
            ExtensionContentType.NOVEL,
            ExtensionContentType.LIGHT_NOVEL,
            ExtensionContentType.MANGA,
            ExtensionContentType.COMIC,
        ),
        installMethod = "Catalog feed subscription (HTTPS)",
        updateMechanism = "Live Atom feed polling",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "Open Standard (OPDS 1.2 / 2.0)",
        redistributionNotes = "Zero proprietary extensions; native XML & JSON OPDS client.",
        executionBoundaryNote = "Native Android XML/JSON OPDS 1.2/2.0 client",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("OPDS 1.2 / 2.0 Catalog Feed URL"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.NOVEL_CONTENT,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.DOWNLOAD,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        if (rawPayload.trimStart().startsWith("<")) {
            val items = EcosystemProtocolParsers.parseOpdsAtomFeed(rawPayload, ExtensionEcosystem.OPDS, "opds.feed")
            items.mapIndexed { idx, item ->
                UniversalExtensionManifest(
                    id = "opds.entry.${idx + 1}",
                    name = item.title,
                    version = "1.0.0",
                    ecosystem = ExtensionEcosystem.OPDS,
                    contentTypes = setOf(item.contentType),
                    capabilities = declaredCapabilities,
                    compatibility = CompatibilityLevel.REMOTE,
                )
            }
        } else {
            EcosystemProtocolParsers.parseGenericDescriptorIndex(
                raw = rawPayload,
                ecosystem = ExtensionEcosystem.OPDS,
                contentTypes = descriptor.supportedContentTypes,
                capabilities = declaredCapabilities,
            )
        }
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        val clean = config.baseUrl.trim()
        if (clean.isNotBlank()) {
            val headers = if (config.username.isNotBlank() && config.apiToken.isNotBlank()) {
                basicAuthHeader(config.username, config.apiToken)
            } else emptyMap()
            val raw = http.getString(ExtensionEcosystem.OPDS, clean, config, headers).getOrThrow()
            if (raw.trimStart().startsWith("<")) {
                EcosystemProtocolParsers.parseOpdsAtomFeed(raw, ExtensionEcosystem.OPDS, "opds.catalog")
            }
        }
        listOf(
            EcosystemSource(
                id = "opds.catalog",
                ecosystem = ExtensionEcosystem.OPDS,
                name = "OPDS Feed",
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
        require(clean.isNotBlank()) { "Configure an OPDS HTTPS catalog URL to browse and search" }
        val url = if (query.isBlank()) clean else "$clean?q=${URLEncoder.encode(query, "UTF-8")}&page=${page.coerceAtLeast(1)}"
        val headers = if (config.username.isNotBlank() && config.apiToken.isNotBlank()) {
            basicAuthHeader(config.username, config.apiToken)
        } else emptyMap()
        val xml = http.getString(ExtensionEcosystem.OPDS, url, config, headers).getOrThrow()
        EcosystemProtocolParsers.parseOpdsAtomFeed(xml, ExtensionEcosystem.OPDS, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> =
        Result.success(
            listOf(
                EcosystemContentUnit(
                    id = item.id,
                    mediaId = item.id,
                    ecosystem = ExtensionEcosystem.OPDS,
                    title = item.title,
                    number = 1f,
                    url = item.url,
                    contentType = item.contentType,
                ),
            ),
        )
}

class CalibreAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.CALIBRE,
        stableId = "calibre",
        displayName = "Calibre Content Server",
        adapterVersion = "1.4.0",
        protocolVersion = "OPDS + /ajax",
        originalPlatform = "Self-hosted Desktop / Server (Python)",
        packageFormat = "Calibre OPDS XML + /ajax/search JSON API",
        runtimeType = EcosystemRuntimeType.OPDS_ATOM_PARSER,
        sourceProtocol = "Calibre /opds Atom Feed + /ajax REST",
        supportedContentTypes = setOf(
            ExtensionContentType.NOVEL,
            ExtensionContentType.LIGHT_NOVEL,
            ExtensionContentType.MANGA,
            ExtensionContentType.COMIC,
        ),
        installMethod = "Self-hosted server registration (HTTPS/LAN)",
        updateMechanism = "Live Calibre library catalog sync",
        authMode = EcosystemAuthMode.SERVER_CREDENTIALS,
        compatibilityLevel = CompatibilityLevel.REMOTE,
        licenseId = "GPL-3.0 (Standard OPDS/HTTP client — zero Calibre code linked)",
        redistributionNotes = "Pure HTTP/OPDS client communicating with user's Calibre Content Server.",
        executionBoundaryNote = "Live OPDS/JSON client with Basic/Token authentication",
        requiresUserConfiguration = true,
        requiredConfiguration = listOf("Calibre Server HTTPS/LAN URL", "Optional Username & Password"),
    )

    override val declaredCapabilities: Set<ExtensionCapability> = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.NOVEL_CONTENT,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.DOWNLOAD,
        ExtensionCapability.READER_HANDOFF,
    )

    override fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>> = runCatching {
        EcosystemProtocolParsers.parseGenericDescriptorIndex(
            raw = rawPayload,
            ecosystem = ExtensionEcosystem.CALIBRE,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    private fun calibreHeaders(config: EcosystemRuntimeConfig): Map<String, String> =
        if (config.username.isNotBlank() && config.apiToken.isNotBlank()) {
            basicAuthHeader(config.username, config.apiToken)
        } else {
            emptyMap()
        }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/')
            val raw = http.getString(ExtensionEcosystem.CALIBRE, "$clean/opds", config, calibreHeaders(config)).getOrThrow()
            EcosystemProtocolParsers.parseOpdsAtomFeed(raw, ExtensionEcosystem.CALIBRE, "calibre.server")
        }
        listOf(
            EcosystemSource(
                id = "calibre.server",
                ecosystem = ExtensionEcosystem.CALIBRE,
                name = "Calibre Library",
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
        require(clean.isNotBlank()) { "Configure Calibre Content Server URL to search books" }
        val url = if (query.isBlank()) "$clean/opds" else "$clean/opds/search/${URLEncoder.encode(query, "UTF-8")}"
        val raw = http.getString(ExtensionEcosystem.CALIBRE, url, config, calibreHeaders(config)).getOrThrow()
        EcosystemProtocolParsers.parseOpdsAtomFeed(raw, ExtensionEcosystem.CALIBRE, sourceId)
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> =
        Result.success(
            listOf(
                EcosystemContentUnit(
                    id = item.id,
                    mediaId = item.id,
                    ecosystem = ExtensionEcosystem.CALIBRE,
                    title = item.title,
                    number = 1f,
                    url = item.url,
                    contentType = item.contentType,
                ),
            ),
        )

    override suspend fun authenticate(credentials: EcosystemCredentials): Result<AuthSession> = runCatching {
        val clean = credentials.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Calibre Server URL is required" }
        val cfg = EcosystemRuntimeConfig(
            baseUrl = clean,
            username = credentials.username,
            apiToken = credentials.secretOrToken,
            allowLocalLanHttp = credentials.allowLocalLanHttp,
        )
        http.getString(ExtensionEcosystem.CALIBRE, "$clean/opds", cfg, calibreHeaders(cfg)).getOrThrow()
        AuthSession(true, "Calibre Content Server authenticated")
    }
}
