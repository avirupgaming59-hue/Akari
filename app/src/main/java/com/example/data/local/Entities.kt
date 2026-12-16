package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "manga",
    indices = [Index(value = ["sourceId", "remoteId"], unique = true)],
)
data class MangaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceId: String,
    val sourceName: String,
    val remoteId: String,
    val url: String,
    val title: String,
    val author: String,
    val artist: String,
    val description: String,
    val genresJson: String,
    val status: String,
    val coverUrl: String,
    val localCoverKey: String?,
    val inLibrary: Boolean,
    val favoriteAt: Long?,
    val lastUpdatedAt: Long,
    val nextExpectedUpdateAt: Long?,
    val notes: String,
    val readingModeOverride: String?,
    val mediaType: String = "MANGA",
    val novelFormat: String = "NONE",
    val localContentUri: String? = null,
    val streamUrl: String? = null,
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = MangaEntity::class,
            parentColumns = ["id"],
            childColumns = ["mangaId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("mangaId"), Index(value = ["mangaId", "remoteId"], unique = true)],
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mangaId: Long,
    val remoteId: String,
    val url: String,
    val name: String,
    val chapterNumber: Double,
    val scanlator: String,
    val uploadedAt: Long,
    val fetchedAt: Long,
    val read: Boolean,
    val bookmark: Boolean,
    val lastPageRead: Int,
    val totalPages: Int,
    val downloaded: Boolean,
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

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val orderIndex: Int,
)

@Entity(
    tableName = "manga_categories",
    primaryKeys = ["mangaId", "categoryId"],
    foreignKeys = [
        ForeignKey(
            entity = MangaEntity::class,
            parentColumns = ["id"],
            childColumns = ["mangaId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("categoryId")],
)
data class MangaCategoryCrossRef(
    val mangaId: Long,
    val categoryId: Long,
)

@Entity(
    tableName = "history",
    foreignKeys = [
        ForeignKey(
            entity = MangaEntity::class,
            parentColumns = ["id"],
            childColumns = ["mangaId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["mangaId"], unique = true), Index("chapterId")],
)
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mangaId: Long,
    val chapterId: Long,
    val readAt: Long,
    val readDurationMs: Long,
)

@Entity(
    tableName = "tracks",
    foreignKeys = [
        ForeignKey(
            entity = MangaEntity::class,
            parentColumns = ["id"],
            childColumns = ["mangaId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["mangaId", "trackerName"], unique = true)],
)
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mangaId: Long,
    val trackerName: String,
    val status: String,
    val lastChapterRead: Double,
    val totalChapters: Int,
    val score: Int,
    val updatedAt: Long,
)

@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = MangaEntity::class,
            parentColumns = ["id"],
            childColumns = ["mangaId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("mangaId"), Index("chapterId")],
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mangaId: Long,
    val chapterId: Long,
    val pageIndex: Int,
    val note: String,
    val createdAt: Long,
)

@Entity(tableName = "download_records")
data class DownloadRecordEntity(
    @PrimaryKey val id: String,
    val mangaId: Long,
    val mangaTitle: String,
    val chapterId: Long,
    val chapterName: String,
    val mediaType: String,
    val status: String,
    val priority: String,
    val progress: Float,
    val pagesDownloaded: Int,
    val totalPages: Int,
    val localPath: String?,
    val checksumSha256: String?,
    val errorMessage: String?,
    val updatedAt: Long,
)

@Entity(tableName = "installed_extensions")
data class InstalledExtensionEntity(
    @PrimaryKey val id: String,
    val manifestJson: String,
    val installed: Boolean,
    val enabled: Boolean,
    val trusted: Boolean,
    val permissionsApproved: Boolean,
    val autoUpdate: Boolean,
    val installedVersion: String,
    val latestVersion: String,
    val crashCount: Int,
    val lastError: String?,
    val circuitOpen: Boolean,
    val cookiesJson: String,
    val customHeadersJson: String,
    val customBaseUrl: String?,
    val updatedAt: Long,
)

@Entity(
    tableName = "translation_cache",
    indices = [Index(value = ["sourceHash", "targetLang"], unique = true)],
)
data class TranslationCacheEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceHash: String,
    val targetLang: String,
    val sourceText: String,
    val translatedText: String,
    val engine: String,
    val createdAt: Long,
)

@Entity(tableName = "backup_history")
data class BackupHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val version: Int,
    val mode: String,
    val destination: String,
    val itemCount: Int,
    val checksumSha256: String,
    val encrypted: Boolean,
    val sizeBytes: Long,
    val createdAt: Long,
)

@Entity(tableName = "universal_repositories")
data class UniversalRepositoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val indexUrl: String,
    val ecosystemsJson: String,
    val contentTypesJson: String,
    val websiteUrl: String?,
    val signingKeyFingerprint: String?,
    val extensionCatalogueUrl: String?,
    val mihonStoreIndexUrl: String?,
    val trust: String,
    val enabled: Boolean,
    val lastSyncedAt: Long?,
    val extensionsJson: String,
    val connectedMihonStore: Boolean,
)

@Entity(tableName = "extension_stores")
data class ExtensionStoreEntity(
    @PrimaryKey val url: String,
    val name: String,
    val signingKeyFingerprint: String?,
    val addedAt: Long,
)
