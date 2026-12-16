package com.example.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiOcrService
import com.example.data.ai.OcrTranslationResult
import com.example.data.repository.AkariRepository
import com.example.model.Chapter
import com.example.model.Manga
import com.example.model.PageBookmark
import com.example.model.ReaderPageSource
import com.example.model.ReaderScaleMode
import com.example.model.ReadingMode
import com.example.model.TapZonePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ReaderUiState(
    val manga: Manga? = null,
    val chapter: Chapter? = null,
    val pages: List<ReaderPageSource> = emptyList(),
    val bookmarks: List<PageBookmark> = emptyList(),
    val currentPage: Int = 0,
    val readingMode: ReadingMode = ReadingMode.RIGHT_TO_LEFT,
    val hasNextChapter: Boolean = false,
    val hasPrevChapter: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val ocrBusy: Boolean = false,
    val ocrResult: OcrTranslationResult? = null,
    val ocrError: String? = null,
)

class ReaderViewModel(
    private val mangaId: Long,
    initialChapterId: Long,
    private val repository: AkariRepository,
    private val aiOcrService: AiOcrService? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    init {
        loadChapter(initialChapterId)
        viewModelScope.launch {
            repository.observeBookmarks(mangaId).collect { list ->
                _uiState.value = _uiState.value.copy(bookmarks = list)
            }
        }
    }

    fun loadChapter(chapterId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val manga = repository.observeManga(mangaId).first()
            val chapter = repository.getChapterById(chapterId)
            val prefs = repository.preferences.state.first()
            if (manga == null || chapter == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Chapter could not be loaded.",
                )
                return@launch
            }
            val next = repository.getNextChapter(mangaId, chapter.chapterNumber)
            val prev = repository.getPreviousChapter(mangaId, chapter.chapterNumber)
            val mode = manga.readingModeOverride ?: if (prefs.doublePageSpread) {
                ReadingMode.DOUBLE_PAGE
            } else {
                prefs.defaultReadingMode
            }

            repository.loadReaderPages(manga, chapter).fold(
                onSuccess = { pages ->
                    val startPage = chapter.lastPageRead.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
                    _uiState.value = _uiState.value.copy(
                        manga = manga,
                        chapter = chapter,
                        pages = pages,
                        currentPage = startPage,
                        readingMode = mode,
                        hasNextChapter = next != null,
                        hasPrevChapter = prev != null,
                        isLoading = false,
                        error = null,
                    )
                    repository.recordReadingProgress(mangaId, chapterId, startPage, pages.size, 0L)
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        manga = manga,
                        chapter = chapter,
                        readingMode = mode,
                        hasNextChapter = next != null,
                        hasPrevChapter = prev != null,
                        isLoading = false,
                        error = err.message ?: "Failed to load chapter pages",
                    )
                },
            )
        }
    }

    fun onPageChanged(pageIndex: Int) {
        val state = _uiState.value
        val ch = state.chapter ?: return
        val clamped = pageIndex.coerceIn(0, (state.pages.size - 1).coerceAtLeast(0))
        if (clamped == state.currentPage) return
        _uiState.value = state.copy(currentPage = clamped)
        viewModelScope.launch {
            repository.recordReadingProgress(mangaId, ch.id, clamped, state.pages.size, 8_000L)
        }
    }

    fun setReadingMode(mode: ReadingMode) {
        _uiState.value = _uiState.value.copy(readingMode = mode)
        viewModelScope.launch {
            repository.updateMangaReadingMode(mangaId, mode)
        }
    }

    fun updateReaderTweaks(
        scaleMode: ReaderScaleMode? = null,
        cropBorders: Boolean? = null,
        tapZonePreset: TapZonePreset? = null,
        volumeKeys: Boolean? = null,
        grayscale: Boolean? = null,
        contrast: Float? = null,
        brightness: Float? = null,
    ) {
        viewModelScope.launch {
            repository.preferences.updatePreferences { p ->
                p.copy(
                    readerScaleMode = scaleMode ?: p.readerScaleMode,
                    cropBorders = cropBorders ?: p.cropBorders,
                    tapZonePreset = tapZonePreset ?: p.tapZonePreset,
                    volumeKeyNavigation = volumeKeys ?: p.volumeKeyNavigation,
                    readerGrayscale = grayscale ?: p.readerGrayscale,
                    readerContrast = contrast ?: p.readerContrast,
                    readerBrightness = brightness ?: p.readerBrightness,
                )
            }
        }
    }

    fun toggleBookmark() {
        val ch = _uiState.value.chapter ?: return
        val nextBookmark = !ch.bookmark
        _uiState.value = _uiState.value.copy(chapter = ch.copy(bookmark = nextBookmark))
        viewModelScope.launch {
            repository.bookmarkChapters(listOf(ch.id), nextBookmark)
        }
    }

    fun addCurrentPageBookmark(note: String = "") {
        val state = _uiState.value
        val ch = state.chapter ?: return
        viewModelScope.launch {
            repository.addPageBookmark(mangaId, ch.id, state.currentPage, note)
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { repository.deletePageBookmark(id) }
    }

    fun runOcrTranslateOnCurrentPage(pageBitmap: Bitmap? = null) {
        val service = aiOcrService ?: return
        val state = _uiState.value
        val page = state.pages.getOrNull(state.currentPage)
        val fallbackLines = when (page) {
            is ReaderPageSource.LocalPanel -> listOf(
                when (page.pageIndex % 4) {
                    1 -> "The signal starts at the ridge..."
                    2 -> "Hold the line until dawn breaks!"
                    3 -> "We found the archived key."
                    else -> "Next sector - keep moving."
                },
            )
            else -> listOf("${state.manga?.title.orEmpty()} - Page ${state.currentPage + 1}")
        }
        val bmp = pageBitmap ?: service.renderSpeechBubbleSampleBitmap(fallbackLines)
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(ocrBusy = true, ocrError = null, ocrResult = null)
            val prefs = repository.preferences.state.first()
            service.ocrAndTranslateMangaPage(
                bitmap = bmp,
                fallbackDialogueText = fallbackLines.joinToString("\n"),
                targetLanguage = prefs.aiTargetLanguage,
                prefs = prefs,
            ).fold(
                onSuccess = { res ->
                    _uiState.value = _uiState.value.copy(ocrBusy = false, ocrResult = res)
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(ocrBusy = false, ocrError = err.message ?: "OCR failed")
                },
            )
        }
    }

    fun clearOcrOverlay() {
        _uiState.value = _uiState.value.copy(ocrResult = null, ocrError = null)
    }

    fun openNextChapter() {
        val ch = _uiState.value.chapter ?: return
        viewModelScope.launch {
            repository.getNextChapter(mangaId, ch.chapterNumber)?.let { next ->
                loadChapter(next.id)
            }
        }
    }

    fun openPreviousChapter() {
        val ch = _uiState.value.chapter ?: return
        viewModelScope.launch {
            repository.getPreviousChapter(mangaId, ch.chapterNumber)?.let { prev ->
                loadChapter(prev.id)
            }
        }
    }

    companion object {
        fun factory(
            mangaId: Long,
            chapterId: Long,
            repository: AkariRepository,
            aiOcrService: AiOcrService? = null,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ReaderViewModel(mangaId, chapterId, repository, aiOcrService) as T
            }
        }
    }
}
