package eu.kanade.tachiyomi

import android.content.Context
import android.view.KeyEvent
import androidx.test.core.app.ApplicationProvider
import akari.core.database.AkariDatabase
import akari.core.database.LibraryRepository
import akari.core.database.MangaReaderSettingsRepository
import akari.core.database.SettingsRepository
import akari.core.media.LibraryEntry
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReaderSettingsScope
import akari.core.media.MangaReadingMode
import akari.core.media.MediaType
import akari.core.media.catalog.DeviceHardwareCapabilities
import akari.core.media.catalog.MangaReader19CategoryCatalog
import akari.core.media.catalog.ReaderDrawerCategory
import akari.core.media.catalog.ReaderSettingStateAdapter
import akari.feature.readers.DeviceHardwareDetector
import akari.feature.readers.MangaHardwareInputHandler
import akari.feature.readers.MangaImagePipeline
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30, 35])
class Reader19CategoryCatalogRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: AkariDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = AkariDatabase.createInMemory(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `catalog defines all 800 numbered settings across 19 exact category drawers`() {
        val all = MangaReader19CategoryCatalog.allEntries
        assertEquals(800, all.size)

        val numbers = all.map { it.number }
        assertEquals((1..800).toList(), numbers)
        assertEquals(800, all.map { it.specId }.distinct().size)

        val expectedCounts = listOf(
            50, 50, 26, 36, 60, 24, 32, 49, 53, 45,
            20, 48, 129, 38, 33, 27, 31, 31, 18,
        )
        assertEquals(800, expectedCounts.sum())
        assertEquals(19, ReaderDrawerCategory.entries.size)

        ReaderDrawerCategory.entries.forEachIndexed { idx, cat ->
            val catEntries = MangaReader19CategoryCatalog.entriesForCategory(cat)
            assertEquals("Expected ${expectedCounts[idx]} for ${cat.exactTitle}", expectedCounts[idx], cat.expectedCount)
            assertEquals("Actual count mismatch for ${cat.exactTitle}", expectedCounts[idx], catEntries.size)
            assertEquals(cat.rangeStart, catEntries.first().number)
            assertEquals(cat.rangeEnd, catEntries.last().number)
            assertTrue(
                "Every category must organize items into subcategories",
                MangaReader19CategoryCatalog.subcategoriesForCategory(cat).isNotEmpty(),
            )
        }
    }

    @Test
    fun `global search finds settings by number spec id exact name and bengali synonym`() {
        val byNumber = MangaReader19CategoryCatalog.searchAll("494")
        assertTrue(byNumber.isNotEmpty())
        assertEquals(494, byNumber.first().entry.number)
        assertEquals(ReaderDrawerCategory.DOWNLOADS, byNumber.first().entry.drawerCategory)

        val bySpecId = MangaReader19CategoryCatalog.searchAll("SET-721")
        assertTrue(bySpecId.isNotEmpty())
        assertEquals(ReaderDrawerCategory.FONTS_THEMES_AND_PROFILES, bySpecId.first().entry.drawerCategory)

        val byExactTitle = MangaReader19CategoryCatalog.searchAll("Grayscale Filter")
        assertTrue(byExactTitle.any { it.entry.drawerCategory == ReaderDrawerCategory.IMAGE_PROCESSING })

        val byBengali = MangaReader19CategoryCatalog.searchAll("ওসিআর")
        assertTrue(byBengali.any { it.entry.drawerCategory == ReaderDrawerCategory.OCR_AND_TRANSLATION })
    }

    @Test
    fun `state adapter binds updates and resets cleanly across global device and per manga scopes`() = runTest {
        val libRepo = LibraryRepository(db)
        val settingsRepo = SettingsRepository(context)
        val mangaRepo = MangaReaderSettingsRepository(db, settingsRepo)

        libRepo.upsertDeduped(LibraryEntry(id = "manga_drawer_test", mediaType = MediaType.MANGA, title = "Drawer Test"))

        val modeEntry = MangaReader19CategoryCatalog.findByNumber(1)!!
        val contrastEntry = MangaReader19CategoryCatalog.findByNumber(342)!!

        val (gMode, _) = ReaderSettingStateAdapter.applyValue(modeEntry, MangaReadingMode.LTR.label)
        mangaRepo.updateInScope("manga_drawer_test", MangaReaderSettingsScope.GLOBAL) { s, o -> gMode(s) to o }
        assertEquals(
            MangaReadingMode.LTR.label,
            ReaderSettingStateAdapter.readValueString(modeEntry, mangaRepo.observeEffectiveSettings("manga_drawer_test").first().resolved),
        )

        val (_, dContrast) = ReaderSettingStateAdapter.applyValue(contrastEntry, "1.30")
        mangaRepo.updateInScope("manga_drawer_test", MangaReaderSettingsScope.DEVICE) { s, o -> s to dContrast(o) }
        assertEquals(
            "1.30",
            ReaderSettingStateAdapter.readValueString(contrastEntry, mangaRepo.observeEffectiveSettings("manga_drawer_test").first().resolved),
        )

        // Single setting reset clears Device override on Image Processing item while keeping Global reading mode
        val (gResetContrast, oResetContrast) = ReaderSettingStateAdapter.resetEntry(contrastEntry)
        mangaRepo.updateInScope("manga_drawer_test", MangaReaderSettingsScope.DEVICE) { s, o ->
            gResetContrast(s) to oResetContrast(o)
        }
        val afterSingleReset = mangaRepo.observeEffectiveSettings("manga_drawer_test").first()
        assertEquals(MangaReadingMode.LTR, afterSingleReset.resolved.readingMode)
        assertEquals(1.0f, afterSingleReset.resolved.pageContrastBoost, 0.01f)

        // Extended custom setting write + resetCategory cleans all category items
        val customDownloadEntry = MangaReader19CategoryCatalog.entriesForCategory(ReaderDrawerCategory.DOWNLOADS).first {
            it.backingKey.startsWith("custom_")
        }
        val (gDl, oDl) = ReaderSettingStateAdapter.applyValue(customDownloadEntry, "CustomVal")
        mangaRepo.updateInScope("manga_drawer_test", MangaReaderSettingsScope.MANGA) { s, o -> gDl(s) to oDl(o) }
        assertEquals(
            "CustomVal",
            ReaderSettingStateAdapter.readValueString(customDownloadEntry, mangaRepo.observeEffectiveSettings("manga_drawer_test").first().resolved),
        )

        val (gCatReset, oCatReset) = ReaderSettingStateAdapter.resetCategory(ReaderDrawerCategory.DOWNLOADS)
        mangaRepo.updateInScope("manga_drawer_test", MangaReaderSettingsScope.MANGA) { s, o -> gCatReset(s) to oCatReset(o) }
        assertFalse(
            ReaderSettingStateAdapter.isModifiedFromDefault(
                customDownloadEntry,
                mangaRepo.observeEffectiveSettings("manga_drawer_test").first().resolved,
            ),
        )
    }

    @Test
    fun `hardware detector reports honest availability and image pipeline filters apply safely`() {
        val caps = DeviceHardwareDetector.detect(context)
        assertFalse(caps.isEInkDisplay)

        val summaries = MangaReader19CategoryCatalog.summarizeCategories(DeviceHardwareCapabilities(isEInkDisplay = false))
        val einkSummary = summaries.first { it.category == ReaderDrawerCategory.EINK_AND_SCREEN_OPTIMIZATION }
        assertFalse(einkSummary.hardwareAvailable)
        assertTrue(einkSummary.hardwareNotice.contains("Unavailable"))

        val defaultFilter = MangaImagePipeline.buildPageColorFilter(
            grayscale = false,
            invertColors = false,
            highContrast = false,
            pageContrastBoost = 1.0f,
            colorTemperatureShift = 0f,
        )
        assertNull(defaultFilter)

        val tunedFilter = MangaImagePipeline.buildPageColorFilter(
            grayscale = false,
            invertColors = false,
            highContrast = false,
            pageContrastBoost = 1.25f,
            colorTemperatureShift = 0.4f,
        )
        assertNotNull(tunedFilter)
    }

    @Test
    fun `volume key handler honors multi page step count`() {
        var nextCalls = 0
        var prevCalls = 0
        val handled = MangaHardwareInputHandler.handleKeyDown(
            keyCode = KeyEvent.KEYCODE_VOLUME_DOWN,
            settings = MangaReaderSettings(
                volumeKeyNavigation = true,
                invertVolumeKeys = false,
                volumeButtonStepPages = 2,
            ),
            onNextPage = { nextCalls++ },
            onPrevPage = { prevCalls++ },
            onToggleMenu = {},
        )
        assertTrue(handled)
        assertEquals(2, nextCalls)
        assertEquals(0, prevCalls)
    }
}
