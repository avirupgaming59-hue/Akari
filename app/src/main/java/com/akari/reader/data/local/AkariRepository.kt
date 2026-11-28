package com.akari.reader.data.local

import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.ExtensionManifest
import com.akari.reader.core.model.ExtensionPermission
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.data.network.EcosystemImportOutcome
import com.akari.reader.data.network.MediaDiscoveryClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class AkariRepository(
    private val dao: AkariDao,
    private val discoveryClient: MediaDiscoveryClient,
    private val ecosystemBridge: EcosystemBridgeClient
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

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

    fun observeMedia(id: String): Flow<MediaItemEntity?> = dao.observeMediaById(id)
    fun observeChapters(mediaId: String): Flow<List<ChapterEntity>> = dao.observeChaptersForMedia(mediaId)
    fun observeBookmarks(mediaId: String): Flow<List<BookmarkEntity>> = dao.observeBookmarksForMedia(mediaId)

    suspend fun ensureDefaultsSeeded() {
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
                    isBuiltIn = true
                )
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
                    isBuiltIn = true
                )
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
                permissions = listOf(ExtensionPermission.NETWORK_HTTPS)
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
                permissions = listOf(ExtensionPermission.NETWORK_HTTPS)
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
                permissions = listOf(ExtensionPermission.NETWORK_HTTPS)
            )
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
                    isAiGenerated = false
                )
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
                        lastReadAt = existing.lastReadAt,
                        addedAt = existing.addedAt
                    )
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

    suspend fun loadChaptersForMedia(media: MediaItemEntity): Result<List<ChapterEntity>> {
        return when {
            media.sourceId == "source_mangadex" -> {
                discoveryClient.fetchMangaDexChapters(media.id).onSuccess { chapters ->
                    dao.upsertChapters(chapters)
                }
            }
            media.sourceId == "source_gutendex" -> {
                discoveryClient.fetchGutendexNovelChapters(media).onSuccess { chapters ->
                    dao.upsertChapters(chapters)
                }
            }
            media.sourceId == "source_anilist" -> {
                val count = media.unreadCount.coerceIn(1, 24)
                val episodes = (1..count).map { num ->
                    ChapterEntity(
                        id = "${media.id}_ep_$num",
                        mediaId = media.id,
                        chapterNumber = num.toFloat(),
                        title = "Episode $num",
                        contentUrlOrPath = media.externalUrl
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
            else -> Result.success(emptyList())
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
        positionLabel: String
    ) {
        val now = System.currentTimeMillis()
        dao.markChapterProgress(chapter.id, isRead = true, lastPosition = position)
        dao.updateReadProgress(media.id, now, unreadCount = (media.unreadCount - 1).coerceAtLeast(0))
        dao.upsertHistory(
            HistoryEntryEntity(
                mediaId = media.id,
                mediaTitle = media.title,
                mediaType = media.mediaType,
                coverUrl = media.coverUrl,
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                positionLabel = positionLabel,
                accessedAt = now
            )
        )
    }

    suspend fun saveChapterPosition(chapterId: String, position: Long) {
        dao.saveChapterPosition(chapterId, position)
    }

    suspend fun saveBookmark(bookmark: BookmarkEntity) = dao.upsertBookmark(bookmark)
    suspend fun deleteBookmark(id: String) = dao.deleteBookmark(id)

    suspend fun queueChapterDownload(media: MediaItemEntity, chapter: ChapterEntity) {
        val taskId = "dl_${chapter.id}_${UUID.randomUUID().toString().take(6)}"
        val task = DownloadTaskEntity(
            id = taskId,
            mediaId = media.id,
            mediaTitle = media.title,
            chapterId = chapter.id,
            chapterTitle = chapter.title,
            mediaType = media.mediaType,
            status = DownloadStatus.DOWNLOADING,
            progressPercent = 15
        )
        dao.upsertDownload(task)

        try {
            when (media.mediaType) {
                MediaType.MANGA -> {
                    val pages = getMangaChapterPages(chapter).getOrThrow()
                    dao.upsertDownload(task.copy(progressPercent = 70))
                    dao.upsertChapter(
                        chapter.copy(
                            pageUrlsJson = discoveryClient.encodePageUrls(pages),
                            isDownloaded = true
                        )
                    )
                }
                MediaType.NOVEL -> {
                    if (chapter.textContent.isBlank() && media.sourceId == "source_gutendex") {
                        discoveryClient.fetchGutendexNovelChapters(media).getOrThrow()
                    }
                    dao.setChapterDownloaded(chapter.id, true)
                }
                MediaType.ANIME -> {
                    delay(250)
                    dao.setChapterDownloaded(chapter.id, true)
                }
            }
            dao.upsertDownload(task.copy(status = DownloadStatus.COMPLETED, progressPercent = 100))
        } catch (e: Exception) {
            dao.upsertDownload(
                task.copy(
                    status = DownloadStatus.FAILED,
                    progressPercent = 0,
                    errorMessage = e.localizedMessage ?: "Download failed"
                )
            )
        }
    }

    suspend fun deleteDownload(id: String) = dao.deleteDownload(id)
    suspend fun clearCompletedDownloads() = dao.clearCompletedDownloads()
    suspend fun deleteHistoryEntry(mediaId: String) = dao.deleteHistoryEntry(mediaId)
    suspend fun clearHistory() = dao.clearHistory()

    suspend fun saveGlossaryEntry(entry: GlossaryEntryEntity) = dao.upsertGlossary(entry)
    suspend fun deleteGlossaryEntry(id: Long) = dao.deleteGlossary(id)
    suspend fun getGlossarySnapshot(): List<GlossaryEntryEntity> = dao.getGlossarySnapshot()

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
                isAiGenerated = manifest.isAiGenerated
            )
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
        query: String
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
    suspend fun updateChapterVideoStream(chapterId: String, streamUrl: String) {
        val ch = dao.getChapterById(chapterId) ?: return
        dao.upsertChapter(ch.copy(videoStreamUrl = streamUrl))
    }
}

