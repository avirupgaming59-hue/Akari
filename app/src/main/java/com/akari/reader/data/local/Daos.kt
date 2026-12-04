package com.akari.reader.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.akari.reader.data.model.DownloadStatus
import com.akari.reader.data.model.ReadingMode
import kotlinx.coroutines.flow.Flow

data class MangaWithDetails(
    @Embedded val manga: MangaEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "mangaId",
    )
    val chapters: List<ChapterEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "mangaId",
    )
    val categoryRefs: List<MangaCategoryCrossRef>,
)

data class HistoryWithManga(
    @Embedded val history: HistoryEntity,
    @Relation(
        parentColumn = "mangaId",
        entityColumn = "id",
    )
    val manga: MangaEntity,
    @Relation(
        parentColumn = "chapterId",
        entityColumn = "id",
    )
    val chapter: ChapterEntity,
)

data class UpdateItem(
    @Embedded val chapter: ChapterEntity,
    @Relation(
        parentColumn = "mangaId",
        entityColumn = "id",
    )
    val manga: MangaEntity,
)

@Dao
interface MangaDao {
    @Transaction
    @Query("SELECT * FROM mangas WHERE inLibrary = 1 ORDER BY title COLLATE NOCASE ASC")
    fun observeLibraryWithDetails(): Flow<List<MangaWithDetails>>

    @Transaction
    @Query("SELECT * FROM mangas ORDER BY sourceId ASC, title COLLATE NOCASE ASC")
    fun observeAllMangasWithDetails(): Flow<List<MangaWithDetails>>

    @Transaction
    @Query("SELECT * FROM mangas WHERE id = :mangaId")
    fun observeMangaWithDetails(mangaId: Long): Flow<MangaWithDetails?>

    @Query("SELECT * FROM mangas WHERE id = :mangaId")
    suspend fun getById(mangaId: Long): MangaEntity?

    @Query("SELECT * FROM mangas WHERE sourceId = :sourceId ORDER BY title COLLATE NOCASE ASC")
    fun observeBySource(sourceId: Long): Flow<List<MangaEntity>>

    @Query("SELECT * FROM mangas")
    suspend fun getAll(): List<MangaEntity>

    @Query("SELECT COUNT(*) FROM mangas")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(manga: MangaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mangas: List<MangaEntity>): List<Long>

    @Update
    suspend fun update(manga: MangaEntity)

    @Query("UPDATE mangas SET inLibrary = :inLibrary, favoriteAt = :favoriteAt WHERE id = :mangaId")
    suspend fun setFavorite(mangaId: Long, inLibrary: Boolean, favoriteAt: Long?)

    @Query("UPDATE mangas SET notes = :notes WHERE id = :mangaId")
    suspend fun updateNotes(mangaId: Long, notes: String)

    @Query("UPDATE mangas SET readingMode = :mode WHERE id = :mangaId")
    suspend fun updateReadingMode(mangaId: Long, mode: ReadingMode)

    @Query("DELETE FROM mangas WHERE id = :mangaId")
    suspend fun deleteById(mangaId: Long)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId ORDER BY chapterNumber DESC")
    fun observeForManga(mangaId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    suspend fun getById(chapterId: Long): ChapterEntity?

    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId ORDER BY chapterNumber ASC")
    suspend fun getForMangaAscending(mangaId: Long): List<ChapterEntity>

    @Transaction
    @Query(
        """
        SELECT c.* FROM chapters c
        INNER JOIN mangas m ON c.mangaId = m.id
        WHERE m.inLibrary = 1
        ORDER BY c.dateUpload DESC
        LIMIT 80
        """,
    )
    fun observeRecentLibraryUpdates(): Flow<List<UpdateItem>>

    @Query("SELECT * FROM chapters")
    suspend fun getAll(): List<ChapterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chapter: ChapterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chapters: List<ChapterEntity>)

    @Query("UPDATE chapters SET read = :read WHERE id IN (:ids)")
    suspend fun setRead(ids: List<Long>, read: Boolean)

    @Query("UPDATE chapters SET bookmark = :bookmarked WHERE id IN (:ids)")
    suspend fun setBookmarked(ids: List<Long>, bookmarked: Boolean)

    @Query("UPDATE chapters SET lastPageRead = :page, read = :read WHERE id = :chapterId")
    suspend fun updateProgress(chapterId: Long, page: Int, read: Boolean)

    @Query("UPDATE chapters SET downloaded = :downloaded WHERE id IN (:ids)")
    suspend fun setDownloaded(ids: List<Long>, downloaded: Boolean)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT categoryId FROM manga_categories WHERE mangaId = :mangaId")
    suspend fun getCategoryIdsForManga(mangaId: Long): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteById(categoryId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(ref: MangaCategoryCrossRef)

    @Query("DELETE FROM manga_categories WHERE mangaId = :mangaId")
    suspend fun clearMangaCategories(mangaId: Long)

    @Query("DELETE FROM manga_categories WHERE mangaId IN (:mangaIds)")
    suspend fun clearMangasCategories(mangaIds: List<Long>)
}

@Dao
interface HistoryDao {
    @Transaction
    @Query("SELECT * FROM history ORDER BY readAt DESC")
    fun observeHistory(): Flow<List<HistoryWithManga>>

    @Query("SELECT * FROM history")
    suspend fun getAll(): List<HistoryEntity>

    @Query("SELECT * FROM history WHERE chapterId = :chapterId LIMIT 1")
    suspend fun getByChapterId(chapterId: Long): HistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(history: HistoryEntity)

    @Query("DELETE FROM history WHERE id = :historyId")
    suspend fun deleteById(historyId: Long)

    @Query("DELETE FROM history")
    suspend fun clearAll()
}

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks WHERE mangaId = :mangaId")
    fun observeForManga(mangaId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks")
    fun observeAll(): Flow<List<TrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(track: TrackEntity)

    @Query("DELETE FROM tracks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY createdAt ASC")
    fun observeQueue(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status != 'COMPLETED'")
    suspend fun getPending(): List<DownloadEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: DownloadEntity): Long

    @Query("UPDATE downloads SET status = :status, progress = :progress WHERE id = :id")
    suspend fun updateProgress(id: Long, status: DownloadStatus, progress: Int)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM downloads")
    suspend fun clearAll()
}

@Dao
interface GlossaryDao {
    @Query("SELECT * FROM glossary ORDER BY seriesTitle ASC, sourceTerm ASC")
    fun observeAll(): Flow<List<GlossaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: GlossaryEntity): Long

    @Query("DELETE FROM glossary WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface InstalledExtensionDao {
    @Query("SELECT * FROM installed_extensions ORDER BY ecosystemStableId ASC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<InstalledExtensionEntity>>

    @Query("SELECT * FROM installed_extensions")
    suspend fun getAll(): List<InstalledExtensionEntity>

    @Query("SELECT * FROM installed_extensions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): InstalledExtensionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: InstalledExtensionEntity)

    @Query("UPDATE installed_extensions SET enabled = :enabled, updatedAtEpochMillis = :updatedAt WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean, updatedAt: Long)

    @Query("DELETE FROM installed_extensions WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface EcosystemVerificationDao {
    @Query("SELECT * FROM ecosystem_verifications")
    fun observeAll(): Flow<List<EcosystemVerificationEntity>>

    @Query("SELECT * FROM ecosystem_verifications")
    suspend fun getAll(): List<EcosystemVerificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: EcosystemVerificationEntity)

    @Query("DELETE FROM ecosystem_verifications WHERE ecosystemStableId = :stableId")
    suspend fun deleteByEcosystem(stableId: String)
}
