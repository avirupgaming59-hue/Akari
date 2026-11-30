package akari.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "library_entries",
    indices = [
        Index(value = ["mediaType"]),
        Index(value = ["title", "mediaType"], unique = false),
        Index(value = ["sourceId", "sourceUrl"]),
    ],
)
data class LibraryEntryEntity(
    @PrimaryKey val id: String,
    val mediaType: String,
    val title: String,
    val author: String = "",
    val description: String = "",
    val coverUri: String? = null,
    val sourceId: String = "local",
    val sourceUrl: String? = null,
    val localSafUri: String? = null,
    val isFavorite: Boolean = true,
    val categoryName: String = "Default",
    val tagsCsv: String = "",
    val revision: Long = 1L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "chapters_episodes",
    foreignKeys = [
        ForeignKey(
            entity = LibraryEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["libraryEntryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["libraryEntryId"]),
        Index(value = ["isBookmarked"]),
        Index(value = ["isDownloadedOffline"]),
    ],
)
data class ChapterEpisodeEntity(
    @PrimaryKey val id: String,
    val libraryEntryId: String,
    val title: String,
    val number: Float,
    val url: String? = null,
    val localSafUri: String? = null,
    val isRead: Boolean = false,
    val isBookmarked: Boolean = false,
    val lastPageIndex: Int = 0,
    val totalPages: Int = 0,
    val scrollOffsetPx: Int = 0,
    val playbackPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isDownloadedOffline: Boolean = false,
    val revision: Long = 1L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "reading_history",
    indices = [Index(value = ["libraryEntryId"]), Index(value = ["lastOpenedAt"])],
)
data class ReadingHistoryEntity(
    @PrimaryKey val id: String,
    val libraryEntryId: String,
    val chapterId: String,
    val mediaTitle: String,
    val chapterTitle: String,
    val mediaType: String,
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val readingDurationMs: Long = 0L,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sortOrder: Int = 0,
)

@Entity(tableName = "extensions_installed")
data class InstalledExtensionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val version: String,
    val ecosystem: String,
    val mediaTypesCsv: String,
    val baseUrl: String,
    val permissionsCsv: String,
    val scriptBody: String,
    val isEnabled: Boolean = false,
    val isApprovedByUser: Boolean = false,
    val healthStatus: String = "UNVERIFIED",
    val repositoryUrl: String = "local",
    val installedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ai_conversations")
data class AIConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val providerId: String,
    val modelId: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "ai_messages",
    foreignKeys = [
        ForeignKey(
            entity = AIConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["conversationId"])],
)
data class AIMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val role: String,
    val content: String,
    val providerUsed: String,
    val tokenEstimate: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "translation_glossary")
data class TranslationGlossaryEntity(
    @PrimaryKey val id: String,
    val sourceLang: String,
    val targetLang: String,
    val sourceText: String,
    val translatedText: String,
    val isEdited: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cloud_jobs")
data class CloudJobEntity(
    @PrimaryKey val id: String,
    val runtimeEndpoint: String,
    val jobType: String,
    val status: String,
    val logs: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "sync_checkpoints")
data class SyncCheckpointEntity(
    @PrimaryKey val providerId: String,
    val lastSyncedRevision: Long,
    val lastSyncedAt: Long,
    val accountEmail: String = "",
)
