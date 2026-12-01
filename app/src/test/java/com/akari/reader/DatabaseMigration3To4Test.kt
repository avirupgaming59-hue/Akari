package com.akari.reader

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.data.local.AkariDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class DatabaseMigration3To4Test {

    @Test
    fun `room migration 3 to 4 preserves existing tables and creates v4 schema cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "akari_migration_v3_v4_test.db").apply { delete() }

        val callback = object : SupportSQLiteOpenHelper.Callback(3) {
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
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chapters` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `mediaId` TEXT NOT NULL,
                        `chapterNumber` REAL NOT NULL,
                        `title` TEXT NOT NULL,
                        `externalUrl` TEXT NOT NULL,
                        `textContent` TEXT NOT NULL,
                        `imageUrlsJson` TEXT NOT NULL,
                        `videoStreamUrl` TEXT NOT NULL,
                        `subtitleUrl` TEXT NOT NULL,
                        `isRead` INTEGER NOT NULL,
                        `isDownloaded` INTEGER NOT NULL,
                        `lastPosition` INTEGER NOT NULL,
                        `totalDurationMs` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `download_tasks` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `mediaId` TEXT NOT NULL,
                        `mediaTitle` TEXT NOT NULL,
                        `chapterId` TEXT NOT NULL,
                        `chapterTitle` TEXT NOT NULL,
                        `mediaType` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `progressPercent` INTEGER NOT NULL,
                        `errorMessage` TEXT,
                        `createdAt` INTEGER NOT NULL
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
                VALUES ('v3_novel_1', 'Starlight Archive', 'Author X', 'Desc', 'NOVEL', 'local', 'Local', '', '', 1, 'Fantasy', 2, 100, 1000)
                """.trimIndent(),
            )
            sqlDb.execSQL(
                """
                INSERT INTO `chapters`
                (`id`, `mediaId`, `chapterNumber`, `title`, `externalUrl`, `textContent`, `imageUrlsJson`, `videoStreamUrl`, `subtitleUrl`, `isRead`, `isDownloaded`, `lastPosition`, `totalDurationMs`, `updatedAt`)
                VALUES ('v3_ch_1', 'v3_novel_1', 1.0, 'Prologue', '', 'Once upon a time', '[]', '', '', 0, 0, 3, 0, 1000)
                """.trimIndent(),
            )
            sqlDb.execSQL(
                """
                INSERT INTO `download_tasks`
                (`id`, `mediaId`, `mediaTitle`, `chapterId`, `chapterTitle`, `mediaType`, `status`, `progressPercent`, `errorMessage`, `createdAt`)
                VALUES ('v3_dl_1', 'v3_novel_1', 'Starlight Archive', 'v3_ch_1', 'Prologue', 'NOVEL', 'QUEUED', 0, NULL, 1000)
                """.trimIndent(),
            )

            AkariDatabase.MIGRATION_3_4.migrate(sqlDb)

            sqlDb.query(
                "SELECT title, readingStatus, isFavorite, categoriesCsv, wordCount FROM media_items WHERE id = 'v3_novel_1'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Starlight Archive", cursor.getString(0))
                assertEquals("UNSET", cursor.getString(1))
                assertEquals(0, cursor.getInt(2))
                assertEquals("Default", cursor.getString(3))
                assertEquals(0, cursor.getInt(4))
            }

            sqlDb.query(
                "SELECT localFilePath, streamCandidatesJson, estimatedReadMinutes FROM chapters WHERE id = 'v3_ch_1'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("", cursor.getString(0))
                assertEquals("[]", cursor.getString(1))
                assertEquals(0, cursor.getInt(2))
            }

            sqlDb.query(
                "SELECT priority, isPaused, localDirUri, bytesDownloaded, totalBytes FROM download_tasks WHERE id = 'v3_dl_1'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
                assertEquals(0, cursor.getInt(1))
                assertEquals("", cursor.getString(2))
                assertEquals(0L, cursor.getLong(3))
                assertEquals(0L, cursor.getLong(4))
            }

            sqlDb.execSQL(
                "INSERT INTO `library_categories` (`name`, `sortOrder`, `createdAt`) VALUES ('Favorites', 1, 2000)",
            )
            sqlDb.execSQL(
                "INSERT INTO `ai_chat_turns` (`id`, `isUser`, `text`, `attachmentName`, `attachmentMime`, `providerLabel`, `createdAt`) VALUES ('t1', 1, 'Hello', NULL, NULL, 'Gemini', 2000)",
            )
            sqlDb.execSQL("INSERT INTO `title_reader_overrides` (`mediaId`, `useCustom`) VALUES ('v3_novel_1', 1)")
            sqlDb.execSQL(
                "INSERT INTO `storage_entries` (`id`, `relativePath`, `displayName`, `category`) VALUES ('s1', 'Novels/a.epub', 'a.epub', 'Novels')",
            )

            sqlDb.query("SELECT COUNT(*) FROM library_categories").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals(1, c.getInt(0))
            }
            sqlDb.query("SELECT COUNT(*) FROM ai_chat_turns").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals(1, c.getInt(0))
            }
        } finally {
            helper.close()
            dbFile.delete()
        }
    }
}
