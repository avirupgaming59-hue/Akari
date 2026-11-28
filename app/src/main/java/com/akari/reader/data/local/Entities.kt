package com.akari.reader.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.MediaType

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val synopsis: String,
    val mediaType: MediaType,
    val sourceId: String,
    val sourceName: String,
    val coverUrl: String,
    val externalUrl: String = "",
    val inLibrary: Boolean = false,
    val category: String = "Default",
    val unreadCount: Int = 0,
    val lastReadAt: Long = 0L,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val mediaId: String,
    val chapterNumber: Float,
    val title: String,
    val contentUrlOrPath: String = "",
    val textContent: String = "",
    val pageUrlsJson: String = "[]",
    val videoStreamUrl: String = "",
    val isRead: Boolean = false,
    val lastPosition: Long = 0L,
    val isDownloaded: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val mediaId: String,
    val chapterId: String,
    val chapterTitle: String,
    val paragraphIndex: Int,
    val excerpt: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history_entries")
data class HistoryEntryEntity(
    @PrimaryKey val mediaId: String,
    val mediaTitle: String,
    val mediaType: MediaType,
    val coverUrl: String,
    val chapterId: String,
    val chapterTitle: String,
    val positionLabel: String,
    val accessedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "download_tasks")
data class DownloadTaskEntity(
    @PrimaryKey val id: String,
    val mediaId: String,
    val mediaTitle: String,
    val chapterId: String,
    val chapterTitle: String,
    val mediaType: MediaType,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val progressPercent: Int = 0,
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "glossary_entries")
data class GlossaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceTerm: String,
    val targetTerm: String,
    val targetLanguage: String,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "extension_manifests")
data class ExtensionManifestEntity(
    @PrimaryKey val id: String,
    val name: String,
    val version: String,
    val author: String,
    val description: String,
    val mediaTypesCsv: String,
    val baseUrl: String,
    val searchPath: String,
    val permissionsCsv: String,
    val manifestJson: String,
    val isInstalled: Boolean = false,
    val isTrustedApproved: Boolean = false,
    val isAiGenerated: Boolean = false,
    val installedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "extension_repos")
data class ExtensionRepoEntity(
    @PrimaryKey val url: String,
    val name: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ecosystem_sources")
data class EcosystemSourceEntity(
    @PrimaryKey val id: String,
    val ecosystemId: String,
    val name: String,
    val mediaTypesCsv: String,
    val endpointUrl: String,
    val healthStatus: String,
    val lastMessage: String = "",
    val rawConfigJson: String = "",
    val isEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_providers")
data class AiProviderEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val providerType: AiProviderType,
    val modelName: String,
    val baseUrl: String = "",
    val timeoutSeconds: Int = 60,
    val isActive: Boolean = false,
    val isBuiltIn: Boolean = false
)

@Entity(tableName = "custom_language_packs")
data class CustomLanguagePackEntity(
    @PrimaryKey val code: String,
    val displayName: String,
    val nativeName: String,
    val translationsJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "translation_memory")
data class TranslationMemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceHash: String,
    val sourceText: String,
    val translatedText: String,
    val targetLanguage: String,
    val style: String,
    val providerId: String,
    val createdAt: Long = System.currentTimeMillis()
)

