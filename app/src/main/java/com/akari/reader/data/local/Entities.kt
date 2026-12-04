package com.akari.reader.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.akari.reader.data.model.ContentFormat
import com.akari.reader.data.model.DownloadStatus
import com.akari.reader.data.model.MangaStatus
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.TrackReadingStatus
import com.akari.reader.data.model.TrackerService

@Entity(tableName = "mangas")
data class MangaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId: Long,
    val sourceName: String,
    val url: String,
    val title: String,
    val author: String = "",
    val artist: String = "",
    val description: String = "",
    val genresCsv: String = "",
    val status: MangaStatus = MangaStatus.ONGOING,
    val coverKey: String = "cyber", // maps to bundled drawable or local file URI
    val customCoverUri: String? = null,
    val inLibrary: Boolean = false,
    val favoriteAt: Long? = null,
    val readingMode: ReadingMode = ReadingMode.DEFAULT,
    val contentFormat: ContentFormat = ContentFormat.MANGA,
    val notes: String = "",
    val lastUpdate: Long = System.currentTimeMillis(),
) {
    val genres: List<String>
        get() = genresCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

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
    indices = [Index("mangaId")],
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mangaId: Long,
    val url: String,
    val name: String,
    val chapterNumber: Float,
    val scanlator: String = "",
    val read: Boolean = false,
    val bookmark: Boolean = false,
    val lastPageRead: Int = 0,
    val totalPages: Int = 6,
    val dateUpload: Long = System.currentTimeMillis(),
    val downloaded: Boolean = false,
    val localArchivePath: String? = null,
    val textContent: String? = null, // For Light Novel / Text reader
    val artworkStyle: String = "ink",
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sortOrder: Int = 0,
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
    indices = [Index("mangaId"), Index(value = ["chapterId"], unique = true)],
)
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mangaId: Long,
    val chapterId: Long,
    val readAt: Long = System.currentTimeMillis(),
    val readDurationMs: Long = 0L,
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
    indices = [Index("mangaId")],
)
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mangaId: Long,
    val tracker: TrackerService,
    val remoteTitle: String,
    val status: TrackReadingStatus = TrackReadingStatus.READING,
    val lastChapterRead: Float = 0f,
    val totalChapters: Int = 0,
    val score: Float = 0f,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mangaId: Long,
    val chapterId: Long,
    val mangaTitle: String,
    val chapterName: String,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val progress: Int = 0,
    val totalPages: Int = 6,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "glossary")
data class GlossaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceTerm: String,
    val targetTerm: String,
    val note: String = "",
    val seriesTitle: String = "Global",
)

@Entity(
    tableName = "installed_extensions",
    indices = [Index("ecosystemStableId"), Index("repositoryId")],
)
data class InstalledExtensionEntity(
    @PrimaryKey val id: String,
    val ecosystemStableId: String,
    val repositoryId: String,
    val name: String,
    val version: String,
    val language: String,
    val contentTypesCsv: String,
    val capabilitiesCsv: String,
    val permissionsCsv: String,
    val compatibilityLevel: String,
    val enabled: Boolean = true,
    val installedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val sha256Digest: String,
    val latestAvailableVersion: String? = null,
    val lastError: String? = null,
)

@Entity(tableName = "ecosystem_verifications")
data class EcosystemVerificationEntity(
    @PrimaryKey val ecosystemStableId: String,
    val stageName: String,
    val lastVerificationTime: Long,
    val verificationType: String,
    val passedChecksJson: String,
    val failedChecksJson: String,
    val skippedChecksJson: String,
    val requiredConfigurationJson: String,
    val lastError: String? = null,
    val recoveryGuidance: String? = null,
    val lastLatencyMs: Long? = null,
    val evidenceSummary: String,
    val adapterVersion: String,
    val protocolVersion: String,
)
