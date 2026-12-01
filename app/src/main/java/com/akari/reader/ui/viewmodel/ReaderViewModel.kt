package com.akari.reader.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.AkariApplication
import com.akari.reader.core.media.SubtitleCue
import com.akari.reader.core.media.SubtitleParser
import com.akari.reader.core.model.AnimePreferences
import com.akari.reader.core.model.MangaPreferences
import com.akari.reader.core.model.NovelPreferences
import com.akari.reader.core.model.ReadingStatus
import com.akari.reader.data.cloud.AuthenticatedDriveStream
import com.akari.reader.data.local.BookmarkEntity
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.local.TitleReaderOverrideEntity
import com.akari.reader.domain.ResolvedStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AkariApplication
    private val repository = app.repository
    private val prefs = app.preferencesRepository
    private val mangaPageLoader = app.mangaPageLoader
    private val animeStreamResolver = app.animeStreamResolver
    val googleDriveManager = app.googleDriveManager

    private var observeMediaJob: Job? = null
    private var observeChaptersJob: Job? = null
    private var observeBookmarksJob: Job? = null
    private var observeOverrideJob: Job? = null

    val mangaPreferences: StateFlow<MangaPreferences> = prefs.mangaPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MangaPreferences())

    val novelPreferences: StateFlow<NovelPreferences> = prefs.novelPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NovelPreferences())

    val animePreferences: StateFlow<AnimePreferences> = prefs.animePreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnimePreferences())

    private val _selectedMedia = MutableStateFlow<MediaItemEntity?>(null)
    val selectedMedia: StateFlow<MediaItemEntity?> = _selectedMedia.asStateFlow()

    private val _chapters = MutableStateFlow<List<ChapterEntity>>(emptyList())
    val chapters: StateFlow<List<ChapterEntity>> = _chapters.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkEntity>> = _bookmarks.asStateFlow()

    private val _titleOverride = MutableStateFlow<TitleReaderOverrideEntity?>(null)
    val titleOverride: StateFlow<TitleReaderOverrideEntity?> = _titleOverride.asStateFlow()

    private val _isLoadingChapters = MutableStateFlow(false)
    val isLoadingChapters: StateFlow<Boolean> = _isLoadingChapters.asStateFlow()

    private val _chapterError = MutableStateFlow<String?>(null)
    val chapterError: StateFlow<String?> = _chapterError.asStateFlow()

    private val _mangaPages = MutableStateFlow<List<String>>(emptyList())
    val mangaPages: StateFlow<List<String>> = _mangaPages.asStateFlow()

    private val _isLoadingPages = MutableStateFlow(false)
    val isLoadingPages: StateFlow<Boolean> = _isLoadingPages.asStateFlow()

    private val _pagesError = MutableStateFlow<String?>(null)
    val pagesError: StateFlow<String?> = _pagesError.asStateFlow()

    fun observeMediaAndChapters(mediaId: String) {
        observeMediaJob?.cancel()
        observeChaptersJob?.cancel()
        observeBookmarksJob?.cancel()
        observeOverrideJob?.cancel()

        var didAutoRefresh = false
        observeMediaJob = viewModelScope.launch {
            repository.observeMedia(mediaId).collect { media ->
                _selectedMedia.value = media
                if (media != null && !didAutoRefresh && _chapters.value.isEmpty()) {
                    didAutoRefresh = true
                    refreshChapters(media)
                }
            }
        }
        observeChaptersJob = viewModelScope.launch {
            repository.observeChapters(mediaId).collect { list ->
                _chapters.value = list
            }
        }
        observeBookmarksJob = viewModelScope.launch {
            repository.observeBookmarks(mediaId).collect { bms ->
                _bookmarks.value = bms
            }
        }
        observeOverrideJob = viewModelScope.launch {
            repository.observeTitleOverride(mediaId).collect { ov ->
                _titleOverride.value = ov
            }
        }
    }

    fun refreshChapters(media: MediaItemEntity? = _selectedMedia.value) {
        val target = media ?: return
        viewModelScope.launch {
            _isLoadingChapters.value = true
            _chapterError.value = null
            repository.loadChaptersForMedia(target)
                .onFailure { e ->
                    _chapterError.value = e.localizedMessage ?: "Failed to load chapters."
                }
            _isLoadingChapters.value = false
        }
    }

    fun loadMangaPages(chapter: ChapterEntity) {
        viewModelScope.launch {
            _isLoadingPages.value = true
            _pagesError.value = null
            repository.getMangaChapterPages(chapter)
                .onSuccess { pages ->
                    _mangaPages.value = pages
                    if (pages.isEmpty()) {
                        _pagesError.value = "No pages available for this chapter."
                    }
                }
                .onFailure { e ->
                    _pagesError.value = e.localizedMessage ?: "Failed to load chapter pages."
                }
            _isLoadingPages.value = false
        }
    }

    fun recordProgress(media: MediaItemEntity, chapter: ChapterEntity, position: Long, label: String) {
        viewModelScope.launch {
            repository.recordReadingProgress(media, chapter, position, label)
        }
    }

    fun saveChapterPosition(chapterId: String, position: Long) {
        viewModelScope.launch {
            repository.saveChapterPosition(chapterId, position)
        }
    }

    fun markChaptersRead(chapterIds: List<String>, isRead: Boolean) {
        viewModelScope.launch {
            repository.markChaptersRead(chapterIds, isRead)
        }
    }

    fun updateReadingStatus(mediaId: String, status: ReadingStatus) {
        viewModelScope.launch {
            repository.updateReadingStatus(mediaId, status)
        }
    }

    fun toggleFavorite(mediaId: String, favorite: Boolean) {
        viewModelScope.launch {
            repository.updateFavorite(mediaId, favorite)
        }
    }

    fun updateMediaCategories(mediaId: String, categories: List<String>) {
        viewModelScope.launch {
            repository.updateMediaCategories(mediaId, categories)
        }
    }

    fun saveTitleOverride(override: TitleReaderOverrideEntity) {
        viewModelScope.launch {
            repository.saveTitleOverride(override)
        }
    }

    fun deleteTitleOverride(mediaId: String) {
        viewModelScope.launch {
            repository.deleteTitleOverride(mediaId)
        }
    }

    fun updateMangaPreferences(transform: (MangaPreferences) -> MangaPreferences) {
        viewModelScope.launch { prefs.updateMangaPreferences(transform) }
    }

    fun updateNovelPreferences(transform: (NovelPreferences) -> NovelPreferences) {
        viewModelScope.launch { prefs.updateNovelPreferences(transform) }
    }

    fun resetNovelPreferences() {
        viewModelScope.launch { prefs.resetNovelPreferences() }
    }

    fun updateAnimePreferences(transform: (AnimePreferences) -> AnimePreferences) {
        viewModelScope.launch { prefs.updateAnimePreferences(transform) }
    }

    fun addBookmark(
        mediaId: String,
        chapterId: String,
        chapterTitle: String,
        paragraphIndex: Int,
        excerpt: String,
        note: String = "",
    ) {
        viewModelScope.launch {
            val id = "${mediaId}_${chapterId}_$paragraphIndex"
            repository.saveBookmark(
                BookmarkEntity(
                    id = id,
                    mediaId = mediaId,
                    chapterId = chapterId,
                    chapterTitle = chapterTitle,
                    paragraphIndex = paragraphIndex,
                    excerpt = excerpt.take(160),
                    note = note,
                ),
            )
        }
    }

    fun deleteBookmark(id: String) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
        }
    }

    fun queueDownload(media: MediaItemEntity, chapter: ChapterEntity) {
        viewModelScope.launch {
            repository.queueChapterDownload(media, chapter)
        }
    }

    fun queueBulkDownloads(media: MediaItemEntity, chapters: List<ChapterEntity>) {
        viewModelScope.launch {
            chapters.forEach { ch ->
                repository.queueChapterDownload(media, ch)
            }
        }
    }

    fun saveVideoStreamUrl(chapterId: String, streamUrl: String, label: String = "Attached") {
        viewModelScope.launch {
            repository.updateChapterVideoStream(chapterId, streamUrl.trim(), label)
        }
    }

    fun preloadMangaPages(pageUrls: List<String>, currentIndex: Int) {
        viewModelScope.launch {
            mangaPageLoader.preloadPages(app, pageUrls, currentIndex)
        }
    }

    fun resolveAnimeStream(rawUrlOrUri: String): ResolvedStream {
        return animeStreamResolver.resolveStream(rawUrlOrUri)
    }

    fun buildDriveStreamForFileId(fileId: String): Result<AuthenticatedDriveStream> {
        return googleDriveManager.buildAuthenticatedVideoStream(fileId)
    }

    suspend fun parseSubtitleUri(uri: Uri, charsetName: String): Result<List<SubtitleCue>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes = app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Unable to open subtitle file.")
                SubtitleParser.parseBytes(bytes, charsetName)
            }
        }
}
