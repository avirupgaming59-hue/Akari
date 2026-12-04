package com.akari.reader.data.repository

import com.akari.reader.data.model.ContentFormat
import com.akari.reader.data.model.MangaStatus
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.TrackReadingStatus
import com.akari.reader.data.model.TrackerService
import kotlinx.serialization.Serializable

@Serializable
data class AkariBackupPayload(
    val version: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val categories: List<BackupCategory> = emptyList(),
    val mangas: List<BackupManga> = emptyList(),
    val glossary: List<BackupGlossary> = emptyList(),
)

@Serializable
data class BackupCategory(
    val name: String,
    val sortOrder: Int,
)

@Serializable
data class BackupManga(
    val sourceId: Long,
    val sourceName: String,
    val url: String,
    val title: String,
    val author: String = "",
    val artist: String = "",
    val description: String = "",
    val genresCsv: String = "",
    val status: MangaStatus = MangaStatus.ONGOING,
    val coverKey: String = "cyber",
    val inLibrary: Boolean = true,
    val favoriteAt: Long? = null,
    val readingMode: ReadingMode = ReadingMode.DEFAULT,
    val contentFormat: ContentFormat = ContentFormat.MANGA,
    val notes: String = "",
    val categoryNames: List<String> = emptyList(),
    val chapters: List<BackupChapter> = emptyList(),
    val tracks: List<BackupTrack> = emptyList(),
)

@Serializable
data class BackupChapter(
    val url: String,
    val name: String,
    val chapterNumber: Float,
    val scanlator: String = "",
    val read: Boolean = false,
    val bookmark: Boolean = false,
    val lastPageRead: Int = 0,
    val totalPages: Int = 6,
    val dateUpload: Long = System.currentTimeMillis(),
    val textContent: String? = null,
)

@Serializable
data class BackupTrack(
    val tracker: TrackerService,
    val remoteTitle: String,
    val status: TrackReadingStatus,
    val lastChapterRead: Float,
    val totalChapters: Int,
    val score: Float,
)

@Serializable
data class BackupGlossary(
    val sourceTerm: String,
    val targetTerm: String,
    val note: String = "",
    val seriesTitle: String = "Global",
)
