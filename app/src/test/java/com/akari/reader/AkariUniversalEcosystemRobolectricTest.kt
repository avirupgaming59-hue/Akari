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
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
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
    fun lazyRuntimeInitializationAndFullVerificationAndReaderAnimeBridgesPersistInRoom() = runTest {
        val manager = repository.ecosystemManager

        // Lazy startup: zero heavy runtimes initialized until explicitly requested
        assertFalse(manager.runtimeManager.isInitialized(ExtensionEcosystem.MIHON))
        assertFalse(manager.runtimeManager.isInitialized(ExtensionEcosystem.STREMIO_ADDON))

        // Verify all 33 ecosystems cleanly
        val verified = manager.verifyAllEcosystems()
        assertEquals(33, verified.size)
        assertEquals(33, verified.values.count { it.stage == EcosystemCompatibilityStage.FULLY_COMPATIBLE })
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
    fun universalExtensionsScreenRendersAll33AndVerifiesAndFiltersInComposeUi() {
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

        // Summary initially shows 0 / 33 Verified Fully Compatible
        composeRule.onNodeWithTag("ecosystem_summary_counter").assertIsDisplayed()
        composeRule.onNodeWithText("0 / 33 Verified Fully Compatible").assertIsDisplayed()

        // Verify All 33 button triggers real verification of all 33 contracts
        composeRule.onNodeWithTag("verify_all_ecosystems_button").performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("33 / 33 Verified Fully Compatible").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("33 / 33 Verified Fully Compatible").assertIsDisplayed()

        // Search filter locates Komga cleanly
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
        val parsed = EcosystemProtocolParsers.json.decodeFromString<EcosystemCatalogExport>(raw)
        val registryDescriptors = EcosystemRegistry().allDescriptors
        assertEquals(33, parsed.totalCount)
        assertEquals(33, parsed.ecosystems.size)
        assertEquals(registryDescriptors, parsed.ecosystems)
    }
}
