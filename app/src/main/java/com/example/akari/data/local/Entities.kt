package com.example.akari.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.akari.data.model.Category
import com.example.akari.data.model.Chapter
import com.example.akari.data.model.DownloadStatus
import com.example.akari.data.model.Manga
import com.example.akari.data.model.TrackEntry
import kotlinx.serialization.json.Json

class AkariTypeConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = runCatching {
        json.decodeFromString<List<String>>(value)
    }.getOrDefault(emptyList())
}

@Entity(
    tableName = "manga",
    indices = [Index(value = ["sourceId", "remoteUrl"], unique = true)],
)
data class MangaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceId: String,
    val sourceName: String,
    val remoteUrl: String,
    val title: String,
    val author: String = "",
    val artist: String = "",
    val description: String = "",
    val genres: List<String> = emptyList(),
    val status: Int = 0,
    val thumbnailUrl: String = "",
    val localCoverKey: String? = null,
    val favorite: Boolean = false,
    val addedAt: Long = 0L,
    val lastUpdatedAt: Long = 0L,
    val readingModeOverride: Int? = null,
    val sortDescending: Boolean = true,
    val notes: String = "",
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
    indices = [
        Index(value = ["mangaId"]),
        Index(value = ["mangaId", "remoteUrl"], unique = true),
    ],
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val orderIndex: Int = 0,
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
    indices = [Index(value = ["categoryId"])],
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
    indices = [
        Index(value = ["mangaId"], unique = true),
        Index(value = ["chapterId"]),
    ],
)
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mangaId: Long,
    val chapterId: Long,
    val readAt: Long,
    val pageReached: Int,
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
    indices = [Index(value = ["mangaId", "trackerId"], unique = true)],
)
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mangaId: Long,
    val trackerId: Long,
    val title: String,
    val lastChapterRead: Float,
    val totalChapters: Int,
    val status: Int,
    val score: Float,
    val updatedAt: Long,
)

@Entity(
    tableName = "downloads",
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
    indices = [
        Index(value = ["mangaId"]),
        Index(value = ["chapterId"], unique = true),
    ],
)
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mangaId: Long,
    val chapterId: Long,
    val progress: Int = 0,
    val status: Int = DownloadStatus.QUEUED.code,
    val addedAt: Long = System.currentTimeMillis(),
)

fun MangaEntity.toDomain(): Manga = Manga(
    id = id,
    sourceId = sourceId,
    sourceName = sourceName,
    remoteUrl = remoteUrl,
    title = title,
    author = author,
    artist = artist,
    description = description,
    genres = genres,
    status = status,
    thumbnailUrl = thumbnailUrl,
    localCoverKey = localCoverKey,
    favorite = favorite,
    addedAt = addedAt,
    lastUpdatedAt = lastUpdatedAt,
    readingModeOverride = readingModeOverride,
    sortDescending = sortDescending,
    notes = notes,
)

fun Manga.toEntity(): MangaEntity = MangaEntity(
    id = id,
    sourceId = sourceId,
    sourceName = sourceName,
    remoteUrl = remoteUrl,
    title = title,
    author = author,
    artist = artist,
    description = description,
    genres = genres,
    status = status,
    thumbnailUrl = thumbnailUrl,
    localCoverKey = localCoverKey,
    favorite = favorite,
    addedAt = addedAt,
    lastUpdatedAt = lastUpdatedAt,
    readingModeOverride = readingModeOverride,
    sortDescending = sortDescending,
    notes = notes,
)

fun ChapterEntity.toDomain(): Chapter = Chapter(
    id = id,
    mangaId = mangaId,
    remoteUrl = remoteUrl,
    name = name,
    chapterNumber = chapterNumber,
    scanlator = scanlator,
    uploadedAt = uploadedAt,
    read = read,
    bookmark = bookmark,
    lastPageRead = lastPageRead,
    totalPages = totalPages,
    downloadStatus = downloadStatus,
    localPagesCount = localPagesCount,
)

fun Chapter.toEntity(): ChapterEntity = ChapterEntity(
    id = id,
    mangaId = mangaId,
    remoteUrl = remoteUrl,
    name = name,
    chapterNumber = chapterNumber,
    scanlator = scanlator,
    uploadedAt = uploadedAt,
    read = read,
    bookmark = bookmark,
    lastPageRead = lastPageRead,
    totalPages = totalPages,
    downloadStatus = downloadStatus,
    localPagesCount = localPagesCount,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    orderIndex = orderIndex,
)

fun TrackEntity.toDomain(): TrackEntry = TrackEntry(
    id = id,
    mangaId = mangaId,
    trackerId = trackerId,
    title = title,
    lastChapterRead = lastChapterRead,
    totalChapters = totalChapters,
    status = status,
    score = score,
    updatedAt = updatedAt,
)
