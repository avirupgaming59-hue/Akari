package com.example.model

import kotlinx.serialization.Serializable

enum class MediaType(val label: String) {
    MANGA("Manga"),
    COMIC("Comic"),
    NOVEL("Novel"),
    LIGHT_NOVEL("Light Novel"),
    ANIME("Anime"),
    VIDEO("Video"),
}

enum class NovelFormat(val label: String) {
    NONE("None"),
    EPUB("EPUB"),
    PDF("PDF"),
    TXT("TXT"),
    HTML("HTML"),
    CBZ("CBZ"),
    CBR("CBR"),
    INLINE("Built-in Text"),
}

enum class MangaStatus(val label: String) {
    UNKNOWN("Unknown"),
    ONGOING("Ongoing"),
    COMPLETED("Completed"),
    LICENSED("Licensed"),
    PUBLISHING_FINISHED("Publishing Finished"),
    CANCELLED("Cancelled"),
    ON_HIATUS("On Hiatus"),
}

enum class ReadingMode(val label: String, val shortLabel: String) {
    RIGHT_TO_LEFT("Right to Left (Manga)", "RTL"),
    LEFT_TO_RIGHT("Left to Right (Paged)", "LTR"),
    VERTICAL("Vertical (Paged)", "Vertical"),
    LONG_STRIP("Long Strip (Webtoon)", "Long Strip"),
    LONG_STRIP_GAPS("Long Strip with Gaps", "Strip + Gaps"),
    DOUBLE_PAGE("Double Page Spread", "Double"),
}

enum class ReaderScaleMode(val label: String) {
    FIT_WIDTH("Fit width"),
    FIT_HEIGHT("Fit height"),
    ORIGINAL("Original size"),
    FIT_SCREEN("Fit screen"),
}

enum class TapZonePreset(val label: String) {
    DEFAULT("Default 3-Zone"),
    L_SHAPED("L-Shaped"),
    KINDLE("Kindle Edges"),
    EDGE("Edge Tap Only"),
}

enum class NovelTextAlign(val label: String) {
    LEFT("Left"),
    JUSTIFY("Justify"),
    CENTER("Center"),
}

enum class NovelReaderTheme(val label: String, val bgHex: Long, val textHex: Long) {
    PURE_WHITE("White", 0xFFFFFFFF, 0xFF111111),
    SEPIA("Sepia", 0xFFF4ECD8, 0xFF3E2F1C),
    DARK("Dark", 0xFF121318, 0xFFE5E5EA),
    E_INK("E-Ink", 0xFFFFFFFF, 0xFF000000),
}

enum class VideoAspectRatio(val label: String) {
    FIT("Fit"),
    FILL("Fill"),
    ZOOM("Zoom"),
    RATIO_16_9("16:9"),
}

enum class LibraryDisplayMode(val label: String) {
    COMPACT_GRID("Compact grid"),
    COMFORTABLE_GRID("Comfortable grid"),
    LIST("List"),
}

enum class LibrarySortMode(val label: String) {
    TITLE("Alphabetically"),
    LAST_READ("Last read"),
    UNREAD_COUNT("Unread count"),
    DATE_ADDED("Date added"),
    LATEST_CHAPTER("Latest chapter"),
}

enum class ChapterSortMode(val label: String) {
    CHAPTER_NUMBER("By chapter number"),
    SOURCE_ORDER("By source order"),
    UPLOAD_DATE("By upload date"),
}

enum class DownloadStatus(val label: String) {
    QUEUED("Queued"),
    DOWNLOADING("Downloading"),
    COMPLETED("Downloaded"),
    ERROR("Failed"),
    PAUSED("Paused"),
}

enum class DownloadPriority(val label: String, val weight: Int) {
    HIGH("High", 3),
    NORMAL("Normal", 2),
    LOW("Low", 1),
}

@Serializable
data class Manga(
    val id: Long = 0L,
    val sourceId: String,
    val sourceName: String,
    val remoteId: String,
    val url: String,
    val title: String,
    val author: String = "",
    val artist: String = "",
    val description: String = "",
    val genres: List<String> = emptyList(),
    val status: MangaStatus = MangaStatus.UNKNOWN,
    val coverUrl: String = "",
    val localCoverKey: String? = null,
    val inLibrary: Boolean = false,
    val favoriteAt: Long? = null,
    val lastUpdatedAt: Long = 0L,
    val nextExpectedUpdateAt: Long? = null,
    val notes: String = "",
    val readingModeOverride: ReadingMode? = null,
    val mediaType: MediaType = MediaType.MANGA,
    val novelFormat: NovelFormat = NovelFormat.NONE,
    val localContentUri: String? = null,
    val streamUrl: String? = null,
)

@Serializable
data class Chapter(
    val id: Long = 0L,
    val mangaId: Long,
    val remoteId: String,
    val url: String,
    val name: String,
    val chapterNumber: Double,
    val scanlator: String = "",
    val uploadedAt: Long = 0L,
    val fetchedAt: Long = 0L,
    val read: Boolean = false,
    val bookmark: Boolean = false,
    val lastPageRead: Int = 0,
    val totalPages: Int = 10,
    val downloaded: Boolean = false,
    val contentText: String = "",
    val mediaUrl: String? = null,
    val subtitleUrl: String? = null,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val introStartMs: Long = 0L,
    val introEndMs: Long = 85_000L,
    val outroStartMs: Long = 0L,
    val fileChecksum: String? = null,
)

@Serializable
data class Category(
    val id: Long = 0L,
    val name: String,
    val orderIndex: Int = 0,
)

data class LibraryMangaItem(
    val manga: Manga,
    val categoryIds: List<Long>,
    val totalChapters: Int,
    val unreadCount: Int,
    val downloadedCount: Int,
    val lastReadAt: Long?,
)

data class HistoryItem(
    val historyId: Long,
    val manga: Manga,
    val chapter: Chapter,
    val readAt: Long,
    val readDurationMs: Long,
)

data class UpdateItem(
    val manga: Manga,
    val chapter: Chapter,
)

@Serializable
data class TrackEntry(
    val id: Long = 0L,
    val mangaId: Long,
    val trackerName: String,
    val status: String,
    val lastChapterRead: Double,
    val totalChapters: Int,
    val score: Int,
    val updatedAt: Long,
)

data class DownloadItem(
    val id: String,
    val mangaId: Long,
    val mangaTitle: String,
    val chapterId: Long,
    val chapterName: String,
    val status: DownloadStatus,
    val progress: Float,
    val pagesDownloaded: Int,
    val totalPages: Int,
    val mediaType: MediaType = MediaType.MANGA,
    val priority: DownloadPriority = DownloadPriority.NORMAL,
    val localPath: String? = null,
    val checksumSha256: String? = null,
    val errorMessage: String? = null,
)

@Serializable
data class PageBookmark(
    val id: Long = 0L,
    val mangaId: Long,
    val chapterId: Long,
    val pageIndex: Int,
    val note: String = "",
    val createdAt: Long = 0L,
)

@Serializable
data class BackupHistoryEntry(
    val id: Long = 0L,
    val version: Int,
    val mode: String,
    val destination: String,
    val itemCount: Int,
    val checksumSha256: String,
    val encrypted: Boolean,
    val sizeBytes: Long,
    val createdAt: Long,
)

@Serializable
data class AkariBackupPayload(
    val schemaVersion: Int = 2,
    val exportedAt: Long,
    val categories: List<Category>,
    val manga: List<Manga>,
    val chapters: List<Chapter>,
    val tracks: List<TrackEntry> = emptyList(),
    val bookmarks: List<PageBookmark> = emptyList(),
    val settingsJson: String? = null,
    val extensionsJson: String? = null,
)

sealed interface ReaderPageSource {
    data class RemoteUrl(val url: String, val index: Int, val total: Int) : ReaderPageSource
    data class LocalPanel(
        val chapterTitle: String,
        val mangaTitle: String,
        val pageIndex: Int,
        val totalPages: Int,
        val coverKey: String?,
        val accentSeed: Int,
    ) : ReaderPageSource
}
