package com.akari.reader.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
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
        DownloadEntity::class,
        GlossaryEntity::class,
        InstalledExtensionEntity::class,
        EcosystemVerificationEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(AkariConverters::class)
abstract class AkariDatabase : RoomDatabase() {
    abstract fun mangaDao(): MangaDao
    abstract fun chapterDao(): ChapterDao
    abstract fun categoryDao(): CategoryDao
    abstract fun historyDao(): HistoryDao
    abstract fun trackDao(): TrackDao
    abstract fun downloadDao(): DownloadDao
    abstract fun glossaryDao(): GlossaryDao
    abstract fun installedExtensionDao(): InstalledExtensionDao
    abstract fun ecosystemVerificationDao(): EcosystemVerificationDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `installed_extensions` (
                        `id` TEXT NOT NULL,
                        `ecosystemStableId` TEXT NOT NULL,
                        `repositoryId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `version` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `contentTypesCsv` TEXT NOT NULL,
                        `capabilitiesCsv` TEXT NOT NULL,
                        `permissionsCsv` TEXT NOT NULL,
                        `compatibilityLevel` TEXT NOT NULL,
                        `enabled` INTEGER NOT NULL,
                        `installedAtEpochMillis` INTEGER NOT NULL,
                        `updatedAtEpochMillis` INTEGER NOT NULL,
                        `sha256Digest` TEXT NOT NULL,
                        `latestAvailableVersion` TEXT,
                        `lastError` TEXT,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_installed_extensions_ecosystemStableId` ON `installed_extensions` (`ecosystemStableId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_installed_extensions_repositoryId` ON `installed_extensions` (`repositoryId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ecosystem_verifications` (
                        `ecosystemStableId` TEXT NOT NULL,
                        `stageName` TEXT NOT NULL,
                        `lastVerificationTime` INTEGER NOT NULL,
                        `verificationType` TEXT NOT NULL,
                        `passedChecksJson` TEXT NOT NULL,
                        `failedChecksJson` TEXT NOT NULL,
                        `skippedChecksJson` TEXT NOT NULL,
                        `requiredConfigurationJson` TEXT NOT NULL,
                        `lastError` TEXT,
                        `recoveryGuidance` TEXT,
                        `lastLatencyMs` INTEGER,
                        `evidenceSummary` TEXT NOT NULL,
                        `adapterVersion` TEXT NOT NULL,
                        `protocolVersion` TEXT NOT NULL,
                        PRIMARY KEY(`ecosystemStableId`)
                    )
                    """.trimIndent(),
                )
            }
        }

        @Volatile
        private var INSTANCE: AkariDatabase? = null

        fun getInstance(context: Context): AkariDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AkariDatabase::class.java,
                    "akari_reader.db",
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
