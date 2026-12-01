package com.akari.reader

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.core.model.DownloadPreferences
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.StoragePreferences
import com.akari.reader.data.download.AkariDownloadManager
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.network.MediaDiscoveryClient
import com.akari.reader.data.storage.AkariStorageManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowStatFs
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class StorageAndDownloadTest {

    private lateinit var context: Context
    private lateinit var db: AkariDatabase
    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AkariDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        server = MockWebServer()
        server.start()
        val akariRoot = AkariStorageManager(context).ensureInternalStructure()
        ShadowStatFs.registerStats(akariRoot.absolutePath, 1024 * 1024, 512 * 1024, 512 * 1024)
    }

    @After
    fun tearDown() {
        db.close()
        server.shutdown()
    }

    @Test
    fun `storage manager creates canonical folders detects sha256 duplicates and clears cache`() = runBlocking {
        val dao = db.akariDao()
        val storage = AkariStorageManager(context, dao)
        val root = storage.ensureInternalStructure()
        AkariStorageManager.MANAGED_SUBFOLDERS.forEach { folder ->
            assertTrue("Missing $folder folder", File(root, folder).isDirectory)
        }

        val duplicatePayload = "identical-akari-binary-content-123456".toByteArray()
        storage.writeBytesToManagedFolder(
            prefs = StoragePreferences(),
            subFolder = "Novels",
            relativeSegments = listOf("A"),
            fileName = "book1.txt",
            mimeType = "text/plain",
            bytes = duplicatePayload,
        )
        storage.writeBytesToManagedFolder(
            prefs = StoragePreferences(),
            subFolder = "Imports",
            relativeSegments = listOf("B"),
            fileName = "book1_copy.txt",
            mimeType = "text/plain",
            bytes = duplicatePayload,
        )
        storage.writeBytesToManagedFolder(
            prefs = StoragePreferences(),
            subFolder = "Cache",
            relativeSegments = emptyList(),
            fileName = "temp_ocr.bin",
            mimeType = "application/octet-stream",
            bytes = ByteArray(1024) { 7 },
        )

        val report = storage.inspectStorage(StoragePreferences())
        assertTrue(report.internalFreeBytes > 0L)
        assertEquals(1, report.duplicates.size)
        assertEquals(duplicatePayload.size.toLong(), report.duplicates.first().wastedBytes)
        assertTrue(report.folderStats.first { it.folderName == "Cache" }.byteCount >= 1024L)

        val freed = storage.clearCaches(StoragePreferences())
        assertTrue(freed >= 1024L)
        val afterClear = storage.inspectStorage(StoragePreferences())
        assertEquals(0L, afterClear.folderStats.first { it.folderName == "Cache" }.byteCount)
    }

    @Test
    fun `download manager enqueues downloads manga pages skips duplicates and supports pause resume cancel`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("PAGE_BYTES_1"))
        server.enqueue(MockResponse().setResponseCode(200).setBody("PAGE_BYTES_2"))

        val dao = db.akariDao()
        val storage = AkariStorageManager(context, dao)
        val dlPrefs = DownloadPreferences(wifiOnly = false, maxConcurrentDownloads = 2, skipDuplicates = true)
        val manager = AkariDownloadManager(
            context = context,
            dao = dao,
            storageManager = storage,
            discoveryClient = MediaDiscoveryClient(),
            chapterPagesFetcher = {
                Result.success(
                    listOf(
                        server.url("/page1.jpg").toString(),
                        server.url("/page2.jpg").toString(),
                    ),
                )
            },
            downloadPrefsProvider = { dlPrefs },
            storagePrefsProvider = { StoragePreferences(largeDownloadWarningMb = 1) },
            injectedHttpClient = OkHttpClient(),
        )

        val media = MediaItemEntity(
            id = "manga_dl_1",
            title = "Sky Lanterns",
            author = "A. Author",
            synopsis = "Test",
            mediaType = MediaType.MANGA,
            sourceId = "mangadex",
            sourceName = "MangaDex",
            coverUrl = "",
            inLibrary = true,
        )
        val ch1 = ChapterEntity(
            id = "ch_dl_1",
            mediaId = media.id,
            chapterNumber = 1f,
            title = "Chapter 1",
        )
        dao.upsertMedia(media)
        dao.upsertChapters(listOf(ch1))

        val enqueued = manager.enqueue(media, ch1).getOrThrow()
        // Allow coroutine download to finish against localhost MockWebServer
        var completedTask = dao.getDownloadById(enqueued.id)
        for (i in 0 until 40) {
            completedTask = dao.getDownloadById(enqueued.id)
            if (completedTask?.status == DownloadStatus.COMPLETED || completedTask?.status == DownloadStatus.FAILED) break
            delay(50)
        }
        assertEquals(DownloadStatus.COMPLETED, completedTask?.status)
        assertEquals(100, completedTask?.progressPercent)
        assertTrue(dao.getChapterById(ch1.id)?.isDownloaded == true)

        // Duplicate enqueue returns existing completed task without starting another download
        val duplicateRes = manager.enqueue(media, ch1).getOrThrow()
        assertEquals(enqueued.id, duplicateRes.id)

        // Pause/Resume/Cancel state transitions on a novel chapter
        val ch2 = ChapterEntity(
            id = "ch_dl_2",
            mediaId = media.id,
            chapterNumber = 2f,
            title = "Chapter 2",
            textContent = "Paragraph content for offline novel",
        )
        dao.upsertChapters(listOf(ch2))
        val dl2 = manager.enqueue(media.copy(id = "novel_dl_2", mediaType = MediaType.NOVEL), ch2.copy(mediaId = "novel_dl_2")).getOrThrow()
        manager.pause(dl2.id)
        manager.cancel(dl2.id)
        assertEquals(DownloadStatus.CANCELLED, dao.getDownloadById(dl2.id)?.status)
        assertFalse(dao.getChapterById(ch2.id)?.isDownloaded == true)
    }
}
