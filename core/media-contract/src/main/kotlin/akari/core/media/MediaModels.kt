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
    val version: String,
    val ecosystem: String,
    val mediaTypes: List<MediaType>,
    val baseUrl: String,
    val permissions: List<String>,
    val scriptBody: String,
    val isEnabled: Boolean = false,
    val isApprovedByUser: Boolean = false,
    val healthStatus: String = "UNVERIFIED",
    val repositoryUrl: String = "local",
    val installedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class StreamSource(
    val label: String,
    val url: String,
    val quality: String = "Auto",
    val subtitleUrl: String? = null,
    val subtitleLabel: String? = null,
)
