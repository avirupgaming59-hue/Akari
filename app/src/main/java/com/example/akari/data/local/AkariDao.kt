package com.example.akari.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AkariDao {
    // Manga
    @Query("SELECT * FROM manga WHERE favorite = 1 ORDER BY title COLLATE NOCASE ASC")
    fun observeLibraryManga(): Flow<List<MangaEntity>>

    @Query("SELECT * FROM manga WHERE sourceId = :sourceId ORDER BY title COLLATE NOCASE ASC")
    fun observeMangaBySource(sourceId: String): Flow<List<MangaEntity>>

    @Query("SELECT * FROM manga WHERE id = :id")
    fun observeMangaById(id: Long): Flow<MangaEntity?>

    @Query("SELECT * FROM manga WHERE id = :id")
    suspend fun getMangaById(id: Long): MangaEntity?

    @Query("SELECT * FROM manga WHERE sourceId = :sourceId AND remoteUrl = :remoteUrl LIMIT 1")
    suspend fun getMangaBySourceAndUrl(sourceId: String, remoteUrl: String): MangaEntity?

    @Query("SELECT * FROM manga WHERE favorite = 1")
    suspend fun getLibraryMangaList(): List<MangaEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertManga(manga: MangaEntity): Long

    @Update
    suspend fun updateManga(manga: MangaEntity)

    @Query("UPDATE manga SET favorite = :favorite, addedAt = :addedAt WHERE id = :mangaId")
    suspend fun setFavorite(mangaId: Long, favorite: Boolean, addedAt: Long)

    @Query("UPDATE manga SET notes = :notes WHERE id = :mangaId")
    suspend fun updateNotes(mangaId: Long, notes: String)

    @Query("UPDATE manga SET readingModeOverride = :mode WHERE id = :mangaId")
    suspend fun updateReadingMode(mangaId: Long, mode: Int?)

    @Query("UPDATE manga SET sortDescending = :descending WHERE id = :mangaId")
    suspend fun updateChapterSort(mangaId: Long, descending: Boolean)

    // Chapters
    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId ORDER BY chapterNumber DESC")
    fun observeChaptersForManga(mangaId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    suspend fun getChapterById(chapterId: Long): ChapterEntity?

    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId ORDER BY chapterNumber ASC")
    suspend fun getChaptersForMangaAsc(mangaId: Long): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId AND remoteUrl = :remoteUrl LIMIT 1")
    suspend fun getChapterByMangaAndUrl(mangaId: Long, remoteUrl: String): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Query("UPDATE chapters SET read = :read WHERE id IN (:ids)")
    suspend fun setChaptersRead(ids: List<Long>, read: Boolean)

    @Query("UPDATE chapters SET bookmark = :bookmark WHERE id IN (:ids)")
    suspend fun setChaptersBookmarked(ids: List<Long>, bookmark: Boolean)

    @Query("UPDATE chapters SET lastPageRead = :page, read = :read, totalPages = CASE WHEN :totalPages > 0 THEN :totalPages ELSE totalPages END WHERE id = :chapterId")
    suspend fun updateChapterProgress(chapterId: Long, page: Int, read: Boolean, totalPages: Int)

    @Query("UPDATE chapters SET downloadStatus = :status, localPagesCount = :pagesCount WHERE id = :chapterId")
    suspend fun updateChapterDownload(chapterId: Long, status: Int, pagesCount: Int)

    @Query("UPDATE chapters SET downloadStatus = :status, localPagesCount = 0 WHERE id IN (:ids)")
    suspend fun resetChapterDownloads(ids: List<Long>, status: Int)

    // Updates feed (chapters from favorite manga ordered by uploadedAt DESC)
    @Query(
        """
        SELECT c.* FROM chapters c
        INNER JOIN manga m ON c.mangaId = m.id
        WHERE m.favorite = 1
        ORDER BY c.uploadedAt DESC, c.chapterNumber DESC
        LIMIT 120
        """,
    )
    fun observeRecentUpdates(): Flow<List<ChapterEntity>>

    // Categories
    @Query("SELECT * FROM categories ORDER BY orderIndex ASC, id ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY orderIndex ASC, id ASC")
    suspend fun getCategoriesList(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteCategory(categoryId: Long)

    @Query("SELECT * FROM manga_categories")
    fun observeMangaCategories(): Flow<List<MangaCategoryCrossRef>>

    @Query("SELECT categoryId FROM manga_categories WHERE mangaId = :mangaId")
    suspend fun getCategoryIdsForManga(mangaId: Long): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMangaCategoryCrossRef(ref: MangaCategoryCrossRef)

    @Query("DELETE FROM manga_categories WHERE mangaId = :mangaId")
    suspend fun clearMangaCategories(mangaId: Long)

    // History
    @Query("SELECT * FROM history ORDER BY readAt DESC")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history WHERE mangaId = :mangaId LIMIT 1")
    suspend fun getHistoryForManga(mangaId: Long): HistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entry: HistoryEntity)

    @Query("DELETE FROM history WHERE id = :historyId")
    suspend fun deleteHistoryEntry(historyId: Long)

    @Query("DELETE FROM history")
    suspend fun clearAllHistory()

    // Tracking
    @Query("SELECT * FROM tracks WHERE mangaId = :mangaId ORDER BY trackerId ASC")
    fun observeTracksForManga(mangaId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks")
    fun observeAllTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks")
    suspend fun getAllTracksList(): List<TrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrack(track: TrackEntity): Long

    @Query("DELETE FROM tracks WHERE mangaId = :mangaId AND trackerId = :trackerId")
    suspend fun deleteTrack(mangaId: Long, trackerId: Long)

    // Downloads
    @Query("SELECT * FROM downloads ORDER BY addedAt ASC")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(download: DownloadEntity): Long

    @Query("UPDATE downloads SET progress = :progress, status = :status WHERE chapterId = :chapterId")
    suspend fun updateDownloadProgress(chapterId: Long, progress: Int, status: Int)

    @Query("DELETE FROM downloads WHERE chapterId = :chapterId")
    suspend fun deleteDownloadByChapter(chapterId: Long)

    @Query("DELETE FROM downloads")
    suspend fun clearDownloads()
}
