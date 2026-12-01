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
    val addedAt: Long = System.currentTimeMillis(),
    val readingStatus: String = "UNSET",
    val isFavorite: Boolean = false,
    val categoriesCsv: String = "Default",
    val wordCount: Int = 0,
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
    val updatedAt: Long = System.currentTimeMillis(),
    val localFilePath: String = "",
    val streamCandidatesJson: String = "[]",
    val estimatedReadMinutes: Int = 0,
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
    val createdAt: Long = System.currentTimeMillis(),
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
    val accessedAt: Long = System.currentTimeMillis(),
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
    val createdAt: Long = System.currentTimeMillis(),
    val priority: Int = 0,
    val isPaused: Boolean = false,
    val localDirUri: String = "",
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
)

@Entity(tableName = "glossary_entries")
data class GlossaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceTerm: String,
    val targetTerm: String,
    val targetLanguage: String,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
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
    val installedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "extension_repos")
data class ExtensionRepoEntity(
    @PrimaryKey val url: String,
    val name: String,
    val addedAt: Long = System.currentTimeMillis(),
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
    val updatedAt: Long = System.currentTimeMillis(),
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
    val isBuiltIn: Boolean = false,
)

@Entity(tableName = "custom_language_packs")
data class CustomLanguagePackEntity(
    @PrimaryKey val code: String,
    val displayName: String,
    val nativeName: String,
    val translationsJson: String,
    val updatedAt: Long = System.currentTimeMillis(),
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
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "title_reader_overrides")
data class TitleReaderOverrideEntity(
    @PrimaryKey val mediaId: String,
    val useCustom: Boolean = false,
    val novelFontSizeSp: Float = 18f,
    val novelLineHeight: Float = 1.6f,
    val novelMarginDp: Int = 20,
    val novelParagraphSpacingDp: Int = 16,
    val novelFirstLineIndentDp: Int = 0,
    val novelFontFamily: String = "SERIF",
    val novelJustify: Boolean = false,
    val novelLayout: String = "CONTINUOUS_SCROLL",
    val novelSurface: String = "FOLLOW_APP",
    val novelCustomBgArgb: Long = 0xFFFAF6EEL,
    val novelCustomTextArgb: Long = 0xFF1D1B18L,
    val mangaMode: String = "VERTICAL_WEBTOON",
    val mangaScaleMode: String = "FIT_WIDTH",
    val mangaCustomScale: Float = 1.0f,
    val mangaBorderCrop: Boolean = false,
    val mangaRotationDeg: Int = 0,
)

@Entity(tableName = "ai_chat_turns")
data class AiChatTurnEntity(
    @PrimaryKey val id: String,
    val isUser: Boolean,
    val text: String,
    val attachmentName: String? = null,
    val attachmentMime: String? = null,
    val providerLabel: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "library_categories")
data class LibraryCategoryEntity(
    @PrimaryKey val name: String,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "storage_entries")
data class StorageEntryEntity(
    @PrimaryKey val id: String,
    val relativePath: String,
    val displayName: String,
    val category: String,
    val sizeBytes: Long,
    val sha256: String = "",
    val mediaId: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "universal_extensions")
data class UniversalExtensionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ecosystemId: String,
    val repoUrl: String,
    val version: String,
    val availableVersion: String,
    val packageUrl: String = "",
    val endpointUrl: String = "",
    val runtimeKind: String,
    val formatType: String,
    val requiredAbisCsv: String = "",
    val minSdk: Int = 30,
    val lifecycleState: String = "DISCOVERED",
    val verifiedExecutable: Boolean = false,
    val compatibilityNote: String = "",
    val lastError: String = "",
    val dependenciesJson: String = "[]",
    val rawPayloadJson: String = "",
    val installedAt: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "dependency_cache")
data class DependencyCacheEntity(
    @PrimaryKey val id: String,
    val extensionId: String,
    val packageName: String,
    val version: String,
    val sourceUrl: String,
    val mirrorOrigin: String,
    val sha256: String,
    val license: String,
    val localFilePath: String,
    val sizeBytes: Long,
    val verified: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "preserved_repo_artifacts")
data class PreservedRepoArtifactEntity(
    @PrimaryKey val id: String,
    val repoUrl: String,
    val formatKind: String,
    val contentType: String,
    val detectedSchemaId: String = "",
    val rawFilePath: String,
    val sizeBytes: Long,
    val statusMessage: String,
    val createdAt: Long = System.currentTimeMillis(),
)
