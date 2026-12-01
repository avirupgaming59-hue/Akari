package com.akari.reader

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.backup.BackupManager
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.BookmarkEntity
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.local.PreferencesRepository
import com.akari.reader.data.local.TranslationMemoryEntity
import com.akari.reader.data.network.LocalImportResult
import com.akari.reader.data.network.LocalMediaImporter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class SecurityAndBackupTest {

    @Test
    fun `archive traversal and oversized zip entry checks reject malicious payloads`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val traversal = runCatching { LocalMediaImporter.validateArchiveEntryName("../../evil.png") }.exceptionOrNull()
        assertNotNull("Expected path traversal rejection", traversal)

        val absolutePath = runCatching { LocalMediaImporter.validateArchiveEntryName("/etc/passwd") }.exceptionOrNull()
        assertNotNull("Expected leading slash rejection", absolutePath)

        val baseDir = File(context.cacheDir, "zip_confinement_test").apply { mkdirs() }
        val confinementErr = runCatching { LocalMediaImporter.safeChildFile(baseDir, "../escape.png") }.exceptionOrNull()
        assertNotNull("Expected canonical escape rejection", confinementErr)

        // Zip bomb guard: limit to 32 bytes while entry contains 128 bytes
        val zipBytes = ByteArrayOutputStream().use { baos ->
            ZipOutputStream(baos).use { zos ->
                zos.putNextEntry(ZipEntry("page1.png"))
                zos.write(ByteArray(128) { 1 })
                zos.closeEntry()
            }
            baos.toByteArray()
        }
        val sizeErr = ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            zis.nextEntry
            runCatching { LocalMediaImporter.readZipEntryBounded(zis, maxBytes = 32L) }.exceptionOrNull()
        }
        assertNotNull("Expected oversized entry rejection", sizeErr)

        // Malicious CBZ file rejected through LocalMediaImporter
        val badCbz = File(context.cacheDir, "malicious_test.cbz")
        ZipOutputStream(badCbz.outputStream()).use { zos ->
            zos.putNextEntry(ZipEntry("../../pwn.png"))
            zos.write(byteArrayOf(1, 2, 3))
            zos.closeEntry()
        }
        val importer = LocalMediaImporter(context)
        val result = importer.importDocument(Uri.fromFile(badCbz))
        assertTrue("Malicious CBZ should fail import, got $result", result is LocalImportResult.Failed)
        badCbz.delete()
    }

    @Test
    fun `markdown local import strips markdown syntax and splits chapters cleanly`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val mdFile = File(context.cacheDir, "sample_story.md")
        mdFile.writeText(
            """
            # Chapter 1: Lantern Dawn
            This is **bold** and *italic* prose in [AKARI](https://example.org).

            # Chapter 2: Nightfall
            Second chapter paragraph with `inline` code.
            """.trimIndent(),
        )
        val result = LocalMediaImporter(context).importDocument(Uri.fromFile(mdFile))
        mdFile.delete()

        assertTrue(result is LocalImportResult.MediaImported)
        val imported = result as LocalImportResult.MediaImported
        assertEquals(MediaType.NOVEL, imported.item.mediaType)
        assertEquals(2, imported.chapters.size)
        assertFalse(imported.chapters[0].textContent.contains("**bold**"))
        assertTrue(imported.chapters[0].textContent.contains("bold"))
    }

    @Test
    fun `credential store keeps api key in session memory when keystore unavailable and never writes plaintext file`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SecureCredentialStore(context)
        val secret = "test-secret-credential-xyz"
        store.saveApiKey("custom_provider_1", secret)
        assertEquals(secret, store.getApiKey("custom_provider_1"))

        if (!store.isPersistentEncryptionReady()) {
            val sharedPrefsDir = File(context.applicationInfo.dataDir, "shared_prefs")
            val prefsXml = File(sharedPrefsDir, "akari_secure_ai_keys.xml")
            val containsPlaintext = prefsXml.exists() && prefsXml.readText().contains(secret)
            assertFalse("API key must never be persisted to plaintext SharedPreferences XML", containsPlaintext)
        }
        store.clearApiKey("custom_provider_1")
        assertFalse(store.hasApiKey("custom_provider_1"))
    }

    @Test
    fun `encrypted backup roundtrip restores room and datastore while excluding api keys and rejecting wrong passphrase`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AkariDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = PreferencesRepository(context)
        val backupManager = BackupManager(context, db, prefs)

        try {
            val dao = db.akariDao()
            val secretKeySentinel = "TOP_SECRET_DO_NOT_EXPORT_12345"
            SecureCredentialStore(context).saveApiKey("provider_custom_1", secretKeySentinel)

            dao.upsertMedia(
                MediaItemEntity(
                    id = "manga_backup_1",
                    title = "Encrypted Archive Test",
                    author = "Akari",
                    synopsis = "Backup test",
                    mediaType = MediaType.MANGA,
                    sourceId = "local",
                    sourceName = "Local",
                    coverUrl = "",
                    inLibrary = true,
                ),
            )
            dao.upsertChapters(
                listOf(
                    ChapterEntity(
                        id = "ch_backup_1",
                        mediaId = "manga_backup_1",
                        chapterNumber = 1f,
                        title = "Ch 1",
                        lastPosition = 7L,
                    ),
                ),
            )
            dao.upsertBookmark(
                BookmarkEntity(
                    id = "bm_backup_1",
                    mediaId = "manga_backup_1",
                    chapterId = "ch_backup_1",
                    chapterTitle = "Ch 1",
                    paragraphIndex = 2,
                    excerpt = "Lantern glow",
                ),
            )
            dao.upsertGlossary(
                GlossaryEntryEntity(
                    id = 11L,
                    sourceTerm = "明かり",
                    targetTerm = "আকারি",
                    targetLanguage = "bn",
                ),
            )
            dao.upsertTranslationMemory(
                TranslationMemoryEntity(
                    id = 5L,
                    sourceHash = "abc123",
                    sourceText = "Hello",
                    translatedText = "হ্যালো",
                    targetLanguage = "bn",
                    style = "NATURAL",
                    providerId = "builtin",
                ),
            )
            dao.upsertEcosystemSource(
                EcosystemSourceEntity(
                    id = "eco_test_1",
                    ecosystemId = "suwayomi",
                    name = "Home Suwayomi",
                    mediaTypesCsv = "MANGA",
                    endpointUrl = "https://suwayomi.example.org",
                    healthStatus = "HEALTHY",
                ),
            )
            dao.upsertAiProvider(
                AiProviderEntity(
                    id = "provider_custom_1",
                    displayName = "My Custom AI",
                    providerType = AiProviderType.CUSTOM_OPENAI,
                    modelName = "custom-model",
                    baseUrl = "https://api.example.org/v1",
                    timeoutSeconds = 30,
                    isActive = false,
                    isBuiltIn = false,
                ),
            )
            prefs.setThemeMode(ThemeMode.AMOLED)
            prefs.setLanguageCode("bn")

            val (encryptedBytes, exportSummary) = backupManager.buildEncryptedBackupBytes("strong-passphrase-99")
            assertEquals(1, exportSummary.mediaCount)
            assertEquals(1, exportSummary.translationMemoryCount)
            val envelopeText = encryptedBytes.toString(Charsets.UTF_8)
            assertFalse("Plaintext title must be encrypted", envelopeText.contains("Encrypted Archive Test"))
            assertFalse("Secret key must never appear in backup", envelopeText.contains(secretKeySentinel))

            // Wrong passphrase fails
            val wrongPassErr = runCatching {
                backupManager.restoreFromEncryptedBytes(encryptedBytes, "wrong-passphrase")
            }.exceptionOrNull()
            assertNotNull("Expected wrong passphrase error", wrongPassErr)

            // Tampered ciphertext fails
            val tampered = encryptedBytes.copyOf()
            tampered[tampered.lastIndex - 5] = (tampered[tampered.lastIndex - 5].toInt() xor 0x0F).toByte()
            val tamperErr = runCatching {
                backupManager.restoreFromEncryptedBytes(tampered, "strong-passphrase-99")
            }.exceptionOrNull()
            assertNotNull("Expected tampered envelope error", tamperErr)

            // Wipe DB & reset prefs, then restore
            db.clearAllTables()
            prefs.setThemeMode(ThemeMode.LIGHT)
            prefs.setLanguageCode("en")
            assertEquals(0, dao.getAllMediaItems().size)

            val restoredSummary = backupManager.restoreFromEncryptedBytes(encryptedBytes, "strong-passphrase-99")
            assertEquals(1, restoredSummary.mediaCount)
            assertEquals(1, restoredSummary.glossaryCount)
            assertEquals(1, restoredSummary.translationMemoryCount)
            assertEquals(7L, dao.getChapterById("ch_backup_1")?.lastPosition)
            assertEquals("bn", prefs.activeLanguageCode.first())
            assertEquals(ThemeMode.AMOLED, prefs.themeCustomization.first().themeMode)
        } finally {
            db.close()
        }
    }

    @Test
    fun `room migration 2 to 3 preserves existing data and creates translation_memory table`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "akari_migration_v2_v3.db").apply { delete() }

        val callback = object : SupportSQLiteOpenHelper.Callback(2) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `media_items` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `title` TEXT NOT NULL,
                        `author` TEXT NOT NULL,
                        `synopsis` TEXT NOT NULL,
                        `mediaType` TEXT NOT NULL,
                        `sourceId` TEXT NOT NULL,
                        `sourceName` TEXT NOT NULL,
                        `coverUrl` TEXT NOT NULL,
                        `externalUrl` TEXT NOT NULL,
                        `inLibrary` INTEGER NOT NULL,
                        `category` TEXT NOT NULL,
                        `unreadCount` INTEGER NOT NULL,
                        `lastReadAt` INTEGER NOT NULL,
                        `addedAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbFile.absolutePath)
                .callback(callback)
                .build(),
        )
        try {
            val sqlDb = helper.writableDatabase
            sqlDb.execSQL(
                """
                INSERT INTO `media_items`
                (`id`, `title`, `author`, `synopsis`, `mediaType`, `sourceId`, `sourceName`, `coverUrl`, `externalUrl`, `inLibrary`, `category`, `unreadCount`, `lastReadAt`, `addedAt`)
                VALUES ('v2_item_1', 'Migrated Novel', 'Author', 'Desc', 'NOVEL', 'local', 'Local', '', '', 1, 'Default', 1, 0, 1000)
                """.trimIndent(),
            )

            AkariDatabase.MIGRATION_2_3.migrate(sqlDb)

            sqlDb.query("SELECT title FROM media_items WHERE id = 'v2_item_1'").use { cursor ->
                if (!cursor.moveToFirst()) {
                    fail("Existing v2 media_items row should be preserved after MIGRATION_2_3")
                }
                assertEquals("Migrated Novel", cursor.getString(0))
            }

            sqlDb.execSQL(
                """
                INSERT INTO `translation_memory`
                (`sourceHash`, `sourceText`, `translatedText`, `targetLanguage`, `style`, `providerId`, `createdAt`)
                VALUES ('h1', 'src', 'dst', 'bn', 'NATURAL', 'builtin', 2000)
                """.trimIndent(),
            )
            sqlDb.query("SELECT translatedText FROM translation_memory WHERE sourceHash = 'h1'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("dst", cursor.getString(0))
            }
        } finally {
            helper.close()
            dbFile.delete()
        }
    }
}
