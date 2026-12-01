package com.akari.reader.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AkariDao {
    // Library & Media
    @Query("SELECT * FROM media_items WHERE inLibrary = 1 ORDER BY lastReadAt DESC, addedAt DESC")
    fun observeLibraryItems(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE id = :id LIMIT 1")
    fun observeMediaById(id: String): Flow<MediaItemEntity?>

    @Query("SELECT * FROM media_items WHERE id = :id LIMIT 1")
    suspend fun getMediaById(id: String): MediaItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMedia(item: MediaItemEntity)

    @Query("UPDATE media_items SET inLibrary = :inLibrary, addedAt = :timestamp WHERE id = :id")
    suspend fun setInLibrary(id: String, inLibrary: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE media_items SET lastReadAt = :timestamp, unreadCount = :unreadCount WHERE id = :id")
    suspend fun updateReadProgress(id: String, timestamp: Long, unreadCount: Int)

    @Query("UPDATE media_items SET readingStatus = :status WHERE id = :id")
    suspend fun updateReadingStatus(id: String, status: String)

    @Query("UPDATE media_items SET isFavorite = :favorite WHERE id = :id")
    suspend fun updateFavorite(id: String, favorite: Boolean)

    @Query("UPDATE media_items SET category = :category, categoriesCsv = :categoriesCsv WHERE id = :id")
    suspend fun updateMediaCategories(id: String, category: String, categoriesCsv: String)

    // Library Categories
    @Query("SELECT * FROM library_categories ORDER BY sortOrder ASC, createdAt ASC")
    fun observeCategories(): Flow<List<LibraryCategoryEntity>>

    @Query("SELECT * FROM library_categories ORDER BY sortOrder ASC")
    suspend fun getAllCategories(): List<LibraryCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: LibraryCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<LibraryCategoryEntity>)

    @Query("DELETE FROM library_categories WHERE name = :name AND name != 'Default'")
    suspend fun deleteCategory(name: String)

    // Chapters & Episodes
    @Query("SELECT * FROM chapters WHERE mediaId = :mediaId ORDER BY chapterNumber ASC")
    fun observeChaptersForMedia(mediaId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE mediaId = :mediaId ORDER BY chapterNumber ASC")
    suspend fun getChaptersForMedia(mediaId: String): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapterById(chapterId: String): ChapterEntity?

    @Query(
        """
        SELECT c.* FROM chapters c
        INNER JOIN media_items m ON c.mediaId = m.id
        WHERE m.inLibrary = 1
        ORDER BY c.updatedAt DESC
        LIMIT 60
        """,
    )
    fun observeLibraryUpdates(): Flow<List<ChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapters(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapter(chapter: ChapterEntity)

    @Query("UPDATE chapters SET isRead = :isRead, lastPosition = :lastPosition WHERE id = :chapterId")
    suspend fun markChapterProgress(chapterId: String, isRead: Boolean, lastPosition: Long)

    @Query("UPDATE chapters SET isRead = :isRead WHERE id IN (:chapterIds)")
    suspend fun markChaptersRead(chapterIds: List<String>, isRead: Boolean)

    @Query("UPDATE chapters SET lastPosition = :lastPosition WHERE id = :chapterId")
    suspend fun saveChapterPosition(chapterId: String, lastPosition: Long)

    @Query("UPDATE chapters SET isDownloaded = :downloaded, localFilePath = :localFilePath WHERE id = :chapterId")
    suspend fun setChapterDownloaded(chapterId: String, downloaded: Boolean, localFilePath: String = "")

    // Per-title Reader Overrides
    @Query("SELECT * FROM title_reader_overrides WHERE mediaId = :mediaId LIMIT 1")
    fun observeTitleOverride(mediaId: String): Flow<TitleReaderOverrideEntity?>

    @Query("SELECT * FROM title_reader_overrides WHERE mediaId = :mediaId LIMIT 1")
    suspend fun getTitleOverride(mediaId: String): TitleReaderOverrideEntity?

    @Query("SELECT * FROM title_reader_overrides")
    suspend fun getAllTitleOverrides(): List<TitleReaderOverrideEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTitleOverride(override: TitleReaderOverrideEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTitleOverrides(overrides: List<TitleReaderOverrideEntity>)

    @Query("DELETE FROM title_reader_overrides WHERE mediaId = :mediaId")
    suspend fun deleteTitleOverride(mediaId: String)

    // Bookmarks
    @Query("SELECT * FROM bookmarks WHERE mediaId = :mediaId ORDER BY createdAt DESC")
    fun observeBookmarksForMedia(mediaId: String): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    // History
    @Query("SELECT * FROM history_entries ORDER BY accessedAt DESC")
    fun observeHistory(): Flow<List<HistoryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entry: HistoryEntryEntity)

    @Query("DELETE FROM history_entries WHERE mediaId = :mediaId")
    suspend fun deleteHistoryEntry(mediaId: String)

    @Query("DELETE FROM history_entries")
    suspend fun clearHistory()

    // Downloads
    @Query("SELECT * FROM download_tasks ORDER BY priority DESC, createdAt DESC")
    fun observeDownloads(): Flow<List<DownloadTaskEntity>>

    @Query(
        "SELECT * FROM download_tasks WHERE chapterId = :chapterId AND status IN ('QUEUED', 'DOWNLOADING', 'PAUSED', 'COMPLETED') LIMIT 1",
    )
    suspend fun findActiveOrCompletedDownloadForChapter(chapterId: String): DownloadTaskEntity?

    @Query("SELECT * FROM download_tasks WHERE id = :id LIMIT 1")
    suspend fun getDownloadById(id: String): DownloadTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(task: DownloadTaskEntity)

    @Query("DELETE FROM download_tasks WHERE id = :id")
    suspend fun deleteDownload(id: String)

    @Query("DELETE FROM download_tasks WHERE status IN ('COMPLETED', 'CANCELLED')")
    suspend fun clearCompletedDownloads()

    // Glossary
    @Query("SELECT * FROM glossary_entries ORDER BY updatedAt DESC")
    fun observeGlossary(): Flow<List<GlossaryEntryEntity>>

    @Query("SELECT * FROM glossary_entries")
    suspend fun getGlossarySnapshot(): List<GlossaryEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGlossary(entry: GlossaryEntryEntity)

    @Query("DELETE FROM glossary_entries WHERE id = :id")
    suspend fun deleteGlossary(id: Long)

    // AI Chat History
    @Query("SELECT * FROM ai_chat_turns ORDER BY createdAt ASC")
    fun observeAiChatTurns(): Flow<List<AiChatTurnEntity>>

    @Query("SELECT * FROM ai_chat_turns ORDER BY createdAt ASC")
    suspend fun getAiChatTurnsSnapshot(): List<AiChatTurnEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiChatTurn(turn: AiChatTurnEntity)

    @Query("DELETE FROM ai_chat_turns")
    suspend fun clearAiChatTurns()

    // Storage Index
    @Query("SELECT * FROM storage_entries ORDER BY updatedAt DESC")
    fun observeStorageEntries(): Flow<List<StorageEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStorageEntries(entries: List<StorageEntryEntity>)

    @Query("DELETE FROM storage_entries")
    suspend fun clearStorageEntries()

    // Extensions, Repos & 33 Ecosystem Sources
    @Query("SELECT * FROM extension_manifests ORDER BY isInstalled DESC, installedAt DESC")
    fun observeExtensions(): Flow<List<ExtensionManifestEntity>>

    @Query("SELECT * FROM extension_manifests WHERE isInstalled = 1 AND isTrustedApproved = 1")
    fun observeTrustedInstalledExtensions(): Flow<List<ExtensionManifestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExtension(manifest: ExtensionManifestEntity)

    @Query("DELETE FROM extension_manifests WHERE id = :id")
    suspend fun deleteExtension(id: String)

    @Query("SELECT * FROM extension_repos ORDER BY addedAt DESC")
    fun observeRepos(): Flow<List<ExtensionRepoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRepo(repo: ExtensionRepoEntity)

    @Query("DELETE FROM extension_repos WHERE url = :url")
    suspend fun deleteRepo(url: String)

    @Query("SELECT * FROM ecosystem_sources ORDER BY updatedAt DESC")
    fun observeEcosystemSources(): Flow<List<EcosystemSourceEntity>>

    @Query("SELECT * FROM ecosystem_sources WHERE ecosystemId = :ecosystemId AND isEnabled = 1 ORDER BY updatedAt DESC")
    suspend fun getEnabledSourcesForEcosystem(ecosystemId: String): List<EcosystemSourceEntity>

    @Query("SELECT * FROM ecosystem_sources WHERE isEnabled = 1 ORDER BY updatedAt DESC")
    suspend fun getAllEnabledEcosystemSources(): List<EcosystemSourceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEcosystemSources(sources: List<EcosystemSourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEcosystemSource(source: EcosystemSourceEntity)

    @Query("DELETE FROM ecosystem_sources WHERE id = :id")
    suspend fun deleteEcosystemSource(id: String)

    // AI Providers
    @Query("SELECT * FROM ai_providers ORDER BY isBuiltIn DESC, displayName ASC")
    fun observeAiProviders(): Flow<List<AiProviderEntity>>

    @Query("SELECT * FROM ai_providers WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveAiProvider(): AiProviderEntity?

    @Query("SELECT * FROM ai_providers")
    suspend fun getAllAiProviders(): List<AiProviderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiProvider(provider: AiProviderEntity)

    @Query("UPDATE ai_providers SET isActive = (id = :activeId)")
    suspend fun setActiveAiProvider(activeId: String)

    @Query("DELETE FROM ai_providers WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomAiProvider(id: String)

    @Transaction
    suspend fun activateAndInsertProvider(provider: AiProviderEntity) {
        upsertAiProvider(provider)
        setActiveAiProvider(provider.id)
    }

    // Custom Language Packs
    @Query("SELECT * FROM custom_language_packs ORDER BY updatedAt DESC")
    fun observeCustomLanguagePacks(): Flow<List<CustomLanguagePackEntity>>

    @Query("SELECT * FROM custom_language_packs WHERE code = :code LIMIT 1")
    suspend fun getCustomLanguagePack(code: String): CustomLanguagePackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomLanguagePack(pack: CustomLanguagePackEntity)

    @Query("DELETE FROM custom_language_packs WHERE code = :code")
    suspend fun deleteCustomLanguagePack(code: String)

    // Translation Memory
    @Query("SELECT * FROM translation_memory ORDER BY createdAt DESC LIMIT 200")
    fun observeTranslationMemory(): Flow<List<TranslationMemoryEntity>>

    @Query(
        "SELECT * FROM translation_memory WHERE sourceHash = :sourceHash AND targetLanguage = :targetLanguage AND style = :style LIMIT 1",
    )
    suspend fun findTranslationMemory(
        sourceHash: String,
        targetLanguage: String,
        style: String,
    ): TranslationMemoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTranslationMemory(entry: TranslationMemoryEntity)

    @Query("DELETE FROM translation_memory")
    suspend fun clearTranslationMemory()

    // Backup & Restore Snapshots
    @Query("SELECT * FROM media_items")
    suspend fun getAllMediaItems(): List<MediaItemEntity>

    @Query("SELECT * FROM chapters")
    suspend fun getAllChapters(): List<ChapterEntity>

    @Query("SELECT * FROM bookmarks")
    suspend fun getAllBookmarks(): List<BookmarkEntity>

    @Query("SELECT * FROM history_entries")
    suspend fun getAllHistory(): List<HistoryEntryEntity>

    @Query("SELECT * FROM download_tasks")
    suspend fun getAllDownloads(): List<DownloadTaskEntity>

    @Query("SELECT * FROM extension_manifests")
    suspend fun getAllExtensions(): List<ExtensionManifestEntity>

    @Query("SELECT * FROM extension_repos")
    suspend fun getAllRepos(): List<ExtensionRepoEntity>

    @Query("SELECT * FROM ecosystem_sources")
    suspend fun getAllEcosystemSources(): List<EcosystemSourceEntity>

    @Query("SELECT * FROM custom_language_packs")
    suspend fun getAllCustomLanguagePacks(): List<CustomLanguagePackEntity>

    @Query("SELECT * FROM translation_memory")
    suspend fun getAllTranslationMemory(): List<TranslationMemoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMediaList(items: List<MediaItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmarks(items: List<BookmarkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistoryList(items: List<HistoryEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloads(items: List<DownloadTaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGlossaryList(items: List<GlossaryEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExtensions(items: List<ExtensionManifestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRepos(items: List<ExtensionRepoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiProviders(items: List<AiProviderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomLanguagePacks(items: List<CustomLanguagePackEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTranslationMemoryList(items: List<TranslationMemoryEntity>)

    // Universal Extension Engine, Dependency Cache & Preserved Repo Artifacts
    @Query("SELECT * FROM universal_extensions ORDER BY updatedAt DESC, name ASC")
    fun observeUniversalExtensions(): Flow<List<UniversalExtensionEntity>>

    @Query("SELECT * FROM universal_extensions WHERE id = :id LIMIT 1")
    fun observeUniversalExtensionById(id: String): Flow<UniversalExtensionEntity?>

    @Query("SELECT * FROM universal_extensions WHERE id = :id LIMIT 1")
    suspend fun getUniversalExtensionById(id: String): UniversalExtensionEntity?

    @Query("SELECT * FROM universal_extensions ORDER BY updatedAt DESC")
    suspend fun getAllUniversalExtensions(): List<UniversalExtensionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUniversalExtension(extension: UniversalExtensionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUniversalExtensions(extensions: List<UniversalExtensionEntity>)

    @Query("DELETE FROM universal_extensions WHERE id = :id")
    suspend fun deleteUniversalExtension(id: String)

    @Query("SELECT * FROM dependency_cache WHERE extensionId = :extensionId ORDER BY updatedAt DESC")
    fun observeDependenciesForExtension(extensionId: String): Flow<List<DependencyCacheEntity>>

    @Query("SELECT * FROM dependency_cache WHERE extensionId = :extensionId")
    suspend fun getDependenciesForExtension(extensionId: String): List<DependencyCacheEntity>

    @Query(
        "SELECT * FROM dependency_cache WHERE packageName = :packageName AND version = :version AND verified = 1 LIMIT 1",
    )
    suspend fun findCachedVerifiedDependency(packageName: String, version: String): DependencyCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDependencyCache(entry: DependencyCacheEntity)

    @Query("DELETE FROM dependency_cache WHERE extensionId = :extensionId")
    suspend fun deleteDependenciesForExtension(extensionId: String)

    @Query("SELECT * FROM preserved_repo_artifacts ORDER BY createdAt DESC LIMIT 30")
    fun observePreservedRepoArtifacts(): Flow<List<PreservedRepoArtifactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreservedRepoArtifact(artifact: PreservedRepoArtifactEntity)
}
