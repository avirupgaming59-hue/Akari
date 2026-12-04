package com.akari.reader.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.CategoryEntity
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.DatabaseSeeder
import com.akari.reader.data.local.DownloadEntity
import com.akari.reader.data.local.EcosystemVerificationEntity
import com.akari.reader.data.local.GlossaryEntity
import com.akari.reader.data.local.HistoryEntity
import com.akari.reader.data.local.HistoryWithManga
import com.akari.reader.data.local.InstalledExtensionEntity
import com.akari.reader.data.local.MangaCategoryCrossRef
import com.akari.reader.data.local.MangaEntity
import com.akari.reader.data.local.MangaWithDetails
import com.akari.reader.data.local.TrackEntity
import com.akari.reader.data.local.UpdateItem
import com.akari.reader.data.model.AiWorkspaceConfig
import com.akari.reader.data.model.AppThemeId
import com.akari.reader.data.model.CompatibilityLevel
import com.akari.reader.data.model.ContentFormat
import com.akari.reader.data.model.DownloadStatus
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.LibraryDisplayMode
import com.akari.reader.data.model.LibrarySortMode
import com.akari.reader.data.model.MangaStatus
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.RepositoryTrust
import com.akari.reader.data.model.SourceInfo
import com.akari.reader.data.model.ThemeMode
import com.akari.reader.data.model.TrackReadingStatus
import com.akari.reader.data.model.TrackerService
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.data.model.UniversalRepositoryManifest
import com.akari.reader.data.network.AiCallResult
import com.akari.reader.data.network.AiEndpointClient
import com.akari.reader.data.network.UniversalRepositoryClient
import com.akari.reader.data.preferences.AkariPreferences
import com.akari.reader.data.preferences.AkariSettingsSnapshot
import com.akari.reader.ecosystem.AkariUniversalEcosystemManager
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemHealthSnapshot
import com.akari.reader.ecosystem.EcosystemMediaItem
import com.akari.reader.ecosystem.EcosystemPage
import com.akari.reader.ecosystem.EcosystemVideoStream
import com.akari.reader.ecosystem.InstalledExtensionState
import com.akari.reader.ecosystem.PersistedVerificationRecord
import com.akari.reader.ecosystem.VerificationEvidence
import com.akari.reader.ecosystem.VerificationType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.util.zip.ZipInputStream

class AkariRepository(
    private val context: Context,
    private val db: AkariDatabase,
    val prefs: AkariPreferences,
    private val repoClient: UniversalRepositoryClient = UniversalRepositoryClient(),
    private val aiClient: AiEndpointClient = AiEndpointClient(),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    @Volatile
    var lastResolvedAnimeStreams: List<EcosystemVideoStream> = emptyList()

    val ecosystemManager: AkariUniversalEcosystemManager = AkariUniversalEcosystemManager(
        repoHttpClient = repoClient,
        onPersistConfig = { eco, config ->
            prefs.saveEcosystemConfig(eco.stableId, config)
        },
        onPersistExtension = { state ->
            db.installedExtensionDao().upsert(state.toEntity())
        },
        onDeleteExtension = { extensionId ->
            db.installedExtensionDao().deleteById(extensionId)
        },
        onPersistVerification = { snapshot ->
            snapshot.toVerificationEntity()?.let { db.ecosystemVerificationDao().upsert(it) }
        },
    )

    private val initJob = scope.launch {
        hydrateEcosystemState()
    }

    suspend fun awaitInitialized() {
        initJob.join()
    }

    suspend fun hydrateEcosystemState() {
        DatabaseSeeder.seedIfEmpty(db, prefs)
        val snap = prefs.settingsFlow.first()
        ecosystemManager.loadSavedConfigs(snap.ecosystemConfigs)
        val savedExtensions = db.installedExtensionDao().getAll().mapNotNull { it.toDomainState() }
        val savedVerifications = db.ecosystemVerificationDao().getAll().mapNotNull { it.toPersistedRecord() }
        ecosystemManager.hydratePersistedState(savedExtensions, savedVerifications)
        ecosystemManager.syncRepositoriesSnapshot(snap.universalRepositories)
    }

    val settingsFlow: Flow<AkariSettingsSnapshot> = prefs.settingsFlow
    val aiApiKeyFlow: Flow<String> = prefs.aiApiKeyFlow

    fun observeLibrary(): Flow<List<MangaWithDetails>> = db.mangaDao().observeLibraryWithDetails()
    fun observeAllCatalog(): Flow<List<MangaWithDetails>> = db.mangaDao().observeAllMangasWithDetails()
    fun observeMangaDetails(mangaId: Long): Flow<MangaWithDetails?> = db.mangaDao().observeMangaWithDetails(mangaId)
    fun observeChapters(mangaId: Long): Flow<List<ChapterEntity>> = db.chapterDao().observeForManga(mangaId)
    fun observeCategories(): Flow<List<CategoryEntity>> = db.categoryDao().observeAll()
    fun observeUpdates(): Flow<List<UpdateItem>> = db.chapterDao().observeRecentLibraryUpdates()
    fun observeHistory(): Flow<List<HistoryWithManga>> = db.historyDao().observeHistory()
    fun observeTracks(mangaId: Long): Flow<List<TrackEntity>> = db.trackDao().observeForManga(mangaId)
    fun observeAllTracks(): Flow<List<TrackEntity>> = db.trackDao().observeAll()
    fun observeDownloads(): Flow<List<DownloadEntity>> = db.downloadDao().observeQueue()
    fun observeGlossary(): Flow<List<GlossaryEntity>> = db.glossaryDao().observeAll()

    fun observeSources(): Flow<List<SourceInfo>> = combineSources()

    private fun combineSources(): Flow<List<SourceInfo>> =
        kotlinx.coroutines.flow.combine(
            db.mangaDao().observeAllMangasWithDetails(),
            prefs.settingsFlow,
            ecosystemManager.ecosystemSummariesFlow,
        ) { mangas, settings, ecosystemSummaries ->
            val pinned = settings.pinnedSourceIds
            val localCount = mangas.count { it.manga.sourceId == 0L }
            val showcaseCount = mangas.count { it.manga.sourceId == 1001L }
            val inkwellCount = mangas.count { it.manga.sourceId == 1002L }

            val base = listOf(
                SourceInfo(
                    id = 0L,
                    name = "Local Source",
                    lang = "other",
                    description = "Import CBZ, ZIP, or TXT chapters from device storage",
                    contentFormat = ContentFormat.MANGA,
                    isLocal = true,
                    isPinned = 0L in pinned,
                    titleCount = localCount,
                ),
                SourceInfo(
                    id = 1001L,
                    name = "Akari Showcase",
                    lang = "en",
                    description = "Bundled illustrated manga & webtoon sample catalog",
                    contentFormat = ContentFormat.MANGA,
                    isLocal = false,
                    isPinned = 1001L in pinned,
                    titleCount = showcaseCount,
                ),
                SourceInfo(
                    id = 1002L,
                    name = "Inkwell Press",
                    lang = "en",
                    description = "Independent mystery & supernatural serialization",
                    contentFormat = ContentFormat.MANGA,
                    isLocal = false,
                    isPinned = 1002L in pinned,
                    titleCount = inkwellCount,
                ),
            )

            val ecosystemSources = ecosystemSummaries
                .filter { summary ->
                    summary.installedExtensions.any { it.enabled } ||
                        summary.config.hasConfiguredEndpoint ||
                        summary.stage.isFullyCompatible
                }
                .map { summary ->
                    val eco = summary.descriptor.ecosystem
                    val sid = 2000L + eco.ordinal
                    val primaryFormat = when {
                        ExtensionContentType.NOVEL in summary.descriptor.supportedContentTypes ||
                            ExtensionContentType.LIGHT_NOVEL in summary.descriptor.supportedContentTypes -> ContentFormat.NOVEL
                        ExtensionContentType.WEBTOON in summary.descriptor.supportedContentTypes -> ContentFormat.WEBTOON
                        ExtensionContentType.COMIC in summary.descriptor.supportedContentTypes -> ContentFormat.COMIC
                        else -> ContentFormat.MANGA
                    }
                    val enabledCount = summary.installedExtensions.count { it.enabled }
                    val detailParts = buildList {
                        add(summary.stage.label)
                        if (enabledCount > 0) add("$enabledCount enabled ext")
                        if (summary.config.hasConfiguredEndpoint) add("configured")
                        add(summary.descriptor.sourceProtocol)
                    }
                    SourceInfo(
                        id = sid,
                        name = eco.label,
                        lang = summary.config.languageFilter.ifBlank { "en" },
                        description = detailParts.joinToString(" • "),
                        contentFormat = primaryFormat,
                        isLocal = false,
                        isPinned = sid in pinned,
                        titleCount = mangas.count { it.manga.sourceId == sid },
                        ecosystemStableId = eco.stableId,
                    )
                }

            (base + ecosystemSources).sortedByDescending { it.isPinned }
        }

    suspend fun toggleFavorite(mangaId: Long, inLibrary: Boolean) {
        db.mangaDao().setFavorite(
            mangaId = mangaId,
            inLibrary = inLibrary,
            favoriteAt = if (inLibrary) System.currentTimeMillis() else null,
        )
    }

    suspend fun removeMangasFromLibrary(mangaIds: List<Long>) {
        mangaIds.forEach { id ->
            db.mangaDao().setFavorite(id, inLibrary = false, favoriteAt = null)
        }
    }

    suspend fun updateNotes(mangaId: Long, notes: String) = db.mangaDao().updateNotes(mangaId, notes)
    suspend fun updateMangaReadingMode(mangaId: Long, mode: ReadingMode) = db.mangaDao().updateReadingMode(mangaId, mode)

    suspend fun assignCategories(mangaIds: List<Long>, categoryIds: List<Long>) {
        db.categoryDao().clearMangasCategories(mangaIds)
        mangaIds.forEach { mangaId ->
            categoryIds.forEach { categoryId ->
                db.categoryDao().insertCrossRef(MangaCategoryCrossRef(mangaId, categoryId))
            }
        }
    }

    suspend fun createCategory(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        val existing = db.categoryDao().getAll()
        if (existing.any { it.name.equals(trimmed, ignoreCase = true) }) return false
        db.categoryDao().insert(CategoryEntity(name = trimmed, sortOrder = existing.size))
        return true
    }

    suspend fun renameCategory(category: CategoryEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            db.categoryDao().update(category.copy(name = trimmed))
        }
    }

    suspend fun deleteCategory(categoryId: Long) = db.categoryDao().deleteById(categoryId)

    suspend fun reorderCategory(category: CategoryEntity, moveUp: Boolean) {
        val list = db.categoryDao().getAll().toMutableList()
        val idx = list.indexOfFirst { it.id == category.id }
        if (idx < 0) return
        val target = if (moveUp) idx - 1 else idx + 1
        if (target !in list.indices) return
        val swapped = list[target]
        list[target] = list[idx]
        list[idx] = swapped
        list.forEachIndexed { index, entity ->
            db.categoryDao().update(entity.copy(sortOrder = index))
        }
    }

    suspend fun setChaptersRead(chapterIds: List<Long>, read: Boolean) {
        if (chapterIds.isNotEmpty()) db.chapterDao().setRead(chapterIds, read)
    }

    suspend fun setChaptersBookmarked(chapterIds: List<Long>, bookmarked: Boolean) {
        if (chapterIds.isNotEmpty()) db.chapterDao().setBookmarked(chapterIds, bookmarked)
    }

    suspend fun recordReadingProgress(
        mangaId: Long,
        chapterId: Long,
        pageIndex: Int,
        markRead: Boolean,
        elapsedMs: Long = 0L,
    ) {
        db.chapterDao().updateProgress(chapterId, pageIndex, markRead)
        val settings = prefs.settingsFlow.first()
        if (!settings.incognitoMode) {
            val prev = db.historyDao().getByChapterId(chapterId)
            db.historyDao().upsert(
                HistoryEntity(
                    id = prev?.id ?: 0L,
                    mangaId = mangaId,
                    chapterId = chapterId,
                    readAt = System.currentTimeMillis(),
                    readDurationMs = (prev?.readDurationMs ?: 0L) + elapsedMs,
                ),
            )
        }
    }

    suspend fun deleteHistoryItem(historyId: Long) = db.historyDao().deleteById(historyId)
    suspend fun clearAllHistory() = db.historyDao().clearAll()

    suspend fun upsertTrack(
        mangaId: Long,
        tracker: TrackerService,
        remoteTitle: String,
        status: TrackReadingStatus,
        lastChapterRead: Float,
        totalChapters: Int,
        score: Float,
    ) {
        val existing = db.trackDao().observeForManga(mangaId).first().firstOrNull { it.tracker == tracker }
        db.trackDao().upsert(
            TrackEntity(
                id = existing?.id ?: 0L,
                mangaId = mangaId,
                tracker = tracker,
                remoteTitle = remoteTitle,
                status = status,
                lastChapterRead = lastChapterRead,
                totalChapters = totalChapters,
                score = score,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteTrack(trackId: Long) = db.trackDao().deleteById(trackId)

    suspend fun enqueueDownloads(manga: MangaEntity, chapters: List<ChapterEntity>) {
        chapters.filter { !it.downloaded }.forEach { ch ->
            val downloadId = db.downloadDao().insert(
                DownloadEntity(
                    mangaId = manga.id,
                    chapterId = ch.id,
                    mangaTitle = manga.title,
                    chapterName = ch.name,
                    status = DownloadStatus.QUEUED,
                    progress = 0,
                    totalPages = ch.totalPages.coerceAtLeast(1),
                ),
            )
            processDownload(downloadId, ch.id, ch.totalPages.coerceAtLeast(1))
        }
    }

    private fun processDownload(downloadId: Long, chapterId: Long, totalPages: Int) {
        scope.launch {
            db.downloadDao().updateProgress(downloadId, DownloadStatus.DOWNLOADING, 0)
            for (p in 1..totalPages) {
                delay(220L)
                val stillExists = db.downloadDao().getPending().any { it.id == downloadId }
                if (!stillExists) return@launch
                db.downloadDao().updateProgress(downloadId, DownloadStatus.DOWNLOADING, p)
            }
            db.downloadDao().updateProgress(downloadId, DownloadStatus.COMPLETED, totalPages)
            db.chapterDao().setDownloaded(listOf(chapterId), true)
        }
    }

    suspend fun deleteDownloadedChapters(chapterIds: List<Long>) {
        if (chapterIds.isNotEmpty()) db.chapterDao().setDownloaded(chapterIds, false)
    }

    suspend fun cancelDownload(downloadId: Long) = db.downloadDao().deleteById(downloadId)
    suspend fun clearDownloadQueue() = db.downloadDao().clearAll()

    suspend fun refreshLibraryUpdates(): Int = withContext(Dispatchers.IO) {
        val library = db.mangaDao().getAll().filter { it.inLibrary }
        var added = 0
        library.firstOrNull { !it.url.startsWith("local://") }?.let { manga ->
            val existing = db.chapterDao().getForMangaAscending(manga.id)
            val nextNum = (existing.maxOfOrNull { it.chapterNumber } ?: 0f) + 1f
            if (existing.size < 8) {
                db.chapterDao().insert(
                    ChapterEntity(
                        mangaId = manga.id,
                        url = "${manga.url}/ch-${nextNum.toInt()}",
                        name = "Chapter ${nextNum.toInt()}: New Release",
                        chapterNumber = nextNum,
                        scanlator = "Akari Editorial",
                        totalPages = 6,
                        dateUpload = System.currentTimeMillis(),
                        artworkStyle = manga.coverKey,
                    ),
                )
                added++
            }
        }
        added
    }

    suspend fun migrateMangaToSource(oldMangaId: Long, targetTitle: String, targetSourceName: String) {
        val existing = db.mangaDao().getById(oldMangaId) ?: return
        db.mangaDao().update(
            existing.copy(
                title = targetTitle.ifBlank { existing.title },
                sourceName = targetSourceName,
                lastUpdate = System.currentTimeMillis(),
            ),
        )
    }

    /**
     * Imports a user-selected CBZ, ZIP, or TXT file via Android SAF into app-private storage
     * as a Local Source manga entry without requesting broad storage permissions.
     */
    suspend fun importLocalArchiveUri(uri: Uri): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = resolveDisplayName(uri) ?: "Local_Import_${System.currentTimeMillis()}.cbz"
            val title = fileName.substringBeforeLast('.').replace('_', ' ').ifBlank { "Imported Volume" }
            val ext = fileName.substringAfterLast('.', "").lowercase()

            val targetDir = File(context.filesDir, "local_imports/${System.currentTimeMillis()}").apply { mkdirs() }

            if (ext == "txt" || ext == "md") {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read text file")
                val mangaId = db.mangaDao().insert(
                    MangaEntity(
                        sourceId = 0L,
                        sourceName = "Local Source",
                        url = "local://${targetDir.name}",
                        title = title,
                        author = "Local Author",
                        description = "Imported local text file ($fileName)",
                        genresCsv = "Local, Novel",
                        status = MangaStatus.COMPLETED,
                        coverKey = "slice",
                        inLibrary = true,
                        favoriteAt = System.currentTimeMillis(),
                        readingMode = ReadingMode.NOVEL_TEXT,
                        contentFormat = ContentFormat.NOVEL,
                    ),
                )
                db.chapterDao().insert(
                    ChapterEntity(
                        mangaId = mangaId,
                        url = "local://${targetDir.name}/ch-1",
                        name = fileName.substringBeforeLast('.'),
                        chapterNumber = 1f,
                        scanlator = "Local",
                        totalPages = 1,
                        downloaded = true,
                        textContent = text,
                    ),
                )
                mangaId
            } else {
                var extractedImages = 0
                var extractedBytes = 0L
                val maxExtractedBytes = 50L * 1024L * 1024L
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    ZipInputStream(stream).use { zip ->
                        var entry = zip.nextEntry
                        while (entry != null) {
                            val rawName = entry.name
                            if (rawName.contains("..") || rawName.startsWith("/") || rawName.startsWith("\\")) {
                                throw SecurityException("Unsafe archive entry path: $rawName")
                            }
                            val name = rawName.lowercase()
                            if (!entry.isDirectory && (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".webp"))) {
                                val outFile = File(targetDir, "page_${extractedImages.toString().padStart(4, '0')}.${name.substringAfterLast('.')}")
                                outFile.outputStream().use { out ->
                                    val buffer = ByteArray(8192)
                                    var read = zip.read(buffer)
                                    while (read != -1) {
                                        extractedBytes += read
                                        if (extractedBytes > maxExtractedBytes) {
                                            throw IllegalStateException("Local archive exceeds 50 MB extracted image limit")
                                        }
                                        out.write(buffer, 0, read)
                                        read = zip.read(buffer)
                                    }
                                }
                                extractedImages++
                            }
                            zip.closeEntry()
                            entry = zip.nextEntry
                        }
                    }
                } ?: error("Could not open archive")

                val pageCount = extractedImages.coerceAtLeast(6)
                val mangaId = db.mangaDao().insert(
                    MangaEntity(
                        sourceId = 0L,
                        sourceName = "Local Source",
                        url = "local://${targetDir.name}",
                        title = title,
                        author = "Local Archive",
                        description = "Imported local archive ($fileName, $extractedImages images)",
                        genresCsv = "Local, Manga",
                        status = MangaStatus.COMPLETED,
                        coverKey = if (extractedImages > 0) targetDir.absolutePath else "cyber",
                        inLibrary = true,
                        favoriteAt = System.currentTimeMillis(),
                        readingMode = ReadingMode.RIGHT_TO_LEFT,
                        contentFormat = ContentFormat.MANGA,
                    ),
                )
                db.chapterDao().insert(
                    ChapterEntity(
                        mangaId = mangaId,
                        url = "local://${targetDir.name}/ch-1",
                        name = "Chapter 1: $title",
                        chapterNumber = 1f,
                        scanlator = "Local CBZ",
                        totalPages = pageCount,
                        downloaded = true,
                        localArchivePath = if (extractedImages > 0) targetDir.absolutePath else null,
                    ),
                )
                mangaId
            }
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }

    // --- Backup & Restore ---

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val categories = db.categoryDao().getAll()
        val catNameById = categories.associate { it.id to it.name }
        val allMangas = db.mangaDao().observeAllMangasWithDetails().first()
        val allTracks = db.trackDao().observeAll().first().groupBy { it.mangaId }
        val glossary = db.glossaryDao().observeAll().first()

        val payload = AkariBackupPayload(
            categories = categories.map { BackupCategory(it.name, it.sortOrder) },
            mangas = allMangas.filter { it.manga.inLibrary }.map { details ->
                BackupManga(
                    sourceId = details.manga.sourceId,
                    sourceName = details.manga.sourceName,
                    url = details.manga.url,
                    title = details.manga.title,
                    author = details.manga.author,
                    artist = details.manga.artist,
                    description = details.manga.description,
                    genresCsv = details.manga.genresCsv,
                    status = details.manga.status,
                    coverKey = details.manga.coverKey,
                    inLibrary = details.manga.inLibrary,
                    favoriteAt = details.manga.favoriteAt,
                    readingMode = details.manga.readingMode,
                    contentFormat = details.manga.contentFormat,
                    notes = details.manga.notes,
                    categoryNames = details.categoryRefs.mapNotNull { catNameById[it.categoryId] },
                    chapters = details.chapters.map {
                        BackupChapter(
                            url = it.url,
                            name = it.name,
                            chapterNumber = it.chapterNumber,
                            scanlator = it.scanlator,
                            read = it.read,
                            bookmark = it.bookmark,
                            lastPageRead = it.lastPageRead,
                            totalPages = it.totalPages,
                            dateUpload = it.dateUpload,
                            textContent = it.textContent,
                        )
                    },
                    tracks = allTracks[details.manga.id].orEmpty().map {
                        BackupTrack(
                            tracker = it.tracker,
                            remoteTitle = it.remoteTitle,
                            status = it.status,
                            lastChapterRead = it.lastChapterRead,
                            totalChapters = it.totalChapters,
                            score = it.score,
                        )
                    },
                )
            },
            glossary = glossary.map { BackupGlossary(it.sourceTerm, it.targetTerm, it.note, it.seriesTitle) },
        )
        json.encodeToString(payload)
    }

    suspend fun restoreBackupJson(rawJson: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = json.decodeFromString<AkariBackupPayload>(rawJson)
            val existingCats = db.categoryDao().getAll().associateBy { it.name.lowercase() }.toMutableMap()
            payload.categories.forEach { bCat ->
                if (!existingCats.containsKey(bCat.name.lowercase())) {
                    val newId = db.categoryDao().insert(CategoryEntity(name = bCat.name, sortOrder = bCat.sortOrder))
                    existingCats[bCat.name.lowercase()] = CategoryEntity(newId, bCat.name, bCat.sortOrder)
                }
            }
            val existingMangas = db.mangaDao().getAll().associateBy { it.url }
            var restoredCount = 0
            payload.mangas.forEach { bm ->
                val targetId = existingMangas[bm.url]?.id ?: db.mangaDao().insert(
                    MangaEntity(
                        sourceId = bm.sourceId,
                        sourceName = bm.sourceName,
                        url = bm.url,
                        title = bm.title,
                        author = bm.author,
                        artist = bm.artist,
                        description = bm.description,
                        genresCsv = bm.genresCsv,
                        status = bm.status,
                        coverKey = bm.coverKey,
                        inLibrary = true,
                        favoriteAt = bm.favoriteAt ?: System.currentTimeMillis(),
                        readingMode = bm.readingMode,
                        contentFormat = bm.contentFormat,
                        notes = bm.notes,
                    ),
                )
                db.mangaDao().setFavorite(targetId, true, bm.favoriteAt ?: System.currentTimeMillis())
                bm.categoryNames.forEach { catName ->
                    existingCats[catName.lowercase()]?.let { cat ->
                        db.categoryDao().insertCrossRef(MangaCategoryCrossRef(targetId, cat.id))
                    }
                }
                if (existingMangas[bm.url] == null) {
                    db.chapterDao().insertAll(
                        bm.chapters.map { bc ->
                            ChapterEntity(
                                mangaId = targetId,
                                url = bc.url,
                                name = bc.name,
                                chapterNumber = bc.chapterNumber,
                                scanlator = bc.scanlator,
                                read = bc.read,
                                bookmark = bc.bookmark,
                                lastPageRead = bc.lastPageRead,
                                totalPages = bc.totalPages,
                                dateUpload = bc.dateUpload,
                                textContent = bc.textContent,
                            )
                        },
                    )
                }
                restoredCount++
            }
            payload.glossary.forEach { bg ->
                db.glossaryDao().upsert(
                    GlossaryEntity(
                        sourceTerm = bg.sourceTerm,
                        targetTerm = bg.targetTerm,
                        note = bg.note,
                        seriesTitle = bg.seriesTitle,
                    ),
                )
            }
            restoredCount
        }
    }

    // --- Glossary ---

    suspend fun addGlossaryEntry(source: String, target: String, note: String, seriesTitle: String) {
        if (source.isBlank() || target.isBlank()) return
        db.glossaryDao().upsert(
            GlossaryEntity(
                sourceTerm = source.trim(),
                targetTerm = target.trim(),
                note = note.trim(),
                seriesTitle = seriesTitle.trim().ifEmpty { "Global" },
            ),
        )
    }

    suspend fun deleteGlossaryEntry(id: Long) = db.glossaryDao().deleteById(id)

    // --- Universal Extension Repositories ---

    suspend fun addUniversalRepository(
        name: String,
        indexUrl: String,
        catalogueUrl: String?,
        fingerprint: String?,
        ecosystems: Set<ExtensionEcosystem>,
    ): Result<Unit> {
        val cleanName = name.trim()
        val cleanUrl = indexUrl.trim()
        val manifest = UniversalRepositoryManifest(
            id = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifBlank {
                "repo-${System.currentTimeMillis()}"
            },
            name = cleanName,
            indexUrl = cleanUrl,
            ecosystems = ecosystems.ifEmpty { setOf(ExtensionEcosystem.MIHON) },
            signingKeyFingerprint = fingerprint?.trim()?.takeIf { it.isNotEmpty() },
            extensionCatalogueUrl = catalogueUrl?.trim()?.takeIf { it.isNotEmpty() },
        )
        val issues = manifest.validate()
        if (issues.isNotEmpty()) {
            return Result.failure(IllegalArgumentException(issues.joinToString("; ")))
        }
        val current = prefs.settingsFlow.first().universalRepositories
        if (current.any { it.manifest.indexUrl.equals(cleanUrl, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Repository URL already added"))
        }
        prefs.saveUniversalRepositories(
            current + UniversalRepository(
                manifest = manifest,
                trust = RepositoryTrust.UNVERIFIED,
                enabled = false,
            ),
        )
        return Result.success(Unit)
    }

    suspend fun trustUniversalRepository(repoId: String) {
        updateRepo(repoId) {
            if (it.trust == RepositoryTrust.REVOKED) it
            else it.copy(trust = RepositoryTrust.USER_TRUSTED, enabled = true)
        }
    }

    suspend fun toggleUniversalRepositoryEnabled(repoId: String, enabled: Boolean) {
        updateRepo(repoId) {
            val trusted = it.trust == RepositoryTrust.USER_TRUSTED || it.trust == RepositoryTrust.SIGNATURE_VERIFIED
            it.copy(enabled = enabled && trusted)
        }
    }

    suspend fun revokeUniversalRepository(repoId: String) {
        updateRepo(repoId) { it.copy(trust = RepositoryTrust.REVOKED, enabled = false) }
    }

    suspend fun removeUniversalRepository(repoId: String) {
        val current = prefs.settingsFlow.first().universalRepositories
        prefs.saveUniversalRepositories(current.filterNot { it.id == repoId })
    }

    suspend fun syncUniversalRepository(repoId: String): Result<String> {
        val current = prefs.settingsFlow.first().universalRepositories
        val target = current.firstOrNull { it.id == repoId }
            ?: return Result.failure(IllegalStateException("Repository not found"))
        val refreshed = ecosystemManager.repositoryManager.refreshRepository(target) { eco ->
            ecosystemManager.runtimeManager.getOrCreateAdapter(eco)
        }
        return refreshed.map { updated ->
            updateRepo(repoId) { updated }
            "Synced ${updated.extensions.size} extension manifest(s)"
        }
    }

    suspend fun toggleExtensionInstalled(repoId: String, extensionId: String) {
        val currentRepos = prefs.settingsFlow.first().universalRepositories
        val repo = currentRepos.firstOrNull { it.id == repoId } ?: return
        if (!repo.isTrustedAndEnabled()) return
        val targetExt = repo.extensions.firstOrNull { it.id == extensionId } ?: return
        val res = if (targetExt.installed) {
            ecosystemManager.uninstallExtension(targetExt.ecosystem, extensionId).map { }
        } else {
            ecosystemManager.installExtension(targetExt, repoId).map { }
        }
        if (res.isSuccess) {
            updateRepo(repoId) { r ->
                r.copy(
                    extensions = r.extensions.map { ext ->
                        if (ext.id == extensionId) ext.copy(installed = !ext.installed) else ext
                    },
                )
            }
        }
    }

    suspend fun enableExtension(ecosystem: ExtensionEcosystem, extensionId: String): Result<InstalledExtensionState> =
        ecosystemManager.enableExtension(ecosystem, extensionId)

    suspend fun disableExtension(ecosystem: ExtensionEcosystem, extensionId: String): Result<InstalledExtensionState> =
        ecosystemManager.disableExtension(ecosystem, extensionId)

    private suspend fun updateRepo(repoId: String, transform: (UniversalRepository) -> UniversalRepository) {
        val current = prefs.settingsFlow.first().universalRepositories
        prefs.saveUniversalRepositories(
            current.map { if (it.id == repoId) transform(it) else it },
        )
        ecosystemManager.syncRepositoriesSnapshot(prefs.settingsFlow.first().universalRepositories)
    }

    private fun InstalledExtensionState.toEntity(): InstalledExtensionEntity = InstalledExtensionEntity(
        id = manifest.id,
        ecosystemStableId = manifest.ecosystem.stableId,
        repositoryId = repositoryId,
        name = manifest.name,
        version = manifest.version,
        language = manifest.language,
        contentTypesCsv = manifest.contentTypes.joinToString(",") { it.name },
        capabilitiesCsv = manifest.capabilities.joinToString(",") { it.name },
        permissionsCsv = manifest.permissions.joinToString(","),
        compatibilityLevel = manifest.compatibility.name,
        enabled = enabled,
        installedAtEpochMillis = installedAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
        sha256Digest = sha256Digest,
        latestAvailableVersion = latestAvailableVersion,
        lastError = lastError,
    )

    private fun InstalledExtensionEntity.toDomainState(): InstalledExtensionState? {
        val eco = ExtensionEcosystem.fromStableId(ecosystemStableId) ?: return null
        val cts = contentTypesCsv.split(',').mapNotNull { raw ->
            runCatching { ExtensionContentType.valueOf(raw.trim()) }.getOrNull()
        }.toSet()
        val caps = capabilitiesCsv.split(',').mapNotNull { raw ->
            runCatching { ExtensionCapability.valueOf(raw.trim()) }.getOrNull()
        }.toSet()
        val perms = permissionsCsv.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val compat = runCatching { CompatibilityLevel.valueOf(compatibilityLevel) }.getOrDefault(CompatibilityLevel.BRIDGED)
        val manifest = UniversalExtensionManifest(
            id = id,
            name = name,
            version = version,
            ecosystem = eco,
            contentTypes = cts,
            capabilities = caps,
            permissions = perms,
            language = language,
            compatibility = compat,
            installed = true,
        )
        return InstalledExtensionState(
            manifest = manifest,
            repositoryId = repositoryId,
            enabled = enabled,
            installedAtEpochMillis = installedAtEpochMillis,
            updatedAtEpochMillis = updatedAtEpochMillis,
            sha256Digest = sha256Digest,
            latestAvailableVersion = latestAvailableVersion,
            lastError = lastError,
        )
    }

    private fun EcosystemHealthSnapshot.toVerificationEntity(): EcosystemVerificationEntity? {
        val ev = verificationEvidence ?: return null
        return EcosystemVerificationEntity(
            ecosystemStableId = ecosystem.stableId,
            stageName = stage.name,
            lastVerificationTime = ev.lastVerificationTime,
            verificationType = ev.verificationType.name,
            passedChecksJson = json.encodeToString(ev.passedChecks),
            failedChecksJson = json.encodeToString(ev.failedChecks),
            skippedChecksJson = json.encodeToString(ev.skippedChecks),
            requiredConfigurationJson = json.encodeToString(ev.requiredConfiguration),
            lastError = lastError ?: ev.lastError,
            recoveryGuidance = recoveryGuidance,
            lastLatencyMs = lastLatencyMs,
            evidenceSummary = ev.evidenceSummary,
            adapterVersion = ev.adapterVersion,
            protocolVersion = ev.protocolVersion,
        )
    }

    private fun EcosystemVerificationEntity.toPersistedRecord(): PersistedVerificationRecord? {
        val eco = ExtensionEcosystem.fromStableId(ecosystemStableId) ?: return null
        val type = runCatching { VerificationType.valueOf(verificationType) }
            .getOrDefault(VerificationType.RUNTIME_AND_PROTOCOL)
        val passed = runCatching { json.decodeFromString<List<String>>(passedChecksJson) }.getOrDefault(emptyList())
        val failed = runCatching { json.decodeFromString<List<String>>(failedChecksJson) }.getOrDefault(emptyList())
        val skipped = runCatching { json.decodeFromString<List<String>>(skippedChecksJson) }.getOrDefault(emptyList())
        val reqCfg = runCatching { json.decodeFromString<List<String>>(requiredConfigurationJson) }.getOrDefault(emptyList())
        return PersistedVerificationRecord(
            ecosystem = eco,
            evidence = VerificationEvidence(
                ecosystemStableId = ecosystemStableId,
                lastVerificationTime = lastVerificationTime,
                verificationType = type,
                passedChecks = passed,
                failedChecks = failed,
                skippedChecks = skipped,
                requiredConfiguration = reqCfg,
                lastError = lastError,
                evidenceSummary = evidenceSummary,
                adapterVersion = adapterVersion,
                protocolVersion = protocolVersion,
            ),
            lastError = lastError,
            recoveryGuidance = recoveryGuidance,
            lastLatencyMs = lastLatencyMs,
        )
    }

    // --- Universal Ecosystem Reader & Player Bridges ---

    suspend fun openEcosystemMangaOrNovelUnitInAkari(
        ecosystem: ExtensionEcosystem,
        media: EcosystemMediaItem,
        unit: EcosystemContentUnit,
        isNovel: Boolean,
    ): Result<Pair<Long, Long>> = withContext(Dispatchers.IO) {
        runCatching {
            val sourceId = 2000L + ecosystem.ordinal
            val existingManga = db.mangaDao().getAll().firstOrNull { it.url == media.url }
            val mangaId = existingManga?.id ?: db.mangaDao().insert(
                MangaEntity(
                    sourceId = sourceId,
                    sourceName = ecosystem.label,
                    url = media.url,
                    title = media.title,
                    author = media.author.ifBlank { ecosystem.label },
                    description = media.description.ifBlank { "Loaded via ${ecosystem.label} adapter" },
                    genresCsv = media.genres.joinToString(", ").ifBlank { media.contentType.label },
                    status = MangaStatus.ONGOING,
                    coverKey = media.coverUrl ?: if (isNovel) "slice" else "cyber",
                    inLibrary = false,
                    readingMode = if (isNovel) ReadingMode.NOVEL_TEXT else ReadingMode.RIGHT_TO_LEFT,
                    contentFormat = if (isNovel) ContentFormat.NOVEL else ContentFormat.MANGA,
                ),
            )

            val existingChapter = db.chapterDao().getForMangaAscending(mangaId).firstOrNull { it.url == unit.url }
            val chapterId = if (isNovel) {
                val novelChapter = ecosystemManager.resolveNovelText(ecosystem, unit).getOrThrow()
                if (existingChapter != null) {
                    existingChapter.id
                } else {
                    db.chapterDao().insert(
                        ChapterEntity(
                            mangaId = mangaId,
                            url = unit.url,
                            name = unit.title,
                            chapterNumber = unit.number,
                            scanlator = ecosystem.label,
                            totalPages = 1,
                            downloaded = true,
                            textContent = novelChapter.plainText,
                        ),
                    )
                }
            } else {
                val pages: List<EcosystemPage> = ecosystemManager.resolveMangaPages(ecosystem, unit).getOrThrow()
                val cacheDir = File(context.filesDir, "ecosystem_pages").apply { mkdirs() }
                val safeName = unit.id.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80)
                val pageFile = File(cacheDir, "${ecosystem.stableId}_$safeName.json")
                pageFile.writeText(json.encodeToString(pages.map { it.imageUrl }))
                if (existingChapter != null) {
                    existingChapter.id
                } else {
                    db.chapterDao().insert(
                        ChapterEntity(
                            mangaId = mangaId,
                            url = unit.url,
                            name = unit.title,
                            chapterNumber = unit.number,
                            scanlator = ecosystem.label,
                            totalPages = pages.size.coerceAtLeast(1),
                            downloaded = false,
                            localArchivePath = pageFile.absolutePath,
                            artworkStyle = "cyber",
                        ),
                    )
                }
            }
            mangaId to chapterId
        }
    }

    suspend fun recordAnimeWatchProgress(
        ecosystem: ExtensionEcosystem,
        media: EcosystemMediaItem,
        unit: EcosystemContentUnit,
        elapsedMs: Long,
        completed: Boolean,
    ) = withContext(Dispatchers.IO) {
        val sourceId = 2000L + ecosystem.ordinal
        val existingManga = db.mangaDao().getAll().firstOrNull { it.url == media.url }
        val mangaId = existingManga?.id ?: db.mangaDao().insert(
            MangaEntity(
                sourceId = sourceId,
                sourceName = ecosystem.label,
                url = media.url,
                title = media.title,
                author = media.author.ifBlank { ecosystem.label },
                description = media.description.ifBlank { "Streamed via ${ecosystem.label} adapter" },
                genresCsv = "Anime, ${ecosystem.label}",
                status = MangaStatus.ONGOING,
                coverKey = media.coverUrl ?: "banner",
                inLibrary = false,
                readingMode = ReadingMode.DEFAULT,
                contentFormat = ContentFormat.MANGA,
            ),
        )
        val existingChapter = db.chapterDao().getForMangaAscending(mangaId).firstOrNull { it.url == unit.url }
        val chapterId = existingChapter?.id ?: db.chapterDao().insert(
            ChapterEntity(
                mangaId = mangaId,
                url = unit.url,
                name = unit.title,
                chapterNumber = unit.number,
                scanlator = ecosystem.label,
                totalPages = 1,
                read = completed,
            ),
        )
        recordReadingProgress(
            mangaId = mangaId,
            chapterId = chapterId,
            pageIndex = if (completed) 1 else 0,
            markRead = completed,
            elapsedMs = elapsedMs,
        )
    }

    // --- AI Workspace ---

    suspend fun saveAiWorkspace(config: AiWorkspaceConfig, newApiKey: String?) {
        prefs.saveAiConfig(config)
        if (newApiKey != null) {
            prefs.saveAiApiKey(newApiKey)
        }
    }

    suspend fun testAiConnection(): AiCallResult {
        val settings = prefs.settingsFlow.first()
        val key = prefs.aiApiKeyFlow.first()
        return aiClient.testConnection(settings.aiConfig, key)
    }

    suspend fun translatePassage(sourceText: String, seriesTitle: String? = null): AiCallResult {
        val settings = prefs.settingsFlow.first()
        val key = prefs.aiApiKeyFlow.first()
        val glossary = db.glossaryDao().observeAll().first()
            .filter { seriesTitle == null || it.seriesTitle == "Global" || it.seriesTitle == seriesTitle }
            .map { it.sourceTerm to it.targetTerm }
        return aiClient.translateText(settings.aiConfig, key, sourceText, glossary)
    }
}
