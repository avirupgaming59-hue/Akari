package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AkariDao {
    @Query("SELECT * FROM manga ORDER BY title ASC")
    fun observeAllManga(): Flow<List<MangaEntity>>

    @Query("SELECT * FROM manga WHERE inLibrary = 1 ORDER BY title ASC")
    fun observeLibraryManga(): Flow<List<MangaEntity>>

    @Query("SELECT * FROM manga WHERE id = :id")
    fun observeMangaById(id: Long): Flow<MangaEntity?>

    @Query("SELECT * FROM manga WHERE id = :id")
    suspend fun getMangaById(id: Long): MangaEntity?

    @Query("SELECT * FROM manga WHERE sourceId = :sourceId AND remoteId = :remoteId LIMIT 1")
    suspend fun getMangaByRemoteKey(sourceId: String, remoteId: String): MangaEntity?

    @Query("SELECT * FROM manga WHERE inLibrary = 1")
    suspend fun getLibraryMangaOnce(): List<MangaEntity>

    @Query("SELECT * FROM manga WHERE LOWER(TRIM(title)) = LOWER(TRIM(:title))")
    suspend fun findMangaByNormalizedTitle(title: String): List<MangaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertManga(manga: MangaEntity): Long

    @Update
    suspend fun updateManga(manga: MangaEntity)

    @Query("SELECT * FROM chapters ORDER BY chapterNumber DESC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId ORDER BY chapterNumber DESC")
    fun observeChaptersForManga(mangaId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId ORDER BY chapterNumber ASC")
    suspend fun getChaptersForMangaOnce(mangaId: Long): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    suspend fun getChapterById(chapterId: Long): ChapterEntity?

    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId AND remoteId = :remoteId LIMIT 1")
    suspend fun getChapterByRemoteKey(mangaId: Long, remoteId: String): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Query("UPDATE chapters SET read = :read, lastPageRead = CASE WHEN :read = 1 THEN totalPages ELSE 0 END WHERE id IN (:ids)")
    suspend fun markChaptersRead(ids: List<Long>, read: Boolean)

    @Query("UPDATE chapters SET bookmark = :bookmarked WHERE id IN (:ids)")
    suspend fun bookmarkChapters(ids: List<Long>, bookmarked: Boolean)

    @Query("UPDATE chapters SET downloaded = :downloaded, fileChecksum = :checksum WHERE id = :id")
    suspend fun updateChapterDownloadState(id: Long, downloaded: Boolean, checksum: String?)

    @Query("UPDATE chapters SET downloaded = :downloaded WHERE id IN (:ids)")
    suspend fun setChaptersDownloaded(ids: List<Long>, downloaded: Boolean)

    @Query("UPDATE chapters SET positionMs = :positionMs, durationMs = :durationMs, read = :read WHERE id = :chapterId")
    suspend fun updateChapterPlaybackPosition(chapterId: Long, positionMs: Long, durationMs: Long, read: Boolean)

    @Query("SELECT * FROM categories ORDER BY orderIndex ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY orderIndex ASC")
    suspend fun getCategoriesOnce(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteCategory(categoryId: Long)

    @Query("SELECT * FROM manga_categories")
    fun observeMangaCategoryCrossRefs(): Flow<List<MangaCategoryCrossRef>>

    @Query("SELECT categoryId FROM manga_categories WHERE mangaId = :mangaId")
    suspend fun getCategoryIdsForManga(mangaId: Long): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMangaCategoryRefs(refs: List<MangaCategoryCrossRef>)

    @Query("DELETE FROM manga_categories WHERE mangaId = :mangaId")
    suspend fun clearCategoriesForManga(mangaId: Long)

    @Transaction
    suspend fun setMangaCategories(mangaId: Long, categoryIds: List<Long>) {
        clearCategoriesForManga(mangaId)
        if (categoryIds.isNotEmpty()) {
            insertMangaCategoryRefs(categoryIds.map { MangaCategoryCrossRef(mangaId, it) })
        }
    }

    @Query("SELECT * FROM history ORDER BY readAt DESC")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history WHERE mangaId = :mangaId LIMIT 1")
    suspend fun getHistoryForManga(mangaId: Long): HistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entry: HistoryEntity)

    @Query("DELETE FROM history WHERE mangaId = :mangaId")
    suspend fun deleteHistoryForManga(mangaId: Long)

    @Query("DELETE FROM history")
    suspend fun clearAllHistory()

    @Query("SELECT * FROM tracks WHERE mangaId = :mangaId ORDER BY updatedAt DESC")
    fun observeTracksForManga(mangaId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks")
    suspend fun getAllTracksOnce(): List<TrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrack(track: TrackEntity)

    @Query("DELETE FROM tracks WHERE id = :trackId")
    suspend fun deleteTrack(trackId: Long)

    // Bookmarks
    @Query("SELECT * FROM bookmarks WHERE mangaId = :mangaId ORDER BY createdAt DESC")
    fun observeBookmarksForManga(mangaId: Long): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Long)

    // Persistent Download Records
    @Query("SELECT * FROM download_records ORDER BY updatedAt DESC")
    fun observeDownloadRecords(): Flow<List<DownloadRecordEntity>>

    @Query("SELECT * FROM download_records WHERE id = :id LIMIT 1")
    suspend fun getDownloadRecord(id: String): DownloadRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadRecord(record: DownloadRecordEntity)

    @Query("DELETE FROM download_records WHERE id = :id")
    suspend fun deleteDownloadRecord(id: String)

    @Query("DELETE FROM download_records WHERE status = 'COMPLETED'")
    suspend fun clearCompletedDownloadRecords()

    // Installed Extensions
    @Query("SELECT * FROM installed_extensions ORDER BY updatedAt DESC")
    fun observeInstalledExtensions(): Flow<List<InstalledExtensionEntity>>

    @Query("SELECT * FROM installed_extensions")
    suspend fun getInstalledExtensionsOnce(): List<InstalledExtensionEntity>

    @Query("SELECT * FROM installed_extensions WHERE id = :id LIMIT 1")
    suspend fun getInstalledExtension(id: String): InstalledExtensionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInstalledExtension(entity: InstalledExtensionEntity)

    @Query("DELETE FROM installed_extensions WHERE id = :id")
    suspend fun deleteInstalledExtension(id: String)

    // Translation Cache
    @Query("SELECT * FROM translation_cache WHERE sourceHash = :hash AND targetLang = :lang LIMIT 1")
    suspend fun getTranslationCache(hash: String, lang: String): TranslationCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTranslationCache(entry: TranslationCacheEntity)

    @Query("DELETE FROM translation_cache")
    suspend fun clearTranslationCache()

    // Backup History
    @Query("SELECT * FROM backup_history ORDER BY createdAt DESC")
    fun observeBackupHistory(): Flow<List<BackupHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackupHistory(entry: BackupHistoryEntity): Long

    // Universal Repositories & Stores
    @Query("SELECT * FROM universal_repositories ORDER BY name ASC")
    fun observeUniversalRepositories(): Flow<List<UniversalRepositoryEntity>>

    @Query("SELECT * FROM universal_repositories WHERE id = :id LIMIT 1")
    suspend fun getUniversalRepositoryById(id: String): UniversalRepositoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUniversalRepository(entity: UniversalRepositoryEntity)

    @Query("DELETE FROM universal_repositories WHERE id = :id")
    suspend fun deleteUniversalRepository(id: String)

    @Query("SELECT * FROM extension_stores ORDER BY addedAt DESC")
    fun observeExtensionStores(): Flow<List<ExtensionStoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExtensionStore(store: ExtensionStoreEntity)

    @Query("DELETE FROM extension_stores WHERE url = :url")
    suspend fun deleteExtensionStore(url: String)
}
