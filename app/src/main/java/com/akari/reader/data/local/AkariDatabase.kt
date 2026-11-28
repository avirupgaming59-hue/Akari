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
    fun toMediaType(value: String): MediaType = MediaType.valueOf(value)

    @TypeConverter
    fun fromDownloadStatus(value: DownloadStatus): String = value.name

    @TypeConverter
    fun toDownloadStatus(value: String): DownloadStatus = DownloadStatus.valueOf(value)

    @TypeConverter
    fun fromAiProviderType(value: AiProviderType): String = value.name

    @TypeConverter
    fun toAiProviderType(value: String): AiProviderType = AiProviderType.valueOf(value)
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
        TranslationMemoryEntity::class
    ],
    version = 3,
    exportSchema = false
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
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_translation_memory_lookup`
                    ON `translation_memory` (`sourceHash`, `targetLanguage`, `style`)
                    """.trimIndent()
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
                    "akari_database.db"
                ).addMigrations(MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

