package com.akari.reader

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.HistoryEntity
import com.akari.reader.data.local.MangaEntity
import com.akari.reader.data.model.CompatibilityLevel
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.preferences.AkariPreferences
import com.akari.reader.data.repository.AkariRepository
import com.akari.reader.ecosystem.EcosystemCatalogExport
import com.akari.reader.ecosystem.EcosystemCompatibilityStage
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemMediaItem
import com.akari.reader.ecosystem.EcosystemProtocolParsers
import com.akari.reader.ecosystem.EcosystemRegistry
import com.akari.reader.ui.screens.browse.BrowseViewModel
import com.akari.reader.ui.screens.browse.UniversalExtensionsScreen
import com.akari.reader.ui.theme.AkariTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AkariUniversalEcosystemRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AkariDatabase
    private lateinit var prefs: AkariPreferences
    private lateinit var repository: AkariRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, AkariDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = AkariPreferences(context)
        repository = AkariRepository(context = context, db = db, prefs = prefs)
    }

    @After
    fun tearDown() {
        repository.ecosystemManager.runtimeManager.disposeAll()
        db.close()
    }

    @Test
    fun lazyRuntimeInitializationHonestVerificationAndReaderAnimeBridgesPersistInRoom() = runTest {
        val manager = repository.ecosystemManager

        // Lazy startup: zero heavy runtimes initialized until explicitly requested
        assertFalse(manager.runtimeManager.isInitialized(ExtensionEcosystem.MIHON))
        assertFalse(manager.runtimeManager.isInitialized(ExtensionEcosystem.STREMIO_ADDON))

        // Offline contract verification produces honest CONFIGURATION_REQUIRED / PARTIAL (zero false Full Compatible)
        val verified = manager.verifyAllEcosystems(verifyLive = false)
        assertEquals(33, verified.size)
        assertEquals(0, verified.values.count { it.stage.isFullyCompatible })
        assertEquals(31, verified.values.count { it.stage == EcosystemCompatibilityStage.CONFIGURATION_REQUIRED })
        assertEquals(2, verified.values.count { it.stage == EcosystemCompatibilityStage.PARTIAL })
        assertTrue(manager.runtimeManager.isInitialized(ExtensionEcosystem.MIHON))

        // Disable runtime cleanly cancels & uninitializes
        manager.disableRuntime(ExtensionEcosystem.MIHON)
        assertFalse(manager.runtimeManager.isInitialized(ExtensionEcosystem.MIHON))

        // Reader Bridge: Manga pages cached as JSON file & opened in Room
        val mangaMedia = EcosystemMediaItem(
            id = "m-1",
            ecosystem = ExtensionEcosystem.MIHON,
            sourceId = "mihon-default",
            title = "Echoes of Neo-Osaka",
            url = "https://example.org/manga/echoes",
            contentType = ExtensionContentType.MANGA,
        )
        val mangaUnit = EcosystemContentUnit(
            id = "u-1",
            mediaId = "m-1",
            ecosystem = ExtensionEcosystem.MIHON,
            title = "Chapter 1",
            number = 1f,
            url = "https://example.org/manga/echoes/1",
            pageUrls = listOf("https://cdn.example.org/1.jpg", "https://cdn.example.org/2.jpg"),
            contentType = ExtensionContentType.MANGA,
        )
        val (mangaId, chapterId) = repository.openEcosystemMangaOrNovelUnitInAkari(
            ExtensionEcosystem.MIHON,
            mangaMedia,
            mangaUnit,
            isNovel = false,
        ).getOrThrow()
        val storedMangaChapter = db.chapterDao().getById(chapterId)!!
        assertEquals(mangaId, storedMangaChapter.mangaId)
        assertEquals(2, storedMangaChapter.totalPages)
        assertTrue(storedMangaChapter.localArchivePath!!.endsWith(".json"))

        // Novel Bridge: Light novel text persisted directly into ChapterEntity
        val novelMedia = EcosystemMediaItem(
            id = "n-1",
            ecosystem = ExtensionEcosystem.LNREADER,
            sourceId = "ln-default",
            title = "Harbor Lanterns LN",
            url = "https://example.org/novel/harbor",
            contentType = ExtensionContentType.LIGHT_NOVEL,
        )
        val novelUnit = EcosystemContentUnit(
            id = "nu-1",
            mediaId = "n-1",
            ecosystem = ExtensionEcosystem.LNREADER,
            title = "Prologue",
            number = 1f,
            url = "https://example.org/novel/harbor/1",
            inlineText = "Chapter text rendered inside Akari Novel Reader.",
            contentType = ExtensionContentType.LIGHT_NOVEL,
        )
        val (_, novelChId) = repository.openEcosystemMangaOrNovelUnitInAkari(
            ExtensionEcosystem.LNREADER,
            novelMedia,
            novelUnit,
            isNovel = true,
        ).getOrThrow()
        assertEquals("Chapter text rendered inside Akari Novel Reader.", db.chapterDao().getById(novelChId)?.textContent)

        // Anime Bridge: History persisted in Room
        val animeMedia = EcosystemMediaItem(
            id = "a-1",
            ecosystem = ExtensionEcosystem.ANIYOMI,
            sourceId = "aniyomi-default",
            title = "Sky Astrolabe OVA",
            url = "https://example.org/anime/astrolabe",
            contentType = ExtensionContentType.ANIME,
        )
        val animeUnit = EcosystemContentUnit(
            id = "au-1",
            mediaId = "a-1",
            ecosystem = ExtensionEcosystem.ANIYOMI,
            title = "Episode 1",
            number = 1f,
            url = "https://example.org/anime/astrolabe/ep1",
            streamUrl = "https://cdn.example.org/ep1.m3u8",
            contentType = ExtensionContentType.ANIME,
        )
        repository.recordAnimeWatchProgress(ExtensionEcosystem.ANIYOMI, animeMedia, animeUnit, elapsedMs = 45_000L, completed = false)
        val history = db.historyDao().observeHistory().first()
        assertTrue(history.any { it.manga.title == "Sky Astrolabe OVA" })
    }

    @Test
    fun roomPersistenceSurvivesRestartAndUninstallPreservesLibrary() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "akari_restart_persist_test.db"
        context.deleteDatabase(dbName)

        val db1 = Room.databaseBuilder(context, AkariDatabase::class.java, dbName)
            .addMigrations(AkariDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        val repo1 = AkariRepository(context = context, db = db1, prefs = prefs)
        repo1.awaitInitialized()

        // Install extension, disable it, verify contract, and add user library data
        val manifest = UniversalExtensionManifest(
            id = "pkg.mihon.persist",
            name = "Persist Demo",
            version = "1.0.0",
            ecosystem = ExtensionEcosystem.MIHON,
            contentTypes = setOf(ExtensionContentType.MANGA),
            capabilities = setOf(ExtensionCapability.CATALOGUE, ExtensionCapability.SEARCH),
            permissions = setOf("network.https"),
            compatibility = CompatibilityLevel.BRIDGED,
        )
        repo1.ecosystemManager.installExtension(manifest, "repo-persist").getOrThrow()
        repo1.disableExtension(ExtensionEcosystem.MIHON, manifest.id).getOrThrow()
        repo1.ecosystemManager.verifyEcosystemContract(ExtensionEcosystem.MIHON, verifyLive = false).getOrThrow()

        val libraryMangaId = db1.mangaDao().insert(
            MangaEntity(
                sourceId = 2000L + ExtensionEcosystem.MIHON.ordinal,
                sourceName = "Mihon",
                url = "https://example.org/persist/series",
                title = "Saved Library Series",
                inLibrary = true,
            ),
        )
        val libraryChapterId = db1.chapterDao().insert(
            ChapterEntity(
                mangaId = libraryMangaId,
                url = "https://example.org/persist/ch1",
                name = "Chapter 1",
                chapterNumber = 1f,
                read = true,
            ),
        )
        db1.historyDao().upsert(
            HistoryEntity(
                mangaId = libraryMangaId,
                chapterId = libraryChapterId,
                readAt = 123_456L,
                readDurationMs = 5_000L,
            ),
        )

        repo1.ecosystemManager.runtimeManager.disposeAll()
        db1.close()

        // Simulate app restart with fresh DB & repository instance
        val db2 = Room.databaseBuilder(context, AkariDatabase::class.java, dbName)
            .addMigrations(AkariDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        try {
            val repo2 = AkariRepository(context = context, db = db2, prefs = prefs)
            repo2.awaitInitialized()

            val restored = repo2.ecosystemManager.installer.getInstalled(manifest.id)
            assertNotNull("Installed extension must survive restart", restored)
            assertFalse("Disabled state must survive restart", restored!!.enabled)
            assertEquals("1.0.0", restored.manifest.version)

            val restoredSnap = repo2.ecosystemManager.healthMonitor.snapshotsFlow.value[ExtensionEcosystem.MIHON]
            assertNotNull("Verification evidence must survive restart", restoredSnap?.verificationEvidence)
            assertEquals(EcosystemCompatibilityStage.CONFIGURATION_REQUIRED, restoredSnap?.stage)

            // Uninstalling extension must NOT delete user library, chapters, or history
            assertTrue(repo2.ecosystemManager.uninstallExtension(ExtensionEcosystem.MIHON, manifest.id).isSuccess)
            assertNotNull(db2.mangaDao().getById(libraryMangaId))
            assertNotNull(db2.chapterDao().getById(libraryChapterId))
            assertTrue(db2.historyDao().getAll().any { it.chapterId == libraryChapterId })
        } finally {
            db2.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun universalExtensionsScreenRendersAll33AndVerifiesHonestlyInComposeUi() {
        val viewModel = BrowseViewModel(repository)

        composeRule.setContent {
            AkariTheme {
                UniversalExtensionsScreen(
                    viewModel = viewModel,
                    onBack = {},
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("verify_all_ecosystems_button").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("ecosystem_summary_counter").assertIsDisplayed()
        composeRule.onNodeWithText("0 / 33 Full Compatible").assertIsDisplayed()

        // Trigger verification across all 33 contracts; unconfigured ecosystems must stay honest
        composeRule.onNodeWithTag("verify_all_ecosystems_button").performClick()
        composeRule.waitUntil(timeoutMillis = 20_000) {
            ShadowLooper.idleMainLooper()
            !viewModel.uiState.value.isVerifyingAll &&
                viewModel.uiState.value.ecosystems.all { it.health.verificationEvidence != null }
        }
        val fullCount = viewModel.uiState.value.ecosystems.count { it.isVerifiedFullyCompatible }
        assertTrue("Only official public MangaDex API may auto-verify without config (got $fullCount)", fullCount <= 1)
        assertEquals(
            EcosystemCompatibilityStage.CONFIGURATION_REQUIRED,
            viewModel.uiState.value.ecosystems.first { it.descriptor.ecosystem == ExtensionEcosystem.KOMGA }.stage,
        )
        composeRule.onNodeWithText("$fullCount / 33 Full Compatible").assertIsDisplayed()

        // Search filter locates Komga cleanly and displays Config Required status
        composeRule.onNodeWithTag("ecosystem_search_input").performTextInput("Komga")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            viewModel.uiState.value.filteredEcosystems.any { it.descriptor.stableId == "komga" }
        }
        composeRule.onNodeWithTag("ecosystems_lazy_list").performScrollToNode(hasTestTag("ecosystem_card_komga"))
        composeRule.onNodeWithTag("ecosystem_card_komga").assertIsDisplayed()
    }

    @Test
    fun bundledCatalogAssetJsonMatchesAll33RegistryDescriptors() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val raw = context.assets.open("third-party-extension-ecosystems.json").bufferedReader().use { it.readText() }
        assertFalse(raw.contains("akari.local", ignoreCase = true))
        val parsed = EcosystemProtocolParsers.json.decodeFromString<EcosystemCatalogExport>(raw)
        val registryDescriptors = EcosystemRegistry().allDescriptors
        assertEquals(33, parsed.totalCount)
        assertEquals(33, parsed.ecosystems.size)
        assertEquals(registryDescriptors, parsed.ecosystems)
    }
}
