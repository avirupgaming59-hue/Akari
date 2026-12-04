package com.akari.reader.ecosystem

import com.akari.reader.data.model.CompatibilityLevel
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepository
import kotlinx.serialization.Serializable

/**
 * Truthful granular compatibility lifecycle states per TITAN-10.
 * Never promotes unconfigured, offline, or metadata-only ecosystems to NATIVE_FULL / BRIDGED_FULL.
 */
@Serializable
enum class EcosystemCompatibilityStage(val label: String) {
    REGISTERED_ONLY("Registered Only"),
    CATALOG_AVAILABLE("Catalog Available"),
    INSTALLABLE("Installable"),
    RUNTIME_AVAILABLE("Runtime Available"),
    CONFIGURATION_REQUIRED("Config Required"),
    PARTIAL("Partial"),
    NATIVE_FULL("Native Full"),
    BRIDGED_FULL("Bridged Full"),
    NETWORK_UNAVAILABLE("Network Unavailable"),
    BLOCKED("Blocked"),
    UNSUPPORTED("Unsupported"),
    NOT_APPLICABLE("Not Applicable");

    val isFullyCompatible: Boolean
        get() = this == NATIVE_FULL || this == BRIDGED_FULL
}

@Serializable
enum class EcosystemRuntimeType(val label: String) {
    MIHON_INDEX_AND_BRIDGE("Mihon Index + HTTPS/Suwayomi Bridge"),
    DESCRIPTOR_SCRAPER_ENGINE("Safe Descriptor & HTML/JSON Protocol Engine"),
    SERVER_API_CLIENT("Authenticated HTTPS REST/GraphQL Client"),
    OPDS_ATOM_PARSER("OPDS 1.2 Atom XML & OPDS 2.0 JSON Client"),
    STREAM_MANIFEST_RESOLVER("Media3 HLS/MP4 Stream Protocol Resolver"),
    ARCHIVE_AND_FEED_ENGINE("Archive + RSS/Atom/JSON Feed Client"),
}

@Serializable
enum class EcosystemAuthMode(val label: String) {
    NONE("No authentication required"),
    OPTIONAL_TOKEN("Optional API key / Bearer token"),
    SERVER_CREDENTIALS("Server URL + API Key or Basic/Token auth"),
    OAUTH_OR_TOKEN("OAuth / Session Token"),
}

@Serializable
enum class VerificationLayer(val label: String) {
    STATIC_CONTRACT("Static Contract"),
    RUNTIME_LIFECYCLE("Runtime Lifecycle"),
    PROTOCOL_PARSING("Protocol Parsing"),
    LIVE_INTEGRATION("Live Integration"),
    CONTENT_PIPELINE("Content Pipeline"),
}

@Serializable
enum class VerificationType(val label: String) {
    STATIC_AND_CONTRACT("Static & Contract Only"),
    RUNTIME_AND_PROTOCOL("Runtime & Protocol Fixtures"),
    LIVE_ENDPOINT("Live Endpoint Probe"),
    FULL_PIPELINE("Full End-to-End Pipeline"),
}

@Serializable
data class VerificationEvidence(
    val ecosystemStableId: String,
    val lastVerificationTime: Long,
    val verificationType: VerificationType,
    val passedChecks: List<String> = emptyList(),
    val failedChecks: List<String> = emptyList(),
    val skippedChecks: List<String> = emptyList(),
    val requiredConfiguration: List<String> = emptyList(),
    val lastError: String? = null,
    val evidenceSummary: String,
    val adapterVersion: String,
    val protocolVersion: String,
)

@Serializable
sealed interface CapabilitySupportState {
    @Serializable
    data class Native(val detail: String) : CapabilitySupportState

    @Serializable
    data class Bridged(val mechanism: String, val requiresBridgeConfig: Boolean = true) : CapabilitySupportState

    @Serializable
    data class Partial(val supported: String, val limitation: String) : CapabilitySupportState

    @Serializable
    data class ConfigurationRequired(val requiredConfig: String) : CapabilitySupportState

    @Serializable
    data class Blocked(val boundaryReason: String) : CapabilitySupportState

    @Serializable
    data class NotApplicable(val reason: String) : CapabilitySupportState

    @Serializable
    data class Unsupported(val blocker: String) : CapabilitySupportState
}

/**
 * Full authoritative inventory descriptor for each registered ecosystem.
 * Contains zero fabricated `.local` or `.invalid` URLs.
 */
@Serializable
data class EcosystemDescriptor(
    val ecosystem: ExtensionEcosystem,
    val stableId: String,
    val displayName: String,
    val adapterVersion: String,
    val protocolVersion: String = "1.0",
    val originalPlatform: String,
    val packageFormat: String,
    val runtimeType: EcosystemRuntimeType,
    val sourceProtocol: String,
    val supportedContentTypes: Set<ExtensionContentType>,
    val installMethod: String,
    val updateMechanism: String,
    val authMode: EcosystemAuthMode,
    val compatibilityLevel: CompatibilityLevel,
    val licenseId: String,
    val redistributionNotes: String,
    val executionBoundaryNote: String,
    val officialApiBaseUrl: String? = null,
    val requiresUserConfiguration: Boolean = true,
    val requiredConfiguration: List<String> = emptyList(),
    val isReferenceImplementation: Boolean = false,
)

@Serializable
data class EcosystemRuntimeConfig(
    val baseUrl: String = "",
    val repositoryIndexUrl: String = "",
    val apiToken: String = "",
    val username: String = "",
    val languageFilter: String = "en",
    val timeoutSeconds: Int = 15,
    val allowLocalLanHttp: Boolean = false,
) {
    val hasConfiguredEndpoint: Boolean
        get() = baseUrl.isNotBlank() || repositoryIndexUrl.isNotBlank()

    fun redactedSummary(): String = buildString {
        append("baseUrl=")
        append(baseUrl.ifBlank { "<unset>" })
        append(", repo=")
        append(repositoryIndexUrl.ifBlank { "<unset>" })
        append(", auth=")
        append(if (apiToken.isNotBlank() || username.isNotBlank()) "<configured-redacted>" else "<none>")
    }
}

@Serializable
data class InstalledExtensionState(
    val manifest: UniversalExtensionManifest,
    val repositoryId: String,
    val enabled: Boolean = true,
    val installedAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
    val sha256Digest: String = "",
    val latestAvailableVersion: String? = null,
    val lastError: String? = null,
) {
    val hasUpdate: Boolean
        get() = latestAvailableVersion != null &&
            compareSemver(latestAvailableVersion, manifest.version) > 0
}

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val currentVersion: String, val targetManifest: UniversalExtensionManifest) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data object NotInCatalogue : UpdateCheckResult
}

data class EcosystemSource(
    val id: String,
    val ecosystem: ExtensionEcosystem,
    val name: String,
    val language: String,
    val baseUrl: String,
    val contentTypes: Set<ExtensionContentType>,
    val supportsSearch: Boolean = true,
    val requiresServerConfig: Boolean = false,
)

data class EcosystemMediaItem(
    val id: String,
    val ecosystem: ExtensionEcosystem,
    val sourceId: String,
    val title: String,
    val url: String,
    val coverUrl: String? = null,
    val author: String = "",
    val description: String = "",
    val genres: List<String> = emptyList(),
    val contentType: ExtensionContentType = ExtensionContentType.MANGA,
    val status: String = "Ongoing",
)

data class EcosystemMediaDetails(
    val item: EcosystemMediaItem,
    val artist: String = "",
    val alternativeTitles: List<String> = emptyList(),
    val totalUnitsHint: Int? = null,
    val metadataTags: Map<String, String> = emptyMap(),
)

data class EcosystemContentUnit(
    val id: String,
    val mediaId: String,
    val ecosystem: ExtensionEcosystem,
    val title: String,
    val number: Float,
    val url: String,
    val scanlatorOrGroup: String = "",
    val publishedAtEpochMillis: Long = System.currentTimeMillis(),
    val contentType: ExtensionContentType = ExtensionContentType.MANGA,
    val inlineText: String? = null,
    val pageUrls: List<String> = emptyList(),
    val streamUrl: String? = null,
)

data class EcosystemPage(
    val index: Int,
    val imageUrl: String,
    val headers: Map<String, String> = emptyMap(),
)

data class EcosystemNovelChapter(
    val unitId: String,
    val title: String,
    val plainText: String,
    val htmlSourceLength: Int = plainText.length,
)

data class EcosystemVideoStream(
    val label: String,
    val streamUrl: String,
    val mimeType: String = "application/x-mpegURL",
    val subtitleUrl: String? = null,
    val subtitleLang: String? = null,
    val qualityHeight: Int? = null,
    val headers: Map<String, String> = emptyMap(),
)

data class EcosystemCredentials(
    val baseUrl: String,
    val username: String = "",
    val secretOrToken: String = "",
    val allowLocalLanHttp: Boolean = false,
)

data class AuthSession(
    val authenticated: Boolean,
    val sessionLabel: String,
    val expiresAtEpochMillis: Long? = null,
)

data class EcosystemHealthSnapshot(
    val ecosystem: ExtensionEcosystem,
    val stage: EcosystemCompatibilityStage,
    val initialized: Boolean = false,
    val configured: Boolean = false,
    val connected: Boolean = false,
    val installedCount: Int = 0,
    val enabledCount: Int = 0,
    val catalogCount: Int = 0,
    val updateCount: Int = 0,
    val lastVerifiedEpochMillis: Long? = null,
    val lastLatencyMs: Long? = null,
    val lastError: String? = null,
    val recoveryGuidance: String? = null,
    val verificationEvidence: VerificationEvidence? = null,
)

/**
 * Formal common contract for all 33 third-party ecosystems in Akari.
 * Enforces capability-based integration, lifecycle safety, cancellation, and Play-policy compliance.
 */
interface AkariUniversalEcosystemContract {
    val descriptor: EcosystemDescriptor
    val declaredCapabilities: Set<ExtensionCapability>
    val capabilityMatrix: Map<ExtensionCapability, CapabilitySupportState>

    suspend fun initialize(config: EcosystemRuntimeConfig = EcosystemRuntimeConfig()): Result<Unit>

    fun validateRepositoryIndex(rawPayload: String): Result<List<UniversalExtensionManifest>>

    fun validatePackageManifest(manifest: UniversalExtensionManifest): List<String>

    suspend fun enumerateRepositories(
        config: EcosystemRuntimeConfig,
        registeredRepos: List<UniversalRepository> = emptyList(),
    ): Result<List<UniversalRepository>>

    suspend fun installExtension(
        manifest: UniversalExtensionManifest,
        repositoryId: String,
        packageBytes: ByteArray? = null,
    ): Result<InstalledExtensionState>

    suspend fun enableExtension(extensionId: String): Result<InstalledExtensionState>

    suspend fun disableExtension(extensionId: String): Result<InstalledExtensionState>

    fun checkForUpdate(
        installed: InstalledExtensionState,
        remoteCatalogue: List<UniversalExtensionManifest>,
    ): UpdateCheckResult

    suspend fun uninstallExtension(extensionId: String): Result<Unit>

    suspend fun enumerateSources(config: EcosystemRuntimeConfig): Result<List<EcosystemSource>>

    suspend fun search(
        sourceId: String,
        query: String,
        config: EcosystemRuntimeConfig,
        page: Int = 1,
    ): Result<List<EcosystemMediaItem>>

    suspend fun getDetails(
        item: EcosystemMediaItem,
        config: EcosystemRuntimeConfig,
    ): Result<EcosystemMediaDetails>

    suspend fun getUnits(
        item: EcosystemMediaItem,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemContentUnit>>

    suspend fun resolveMangaPages(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemPage>>

    suspend fun resolveNovelText(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<EcosystemNovelChapter>

    suspend fun resolveAnimeStreams(
        unit: EcosystemContentUnit,
        config: EcosystemRuntimeConfig,
    ): Result<List<EcosystemVideoStream>>

    suspend fun authenticate(credentials: EcosystemCredentials): Result<AuthSession>

    fun getHealth(
        config: EcosystemRuntimeConfig,
        initialized: Boolean,
        catalogCount: Int,
        updateCount: Int,
        lastEvidence: VerificationEvidence?,
        lastLatencyMs: Long?,
        lastError: String?,
        recoveryGuidance: String?,
    ): EcosystemHealthSnapshot

    fun cancelActiveRequests()

    fun dispose()
}

fun compareSemver(a: String, b: String): Int {
    val pa = a.substringBefore('-').substringBefore('+').split('.').map { it.toIntOrNull() ?: 0 }
    val pb = b.substringBefore('-').substringBefore('+').split('.').map { it.toIntOrNull() ?: 0 }
    val max = maxOf(pa.size, pb.size)
    for (i in 0 until max) {
        val va = pa.getOrElse(i) { 0 }
        val vb = pb.getOrElse(i) { 0 }
        if (va != vb) return va.compareTo(vb)
    }
    return 0
}
