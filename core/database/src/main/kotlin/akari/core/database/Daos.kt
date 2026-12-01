package akari.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_entries ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<LibraryEntryEntity>>

    @Query("SELECT * FROM library_entries WHERE mediaType = :mediaType ORDER BY updatedAt DESC")
    fun observeByMediaType(mediaType: String): Flow<List<LibraryEntryEntity>>

    @Query("SELECT * FROM library_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): LibraryEntryEntity?

    @Query("SELECT * FROM library_entries WHERE title = :title AND mediaType = :mediaType LIMIT 1")
    suspend fun findByTitleAndType(title: String, mediaType: String): LibraryEntryEntity?

    @Query("SELECT * FROM library_entries ORDER BY updatedAt DESC")
    suspend fun getAllSnapshot(): List<LibraryEntryEntity>

    @Upsert
    suspend fun upsert(entry: LibraryEntryEntity)

    @Upsert
    suspend fun upsertAll(entries: List<LibraryEntryEntity>)

    @Query("DELETE FROM library_entries WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM library_entries")
    suspend fun clearAll()
}

@Dao
interface ChapterEpisodeDao {
    @Query("SELECT * FROM chapters_episodes WHERE libraryEntryId = :entryId ORDER BY number ASC")
    fun observeForEntry(entryId: String): Flow<List<ChapterEpisodeEntity>>

    @Query("SELECT * FROM chapters_episodes WHERE isBookmarked = 1 ORDER BY updatedAt DESC")
    fun observeBookmarked(): Flow<List<ChapterEpisodeEntity>>

    @Query("SELECT * FROM chapters_episodes WHERE isDownloadedOffline = 1 ORDER BY updatedAt DESC")
    fun observeOfflineDownloaded(): Flow<List<ChapterEpisodeEntity>>

    @Query("SELECT * FROM chapters_episodes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ChapterEpisodeEntity?

    @Query("SELECT * FROM chapters_episodes")
    suspend fun getAllSnapshot(): List<ChapterEpisodeEntity>

    @Upsert
    suspend fun upsert(item: ChapterEpisodeEntity)

    @Upsert
    suspend fun upsertAll(items: List<ChapterEpisodeEntity>)

    @Query(
        "UPDATE chapters_episodes SET lastPageIndex = :pageIndex, scrollOffsetPx = :scrollOffsetPx, " +
            "playbackPositionMs = :playbackPosMs, isRead = :isRead, revision = revision + 1, " +
            "updatedAt = :updatedAt WHERE id = :chapterId",
    )
    suspend fun updateProgress(
        chapterId: String,
        pageIndex: Int,
        scrollOffsetPx: Int,
        playbackPosMs: Long,
        isRead: Boolean,
        updatedAt: Long,
    )

    @Query("UPDATE chapters_episodes SET isBookmarked = :bookmarked, updatedAt = :updatedAt WHERE id = :chapterId")
    suspend fun setBookmarked(chapterId: String, bookmarked: Boolean, updatedAt: Long)

    @Query("DELETE FROM chapters_episodes")
    suspend fun clearAll()
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM reading_history ORDER BY lastOpenedAt DESC LIMIT 100")
    fun observeRecent(): Flow<List<ReadingHistoryEntity>>

    @Query("SELECT * FROM reading_history ORDER BY lastOpenedAt DESC")
    suspend fun getAllSnapshot(): List<ReadingHistoryEntity>

    @Upsert
    suspend fun upsert(entry: ReadingHistoryEntity)

    @Upsert
    suspend fun upsertAll(entries: List<ReadingHistoryEntity>)

    @Query("DELETE FROM reading_history WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM reading_history")
    suspend fun clearAll()
}

@Dao
interface ExtensionDao {
    @Query("SELECT * FROM extensions_installed ORDER BY installedAt DESC")
    fun observeAll(): Flow<List<InstalledExtensionEntity>>

    @Query("SELECT * FROM extensions_installed WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): InstalledExtensionEntity?

    @Query("SELECT * FROM extensions_installed")
    suspend fun getAllSnapshot(): List<InstalledExtensionEntity>

    @Upsert
    suspend fun upsert(entity: InstalledExtensionEntity)

    @Upsert
    suspend fun upsertAll(entities: List<InstalledExtensionEntity>)

    @Query("UPDATE extensions_installed SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query(
        "UPDATE extensions_installed SET healthStatus = :status, lastHealthCheckAt = :checkedAt, " +
            "errorCount = :errorCount, lastError = :lastError, isEnabled = :enabled WHERE id = :id",
    )
    suspend fun updateHealth(
        id: String,
        status: String,
        checkedAt: Long,
        errorCount: Int,
        lastError: String?,
        enabled: Boolean,
    )

    @Query("UPDATE extensions_installed SET permissionsCsv = :permissionsCsv WHERE id = :id")
    suspend fun updatePermissions(id: String, permissionsCsv: String)

    @Query("DELETE FROM extensions_installed WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface EcosystemStateDao {
    @Query("SELECT * FROM ecosystem_states")
    fun observeAll(): Flow<List<EcosystemStateEntity>>

    @Query("SELECT * FROM ecosystem_states WHERE ecosystemId = :id LIMIT 1")
    suspend fun getById(id: String): EcosystemStateEntity?

    @Upsert
    suspend fun upsert(state: EcosystemStateEntity)

    @Upsert
    suspend fun upsertAll(states: List<EcosystemStateEntity>)
}

@Dao
interface RuntimeStateDao {
    @Query("SELECT * FROM runtime_states")
    fun observeAll(): Flow<List<RuntimeStateEntity>>

    @Query("SELECT * FROM runtime_states WHERE runtimeId = :id LIMIT 1")
    suspend fun getById(id: String): RuntimeStateEntity?

    @Query("SELECT * FROM runtime_states")
    suspend fun getAllSnapshot(): List<RuntimeStateEntity>

    @Upsert
    suspend fun upsert(state: RuntimeStateEntity)

    @Upsert
    suspend fun upsertAll(states: List<RuntimeStateEntity>)
}

@Dao
interface CatalogCacheDao {
    @Query("SELECT * FROM cached_catalog_items WHERE extensionId = :extensionId ORDER BY cachedAt DESC")
    fun observeForExtension(extensionId: String): Flow<List<CachedCatalogItemEntity>>

    @Query("SELECT * FROM cached_catalog_items WHERE ecosystemId = :ecosystemId ORDER BY cachedAt DESC")
    suspend fun getForEcosystem(ecosystemId: String): List<CachedCatalogItemEntity>

    @Upsert
    suspend fun upsertAll(items: List<CachedCatalogItemEntity>)

    @Query("DELETE FROM cached_catalog_items WHERE extensionId = :extensionId")
    suspend fun deleteForExtension(extensionId: String)
}

@Dao
interface AIConversationDao {
    @Query("SELECT * FROM ai_conversations ORDER BY updatedAt DESC")
    fun observeConversations(): Flow<List<AIConversationEntity>>

    @Query("SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun observeMessages(conversationId: String): Flow<List<AIMessageEntity>>

    @Query("SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    suspend fun getMessagesSnapshot(conversationId: String): List<AIMessageEntity>

    @Upsert
    suspend fun upsertConversation(conv: AIConversationEntity)

    @Upsert
    suspend fun upsertMessage(msg: AIMessageEntity)

    @Transaction
    suspend fun appendMessage(conv: AIConversationEntity, msg: AIMessageEntity) {
        upsertConversation(conv)
        upsertMessage(msg)
    }

    @Query("DELETE FROM ai_conversations WHERE id = :id")
    suspend fun deleteConversation(id: String)
}

@Dao
interface GlossaryDao {
    @Query("SELECT * FROM translation_glossary ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<TranslationGlossaryEntity>>

    @Query("SELECT * FROM translation_glossary WHERE sourceText = :source AND targetLang = :targetLang LIMIT 1")
    suspend fun lookup(source: String, targetLang: String): TranslationGlossaryEntity?

    @Upsert
    suspend fun upsert(entry: TranslationGlossaryEntity)

    @Query("DELETE FROM translation_glossary WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CloudJobDao {
    @Query("SELECT * FROM cloud_jobs ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<CloudJobEntity>>

    @Upsert
    suspend fun upsert(job: CloudJobEntity)

    @Query("DELETE FROM cloud_jobs WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface SyncCheckpointDao {
    @Query("SELECT * FROM sync_checkpoints")
    fun observeAll(): Flow<List<SyncCheckpointEntity>>

    @Upsert
    suspend fun upsert(checkpoint: SyncCheckpointEntity)

    @Query("DELETE FROM sync_checkpoints WHERE providerId = :providerId")
    suspend fun deleteByProvider(providerId: String)
}

@Dao
interface MangaReaderOverrideDao {
    @Query("SELECT * FROM manga_reader_overrides WHERE entryId = :entryId LIMIT 1")
    fun observeByEntry(entryId: String): Flow<MangaReaderOverrideEntity?>

    @Query("SELECT * FROM manga_reader_overrides WHERE entryId = :entryId LIMIT 1")
    suspend fun getByEntry(entryId: String): MangaReaderOverrideEntity?

    @Upsert
    suspend fun upsert(entity: MangaReaderOverrideEntity)

    @Query("DELETE FROM manga_reader_overrides WHERE entryId = :entryId")
    suspend fun deleteByEntry(entryId: String)

    @Query("SELECT * FROM manga_reader_overrides")
    suspend fun getAllSnapshot(): List<MangaReaderOverrideEntity>
}

