package com.akari.reader.domain

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.akari.reader.core.model.TranslationStyle
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MediaItemEntity
import kotlinx.coroutines.flow.Flow

interface MangaRepository {
    suspend fun fetchChapters(media: MediaItemEntity): Result<List<ChapterEntity>>
    suspend fun getChapterPages(chapter: ChapterEntity): Result<List<String>>
    suspend fun preloadPages(context: Context, pageUrls: List<String>, currentIndex: Int)
}

interface NovelRepository {
    suspend fun fetchChapters(media: MediaItemEntity): Result<List<ChapterEntity>>
    fun parseParagraphs(rawContent: String): List<String>
}

sealed interface ResolvedStream {
    data class Ready(val uriString: String, val isLocal: Boolean, val formatHint: String) : ResolvedStream
    data class Invalid(val reason: String) : ResolvedStream
}

interface AnimeStreamResolver {
    fun resolveStream(rawUrlOrUri: String): ResolvedStream
}

data class BackupSummary(
    val mediaCount: Int,
    val chapterCount: Int,
    val glossaryCount: Int,
    val translationMemoryCount: Int,
    val ecosystemSourceCount: Int,
    val extensionCount: Int,
)

interface BackupRepository {
    suspend fun exportEncryptedBackup(destinationUri: Uri, passphrase: String): Result<BackupSummary>
    suspend fun restoreEncryptedBackup(sourceUri: Uri, passphrase: String): Result<BackupSummary>
}

interface TranslationServiceContract {
    fun translateText(
        sourceText: String,
        targetLanguageCode: String,
        targetLanguageLabel: String,
        style: TranslationStyle,
        forceRefresh: Boolean = false,
    ): Flow<String>

    suspend fun lookupCachedTranslation(
        sourceText: String,
        targetLanguageCode: String,
        style: TranslationStyle,
    ): String?
}

interface OcrServiceContract {
    suspend fun recognizeAndTranslatePage(
        bitmap: Bitmap,
        targetLanguageLabel: String,
        style: TranslationStyle,
    ): String
}
