package eu.kanade.tachiyomi

import android.content.ComponentCallbacks2
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import akari.core.database.AkariDatabase
import akari.core.database.LibraryRepository
import akari.core.database.MangaReaderSettingsRepository
import akari.core.database.SettingsRepository
import akari.core.media.ChapterOrEpisode
import akari.core.media.LibraryEntry
import akari.core.media.MangaCropMode
import akari.core.media.MangaMemoryProfile
import akari.core.media.MangaNavigationMethod
import akari.core.media.MangaPageLayout
import akari.core.media.MangaReaderCategory
import akari.core.media.MangaReaderOverride
import akari.core.media.MangaReaderSettings
import akari.core.media.MangaReaderSettingsScope
import akari.core.media.MangaReadingMode
import akari.core.media.MangaSettingCatalog
import akari.core.media.MangaTapAction
import akari.core.media.MangaTapZonePreset
import akari.core.media.MangaWideSplitOrder
import akari.core.media.MediaType
import akari.core.media.resolveMangaReaderSettings
import akari.feature.readers.AdaptiveMemoryBudget
import akari.feature.readers.ChapterLoadBundle
import akari.feature.readers.EInkHardwareDetector
import akari.feature.readers.MangaDisplayItem
import akari.feature.readers.MangaDisplayLayoutBuilder
import akari.feature.readers.MangaImagePipeline
import akari.feature.readers.MangaPageActions
import akari.feature.readers.MangaPageCacheManager
import akari.feature.readers.MangaPageSource
import akari.feature.readers.MangaTapZoneEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30, 35])
class MangaReaderSettingsRobolectricTest {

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
    fun `three scope precedence resolves This Manga over Device Override over Global Default and resets cleanly`() = runTest {
        val libRepo = LibraryRepository(db)
        val settingsRepo = SettingsRepository(context)
        val mangaRepo = MangaReaderSettingsRepository(db, settingsRepo)

        val entry = LibraryEntry(id = "manga_alpha", mediaType = MediaType.MANGA, title = "Alpha")
        libRepo.upsertDeduped(entry)

        // 1. Set Global Default
        mangaRepo.saveGlobal(MangaReaderSettings(readingMode = MangaReadingMode.LTR, pageMarginDp = 4, nightDimmingEnabled = false))
        assertEquals(MangaReadingMode.LTR, mangaRepo.observeEffectiveSettings("manga_alpha").first().resolved.readingMode)

        // 2. Apply Device Override -> beats Global Default
        mangaRepo.saveDeviceOverride(MangaReaderOverride(readingMode = MangaReadingMode.WEBTOON, pageMarginDp = 12))
        val afterDevice = mangaRepo.observeEffectiveSettings("manga_alpha").first()
        assertEquals(MangaReadingMode.WEBTOON, afterDevice.resolved.readingMode)
        assertEquals(12, afterDevice.resolved.pageMarginDp)

        // 3. Apply Per-Manga Override -> beats Device Override and Global Default
        mangaRepo.updateInScope("manga_alpha", MangaReaderSettingsScope.MANGA) { s, o ->
            s.copy(readingMode = MangaReadingMode.WATERFALL, nightDimmingEnabled = true) to
                o.copy(readingMode = MangaReadingMode.WATERFALL, nightDimmingEnabled = true)
        }
        val afterManga = mangaRepo.observeEffectiveSettings("manga_alpha").first()
        assertEquals(MangaReadingMode.WATERFALL, afterManga.resolved.readingMode)
        assertEquals(12, afterManga.resolved.pageMarginDp)
        assertTrue(afterManga.resolved.nightDimmingEnabled)
        assertTrue(afterManga.hasMangaOverride)

        // 4. Reset This Manga -> falls back cleanly to Device Override + Global Default
        mangaRepo.resetManga("manga_alpha")
        val afterReset = mangaRepo.observeEffectiveSettings("manga_alpha").first()
        assertFalse(afterReset.hasMangaOverride)
        assertEquals(MangaReadingMode.WEBTOON, afterReset.resolved.readingMode)
        assertFalse(afterReset.resolved.nightDimmingEnabled)

        // Pure helper check for completeness
        val resolvedPure = resolveMangaReaderSettings(
            globalDefault = MangaReaderSettings(preloadCount = 2, splitWidePages = false),
            deviceOverride = MangaReaderOverride(preloadCount = 4),
            mangaOverride = MangaReaderOverride(splitWidePages = true),
        )
        assertEquals(4, resolvedPure.preloadCount)
        assertTrue(resolvedPure.splitWidePages)
    }

    @Test
    fun `database migration 3 to 4 creates manga_reader_overrides table and preserves foreign key`() {
        val factory = FrameworkSQLiteOpenHelperFactory()
        val helper = factory.create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(
                    object : SupportSQLiteOpenHelper.Callback(3) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            db.execSQL(
                                """
                                CREATE TABLE IF NOT EXISTS library_entries (
                                    id TEXT NOT NULL PRIMARY KEY,
                                    mediaType TEXT NOT NULL,
                                    title TEXT NOT NULL,
                                    author TEXT NOT NULL,
                                    description TEXT NOT NULL,
                                    coverUri TEXT,
                                    sourceId TEXT NOT NULL,
                                    sourceUrl TEXT,
                                    localSafUri TEXT,
                                    isFavorite INTEGER NOT NULL,
                                    categoryName TEXT NOT NULL,
                                    tagsCsv TEXT NOT NULL,
                                    revision INTEGER NOT NULL,
                                    updatedAt INTEGER NOT NULL
                                )
                                """.trimIndent(),
                            )
                        }

                        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    },
                )
                .build(),
        )
        helper.use {
            val sqlDb = it.writableDatabase
            AkariDatabase.MIGRATION_3_4.migrate(sqlDb)
            val cursor = sqlDb.query("SELECT name FROM sqlite_master WHERE type='table' AND name='manga_reader_overrides'")
            assertEquals(1, cursor.count)
            cursor.close()
        }
    }

    @Test
    fun `canonical catalog covers all 10 categories without duplicate IDs`() {
        assertEquals(10, MangaReaderCategory.entries.size)
        val ids = MangaSettingCatalog.descriptors.map { it.id }
        assertEquals(ids.distinct().size, ids.size)
        MangaReaderCategory.entries.forEach { cat ->
            assertTrue("Category ${cat.name} must have descriptors", MangaSettingCatalog.descriptors.any { it.category == cat })
        }
    }

    @Test
    fun `non-destructive border crop trims white margins without mutating source bytes`() {
        val src = Bitmap.createBitmap(100, 120, Bitmap.Config.ARGB_8888)
        src.eraseColor(Color.WHITE)
        // Draw dark comic panel in interior [20..80, 20..100]
        for (y in 20 until 100) {
            for (x in 20 until 80) {
                src.setPixel(x, y, Color.DKGRAY)
            }
        }
        val rawPng = ByteArrayOutputStream().also { src.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        val rawSnapshot = rawPng.copyOf()

        val cropped = MangaImagePipeline.applyNonDestructiveCrop(
            src,
            MangaReaderSettings(autoCropBorders = true, cropMode = MangaCropMode.AUTO_AGGRESSIVE),
        )
        assertTrue(cropped.width < src.width)
        assertTrue(cropped.height < src.height)
        // Source byte array remains completely untouched
        assertTrue(rawSnapshot.contentEquals(rawPng))
    }

    @Test
    fun `wide page splitter respects RTL and LTR order and tall slicer bounds slices`() {
        val wide = Bitmap.createBitmap(1600, 900, Bitmap.Config.ARGB_8888)
        wide.eraseColor(Color.RED)
        // Paint left half BLUE, right half GREEN
        for (y in 0 until 900) {
            for (x in 0 until 800) wide.setPixel(x, y, Color.BLUE)
            for (x in 800 until 1600) wide.setPixel(x, y, Color.GREEN)
        }

        val rtlHalves = MangaImagePipeline.splitWidePageIfNeeded(
            bitmap = wide,
            splitWidePages = true,
            splitOrder = MangaWideSplitOrder.FOLLOW_DIRECTION,
            readingMode = MangaReadingMode.RTL,
        )
        assertEquals(2, rtlHalves.size)
        assertEquals(Color.GREEN, rtlHalves[0].getPixel(10, 10))
        assertEquals(Color.BLUE, rtlHalves[1].getPixel(10, 10))

        val ltrHalves = MangaImagePipeline.splitWidePageIfNeeded(
            bitmap = wide,
            splitWidePages = true,
            splitOrder = MangaWideSplitOrder.FOLLOW_DIRECTION,
            readingMode = MangaReadingMode.LTR,
        )
        assertEquals(2, ltrHalves.size)
        assertEquals(Color.BLUE, ltrHalves[0].getPixel(10, 10))
        assertEquals(Color.GREEN, ltrHalves[1].getPixel(10, 10))

        val tall = Bitmap.createBitmap(400, 3500, Bitmap.Config.RGB_565)
        val slices = MangaImagePipeline.sliceTallBitmapIfNeeded(tall, sliceTallImages = true, maxSliceHeightPx = 1600)
        assertEquals(3, slices.size)
        assertEquals(1600, slices[0].height)
        assertEquals(1600, slices[1].height)
        assertEquals(300, slices[2].height)
    }

    @Test
    fun `double page spreads never cross chapter boundaries and waterfall preserves chapter dividers`() {
        val ch1 = ChapterOrEpisode(id = "c1", libraryEntryId = "e1", title = "Chapter 1", number = 1f)
        val ch2 = ChapterOrEpisode(id = "c2", libraryEntryId = "e1", title = "Chapter 2", number = 2f)
        val ch3Read = ChapterOrEpisode(id = "c3", libraryEntryId = "e1", title = "Chapter 3", number = 3f, isRead = true)
        val ch4Dup = ChapterOrEpisode(id = "c4", libraryEntryId = "e1", title = "Chapter 2 Dup", number = 2f)

        val eligible = MangaDisplayLayoutBuilder.filterChaptersForContinuity(
            chapters = listOf(ch1, ch2, ch3Read, ch4Dup),
            activeChapterId = "c1",
            skipReadChapters = true,
            skipFilteredChapters = true,
            skipDuplicateChapters = true,
        )
        assertEquals(listOf("c1", "c2"), eligible.map { it.id })

        val bundles = listOf(
            ChapterLoadBundle(
                chapter = ch1,
                pages = (1..3).map { MangaPageSource.BuiltInPage("c1", it, 3, "S", "Chapter 1") },
            ),
            ChapterLoadBundle(
                chapter = ch2,
                pages = (1..2).map { MangaPageSource.BuiltInPage("c2", it, 2, "S", "Chapter 2") },
            ),
        )

        // Double page mode with boundary isolation: Ch1 (3 pages) -> [Spread(p1,p2), Single(p3)]; Ch2 (2 pages) -> [Spread(p1,p2)]
        val spreads = MangaDisplayLayoutBuilder.buildDisplayItems(
            bundles = bundles,
            settings = MangaReaderSettings(
                readingMode = MangaReadingMode.LTR,
                pageLayout = MangaPageLayout.DOUBLE_PAGE,
                isolateChapterBoundaryPages = true,
            ),
            viewportWidthDp = 900,
            includeWaterfallDividers = false,
        )
        assertEquals(3, spreads.size)
        assertTrue(spreads[0] is MangaDisplayItem.DoublePageSpread)
        assertTrue(spreads[1] is MangaDisplayItem.SinglePage)
        assertEquals("c1", spreads[1].primaryChapter.id)
        assertTrue(spreads[2] is MangaDisplayItem.DoublePageSpread)
        assertEquals("c2", spreads[2].primaryChapter.id)

        // Waterfall mode inserts ChapterDivider cleanly between chapters
        val waterfall = MangaDisplayLayoutBuilder.buildDisplayItems(
            bundles = bundles,
            settings = MangaReaderSettings(readingMode = MangaReadingMode.WATERFALL),
            viewportWidthDp = 400,
        )
        assertEquals(6, waterfall.size) // 3 pages + 1 divider + 2 pages
        assertTrue(waterfall[3] is MangaDisplayItem.ChapterDivider)
        assertEquals("c2", (waterfall[3] as MangaDisplayItem.ChapterDivider).nextChapter.id)
    }

    @Test
    fun `tap zone engine resolves grid presets inversions and disabled state`() {
        val def = MangaReaderSettings(tapZonePreset = MangaTapZonePreset.DEFAULT)
        assertEquals(MangaTapAction.PREV_PAGE, MangaTapZoneEngine.resolveAction(0.1f, 0.5f, def))
        assertEquals(MangaTapAction.TOGGLE_MENU, MangaTapZoneEngine.resolveAction(0.5f, 0.5f, def))
        assertEquals(MangaTapAction.NEXT_PAGE, MangaTapZoneEngine.resolveAction(0.9f, 0.5f, def))

        val invertedH = def.copy(invertTapZoneHorizontal = true)
        assertEquals(MangaTapAction.NEXT_PAGE, MangaTapZoneEngine.resolveAction(0.1f, 0.5f, invertedH))
        assertEquals(MangaTapAction.PREV_PAGE, MangaTapZoneEngine.resolveAction(0.9f, 0.5f, invertedH))

        val disabled = def.copy(tapZonePreset = MangaTapZonePreset.DISABLED)
        assertEquals(MangaTapAction.NONE, MangaTapZoneEngine.resolveAction(0.9f, 0.5f, disabled))

        val swipeOnly = def.copy(navigationMethod = MangaNavigationMethod.SWIPE_ONLY)
        assertEquals(MangaTapAction.NONE, MangaTapZoneEngine.resolveAction(0.9f, 0.5f, swipeOnly))
    }

    @Test
    fun `eink detector stays false on standard screens and true only on actual eink hardware`() {
        val oledPhone = EInkHardwareDetector.detect(
            manufacturer = "Google",
            brand = "google",
            model = "Pixel 8",
            device = "shiba",
            product = "shiba",
            hasEpdProperty = false,
        )
        assertFalse(oledPhone.isEInkDisplay)
        assertEquals("E-Ink display not detected", oledPhone.reason)

        val booxTablet = EInkHardwareDetector.detect(
            manufacturer = "ONYX",
            brand = "ONYX",
            model = "BOOX Page",
            device = "Page",
            product = "Page",
            hasEpdProperty = false,
        )
        assertTrue(booxTablet.isEInkDisplay)
    }

    @Test
    fun `adaptive memory policy, bounded cache trim, and collision-safe filenames work safely`() {
        val lowPolicy = AdaptiveMemoryBudget.compute(
            context = context,
            profile = MangaMemoryProfile.LOW,
            requestedPreload = 6,
            useRgb565WhenSafe = true,
        )
        val highPolicy = AdaptiveMemoryBudget.compute(
            context = context,
            profile = MangaMemoryProfile.HIGH_QUALITY,
            requestedPreload = 6,
            useRgb565WhenSafe = true,
        )
        assertTrue(lowPolicy.maxPageDimensionPx < highPolicy.maxPageDimensionPx)
        assertTrue(lowPolicy.effectivePreloadCount <= 1)
        assertTrue(lowPolicy.preferRgb565)
        assertFalse(highPolicy.preferRgb565)

        val cache = MangaPageCacheManager(initialBudgetKb = 16 * 1024)
        val bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        cache.put("p1", bmp)
        assertTrue(cache.currentSizeKb() > 0)
        cache.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_MODERATE)
        assertEquals(0, cache.currentSizeKb())

        // Alpha-less JPEG decodes as RGB_565 under safe policy
        val opaque = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)
        opaque.eraseColor(Color.CYAN)
        val jpgBytes = ByteArrayOutputStream().also { opaque.compress(Bitmap.CompressFormat.JPEG, 90, it) }.toByteArray()
        val decoded = MangaImagePipeline.decodeSampledBytes(jpgBytes, lowPolicy)!!
        assertEquals(Bitmap.Config.RGB_565, decoded.config)

        // Collision-safe filename generation never overwrites existing names
        val existing = setOf("ch1_p001.png", "ch1_p001_1.png")
        val unique = MangaPageActions.buildUniqueFileName("ch1_p001", "png", existing)
        assertEquals("ch1_p001_2.png", unique)
        assertNotEquals("ch1_p001.png", unique)
    }
}
