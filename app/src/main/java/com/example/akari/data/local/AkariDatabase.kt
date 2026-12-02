package com.example.akari.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.akari.data.model.DownloadStatus
import com.example.akari.data.model.MangaStatus
import com.example.akari.data.model.TrackStatus
import com.example.akari.data.model.TrackerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MangaEntity::class,
        ChapterEntity::class,
        CategoryEntity::class,
        MangaCategoryCrossRef::class,
        HistoryEntity::class,
        TrackEntity::class,
        DownloadEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(AkariTypeConverters::class)
abstract class AkariDatabase : RoomDatabase() {
    abstract fun dao(): AkariDao

    companion object {
        @Volatile
        private var instance: AkariDatabase? = null

        fun getInstance(context: Context): AkariDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): AkariDatabase {
            lateinit var db: AkariDatabase
            db = Room.databaseBuilder(
                context.applicationContext,
                AkariDatabase::class.java,
                "akari_library.db",
            )
                .addCallback(
                    object : Callback() {
                        override fun onCreate(sqlDb: SupportSQLiteDatabase) {
                            super.onCreate(sqlDb)
                            CoroutineScope(Dispatchers.IO).launch {
                                seedInitialData(db.dao())
                            }
                        }
                    },
                )
                .build()
            return db
        }

        private suspend fun seedInitialData(dao: AkariDao) {
            val defaultCatId = dao.insertCategory(CategoryEntity(name = "Reading", orderIndex = 0))
            val sciFiCatId = dao.insertCategory(CategoryEntity(name = "Sci-Fi & Fantasy", orderIndex = 1))
            val completedCatId = dao.insertCategory(CategoryEntity(name = "Completed", orderIndex = 2))

            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L

            val astralId = dao.insertManga(
                MangaEntity(
                    sourceId = "local",
                    sourceName = "Local Source",
                    remoteUrl = "local://astral-horizon",
                    title = "Astral Horizon",
                    author = "Haruka Takahashi",
                    artist = "Studio Kaze",
                    description = "Aboard Orbital Ring Nine, courier pilot Rei intercepts encrypted telemetry pointing to an abandoned archive drifting beyond Jupiter's aurora belt.",
                    genres = listOf("Sci-Fi", "Cyberpunk", "Mystery", "Drama"),
                    status = MangaStatus.ONGOING.code,
                    localCoverKey = "astral",
                    favorite = true,
                    addedAt = now - 7 * dayMs,
                    lastUpdatedAt = now - 2 * 3_600_000L,
                    notes = "Favorite orbital world-building arc starts in Ch. 3.",
                ),
            )

            val crimsonId = dao.insertManga(
                MangaEntity(
                    sourceId = "local",
                    sourceName = "Local Source",
                    remoteUrl = "local://crimson-ink",
                    title = "Crimson Ink",
                    author = "Renji Mori",
                    artist = "Renji Mori",
                    description = "Every autumn in the mist-wrapped mountain ward, lantern keepers record forgotten oaths with ink drawn from ember shrines.",
                    genres = listOf("Supernatural", "Historical", "Action", "Seinen"),
                    status = MangaStatus.ONGOING.code,
                    localCoverKey = "crimson",
                    favorite = true,
                    addedAt = now - 5 * dayMs,
                    lastUpdatedAt = now - dayMs,
                ),
            )

            val solarisId = dao.insertManga(
                MangaEntity(
                    sourceId = "local",
                    sourceName = "Local Source",
                    remoteUrl = "local://solaris-chronicle",
                    title = "Solaris Chronicle",
                    author = "Aoi Mizuki",
                    artist = "Aoi Mizuki",
                    description = "An archivist traverses suspended stone bridges linking sky-bound libraries to recover lost star charts before the great eclipse.",
                    genres = listOf("Adventure", "Fantasy", "Slice of Life"),
                    status = MangaStatus.COMPLETED.code,
                    localCoverKey = "solaris",
                    favorite = true,
                    addedAt = now - 14 * dayMs,
                    lastUpdatedAt = now - 3 * dayMs,
                ),
            )

            if (defaultCatId > 0) {
                dao.insertMangaCategoryCrossRef(MangaCategoryCrossRef(astralId, defaultCatId))
                dao.insertMangaCategoryCrossRef(MangaCategoryCrossRef(crimsonId, defaultCatId))
            }
            if (sciFiCatId > 0) {
                dao.insertMangaCategoryCrossRef(MangaCategoryCrossRef(astralId, sciFiCatId))
                dao.insertMangaCategoryCrossRef(MangaCategoryCrossRef(solarisId, sciFiCatId))
            }
            if (completedCatId > 0) {
                dao.insertMangaCategoryCrossRef(MangaCategoryCrossRef(solarisId, completedCatId))
            }

            // Seed chapters for Astral Horizon
            val astralCh1 = dao.insertChapter(
                ChapterEntity(
                    mangaId = astralId,
                    remoteUrl = "local://astral-horizon/ch-1",
                    name = "Chapter 1: Aurora Signal",
                    chapterNumber = 1f,
                    scanlator = "AKARI Local",
                    uploadedAt = now - 6 * dayMs,
                    read = true,
                    lastPageRead = 5,
                    totalPages = 6,
                    downloadStatus = DownloadStatus.DOWNLOADED.code,
                    localPagesCount = 6,
                ),
            )
            val astralCh2 = dao.insertChapter(
                ChapterEntity(
                    mangaId = astralId,
                    remoteUrl = "local://astral-horizon/ch-2",
                    name = "Chapter 2: Ring Nine Drift",
                    chapterNumber = 2f,
                    scanlator = "AKARI Local",
                    uploadedAt = now - 3 * dayMs,
                    read = false,
                    bookmark = true,
                    lastPageRead = 2,
                    totalPages = 6,
                    downloadStatus = DownloadStatus.DOWNLOADED.code,
                    localPagesCount = 6,
                ),
            )
            dao.insertChapter(
                ChapterEntity(
                    mangaId = astralId,
                    remoteUrl = "local://astral-horizon/ch-3",
                    name = "Chapter 3: Silent Telemetry",
                    chapterNumber = 3f,
                    scanlator = "AKARI Local",
                    uploadedAt = now - 2 * 3_600_000L,
                    read = false,
                    totalPages = 6,
                ),
            )

            // Seed chapters for Crimson Ink
            dao.insertChapter(
                ChapterEntity(
                    mangaId = crimsonId,
                    remoteUrl = "local://crimson-ink/ch-1",
                    name = "Chapter 1: Torii in the Mist",
                    chapterNumber = 1f,
                    scanlator = "AKARI Local",
                    uploadedAt = now - 4 * dayMs,
                    read = true,
                    lastPageRead = 5,
                    totalPages = 6,
                    downloadStatus = DownloadStatus.DOWNLOADED.code,
                    localPagesCount = 6,
                ),
            )
            dao.insertChapter(
                ChapterEntity(
                    mangaId = crimsonId,
                    remoteUrl = "local://crimson-ink/ch-2",
                    name = "Chapter 2: Ember Oath",
                    chapterNumber = 2f,
                    scanlator = "AKARI Local",
                    uploadedAt = now - dayMs,
                    read = false,
                    totalPages = 6,
                ),
            )

            // Seed chapters for Solaris Chronicle
            dao.insertChapter(
                ChapterEntity(
                    mangaId = solarisId,
                    remoteUrl = "local://solaris-chronicle/ch-1",
                    name = "Chapter 1: Skyward Bridge",
                    chapterNumber = 1f,
                    scanlator = "AKARI Local",
                    uploadedAt = now - 10 * dayMs,
                    read = true,
                    lastPageRead = 5,
                    totalPages = 6,
                    downloadStatus = DownloadStatus.DOWNLOADED.code,
                    localPagesCount = 6,
                ),
            )
            dao.insertChapter(
                ChapterEntity(
                    mangaId = solarisId,
                    remoteUrl = "local://solaris-chronicle/ch-2",
                    name = "Chapter 2: The Last Star Chart",
                    chapterNumber = 2f,
                    scanlator = "AKARI Local",
                    uploadedAt = now - 3 * dayMs,
                    read = true,
                    lastPageRead = 5,
                    totalPages = 6,
                    downloadStatus = DownloadStatus.DOWNLOADED.code,
                    localPagesCount = 6,
                ),
            )

            // Seed initial reading history and tracker entry
            if (astralCh2 > 0) {
                dao.upsertHistory(
                    HistoryEntity(
                        mangaId = astralId,
                        chapterId = astralCh2,
                        readAt = now - 45 * 60_000L,
                        pageReached = 2,
                    ),
                )
            } else if (astralCh1 > 0) {
                dao.upsertHistory(
                    HistoryEntity(
                        mangaId = astralId,
                        chapterId = astralCh1,
                        readAt = now - 45 * 60_000L,
                        pageReached = 5,
                    ),
                )
            }

            dao.upsertTrack(
                TrackEntity(
                    mangaId = astralId,
                    trackerId = TrackerService.ANILIST.id,
                    title = "Astral Horizon",
                    lastChapterRead = 1f,
                    totalChapters = 3,
                    status = TrackStatus.READING.code,
                    score = 8.5f,
                    updatedAt = now - dayMs,
                ),
            )
        }
    }
}
