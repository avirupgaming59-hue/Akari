package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MangaEntity::class,
        ChapterEntity::class,
        CategoryEntity::class,
        MangaCategoryCrossRef::class,
        HistoryEntity::class,
        TrackEntity::class,
        BookmarkEntity::class,
        DownloadRecordEntity::class,
        InstalledExtensionEntity::class,
        TranslationCacheEntity::class,
        BackupHistoryEntity::class,
        UniversalRepositoryEntity::class,
        ExtensionStoreEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AkariDatabase : RoomDatabase() {
    abstract fun akariDao(): AkariDao

    fun checkIntegrity(): Boolean {
        return runCatching {
            openHelper.readableDatabase.query("PRAGMA quick_check").use { cursor ->
                cursor.moveToFirst() && cursor.getString(0).equals("ok", ignoreCase = true)
            }
        }.getOrDefault(false)
    }

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE manga ADD COLUMN mediaType TEXT NOT NULL DEFAULT 'MANGA'")
                db.execSQL("ALTER TABLE manga ADD COLUMN novelFormat TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE manga ADD COLUMN localContentUri TEXT")
                db.execSQL("ALTER TABLE manga ADD COLUMN streamUrl TEXT")

                db.execSQL("ALTER TABLE chapters ADD COLUMN contentText TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE chapters ADD COLUMN mediaUrl TEXT")
                db.execSQL("ALTER TABLE chapters ADD COLUMN subtitleUrl TEXT")
                db.execSQL("ALTER TABLE chapters ADD COLUMN durationMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE chapters ADD COLUMN positionMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE chapters ADD COLUMN introStartMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE chapters ADD COLUMN introEndMs INTEGER NOT NULL DEFAULT 85000")
                db.execSQL("ALTER TABLE chapters ADD COLUMN outroStartMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE chapters ADD COLUMN fileChecksum TEXT")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bookmarks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        mangaId INTEGER NOT NULL,
                        chapterId INTEGER NOT NULL,
                        pageIndex INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(mangaId) REFERENCES manga(id) ON DELETE CASCADE,
                        FOREIGN KEY(chapterId) REFERENCES chapters(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bookmarks_mangaId ON bookmarks(mangaId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bookmarks_chapterId ON bookmarks(chapterId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS download_records (
                        id TEXT NOT NULL PRIMARY KEY,
                        mangaId INTEGER NOT NULL,
                        mangaTitle TEXT NOT NULL,
                        chapterId INTEGER NOT NULL,
                        chapterName TEXT NOT NULL,
                        mediaType TEXT NOT NULL,
                        status TEXT NOT NULL,
                        priority TEXT NOT NULL,
                        progress REAL NOT NULL,
                        pagesDownloaded INTEGER NOT NULL,
                        totalPages INTEGER NOT NULL,
                        localPath TEXT,
                        checksumSha256 TEXT,
                        errorMessage TEXT,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS installed_extensions (
                        id TEXT NOT NULL PRIMARY KEY,
                        manifestJson TEXT NOT NULL,
                        installed INTEGER NOT NULL,
                        enabled INTEGER NOT NULL,
                        trusted INTEGER NOT NULL,
                        permissionsApproved INTEGER NOT NULL,
                        autoUpdate INTEGER NOT NULL,
                        installedVersion TEXT NOT NULL,
                        latestVersion TEXT NOT NULL,
                        crashCount INTEGER NOT NULL,
                        lastError TEXT,
                        circuitOpen INTEGER NOT NULL,
                        cookiesJson TEXT NOT NULL,
                        customHeadersJson TEXT NOT NULL,
                        customBaseUrl TEXT,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS translation_cache (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sourceHash TEXT NOT NULL,
                        targetLang TEXT NOT NULL,
                        sourceText TEXT NOT NULL,
                        translatedText TEXT NOT NULL,
                        engine TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_translation_cache_sourceHash_targetLang ON translation_cache(sourceHash, targetLang)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS backup_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        version INTEGER NOT NULL,
                        mode TEXT NOT NULL,
                        destination TEXT NOT NULL,
                        itemCount INTEGER NOT NULL,
                        checksumSha256 TEXT NOT NULL,
                        encrypted INTEGER NOT NULL,
                        sizeBytes INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        fun build(context: Context): AkariDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AkariDatabase::class.java,
                "akari_library.db",
            )
                .addMigrations(MIGRATION_1_2)
                .build()
        }
    }
}
