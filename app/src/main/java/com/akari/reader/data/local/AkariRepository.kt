package com.akari.reader.data.local

import com.akari.reader.core.model.AiConversationTurn
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.ExtensionManifest
import com.akari.reader.core.model.ExtensionPermission
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.ReadingStatus
import com.akari.reader.core.model.StreamCandidate
import com.akari.reader.data.download.AkariDownloadManager
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.data.network.EcosystemImportOutcome
import com.akari.reader.data.network.MediaDiscoveryClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class AkariRepository(
    private val dao: AkariDao,
    private val discoveryClient: MediaDiscoveryClient,
    private val ecosystemBridge: EcosystemBridgeClient,
    private val downloadManager: AkariDownloadManager? = null,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    val libraryItems: Flow<List<MediaItemEntity>> = dao.observeLibraryItems()
    val libraryUpdates: Flow<List<ChapterEntity>> = dao.observeLibraryUpdates()
    val history: Flow<List<HistoryEntryEntity>> = dao.observeHistory()
    val downloads: Flow<List<DownloadTaskEntity>> = dao.observeDownloads()
    val glossary: Flow<List<GlossaryEntryEntity>> = dao.observeGlossary()
    val extensions: Flow<List<ExtensionManifestEntity>> = dao.observeExtensions()
    val trustedExtensions: Flow<List<ExtensionManifestEntity>> = dao.observeTrustedInstalledExtensions()
    val repos: Flow<List<ExtensionRepoEntity>> = dao.observeRepos()
    val ecosystemSources: Flow<List<EcosystemSourceEntity>> = dao.observeEcosystemSources()
    val aiProviders: Flow<List<AiProviderEntity>> = dao.observeAiProviders()
    val customLanguagePacks: Flow<List<CustomLanguagePackEntity>> = dao.observeCustomLanguagePacks()
    val translationMemory: Flow<List<TranslationMemoryEntity>> = dao.observeTranslationMemory()
    val categories: Flow<List<LibraryCategoryEntity>> = dao.observeCategories()
    val storageEntries: Flow<List<StorageEntryEntity>> = dao.observeStorageEntries()

    val aiChatTurns: Flow<List<AiConversationTurn>> = dao.observeAiChatTurns().map { rows ->
        rows.map { row ->
            AiConversationTurn(
                id = row.id,
                isUser = row.isUser,
                text = row.text,
                attachmentName = row.attachmentName,
                attachmentMime = row.attachmentMime,
                providerLabel = row.providerLabel,
                createdAt = row.createdAt,
            )
        }
    }

    fun observeMedia(id: String): Flow<MediaItemEntity?> = dao.observeMediaById(id)
    fun observeChapters(mediaId: String): Flow<List<ChapterEntity>> = dao.observeChaptersForMedia(mediaId)
    fun observeBookmarks(mediaId: String): Flow<List<BookmarkEntity>> = dao.observeBookmarksForMedia(mediaId)
    fun observeTitleOverride(mediaId: String): Flow<TitleReaderOverrideEntity?> = dao.observeTitleOverride(mediaId)

    suspend fun ensureDefaultsSeeded() {
        val existingCats = dao.getAllCategories()
        if (existingCats.none { it.name == "Default" }) {
            dao.upsertCategory(LibraryCategoryEntity(name = "Default", sortOrder = 0))
        }

        val existingProviders = dao.getAllAiProviders()
        if (existingProviders.isEmpty()) {
            dao.upsertAiProvider(
                AiProviderEntity(
                    id = "builtin_firebase_flash",
                    displayName = "AKARI Built-in Gemini (Firebase AI)",
                    providerType = AiProviderType.FIREBASE_AI_BUILTIN,
                    modelName = "gemini-3.8-flash",
                    baseUrl = "Firebase AI Logic (App Check)",
                    timeoutSeconds = 60,
                    isActive = true,
                    isBuiltIn = true,
                ),
            )
            dao.upsertAiProvider(
                AiProviderEntity(
                    id = "builtin_firebase_lite",
                    displayName = "AKARI Fast Gemini Lite (Firebase AI)",
                    providerType = AiProviderType.FIREBASE_AI_BUILTIN,
                    modelName = "gemini-3.5-flash-lite",
                    baseUrl = "Firebase AI Logic (App Check)",
                    timeoutSeconds = 45,
                    isActive = false,
                    isBuiltIn = true,
                ),
            )
        }

        val builtInSources = listOf(
            ExtensionManifest(
                id = "source.akari.mangadex",
                name = "MangaDex Catalog",
                version = "1.0.0",
                author = "AKARI Official",
                description = "Public MangaDex v5 catalog & chapter reader adapter.",
                mediaTypes = listOf(MediaType.MANGA),
                baseUrl = "https://api.mangadex.org",
                searchPath = "/manga?title={query}",
                permissions = listOf(ExtensionPermission.NETWORK_HTTPS),
            ),
            ExtensionManifest(
                id = "source.akari.gutendex",
                name = "Gutendex Public Novels",
                version = "1.0.0",
                author = "AKARI Official",
                description = "Project Gutenberg public-domain novels & light literature.",
                mediaTypes = listOf(MediaType.NOVEL),
                baseUrl = "https://gutendex.com",
                searchPath = "/books/?search={query}",
                permissions = listOf(ExtensionPermission.NETWORK_HTTPS),
            ),
            ExtensionManifest(
                id = "source.akari.anilist",
                name = "AniList Anime Index",
                version = "1.0.0",
                author = "AKARI Official",
                description = "AniList GraphQL anime discovery and episode tracking.",
                mediaTypes = listOf(MediaType.ANIME),
                baseUrl = "https://graphql.anilist.co",
                searchPath = "/graphql",
                permissions = listOf(ExtensionPermission.NETWORK_HTTPS),
            ),
        )

        builtInSources.forEach { manifest ->
            dao.upsertExtension(
                ExtensionManifestEntity(
                    id = manifest.id,
                    name = manifest.name,
                    version = manifest.version,
                    author = manifest.author,
                    description = manifest.description,
                    mediaTypesCsv = manifest.mediaTypes.joinToString(",") { it.name },
                    baseUrl = manifest.baseUrl,
                    searchPath = manifest.searchPath,
                    permissionsCsv = manifest.permissions.joinToString(",") { it.name },
                    manifestJson = json.encodeToString(manifest),
                    isInstalled = true,
                    isTrustedApproved = true,
                    isAiGenerated = false,
                ),
            )
        }
    }

    suspend fun upsertDiscoveredMedia(items: List<MediaItemEntity>) {
        items.forEach { item ->
            val existing = dao.getMediaById(item.id)
            if (existing == null) {
                dao.upsertMedia(item)
            } else {
                dao.upsertMedia(
                    item.copy(
                        inLibrary = existing.inLibrary,
                        category = existing.category,
                        categoriesCsv = existing.categoriesCsv,
                        readingStatus = existing.readingStatus,
                        isFavorite = existing.isFavorite,
                        lastReadAt = existing.lastReadAt,
                        addedAt = existing.addedAt,
                        wordCount = if (item.wordCount > 0) item.wordCount else existing.wordCount,
                    ),
                )
            }
        }
    }

    suspend fun importLocalMedia(item: MediaItemEntity, chapters: List<ChapterEntity>) {
        dao.upsertMedia(item)
        dao.upsertChapters(chapters)
    }

    suspend fun toggleLibrary(mediaId: String, inLibrary: Boolean) {
        dao.setInLibrary(mediaId, inLibrary)
    }

    suspend fun updateReadingStatus(mediaId: String, status: ReadingStatus) {
        dao.updateReadingStatus(mediaId, status.name)
    }

    suspend fun updateFavorite(mediaId: String, isFavorite: Boolean) {
        dao.updateFavorite(mediaId, isFavorite)
    }

    suspend fun updateMediaCategories(mediaId: String, categoryList: List<String>) {
        val cleaned = categoryList.map { it.trim() }.filter { it.isNotBlank() }.distinct().ifEmpty { listOf("Default") }
        dao.updateMediaCategories(mediaId, cleaned.first(), cleaned.joinToString(","))
    }

    suspend fun createCategory(name: String) {
        val clean = name.trim()
        if (clean.isBlank()) return
        val existing = dao.getAllCategories()
        if (existing.none { it.name.equals(clean, ignoreCase = true) }) {
            dao.upsertCategory(LibraryCategoryEntity(name = clean, sortOrder = existing.size))
        }
    }

    suspend fun deleteCategory(name: String) {
        if (name.equals("Default", ignoreCase = true)) return
        dao.deleteCategory(name)
    }

    suspend fun markChaptersRead(chapterIds: List<String>, isRead: Boolean) {
        if (chapterIds.isEmpty()) return
        dao.markChaptersRead(chapterIds, isRead)
    }

    suspend fun saveTitleOverride(override: TitleReaderOverrideEntity) {
        dao.upsertTitleOverride(override)
    }

    suspend fun deleteTitleOverride(mediaId: String) {
        dao.deleteTitleOverride(mediaId)
    }

    suspend fun loadChaptersForMedia(media: MediaItemEntity): Result<List<ChapterEntity>> {
        val existing = dao.getChaptersForMedia(media.id)
        return when {
            media.sourceId == "source_mangadex" -> {
                discoveryClient.fetchMangaDexChapters(media.id).onSuccess { fetched ->
                    val merged = fetched.map { ch ->
                        val prev = existing.firstOrNull { it.id == ch.id }
                        if (prev != null) {
                            ch.copy(
                                isRead = prev.isRead,
                                lastPosition = prev.lastPosition,
                                isDownloaded = prev.isDownloaded,
                                localFilePath = prev.localFilePath,
                                pageUrlsJson = if (prev.isDownloaded) prev.pageUrlsJson else ch.pageUrlsJson,
                            )
                        } else {
                            ch
                        }
                    }
                    dao.upsertChapters(merged)
                }
            }
            media.sourceId == "source_gutendex" -> {
                if (existing.isNotEmpty() && existing.any { it.textContent.isNotBlank() }) {
                    return Result.success(existing)
                }
                discoveryClient.fetchGutendexNovelChapters(media).onSuccess { chapters ->
                    val withMinutes = chapters.map { ch ->
                        val words = com.akari.reader.core.media.NovelParser.countWords(ch.textContent)
                        ch.copy(estimatedReadMinutes = com.akari.reader.core.media.NovelParser.estimateReadingMinutes(words))
                    }
                    dao.upsertChapters(withMinutes)
                }
            }
            media.sourceId == "source_anilist" -> {
                if (existing.isNotEmpty()) return Result.success(existing)
                val count = media.unreadCount.coerceIn(1, 24)
                val episodes = (1..count).map { num ->
                    ChapterEntity(
                        id = "${media.id}_ep_$num",
                        mediaId = media.id,
                        chapterNumber = num.toFloat(),
                        title = "Episode $num",
                        contentUrlOrPath = media.externalUrl,
                    )
                }
                dao.upsertChapters(episodes)
                Result.success(episodes)
            }
            media.id.startsWith("suwayomi_") && media.externalUrl.isNotBlank() -> {
                ecosystemBridge.fetchSuwayomiChapters(media.externalUrl, media.id).onSuccess { chapters ->
                    dao.upsertChapters(chapters)
                }
            }
            media.id.contains("_opds_") && media.externalUrl.isNotBlank() -> {
                ecosystemBridge.fetchOpdsItemChapters(media).onSuccess { chapters ->
                    dao.upsertChapters(chapters)
                }
            }
            else -> Result.success(existing)
        }
    }

    suspend fun getMangaChapterPages(chapter: ChapterEntity): Result<List<String>> {
        val localPages = discoveryClient.decodePageUrls(chapter.pageUrlsJson)
        if (localPages.isNotEmpty()) return Result.success(localPages)
        if (chapter.id.startsWith("suw_ch_")) {
            if (chapter.contentUrlOrPath.startsWith("http")) {
                return ecosystemBridge.fetchSuwayomiChapterPages(chapter.contentUrlOrPath).onSuccess { pages ->
                    dao.upsertChapter(chapter.copy(pageUrlsJson = discoveryClient.encodePageUrls(pages)))
                }
            }
            return Result.failure(IllegalStateException("No pages reported for this Suwayomi chapter."))
        }
        return discoveryClient.fetchMangaDexPages(chapter.id).onSuccess { pages ->
            dao.upsertChapter(chapter.copy(pageUrlsJson = discoveryClient.encodePageUrls(pages)))
        }
    }

    suspend fun recordReadingProgress(
        media: MediaItemEntity,
        chapter: ChapterEntity,
        position: Long,
        positionLabel: String,
    ) {
        val now = System.currentTimeMillis()
        dao.markChapterProgress(chapter.id, isRead = true, lastPosition = position)
        val remainingUnread = dao.getChaptersForMedia(media.id).count { !it.isRead }
        dao.updateReadProgress(media.id, now, unreadCount = remainingUnread)
        dao.upsertHistory(
            HistoryEntryEntity(
                mediaId = media.id,
                mediaTitle = media.title,
                mediaType = media.mediaType,
                coverUrl = media.coverUrl,
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                positionLabel = positionLabel,
                accessedAt = now,
            ),
        )
    }

    suspend fun saveChapterPosition(chapterId: String, position: Long) {
        dao.saveChapterPosition(chapterId, position)
    }

    suspend fun saveBookmark(bookmark: BookmarkEntity) = dao.upsertBookmark(bookmark)
    suspend fun deleteBookmark(id: String) = dao.deleteBookmark(id)

    suspend fun queueChapterDownload(media: MediaItemEntity, chapter: ChapterEntity, priority: Int = 0) {
        if (downloadManager != null) {
            downloadManager.enqueue(media, chapter, priority)
            return
        }
        val taskId = "dl_${chapter.id}_${UUID.randomUUID().toString().take(6)}"
        val task = DownloadTaskEntity(
            id = taskId,
            mediaId = media.id,
            mediaTitle = media.title,
            chapterId = chapter.id,
            chapterTitle = chapter.title,
            mediaType = media.mediaType,
            status = DownloadStatus.QUEUED,
            progressPercent = 0,
            priority = priority,
        )
        dao.upsertDownload(task)
    }

    suspend fun pauseDownload(taskId: String) {
        downloadManager?.pause(taskId)
    }

    suspend fun resumeDownload(taskId: String) {
        downloadManager?.resume(taskId)
    }

    suspend fun cancelDownload(taskId: String) {
        downloadManager?.cancel(taskId)
    }

    suspend fun retryDownload(taskId: String) {
        downloadManager?.retry(taskId)
    }

    suspend fun setDownloadPriority(taskId: String, priority: Int) {
        downloadManager?.setPriority(taskId, priority)
    }

    suspend fun deleteDownload(id: String) {
        downloadManager?.cancel(id)
        dao.deleteDownload(id)
    }

    suspend fun clearCompletedDownloads() = dao.clearCompletedDownloads()
    suspend fun deleteHistoryEntry(mediaId: String) = dao.deleteHistoryEntry(mediaId)
    suspend fun clearHistory() = dao.clearHistory()

    suspend fun saveGlossaryEntry(entry: GlossaryEntryEntity) = dao.upsertGlossary(entry)
    suspend fun deleteGlossaryEntry(id: Long) = dao.deleteGlossary(id)
    suspend fun getGlossarySnapshot(): List<GlossaryEntryEntity> = dao.getGlossarySnapshot()

    suspend fun saveAiChatTurn(turn: AiConversationTurn) {
        dao.upsertAiChatTurn(
            AiChatTurnEntity(
                id = turn.id,
                isUser = turn.isUser,
                text = turn.text,
                attachmentName = turn.attachmentName,
                attachmentMime = turn.attachmentMime,
                providerLabel = turn.providerLabel,
                createdAt = turn.createdAt,
            ),
        )
    }

    suspend fun clearAiChatTurns() = dao.clearAiChatTurns()

    suspend fun saveApprovedExtension(manifest: ExtensionManifest, rawJson: String) {
        dao.upsertExtension(
            ExtensionManifestEntity(
                id = manifest.id,
                name = manifest.name,
                version = manifest.version,
                author = manifest.author,
                description = manifest.description,
                mediaTypesCsv = manifest.mediaTypes.joinToString(",") { it.name },
                baseUrl = manifest.baseUrl,
                searchPath = manifest.searchPath,
                permissionsCsv = manifest.permissions.joinToString(",") { it.name },
                manifestJson = rawJson,
                isInstalled = true,
                isTrustedApproved = true,
                isAiGenerated = manifest.isAiGenerated,
            ),
        )
    }

    suspend fun removeExtension(id: String) = dao.deleteExtension(id)
    suspend fun addRepo(url: String, name: String) = dao.upsertRepo(ExtensionRepoEntity(url = url, name = name))
    suspend fun removeRepo(url: String) = dao.deleteRepo(url)

    suspend fun persistEcosystemOutcome(outcome: EcosystemImportOutcome) {
        if (outcome.sources.isNotEmpty()) {
            dao.upsertEcosystemSources(outcome.sources)
        }
        if (outcome.mediaItems.isNotEmpty()) {
            upsertDiscoveredMedia(outcome.mediaItems)
        }
        if (outcome.chapters.isNotEmpty()) {
            dao.upsertChapters(outcome.chapters)
        }
        outcome.importedGlossary.forEach { dao.upsertGlossary(it) }
    }

    suspend fun searchEcosystemSource(
        source: EcosystemSourceEntity,
        query: String,
    ): Result<List<MediaItemEntity>> {
        return ecosystemBridge.searchEcosystemSource(source, query).map { (items, chapters) ->
            if (items.isNotEmpty()) {
                upsertDiscoveredMedia(items)
            }
            if (chapters.isNotEmpty()) {
                dao.upsertChapters(chapters)
            }
            items
        }
    }

    suspend fun deleteEcosystemSource(id: String) = dao.deleteEcosystemSource(id)

    suspend fun setActiveAiProvider(id: String) = dao.setActiveAiProvider(id)
    suspend fun saveCustomAiProvider(provider: AiProviderEntity, activate: Boolean = true) {
        if (activate) {
            dao.activateAndInsertProvider(provider)
        } else {
            dao.upsertAiProvider(provider)
        }
    }
    suspend fun deleteCustomAiProvider(id: String) = dao.deleteCustomAiProvider(id)

    suspend fun saveCustomLanguagePack(pack: CustomLanguagePackEntity) = dao.upsertCustomLanguagePack(pack)
    suspend fun deleteCustomLanguagePack(code: String) = dao.deleteCustomLanguagePack(code)
    suspend fun clearTranslationMemory() = dao.clearTranslationMemory()

    suspend fun updateChapterVideoStream(chapterId: String, streamUrl: String, label: String = "Primary") {
        val ch = dao.getChapterById(chapterId) ?: return
        val existingCandidates = EcosystemBridgeClient.decodeStreamCandidates(ch.streamCandidatesJson).toMutableList()
        val clean = streamUrl.trim()
        if (clean.isNotBlank() && existingCandidates.none { it.url == clean }) {
            existingCandidates.add(
                0,
                StreamCandidate(
                    label = label,
                    url = clean,
                    quality = "Auto",
                    isHls = clean.contains(".m3u8", ignoreCase = true),
                ),
            )
        }
        dao.upsertChapter(
            ch.copy(
                videoStreamUrl = clean,
                streamCandidatesJson = EcosystemBridgeClient.encodeStreamCandidates(existingCandidates),
            ),
        )
    }
}
