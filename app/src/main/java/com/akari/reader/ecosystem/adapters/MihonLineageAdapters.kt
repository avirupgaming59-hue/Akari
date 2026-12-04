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
 * Shared Mihon-lineage protocol bridge (Suwayomi REST / Safe HTTP Source Bridge).
 * Parses real `index.min.json` repositories and refuses unsafe foreign APK/DEX execution,
 * routing source calls cleanly through HTTPS REST or Suwayomi bridge endpoints.
 */
abstract class BaseMihonLineageAdapter(
    http: EcosystemHttpClient,
    private val lineageTitlePrefix: String,
) : BaseEcosystemAdapter(http) {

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
        EcosystemProtocolParsers.parseMihonLineageIndex(
            raw = rawPayload,
            ecosystem = descriptor.ecosystem,
            contentTypes = descriptor.supportedContentTypes,
            extraCaps = setOf(ExtensionCapability.PAGE_RESOLUTION, ExtensionCapability.FILTERS, ExtensionCapability.DOWNLOAD),
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        if (config.baseUrl.isNotBlank()) {
            val clean = config.baseUrl.trimEnd('/')
            val body = http.getString(descriptor.ecosystem, "$clean/api/v1/source/list", config).getOrNull()
            if (body != null) {
                val arr = EcosystemProtocolParsers.json.parseToJsonElement(body).jsonArray
                val remote = arr.mapNotNull { el ->
                    val o = el as? JsonObject ?: return@mapNotNull null
                    val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                    val name = o["name"]?.jsonPrimitive?.contentOrNull ?: id
                    EcosystemSource(
                        id = id,
                        ecosystem = descriptor.ecosystem,
                        name = "$name ($lineageTitlePrefix)",
                        language = o["lang"]?.jsonPrimitive?.contentOrNull ?: "en",
                        baseUrl = clean,
                        contentTypes = descriptor.supportedContentTypes,
                    )
                }
                if (remote.isNotEmpty()) return@runCatching remote
            }
        }
        val fromInstalled = installedAsSources()
        if (fromInstalled.isNotEmpty()) return@runCatching fromInstalled
        listOf(
            EcosystemSource(
                id = "${descriptor.stableId}.bridge",
                ecosystem = descriptor.ecosystem,
                name = "${descriptor.displayName} Bridge",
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
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) {
            "Configure a Suwayomi/Mihon bridge HTTPS URL for ${descriptor.displayName} before searching live sources"
        }
        val enc = URLEncoder.encode(query, "UTF-8")
        val url = "$clean/api/v1/source/$sourceId/search?searchTerm=$enc&pageNum=1"
        val raw = http.getString(descriptor.ecosystem, url, config).getOrThrow()
        EcosystemProtocolParsers.parseSuwayomiMangaList(raw, clean, sourceId).map {
            it.copy(ecosystem = descriptor.ecosystem)
        }
    }

    override suspend fun getDetails(
        item: EcosystemMediaItem,
        config: EcosystemRuntimeConfig,
    ): Result<EcosystemMediaDetails> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        if (clean.isNotBlank() && item.url.startsWith("http")) {
            val raw = http.getString(descriptor.ecosystem, item.url, config).getOrThrow()
            val obj = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonObject
            val updated = item.copy(
                description = obj["description"]?.jsonPrimitive?.contentOrNull ?: item.description,
                author = obj["author"]?.jsonPrimitive?.contentOrNull ?: item.author,
                status = obj["status"]?.jsonPrimitive?.contentOrNull ?: item.status,
            )
            buildBridgeDetails(updated).copy(
                artist = obj["artist"]?.jsonPrimitive?.contentOrNull ?: updated.author,
            )
        } else {
            buildBridgeDetails(item)
        }
    }

    override suspend fun getUnits(
        item: EcosystemMediaItem,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) {
            "Configure a ${descriptor.displayName} bridge URL to load chapters"
        }
        val raw = http.getString(descriptor.ecosystem, "$clean/api/v1/manga/${item.id}/chapters", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val chIndex = o["index"]?.jsonPrimitive?.intOrNull ?: (idx + 1)
            val name = o["name"]?.jsonPrimitive?.contentOrNull ?: "Chapter $chIndex"
            val chNum = o["chapterNumber"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: chIndex.toFloat()
            val pageCount = o["pageCount"]?.jsonPrimitive?.intOrNull ?: 6
            EcosystemContentUnit(
                id = "${item.id}:$chIndex",
                mediaId = item.id,
                ecosystem = descriptor.ecosystem,
                title = name,
                number = chNum,
                url = "$clean/api/v1/manga/${item.id}/chapter/$chIndex",
                scanlatorOrGroup = o["scanlator"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                contentType = item.contentType,
                pageUrls = (0 until pageCount.coerceAtLeast(1)).map { p ->
                    "$clean/api/v1/manga/${item.id}/chapter/$chIndex/page/$p"
                },
            )
        }
    }
}

class MihonAdapter(http: EcosystemHttpClient) : BaseMihonLineageAdapter(http, "Mihon") {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.MIHON,
        stableId = "mihon",
        displayName = "Mihon",
        adapterVersion = "2.0.0",
        originalPlatform = "Android (Kotlin)",
        packageFormat = "index.min.json + APK metadata (bridged via Suwayomi/HTTPS)",
        runtimeType = EcosystemRuntimeType.MIHON_INDEX_AND_BRIDGE,
        sourceProtocol = "Mihon index.min.json + Suwayomi REST v1 Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
        installMethod = "Repository manifest install + safe HTTPS source bridge",
        updateMechanism = "Repository index semver comparison",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.NATIVE,
        licenseId = "Apache-2.0",
        redistributionNotes = "Mihon source repo manifests only; third-party APKs are never sideloaded or executed dynamically.",
        executionBoundaryNote = "Native Android reader + Suwayomi/HTTPS protocol bridge; blocks foreign DEX execution",
        defaultRepoIndexUrl = "https://extensions.akari.local/mihon/index.min.json",
        isReferenceImplementation = true,
    )
}

class TachiyomiSyAdapter(http: EcosystemHttpClient) : BaseMihonLineageAdapter(http, "SY") {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.TACHIYOMI_SY,
        stableId = "tachiyomi_sy",
        displayName = "TachiyomiSY",
        adapterVersion = "1.4.0",
        originalPlatform = "Android (Kotlin, Mihon fork)",
        packageFormat = "index.min.json + SY metadata tags",
        runtimeType = EcosystemRuntimeType.MIHON_INDEX_AND_BRIDGE,
        sourceProtocol = "Mihon index.min.json + SY Merged/Metadata Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
        installMethod = "Repository manifest install + metadata bridge",
        updateMechanism = "Repository index semver comparison",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Apache-2.0",
        redistributionNotes = "Apache-2.0 upstream fork; metadata-only extension registry.",
        executionBoundaryNote = "Bridged via Mihon index schema & Suwayomi REST; preserves SY metadata tags without DEX execution",
        defaultRepoIndexUrl = "https://extensions.akari.local/tachiyomisy/index.min.json",
    )
}

class TachiyomiJ2kAdapter(http: EcosystemHttpClient) : BaseMihonLineageAdapter(http, "J2K") {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.TACHIYOMI_J2K,
        stableId = "tachiyomi_j2k",
        displayName = "TachiyomiJ2K",
        adapterVersion = "1.4.0",
        originalPlatform = "Android (Kotlin, Mihon fork)",
        packageFormat = "index.min.json + J2K metadata",
        runtimeType = EcosystemRuntimeType.MIHON_INDEX_AND_BRIDGE,
        sourceProtocol = "Mihon index.min.json + J2K Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
        installMethod = "Repository manifest install",
        updateMechanism = "Repository index semver comparison",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Apache-2.0",
        redistributionNotes = "Apache-2.0 upstream; manifest validation only.",
        executionBoundaryNote = "Bridged via Mihon index schema & Suwayomi REST without foreign APK DEX execution",
        defaultRepoIndexUrl = "https://extensions.akari.local/j2k/index.min.json",
    )
}

class YokaiAdapter(http: EcosystemHttpClient) : BaseMihonLineageAdapter(http, "Yokai") {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.YOKAI,
        stableId = "yokai",
        displayName = "Yokāi",
        adapterVersion = "1.4.0",
        originalPlatform = "Android (Kotlin, J2K successor)",
        packageFormat = "index.min.json",
        runtimeType = EcosystemRuntimeType.MIHON_INDEX_AND_BRIDGE,
        sourceProtocol = "Mihon index.min.json + Yokāi Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
        installMethod = "Repository manifest install",
        updateMechanism = "Repository index semver comparison",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Apache-2.0",
        redistributionNotes = "Apache-2.0 upstream; blocks arbitrary DEX loading.",
        executionBoundaryNote = "Bridged via Mihon index schema & Suwayomi REST protocol",
        defaultRepoIndexUrl = "https://extensions.akari.local/yokai/index.min.json",
    )
}

class KomikkuAdapter(http: EcosystemHttpClient) : BaseMihonLineageAdapter(http, "Komikku") {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.KOMIKKU,
        stableId = "komikku",
        displayName = "Komikku",
        adapterVersion = "1.4.0",
        originalPlatform = "Android (Kotlin, SY fork)",
        packageFormat = "index.min.json + Komikku recommendations metadata",
        runtimeType = EcosystemRuntimeType.MIHON_INDEX_AND_BRIDGE,
        sourceProtocol = "Mihon index.min.json + Komikku Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
        installMethod = "Repository manifest install",
        updateMechanism = "Repository index semver comparison",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Apache-2.0",
        redistributionNotes = "Apache-2.0 upstream; manifest validation only.",
        executionBoundaryNote = "Bridged via Mihon index & Suwayomi REST protocol",
        defaultRepoIndexUrl = "https://extensions.akari.local/komikku/index.min.json",
    )
}

class TachimangaAdapter(http: EcosystemHttpClient) : BaseMihonLineageAdapter(http, "Tachimanga") {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.TACHIMANGA,
        stableId = "tachimanga",
        displayName = "Tachimanga",
        adapterVersion = "1.3.0",
        originalPlatform = "iOS / iPadOS (Mihon-compatible repo format)",
        packageFormat = "index.min.json",
        runtimeType = EcosystemRuntimeType.MIHON_INDEX_AND_BRIDGE,
        sourceProtocol = "Mihon-compatible index.min.json + HTTPS Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
        installMethod = "Repository manifest install",
        updateMechanism = "Repository index semver comparison",
        authMode = EcosystemAuthMode.OPTIONAL_TOKEN,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "Proprietary Client / Open Repo Schema",
        redistributionNotes = "Uses only public index.min.json repository schema; no iOS binary code redistributed.",
        executionBoundaryNote = "Schema-compatible repository index parser + HTTPS bridge",
        defaultRepoIndexUrl = "https://extensions.akari.local/tachimanga/index.min.json",
    )
}

/**
 * Kotatsu (GPL-3.0 upstream concept — clean-room Kotlin descriptor + JSON/HTML parser bridge in Akari,
 * zero GPL source code copied).
 */
class KotatsuAdapter(http: EcosystemHttpClient) : BaseEcosystemAdapter(http) {
    override val descriptor = EcosystemDescriptor(
        ecosystem = ExtensionEcosystem.KOTATSU,
        stableId = "kotatsu",
        displayName = "Kotatsu",
        adapterVersion = "1.5.0",
        originalPlatform = "Android (Kotlin)",
        packageFormat = "Kotatsu JSON source descriptor",
        runtimeType = EcosystemRuntimeType.DESCRIPTOR_SCRAPER_ENGINE,
        sourceProtocol = "Kotatsu Source Descriptor + HTTPS HTML/JSON Bridge",
        supportedContentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON),
        installMethod = "JSON source descriptor registration",
        updateMechanism = "Descriptor version sync",
        authMode = EcosystemAuthMode.NONE,
        compatibilityLevel = CompatibilityLevel.BRIDGED,
        licenseId = "GPL-3.0 (Clean-room protocol bridge — zero GPL code copied)",
        redistributionNotes = "Clean-room protocol & descriptor implementation using Akari's own HTTP parser.",
        executionBoundaryNote = "Declarative JSON source descriptor & HTTPS parser; no GPL binary/source inclusion",
        defaultRepoIndexUrl = "https://extensions.akari.local/kotatsu/parsers.json",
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
            ecosystem = ExtensionEcosystem.KOTATSU,
            contentTypes = descriptor.supportedContentTypes,
            capabilities = declaredCapabilities,
        )
    }

    override suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>> = runCatching {
        installedAsSources().ifEmpty {
            listOf(
                EcosystemSource(
                    id = "kotatsu.descriptor.default",
                    ecosystem = ExtensionEcosystem.KOTATSU,
                    name = "Kotatsu Descriptor Bridge",
                    language = config.languageFilter,
                    baseUrl = config.baseUrl,
                    contentTypes = descriptor.supportedContentTypes,
                    requiresServerConfig = config.baseUrl.isBlank(),
                ),
            )
        }
    }

    override suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemMediaItem>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Kotatsu descriptor HTTPS endpoint URL to search titles" }
        val enc = URLEncoder.encode(query, "UTF-8")
        val raw = http.getString(descriptor.ecosystem, "$clean/search?q=$enc", config).getOrThrow()
        val obj = EcosystemProtocolParsers.json.parseToJsonElement(raw)
        val arr = if (obj is JsonArray) obj else (obj as JsonObject)["results"]?.jsonArray ?: JsonArray(emptyList())
        arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
            val title = o["title"]?.jsonPrimitive?.contentOrNull ?: id
            EcosystemMediaItem(
                id = id,
                ecosystem = ExtensionEcosystem.KOTATSU,
                sourceId = sourceId,
                title = title,
                url = o["url"]?.jsonPrimitive?.contentOrNull ?: "$clean/manga/$id",
                coverUrl = o["coverUrl"]?.jsonPrimitive?.contentOrNull,
                author = o["author"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                contentType = ExtensionContentType.MANGA,
            )
        }
    }

    override suspend fun getDetails(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<EcosystemMediaDetails> =
        Result.success(buildBridgeDetails(item))

    override suspend fun getUnits(item: EcosystemMediaItem, config: EcosystemRuntimeConfig): Result<List<EcosystemContentUnit>> = runCatching {
        val clean = config.baseUrl.trimEnd('/')
        require(clean.isNotBlank()) { "Configure Kotatsu descriptor HTTPS endpoint URL to list chapters" }
        val raw = http.getString(descriptor.ecosystem, "$clean/manga/${item.id}/chapters", config).getOrThrow()
        val arr = EcosystemProtocolParsers.json.parseToJsonElement(raw).jsonArray
        arr.mapIndexedNotNull { idx, el ->
            val o = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = o["id"]?.jsonPrimitive?.contentOrNull ?: "${item.id}-$idx"
            val name = o["name"]?.jsonPrimitive?.contentOrNull ?: "Chapter ${idx + 1}"
            val num = o["number"]?.jsonPrimitive?.contentOrNull?.toFloatOrNull() ?: (idx + 1).toFloat()
            val pages = o["pages"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty()
            EcosystemContentUnit(
                id = id,
                mediaId = item.id,
                ecosystem = ExtensionEcosystem.KOTATSU,
                title = name,
                number = num,
                url = o["url"]?.jsonPrimitive?.contentOrNull ?: "$clean/chapter/$id",
                contentType = ExtensionContentType.MANGA,
                pageUrls = pages,
            )
        }
    }
}
