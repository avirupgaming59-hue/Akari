package akari.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LibraryEntryEntity::class,
        ChapterEpisodeEntity::class,
        ReadingHistoryEntity::class,
        CategoryEntity::class,
        InstalledExtensionEntity::class,
        EcosystemStateEntity::class,
        RuntimeStateEntity::class,
        CachedCatalogItemEntity::class,
        AIConversationEntity::class,
        AIMessageEntity::class,
        TranslationGlossaryEntity::class,
        CloudJobEntity::class,
        SyncCheckpointEntity::class,
        MangaReaderOverrideEntity::class,
        SourceMangaLinkEntity::class,
        MangaChapterManifestEntity::class,
        MangaPageSpecEntity::class,
        ImageDiskCacheIndexEntity::class,
        W2EAnalysisHistoryEntity::class,
        ExtensionVersionEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class AkariDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
    abstract fun chapterEpisodeDao(): ChapterEpisodeDao
    abstract fun historyDao(): HistoryDao
    abstract fun extensionDao(): ExtensionDao
    abstract fun ecosystemStateDao(): EcosystemStateDao
    abstract fun runtimeStateDao(): RuntimeStateDao
    abstract fun catalogCacheDao(): CatalogCacheDao
    abstract fun aiConversationDao(): AIConversationDao
    abstract fun glossaryDao(): GlossaryDao
    abstract fun cloudJobDao(): CloudJobDao
    abstract fun syncCheckpointDao(): SyncCheckpointDao
    abstract fun mangaReaderOverrideDao(): MangaReaderOverrideDao
    abstract fun sourceMangaLinkDao(): SourceMangaLinkDao
    abstract fun mangaPageManifestDao(): MangaPageManifestDao
    abstract fun imageDiskCacheIndexDao(): ImageDiskCacheIndexDao
    abstract fun w2eAnalysisHistoryDao(): W2EAnalysisHistoryDao
    abstract fun extensionVersionDao(): ExtensionVersionDao

    companion object {
        private const val DB_NAME = "akari_local.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Schema 1->2 reserved additive transition.
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN schemaVersion INTEGER NOT NULL DEFAULT 2")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN runtimeId TEXT NOT NULL DEFAULT 'declarative_jsoup'")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN installSource TEXT NOT NULL DEFAULT 'AI_BUILDER'")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN checksumSha256 TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN validationReportSummary TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN searchSelector TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN listSelector TEXT NOT NULL DEFAULT 'article, .manga-item, .book-item'")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN titleSelector TEXT NOT NULL DEFAULT 'h1, h2, .title'")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN coverSelector TEXT NOT NULL DEFAULT 'img[src]'")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN detailSelector TEXT NOT NULL DEFAULT 'p, .description'")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN chapterSelector TEXT NOT NULL DEFAULT \"a[href*='chapter'], .chapters a\"")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN contentSelector TEXT NOT NULL DEFAULT 'article p, .reader img, video source'")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN lastUpdatedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN lastHealthCheckAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN errorCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE extensions_installed ADD COLUMN lastError TEXT")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS ecosystem_states (
                        ecosystemId TEXT NOT NULL PRIMARY KEY,
                        isEnabled INTEGER NOT NULL,
                        customRepoUrl TEXT NOT NULL,
                        lastSyncAt INTEGER NOT NULL,
                        availableCount INTEGER NOT NULL,
                        updateCount INTEGER NOT NULL,
                        lastError TEXT
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS runtime_states (
                        runtimeId TEXT NOT NULL PRIMARY KEY,
                        isInstalled INTEGER NOT NULL,
                        isInitialized INTEGER NOT NULL,
                        installedVersion TEXT NOT NULL,
                        healthStatus TEXT NOT NULL,
                        lastCheckedAt INTEGER NOT NULL,
                        diagnosticsLog TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cached_catalog_items (
                        id TEXT NOT NULL PRIMARY KEY,
                        ecosystemId TEXT NOT NULL,
                        extensionId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        author TEXT NOT NULL,
                        coverUrl TEXT,
                        detailUrl TEXT NOT NULL,
                        summary TEXT NOT NULL,
                        mediaType TEXT NOT NULL,
                        cachedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_catalog_items_ecosystemId ON cached_catalog_items (ecosystemId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cached_catalog_items_extensionId ON cached_catalog_items (extensionId)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS manga_reader_overrides (
                        entryId TEXT NOT NULL PRIMARY KEY,
                        overrideJson TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        FOREIGN KEY(entryId) REFERENCES library_entries(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_manga_reader_overrides_entryId ON manga_reader_overrides (entryId)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE runtime_states ADD COLUMN installState TEXT NOT NULL DEFAULT 'NOT_INSTALLED'")
                db.execSQL("ALTER TABLE runtime_states ADD COLUMN initState TEXT NOT NULL DEFAULT 'UNINITIALIZED'")
                db.execSQL("ALTER TABLE runtime_states ADD COLUMN healthState TEXT NOT NULL DEFAULT 'UNKNOWN'")
                db.execSQL("ALTER TABLE runtime_states ADD COLUMN isEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE runtime_states ADD COLUMN lastVerifiedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE runtime_states ADD COLUMN lastError TEXT")

                db.execSQL(
                    """
                    UPDATE runtime_states
                    SET installState = CASE WHEN isInstalled = 1 THEN 'INSTALLED' ELSE 'NOT_INSTALLED' END,
                        initState = 'UNINITIALIZED',
                        isInitialized = 0,
                        healthState = CASE
                            WHEN isInstalled = 0 THEN 'UNKNOWN'
                            WHEN healthStatus = 'DEGRADED' THEN 'DEGRADED'
                            WHEN healthStatus = 'ERROR' THEN 'ERROR'
                            ELSE 'UNKNOWN'
                        END,
                        healthStatus = CASE
                            WHEN isInstalled = 0 THEN 'NOT_INSTALLED'
                            WHEN healthStatus = 'DISABLED' THEN 'DISABLED'
                            ELSE 'INSTALLED'
                        END
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cached_catalog_items ADD COLUMN language TEXT NOT NULL DEFAULT 'en'")
                db.execSQL("ALTER TABLE cached_catalog_items ADD COLUMN tagsCsv TEXT NOT NULL DEFAULT ''")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS source_manga_links (
                        id TEXT NOT NULL PRIMARY KEY,
                        canonicalLibraryEntryId TEXT NOT NULL,
                        sourceId TEXT NOT NULL,
                        ecosystemId TEXT NOT NULL,
                        sourceTitle TEXT NOT NULL,
                        sourceUrl TEXT NOT NULL,
                        coverUrl TEXT,
                        language TEXT NOT NULL,
                        isPrimary INTEGER NOT NULL,
                        lastSyncedAt INTEGER NOT NULL,
                        FOREIGN KEY(canonicalLibraryEntryId) REFERENCES library_entries(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_source_manga_links_canonicalLibraryEntryId ON source_manga_links (canonicalLibraryEntryId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_source_manga_links_sourceId_sourceUrl ON source_manga_links (sourceId, sourceUrl)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS manga_chapter_manifests (
                        chapterId TEXT NOT NULL PRIMARY KEY,
                        libraryEntryId TEXT NOT NULL,
                        sourceId TEXT NOT NULL,
                        status TEXT NOT NULL,
                        expectedPageCount INTEGER NOT NULL,
                        extractedPageCount INTEGER NOT NULL,
                        decodedPageCount INTEGER NOT NULL,
                        failedPageCount INTEGER NOT NULL,
                        missingIndicesCsv TEXT NOT NULL,
                        duplicateUrlsRemoved INTEGER NOT NULL,
                        duplicateSha256Detected INTEGER NOT NULL,
                        usedWebViewFallback INTEGER NOT NULL,
                        statusMessage TEXT NOT NULL,
                        verifiedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_manga_chapter_manifests_libraryEntryId ON manga_chapter_manifests (libraryEntryId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_manga_chapter_manifests_status ON manga_chapter_manifests (status)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS manga_page_specs (
                        id TEXT NOT NULL PRIMARY KEY,
                        chapterId TEXT NOT NULL,
                        libraryEntryId TEXT NOT NULL,
                        pageIndex INTEGER NOT NULL,
                        imageUrl TEXT NOT NULL,
                        refererUrl TEXT,
                        localCacheKey TEXT,
                        sha256 TEXT,
                        widthPx INTEGER NOT NULL,
                        heightPx INTEGER NOT NULL,
                        byteSize INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        retryCount INTEGER NOT NULL,
                        errorMessage TEXT,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_manga_page_specs_chapterId_pageIndex ON manga_page_specs (chapterId, pageIndex)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_manga_page_specs_status ON manga_page_specs (status)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS image_disk_cache_index (
                        cacheKey TEXT NOT NULL PRIMARY KEY,
                        imageUrl TEXT NOT NULL,
                        chapterId TEXT NOT NULL,
                        libraryEntryId TEXT NOT NULL,
                        filePath TEXT NOT NULL,
                        sha256 TEXT NOT NULL,
                        widthPx INTEGER NOT NULL,
                        heightPx INTEGER NOT NULL,
                        byteSize INTEGER NOT NULL,
                        lastAccessedAt INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_image_disk_cache_index_chapterId ON image_disk_cache_index (chapterId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_image_disk_cache_index_lastAccessedAt ON image_disk_cache_index (lastAccessedAt)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS w2e_analysis_history (
                        id TEXT NOT NULL PRIMARY KEY,
                        targetUrl TEXT NOT NULL,
                        domain TEXT NOT NULL,
                        mediaType TEXT NOT NULL,
                        detectedLanguage TEXT NOT NULL,
                        structureSummary TEXT NOT NULL,
                        requiresWebViewFallback INTEGER NOT NULL,
                        detectedApiEndpointsJson TEXT NOT NULL,
                        recommendedSelectorsJson TEXT NOT NULL,
                        confidenceScore REAL NOT NULL,
                        stagesSummary TEXT NOT NULL,
                        generatedExtensionId TEXT,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_w2e_analysis_history_domain ON w2e_analysis_history (domain)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_w2e_analysis_history_createdAt ON w2e_analysis_history (createdAt)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS extension_versions (
                        id TEXT NOT NULL PRIMARY KEY,
                        extensionId TEXT NOT NULL,
                        version TEXT NOT NULL,
                        checksumSha256 TEXT NOT NULL,
                        changelog TEXT NOT NULL,
                        manifestJson TEXT NOT NULL,
                        packageZipPath TEXT,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_extension_versions_extensionId_createdAt ON extension_versions (extensionId, createdAt)")
            }
        }

        fun create(context: Context): AkariDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AkariDatabase::class.java,
                DB_NAME,
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .build()

        fun createInMemory(context: Context): AkariDatabase =
            Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                AkariDatabase::class.java,
            )
                .allowMainThreadQueries()
                .build()
    }
}
