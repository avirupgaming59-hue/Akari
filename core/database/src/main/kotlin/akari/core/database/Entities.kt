package akari.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "library_entries",
    indices = [
        Index(value = ["mediaType"]),
        Index(value = ["title", "mediaType"], unique = false),
        Index(value = ["sourceId", "sourceUrl"]),
    ],
)
data class LibraryEntryEntity(
    @PrimaryKey val id: String,
    val mediaType: String,
    val title: String,
    val author: String = "",
    val description: String = "",
    val coverUri: String? = null,
    val sourceId: String = "local",
    val sourceUrl: String? = null,
    val localSafUri: String? = null,
    val isFavorite: Boolean = true,
    val categoryName: String = "Default",
    val tagsCsv: String = "",
    val revision: Long = 1L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "chapters_episodes",
    foreignKeys = [
        ForeignKey(
            entity = LibraryEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["libraryEntryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["libraryEntryId"]),
        Index(value = ["isBookmarked"]),
        Index(value = ["isDownloadedOffline"]),
    ],
)
data class ChapterEpisodeEntity(
    @PrimaryKey val id: String,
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

@Entity(
    tableName = "reading_history",
    indices = [Index(value = ["libraryEntryId"]), Index(value = ["lastOpenedAt"])],
)
data class ReadingHistoryEntity(
    @PrimaryKey val id: String,
    val libraryEntryId: String,
    val chapterId: String,
    val mediaTitle: String,
    val chapterTitle: String,
    val mediaType: String,
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val readingDurationMs: Long = 0L,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sortOrder: Int = 0,
)

@Entity(tableName = "extensions_installed")
data class InstalledExtensionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val version: String,
    val ecosystem: String,
    val mediaTypesCsv: String,
    val baseUrl: String,
    val permissionsCsv: String,
    val scriptBody: String,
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

@Entity(tableName = "ecosystem_states")
data class EcosystemStateEntity(
    @PrimaryKey val ecosystemId: String,
    val isEnabled: Boolean = true,
    val customRepoUrl: String = "",
    val lastSyncAt: Long = 0L,
    val availableCount: Int = 0,
    val updateCount: Int = 0,
    val lastError: String? = null,
)

@Entity(tableName = "runtime_states")
data class RuntimeStateEntity(
    @PrimaryKey val runtimeId: String,
    val isInstalled: Boolean = false,
    val isInitialized: Boolean = false,
    val installedVersion: String = "1.0.0",
    val healthStatus: String = "NOT_INSTALLED",
    val lastCheckedAt: Long = 0L,
    val diagnosticsLog: String = "",
    val installState: String = "NOT_INSTALLED",
    val initState: String = "UNINITIALIZED",
    val healthState: String = "UNKNOWN",
    val isEnabled: Boolean = true,
    val lastVerifiedAt: Long = 0L,
    val lastError: String? = null,
)

@Entity(
    tableName = "cached_catalog_items",
    indices = [Index(value = ["ecosystemId"]), Index(value = ["extensionId"])],
)
data class CachedCatalogItemEntity(
    @PrimaryKey val id: String,
    val ecosystemId: String,
    val extensionId: String,
    val title: String,
    val author: String = "",
    val coverUrl: String? = null,
    val detailUrl: String,
    val summary: String = "",
    val mediaType: String,
    val language: String = "en",
    val tagsCsv: String = "",
    val cachedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ai_conversations")
data class AIConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val providerId: String,
    val modelId: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "ai_messages",
    foreignKeys = [
        ForeignKey(
            entity = AIConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["conversationId"])],
)
data class AIMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val role: String,
    val content: String,
    val providerUsed: String,
    val tokenEstimate: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "translation_glossary")
data class TranslationGlossaryEntity(
    @PrimaryKey val id: String,
    val sourceLang: String,
    val targetLang: String,
    val sourceText: String,
    val translatedText: String,
    val isEdited: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cloud_jobs")
data class CloudJobEntity(
    @PrimaryKey val id: String,
    val runtimeEndpoint: String,
    val jobType: String,
    val status: String,
    val logs: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "sync_checkpoints")
data class SyncCheckpointEntity(
    @PrimaryKey val providerId: String,
    val lastSyncedRevision: Long,
    val lastSyncedAt: Long,
    val accountEmail: String = "",
)

@Entity(
    tableName = "manga_reader_overrides",
    foreignKeys = [
        ForeignKey(
            entity = LibraryEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["entryId"], unique = true)],
)
data class MangaReaderOverrideEntity(
    @PrimaryKey val entryId: String,
    val overrideJson: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "source_manga_links",
    foreignKeys = [
        ForeignKey(
            entity = LibraryEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["canonicalLibraryEntryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["canonicalLibraryEntryId"]),
        Index(value = ["sourceId", "sourceUrl"]),
    ],
)
data class SourceMangaLinkEntity(
    @PrimaryKey val id: String,
    val canonicalLibraryEntryId: String,
    val sourceId: String,
    val ecosystemId: String,
    val sourceTitle: String,
    val sourceUrl: String,
    val coverUrl: String? = null,
    val language: String = "en",
    val isPrimary: Boolean = false,
    val lastSyncedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "manga_chapter_manifests",
    indices = [Index(value = ["libraryEntryId"]), Index(value = ["status"])],
)
data class MangaChapterManifestEntity(
    @PrimaryKey val chapterId: String,
    val libraryEntryId: String,
    val sourceId: String,
    val status: String,
    val expectedPageCount: Int,
    val extractedPageCount: Int,
    val decodedPageCount: Int,
    val failedPageCount: Int,
    val missingIndicesCsv: String = "",
    val duplicateUrlsRemoved: Int = 0,
    val duplicateSha256Detected: Int = 0,
    val usedWebViewFallback: Boolean = false,
    val statusMessage: String = "",
    val verifiedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "manga_page_specs",
    indices = [Index(value = ["chapterId", "pageIndex"], unique = true), Index(value = ["status"])],
)
data class MangaPageSpecEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val libraryEntryId: String,
    val pageIndex: Int,
    val imageUrl: String,
    val refererUrl: String? = null,
    val localCacheKey: String? = null,
    val sha256: String? = null,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val byteSize: Long = 0L,
    val status: String,
    val retryCount: Int = 0,
    val errorMessage: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "image_disk_cache_index",
    indices = [Index(value = ["chapterId"]), Index(value = ["lastAccessedAt"])],
)
data class ImageDiskCacheIndexEntity(
    @PrimaryKey val cacheKey: String,
    val imageUrl: String,
    val chapterId: String,
    val libraryEntryId: String,
    val filePath: String,
    val sha256: String,
    val widthPx: Int,
    val heightPx: Int,
    val byteSize: Long,
    val lastAccessedAt: Long,
    val createdAt: Long,
)

@Entity(
    tableName = "w2e_analysis_history",
    indices = [Index(value = ["domain"]), Index(value = ["createdAt"])],
)
data class W2EAnalysisHistoryEntity(
    @PrimaryKey val id: String,
    val targetUrl: String,
    val domain: String,
    val mediaType: String,
    val detectedLanguage: String = "en",
    val structureSummary: String = "",
    val requiresWebViewFallback: Boolean = false,
    val detectedApiEndpointsJson: String = "[]",
    val recommendedSelectorsJson: String = "{}",
    val confidenceScore: Float = 0f,
    val stagesSummary: String = "",
    val generatedExtensionId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "extension_versions",
    indices = [Index(value = ["extensionId", "createdAt"])],
)
data class ExtensionVersionEntity(
    @PrimaryKey val id: String,
    val extensionId: String,
    val version: String,
    val checksumSha256: String,
    val changelog: String = "",
    val manifestJson: String = "",
    val packageZipPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)


