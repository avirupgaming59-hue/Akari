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
        AIConversationEntity::class,
        AIMessageEntity::class,
        TranslationGlossaryEntity::class,
        CloudJobEntity::class,
        SyncCheckpointEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AkariDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
    abstract fun chapterEpisodeDao(): ChapterEpisodeDao
    abstract fun historyDao(): HistoryDao
    abstract fun extensionDao(): ExtensionDao
    abstract fun aiConversationDao(): AIConversationDao
    abstract fun glossaryDao(): GlossaryDao
    abstract fun cloudJobDao(): CloudJobDao
    abstract fun syncCheckpointDao(): SyncCheckpointDao

    companion object {
        private const val DB_NAME = "akari_local.db"

        /**
         * Preserved forward migration scaffold for schema v1 -> v2 transitions.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Additive index/column upgrades go here without destructive fallback.
            }
        }

        fun create(context: Context): AkariDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AkariDatabase::class.java,
                DB_NAME,
            )
                .addMigrations(MIGRATION_1_2)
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
