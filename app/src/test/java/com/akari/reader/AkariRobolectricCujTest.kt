package com.akari.reader

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.BookmarkEntity
import com.akari.reader.data.local.CustomLanguagePackEntity
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.ui.theme.buildAkariColorScheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AkariRobolectricCujTest {

    private lateinit var db: AkariDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AkariDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches AKARI branding`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("AKARI", context.getString(R.string.app_name))
    }

    @Test
    fun `amoled theme uses pure black background and custom accent`() {
        val scheme = buildAkariColorScheme(
            customization = ThemeCustomization(
                themeMode = ThemeMode.AMOLED,
                accentColorArgb = 0xFFD94436L,
            ),
            systemDark = false,
        )
        assertEquals(Color(0xFF000000), scheme.background)
        assertEquals(Color(0xFFD94436L), scheme.primary)
    }

    @Test
    fun `room persists library items bookmarks ecosystems and custom language packs`() = runBlocking {
        val dao = db.akariDao()
        val item = MediaItemEntity(
            id = "test_manga_1",
            title = "Lantern Chronicles",
            author = "Akari Studio",
            synopsis = "Test synopsis",
            mediaType = MediaType.MANGA,
            sourceId = "source_local",
            sourceName = "Local Device",
            coverUrl = "",
            inLibrary = true,
        )
        dao.upsertMedia(item)

        val library = dao.observeLibraryItems().first()
        assertEquals(1, library.size)
        assertEquals("Lantern Chronicles", library.first().title)

        dao.upsertBookmark(
            BookmarkEntity(
                id = "bm_1",
                mediaId = "test_manga_1",
                chapterId = "ch_1",
                chapterTitle = "Chapter 1",
                paragraphIndex = 4,
                excerpt = "Key passage",
            ),
        )
        val bookmarks = dao.observeBookmarksForMedia("test_manga_1").first()
        assertEquals(1, bookmarks.size)
        assertEquals(4, bookmarks.first().paragraphIndex)

        dao.upsertEcosystemSource(
            EcosystemSourceEntity(
                id = "eco_suwayomi_1",
                ecosystemId = "suwayomi",
                name = "Home Suwayomi",
                mediaTypesCsv = "MANGA",
                endpointUrl = "https://suwayomi.example.org",
                healthStatus = "HEALTHY",
            ),
        )
        val ecoSources = dao.observeEcosystemSources().first()
        assertEquals(1, ecoSources.size)
        assertEquals("suwayomi", ecoSources.first().ecosystemId)

        dao.upsertCustomLanguagePack(
            CustomLanguagePackEntity(
                code = "es",
                displayName = "Spanish",
                nativeName = "Español",
                translationsJson = """{"navLibrary":"Biblioteca"}""",
            ),
        )
        val pack = dao.getCustomLanguagePack("es")
        assertEquals("Español", pack?.nativeName)
    }
}
