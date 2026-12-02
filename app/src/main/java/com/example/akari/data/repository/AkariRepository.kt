package com.example.akari.data.repository

import com.example.akari.data.local.AkariDao
import com.example.akari.data.local.AppPreferences
import com.example.akari.data.local.CategoryEntity
import com.example.akari.data.local.DownloadEntity
import com.example.akari.data.local.HistoryEntity
import com.example.akari.data.local.MangaCategoryCrossRef
import com.example.akari.data.local.TrackEntity
import com.example.akari.data.local.toDomain
import com.example.akari.data.local.toEntity
import com.example.akari.data.model.BackupPayload
import com.example.akari.data.model.Category
import com.example.akari.data.model.Chapter
import com.example.akari.data.model.DownloadQueueItem
import com.example.akari.data.model.DownloadStatus
import com.example.akari.data.model.ExtensionContentType
import com.example.akari.data.model.ExtensionEcosystem
import com.example.akari.data.model.HistoryEntry
import com.example.akari.data.model.LibraryStats
import com.example.akari.data.model.Manga
import com.example.akari.data.model.MangaWithStats
import com.example.akari.data.model.RepositoryTrust
import com.example.akari.data.model.SourceInfo
import com.example.akari.data.model.TrackEntry
import com.example.akari.data.model.TrackStatus
import com.example.akari.data.model.UniversalRepository
import com.example.akari.data.model.UniversalRepositoryManifest
import com.example.akari.data.model.UpdateItem
import com.example.akari.data.remote.MangaDexClient
import com.example.akari.data.remote.UniversalRepositoryClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class AkariRepository(
    private val dao: AkariDao,
    val preferences: AppPreferences,
    private val mangaDexClient: MangaDexClient,
    private val universalRepoClient: UniversalRepositoryClient,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    val libraryMangaWithStats: Flow<List<MangaWithStats>> = combine(
        dao.observeLibraryManga(),
        dao.observeAllChapters(),
        dao.observeHistory(),
        dao.observeMangaCategories(),
    ) { mangaList, chapters, history, refs ->
        val chaptersByManga = chapters.groupBy { it.mangaId }
        val historyByManga = history.associateBy { it.mangaId }
        val categoriesByManga = refs.groupBy({ it.mangaId }, { it.categoryId })

        mangaList.map { entity ->
            val mChapters = chaptersByManga[entity.id].orEmpty()
            MangaWithStats(
                manga = entity.toDomain(),
                totalChapters = mChapters.size,
                unreadCount = mChapters.count { !it.read },
                downloadedCount = mChapters.count { it.downloadStatus == DownloadStatus.DOWNLOADED.code },
                lastReadAt = historyByManga[entity.id]?.readAt ?: 0L,
                categoryIds = categoriesByManga[entity.id].orEmpty(),
            )
        }
    }

    val categories: Flow<List<Category>> = dao.observeCategories().map { list ->
        list.map { it.toDomain() }
    }

    val recentUpdates: Flow<List<UpdateItem>> = combine(
        dao.observeRecentUpdates(),
        dao.observeLibraryManga(),
    ) { chapters, library ->
        val mangaMap = library.associateBy { it.id }
        chapters.mapNotNull { ch ->
            val manga = mangaMap[ch.mangaId] ?: return@mapNotNull null
            UpdateItem(chapter = ch.toDomain(), manga = manga.toDomain())
        }
    }

    val historyEntries: Flow<List<HistoryEntry>> = combine(
        dao.observeHistory(),
        dao.observeLibraryManga(),
        dao.observeAllChapters(),
    ) { historyList, _, allChapters ->
        val chapterMap = allChapters.associateBy { it.id }
        historyList.mapNotNull { h ->
            val mangaEntity = dao.getMangaById(h.mangaId) ?: return@mapNotNull null
            val chapterEntity = chapterMap[h.chapterId] ?: return@mapNotNull null
            HistoryEntry(
                historyId = h.id,
                manga = mangaEntity.toDomain(),
                chapter = chapterEntity.toDomain(),
                readAt = h.readAt,
                pageReached = h.pageReached,
            )
        }
    }

    val downloadQueue: Flow<List<DownloadQueueItem>> = combine(
        dao.observeDownloads(),
        dao.observeAllChapters(),
    ) { downloads, chapters ->
        val chapterMap = chapters.associateBy { it.id }
        downloads.mapNotNull { d ->
            val ch = chapterMap[d.chapterId]?.toDomain() ?: return@mapNotNull null
            val manga = dao.getMangaById(d.mangaId)?.toDomain() ?: return@mapNotNull null
            DownloadQueueItem(
                id = d.id,
                manga = manga,
                chapter = ch,
                progress = d.progress,
                status = DownloadStatus.fromCode(d.status),
            )
        }
    }

    val libraryStats: Flow<LibraryStats> = combine(
        dao.observeLibraryManga(),
        dao.observeAllChapters(),
        dao.observeAllTracks(),
    ) { library, chapters, tracks ->
        val libraryIds = library.map { it.id }.toSet()
        val libraryChapters = chapters.filter { it.mangaId in libraryIds }
        LibraryStats(
            libraryCount = library.size,
            totalChapters = libraryChapters.size,
            readChapters = libraryChapters.count { it.read },
            downloadedChapters = libraryChapters.count { it.downloadStatus == DownloadStatus.DOWNLOADED.code },
            trackedSeries = tracks.map { it.mangaId }.distinct().size,
            completedSeries = tracks.count { it.status == TrackStatus.COMPLETED.code },
            totalPagesRead = libraryChapters.sumOf { ch ->
                if (ch.read) ch.totalPages.coerceAtLeast(1) else ch.lastPageRead
            },
        )
    }

    val sources: Flow<List<SourceInfo>> = combine(
        preferences.pinnedSources,
        preferences.disabledSources,
    ) { pinned, disabled ->
        listOf(
            SourceInfo(
                id = MangaDexClient.SOURCE_ID,
                name = MangaDexClient.SOURCE_NAME,
                language = "en",
                description = "Live MangaDex public catalogue & chapter reader",
                isLocal = false,
                supportsLatest = true,
                isPinned = MangaDexClient.SOURCE_ID in pinned,
                isEnabled = MangaDexClient.SOURCE_ID !in disabled,
            ),
            SourceInfo(
                id = "local",
                name = "Local Source",
                language = "local",
                description = "On-device offline archive & bundled chapters",
                isLocal = true,
                supportsLatest = false,
                isPinned = "local" in pinned,
                isEnabled = "local" !in disabled,
            ),
        )
    }

    fun observeManga(mangaId: Long): Flow<Manga?> = dao.observeMangaById(mangaId).map { it?.toDomain() }

    fun observeChapters(mangaId: Long): Flow<List<Chapter>> =
        dao.observeChaptersForManga(mangaId).map { list -> list.map { it.toDomain() } }

    fun observeMangaCategoryIds(mangaId: Long): Flow<List<Long>> =
        dao.observeMangaCategories().map { refs ->
            refs.filter { it.mangaId == mangaId }.map { it.categoryId }
        }

    fun observeTracks(mangaId: Long): Flow<List<TrackEntry>> =
        dao.observeTracksForManga(mangaId).map { list -> list.map { it.toDomain() } }

    fun observeLocalSourceManga(): Flow<List<Manga>> =
        dao.observeMangaBySource("local").map { list -> list.map { it.toDomain() } }

    suspend fun browseSource(
        sourceId: String,
        query: String? = null,
        latest: Boolean = false,
    ): Result<List<Manga>> {
        return when (sourceId) {
            "local" -> {
                val localList = dao.getLibraryMangaList().filter { it.sourceId == "local" }.map { it.toDomain() }
                val filtered = if (query.isNullOrBlank()) {
                    localList
                } else {
                    localList.filter { it.title.contains(query, ignoreCase = true) }
                }
                Result.success(filtered)
            }
            MangaDexClient.SOURCE_ID -> {
                mangaDexClient.fetchMangaList(
                    query = query,
                    sortByLatest = latest,
                    includeNsfw = preferences.universalSettings.value.showNsfwSources,
                )
            }
            else -> Result.success(emptyList())
        }
    }

    suspend fun ensureMangaSavedAndOpen(remoteManga: Manga): Long {
        val existing = dao.getMangaBySourceAndUrl(remoteManga.sourceId, remoteManga.remoteUrl)
        if (existing != null) return existing.id
        val insertedId = dao.insertManga(remoteManga.toEntity())
        return if (insertedId > 0) insertedId else {
            dao.getMangaBySourceAndUrl(remoteManga.sourceId, remoteManga.remoteUrl)?.id ?: 0L
        }
    }

    suspend fun refreshMangaChapters(mangaId: Long): Result<Int> {
        val manga = dao.getMangaById(mangaId) ?: return Result.failure(IllegalArgumentException("Manga not found"))
        if (manga.sourceId != MangaDexClient.SOURCE_ID) {
            return Result.success(0)
        }
        return mangaDexClient.fetchChapters(mangaId, manga.remoteUrl).map { remoteChapters ->
            var added = 0
            remoteChapters.forEach { ch ->
                val existing = dao.getChapterByMangaAndUrl(mangaId, ch.remoteUrl)
                if (existing == null) {
                    val inserted = dao.insertChapter(ch.toEntity())
                    if (inserted > 0) added++
                }
            }
            dao.updateManga(manga.copy(lastUpdatedAt = System.currentTimeMillis()))
            added
        }
    }

    suspend fun refreshAllLibraryUpdates(): Result<Int> {
        val library = dao.getLibraryMangaList()
        var totalAdded = 0
        library.forEach { manga ->
            if (manga.sourceId == MangaDexClient.SOURCE_ID) {
                refreshMangaChapters(manga.id).onSuccess { totalAdded += it }
            }
        }
        return Result.success(totalAdded)
    }

    suspend fun toggleFavorite(mangaId: Long): Boolean {
        val manga = dao.getMangaById(mangaId) ?: return false
        val newFav = !manga.favorite
        dao.setFavorite(mangaId, newFav, if (newFav) System.currentTimeMillis() else 0L)
        if (newFav) {
            val cats = dao.getCategoriesList()
            if (cats.isNotEmpty() && dao.getCategoryIdsForManga(mangaId).isEmpty()) {
                dao.insertMangaCategoryCrossRef(MangaCategoryCrossRef(mangaId, cats.first().id))
            }
        }
        return newFav
    }

    suspend fun setMangaCategories(mangaId: Long, categoryIds: Set<Long>) {
        dao.clearMangaCategories(mangaId)
        categoryIds.forEach { catId ->
            dao.insertMangaCategoryCrossRef(MangaCategoryCrossRef(mangaId, catId))
        }
    }

    suspend fun updateMangaNotes(mangaId: Long, notes: String) {
        dao.updateNotes(mangaId, notes)
    }

    suspend fun updateMangaReadingMode(mangaId: Long, modeId: Int?) {
        dao.updateReadingMode(mangaId, modeId)
    }

    suspend fun toggleChapterSort(mangaId: Long) {
        val manga = dao.getMangaById(mangaId) ?: return
        dao.updateChapterSort(mangaId, !manga.sortDescending)
    }

    suspend fun setChaptersRead(chapterIds: List<Long>, read: Boolean) {
        if (chapterIds.isNotEmpty()) dao.setChaptersRead(chapterIds, read)
    }

    suspend fun setChaptersBookmarked(chapterIds: List<Long>, bookmarked: Boolean) {
        if (chapterIds.isNotEmpty()) dao.setChaptersBookmarked(chapterIds, bookmarked)
    }

    suspend fun markPreviousChaptersAsRead(mangaId: Long, targetChapterNumber: Float) {
        val all = dao.getChaptersForMangaAsc(mangaId)
        val ids = all.filter { it.chapterNumber < targetChapterNumber }.map { it.id }
        if (ids.isNotEmpty()) dao.setChaptersRead(ids, true)
    }

    suspend fun getChapterWithAdjacent(chapterId: Long): Triple<Chapter?, Chapter?, Chapter?> {
        val current = dao.getChapterById(chapterId)?.toDomain() ?: return Triple(null, null, null)
        val ordered = dao.getChaptersForMangaAsc(current.mangaId).map { it.toDomain() }
        val idx = ordered.indexOfFirst { it.id == chapterId }
        val prev = ordered.getOrNull(idx - 1)
        val next = ordered.getOrNull(idx + 1)
        return Triple(current, prev, next)
    }

    suspend fun loadChapterPages(chapter: Chapter, manga: Manga): Result<List<String>> {
        if (manga.sourceId == "local" || chapter.remoteUrl.startsWith("local://")) {
            val count = chapter.totalPages.coerceAtLeast(6)
            return Result.success((1..count).map { page -> "${chapter.remoteUrl}/page/$page" })
        }
        return mangaDexClient.fetchChapterPages(chapter.remoteUrl)
    }

    suspend fun recordReadingProgress(
        mangaId: Long,
        chapterId: Long,
        pageIndex: Int,
        totalPages: Int,
    ) {
        val isComplete = totalPages > 0 && pageIndex >= totalPages - 1
        dao.updateChapterProgress(
            chapterId = chapterId,
            page = pageIndex,
            read = isComplete,
            totalPages = totalPages,
        )
        if (!preferences.incognitoMode.value) {
            dao.upsertHistory(
                HistoryEntity(
                    mangaId = mangaId,
                    chapterId = chapterId,
                    readAt = System.currentTimeMillis(),
                    pageReached = pageIndex,
                ),
            )
        }
    }

    suspend fun deleteHistoryEntry(historyId: Long) = dao.deleteHistoryEntry(historyId)

    suspend fun clearAllHistory() = dao.clearAllHistory()

    // Categories CRUD
    suspend fun createCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val existing = dao.getCategoriesList()
        dao.insertCategory(CategoryEntity(name = trimmed, orderIndex = existing.size))
    }

    suspend fun renameCategory(category: Category, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        dao.updateCategory(CategoryEntity(id = category.id, name = trimmed, orderIndex = category.orderIndex))
    }

    suspend fun deleteCategory(categoryId: Long) = dao.deleteCategory(categoryId)

    // Tracking CRUD
    suspend fun upsertTrack(track: TrackEntry) {
        dao.upsertTrack(
            TrackEntity(
                id = track.id,
                mangaId = track.mangaId,
                trackerId = track.trackerId,
                title = track.title,
                lastChapterRead = track.lastChapterRead,
                totalChapters = track.totalChapters,
                status = track.status,
                score = track.score,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun removeTrack(mangaId: Long, trackerId: Long) = dao.deleteTrack(mangaId, trackerId)

    // Downloads
    fun enqueueDownload(chapter: Chapter) {
        scope.launch {
            dao.updateChapterDownload(chapter.id, DownloadStatus.QUEUED.code, chapter.totalPages.coerceAtLeast(6))
            dao.upsertDownload(
                DownloadEntity(
                    mangaId = chapter.mangaId,
                    chapterId = chapter.id,
                    progress = 0,
                    status = DownloadStatus.QUEUED.code,
                ),
            )
            delay(150)
            dao.updateChapterDownload(chapter.id, DownloadStatus.DOWNLOADING.code, chapter.totalPages.coerceAtLeast(6))
            for (step in listOf(25, 55, 85, 100)) {
                dao.updateDownloadProgress(chapter.id, step, DownloadStatus.DOWNLOADING.code)
                delay(180)
            }
            val pageCount = if (chapter.remoteUrl.startsWith("local://")) {
                chapter.totalPages.coerceAtLeast(6)
            } else {
                mangaDexClient.fetchChapterPages(chapter.remoteUrl).getOrNull()?.size ?: chapter.totalPages.coerceAtLeast(1)
            }
            dao.updateChapterDownload(chapter.id, DownloadStatus.DOWNLOADED.code, pageCount)
            dao.deleteDownloadByChapter(chapter.id)
        }
    }

    suspend fun deleteDownloadedChapters(chapterIds: List<Long>) {
        if (chapterIds.isEmpty()) return
        dao.resetChapterDownloads(chapterIds, DownloadStatus.NOT_DOWNLOADED.code)
        chapterIds.forEach { dao.deleteDownloadByChapter(it) }
    }

    suspend fun clearDownloadQueue() = dao.clearDownloads()

    // Universal Repositories
    fun addUniversalRepository(
        name: String,
        indexUrl: String,
        catalogueUrl: String? = null,
    ): Result<UniversalRepository> {
        val cleanName = name.trim()
        val cleanUrl = indexUrl.trim()
        val id = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "repo-${System.currentTimeMillis()}" }
        val manifest = UniversalRepositoryManifest(
            id = id,
            name = cleanName,
            indexUrl = cleanUrl,
            ecosystems = setOf(ExtensionEcosystem.MIHON, ExtensionEcosystem.WEB_API),
            contentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
            extensionCatalogueUrl = catalogueUrl?.trim()?.takeIf { it.isNotEmpty() },
        )
        val issues = manifest.validate()
        if (issues.isNotEmpty()) {
            return Result.failure(IllegalArgumentException(issues.joinToString { it.message }))
        }
        val current = preferences.universalRepositories.value
        if (current.any { it.manifest.indexUrl.equals(cleanUrl, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Repository URL already exists"))
        }
        val repo = UniversalRepository(manifest = manifest, trust = RepositoryTrust.UNVERIFIED, enabled = false)
        preferences.saveUniversalRepositories(current + repo)
        return Result.success(repo)
    }

    fun trustRepository(repoId: String) {
        val updated = preferences.universalRepositories.value.map { repo ->
            if (repo.id == repoId && repo.trust != RepositoryTrust.REVOKED) {
                repo.copy(trust = RepositoryTrust.USER_TRUSTED, enabled = true)
            } else {
                repo
            }
        }
        preferences.saveUniversalRepositories(updated)
    }

    fun revokeRepository(repoId: String) {
        val updated = preferences.universalRepositories.value.map { repo ->
            if (repo.id == repoId) repo.copy(trust = RepositoryTrust.REVOKED, enabled = false) else repo
        }
        preferences.saveUniversalRepositories(updated)
    }

    fun setRepositoryEnabled(repoId: String, enabled: Boolean) {
        val updated = preferences.universalRepositories.value.map { repo ->
            if (repo.id == repoId) {
                val canEnable = repo.trust == RepositoryTrust.USER_TRUSTED || repo.trust == RepositoryTrust.SIGNATURE_VERIFIED
                repo.copy(enabled = enabled && canEnable)
            } else {
                repo
            }
        }
        preferences.saveUniversalRepositories(updated)
    }

    fun removeRepository(repoId: String) {
        preferences.saveUniversalRepositories(preferences.universalRepositories.value.filterNot { it.id == repoId })
    }

    suspend fun syncRepositoryMetadata(repoId: String): Result<Int> {
        val repo = preferences.universalRepositories.value.firstOrNull { it.id == repoId }
            ?: return Result.failure(IllegalArgumentException("Repository not found"))
        if (!repo.isTrustedAndEnabled) {
            return Result.failure(IllegalStateException("Trust and enable this repository before syncing"))
        }
        val maxBytes = preferences.universalSettings.value.maxSyncDocumentKb * 1024
        val targetCatalogue = repo.manifest.extensionCatalogueUrl ?: repo.manifest.indexUrl
        return universalRepoClient.fetchCatalogue(targetCatalogue, repo.id, maxBytes).fold(
            onSuccess = { extensions ->
                val updated = preferences.universalRepositories.value.map {
                    if (it.id == repoId) {
                        it.copy(extensions = extensions, lastSyncedAtEpochMillis = System.currentTimeMillis())
                    } else {
                        it
                    }
                }
                preferences.saveUniversalRepositories(updated)
                Result.success(extensions.size)
            },
            onFailure = {
                // Fallback: try parsing as repository index document
                universalRepoClient.fetchIndex(repo.manifest.indexUrl, maxBytes).map { discovered ->
                    val existing = preferences.universalRepositories.value.toMutableList()
                    var added = 0
                    discovered.forEach { manifest ->
                        if (existing.none { it.manifest.indexUrl.equals(manifest.indexUrl, ignoreCase = true) }) {
                            existing += UniversalRepository(manifest = manifest, trust = RepositoryTrust.UNVERIFIED, enabled = false)
                            added++
                        }
                    }
                    preferences.saveUniversalRepositories(existing)
                    added
                }
            },
        )
    }

    // Backup & Restore JSON
    suspend fun exportBackupJson(): String {
        val categories = dao.getCategoriesList().map { it.toDomain() }
        val library = dao.getLibraryMangaList().map { it.toDomain() }
        val chapters = library.flatMap { dao.getChaptersForMangaAsc(it.id).map { c -> c.toDomain() } }
        val tracks = dao.getAllTracksList().map { it.toDomain() }
        return json.encodeToString(
            BackupPayload(
                categories = categories,
                manga = library,
                chapters = chapters,
                tracks = tracks,
            ),
        )
    }

    suspend fun importBackupJson(rawJson: String): Result<Int> = runCatching {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        var restoredManga = 0
        payload.categories.forEach { cat ->
            dao.insertCategory(CategoryEntity(name = cat.name, orderIndex = cat.orderIndex))
        }
        payload.manga.forEach { m ->
            val existing = dao.getMangaBySourceAndUrl(m.sourceId, m.remoteUrl)
            val mangaId = if (existing != null) {
                dao.setFavorite(existing.id, true, m.addedAt.takeIf { it > 0 } ?: System.currentTimeMillis())
                existing.id
            } else {
                dao.insertManga(m.copy(id = 0L, favorite = true).toEntity())
            }
            if (mangaId > 0) {
                restoredManga++
                payload.chapters.filter { it.mangaId == m.id }.forEach { ch ->
                    dao.insertChapter(ch.copy(id = 0L, mangaId = mangaId).toEntity())
                }
                payload.tracks.filter { it.mangaId == m.id }.forEach { tr ->
                    dao.upsertTrack(
                        TrackEntity(
                            mangaId = mangaId,
                            trackerId = tr.trackerId,
                            title = tr.title,
                            lastChapterRead = tr.lastChapterRead,
                            totalChapters = tr.totalChapters,
                            status = tr.status,
                            score = tr.score,
                            updatedAt = tr.updatedAt,
                        ),
                    )
                }
            }
        }
        restoredManga
    }
}
