package com.example.akari.data.model

import kotlinx.serialization.Serializable

enum class MangaStatus(val code: Int, val label: String) {
    UNKNOWN(0, "Unknown"),
    ONGOING(1, "Ongoing"),
    COMPLETED(2, "Completed"),
    LICENSED(3, "Licensed"),
    PUBLISHING_FINISHED(4, "Publishing Finished"),
    CANCELLED(5, "Cancelled"),
    ON_HIATUS(6, "On Hiatus");

    companion object {
        fun fromCode(code: Int): MangaStatus = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

enum class ReadingMode(val id: Int, val label: String) {
    LEFT_TO_RIGHT(0, "Left to Right"),
    RIGHT_TO_LEFT(1, "Right to Left (Manga)"),
    VERTICAL(2, "Vertical"),
    LONG_STRIP(3, "Long Strip (Webtoon)");

    companion object {
        fun fromId(id: Int): ReadingMode = entries.firstOrNull { it.id == id } ?: RIGHT_TO_LEFT
    }
}

enum class ReaderColorFilter(val id: Int, val label: String) {
    NONE(0, "Default"),
    SEPIA(1, "Warm Paper"),
    GRAYSCALE(2, "Grayscale"),
    INVERTED(3, "Inverted");

    companion object {
        fun fromId(id: Int): ReaderColorFilter = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class LibraryDisplayMode(val id: String, val label: String) {
    COMPACT_GRID("compact_grid", "Compact grid"),
    COMFORTABLE_GRID("comfortable_grid", "Comfortable grid"),
    LIST("list", "List");

    companion object {
        fun fromId(id: String): LibraryDisplayMode = entries.firstOrNull { it.id == id } ?: COMFORTABLE_GRID
    }
}

enum class LibrarySortMode(val id: String, val label: String) {
    ALPHABETICAL("alpha", "Alphabetically"),
    LAST_READ("last_read", "Last read"),
    UNREAD_COUNT("unread", "Unread count"),
    TOTAL_CHAPTERS("chapters", "Total chapters"),
    DATE_ADDED("added", "Date added");

    companion object {
        fun fromId(id: String): LibrarySortMode = entries.firstOrNull { it.id == id } ?: ALPHABETICAL
    }
}

enum class AppTheme(val id: String, val label: String) {
    TACHIYOMI("default", "Akari Blue"),
    TOKYO_NIGHT("tokyo_night", "Tokyo Night"),
    MIDNIGHT_DUSK("midnight_dusk", "Midnight Dusk"),
    CATPPUCCIN("catppuccin", "Catppuccin"),
    NORD("nord", "Nord"),
    GREEN_APPLE("green_apple", "Green Apple"),
    STRAWBERRY("strawberry", "Strawberry Daiquiri"),
    TAKO("tako", "Tako"),
    MONET("monet", "Dynamic (Material You)");

    companion object {
        fun fromId(id: String): AppTheme = entries.firstOrNull { it.id == id } ?: TOKYO_NIGHT
    }
}

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "Follow system"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String): ThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class TrackerService(val id: Long, val label: String, val colorHex: Long) {
    ANILIST(1L, "AniList", 0xFF02A9FF),
    MYANIMELIST(2L, "MyAnimeList", 0xFF2E51A2),
    KITSU(3L, "Kitsu", 0xFFF75239),
    MANGAUPDATES(4L, "MangaUpdates", 0xFF5D8AA8);

    companion object {
        fun fromId(id: Long): TrackerService = entries.firstOrNull { it.id == id } ?: ANILIST
    }
}

enum class TrackStatus(val code: Int, val label: String) {
    READING(1, "Reading"),
    COMPLETED(2, "Completed"),
    ON_HOLD(3, "On Hold"),
    DROPPED(4, "Dropped"),
    PLAN_TO_READ(5, "Plan to Read");

    companion object {
        fun fromCode(code: Int): TrackStatus = entries.firstOrNull { it.code == code } ?: READING
    }
}

enum class DownloadStatus(val code: Int, val label: String) {
    NOT_DOWNLOADED(0, "Not downloaded"),
    QUEUED(1, "Queued"),
    DOWNLOADING(2, "Downloading"),
    DOWNLOADED(3, "Downloaded"),
    ERROR(4, "Error");

    companion object {
        fun fromCode(code: Int): DownloadStatus = entries.firstOrNull { it.code == code } ?: NOT_DOWNLOADED
    }
}

@Serializable
data class Manga(
    val id: Long = 0L,
    val sourceId: String,
    val sourceName: String,
    val remoteUrl: String,
    val title: String,
    val author: String = "",
    val artist: String = "",
    val description: String = "",
    val genres: List<String> = emptyList(),
    val status: Int = MangaStatus.UNKNOWN.code,
    val thumbnailUrl: String = "",
    val localCoverKey: String? = null,
    val favorite: Boolean = false,
    val addedAt: Long = 0L,
    val lastUpdatedAt: Long = 0L,
    val readingModeOverride: Int? = null,
    val sortDescending: Boolean = true,
    val notes: String = "",
)

@Serializable
data class Chapter(
    val id: Long = 0L,
    val mangaId: Long,
    val remoteUrl: String,
    val name: String,
    val chapterNumber: Float,
    val scanlator: String = "",
    val uploadedAt: Long = 0L,
    val read: Boolean = false,
    val bookmark: Boolean = false,
    val lastPageRead: Int = 0,
    val totalPages: Int = 0,
    val downloadStatus: Int = DownloadStatus.NOT_DOWNLOADED.code,
    val localPagesCount: Int = 0,
)

@Serializable
data class Category(
    val id: Long = 0L,
    val name: String,
    val orderIndex: Int = 0,
)

@Serializable
data class MangaWithStats(
    val manga: Manga,
    val totalChapters: Int,
    val unreadCount: Int,
    val downloadedCount: Int,
    val lastReadAt: Long,
    val categoryIds: List<Long>,
)

data class UpdateItem(
    val chapter: Chapter,
    val manga: Manga,
)

data class HistoryEntry(
    val historyId: Long,
    val manga: Manga,
    val chapter: Chapter,
    val readAt: Long,
    val pageReached: Int,
)

@Serializable
data class TrackEntry(
    val id: Long = 0L,
    val mangaId: Long,
    val trackerId: Long,
    val title: String,
    val lastChapterRead: Float,
    val totalChapters: Int,
    val status: Int = TrackStatus.READING.code,
    val score: Float = 0f,
    val updatedAt: Long = System.currentTimeMillis(),
)

data class DownloadQueueItem(
    val id: Long,
    val manga: Manga,
    val chapter: Chapter,
    val progress: Int,
    val status: DownloadStatus,
)

data class SourceInfo(
    val id: String,
    val name: String,
    val language: String,
    val description: String,
    val isLocal: Boolean = false,
    val supportsLatest: Boolean = true,
    val isPinned: Boolean = false,
    val isEnabled: Boolean = true,
)

data class LibraryStats(
    val libraryCount: Int = 0,
    val totalChapters: Int = 0,
    val readChapters: Int = 0,
    val downloadedChapters: Int = 0,
    val trackedSeries: Int = 0,
    val completedSeries: Int = 0,
    val totalPagesRead: Int = 0,
)

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val categories: List<Category> = emptyList(),
    val manga: List<Manga> = emptyList(),
    val chapters: List<Chapter> = emptyList(),
    val tracks: List<TrackEntry> = emptyList(),
)
