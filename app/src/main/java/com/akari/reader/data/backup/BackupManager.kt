package com.akari.reader.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.akari.reader.core.model.AiProviderType
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.AiProviderEntity
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.local.BookmarkEntity
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.CustomLanguagePackEntity
import com.akari.reader.data.local.DownloadTaskEntity
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.ExtensionManifestEntity
import com.akari.reader.data.local.ExtensionRepoEntity
import com.akari.reader.data.local.GlossaryEntryEntity
import com.akari.reader.data.local.HistoryEntryEntity
import com.akari.reader.data.local.LibraryCategoryEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.local.PreferencesBackupSnapshot
import com.akari.reader.data.local.PreferencesRepository
import com.akari.reader.data.local.TitleReaderOverrideEntity
import com.akari.reader.data.local.TranslationMemoryEntity
import com.akari.reader.domain.BackupRepository
import com.akari.reader.domain.BackupSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

@Serializable
data class BackupMediaItemDto(
    val id: String,
    val title: String,
    val author: String,
    val synopsis: String,
    val mediaType: String,
    val sourceId: String,
    val sourceName: String,
    val coverUrl: String,
    val externalUrl: String = "",
    val inLibrary: Boolean = false,
    val category: String = "Default",
    val unreadCount: Int = 0,
    val lastReadAt: Long = 0L,
    val addedAt: Long = 0L,
    val readingStatus: String = "UNSET",
    val isFavorite: Boolean = false,
    val categoriesCsv: String = "Default",
    val wordCount: Int = 0,
)

@Serializable
data class BackupChapterDto(
    val id: String,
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
    val updatedAt: Long = 0L,
    val localFilePath: String = "",
    val streamCandidatesJson: String = "[]",
    val estimatedReadMinutes: Int = 0,
)

@Serializable
data class BackupBookmarkDto(
    val id: String,
    val mediaId: String,
    val chapterId: String,
    val chapterTitle: String,
    val paragraphIndex: Int,
    val excerpt: String,
    val note: String = "",
    val createdAt: Long = 0L,
)

@Serializable
data class BackupHistoryDto(
    val mediaId: String,
    val mediaTitle: String,
    val mediaType: String,
    val coverUrl: String,
    val chapterId: String,
    val chapterTitle: String,
    val positionLabel: String,
    val accessedAt: Long = 0L,
)

@Serializable
data class BackupDownloadDto(
    val id: String,
    val mediaId: String,
    val mediaTitle: String,
    val chapterId: String,
    val chapterTitle: String,
    val mediaType: String,
    val status: String,
    val progressPercent: Int = 0,
    val errorMessage: String? = null,
    val createdAt: Long = 0L,
)

@Serializable
data class BackupGlossaryDto(
    val id: Long = 0L,
    val sourceTerm: String,
    val targetTerm: String,
    val targetLanguage: String,
    val notes: String = "",
    val updatedAt: Long = 0L,
)

@Serializable
data class BackupTranslationMemoryDto(
    val id: Long = 0L,
    val sourceHash: String,
    val sourceText: String,
    val translatedText: String,
    val targetLanguage: String,
    val style: String,
    val providerId: String,
    val createdAt: Long = 0L,
)

@Serializable
data class BackupExtensionDto(
    val id: String,
    val name: String,
    val version: String,
    val author: String,
    val description: String,
    val mediaTypesCsv: String,
    val baseUrl: String,
    val searchPath: String,
    val permissionsCsv: String,
    val manifestJson: String,
    val isInstalled: Boolean,
    val isTrustedApproved: Boolean,
    val isAiGenerated: Boolean,
    val installedAt: Long,
)

@Serializable
data class BackupRepoDto(
    val url: String,
    val name: String,
    val addedAt: Long,
)

@Serializable
data class BackupEcosystemSourceDto(
    val id: String,
    val ecosystemId: String,
    val name: String,
    val mediaTypesCsv: String,
    val endpointUrl: String,
    val healthStatus: String,
    val lastMessage: String = "",
    val rawConfigJson: String = "",
    val isEnabled: Boolean = true,
    val updatedAt: Long = 0L,
)

@Serializable
data class BackupAiProviderMetadataDto(
    val id: String,
    val displayName: String,
    val providerType: String,
    val modelName: String,
    val baseUrl: String,
    val timeoutSeconds: Int,
    val isActive: Boolean,
    val isBuiltIn: Boolean,
)

@Serializable
data class BackupLanguagePackDto(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val translationsJson: String,
    val updatedAt: Long,
)

@Serializable
data class BackupTitleOverrideDto(
    val mediaId: String,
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

@Serializable
data class BackupCategoryDto(
    val name: String,
    val sortOrder: Int = 0,
    val createdAt: Long = 0L,
)

@Serializable
data class AkariBackupPayload(
    val schemaVersion: Int = 4,
    val exportedAt: Long = System.currentTimeMillis(),
    val includesSecretApiKeys: Boolean = false,
    val mediaItems: List<BackupMediaItemDto> = emptyList(),
    val chapters: List<BackupChapterDto> = emptyList(),
    val bookmarks: List<BackupBookmarkDto> = emptyList(),
    val history: List<BackupHistoryDto> = emptyList(),
    val downloads: List<BackupDownloadDto> = emptyList(),
    val glossary: List<BackupGlossaryDto> = emptyList(),
    val translationMemory: List<BackupTranslationMemoryDto> = emptyList(),
    val extensions: List<BackupExtensionDto> = emptyList(),
    val repos: List<BackupRepoDto> = emptyList(),
    val ecosystemSources: List<BackupEcosystemSourceDto> = emptyList(),
    val aiProvidersMetadata: List<BackupAiProviderMetadataDto> = emptyList(),
    val customLanguagePacks: List<BackupLanguagePackDto> = emptyList(),
    val titleOverrides: List<BackupTitleOverrideDto> = emptyList(),
    val categories: List<BackupCategoryDto> = emptyList(),
    val preferences: PreferencesBackupSnapshot = PreferencesBackupSnapshot(),
)

@Serializable
data class EncryptedBackupEnvelope(
    val format: String = "AKARI_ENCRYPTED_BACKUP_V1",
    val kdf: String = "PBKDF2WithHmacSHA256",
    val iterations: Int = 120_000,
    val cipher: String = "AES/GCM/NoPadding",
    val saltBase64: String,
    val ivBase64: String,
    val payloadSha256: String,
    val ciphertextBase64: String,
)

class BackupManager(
    private val context: Context,
    private val database: AkariDatabase,
    private val preferencesRepository: PreferencesRepository,
) : BackupRepository {

    private val dao = database.akariDao()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun exportEncryptedBackup(
        destinationUri: Uri,
        passphrase: String,
    ): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val (bytes, summary) = buildEncryptedBackupBytes(passphrase)
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: error("Unable to open backup destination output stream.")
            summary
        }
    }

    override suspend fun restoreEncryptedBackup(
        sourceUri: Uri,
        passphrase: String,
    ): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: error("Unable to read backup file.")
            restoreFromEncryptedBytes(bytes, passphrase)
        }
    }

    suspend fun buildEncryptedBackupBytes(passphrase: String): Pair<ByteArray, BackupSummary> {
        require(passphrase.length >= 6) { "Backup passphrase must be at least 6 characters." }
        val payload = capturePayload()
        val plaintextBytes = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
        val digestHex = sha256Hex(plaintextBytes)

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val iterations = 120_000
        val key = deriveAesKey(passphrase, salt, iterations)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val ciphertext = cipher.doFinal(plaintextBytes)

        val envelope = EncryptedBackupEnvelope(
            iterations = iterations,
            saltBase64 = Base64.getEncoder().encodeToString(salt),
            ivBase64 = Base64.getEncoder().encodeToString(iv),
            payloadSha256 = digestHex,
            ciphertextBase64 = Base64.getEncoder().encodeToString(ciphertext),
        )
        val outBytes = json.encodeToString(envelope).toByteArray(Charsets.UTF_8)
        val summary = BackupSummary(
            mediaCount = payload.mediaItems.size,
            chapterCount = payload.chapters.size,
            glossaryCount = payload.glossary.size,
            translationMemoryCount = payload.translationMemory.size,
            ecosystemSourceCount = payload.ecosystemSources.size,
            extensionCount = payload.extensions.size,
        )
        return outBytes to summary
    }

    suspend fun restoreFromEncryptedBytes(bytes: ByteArray, passphrase: String): BackupSummary {
        require(passphrase.isNotBlank()) { "Passphrase is required to decrypt backup." }
        val envelope = runCatching {
            json.decodeFromString<EncryptedBackupEnvelope>(bytes.toString(Charsets.UTF_8))
        }.getOrElse {
            error("Invalid AKARI encrypted backup format.")
        }
        require(envelope.format == "AKARI_ENCRYPTED_BACKUP_V1") {
            "Unsupported backup envelope format: ${envelope.format}"
        }

        val salt = Base64.getDecoder().decode(envelope.saltBase64)
        val iv = Base64.getDecoder().decode(envelope.ivBase64)
        val ciphertext = Base64.getDecoder().decode(envelope.ciphertextBase64)
        val key = deriveAesKey(passphrase, salt, envelope.iterations.coerceIn(10_000, 300_000))

        val plaintextBytes = try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            cipher.doFinal(ciphertext)
        } catch (_: Exception) {
            error("Decryption failed: incorrect passphrase or corrupted/tampered backup.")
        }

        val actualSha = sha256Hex(plaintextBytes)
        if (!actualSha.equals(envelope.payloadSha256, ignoreCase = true)) {
            error("Backup integrity checksum mismatch.")
        }

        val payload = json.decodeFromString<AkariBackupPayload>(plaintextBytes.toString(Charsets.UTF_8))
        applyPayload(payload)

        return BackupSummary(
            mediaCount = payload.mediaItems.size,
            chapterCount = payload.chapters.size,
            glossaryCount = payload.glossary.size,
            translationMemoryCount = payload.translationMemory.size,
            ecosystemSourceCount = payload.ecosystemSources.size,
            extensionCount = payload.extensions.size,
        )
    }

    private suspend fun capturePayload(): AkariBackupPayload {
        return AkariBackupPayload(
            schemaVersion = 4,
            exportedAt = System.currentTimeMillis(),
            includesSecretApiKeys = false,
            mediaItems = dao.getAllMediaItems().map {
                BackupMediaItemDto(
                    id = it.id,
                    title = it.title,
                    author = it.author,
                    synopsis = it.synopsis,
                    mediaType = it.mediaType.name,
                    sourceId = it.sourceId,
                    sourceName = it.sourceName,
                    coverUrl = it.coverUrl,
                    externalUrl = it.externalUrl,
                    inLibrary = it.inLibrary,
                    category = it.category,
                    unreadCount = it.unreadCount,
                    lastReadAt = it.lastReadAt,
                    addedAt = it.addedAt,
                    readingStatus = it.readingStatus,
                    isFavorite = it.isFavorite,
                    categoriesCsv = it.categoriesCsv,
                    wordCount = it.wordCount,
                )
            },
            chapters = dao.getAllChapters().map {
                BackupChapterDto(
                    id = it.id,
                    mediaId = it.mediaId,
                    chapterNumber = it.chapterNumber,
                    title = it.title,
                    contentUrlOrPath = it.contentUrlOrPath,
                    textContent = it.textContent,
                    pageUrlsJson = it.pageUrlsJson,
                    videoStreamUrl = it.videoStreamUrl,
                    isRead = it.isRead,
                    lastPosition = it.lastPosition,
                    isDownloaded = it.isDownloaded,
                    updatedAt = it.updatedAt,
                    localFilePath = it.localFilePath,
                    streamCandidatesJson = it.streamCandidatesJson,
                    estimatedReadMinutes = it.estimatedReadMinutes,
                )
            },
            bookmarks = dao.getAllBookmarks().map {
                BackupBookmarkDto(
                    id = it.id,
                    mediaId = it.mediaId,
                    chapterId = it.chapterId,
                    chapterTitle = it.chapterTitle,
                    paragraphIndex = it.paragraphIndex,
                    excerpt = it.excerpt,
                    note = it.note,
                    createdAt = it.createdAt,
                )
            },
            history = dao.getAllHistory().map {
                BackupHistoryDto(
                    mediaId = it.mediaId,
                    mediaTitle = it.mediaTitle,
                    mediaType = it.mediaType.name,
                    coverUrl = it.coverUrl,
                    chapterId = it.chapterId,
                    chapterTitle = it.chapterTitle,
                    positionLabel = it.positionLabel,
                    accessedAt = it.accessedAt,
                )
            },
            downloads = dao.getAllDownloads().map {
                BackupDownloadDto(
                    id = it.id,
                    mediaId = it.mediaId,
                    mediaTitle = it.mediaTitle,
                    chapterId = it.chapterId,
                    chapterTitle = it.chapterTitle,
                    mediaType = it.mediaType.name,
                    status = it.status.name,
                    progressPercent = it.progressPercent,
                    errorMessage = it.errorMessage,
                    createdAt = it.createdAt,
                )
            },
            glossary = dao.getGlossarySnapshot().map {
                BackupGlossaryDto(
                    id = it.id,
                    sourceTerm = it.sourceTerm,
                    targetTerm = it.targetTerm,
                    targetLanguage = it.targetLanguage,
                    notes = it.notes,
                    updatedAt = it.updatedAt,
                )
            },
            translationMemory = dao.getAllTranslationMemory().map {
                BackupTranslationMemoryDto(
                    id = it.id,
                    sourceHash = it.sourceHash,
                    sourceText = it.sourceText,
                    translatedText = it.translatedText,
                    targetLanguage = it.targetLanguage,
                    style = it.style,
                    providerId = it.providerId,
                    createdAt = it.createdAt,
                )
            },
            extensions = dao.getAllExtensions().map {
                BackupExtensionDto(
                    id = it.id,
                    name = it.name,
                    version = it.version,
                    author = it.author,
                    description = it.description,
                    mediaTypesCsv = it.mediaTypesCsv,
                    baseUrl = it.baseUrl,
                    searchPath = it.searchPath,
                    permissionsCsv = it.permissionsCsv,
                    manifestJson = it.manifestJson,
                    isInstalled = it.isInstalled,
                    isTrustedApproved = it.isTrustedApproved,
                    isAiGenerated = it.isAiGenerated,
                    installedAt = it.installedAt,
                )
            },
            repos = dao.getAllRepos().map { BackupRepoDto(it.url, it.name, it.addedAt) },
            ecosystemSources = dao.getAllEcosystemSources().map {
                BackupEcosystemSourceDto(
                    id = it.id,
                    ecosystemId = it.ecosystemId,
                    name = it.name,
                    mediaTypesCsv = it.mediaTypesCsv,
                    endpointUrl = it.endpointUrl,
                    healthStatus = it.healthStatus,
                    lastMessage = it.lastMessage,
                    rawConfigJson = it.rawConfigJson,
                    isEnabled = it.isEnabled,
                    updatedAt = it.updatedAt,
                )
            },
            aiProvidersMetadata = dao.getAllAiProviders().map {
                BackupAiProviderMetadataDto(
                    id = it.id,
                    displayName = it.displayName,
                    providerType = it.providerType.name,
                    modelName = it.modelName,
                    baseUrl = it.baseUrl,
                    timeoutSeconds = it.timeoutSeconds,
                    isActive = it.isActive,
                    isBuiltIn = it.isBuiltIn,
                )
            },
            customLanguagePacks = dao.getAllCustomLanguagePacks().map {
                BackupLanguagePackDto(it.code, it.displayName, it.nativeName, it.translationsJson, it.updatedAt)
            },
            titleOverrides = dao.getAllTitleOverrides().map {
                BackupTitleOverrideDto(
                    mediaId = it.mediaId,
                    useCustom = it.useCustom,
                    novelFontSizeSp = it.novelFontSizeSp,
                    novelLineHeight = it.novelLineHeight,
                    novelMarginDp = it.novelMarginDp,
                    novelParagraphSpacingDp = it.novelParagraphSpacingDp,
                    novelFirstLineIndentDp = it.novelFirstLineIndentDp,
                    novelFontFamily = it.novelFontFamily,
                    novelJustify = it.novelJustify,
                    novelLayout = it.novelLayout,
                    novelSurface = it.novelSurface,
                    novelCustomBgArgb = it.novelCustomBgArgb,
                    novelCustomTextArgb = it.novelCustomTextArgb,
                    mangaMode = it.mangaMode,
                    mangaScaleMode = it.mangaScaleMode,
                    mangaCustomScale = it.mangaCustomScale,
                    mangaBorderCrop = it.mangaBorderCrop,
                    mangaRotationDeg = it.mangaRotationDeg,
                )
            },
            categories = dao.getAllCategories().map { BackupCategoryDto(it.name, it.sortOrder, it.createdAt) },
            preferences = preferencesRepository.exportSnapshot(),
        )
    }

    private suspend fun applyPayload(payload: AkariBackupPayload) {
        database.withTransaction {
            dao.upsertMediaList(
                payload.mediaItems.map {
                    MediaItemEntity(
                        id = it.id,
                        title = it.title,
                        author = it.author,
                        synopsis = it.synopsis,
                        mediaType = runCatching { MediaType.valueOf(it.mediaType) }.getOrDefault(MediaType.MANGA),
                        sourceId = it.sourceId,
                        sourceName = it.sourceName,
                        coverUrl = it.coverUrl,
                        externalUrl = it.externalUrl,
                        inLibrary = it.inLibrary,
                        category = it.category,
                        unreadCount = it.unreadCount,
                        lastReadAt = it.lastReadAt,
                        addedAt = it.addedAt,
                        readingStatus = it.readingStatus,
                        isFavorite = it.isFavorite,
                        categoriesCsv = it.categoriesCsv,
                        wordCount = it.wordCount,
                    )
                },
            )
            dao.upsertChapters(
                payload.chapters.map {
                    ChapterEntity(
                        id = it.id,
                        mediaId = it.mediaId,
                        chapterNumber = it.chapterNumber,
                        title = it.title,
                        contentUrlOrPath = it.contentUrlOrPath,
                        textContent = it.textContent,
                        pageUrlsJson = it.pageUrlsJson,
                        videoStreamUrl = it.videoStreamUrl,
                        isRead = it.isRead,
                        lastPosition = it.lastPosition,
                        isDownloaded = it.isDownloaded,
                        updatedAt = it.updatedAt,
                        localFilePath = it.localFilePath,
                        streamCandidatesJson = it.streamCandidatesJson,
                        estimatedReadMinutes = it.estimatedReadMinutes,
                    )
                },
            )
            dao.upsertBookmarks(
                payload.bookmarks.map {
                    BookmarkEntity(
                        id = it.id,
                        mediaId = it.mediaId,
                        chapterId = it.chapterId,
                        chapterTitle = it.chapterTitle,
                        paragraphIndex = it.paragraphIndex,
                        excerpt = it.excerpt,
                        note = it.note,
                        createdAt = it.createdAt,
                    )
                },
            )
            dao.upsertHistoryList(
                payload.history.map {
                    HistoryEntryEntity(
                        mediaId = it.mediaId,
                        mediaTitle = it.mediaTitle,
                        mediaType = runCatching { MediaType.valueOf(it.mediaType) }.getOrDefault(MediaType.MANGA),
                        coverUrl = it.coverUrl,
                        chapterId = it.chapterId,
                        chapterTitle = it.chapterTitle,
                        positionLabel = it.positionLabel,
                        accessedAt = it.accessedAt,
                    )
                },
            )
            dao.upsertDownloads(
                payload.downloads.map {
                    DownloadTaskEntity(
                        id = it.id,
                        mediaId = it.mediaId,
                        mediaTitle = it.mediaTitle,
                        chapterId = it.chapterId,
                        chapterTitle = it.chapterTitle,
                        mediaType = runCatching { MediaType.valueOf(it.mediaType) }.getOrDefault(MediaType.MANGA),
                        status = runCatching { DownloadStatus.valueOf(it.status) }.getOrDefault(DownloadStatus.QUEUED),
                        progressPercent = it.progressPercent,
                        errorMessage = it.errorMessage,
                        createdAt = it.createdAt,
                    )
                },
            )
            dao.upsertGlossaryList(
                payload.glossary.map {
                    GlossaryEntryEntity(
                        id = it.id,
                        sourceTerm = it.sourceTerm,
                        targetTerm = it.targetTerm,
                        targetLanguage = it.targetLanguage,
                        notes = it.notes,
                        updatedAt = it.updatedAt,
                    )
                },
            )
            dao.upsertTranslationMemoryList(
                payload.translationMemory.map {
                    TranslationMemoryEntity(
                        id = it.id,
                        sourceHash = it.sourceHash,
                        sourceText = it.sourceText,
                        translatedText = it.translatedText,
                        targetLanguage = it.targetLanguage,
                        style = it.style,
                        providerId = it.providerId,
                        createdAt = it.createdAt,
                    )
                },
            )
            dao.upsertExtensions(
                payload.extensions.map {
                    ExtensionManifestEntity(
                        id = it.id,
                        name = it.name,
                        version = it.version,
                        author = it.author,
                        description = it.description,
                        mediaTypesCsv = it.mediaTypesCsv,
                        baseUrl = it.baseUrl,
                        searchPath = it.searchPath,
                        permissionsCsv = it.permissionsCsv,
                        manifestJson = it.manifestJson,
                        isInstalled = it.isInstalled,
                        isTrustedApproved = it.isTrustedApproved,
                        isAiGenerated = it.isAiGenerated,
                        installedAt = it.installedAt,
                    )
                },
            )
            dao.upsertRepos(payload.repos.map { ExtensionRepoEntity(it.url, it.name, it.addedAt) })
            dao.upsertEcosystemSources(
                payload.ecosystemSources.map {
                    EcosystemSourceEntity(
                        id = it.id,
                        ecosystemId = it.ecosystemId,
                        name = it.name,
                        mediaTypesCsv = it.mediaTypesCsv,
                        endpointUrl = it.endpointUrl,
                        healthStatus = it.healthStatus,
                        lastMessage = it.lastMessage,
                        rawConfigJson = it.rawConfigJson,
                        isEnabled = it.isEnabled,
                        updatedAt = it.updatedAt,
                    )
                },
            )
            dao.upsertAiProviders(
                payload.aiProvidersMetadata.map {
                    AiProviderEntity(
                        id = it.id,
                        displayName = it.displayName,
                        providerType = runCatching { AiProviderType.valueOf(it.providerType) }
                            .getOrDefault(AiProviderType.FIREBASE_AI_BUILTIN),
                        modelName = it.modelName,
                        baseUrl = it.baseUrl,
                        timeoutSeconds = it.timeoutSeconds,
                        isActive = it.isActive,
                        isBuiltIn = it.isBuiltIn,
                    )
                },
            )
            dao.upsertCustomLanguagePacks(
                payload.customLanguagePacks.map {
                    CustomLanguagePackEntity(it.code, it.displayName, it.nativeName, it.translationsJson, it.updatedAt)
                },
            )
            if (payload.titleOverrides.isNotEmpty()) {
                dao.upsertTitleOverrides(
                    payload.titleOverrides.map {
                        TitleReaderOverrideEntity(
                            mediaId = it.mediaId,
                            useCustom = it.useCustom,
                            novelFontSizeSp = it.novelFontSizeSp,
                            novelLineHeight = it.novelLineHeight,
                            novelMarginDp = it.novelMarginDp,
                            novelParagraphSpacingDp = it.novelParagraphSpacingDp,
                            novelFirstLineIndentDp = it.novelFirstLineIndentDp,
                            novelFontFamily = it.novelFontFamily,
                            novelJustify = it.novelJustify,
                            novelLayout = it.novelLayout,
                            novelSurface = it.novelSurface,
                            novelCustomBgArgb = it.novelCustomBgArgb,
                            novelCustomTextArgb = it.novelCustomTextArgb,
                            mangaMode = it.mangaMode,
                            mangaScaleMode = it.mangaScaleMode,
                            mangaCustomScale = it.mangaCustomScale,
                            mangaBorderCrop = it.mangaBorderCrop,
                            mangaRotationDeg = it.mangaRotationDeg,
                        )
                    },
                )
            }
            if (payload.categories.isNotEmpty()) {
                dao.upsertCategories(
                    payload.categories.map {
                        LibraryCategoryEntity(it.name, it.sortOrder, it.createdAt)
                    },
                )
            }
        }
        preferencesRepository.restoreSnapshot(payload.preferences)
    }

    private fun deriveAesKey(passphrase: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, iterations, 256)
        val raw = factory.generateSecret(spec).encoded
        return SecretKeySpec(raw, "AES")
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
