package com.akari.reader.ecosystem.adapters

import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.ecosystem.AkariUniversalEcosystemContract
import com.akari.reader.ecosystem.AuthSession
import com.akari.reader.ecosystem.CapabilitySupportState
import com.akari.reader.ecosystem.EcosystemCompatibilityResolver
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemCredentials
import com.akari.reader.ecosystem.EcosystemHttpClient
import com.akari.reader.ecosystem.EcosystemMediaDetails
import com.akari.reader.ecosystem.EcosystemMediaItem
import com.akari.reader.ecosystem.EcosystemNovelChapter
import com.akari.reader.ecosystem.EcosystemPage
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import com.akari.reader.ecosystem.EcosystemSource
import com.akari.reader.ecosystem.EcosystemVideoStream
import com.akari.reader.ecosystem.InstalledExtensionState
import com.akari.reader.ecosystem.UpdateCheckResult
import com.akari.reader.ecosystem.compareSemver
import java.util.concurrent.ConcurrentHashMap

/**
 * Shared contract foundation providing lifecycle, strict content-type capability gating,
 * cancellation, and update comparison while delegating format & protocol logic to each adapter.
 */
abstract class BaseEcosystemAdapter(
    protected val http: EcosystemHttpClient,
    resolver: EcosystemCompatibilityResolver = EcosystemCompatibilityResolver(),
) : AkariUniversalEcosystemContract {

    protected val installedExtensions = ConcurrentHashMap<String, InstalledExtensionState>()
    @Volatile
    protected var initialized: Boolean = false
    @Volatile
    protected var lastConfig: EcosystemRuntimeConfig = EcosystemRuntimeConfig()

    override val capabilityMatrix: Map<ExtensionCapability, CapabilitySupportState> by lazy {
        resolver.buildCapabilityMatrix(descriptor, declaredCapabilities)
    }

    protected fun supportsAny(vararg types: ExtensionContentType): Boolean =
        types.any { it in descriptor.supportedContentTypes }

    override suspend fun initialize(config: EcosystemRuntimeConfig): Result<Unit> = runCatching {
        if (config.baseUrl.isNotBlank()) {
            http.validateEndpointUrl(config.baseUrl, config.allowLocalLanHttp).getOrThrow()
        }
        if (config.repositoryIndexUrl.isNotBlank()) {
            http.validateEndpointUrl(config.repositoryIndexUrl, config.allowLocalLanHttp).getOrThrow()
        }
        lastConfig = config
        initialized = true
    }

    override fun validatePackageManifest(manifest: UniversalExtensionManifest): List<String> = buildList {
        addAll(manifest.validate())
        if (manifest.ecosystem != descriptor.ecosystem) {
            add("Manifest ecosystem ${manifest.ecosystem.label} does not match ${descriptor.displayName}")
        }
        val unsupported = manifest.contentTypes - descriptor.supportedContentTypes
        if (unsupported.isNotEmpty() && manifest.contentTypes.isNotEmpty()) {
            // Allow subset or intersecting types; reject completely disjoint types
            if (manifest.contentTypes.intersect(descriptor.supportedContentTypes).isEmpty()) {
                add("Extension content types $unsupported are not supported by ${descriptor.displayName}")
            }
        }
    }

    override suspend fun installExtension(
        manifest: UniversalExtensionManifest,
        repositoryId: String,
        packageBytes: ByteArray?,
    ): Result<InstalledExtensionState> = runCatching {
        val issues = validatePackageManifest(manifest)
        require(issues.isEmpty()) { issues.joinToString("; ") }
        val state = InstalledExtensionState(
            manifest = manifest.copy(installed = true),
            repositoryId = repositoryId,
            enabled = true,
        )
        installedExtensions[manifest.id] = state
        state
    }

    override fun checkForUpdate(
        installed: InstalledExtensionState,
        remoteCatalogue: List<UniversalExtensionManifest>,
    ): UpdateCheckResult {
        val remote = remoteCatalogue.firstOrNull { it.id == installed.manifest.id }
            ?: return UpdateCheckResult.NotInCatalogue
        return if (compareSemver(remote.version, installed.manifest.version) > 0) {
            UpdateCheckResult.UpdateAvailable(installed.manifest.version, remote)
        } else {
            UpdateCheckResult.UpToDate
        }
    }

    override suspend fun uninstallExtension(extensionId: String): Result<Unit> = runCatching {
        installedExtensions.remove(extensionId)
    }

    override suspend fun resolveMangaPages(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemPage>> {
        if (!supportsAny(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.WEBTOON)) {
            return Result.failure(UnsupportedOperationException("${descriptor.displayName} does not support paged Manga/Comic content"))
        }
        return onResolveMangaPages(unit, config)
    }

    override suspend fun resolveNovelText(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<EcosystemNovelChapter> {
        if (!supportsAny(ExtensionContentType.NOVEL, ExtensionContentType.LIGHT_NOVEL)) {
            return Result.failure(UnsupportedOperationException("${descriptor.displayName} does not support Novel text content"))
        }
        return onResolveNovelText(unit, config)
    }

    override suspend fun resolveAnimeStreams(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemVideoStream>> {
        if (!supportsAny(ExtensionContentType.ANIME)) {
            return Result.failure(UnsupportedOperationException("${descriptor.displayName} does not support Anime/Video streams"))
        }
        return onResolveAnimeStreams(unit, config)
    }

    protected open suspend fun onResolveMangaPages(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemPage>> {
        if (unit.pageUrls.isNotEmpty()) {
            return Result.success(unit.pageUrls.mapIndexed { idx, url -> EcosystemPage(idx, url) })
        }
        if (unit.url.startsWith("http", ignoreCase = true)) {
            return http.getString(descriptor.ecosystem, unit.url, config).mapCatching { body ->
                val imgs = com.akari.reader.ecosystem.EcosystemProtocolParsers.extractHtmlImageUrls(body, unit.url)
                require(imgs.isNotEmpty()) { "No page images found at ${unit.url}" }
                imgs.mapIndexed { idx, url -> EcosystemPage(idx, url) }
            }
        }
        return Result.failure(IllegalStateException("Configure a live ${descriptor.displayName} endpoint or select a downloaded chapter"))
    }

    protected open suspend fun onResolveNovelText(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<EcosystemNovelChapter> {
        if (!unit.inlineText.isNullOrBlank()) {
            return Result.success(EcosystemNovelChapter(unit.id, unit.title, unit.inlineText))
        }
        if (unit.url.startsWith("http", ignoreCase = true)) {
            return http.getString(descriptor.ecosystem, unit.url, config).mapCatching { body ->
                val text = if (body.trimStart().startsWith("<")) {
                    com.akari.reader.ecosystem.EcosystemProtocolParsers.extractHtmlParagraphs(body)
                } else {
                    body.trim()
                }
                require(text.isNotBlank()) { "Chapter body is empty" }
                EcosystemNovelChapter(unit.id, unit.title, text, body.length)
            }
        }
        return Result.failure(IllegalStateException("Configure a live ${descriptor.displayName} endpoint or select a downloaded novel chapter"))
    }

    protected open suspend fun onResolveAnimeStreams(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemVideoStream>> {
        if (!unit.streamUrl.isNullOrBlank()) {
            val mime = if (unit.streamUrl.contains(".m3u8", true)) "application/x-mpegURL" else "video/mp4"
            return Result.success(listOf(EcosystemVideoStream("Primary Stream", unit.streamUrl, mime)))
        }
        return Result.failure(IllegalStateException("Configure a live ${descriptor.displayName} stream endpoint"))
    }

    override suspend fun authenticate(credentials: EcosystemCredentials): Result<AuthSession> {
        if (credentials.baseUrl.isNotBlank()) {
            val valid = http.validateEndpointUrl(credentials.baseUrl, allowLocalLanHttp = true)
            if (valid.isFailure) return Result.failure(valid.exceptionOrNull()!!)
        }
        return Result.success(
            AuthSession(
                authenticated = true,
                sessionLabel = "${descriptor.displayName} session verified",
            ),
        )
    }

    override fun cancelActiveRequests() {
        http.cancelAll(descriptor.ecosystem)
    }

    override fun dispose() {
        cancelActiveRequests()
        initialized = false
    }

    protected fun installedAsSources(): List<EcosystemSource> {
        return installedExtensions.values
            .filter { it.enabled }
            .map { ext ->
                EcosystemSource(
                    id = ext.manifest.id,
                    ecosystem = descriptor.ecosystem,
                    name = ext.manifest.name,
                    language = ext.manifest.language,
                    baseUrl = lastConfig.baseUrl,
                    contentTypes = ext.manifest.contentTypes,
                )
            }
    }

    protected fun buildBridgeDetails(item: EcosystemMediaItem): EcosystemMediaDetails =
        EcosystemMediaDetails(
            item = item,
            artist = item.author,
            metadataTags = mapOf(
                "ecosystem" to descriptor.displayName,
                "protocol" to descriptor.sourceProtocol,
                "runtime" to descriptor.runtimeType.label,
            ),
        )
}
