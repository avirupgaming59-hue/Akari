package com.akari.reader.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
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
        CustomLanguagePackEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(AkariTypeConverters::class)
abstract class AkariDatabase : RoomDatabase() {
    abstract fun akariDao(): AkariDao

    companion object {
        @Volatile
        private var INSTANCE: AkariDatabase? = null

        fun getInstance(context: Context): AkariDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AkariDatabase::class.java,
                    "akari_database.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
