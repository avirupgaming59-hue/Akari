package akari.core.database

import androidx.room.withTransaction
import akari.core.media.ChapterOrEpisode
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private fun LibraryEntryEntity.toDomain() = LibraryEntry(
    id = id,
    mediaType = runCatching { MediaType.valueOf(mediaType) }.getOrDefault(MediaType.MANGA),
    title = title,
    author = author,
    description = description,
    coverUri = coverUri,
    sourceId = sourceId,
    sourceUrl = sourceUrl,
    localSafUri = localSafUri,
    isFavorite = isFavorite,
    categoryName = categoryName,
    tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    revision = revision,
    updatedAt = updatedAt,
)

private fun LibraryEntry.toEntity() = LibraryEntryEntity(
    id = id,
    mediaType = mediaType.name,
    title = title,
    author = author,
    description = description,
    coverUri = coverUri,
    sourceId = sourceId,
    sourceUrl = sourceUrl,
    localSafUri = localSafUri,
    isFavorite = isFavorite,
    categoryName = categoryName,
    tagsCsv = tags.joinToString(","),
    revision = revision,
    updatedAt = updatedAt,
)

private fun ChapterEpisodeEntity.toDomain() = ChapterOrEpisode(
    id = id,
    libraryEntryId = libraryEntryId,
    title = title,
    number = number,
    url = url,
    localSafUri = localSafUri,
    isRead = isRead,
    isBookmarked = isBookmarked,
    lastPageIndex = lastPageIndex,
    totalPages = totalPages,
    scrollOffsetPx = scrollOffsetPx,
    playbackPositionMs = playbackPositionMs,
    durationMs = durationMs,
    isDownloadedOffline = isDownloadedOffline,
    revision = revision,
    updatedAt = updatedAt,
)

private fun ChapterOrEpisode.toEntity() = ChapterEpisodeEntity(
    id = id,
    libraryEntryId = libraryEntryId,
    title = title,
    number = number,
    url = url,
    localSafUri = localSafUri,
    isRead = isRead,
    isBookmarked = isBookmarked,
    lastPageIndex = lastPageIndex,
    totalPages = totalPages,
    scrollOffsetPx = scrollOffsetPx,
    playbackPositionMs = playbackPositionMs,
    durationMs = durationMs,
    isDownloadedOffline = isDownloadedOffline,
    revision = revision,
    updatedAt = updatedAt,
)

private fun InstalledExtensionEntity.toDomain() = ExtensionManifest(
    id = id,
    name = name,
    version = version,
    ecosystem = ecosystem,
    mediaTypes = mediaTypesCsv.split(",").mapNotNull { runCatching { MediaType.valueOf(it.trim()) }.getOrNull() },
    baseUrl = baseUrl,
    permissions = permissionsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    scriptBody = scriptBody,
    isEnabled = isEnabled,
    isApprovedByUser = isApprovedByUser,
    healthStatus = healthStatus,
    repositoryUrl = repositoryUrl,
    installedAt = installedAt,
    schemaVersion = schemaVersion,
    runtimeId = runtimeId,
    installSource = installSource,
    checksumSha256 = checksumSha256,
    validationReportSummary = validationReportSummary,
    searchSelector = searchSelector,
    listSelector = listSelector,
    titleSelector = titleSelector,
    coverSelector = coverSelector,
    detailSelector = detailSelector,
    chapterSelector = chapterSelector,
    contentSelector = contentSelector,
    lastUpdatedAt = lastUpdatedAt,
    lastHealthCheckAt = lastHealthCheckAt,
    errorCount = errorCount,
    lastError = lastError,
)

private fun ExtensionManifest.toEntity() = InstalledExtensionEntity(
    id = id,
    name = name,
    version = version,
    ecosystem = ecosystem,
    mediaTypesCsv = mediaTypes.joinToString(",") { it.name },
    baseUrl = baseUrl,
    permissionsCsv = permissions.joinToString(","),
    scriptBody = scriptBody,
    isEnabled = isEnabled,
    isApprovedByUser = isApprovedByUser,
    healthStatus = healthStatus,
    repositoryUrl = repositoryUrl,
    installedAt = installedAt,
    schemaVersion = schemaVersion,
    runtimeId = runtimeId,
    installSource = installSource,
    checksumSha256 = checksumSha256,
    validationReportSummary = validationReportSummary,
    searchSelector = searchSelector,
    listSelector = listSelector,
    titleSelector = titleSelector,
    coverSelector = coverSelector,
    detailSelector = detailSelector,
    chapterSelector = chapterSelector,
    contentSelector = contentSelector,
    lastUpdatedAt = lastUpdatedAt,
    lastHealthCheckAt = lastHealthCheckAt,
    errorCount = errorCount,
    lastError = lastError,
)

open class LibraryRepository(private val db: AkariDatabase) {
    private val dao = db.libraryDao()
    private val chapterDao = db.chapterEpisodeDao()

    fun observeAll(): Flow<List<LibraryEntry>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeByType(type: MediaType): Flow<List<LibraryEntry>> =
        dao.observeByMediaType(type.name).map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: String): LibraryEntry? = dao.getById(id)?.toDomain()

    /**
     * Inserts or merges entry while preventing duplicates on (title, mediaType).
     */
    suspend fun upsertDeduped(entry: LibraryEntry, initialChapters: List<ChapterOrEpisode> = emptyList()): LibraryEntry {
        return db.withTransaction {
            val existing = dao.getById(entry.id) ?: dao.findByTitleAndType(entry.title, entry.mediaType.name)
            val resolved = if (existing != null) {
                entry.copy(
                    id = existing.id,
                    revision = maxOf(existing.revision + 1, entry.revision),
                    updatedAt = maxOf(existing.updatedAt, entry.updatedAt),
                )
            } else {
                entry
            }
            dao.upsert(resolved.toEntity())
            if (initialChapters.isNotEmpty()) {
                chapterDao.upsertAll(initialChapters.map { it.copy(libraryEntryId = resolved.id).toEntity() })
            }
            resolved
        }
    }

    suspend fun deleteEntry(id: String) = dao.deleteById(id)

    suspend fun snapshotEntries(): List<LibraryEntry> = dao.getAllSnapshot().map { it.toDomain() }
}

class MangaRepository(db: AkariDatabase) : LibraryRepository(db) {
    fun observeManga(): Flow<List<LibraryEntry>> = observeByType(MediaType.MANGA)
}

class NovelRepository(db: AkariDatabase) : LibraryRepository(db) {
    fun observeNovels(): Flow<List<LibraryEntry>> = observeByType(MediaType.NOVEL)
}

class AnimeRepository(db: AkariDatabase) : LibraryRepository(db) {
    fun observeAnime(): Flow<List<LibraryEntry>> = observeByType(MediaType.ANIME)
}

class ReadingProgressRepository(private val db: AkariDatabase) {
    private val chapterDao = db.chapterEpisodeDao()
    private val historyDao = db.historyDao()

    fun observeChapters(entryId: String): Flow<List<ChapterOrEpisode>> =
        chapterDao.observeForEntry(entryId).map { list -> list.map { it.toDomain() } }

    suspend fun getChapter(chapterId: String): ChapterOrEpisode? = chapterDao.getById(chapterId)?.toDomain()

    suspend fun upsertChapters(chapters: List<ChapterOrEpisode>) {
        chapterDao.upsertAll(chapters.map { it.toEntity() })
    }

    suspend fun saveProgressAndRecordHistory(
        entry: LibraryEntry,
        chapterId: String,
        chapterTitle: String,
        pageIndex: Int = 0,
        scrollOffsetPx: Int = 0,
        playbackPosMs: Long = 0L,
        isRead: Boolean = false,
        durationIncrementMs: Long = 0L,
    ) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            chapterDao.updateProgress(
                chapterId = chapterId,
                pageIndex = pageIndex,
                scrollOffsetPx = scrollOffsetPx,
                playbackPosMs = playbackPosMs,
                isRead = isRead,
                updatedAt = now,
            )
            historyDao.upsert(
                ReadingHistoryEntity(
                    id = "${entry.id}_$chapterId",
                    libraryEntryId = entry.id,
                    chapterId = chapterId,
                    mediaTitle = entry.title,
                    chapterTitle = chapterTitle,
                    mediaType = entry.mediaType.name,
                    lastOpenedAt = now,
                    readingDurationMs = durationIncrementMs,
                ),
            )
        }
    }

    suspend fun snapshotChapters(): List<ChapterOrEpisode> = chapterDao.getAllSnapshot().map { it.toDomain() }
}

class HistoryRepository(private val db: AkariDatabase) {
    private val dao = db.historyDao()
    fun observeRecent(): Flow<List<ReadingHistoryEntity>> = dao.observeRecent()
    suspend fun remove(id: String) = dao.deleteById(id)
    suspend fun clearAll() = dao.clearAll()
    suspend fun snapshot(): List<ReadingHistoryEntity> = dao.getAllSnapshot()
}

class BookmarkRepository(private val db: AkariDatabase) {
    private val dao = db.chapterEpisodeDao()
    fun observeBookmarks(): Flow<List<ChapterOrEpisode>> =
        dao.observeBookmarked().map { list -> list.map { it.toDomain() } }

    suspend fun toggleBookmark(chapterId: String, bookmarked: Boolean) =
        dao.setBookmarked(chapterId, bookmarked, System.currentTimeMillis())
}

class DownloadRepository(private val db: AkariDatabase) {
    private val dao = db.chapterEpisodeDao()
    fun observeOfflineDownloads(): Flow<List<ChapterOrEpisode>> =
        dao.observeOfflineDownloaded().map { list -> list.map { it.toDomain() } }

    suspend fun markOfflineReady(chapter: ChapterOrEpisode, localUri: String) {
        dao.upsert(chapter.copy(localSafUri = localUri, isDownloadedOffline = true, updatedAt = System.currentTimeMillis()).toEntity())
    }
}

class ExtensionRepository(private val db: AkariDatabase) {
    private val dao = db.extensionDao()
    private val catalogCacheDao = db.catalogCacheDao()

    fun observeAll(): Flow<List<ExtensionManifest>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeByMediaType(mediaType: MediaType): Flow<List<ExtensionManifest>> =
        dao.observeAll().map { list ->
            list.map { it.toDomain() }.filter { mediaType in it.mediaTypes }
        }

    suspend fun getById(id: String): ExtensionManifest? = dao.getById(id)?.toDomain()

    suspend fun installApproved(manifest: ExtensionManifest) {
        require(manifest.isApprovedByUser) { "Extension must be explicitly approved by user before saving." }
        dao.upsert(manifest.toEntity())
    }

    suspend fun setEnabled(id: String, enabled: Boolean) = dao.setEnabled(id, enabled)

    suspend fun updateHealth(
        id: String,
        status: String,
        errorCount: Int,
        lastError: String?,
        enabled: Boolean,
    ) = dao.updateHealth(
        id = id,
        status = status,
        checkedAt = System.currentTimeMillis(),
        errorCount = errorCount,
        lastError = lastError,
        enabled = enabled,
    )

    suspend fun updatePermissions(id: String, permissions: List<String>) =
        dao.updatePermissions(id, permissions.joinToString(","))

    /**
     * Removes extension registration and cached catalog metadata only; user LibraryEntry items remain intact.
     */
    suspend fun remove(id: String) {
        db.withTransaction {
            catalogCacheDao.deleteForExtension(id)
            dao.deleteById(id)
        }
    }

    suspend fun snapshot(): List<ExtensionManifest> = dao.getAllSnapshot().map { it.toDomain() }
}

class EcosystemStateRepository(private val db: AkariDatabase) {
    private val dao = db.ecosystemStateDao()
    fun observeAll(): Flow<List<EcosystemStateEntity>> = dao.observeAll()
    suspend fun getById(ecosystemId: String): EcosystemStateEntity? = dao.getById(ecosystemId)
    suspend fun upsert(state: EcosystemStateEntity) = dao.upsert(state)
    suspend fun setEnabled(ecosystemId: String, enabled: Boolean) {
        val current = dao.getById(ecosystemId) ?: EcosystemStateEntity(ecosystemId = ecosystemId)
        dao.upsert(current.copy(isEnabled = enabled))
    }
}

class RuntimeStateRepository(private val db: AkariDatabase) {
    private val dao = db.runtimeStateDao()
    fun observeAll(): Flow<List<RuntimeStateEntity>> = dao.observeAll()
    suspend fun getById(runtimeId: String): RuntimeStateEntity? = dao.getById(runtimeId)
    suspend fun getAllSnapshot(): List<RuntimeStateEntity> = dao.getAllSnapshot()
    suspend fun upsert(state: RuntimeStateEntity) = dao.upsert(state)
    suspend fun upsertAll(states: List<RuntimeStateEntity>) = dao.upsertAll(states)
    suspend fun transitionState(
        runtimeId: String,
        transform: (RuntimeStateEntity?) -> RuntimeStateEntity,
    ): RuntimeStateEntity = db.withTransaction {
        val current = dao.getById(runtimeId)
        val next = transform(current)
        dao.upsert(next)
        next
    }
}

class CatalogCacheRepository(private val db: AkariDatabase) {
    private val dao = db.catalogCacheDao()
    fun observeForExtension(extensionId: String) = dao.observeForExtension(extensionId)
    fun observeByMediaType(mediaType: MediaType): Flow<List<CachedCatalogItemEntity>> = dao.observeByMediaType(mediaType.name)
    suspend fun getByMediaTypeSnapshot(mediaType: MediaType): List<CachedCatalogItemEntity> = dao.getByMediaTypeSnapshot(mediaType.name)
    suspend fun getForEcosystem(ecosystemId: String) = dao.getForEcosystem(ecosystemId)
    suspend fun saveItems(items: List<CachedCatalogItemEntity>) = dao.upsertAll(items)
}

class AIConversationRepository(private val db: AkariDatabase) {
    private val dao = db.aiConversationDao()
    fun observeConversations(): Flow<List<AIConversationEntity>> = dao.observeConversations()
    fun observeMessages(conversationId: String): Flow<List<AIMessageEntity>> = dao.observeMessages(conversationId)

    suspend fun appendTurn(
        conversationId: String,
        title: String,
        providerId: String,
        modelId: String,
        role: String,
        content: String,
    ) {
        val now = System.currentTimeMillis()
        val conv = AIConversationEntity(
            id = conversationId,
            title = title,
            providerId = providerId,
            modelId = modelId,
            updatedAt = now,
        )
        val msg = AIMessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            role = role,
            content = content,
            providerUsed = "$providerId/$modelId",
            tokenEstimate = (content.length / 4).coerceAtLeast(1),
            createdAt = now,
        )
        dao.appendMessage(conv, msg)
    }

    suspend fun exportMarkdown(conversationId: String): String {
        val msgs = dao.getMessagesSnapshot(conversationId)
        return buildString {
            appendLine("# AKARI AI Workspace Transcript")
            appendLine()
            for (m in msgs) {
                appendLine("### ${m.role.uppercase()} (${m.providerUsed})")
                appendLine(m.content)
                appendLine()
            }
        }
    }

    suspend fun deleteConversation(id: String) = dao.deleteConversation(id)
}

class GlossaryRepository(private val db: AkariDatabase) {
    private val dao = db.glossaryDao()
    fun observeAll(): Flow<List<TranslationGlossaryEntity>> = dao.observeAll()
    suspend fun lookup(source: String, targetLang: String) = dao.lookup(source, targetLang)
    suspend fun saveCorrection(sourceLang: String, targetLang: String, source: String, translated: String, edited: Boolean) {
        dao.upsert(
            TranslationGlossaryEntity(
                id = "${sourceLang}_${targetLang}_${source.hashCode()}",
                sourceLang = sourceLang,
                targetLang = targetLang,
                sourceText = source,
                translatedText = translated,
                isEdited = edited,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }
    suspend fun delete(id: String) = dao.deleteById(id)
}

class CloudJobRepository(private val db: AkariDatabase) {
    private val dao = db.cloudJobDao()
    private val syncDao = db.syncCheckpointDao()

    fun observeJobs(): Flow<List<CloudJobEntity>> = dao.observeAll()
    fun observeCheckpoints(): Flow<List<SyncCheckpointEntity>> = syncDao.observeAll()

    suspend fun recordJob(job: CloudJobEntity) = dao.upsert(job)
    suspend fun deleteJob(id: String) = dao.deleteById(id)
    suspend fun saveSyncCheckpoint(checkpoint: SyncCheckpointEntity) = syncDao.upsert(checkpoint)
    suspend fun clearSyncCheckpoint(providerId: String) = syncDao.deleteByProvider(providerId)
}
