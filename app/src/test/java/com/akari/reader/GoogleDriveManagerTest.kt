package com.akari.reader

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.core.model.StoragePreferences
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.cloud.DriveFileItem
import com.akari.reader.data.cloud.GoogleDriveManager
import com.akari.reader.data.storage.AkariStorageManager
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class GoogleDriveManagerTest {

    private lateinit var server: MockWebServer
    private lateinit var context: Context
    private lateinit var credentialStore: SecureCredentialStore
    private lateinit var storageManager: AkariStorageManager
    private lateinit var driveManager: GoogleDriveManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        server = MockWebServer()
        server.start()
        credentialStore = SecureCredentialStore(context)
        credentialStore.saveDriveSession(
            accessToken = "drive_test_access_token_xyz",
            expiresAtEpochMs = System.currentTimeMillis() + 600_000L,
            scopesCsv = GoogleDriveManager.SCOPE_DRIVE_FILE,
        )
        storageManager = AkariStorageManager(context)
        driveManager = GoogleDriveManager(
            context = context,
            credentialStore = credentialStore,
            storageManager = storageManager,
            driveApiBaseUrl = server.url("/drive/v3").toString().trimEnd('/'),
            driveUploadBaseUrl = server.url("/upload/drive/v3").toString().trimEnd('/'),
            injectedClient = OkHttpClient(),
        )
    }

    @After
    fun tearDown() {
        credentialStore.clearDriveSession()
        server.shutdown()
    }

    @Test
    fun `listFiles parses folders pagination and search queries`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "nextPageToken": "page_2_tok",
                      "files": [
                        {"id":"fld_1","name":"Light Novels","mimeType":"application/vnd.google-apps.folder","modifiedTime":"2026-11-29T00:00:00Z"},
                        {"id":"file_1","name":"Vol1.epub","mimeType":"application/epub+zip","size":"2048","modifiedTime":"2026-11-29T01:00:00Z"}
                      ]
                    }
                    """.trimIndent(),
                ),
        )

        val result = driveManager.listFiles(folderId = "root", searchQuery = "Vol1")
        assertTrue(result.isSuccess)
        val page = result.getOrThrow()
        assertEquals("page_2_tok", page.nextPageToken)
        assertEquals(2, page.files.size)
        assertTrue(page.files[0].isFolder)
        assertEquals("Vol1.epub", page.files[1].name)
        assertEquals(2048L, page.files[1].sizeBytes)

        val req = server.takeRequest()
        assertEquals("Bearer drive_test_access_token_xyz", req.getHeader("Authorization"))
        assertTrue(req.path.orEmpty().contains("Vol1"))
    }

    @Test
    fun `downloadFile and uploadEncryptedBackup and stream builder work end to end`() = runBlocking {
        val samplePayload = "AKARI_SAMPLE_EPUB_BYTES".toByteArray()
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(samplePayload.decodeToString()),
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """{"id":"backup_id_99","name":"akari_test.akarienc","mimeType":"application/octet-stream","size":"12"}""",
                ),
        )

        val item = DriveFileItem(
            id = "file_dl_1",
            name = "chapter.txt",
            mimeType = "text/plain",
            sizeBytes = samplePayload.size.toLong(),
            modifiedTime = "",
            isFolder = false,
        )
        val dlRes = driveManager.downloadFile(item, StoragePreferences())
        assertTrue(dlRes.isSuccess)
        val savedFile = File(Uri.parse(dlRes.getOrThrow()).path!!)
        assertTrue(savedFile.exists())
        assertEquals("AKARI_SAMPLE_EPUB_BYTES", savedFile.readText())
        savedFile.delete()

        val tempBackup = File(context.cacheDir, "akari_test.akarienc").apply {
            writeText("ENCRYPTED_DATA")
        }
        val uploadRes = driveManager.uploadEncryptedBackup(tempBackup)
        tempBackup.delete()
        assertTrue(uploadRes.isSuccess)
        assertEquals("backup_id_99", uploadRes.getOrThrow().id)

        val stream = driveManager.buildAuthenticatedVideoStream("vid_123").getOrThrow()
        assertTrue(stream.streamUrl.endsWith("/files/vid_123?alt=media"))
        assertEquals("Bearer drive_test_access_token_xyz", stream.headers["Authorization"])
    }

    @Test
    fun `http 401 clears stored drive session cleanly`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401).setBody("{\"error\":\"invalid_token\"}"))
        assertTrue(driveManager.hasValidSession())
        val res = driveManager.listFiles()
        assertTrue(res.isFailure)
        assertFalse("401 response should clear stored Drive session", driveManager.hasValidSession())
    }
}
