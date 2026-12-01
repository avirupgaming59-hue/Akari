package com.akari.reader.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.MediaType

class AkariTypeConverters {
    @TypeConverter
    fun fromMediaType(value: MediaType): String = value.name

    @TypeConverter
    fun toMediaType(value: String): MediaType = runCatching { MediaType.valueOf(value) }.getOrDefault(MediaType.MANGA)

    @TypeConverter
    fun fromDownloadStatus(value: DownloadStatus): String = value.name

    @TypeConverter
    fun toDownloadStatus(value: String): DownloadStatus = runCatching { DownloadStatus.valueOf(value) }.getOrDefault(DownloadStatus.QUEUED)

    @TypeConverter
    fun fromAiProviderType(value: AiProviderType): String = value.name

    @TypeConverter
    fun toAiProviderType(value: String): AiProviderType = runCatching { AiProviderType.valueOf(value) }.getOrDefault(AiProviderType.FIREBASE_AI_BUILTIN)
}

@Database(
    entities = [
        MediaItemEntity::class,
        ChapterEntity::class,
        BookmarkEntity::class,
        HistoryEntryEntity::class,
        DownloadTaskEntity::class,
        GlossaryEntryEntity::class,
        ExtensionManifestEntity::class,
        ExtensionRepoEntity::class,
        EcosystemSourceEntity::class,
        AiProviderEntity::class,
        CustomLanguagePackEntity::class,
        TranslationMemoryEntity::class,
        TitleReaderOverrideEntity::class,
        AiChatTurnEntity::class,
        LibraryCategoryEntity::class,
        StorageEntryEntity::class,
        UniversalExtensionEntity::class,
        DependencyCacheEntity::class,
        PreservedRepoArtifactEntity::class,
    ],
    version = 5,
    exportSchema = false,
)
@TypeConverters(AkariTypeConverters::class)
abstract class AkariDatabase : RoomDatabase() {
    abstract fun akariDao(): AkariDao

    companion object {
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `translation_memory` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sourceHash` TEXT NOT NULL,
                        `sourceText` TEXT NOT NULL,
                        `translatedText` TEXT NOT NULL,
                        `targetLanguage` TEXT NOT NULL,
                        `style` TEXT NOT NULL,
                        `providerId` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_translation_memory_lookup`
                    ON `translation_memory` (`sourceHash`, `targetLanguage`, `style`)
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `media_items` ADD COLUMN `readingStatus` TEXT NOT NULL DEFAULT 'UNSET'")
                db.execSQL("ALTER TABLE `media_items` ADD COLUMN `isFavorite` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `media_items` ADD COLUMN `categoriesCsv` TEXT NOT NULL DEFAULT 'Default'")
                db.execSQL("ALTER TABLE `media_items` ADD COLUMN `wordCount` INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE `chapters` ADD COLUMN `localFilePath` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `chapters` ADD COLUMN `streamCandidatesJson` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `chapters` ADD COLUMN `estimatedReadMinutes` INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE `download_tasks` ADD COLUMN `priority` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `download_tasks` ADD COLUMN `isPaused` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `download_tasks` ADD COLUMN `localDirUri` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `download_tasks` ADD COLUMN `bytesDownloaded` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `download_tasks` ADD COLUMN `totalBytes` INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `title_reader_overrides` (
                        `mediaId` TEXT NOT NULL PRIMARY KEY,
                        `useCustom` INTEGER NOT NULL DEFAULT 0,
                        `novelFontSizeSp` REAL NOT NULL DEFAULT 18.0,
                        `novelLineHeight` REAL NOT NULL DEFAULT 1.6,
                        `novelMarginDp` INTEGER NOT NULL DEFAULT 20,
                        `novelParagraphSpacingDp` INTEGER NOT NULL DEFAULT 16,
                        `novelFirstLineIndentDp` INTEGER NOT NULL DEFAULT 0,
                        `novelFontFamily` TEXT NOT NULL DEFAULT 'SERIF',
                        `novelJustify` INTEGER NOT NULL DEFAULT 0,
                        `novelLayout` TEXT NOT NULL DEFAULT 'CONTINUOUS_SCROLL',
                        `novelSurface` TEXT NOT NULL DEFAULT 'FOLLOW_APP',
                        `novelCustomBgArgb` INTEGER NOT NULL DEFAULT 4294637294,
                        `novelCustomTextArgb` INTEGER NOT NULL DEFAULT 4280097560,
                        `mangaMode` TEXT NOT NULL DEFAULT 'VERTICAL_WEBTOON',
                        `mangaScaleMode` TEXT NOT NULL DEFAULT 'FIT_WIDTH',
                        `mangaCustomScale` REAL NOT NULL DEFAULT 1.0,
                        `mangaBorderCrop` INTEGER NOT NULL DEFAULT 0,
                        `mangaRotationDeg` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_chat_turns` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `isUser` INTEGER NOT NULL,
                        `text` TEXT NOT NULL,
                        `attachmentName` TEXT,
                        `attachmentMime` TEXT,
                        `providerLabel` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `library_categories` (
                        `name` TEXT NOT NULL PRIMARY KEY,
                        `sortOrder` INTEGER NOT NULL DEFAULT 0,
                        `createdAt` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `storage_entries` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `relativePath` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `sizeBytes` INTEGER NOT NULL DEFAULT 0,
                        `sha256` TEXT NOT NULL DEFAULT '',
                        `mediaId` TEXT NOT NULL DEFAULT '',
                        `updatedAt` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_4_5: Migration = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `universal_extensions` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `name` TEXT NOT NULL,
                        `ecosystemId` TEXT NOT NULL,
                        `repoUrl` TEXT NOT NULL,
                        `version` TEXT NOT NULL,
                        `availableVersion` TEXT NOT NULL,
                        `packageUrl` TEXT NOT NULL DEFAULT '',
                        `endpointUrl` TEXT NOT NULL DEFAULT '',
                        `runtimeKind` TEXT NOT NULL,
                        `formatType` TEXT NOT NULL,
                        `requiredAbisCsv` TEXT NOT NULL DEFAULT '',
                        `minSdk` INTEGER NOT NULL DEFAULT 30,
                        `lifecycleState` TEXT NOT NULL DEFAULT 'DISCOVERED',
                        `verifiedExecutable` INTEGER NOT NULL DEFAULT 0,
                        `compatibilityNote` TEXT NOT NULL DEFAULT '',
                        `lastError` TEXT NOT NULL DEFAULT '',
                        `dependenciesJson` TEXT NOT NULL DEFAULT '[]',
                        `rawPayloadJson` TEXT NOT NULL DEFAULT '',
                        `installedAt` INTEGER NOT NULL DEFAULT 0,
                        `updatedAt` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `dependency_cache` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `extensionId` TEXT NOT NULL,
                        `packageName` TEXT NOT NULL,
                        `version` TEXT NOT NULL,
                        `sourceUrl` TEXT NOT NULL,
                        `mirrorOrigin` TEXT NOT NULL,
                        `sha256` TEXT NOT NULL,
                        `license` TEXT NOT NULL,
                        `localFilePath` TEXT NOT NULL,
                        `sizeBytes` INTEGER NOT NULL DEFAULT 0,
                        `verified` INTEGER NOT NULL DEFAULT 0,
                        `updatedAt` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `preserved_repo_artifacts` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `repoUrl` TEXT NOT NULL,
                        `formatKind` TEXT NOT NULL,
                        `contentType` TEXT NOT NULL,
                        `detectedSchemaId` TEXT NOT NULL DEFAULT '',
                        `rawFilePath` TEXT NOT NULL,
                        `sizeBytes` INTEGER NOT NULL DEFAULT 0,
                        `statusMessage` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
            }
        }

        @Volatile
        private var instance: AkariDatabase? = null

        fun getInstance(context: Context): AkariDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AkariDatabase::class.java,
                    "akari_database.db",
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
