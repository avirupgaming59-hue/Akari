package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AkariDao
import com.example.data.local.BackupHistoryEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.ChapterEntity
import com.example.data.local.DownloadRecordEntity
import com.example.data.local.ExtensionStoreEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.InstalledExtensionEntity
import com.example.data.local.MangaEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.TrackEntity
import com.example.data.local.UniversalRepositoryEntity
import com.example.data.novel.NovelParser
import com.example.data.remote.MangaDexApi
import com.example.data.storage.StorageAndSafManager
import com.example.model.AkariBackupPayload
import com.example.model.BackupHistoryEntry
import com.example.model.Category
import com.example.model.Chapter
import com.example.model.DownloadItem
import com.example.model.DownloadPriority
import com.example.model.DownloadStatus
import com.example.model.HistoryItem
import com.example.model.LibraryMangaItem
import com.example.model.Manga
import com.example.model.MangaStatus
import com.example.model.MediaType
import com.example.model.NovelFormat
import com.example.model.PageBookmark
import com.example.model.ReaderPageSource
import com.example.model.ReadingMode
import com.example.model.TrackEntry
import com.example.model.UpdateItem
import com.example.universal.AkariSettingsValidator
import com.example.universal.ContentType
import com.example.universal.EcosystemId
import com.example.universal.InstalledExtensionState
import com.example.universal.PackageFormat
import com.example.universal.RepositorySyncResult
import com.example.universal.RepositoryTrust
import com.example.universal.UniversalExtensionEngine
import com.example.universal.UniversalExtensionManifest
import com.example.universal.UniversalRepositoryManifest
import com.example.universal.UniversalRepositoryRecord
import com.example.universal.UniversalRepositorySyncService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.security.MessageDigest

sealed interface RepositoryAddOutcome {
    data object Added : RepositoryAddOutcome
    data class Invalid(val issues: List<String>) : RepositoryAddOutcome
    data object DuplicateId : RepositoryAddOutcome
    data object DuplicateUrl : RepositoryAddOutcome
}

sealed interface MihonStoreConnectOutcome {
    data object Connected : MihonStoreConnectOutcome
    data object AlreadyConnected : MihonStoreConnectOutcome
    data class Failed(val reason: String) : MihonStoreConnectOutcome
}

class AkariRepository(
    private val dao: AkariDao,
    val preferences: PreferencesRepository,
    val storageManager: StorageAndSafManager? = null,
    private val mangaDexApi: MangaDexApi = MangaDexApi(),
    private val universalSyncService: UniversalRepositorySyncService = UniversalRepositorySyncService(),
    val extensionEngine: UniversalExtensionEngine = UniversalExtensionEngine(),
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    val downloadQueue: Flow<List<DownloadItem>> = dao.observeDownloadRecords().map { list ->
        list.map { it.toDomain() }
    }

    val categories: Flow<List<Category>> = dao.observeCategories().map { list ->
        list.map { Category(id = it.id, name = it.name, orderIndex = it.orderIndex) }
    }

    val allManga: Flow<List<Manga>> = dao.observeAllManga().map { list ->
        list.map { it.toDomain() }
    }

    val installedExtensions: Flow<List<InstalledExtensionState>> = dao.observeInstalledExtensions().map { list ->
        list.mapNotNull { it.toDomainOrNull() }
    }

    val backupHistory: Flow<List<BackupHistoryEntry>> = dao.observeBackupHistory().map { list ->
        list.map {
            BackupHistoryEntry(
                id = it.id,
                version = it.version,
                mode = it.mode,
                destination = it.destination,
                itemCount = it.itemCount,
                checksumSha256 = it.checksumSha256,
                encrypted = it.encrypted,
                sizeBytes = it.sizeBytes,
                createdAt = it.createdAt,
            )
        }
    }

    val libraryItems: Flow<List<LibraryMangaItem>> = combine(
        dao.observeLibraryManga(),
        dao.observeAllChapters(),
        dao.observeMangaCategoryCrossRefs(),
        dao.observeHistory(),
    ) { mangaList, chapters, refs, history ->
        val chaptersByManga = chapters.groupBy { it.mangaId }
        val categoriesByManga = refs.groupBy({ it.mangaId }, { it.categoryId })
        val historyByManga = history.associateBy { it.mangaId }

        mangaList.map { entity ->
            val mangaChapters = chaptersByManga[entity.id].orEmpty()
            LibraryMangaItem(
                manga = entity.toDomain(),
                categoryIds = categoriesByManga[entity.id].orEmpty(),
                totalChapters = mangaChapters.size,
                unreadCount = mangaChapters.count { !it.read },
                downloadedCount = mangaChapters.count { it.downloaded },
                lastReadAt = historyByManga[entity.id]?.readAt,
            )
        }
    }

    val historyItems: Flow<List<HistoryItem>> = combine(
        dao.observeHistory(),
        dao.observeAllManga(),
        dao.observeAllChapters(),
    ) { historyList, mangaList, chapterList ->
        val mangaMap = mangaList.associateBy { it.id }
        val chapterMap = chapterList.associateBy { it.id }
        historyList.mapNotNull { h ->
            val m = mangaMap[h.mangaId]?.toDomain() ?: return@mapNotNull null
            val c = chapterMap[h.chapterId]?.toDomain() ?: return@mapNotNull null
            HistoryItem(
                historyId = h.id,
                manga = m,
                chapter = c,
                readAt = h.readAt,
                readDurationMs = h.readDurationMs,
            )
        }
    }

    val updateItems: Flow<List<UpdateItem>> = combine(
        dao.observeLibraryManga(),
        dao.observeAllChapters(),
    ) { libraryManga, allChapters ->
        val mangaMap = libraryManga.associateBy { it.id }
        allChapters
            .filter { mangaMap.containsKey(it.mangaId) }
            .sortedByDescending { it.uploadedAt }
            .take(80)
            .mapNotNull { ch ->
                val manga = mangaMap[ch.mangaId]?.toDomain() ?: return@mapNotNull null
                UpdateItem(manga = manga, chapter = ch.toDomain())
            }
    }

    val universalRepositories: Flow<List<UniversalRepositoryRecord>> =
        dao.observeUniversalRepositories().map { list -> list.map { it.toDomain() } }

    val extensionStores: Flow<List<ExtensionStoreEntity>> = dao.observeExtensionStores()

    fun observeManga(mangaId: Long): Flow<Manga?> =
        dao.observeMangaById(mangaId).map { it?.toDomain() }

    fun observeChapters(mangaId: Long): Flow<List<Chapter>> =
        dao.observeChaptersForManga(mangaId).map { list -> list.map { it.toDomain() } }

    fun observeTracks(mangaId: Long): Flow<List<TrackEntry>> =
        dao.observeTracksForManga(mangaId).map { list -> list.map { it.toDomain() } }

    fun observeBookmarks(mangaId: Long): Flow<List<PageBookmark>> =
        dao.observeBookmarksForManga(mangaId).map { list ->
            list.map {
                PageBookmark(
                    id = it.id,
                    mangaId = it.mangaId,
                    chapterId = it.chapterId,
                    pageIndex = it.pageIndex,
                    note = it.note,
                    createdAt = it.createdAt,
                )
            }
        }

    suspend fun getLocalCatalogManga(): List<Manga> {
        return dao.observeAllManga().first().map { it.toDomain() }.filter { it.sourceId == LOCAL_SOURCE_ID }
    }

    suspend fun findDuplicateCandidates(title: String): List<Manga> {
        return dao.findMangaByNormalizedTitle(title).map { it.toDomain() }
    }

    suspend fun seedIfNeeded() {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        if (dao.getCategoriesOnce().isEmpty()) {
            val readingId = dao.insertCategory(CategoryEntity(name = "Reading", orderIndex = 0))
            val novelId = dao.insertCategory(CategoryEntity(name = "Light Novels", orderIndex = 1))
            val animeId = dao.insertCategory(CategoryEntity(name = "Watching", orderIndex = 2))
            val completedId = dao.insertCategory(CategoryEntity(name = "Completed", orderIndex = 3))

            val solsticeId = dao.insertManga(
                MangaEntity(
                    sourceId = LOCAL_SOURCE_ID,
                    sourceName = LOCAL_SOURCE_NAME,
                    remoteId = "local_solstice_blade",
                    url = "akari://local/solstice-blade",
                    title = "Eclipse of the Crimson Torii",
                    author = "Renji Takahashi",
                    artist = "Renji Takahashi",
                    description = "Beneath a rare solar eclipse, an exiled shrine guardian climbs the northern mountain to reclaim the fractured seal before twilight consumes the valley.",
                    genresJson = json.encodeToString(listOf("Action", "Fantasy", "Samurai", "Drama")),
                    status = MangaStatus.ONGOING.name,
                    coverUrl = "",
                    localCoverKey = "SOLSTICE",
                    inLibrary = true,
                    favoriteAt = now - 5 * dayMs,
                    lastUpdatedAt = now - 2 * 3_600_000L,
                    nextExpectedUpdateAt = now + 2 * dayMs,
                    notes = "Remember to check the eclipse prophecy panel in Chapter 3.",
                    readingModeOverride = ReadingMode.RIGHT_TO_LEFT.name,
                    mediaType = MediaType.MANGA.name,
                ),
            )
            dao.setMangaCategories(solsticeId, listOf(readingId))

            val neonId = dao.insertManga(
                MangaEntity(
                    sourceId = LOCAL_SOURCE_ID,
                    sourceName = LOCAL_SOURCE_NAME,
                    remoteId = "local_neon_courier",
                    url = "akari://local/neon-courier",
                    title = "Neon Courier: Sector 9",
                    author = "Aoi Mizuki",
                    artist = "K. Sato",
                    description = "In a rain-drenched vertical Neo-Tokyo, an underground data runner intercepts a memory chip containing the blueprint for the city's blackout.",
                    genresJson = json.encodeToString(listOf("Sci-Fi", "Cyberpunk", "Mystery", "Seinen")),
                    status = MangaStatus.ONGOING.name,
                    coverUrl = "",
                    localCoverKey = "NEON",
                    inLibrary = true,
                    favoriteAt = now - 3 * dayMs,
                    lastUpdatedAt = now - 8 * 3_600_000L,
                    nextExpectedUpdateAt = now + 5 * dayMs,
                    notes = "",
                    readingModeOverride = ReadingMode.LONG_STRIP.name,
                    mediaType = MediaType.COMIC.name,
                ),
            )
            dao.setMangaCategories(neonId, listOf(readingId))

            val gardenId = dao.insertManga(
                MangaEntity(
                    sourceId = LOCAL_SOURCE_ID,
                    sourceName = LOCAL_SOURCE_NAME,
                    remoteId = "local_hydrangea_station",
                    url = "akari://local/hydrangea-station",
                    title = "Hydrangea Platform by the Sea",
                    author = "Haruka Endo",
                    artist = "Haruka Endo",
                    description = "Two childhood friends spend their final summer restoring an abandoned coastal railway station framed by blooming hydrangeas.",
                    genresJson = json.encodeToString(listOf("Slice of Life", "Romance", "Drama")),
                    status = MangaStatus.COMPLETED.name,
                    coverUrl = "",
                    localCoverKey = "GARDEN",
                    inLibrary = true,
                    favoriteAt = now - 10 * dayMs,
                    lastUpdatedAt = now - 2 * dayMs,
                    nextExpectedUpdateAt = null,
                    notes = "Finished volume 1 — lovely watercolor spreads.",
                    readingModeOverride = ReadingMode.LEFT_TO_RIGHT.name,
                    mediaType = MediaType.MANGA.name,
                ),
            )
            dao.setMangaCategories(gardenId, listOf(completedId))

            // Seed Light Novel volume with full readable prose chapters
            val novelTitleId = dao.insertManga(
                MangaEntity(
                    sourceId = LOCAL_SOURCE_ID,
                    sourceName = "AKARI Novel Vault",
                    remoteId = "local_lantern_chronicles_ln",
                    url = "akari://local/lantern-chronicles",
                    title = "Lanterns of the Salt Observatory (Light Novel)",
                    author = "Kazuki Morita",
                    artist = "Sora Hoshino",
                    description = "An archivist inherits a cliffside astronomical observatory whose brass telescope records lost memories across tides.",
                    genresJson = json.encodeToString(listOf("Light Novel", "Mystery", "Literary")),
                    status = MangaStatus.ONGOING.name,
                    coverUrl = "",
                    localCoverKey = "GARDEN",
                    inLibrary = true,
                    favoriteAt = now - 4 * dayMs,
                    lastUpdatedAt = now - 4 * 3_600_000L,
                    nextExpectedUpdateAt = now + 4 * dayMs,
                    notes = "Supports TTS narration, AI translation, dictionary lookup & typography tuning.",
                    readingModeOverride = null,
                    mediaType = MediaType.LIGHT_NOVEL.name,
                    novelFormat = NovelFormat.INLINE.name,
                ),
            )
            dao.setMangaCategories(novelTitleId, listOf(novelId))

            // Seed Anime / Video series with real public sample MP4 streams for Media3 ExoPlayer
            val animeTitleId = dao.insertManga(
                MangaEntity(
                    sourceId = LOCAL_SOURCE_ID,
                    sourceName = "AKARI Stream Archive",
                    remoteId = "local_stellar_drift_anime",
                    url = "akari://local/stellar-drift",
                    title = "Stellar Drift: Orbital Anthology (Anime)",
                    author = "Studio Akari",
                    artist = "Open Animation",
                    description = "High-altitude orbital rescue pilots chart uncharted atmospheric currents in crisp 1080p episodes with Media3 playback, PiP, and skip-intro markers.",
                    genresJson = json.encodeToString(listOf("Anime", "Sci-Fi", "Adventure")),
                    status = MangaStatus.ONGOING.name,
                    coverUrl = "",
                    localCoverKey = "NEON",
                    inLibrary = true,
                    favoriteAt = now - 2 * dayMs,
                    lastUpdatedAt = now - 3_600_000L,
                    nextExpectedUpdateAt = now + 7 * dayMs,
                    notes = "Uses public sample MP4 streams with Media3 ExoPlayer & PiP.",
                    readingModeOverride = null,
                    mediaType = MediaType.ANIME.name,
                    streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                ),
            )
            dao.setMangaCategories(animeTitleId, listOf(animeId))

            val solsticeChapters = (1..6).map { num ->
                ChapterEntity(
                    mangaId = solsticeId,
                    remoteId = "solstice_ch_$num",
                    url = "akari://local/solstice-blade/ch-$num",
                    name = when (num) {
                        1 -> "Ch. 1 — Ashen Pilgrim"
                        2 -> "Ch. 2 — Gates of Iron"
                        3 -> "Ch. 3 — Eclipse Prophecy"
                        4 -> "Ch. 4 — Storm Over Hakone"
                        5 -> "Ch. 5 — Lantern Bridge"
                        else -> "Ch. 6 — Shadow of the Seal"
                    },
                    chapterNumber = num.toDouble(),
                    scanlator = "AKARI Local Archive",
                    uploadedAt = now - (6 - num) * dayMs,
                    fetchedAt = now,
                    read = num <= 2,
                    bookmark = num == 3,
                    lastPageRead = if (num <= 2) 8 else if (num == 3) 3 else 0,
                    totalPages = 8,
                    downloaded = true,
                )
            }
            dao.insertChapters(solsticeChapters)

            val neonChapters = (1..5).map { num ->
                ChapterEntity(
                    mangaId = neonId,
                    remoteId = "neon_ch_$num",
                    url = "akari://local/neon-courier/ch-$num",
                    name = "Issue $num — ${listOf("Rain Signal", "Sublevel 04", "Chrome Echo", "Blackout Key", "Rooftop Sprint")[num - 1]}",
                    chapterNumber = num.toDouble(),
                    scanlator = "AKARI Comic Archive",
                    uploadedAt = now - (5 - num) * (dayMs / 2),
                    fetchedAt = now,
                    read = num == 1,
                    bookmark = num == 2,
                    lastPageRead = if (num == 1) 10 else if (num == 2) 4 else 0,
                    totalPages = 10,
                    downloaded = num <= 3,
                )
            }
            dao.insertChapters(neonChapters)

            val gardenChapters = (1..4).map { num ->
                ChapterEntity(
                    mangaId = gardenId,
                    remoteId = "garden_ch_$num",
                    url = "akari://local/hydrangea-station/ch-$num",
                    name = "Chapter $num — ${listOf("First Train", "Blue Petals", "Salt Breeze", "Departures")[num - 1]}",
                    chapterNumber = num.toDouble(),
                    scanlator = "AKARI Local Archive",
                    uploadedAt = now - (8 - num) * dayMs,
                    fetchedAt = now,
                    read = true,
                    bookmark = num == 4,
                    lastPageRead = 6,
                    totalPages = 6,
                    downloaded = true,
                )
            }
            dao.insertChapters(gardenChapters)

            val novelChapters = listOf(
                ChapterEntity(
                    mangaId = novelTitleId,
                    remoteId = "ln_ch_1",
                    url = "akari://local/lantern-chronicles/ch-1",
                    name = "Vol. 1 Ch. 1 — The Brass Meridian",
                    chapterNumber = 1.0,
                    scanlator = "AKARI Novel Press",
                    uploadedAt = now - 3 * dayMs,
                    fetchedAt = now,
                    read = false,
                    bookmark = true,
                    lastPageRead = 0,
                    totalPages = 4,
                    downloaded = true,
                    contentText = """
                        Rain tapped steadily against the salt-crusted glass of the northern cupola. Kenji set his battered leather satchel beside the mahogany logbook and ran a palm over the brass meridian ring.

                        “Do not wind the clockwork after midnight,” the previous keeper had written in careful indigo ink. “When the harbor fog lifts, the lenses remember scenes that never entered the harbor charts.”

                        Through the narrow slit of the dome, three distant fishing trawlers blinked amber lanterns across the ink-dark strait. On the third chime of the coastal bell, the vernier dial moved two millimeters on its own, settling precisely onto an alignment marked in faded vermilion.

                        Kenji leaned toward the eyepiece. Instead of empty fog, he saw the old timber pier as it had stood forty winters ago—lanterns swaying in crisp snow, and a girl in a cobalt coat holding an unopened letter sealed with a red crane.
                    """.trimIndent(),
                ),
                ChapterEntity(
                    mangaId = novelTitleId,
                    remoteId = "ln_ch_2",
                    url = "akari://local/lantern-chronicles/ch-2",
                    name = "Vol. 1 Ch. 2 — Letters from Low Tide",
                    chapterNumber = 2.0,
                    scanlator = "AKARI Novel Press",
                    uploadedAt = now - dayMs,
                    fetchedAt = now,
                    read = false,
                    bookmark = false,
                    lastPageRead = 0,
                    totalPages = 3,
                    downloaded = true,
                    contentText = """
                        At dawn, low tide exposed the basalt steps leading down to the lighthouse boathouse. Inside an oiled cedar drawer, Kenji discovered seventeen numbered notebooks bound with hemp twine.

                        Each margin bore brief phonetic annotations and weather readings: barometer pressure, wind knots, and the exact color of the horizon at civil twilight. When paired with the observatory’s calibration index, every notebook unlocked a different hour of the town’s forgotten winter.
                    """.trimIndent(),
                ),
            )
            dao.insertChapters(novelChapters)

            val animeEpisodes = listOf(
                ChapterEntity(
                    mangaId = animeTitleId,
                    remoteId = "anime_ep_1",
                    url = "akari://local/stellar-drift/ep-1",
                    name = "Episode 1 — Ignition Horizon (1080p)",
                    chapterNumber = 1.0,
                    scanlator = "1080p • Dual Audio",
                    uploadedAt = now - 2 * dayMs,
                    fetchedAt = now,
                    read = false,
                    bookmark = false,
                    lastPageRead = 0,
                    totalPages = 1,
                    downloaded = false,
                    mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    durationMs = 15_000L,
                    introStartMs = 0L,
                    introEndMs = 4_000L,
                ),
                ChapterEntity(
                    mangaId = animeTitleId,
                    remoteId = "anime_ep_2",
                    url = "akari://local/stellar-drift/ep-2",
                    name = "Episode 2 — Night Trajectory (1080p)",
                    chapterNumber = 2.0,
                    scanlator = "1080p • SoftSub",
                    uploadedAt = now - dayMs,
                    fetchedAt = now,
                    read = false,
                    bookmark = true,
                    lastPageRead = 0,
                    totalPages = 1,
                    downloaded = false,
                    mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    durationMs = 15_000L,
                    introStartMs = 0L,
                    introEndMs = 4_000L,
                ),
            )
            dao.insertChapters(animeEpisodes)

            val solsticeCh3 = dao.getChapterByRemoteKey(solsticeId, "solstice_ch_3")
            val neonCh2 = dao.getChapterByRemoteKey(neonId, "neon_ch_2")
            val gardenCh4 = dao.getChapterByRemoteKey(gardenId, "garden_ch_4")
            solsticeCh3?.let {
                dao.upsertHistory(HistoryEntity(mangaId = solsticeId, chapterId = it.id, readAt = now - 30 * 60_000L, readDurationMs = 420_000L))
            }
            neonCh2?.let {
                dao.upsertHistory(HistoryEntity(mangaId = neonId, chapterId = it.id, readAt = now - 5 * 3_600_000L, readDurationMs = 310_000L))
            }
            gardenCh4?.let {
                dao.upsertHistory(HistoryEntity(mangaId = gardenId, chapterId = it.id, readAt = now - 2 * dayMs, readDurationMs = 640_000L))
            }

            dao.upsertTrack(
                TrackEntity(
                    mangaId = solsticeId,
                    trackerName = "AniList",
                    status = "Reading",
                    lastChapterRead = 2.0,
                    totalChapters = 6,
                    score = 9,
                    updatedAt = now - dayMs,
                ),
            )
        }

        // Seed core installed reviewed extensions across the ecosystem hub
        if (dao.getInstalledExtensionsOnce().isEmpty()) {
            val defaults = listOf(
                InstalledExtensionState(
                    manifest = UniversalExtensionManifest(
                        id = "org.akari.mangadex.rest",
                        name = "MangaDex Public REST v5",
                        version = "5.2.0",
                        ecosystem = EcosystemId.WEB_API,
                        contentTypes = listOf(ContentType.MANGA, ContentType.COMIC),
                        packageFormat = PackageFormat.WEB_API,
                        permissions = listOf("INTERNET", "HTTPS_DOMAIN:api.mangadex.org"),
                        language = "en",
                    ),
                    installed = true,
                    enabled = true,
                    trusted = true,
                    permissionsApproved = true,
                ),
                InstalledExtensionState(
                    manifest = UniversalExtensionManifest(
                        id = "org.akari.scancore.ocr",
                        name = "SCANCORE Bilingual OCR Bridge",
                        version = "2.1.0",
                        ecosystem = EcosystemId.SCANCORE,
                        contentTypes = listOf(ContentType.MANGA, ContentType.NOVEL),
                        packageFormat = PackageFormat.DECLARATIVE_JSON,
                        permissions = listOf("OCR_MLKIT", "AI_TRANSLATE"),
                        language = "multi",
                    ),
                    installed = true,
                    enabled = true,
                    trusted = true,
                    permissionsApproved = true,
                ),
                InstalledExtensionState(
                    manifest = UniversalExtensionManifest(
                        id = "org.akari.legado.novel.bridge",
                        name = "Legado / LNReader Novel Bridge",
                        version = "1.8.0",
                        ecosystem = EcosystemId.LEGADO,
                        contentTypes = listOf(ContentType.NOVEL, ContentType.LIGHT_NOVEL),
                        packageFormat = PackageFormat.DECLARATIVE_JSON,
                        permissions = listOf("INTERNET", "LOCAL_EPUB_SAF"),
                        language = "multi",
                    ),
                    installed = true,
                    enabled = true,
                    trusted = true,
                    permissionsApproved = true,
                ),
            )
            defaults.forEach { state ->
                dao.upsertInstalledExtension(state.toEntity(now))
            }
        }

        if (dao.getUniversalRepositoryById("akari-sample-keiyoushi") == null) {
            dao.upsertUniversalRepository(
                UniversalRepositoryEntity(
                    id = "akari-sample-keiyoushi",
                    name = "Keiyoushi Reference Catalogue",
                    indexUrl = "https://raw.githubusercontent.com/keiyoushi/extensions/repo/index.min.json",
                    ecosystemsJson = json.encodeToString(listOf(EcosystemId.MIHON)),
                    contentTypesJson = json.encodeToString(listOf(ContentType.MANGA, ContentType.COMIC)),
                    websiteUrl = "https://keiyoushi.github.io/",
                    signingKeyFingerprint = null,
                    extensionCatalogueUrl = null,
                    mihonStoreIndexUrl = "https://raw.githubusercontent.com/keiyoushi/extensions/repo/index.min.json",
                    trust = RepositoryTrust.UNVERIFIED.name,
                    enabled = false,
                    lastSyncedAt = null,
                    extensionsJson = json.encodeToString(
                        listOf(
                            UniversalExtensionManifest(
                                id = "eu.kanade.tachiyomi.extension.en.mangadex",
                                name = "MangaDex",
                                version = "1.4.21",
                                ecosystem = EcosystemId.MIHON,
                                contentTypes = listOf(ContentType.MANGA),
                                packageFormat = PackageFormat.APK,
                                repositoryId = "akari-sample-keiyoushi",
                            ),
                        ),
                    ),
                    connectedMihonStore = false,
                ),
            )
        }

        if (dao.getUniversalRepositoryById("mangayomi-catalogue-preview") == null) {
            dao.upsertUniversalRepository(
                UniversalRepositoryEntity(
                    id = "mangayomi-catalogue-preview",
                    name = "Mangayomi Multi-Media Directory (Preview)",
                    indexUrl = "https://m2k3a.github.io/mangayomi-extensions/index.json",
                    ecosystemsJson = json.encodeToString(listOf(EcosystemId.MANGAYOMI)),
                    contentTypesJson = json.encodeToString(listOf(ContentType.MANGA, ContentType.ANIME, ContentType.NOVEL)),
                    websiteUrl = "https://wotaku.wiki/ext/mangayomi",
                    signingKeyFingerprint = null,
                    extensionCatalogueUrl = "https://m2k3a.github.io/mangayomi-extensions/index.json",
                    mihonStoreIndexUrl = null,
                    trust = RepositoryTrust.UNVERIFIED.name,
                    enabled = false,
                    lastSyncedAt = null,
                    extensionsJson = json.encodeToString(
                        listOf(
                            UniversalExtensionManifest(
                                id = "mangayomi.dart.mangadex",
                                name = "MangaDex (Dart)",
                                version = "0.2.8",
                                ecosystem = EcosystemId.MANGAYOMI,
                                contentTypes = listOf(ContentType.MANGA),
                                packageFormat = PackageFormat.DART,
                                repositoryId = "mangayomi-catalogue-preview",
                            ),
                            UniversalExtensionManifest(
                                id = "mangayomi.js.novelbuddy",
                                name = "NovelBuddy (JS)",
                                version = "0.1.4",
                                ecosystem = EcosystemId.MANGAYOMI,
                                contentTypes = listOf(ContentType.NOVEL),
                                packageFormat = PackageFormat.JAVASCRIPT,
                                repositoryId = "mangayomi-catalogue-preview",
                            ),
                        ),
                    ),
                    connectedMihonStore = false,
                ),
            )
        }
    }

    suspend fun importLocalBookFromUri(context: Context, uri: Uri, displayName: String): Result<Long> {
        return runCatching {
            val lower = displayName.lowercase()
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Could not read selected document.")
            val format = when {
                lower.endsWith(".epub") -> NovelFormat.EPUB
                lower.endsWith(".pdf") -> NovelFormat.PDF
                lower.endsWith(".html") || lower.endsWith(".htm") -> NovelFormat.HTML
                lower.endsWith(".cbz") -> NovelFormat.CBZ
                lower.endsWith(".cbr") -> NovelFormat.CBR
                else -> NovelFormat.TXT
            }

            val parsed = when (format) {
                NovelFormat.EPUB -> NovelParser.parseEpub(bytes.inputStream(), displayName.substringBeforeLast('.'))
                NovelFormat.HTML -> NovelParser.parseHtml(bytes.toString(Charsets.UTF_8), displayName.substringBeforeLast('.'))
                NovelFormat.TXT, NovelFormat.INLINE -> NovelParser.parseTxt(bytes.toString(Charsets.UTF_8), displayName.substringBeforeLast('.'))
                NovelFormat.PDF -> com.example.data.novel.ParsedNovelBook(
                    title = displayName.substringBeforeLast('.'),
                    author = "PDF Document",
                    chapters = listOf(
                        com.example.data.novel.ParsedNovelChapter(
                            title = "PDF Document",
                            contentText = "PDF file imported from SAF URI: $uri\nOpen in Reader to view rendered pages.",
                        ),
                    ),
                )
                NovelFormat.CBZ, NovelFormat.CBR -> {
                    val count = if (format == NovelFormat.CBZ) NovelParser.countCbzImagePages(bytes.inputStream()).coerceAtLeast(6) else 8
                    com.example.data.novel.ParsedNovelBook(
                        title = displayName.substringBeforeLast('.'),
                        author = "Comic Archive",
                        chapters = listOf(
                            com.example.data.novel.ParsedNovelChapter(
                                title = "Archive Volume 1 ($count pages)",
                                contentText = "",
                            ),
                        ),
                    )
                }
                NovelFormat.NONE -> error("Unsupported file format")
            }

            val mediaType = if (format == NovelFormat.CBZ || format == NovelFormat.CBR) {
                MediaType.COMIC
            } else {
                MediaType.NOVEL
            }

            val now = System.currentTimeMillis()
            val remoteId = "imported_${sha256Hex(bytes).take(16)}"
            val mangaId = dao.insertManga(
                MangaEntity(
                    sourceId = LOCAL_SOURCE_ID,
                    sourceName = "SAF Import (${format.label})",
                    remoteId = remoteId,
                    url = uri.toString(),
                    title = parsed.title,
                    author = parsed.author,
                    artist = parsed.author,
                    description = "Imported ${format.label} file ($displayName)",
                    genresJson = json.encodeToString(listOf(mediaType.label, format.label)),
                    status = MangaStatus.COMPLETED.name,
                    coverUrl = "",
                    localCoverKey = if (mediaType == MediaType.COMIC) "SOLSTICE" else "GARDEN",
                    inLibrary = true,
                    favoriteAt = now,
                    lastUpdatedAt = now,
                    nextExpectedUpdateAt = null,
                    notes = "",
                    readingModeOverride = null,
                    mediaType = mediaType.name,
                    novelFormat = format.name,
                    localContentUri = uri.toString(),
                ),
            )
            dao.insertChapters(
                parsed.chapters.mapIndexed { idx, ch ->
                    ChapterEntity(
                        mangaId = mangaId,
                        remoteId = "${remoteId}_ch_${idx + 1}",
                        url = "$uri#ch=${idx + 1}",
                        name = ch.title,
                        chapterNumber = (idx + 1).toDouble(),
                        scanlator = format.label,
                        uploadedAt = now,
                        fetchedAt = now,
                        read = false,
                        bookmark = false,
                        lastPageRead = 0,
                        totalPages = ch.contentText.length.coerceAtLeast(10) / 300 + 1,
                        downloaded = true,
                        contentText = ch.contentText,
                        fileChecksum = sha256Hex(bytes),
                    )
                },
            )
            mangaId
        }
    }

    suspend fun searchMangaDex(query: String?): Result<List<Manga>> {
        return mangaDexApi.fetchMangaList(query = query)
    }

    suspend fun openOrImportRemoteManga(manga: Manga): Result<Long> {
        val existing = dao.getMangaByRemoteKey(manga.sourceId, manga.remoteId)
        val mangaId = existing?.id ?: dao.insertManga(manga.toEntity())

        if (manga.sourceId == MangaDexApi.SOURCE_ID) {
            val remoteChapters = mangaDexApi.fetchChapters(mangaId, manga.remoteId)
            remoteChapters.onSuccess { chapters ->
                val merged = chapters.map { ch ->
                    val existingCh = dao.getChapterByRemoteKey(mangaId, ch.remoteId)
                    if (existingCh != null) {
                        existingCh.copy(
                            name = ch.name,
                            uploadedAt = ch.uploadedAt,
                            totalPages = ch.totalPages,
                        )
                    } else {
                        ch.toEntity(mangaId)
                    }
                }
                if (merged.isNotEmpty()) {
                    dao.insertChapters(merged)
                }
            }
        }
        return Result.success(mangaId)
    }

    suspend fun refreshMangaChapters(mangaId: Long): Result<Int> {
        val entity = dao.getMangaById(mangaId) ?: return Result.failure(IllegalArgumentException("Manga not found"))
        if (entity.sourceId != MangaDexApi.SOURCE_ID) {
            return Result.success(0)
        }
        val chaptersResult = mangaDexApi.fetchChapters(mangaId, entity.remoteId)
        return chaptersResult.map { remote ->
            var added = 0
            val toInsert = remote.map { ch ->
                val existing = dao.getChapterByRemoteKey(mangaId, ch.remoteId)
                if (existing != null) {
                    existing.copy(name = ch.name, uploadedAt = ch.uploadedAt, totalPages = ch.totalPages)
                } else {
                    added++
                    ch.toEntity(mangaId)
                }
            }
            if (toInsert.isNotEmpty()) dao.insertChapters(toInsert)
            dao.updateManga(entity.copy(lastUpdatedAt = System.currentTimeMillis()))
            added
        }
    }

    suspend fun refreshLibraryUpdates(): Result<Int> {
        val lib = dao.getLibraryMangaOnce()
        var totalAdded = 0
        for (item in lib) {
            if (item.sourceId == MangaDexApi.SOURCE_ID) {
                refreshMangaChapters(item.id).onSuccess { totalAdded += it }
            }
        }
        return Result.success(totalAdded)
    }

    suspend fun loadReaderPages(manga: Manga, chapter: Chapter): Result<List<ReaderPageSource>> {
        return if (manga.sourceId == MangaDexApi.SOURCE_ID) {
            mangaDexApi.fetchChapterPageUrls(chapter.remoteId).map { urls ->
                urls.mapIndexed { index, url ->
                    ReaderPageSource.RemoteUrl(url = url, index = index, total = urls.size)
                }
            }
        } else {
            val total = chapter.totalPages.coerceAtLeast(6)
            val pages = (0 until total).map { index ->
                ReaderPageSource.LocalPanel(
                    chapterTitle = chapter.name,
                    mangaTitle = manga.title,
                    pageIndex = index,
                    totalPages = total,
                    coverKey = manga.localCoverKey,
                    accentSeed = (manga.id.toInt() * 31 + chapter.id.toInt()),
                )
            }
            Result.success(pages)
        }
    }

    suspend fun getChapterById(chapterId: Long): Chapter? = dao.getChapterById(chapterId)?.toDomain()

    suspend fun getNextChapter(mangaId: Long, currentChapterNumber: Double): Chapter? {
        val chapters = dao.getChaptersForMangaOnce(mangaId).sortedBy { it.chapterNumber }
        return chapters.firstOrNull { it.chapterNumber > currentChapterNumber }?.toDomain()
    }

    suspend fun getPreviousChapter(mangaId: Long, currentChapterNumber: Double): Chapter? {
        val chapters = dao.getChaptersForMangaOnce(mangaId).sortedByDescending { it.chapterNumber }
        return chapters.firstOrNull { it.chapterNumber < currentChapterNumber }?.toDomain()
    }

    suspend fun getFirstUnreadChapter(mangaId: Long): Chapter? {
        val chapters = dao.getChaptersForMangaOnce(mangaId).sortedBy { it.chapterNumber }
        return (chapters.firstOrNull { !it.read } ?: chapters.lastOrNull())?.toDomain()
    }

    suspend fun recordReadingProgress(
        mangaId: Long,
        chapterId: Long,
        pageIndex: Int,
        totalPages: Int,
        sessionDurationMs: Long = 15_000L,
    ) {
        val chapter = dao.getChapterById(chapterId) ?: return
        val effectiveTotal = totalPages.coerceAtLeast(chapter.totalPages).coerceAtLeast(1)
        val completed = pageIndex >= effectiveTotal - 1
        dao.updateChapter(
            chapter.copy(
                lastPageRead = pageIndex.coerceAtLeast(0),
                totalPages = effectiveTotal,
                read = chapter.read || completed,
            ),
        )
        val prefs = preferences.state.first()
        if (!prefs.incognitoMode) {
            val existingHistory = dao.getHistoryForManga(mangaId)
            val accumulated = (existingHistory?.readDurationMs ?: 0L) + sessionDurationMs
            dao.upsertHistory(
                HistoryEntity(
                    id = existingHistory?.id ?: 0L,
                    mangaId = mangaId,
                    chapterId = chapterId,
                    readAt = System.currentTimeMillis(),
                    readDurationMs = accumulated,
                ),
            )
        }
    }

    suspend fun updateVideoPlaybackPosition(
        mangaId: Long,
        chapterId: Long,
        positionMs: Long,
        durationMs: Long,
    ) {
        val safeDuration = durationMs.coerceAtLeast(1L)
        val finished = durationMs > 0L && positionMs >= (durationMs * 0.90).toLong()
        dao.updateChapterPlaybackPosition(
            chapterId = chapterId,
            positionMs = positionMs.coerceAtLeast(0L),
            durationMs = safeDuration,
            read = finished,
        )
        val prefs = preferences.state.first()
        if (!prefs.incognitoMode) {
            val existingHistory = dao.getHistoryForManga(mangaId)
            dao.upsertHistory(
                HistoryEntity(
                    id = existingHistory?.id ?: 0L,
                    mangaId = mangaId,
                    chapterId = chapterId,
                    readAt = System.currentTimeMillis(),
                    readDurationMs = (existingHistory?.readDurationMs ?: 0L) + 10_000L,
                ),
            )
        }
    }

    suspend fun addPageBookmark(mangaId: Long, chapterId: Long, pageIndex: Int, note: String) {
        dao.insertBookmark(
            BookmarkEntity(
                mangaId = mangaId,
                chapterId = chapterId,
                pageIndex = pageIndex,
                note = note.trim().ifBlank { "Page ${pageIndex + 1}" },
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deletePageBookmark(bookmarkId: Long) {
        dao.deleteBookmark(bookmarkId)
    }

    suspend fun toggleLibraryFavorite(mangaId: Long, categoryIds: List<Long>? = null): Boolean {
        val entity = dao.getMangaById(mangaId) ?: return false
        val newFav = !entity.inLibrary
        dao.updateManga(
            entity.copy(
                inLibrary = newFav,
                favoriteAt = if (newFav) System.currentTimeMillis() else null,
            ),
        )
        if (newFav && categoryIds != null) {
            dao.setMangaCategories(mangaId, categoryIds)
        } else if (!newFav) {
            dao.clearCategoriesForManga(mangaId)
        }
        return newFav
    }

    suspend fun setMangaCategories(mangaId: Long, categoryIds: List<Long>) {
        val entity = dao.getMangaById(mangaId) ?: return
        if (!entity.inLibrary) {
            dao.updateManga(entity.copy(inLibrary = true, favoriteAt = System.currentTimeMillis()))
        }
        dao.setMangaCategories(mangaId, categoryIds)
    }

    suspend fun updateMangaNotes(mangaId: Long, notes: String) {
        val entity = dao.getMangaById(mangaId) ?: return
        dao.updateManga(entity.copy(notes = notes))
    }

    suspend fun updateMangaReadingMode(mangaId: Long, mode: ReadingMode?) {
        val entity = dao.getMangaById(mangaId) ?: return
        dao.updateManga(entity.copy(readingModeOverride = mode?.name))
    }

    suspend fun markChaptersRead(chapterIds: List<Long>, read: Boolean) {
        if (chapterIds.isNotEmpty()) dao.markChaptersRead(chapterIds, read)
    }

    suspend fun markAllChaptersReadForManga(mangaIds: List<Long>, read: Boolean) {
        for (mangaId in mangaIds) {
            val chIds = dao.getChaptersForMangaOnce(mangaId).map { it.id }
            if (chIds.isNotEmpty()) dao.markChaptersRead(chIds, read)
        }
    }

    suspend fun bookmarkChapters(chapterIds: List<Long>, bookmarked: Boolean) {
        if (chapterIds.isNotEmpty()) dao.bookmarkChapters(chapterIds, bookmarked)
    }

    suspend fun deleteChapterDownloads(chapterIds: List<Long>) {
        if (chapterIds.isNotEmpty()) dao.setChaptersDownloaded(chapterIds, false)
    }

    fun enqueueDownloads(
        manga: Manga,
        chapters: List<Chapter>,
        priority: DownloadPriority = DownloadPriority.NORMAL,
    ) {
        scope.launch {
            val prefs = preferences.state.first()
            val newTasks = chapters.filter { !it.downloaded }.mapNotNull { ch ->
                val taskId = "${manga.id}_${ch.id}"
                val existing = dao.getDownloadRecord(taskId)
                if (existing != null && existing.status == DownloadStatus.DOWNLOADING.name) return@mapNotNull null
                val record = DownloadRecordEntity(
                    id = taskId,
                    mangaId = manga.id,
                    mangaTitle = manga.title,
                    chapterId = ch.id,
                    chapterName = ch.name,
                    mediaType = manga.mediaType.name,
                    status = DownloadStatus.QUEUED.name,
                    priority = priority.name,
                    progress = 0f,
                    pagesDownloaded = 0,
                    totalPages = ch.totalPages.coerceAtLeast(1),
                    localPath = null,
                    checksumSha256 = null,
                    errorMessage = null,
                    updatedAt = System.currentTimeMillis(),
                )
                dao.upsertDownloadRecord(record)
                record
            }
            if (newTasks.isEmpty()) return@launch

            val ordered = newTasks.sortedByDescending {
                runCatching { DownloadPriority.valueOf(it.priority).weight }.getOrDefault(2)
            }
            for (task in ordered) {
                val total = task.totalPages.coerceAtLeast(1)
                for (step in 1..total) {
                    val live = dao.getDownloadRecord(task.id)
                    if (live == null || live.status == DownloadStatus.PAUSED.name) break
                    dao.upsertDownloadRecord(
                        live.copy(
                            status = DownloadStatus.DOWNLOADING.name,
                            pagesDownloaded = step,
                            progress = step.toFloat() / total.toFloat(),
                            updatedAt = System.currentTimeMillis(),
                        ),
                    )
                    delay(120L)
                }
                val finalCheck = dao.getDownloadRecord(task.id)
                if (finalCheck != null && finalCheck.status != DownloadStatus.PAUSED.name) {
                    val manifestBytes = "akari-offline:${manga.id}:${task.chapterId}:${task.chapterName}".toByteArray()
                    val written = storageManager?.writeFileToSafOrInternal(
                        safTreeUri = prefs.safTreeUri,
                        subFolder = manga.mediaType.name.lowercase(),
                        fileName = "${manga.remoteId}_ch_${task.chapterId}.akari",
                        bytes = manifestBytes,
                        preferSdCard = prefs.sdCardPreferred,
                    )?.getOrNull()
                    val checksum = written?.second ?: sha256Hex(manifestBytes)
                    dao.updateChapterDownloadState(task.chapterId, true, checksum)
                    dao.upsertDownloadRecord(
                        finalCheck.copy(
                            status = DownloadStatus.COMPLETED.name,
                            progress = 1f,
                            pagesDownloaded = total,
                            localPath = written?.first,
                            checksumSha256 = checksum,
                            updatedAt = System.currentTimeMillis(),
                        ),
                    )
                }
            }
        }
    }

    fun pauseOrResumeDownload(taskId: String) {
        scope.launch {
            val existing = dao.getDownloadRecord(taskId) ?: return@launch
            val nextStatus = if (existing.status == DownloadStatus.PAUSED.name) {
                DownloadStatus.QUEUED.name
            } else {
                DownloadStatus.PAUSED.name
            }
            dao.upsertDownloadRecord(existing.copy(status = nextStatus, updatedAt = System.currentTimeMillis()))
        }
    }

    fun cancelDownload(taskId: String) {
        scope.launch { dao.deleteDownloadRecord(taskId) }
    }

    fun clearCompletedDownloads() {
        scope.launch { dao.clearCompletedDownloadRecords() }
    }

    // --- Categories / History / Trackers / Migration ---

    suspend fun createCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val existing = dao.getCategoriesOnce()
        if (existing.any { it.name.equals(trimmed, ignoreCase = true) }) return
        dao.insertCategory(CategoryEntity(name = trimmed, orderIndex = existing.size))
    }

    suspend fun renameCategory(categoryId: Long, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val list = dao.getCategoriesOnce()
        val target = list.firstOrNull { it.id == categoryId } ?: return
        dao.updateCategory(target.copy(name = trimmed))
    }

    suspend fun moveCategory(categoryId: Long, delta: Int) {
        val list = dao.getCategoriesOnce().toMutableList()
        val idx = list.indexOfFirst { it.id == categoryId }
        val targetIdx = idx + delta
        if (idx < 0 || targetIdx !in list.indices) return
        val moved = list.removeAt(idx)
        list.add(targetIdx, moved)
        list.forEachIndexed { index, entity ->
            dao.updateCategory(entity.copy(orderIndex = index))
        }
    }

    suspend fun deleteCategory(categoryId: Long) {
        dao.deleteCategory(categoryId)
    }

    suspend fun removeHistoryEntry(mangaId: Long) {
        dao.deleteHistoryForManga(mangaId)
    }

    suspend fun clearAllHistory() {
        dao.clearAllHistory()
    }

    suspend fun upsertTrack(
        mangaId: Long,
        trackerName: String,
        status: String,
        lastChapterRead: Double,
        totalChapters: Int,
        score: Int,
    ) {
        dao.upsertTrack(
            TrackEntity(
                mangaId = mangaId,
                trackerName = trackerName,
                status = status,
                lastChapterRead = lastChapterRead,
                totalChapters = totalChapters,
                score = score,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteTrack(trackId: Long) {
        dao.deleteTrack(trackId)
    }

    suspend fun migrateManga(sourceMangaId: Long, targetManga: Manga): Long {
        val oldEntity = dao.getMangaById(sourceMangaId)
        val newId = openOrImportRemoteManga(targetManga).getOrThrow()
        val oldCategories = dao.getCategoryIdsForManga(sourceMangaId)
        setMangaCategories(newId, oldCategories)
        if (oldEntity != null) {
            dao.updateManga(oldEntity.copy(inLibrary = false, favoriteAt = null))
        }
        return newId
    }

    // --- Backup & Living Master Payload ---

    suspend fun buildBackupPayload(
        includeSettings: Boolean = true,
        includeExtensions: Boolean = true,
    ): AkariBackupPayload {
        val categories = dao.getCategoriesOnce().map { Category(it.id, it.name, it.orderIndex) }
        val mangaEntities = dao.getLibraryMangaOnce()
        val manga = mangaEntities.map { it.toDomain() }
        val chapters = mangaEntities.flatMap { dao.getChaptersForMangaOnce(it.id) }.map { it.toDomain() }
        val tracks = dao.getAllTracksOnce().map { it.toDomain() }
        val bookmarks = dao.getAllBookmarksOnce().map {
            PageBookmark(it.id, it.mangaId, it.chapterId, it.pageIndex, it.note, it.createdAt)
        }
        val settingsJson = if (includeSettings) preferences.exportSettingsJson() else null
        val extensionsJson = if (includeExtensions) {
            json.encodeToString(dao.getInstalledExtensionsOnce().mapNotNull { it.toDomainOrNull() })
        } else {
            null
        }
        return AkariBackupPayload(
            schemaVersion = 2,
            exportedAt = System.currentTimeMillis(),
            categories = categories,
            manga = manga,
            chapters = chapters,
            tracks = tracks,
            bookmarks = bookmarks,
            settingsJson = settingsJson,
            extensionsJson = extensionsJson,
        )
    }

    suspend fun exportBackupJson(
        includeSettings: Boolean = true,
        includeExtensions: Boolean = true,
    ): String {
        val payload = buildBackupPayload(includeSettings, includeExtensions)
        val encoded = json.encodeToString(payload)
        recordBackupAudit(
            mode = "FULL",
            destination = "Local Export",
            itemCount = payload.manga.size + payload.chapters.size,
            rawBytes = encoded.toByteArray(Charsets.UTF_8),
            encrypted = false,
        )
        return encoded
    }

    suspend fun recordBackupAudit(
        mode: String,
        destination: String,
        itemCount: Int,
        rawBytes: ByteArray,
        encrypted: Boolean,
    ): BackupHistoryEntity {
        val prefs = preferences.state.first()
        val nextVer = prefs.lastBackupVersion + 1
        val checksum = sha256Hex(rawBytes)
        val now = System.currentTimeMillis()
        val entry = BackupHistoryEntity(
            version = nextVer,
            mode = mode,
            destination = destination,
            itemCount = itemCount,
            checksumSha256 = checksum,
            encrypted = encrypted,
            sizeBytes = rawBytes.size.toLong(),
            createdAt = now,
        )
        dao.insertBackupHistory(entry)
        preferences.updatePreferences {
            it.copy(lastBackupVersion = nextVer, lastBackupAt = now)
        }
        return entry
    }

    suspend fun importBackupJson(
        rawJson: String,
        restoreLibrary: Boolean = true,
        restoreSettings: Boolean = true,
        restoreExtensions: Boolean = true,
        conflictPolicy: String = "MERGE_NEWEST",
    ): Result<Int> = runCatching {
        val payload = json.decodeFromString<AkariBackupPayload>(rawJson)
        var importedManga = 0
        if (restoreLibrary) {
            val catIdMap = mutableMapOf<Long, Long>()
            val existingCats = dao.getCategoriesOnce()
            for (cat in payload.categories) {
                val match = existingCats.firstOrNull { it.name.equals(cat.name, ignoreCase = true) }
                val actualId = match?.id ?: dao.insertCategory(CategoryEntity(name = cat.name, orderIndex = cat.orderIndex))
                catIdMap[cat.id] = actualId
            }
            for (m in payload.manga) {
                val existing = dao.getMangaByRemoteKey(m.sourceId, m.remoteId)
                val newId = if (existing != null) {
                    if (conflictPolicy == "OVERWRITE" || m.lastUpdatedAt >= existing.lastUpdatedAt) {
                        dao.updateManga(existing.copy(inLibrary = true, notes = m.notes.ifBlank { existing.notes }))
                    }
                    existing.id
                } else {
                    dao.insertManga(m.copy(id = 0L, inLibrary = true).toEntity())
                }
                importedManga++
                val relatedChapters = payload.chapters.filter { it.mangaId == m.id }
                for (ch in relatedChapters) {
                    val existingCh = dao.getChapterByRemoteKey(newId, ch.remoteId)
                    if (existingCh == null) {
                        dao.insertChapters(listOf(ch.copy(id = 0L, mangaId = newId).toEntity()))
                    } else if (conflictPolicy == "OVERWRITE" || ch.lastPageRead > existingCh.lastPageRead || (ch.read && !existingCh.read)) {
                        dao.updateChapter(
                            existingCh.copy(
                                read = ch.read || existingCh.read,
                                lastPageRead = maxOf(ch.lastPageRead, existingCh.lastPageRead),
                                bookmark = ch.bookmark || existingCh.bookmark,
                            ),
                        )
                    }
                }
            }
        }
        if (restoreSettings && !payload.settingsJson.isNullOrBlank()) {
            preferences.importSettingsJson(payload.settingsJson)
        }
        if (restoreExtensions && !payload.extensionsJson.isNullOrBlank()) {
            val exts = runCatching {
                json.decodeFromString<List<InstalledExtensionState>>(payload.extensionsJson)
            }.getOrDefault(emptyList())
            val now = System.currentTimeMillis()
            exts.forEach { ext -> dao.upsertInstalledExtension(ext.toEntity(now)) }
        }
        importedManga
    }

    // --- Installed Extensions Lifecycle & Crash Recovery ---

    suspend fun installExtension(manifest: UniversalExtensionManifest, approvePermissions: Boolean = false) {
        val now = System.currentTimeMillis()
        val existing = dao.getInstalledExtension(manifest.id)?.toDomainOrNull()
        val next = InstalledExtensionState(
            manifest = manifest,
            installed = true,
            enabled = true,
            trusted = true,
            permissionsApproved = approvePermissions || manifest.permissions.isEmpty(),
            autoUpdate = existing?.autoUpdate ?: true,
            installedVersion = manifest.version,
            latestVersion = manifest.version,
            crashCount = 0,
            lastError = null,
            circuitOpen = false,
            cookies = existing?.cookies ?: emptyMap(),
            customHeaders = existing?.customHeaders ?: emptyMap(),
            customBaseUrl = existing?.customBaseUrl,
        )
        dao.upsertInstalledExtension(next.toEntity(now))
    }

    suspend fun uninstallExtension(extensionId: String) {
        dao.deleteInstalledExtension(extensionId)
    }

    suspend fun setExtensionEnabled(extensionId: String, enabled: Boolean) {
        val existing = dao.getInstalledExtension(extensionId)?.toDomainOrNull() ?: return
        dao.upsertInstalledExtension(existing.copy(enabled = enabled).toEntity(System.currentTimeMillis()))
    }

    suspend fun approveExtensionPermissions(extensionId: String, approved: Boolean) {
        val existing = dao.getInstalledExtension(extensionId)?.toDomainOrNull() ?: return
        dao.upsertInstalledExtension(
            existing.copy(permissionsApproved = approved).toEntity(System.currentTimeMillis()),
        )
    }

    suspend fun updateExtensionConfig(
        extensionId: String,
        customBaseUrl: String?,
        customHeaders: Map<String, String>,
        autoUpdate: Boolean,
    ) {
        val existing = dao.getInstalledExtension(extensionId)?.toDomainOrNull() ?: return
        dao.upsertInstalledExtension(
            existing.copy(
                customBaseUrl = customBaseUrl?.trim()?.ifBlank { null },
                customHeaders = customHeaders,
                autoUpdate = autoUpdate,
            ).toEntity(System.currentTimeMillis()),
        )
    }

    suspend fun recordExtensionCrash(extensionId: String, errorMsg: String) {
        val existing = dao.getInstalledExtension(extensionId)?.toDomainOrNull() ?: return
        val threshold = preferences.state.first().universalSettings.maxCrashThreshold
        val nextCrashes = existing.crashCount + 1
        val tripBreaker = nextCrashes >= threshold
        dao.upsertInstalledExtension(
            existing.copy(
                crashCount = nextCrashes,
                lastError = errorMsg,
                circuitOpen = tripBreaker,
                enabled = if (tripBreaker) false else existing.enabled,
            ).toEntity(System.currentTimeMillis()),
        )
    }

    suspend fun recoverExtensionCircuit(extensionId: String) {
        val existing = dao.getInstalledExtension(extensionId)?.toDomainOrNull() ?: return
        dao.upsertInstalledExtension(
            existing.copy(
                crashCount = 0,
                lastError = null,
                circuitOpen = false,
                enabled = true,
            ).toEntity(System.currentTimeMillis()),
        )
    }

    // --- AKARI Universal Extension Hub ---

    suspend fun addUniversalRepository(
        id: String,
        name: String,
        indexUrl: String,
        extensionCatalogueUrl: String,
        signingKeyFingerprint: String,
        mihonStoreIndexUrl: String,
    ): RepositoryAddOutcome {
        val issues = AkariSettingsValidator.validateRepositoryInput(
            id = id,
            name = name,
            indexUrl = indexUrl,
            catalogueUrl = extensionCatalogueUrl,
            signingKeyFingerprint = signingKeyFingerprint,
            mihonStoreIndexUrl = mihonStoreIndexUrl,
        )
        if (issues.isNotEmpty()) return RepositoryAddOutcome.Invalid(issues)

        val trimmedId = id.trim()
        val trimmedUrl = indexUrl.trim()
        val existing = dao.observeUniversalRepositories().first()
        if (existing.any { it.id.equals(trimmedId, ignoreCase = true) }) {
            return RepositoryAddOutcome.DuplicateId
        }
        if (existing.any { it.indexUrl.equals(trimmedUrl, ignoreCase = true) }) {
            return RepositoryAddOutcome.DuplicateUrl
        }

        dao.upsertUniversalRepository(
            UniversalRepositoryEntity(
                id = trimmedId,
                name = name.trim(),
                indexUrl = trimmedUrl,
                ecosystemsJson = json.encodeToString(listOf(EcosystemId.MIHON)),
                contentTypesJson = json.encodeToString(listOf(ContentType.MANGA)),
                websiteUrl = null,
                signingKeyFingerprint = signingKeyFingerprint.trim().ifBlank { null },
                extensionCatalogueUrl = extensionCatalogueUrl.trim().ifBlank { null },
                mihonStoreIndexUrl = mihonStoreIndexUrl.trim().ifBlank { null },
                trust = RepositoryTrust.UNVERIFIED.name,
                enabled = false,
                lastSyncedAt = null,
                extensionsJson = "[]",
                connectedMihonStore = false,
            ),
        )
        return RepositoryAddOutcome.Added
    }

    suspend fun trustUniversalRepository(id: String) {
        val entity = dao.getUniversalRepositoryById(id) ?: return
        dao.upsertUniversalRepository(entity.copy(trust = RepositoryTrust.USER_TRUSTED.name, enabled = true))
    }

    suspend fun setUniversalRepositoryEnabled(id: String, enabled: Boolean) {
        val entity = dao.getUniversalRepositoryById(id) ?: return
        dao.upsertUniversalRepository(entity.copy(enabled = enabled))
    }

    suspend fun revokeUniversalRepository(id: String) {
        val entity = dao.getUniversalRepositoryById(id) ?: return
        dao.upsertUniversalRepository(entity.copy(trust = RepositoryTrust.REVOKED.name, enabled = false))
    }

    suspend fun removeUniversalRepository(id: String) {
        dao.deleteUniversalRepository(id)
    }

    suspend fun syncUniversalRepository(id: String, syncCatalogue: Boolean): RepositorySyncResult {
        val initial = dao.getUniversalRepositoryById(id)
            ?: return RepositorySyncResult.Failure("Repository no longer exists.")
        val result = universalSyncService.syncRepository(initial.toDomain(), syncCatalogue)
        if (result is RepositorySyncResult.Success) {
            val current = dao.getUniversalRepositoryById(id)
                ?: return RepositorySyncResult.Failure("Repository was removed during sync.")
            val isTrusted = current.trust == RepositoryTrust.USER_TRUSTED.name ||
                current.trust == RepositoryTrust.SIGNATURE_VERIFIED.name
            if (!isTrusted || !current.enabled) {
                return RepositorySyncResult.Failure("Repository trust or enablement changed during sync.")
            }
            val nextTrust = if (result.signatureVerified) {
                RepositoryTrust.SIGNATURE_VERIFIED.name
            } else {
                current.trust
            }
            dao.upsertUniversalRepository(
                current.copy(
                    trust = nextTrust,
                    lastSyncedAt = System.currentTimeMillis(),
                    extensionsJson = json.encodeToString(result.extensions),
                    name = result.manifest?.name ?: current.name,
                ),
            )
        }
        return result
    }

    suspend fun connectMihonStore(repositoryId: String): MihonStoreConnectOutcome {
        val repo = dao.getUniversalRepositoryById(repositoryId)
            ?: return MihonStoreConnectOutcome.Failed("Repository not found.")
        val storeUrl = repo.mihonStoreIndexUrl
            ?: return MihonStoreConnectOutcome.Failed("No Mihon store index URL declared.")
        val existing = dao.observeExtensionStores().first()
        if (existing.any { it.url.equals(storeUrl, ignoreCase = true) }) {
            return MihonStoreConnectOutcome.AlreadyConnected
        }
        dao.upsertExtensionStore(
            ExtensionStoreEntity(
                url = storeUrl,
                name = repo.name,
                signingKeyFingerprint = repo.signingKeyFingerprint,
                addedAt = System.currentTimeMillis(),
            ),
        )
        dao.upsertUniversalRepository(repo.copy(connectedMihonStore = true))
        return MihonStoreConnectOutcome.Connected
    }

    suspend fun addExtensionStore(name: String, url: String): Boolean {
        if (!AkariSettingsValidator.isValidHttpsUrl(url.trim())) return false
        dao.upsertExtensionStore(
            ExtensionStoreEntity(
                url = url.trim(),
                name = name.trim().ifBlank { "Custom Mihon Store" },
                signingKeyFingerprint = null,
                addedAt = System.currentTimeMillis(),
            ),
        )
        return true
    }

    suspend fun removeExtensionStore(url: String) {
        dao.deleteExtensionStore(url)
    }

    // --- Mappers ---

    private fun MangaEntity.toDomain(): Manga = Manga(
        id = id,
        sourceId = sourceId,
        sourceName = sourceName,
        remoteId = remoteId,
        url = url,
        title = title,
        author = author,
        artist = artist,
        description = description,
        genres = runCatching { json.decodeFromString<List<String>>(genresJson) }.getOrDefault(emptyList()),
        status = runCatching { MangaStatus.valueOf(status) }.getOrDefault(MangaStatus.UNKNOWN),
        coverUrl = coverUrl,
        localCoverKey = localCoverKey,
        inLibrary = inLibrary,
        favoriteAt = favoriteAt,
        lastUpdatedAt = lastUpdatedAt,
        nextExpectedUpdateAt = nextExpectedUpdateAt,
        notes = notes,
        readingModeOverride = readingModeOverride?.let { runCatching { ReadingMode.valueOf(it) }.getOrNull() },
        mediaType = runCatching { MediaType.valueOf(mediaType) }.getOrDefault(MediaType.MANGA),
        novelFormat = runCatching { NovelFormat.valueOf(novelFormat) }.getOrDefault(NovelFormat.NONE),
        localContentUri = localContentUri,
        streamUrl = streamUrl,
    )

    private fun Manga.toEntity(): MangaEntity = MangaEntity(
        id = id,
        sourceId = sourceId,
        sourceName = sourceName,
        remoteId = remoteId,
        url = url,
        title = title,
        author = author,
        artist = artist,
        description = description,
        genresJson = json.encodeToString(genres),
        status = status.name,
        coverUrl = coverUrl,
        localCoverKey = localCoverKey,
        inLibrary = inLibrary,
        favoriteAt = favoriteAt,
        lastUpdatedAt = lastUpdatedAt,
        nextExpectedUpdateAt = nextExpectedUpdateAt,
        notes = notes,
        readingModeOverride = readingModeOverride?.name,
        mediaType = mediaType.name,
        novelFormat = novelFormat.name,
        localContentUri = localContentUri,
        streamUrl = streamUrl,
    )

    private fun ChapterEntity.toDomain(): Chapter = Chapter(
        id = id,
        mangaId = mangaId,
        remoteId = remoteId,
        url = url,
        name = name,
        chapterNumber = chapterNumber,
        scanlator = scanlator,
        uploadedAt = uploadedAt,
        fetchedAt = fetchedAt,
        read = read,
        bookmark = bookmark,
        lastPageRead = lastPageRead,
        totalPages = totalPages,
        downloaded = downloaded,
        contentText = contentText,
        mediaUrl = mediaUrl,
        subtitleUrl = subtitleUrl,
        durationMs = durationMs,
        positionMs = positionMs,
        introStartMs = introStartMs,
        introEndMs = introEndMs,
        outroStartMs = outroStartMs,
        fileChecksum = fileChecksum,
    )

    private fun Chapter.toEntity(overrideMangaId: Long = mangaId): ChapterEntity = ChapterEntity(
        id = id,
        mangaId = overrideMangaId,
        remoteId = remoteId,
        url = url,
        name = name,
        chapterNumber = chapterNumber,
        scanlator = scanlator,
        uploadedAt = uploadedAt,
        fetchedAt = fetchedAt,
        read = read,
        bookmark = bookmark,
        lastPageRead = lastPageRead,
        totalPages = totalPages,
        downloaded = downloaded,
        contentText = contentText,
        mediaUrl = mediaUrl,
        subtitleUrl = subtitleUrl,
        durationMs = durationMs,
        positionMs = positionMs,
        introStartMs = introStartMs,
        introEndMs = introEndMs,
        outroStartMs = outroStartMs,
        fileChecksum = fileChecksum,
    )

    private fun TrackEntity.toDomain(): TrackEntry = TrackEntry(
        id = id,
        mangaId = mangaId,
        trackerName = trackerName,
        status = status,
        lastChapterRead = lastChapterRead,
        totalChapters = totalChapters,
        score = score,
        updatedAt = updatedAt,
    )

    private fun DownloadRecordEntity.toDomain(): DownloadItem = DownloadItem(
        id = id,
        mangaId = mangaId,
        mangaTitle = mangaTitle,
        chapterId = chapterId,
        chapterName = chapterName,
        status = runCatching { DownloadStatus.valueOf(status) }.getOrDefault(DownloadStatus.QUEUED),
        progress = progress,
        pagesDownloaded = pagesDownloaded,
        totalPages = totalPages,
        mediaType = runCatching { MediaType.valueOf(mediaType) }.getOrDefault(MediaType.MANGA),
        priority = runCatching { DownloadPriority.valueOf(priority) }.getOrDefault(DownloadPriority.NORMAL),
        localPath = localPath,
        checksumSha256 = checksumSha256,
        errorMessage = errorMessage,
    )

    private fun InstalledExtensionState.toEntity(now: Long): InstalledExtensionEntity = InstalledExtensionEntity(
        id = manifest.id,
        manifestJson = json.encodeToString(manifest),
        installed = installed,
        enabled = enabled,
        trusted = trusted,
        permissionsApproved = permissionsApproved,
        autoUpdate = autoUpdate,
        installedVersion = installedVersion,
        latestVersion = latestVersion,
        crashCount = crashCount,
        lastError = lastError,
        circuitOpen = circuitOpen,
        cookiesJson = json.encodeToString(cookies),
        customHeadersJson = json.encodeToString(customHeaders),
        customBaseUrl = customBaseUrl,
        updatedAt = now,
    )

    private fun InstalledExtensionEntity.toDomainOrNull(): InstalledExtensionState? = runCatching {
        InstalledExtensionState(
            manifest = json.decodeFromString<UniversalExtensionManifest>(manifestJson),
            installed = installed,
            enabled = enabled,
            trusted = trusted,
            permissionsApproved = permissionsApproved,
            autoUpdate = autoUpdate,
            installedVersion = installedVersion,
            latestVersion = latestVersion,
            crashCount = crashCount,
            lastError = lastError,
            circuitOpen = circuitOpen,
            cookies = runCatching { json.decodeFromString<Map<String, String>>(cookiesJson) }.getOrDefault(emptyMap()),
            customHeaders = runCatching { json.decodeFromString<Map<String, String>>(customHeadersJson) }.getOrDefault(emptyMap()),
            customBaseUrl = customBaseUrl,
        )
    }.getOrNull()

    private fun UniversalRepositoryEntity.toDomain(): UniversalRepositoryRecord {
        val ecosystems = runCatching { json.decodeFromString<List<EcosystemId>>(ecosystemsJson) }
            .getOrDefault(listOf(EcosystemId.MIHON))
        val contentTypes = runCatching { json.decodeFromString<List<ContentType>>(contentTypesJson) }
            .getOrDefault(listOf(ContentType.MANGA))
        val extensions = runCatching { json.decodeFromString<List<UniversalExtensionManifest>>(extensionsJson) }
            .getOrDefault(emptyList())
        return UniversalRepositoryRecord(
            manifest = UniversalRepositoryManifest(
                id = id,
                name = name,
                indexUrl = indexUrl,
                ecosystems = ecosystems,
                contentTypes = contentTypes,
                websiteUrl = websiteUrl,
                signingKeyFingerprint = signingKeyFingerprint,
                extensionCatalogueUrl = extensionCatalogueUrl,
                mihonStoreIndexUrl = mihonStoreIndexUrl,
            ),
            trust = runCatching { RepositoryTrust.valueOf(trust) }.getOrDefault(RepositoryTrust.UNVERIFIED),
            enabled = enabled,
            lastSyncedAt = lastSyncedAt,
            extensions = extensions,
            connectedMihonStore = connectedMihonStore,
        )
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        const val LOCAL_SOURCE_ID = "akari_local"
        const val LOCAL_SOURCE_NAME = "AKARI Local Archive"
    }
}
