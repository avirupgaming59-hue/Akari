package akari.core.media

import kotlinx.serialization.Serializable

@Serializable
enum class MediaType {
    MANGA,
    NOVEL,
    ANIME,
}

@Serializable
enum class ReadingDirection {
    LTR,
    RTL,
    WEBTOON,
}

@Serializable
enum class AuthMode {
    LOCAL_ONLY,
    OPTIONAL_CLOUD_SYNC,
    PORTABLE_BACKUP,
}

@Serializable
enum class AkariThemePreset {
    TOKYO_NIGHT,
    AKARI_DEFAULT,
    CATPPUCCIN,
    NORD,
    MONOCHROME,
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
data class LibraryEntry(
    val id: String,
    val mediaType: MediaType,
    val title: String,
    val author: String = "",
    val description: String = "",
    val coverUri: String? = null,
    val sourceId: String = "local",
    val sourceUrl: String? = null,
    val localSafUri: String? = null,
    val isFavorite: Boolean = true,
    val categoryName: String = "Default",
    val tags: List<String> = emptyList(),
    val revision: Long = 1L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class ChapterOrEpisode(
    val id: String,
    val libraryEntryId: String,
    val title: String,
    val number: Float,
    val url: String? = null,
    val localSafUri: String? = null,
    val isRead: Boolean = false,
    val isBookmarked: Boolean = false,
    val lastPageIndex: Int = 0,
    val totalPages: Int = 0,
    val scrollOffsetPx: Int = 0,
    val playbackPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isDownloadedOffline: Boolean = false,
    val revision: Long = 1L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class ExtensionManifest(
    val id: String,
    val name: String,
    val version: String = "1.0.0",
    val ecosystem: String = "AKARI_JS",
    val mediaTypes: List<MediaType> = listOf(MediaType.MANGA),
    val baseUrl: String,
    val permissions: List<String> = emptyList(),
    val scriptBody: String = "",
    val isEnabled: Boolean = false,
    val isApprovedByUser: Boolean = false,
    val healthStatus: String = "UNVERIFIED",
    val repositoryUrl: String = "local",
    val installedAt: Long = System.currentTimeMillis(),
    val schemaVersion: Int = 2,
    val runtimeId: String = "declarative_jsoup",
    val installSource: String = "AI_BUILDER",
    val checksumSha256: String = "",
    val validationReportSummary: String = "",
    val searchSelector: String = "",
    val listSelector: String = "article, .manga-item, .book-item",
    val titleSelector: String = "h1, h2, .title",
    val coverSelector: String = "img[src]",
    val detailSelector: String = "p, .description",
    val chapterSelector: String = "a[href*='chapter'], .chapters a",
    val contentSelector: String = "article p, .reader img, video source",
    val lastUpdatedAt: Long = installedAt,
    val lastHealthCheckAt: Long = 0L,
    val errorCount: Int = 0,
    val lastError: String? = null,
)

@Serializable
enum class EcosystemCompatibilityLevel {
    REGISTERED,
    CATALOG_AVAILABLE,
    RUNTIME_AVAILABLE,
    INSTALLABLE,
    EXECUTION_VERIFIED,
    FULLY_COMPATIBLE,
    UNSUPPORTED,
}

@Serializable
enum class ExtensionFormat {
    AKARI_PKG,
    JS_PLUGIN,
    DECLARATIVE_DOM,
    JSON_REPO,
    OPDS_ATOM,
    COMPANION_API,
    APK_MODULE,
    WASM_MODULE,
}

@Serializable
enum class RuntimeKind {
    QUICKJS_SANDBOX,
    ISOLATED_WEBVIEW,
    WASM_SANDBOX_BRIDGE,
    DECLARATIVE_JSOUP,
    OPDS_ATOM_PARSER,
    REPO_JSON_ADAPTER,
    COMPANION_SERVER_BRIDGE,
    APK_METADATA_INSPECTOR,
}

@Serializable
enum class RuntimeInstallState {
    NOT_INSTALLED,
    INSTALLED,
    UNSUPPORTED,
}

@Serializable
enum class RuntimeInitState {
    UNINITIALIZED,
    INITIALIZING,
    INITIALIZED,
    ERROR,
}

@Serializable
enum class RuntimeHealthState {
    UNKNOWN,
    HEALTHY,
    DEGRADED,
    ERROR,
    UNSUPPORTED,
    DISABLED,
}

@Serializable
enum class RuntimeLifecycleStatus {
    NOT_INSTALLED,
    INSTALLED,
    INITIALIZING,
    INITIALIZED,
    HEALTHY,
    DEGRADED,
    ERROR,
    UNSUPPORTED,
    DISABLED,
}

@Serializable
enum class RuntimeCapabilityLevel {
    FULL_EXECUTION,
    LIMITED_BRIDGE,
    VALIDATION_ONLY,
    CATALOG_ONLY,
    UNSUPPORTED,
}

@Serializable
data class EcosystemDefinition(
    val id: String,
    val name: String,
    val shortCode: String,
    val iconKey: String,
    val supportedMediaTypes: List<MediaType>,
    val upstreamUrl: String,
    val extensionFormat: ExtensionFormat,
    val catalogFormat: String,
    val runtimeKind: RuntimeKind,
    val runtimeId: String,
    val defaultRepoUrl: String,
    val compatibilityLevel: EcosystemCompatibilityLevel,
    val compatibilityNote: String,
    val requiresCompanionServer: Boolean = false,
    val knownLimitations: String = "",
)

@Serializable
data class RuntimeDescriptor(
    val id: String,
    val name: String,
    val version: String,
    val kind: RuntimeKind,
    val isRequired: Boolean,
    val supportedEcosystemIds: List<String>,
    val memoryLimitMb: Int,
    val timeoutMs: Long,
    val description: String,
    val capabilityLevel: RuntimeCapabilityLevel = RuntimeCapabilityLevel.FULL_EXECUTION,
    val capabilityNote: String = "",
)

@Serializable
data class CatalogMediaItem(
    val id: String,
    val title: String,
    val author: String = "",
    val coverUrl: String? = null,
    val detailUrl: String,
    val summary: String = "",
    val mediaType: MediaType,
    val sourceExtensionId: String,
    val ecosystemId: String,
    val language: String = "en",
    val popularityScore: Int = 0,
    val latestChapterTitle: String? = null,
    val latestChapterNumber: Float? = null,
    val updatedAt: Long = 0L,
    val paginationNextUrl: String? = null,
)

@Serializable
data class CatalogChapterItem(
    val id: String,
    val title: String,
    val number: Float,
    val url: String,
)

@Serializable
data class CatalogSeriesDetail(
    val item: CatalogMediaItem,
    val description: String,
    val chapters: List<CatalogChapterItem>,
)

@Serializable
data class StreamSource(
    val label: String,
    val url: String,
    val quality: String = "Auto",
    val subtitleUrl: String? = null,
    val subtitleLabel: String? = null,
)
