package com.akari.reader.data.local

import com.akari.reader.data.model.ContentFormat
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.MangaStatus
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.RepositoryTrust
import com.akari.reader.data.model.TrackReadingStatus
import com.akari.reader.data.model.TrackerService
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.data.model.UniversalRepositoryManifest
import com.akari.reader.data.preferences.AkariPreferences
import kotlinx.coroutines.flow.first

object DatabaseSeeder {

    suspend fun seedIfEmpty(db: AkariDatabase, prefs: AkariPreferences) {
        val mangaDao = db.mangaDao()
        if (mangaDao.count() > 0) return

        val categoryDao = db.categoryDao()
        val chapterDao = db.chapterDao()
        val historyDao = db.historyDao()
        val trackDao = db.trackDao()
        val glossaryDao = db.glossaryDao()

        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 86_400_000L

        val catMangaId = categoryDao.insert(CategoryEntity(name = "Manga", sortOrder = 0))
        val catWebtoonsId = categoryDao.insert(CategoryEntity(name = "Webtoons", sortOrder = 1))
        val catNovelsId = categoryDao.insert(CategoryEntity(name = "Light Novels", sortOrder = 2))

        // 1. Cyber Courier (Manga - in Library)
        val cyberId = mangaDao.insert(
            MangaEntity(
                sourceId = 1001L,
                sourceName = "Akari Showcase",
                url = "akari://cyber-courier",
                title = "Neon Courier: Zero Hour",
                author = "Haruka Sato",
                artist = "Ren Takahashi",
                description = "In rain-drenched Neo-Tokyo 2099, data courier Rei runs encrypted memory shards across corporate rooftops until a corrupted lantern signal rewrites the city grid.",
                genresCsv = "Cyberpunk, Action, Sci-Fi, Mystery",
                status = MangaStatus.ONGOING,
                coverKey = "cyber",
                inLibrary = true,
                favoriteAt = now - 5 * day,
                readingMode = ReadingMode.RIGHT_TO_LEFT,
                contentFormat = ContentFormat.MANGA,
                notes = "Watch for the recurring 'Lantern Protocol' cipher in Chapter 3.",
                lastUpdate = now - 2 * hour,
            ),
        )
        categoryDao.insertCrossRef(MangaCategoryCrossRef(cyberId, catMangaId))

        val cyberChapters = listOf(
            ChapterEntity(
                mangaId = cyberId,
                url = "akari://cyber-courier/ch-1",
                name = "Chapter 1: Rain Over Shinjuku",
                chapterNumber = 1f,
                scanlator = "Akari Editorial",
                read = true,
                lastPageRead = 5,
                totalPages = 6,
                dateUpload = now - 14 * day,
                downloaded = true,
                artworkStyle = "cyber",
            ),
            ChapterEntity(
                mangaId = cyberId,
                url = "akari://cyber-courier/ch-2",
                name = "Chapter 2: Dead Drop Signal",
                chapterNumber = 2f,
                scanlator = "Akari Editorial",
                read = false,
                bookmark = true,
                lastPageRead = 2,
                totalPages = 6,
                dateUpload = now - 7 * day,
                downloaded = true,
                artworkStyle = "cyber",
            ),
            ChapterEntity(
                mangaId = cyberId,
                url = "akari://cyber-courier/ch-3",
                name = "Chapter 3: Lantern Protocol",
                chapterNumber = 3f,
                scanlator = "Akari Editorial",
                read = false,
                lastPageRead = 0,
                totalPages = 6,
                dateUpload = now - 2 * hour,
                downloaded = false,
                artworkStyle = "cyber",
            ),
        )
        chapterDao.insertAll(cyberChapters)
        val cyberInserted = chapterDao.getForMangaAscending(cyberId)
        if (cyberInserted.size >= 2) {
            historyDao.upsert(
                HistoryEntity(
                    mangaId = cyberId,
                    chapterId = cyberInserted[1].id,
                    readAt = now - 3 * hour,
                    readDurationMs = 1_420_000L,
                ),
            )
        }
        trackDao.upsert(
            TrackEntity(
                mangaId = cyberId,
                tracker = TrackerService.ANILIST,
                remoteTitle = "Neon Courier: Zero Hour",
                status = TrackReadingStatus.READING,
                lastChapterRead = 1f,
                totalChapters = 24,
                score = 8.5f,
            ),
        )

        // 2. Astrolabe Spire (Fantasy Webtoon - in Library)
        val fantasyId = mangaDao.insert(
            MangaEntity(
                sourceId = 1001L,
                sourceName = "Akari Showcase",
                url = "akari://astrolabe-spire",
                title = "Chronicles of the Sky Astrolabe",
                author = "Aoi Minato",
                artist = "Aoi Minato",
                description = "Apprentice cartographer Lyra inherits a brass astrolabe capable of charting drifting sky libraries suspended above the cloud sea.",
                genresCsv = "Fantasy, Adventure, Drama",
                status = MangaStatus.ONGOING,
                coverKey = "fantasy",
                inLibrary = true,
                favoriteAt = now - 9 * day,
                readingMode = ReadingMode.LONG_STRIP,
                contentFormat = ContentFormat.WEBTOON,
                notes = "Long-strip mode fits the vertical tower panels best.",
                lastUpdate = now - 1 * day,
            ),
        )
        categoryDao.insertCrossRef(MangaCategoryCrossRef(fantasyId, catWebtoonsId))

        val fantasyChapters = listOf(
            ChapterEntity(
                mangaId = fantasyId,
                url = "akari://astrolabe-spire/ep-1",
                name = "Ep. 1: Brass & Horizon",
                chapterNumber = 1f,
                scanlator = "Starlight Scans",
                read = true,
                lastPageRead = 5,
                totalPages = 6,
                dateUpload = now - 10 * day,
                downloaded = true,
                artworkStyle = "fantasy",
            ),
            ChapterEntity(
                mangaId = fantasyId,
                url = "akari://astrolabe-spire/ep-2",
                name = "Ep. 2: The Floating Archive",
                chapterNumber = 2f,
                scanlator = "Starlight Scans",
                read = false,
                lastPageRead = 0,
                totalPages = 6,
                dateUpload = now - 1 * day,
                downloaded = false,
                artworkStyle = "fantasy",
            ),
        )
        chapterDao.insertAll(fantasyChapters)
        val fantasyInserted = chapterDao.getForMangaAscending(fantasyId)
        if (fantasyInserted.isNotEmpty()) {
            historyDao.upsert(
                HistoryEntity(
                    mangaId = fantasyId,
                    chapterId = fantasyInserted[0].id,
                    readAt = now - 2 * day,
                    readDurationMs = 980_000L,
                ),
            )
        }

        // 3. Coastal Bookshop Cafe (Slice of Life Light Novel - in Library)
        val sliceId = mangaDao.insert(
            MangaEntity(
                sourceId = 0L,
                sourceName = "Local Source",
                url = "local://coastal-bookshop",
                title = "Letters from the Seaside Bookshop",
                author = "Kenji Mori",
                artist = "Sora Fujita",
                description = "Every afternoon at three, a stray ginger tabby curls beside the sunny window of Umibe Books while visitors leave handwritten margins in borrowed paperbacks.",
                genresCsv = "Slice of Life, Light Novel, Iyashikei",
                status = MangaStatus.COMPLETED,
                coverKey = "slice",
                inLibrary = true,
                favoriteAt = now - 12 * day,
                readingMode = ReadingMode.NOVEL_TEXT,
                contentFormat = ContentFormat.NOVEL,
                notes = "Great candidate for testing AKARI's novel translation & glossary tools.",
                lastUpdate = now - 4 * day,
            ),
        )
        categoryDao.insertCrossRef(MangaCategoryCrossRef(sliceId, catNovelsId))

        chapterDao.insertAll(
            listOf(
                ChapterEntity(
                    mangaId = sliceId,
                    url = "local://coastal-bookshop/ch-1",
                    name = "Chapter 1: Salt Air and Iced Coffee",
                    chapterNumber = 1f,
                    scanlator = "Local EPUB",
                    read = true,
                    lastPageRead = 0,
                    totalPages = 1,
                    dateUpload = now - 8 * day,
                    downloaded = true,
                    textContent = """
                        The brass bell above Umibe Books chimed twice whenever the sea breeze blew harder than usual from Kamakura Bay.

                        Mikan, the shop's resident ginger tabby, barely lifted an ear from the stack of sun-warmed paperbacks. Outside the wide timber window, fishing boats traced quiet silver wakes across the afternoon water.

                        "Another iced coffee, Nao?" Kenji asked from behind the counter, wiping condensation from a tall glass.

                        "Please. And someone left a folded postcard inside the second volume of Autumn Lanterns again."

                        She slid the pale cream card across the oak table. In neat fountain-pen ink, a single line read: 'The tide always returns what the harbor forgets.'
                    """.trimIndent(),
                ),
                ChapterEntity(
                    mangaId = sliceId,
                    url = "local://coastal-bookshop/ch-2",
                    name = "Chapter 2: Margin Notes at Dusk",
                    chapterNumber = 2f,
                    scanlator = "Local EPUB",
                    read = false,
                    lastPageRead = 0,
                    totalPages = 1,
                    dateUpload = now - 4 * day,
                    downloaded = true,
                    textContent = """
                        By five o'clock, the cedar shelves turned amber in the low coastal light. Nao opened the ledger where regular patrons recorded translations of regional idioms and forgotten harbor names.

                        Each entry carried a small pencil sketch—an old lighthouse, a paper lantern floating over dark water, a stray cat curled beneath an awning.

                        "If we catalog every note," Kenji murmured, turning on the counter lamp, "this shop stops being a bookstore and becomes a map."
                    """.trimIndent(),
                ),
            ),
        )

        // 4. Browse-only catalog entries (not yet in library)
        val extraId = mangaDao.insert(
            MangaEntity(
                sourceId = 1002L,
                sourceName = "Inkwell Press",
                url = "inkwell://midnight-lanterns",
                title = "Midnight Paper Lanterns",
                author = "Yuki Hoshino",
                artist = "Yuki Hoshino",
                description = "A folklore archivist investigates vanished town festivals where paper lanterns light memories from a century ago.",
                genresCsv = "Supernatural, Mystery, Historical",
                status = MangaStatus.ONGOING,
                coverKey = "banner",
                inLibrary = false,
                readingMode = ReadingMode.RIGHT_TO_LEFT,
                contentFormat = ContentFormat.MANGA,
                lastUpdate = now - 3 * day,
            ),
        )
        chapterDao.insertAll(
            listOf(
                ChapterEntity(
                    mangaId = extraId,
                    url = "inkwell://midnight-lanterns/ch-1",
                    name = "Chapter 1: Festival of Sparks",
                    chapterNumber = 1f,
                    scanlator = "Inkwell",
                    totalPages = 6,
                    dateUpload = now - 3 * day,
                    artworkStyle = "fantasy",
                ),
                ChapterEntity(
                    mangaId = extraId,
                    url = "inkwell://midnight-lanterns/ch-2",
                    name = "Chapter 2: The Quiet Shrine",
                    chapterNumber = 2f,
                    scanlator = "Inkwell",
                    totalPages = 6,
                    dateUpload = now - 1 * day,
                    artworkStyle = "fantasy",
                ),
            ),
        )

        // Glossary entries
        glossaryDao.upsert(
            GlossaryEntity(
                sourceTerm = "Akari (灯り)",
                targetTerm = "Lantern Light",
                note = "Keep capitalized when referring to the network protocol.",
                seriesTitle = "Neon Courier: Zero Hour",
            ),
        )
        glossaryDao.upsert(
            GlossaryEntity(
                sourceTerm = "Umibe-do",
                targetTerm = "Umibe Books",
                note = "Coastal bookstore name.",
                seriesTitle = "Letters from the Seaside Bookshop",
            ),
        )

        // Seed universal extension repositories if empty
        val snapshot = prefs.settingsFlow.first()
        if (snapshot.universalRepositories.isEmpty()) {
            prefs.saveUniversalRepositories(
                listOf(
                    UniversalRepository(
                        manifest = UniversalRepositoryManifest(
                            id = "akari-official-index",
                            name = "Akari Verified Catalogue",
                            indexUrl = "https://extensions.akari.local/index.min.json",
                            ecosystems = setOf(ExtensionEcosystem.MIHON, ExtensionEcosystem.LNREADER),
                            contentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.NOVEL),
                            signingKeyFingerprint = "a4f9c2e1b803",
                        ),
                        trust = RepositoryTrust.SIGNATURE_VERIFIED,
                        enabled = true,
                        extensions = listOf(
                            UniversalExtensionManifest(
                                id = "org.akari.showcase",
                                name = "Akari Showcase",
                                version = "1.4.2",
                                ecosystem = ExtensionEcosystem.MIHON,
                                contentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.WEBTOON),
                                capabilities = setOf(
                                    ExtensionCapability.CATALOGUE,
                                    ExtensionCapability.SEARCH,
                                    ExtensionCapability.CHAPTER_LIST,
                                    ExtensionCapability.PAGE_RESOLUTION,
                                    ExtensionCapability.DOWNLOAD,
                                ),
                                permissions = setOf("network.https"),
                                compatibility = com.akari.reader.data.model.CompatibilityLevel.NATIVE,
                                installed = true,
                            ),
                            UniversalExtensionManifest(
                                id = "org.akari.inkwell",
                                name = "Inkwell Press",
                                version = "1.1.0",
                                ecosystem = ExtensionEcosystem.MANGAYOMI,
                                contentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC),
                                capabilities = setOf(
                                    ExtensionCapability.CATALOGUE,
                                    ExtensionCapability.SEARCH,
                                    ExtensionCapability.CHAPTER_LIST,
                                ),
                                permissions = setOf("network.https"),
                                compatibility = com.akari.reader.data.model.CompatibilityLevel.BRIDGED,
                                installed = true,
                            ),
                            UniversalExtensionManifest(
                                id = "org.akari.novels",
                                name = "Harbor Light Novels",
                                version = "2.0.1",
                                ecosystem = ExtensionEcosystem.LNREADER,
                                contentTypes = setOf(ExtensionContentType.LIGHT_NOVEL, ExtensionContentType.NOVEL),
                                capabilities = setOf(
                                    ExtensionCapability.CATALOGUE,
                                    ExtensionCapability.SEARCH,
                                    ExtensionCapability.NOVEL_CONTENT,
                                ),
                                permissions = setOf("network.https"),
                                compatibility = com.akari.reader.data.model.CompatibilityLevel.BRIDGED,
                                installed = false,
                            ),
                        ),
                    ),
                ),
            )
        }
    }
}
