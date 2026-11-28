package com.akari.reader.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.AkariApplication
import com.akari.reader.data.local.BookmarkEntity
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.domain.ResolvedStream
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AkariApplication
    private val repository = app.repository
    private val mangaPageLoader = app.mangaPageLoader
    private val animeStreamResolver = app.animeStreamResolver

    private var observeMediaJob: Job? = null
    private var observeChaptersJob: Job? = null
    private var observeBookmarksJob: Job? = null

    private val _selectedMedia = MutableStateFlow<MediaItemEntity?>(null)
    val selectedMedia: StateFlow<MediaItemEntity?> = _selectedMedia.asStateFlow()

    private val _chapters = MutableStateFlow<List<ChapterEntity>>(emptyList())
    val chapters: StateFlow<List<ChapterEntity>> = _chapters.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkEntity>> = _bookmarks.asStateFlow()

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

    fun addBookmark(
        mediaId: String,
        chapterId: String,
        chapterTitle: String,
        paragraphIndex: Int,
        excerpt: String,
        note: String = ""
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
                    note = note
                )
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

    fun saveVideoStreamUrl(chapterId: String, streamUrl: String) {
        viewModelScope.launch {
            repository.updateChapterVideoStream(chapterId, streamUrl.trim())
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
}

