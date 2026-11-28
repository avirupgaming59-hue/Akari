package com.akari.reader.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.AkariApplication
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MediaItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AkariApplication
    private val repository = app.repository

    private val _selectedMedia = MutableStateFlow<MediaItemEntity?>(null)
    val selectedMedia: StateFlow<MediaItemEntity?> = _selectedMedia.asStateFlow()

    private val _chapters = MutableStateFlow<List<ChapterEntity>>(emptyList())
    val chapters: StateFlow<List<ChapterEntity>> = _chapters.asStateFlow()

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
        viewModelScope.launch {
            repository.observeMedia(mediaId).collect { media ->
                _selectedMedia.value = media
                if (media != null && _chapters.value.isEmpty()) {
                    refreshChapters(media)
                }
            }
        }
        viewModelScope.launch {
            repository.observeChapters(mediaId).collect { list ->
                _chapters.value = list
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
}
