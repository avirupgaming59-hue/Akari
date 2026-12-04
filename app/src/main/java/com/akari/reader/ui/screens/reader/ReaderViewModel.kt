package com.akari.reader.ui.screens.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MangaEntity
import com.akari.reader.data.model.ColorFilterBlendMode
import com.akari.reader.data.model.ReaderFilterConfig
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.network.AiCallResult
import com.akari.reader.data.preferences.AkariSettingsSnapshot
import com.akari.reader.data.repository.AkariRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReaderUiState(
    val manga: MangaEntity? = null,
    val chaptersAscending: List<ChapterEntity> = emptyList(),
    val currentChapter: ChapterEntity? = null,
    val currentPageIndex: Int = 0,
    val effectiveReadingMode: ReadingMode = ReadingMode.RIGHT_TO_LEFT,
    val filterConfig: ReaderFilterConfig = ReaderFilterConfig(),
    val settings: AkariSettingsSnapshot = AkariSettingsSnapshot(),
    val translationResult: String? = null,
    val isTranslating: Boolean = false,
) {
    val currentChapterIndex: Int
        get() = chaptersAscending.indexOfFirst { it.id == currentChapter?.id }
    val hasPrevChapter: Boolean get() = currentChapterIndex > 0
    val hasNextChapter: Boolean get() = currentChapterIndex in 0 until (chaptersAscending.size - 1)
}

class ReaderViewModel(private val repository: AkariRepository) : ViewModel() {

    private val targetIds = MutableStateFlow<Pair<Long, Long>?>(null)
    private val currentPage = MutableStateFlow(0)
    private val filterConfig = MutableStateFlow(ReaderFilterConfig())
    private val translationState = MutableStateFlow<Pair<Boolean, String?>>(false to null)
    private var sessionStartMs = System.currentTimeMillis()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ReaderUiState> = targetIds.flatMapLatest { pair ->
        if (pair == null) {
            flowOf(ReaderUiState())
        } else {
            val (mangaId, chapterId) = pair
            combine(
                repository.observeMangaDetails(mangaId),
                repository.settingsFlow,
                currentPage,
                filterConfig,
                translationState,
            ) { details, settings, page, filters, trans ->
                val sorted = details?.chapters.orEmpty().sortedBy { it.chapterNumber }
                val activeChapter = sorted.firstOrNull { it.id == chapterId }
                val manga = details?.manga
                val effectiveMode = when {
                    activeChapter?.textContent != null -> ReadingMode.NOVEL_TEXT
                    manga?.readingMode != null && manga.readingMode != ReadingMode.DEFAULT -> manga.readingMode
                    else -> settings.defaultReadingMode
                }
                ReaderUiState(
                    manga = manga,
                    chaptersAscending = sorted,
                    currentChapter = activeChapter,
                    currentPageIndex = page,
                    effectiveReadingMode = effectiveMode,
                    filterConfig = filters,
                    settings = settings,
                    isTranslating = trans.first,
                    translationResult = trans.second,
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderUiState())

    fun openChapter(mangaId: Long, chapterId: Long) {
        sessionStartMs = System.currentTimeMillis()
        targetIds.value = mangaId to chapterId
        translationState.value = false to null
        viewModelScope.launch {
            val details = repository.observeMangaDetails(mangaId)
            // Restore saved page index if any
            currentPage.value = 0
            details.collect { d ->
                val ch = d?.chapters?.firstOrNull { it.id == chapterId }
                if (ch != null) {
                    currentPage.value = ch.lastPageRead.coerceIn(0, (ch.totalPages - 1).coerceAtLeast(0))
                    return@collect
                }
            }
        }
    }

    fun setPage(pageIndex: Int) {
        val state = uiState.value
        val chapter = state.currentChapter ?: return
        val maxPage = (chapter.totalPages - 1).coerceAtLeast(0)
        val clamped = pageIndex.coerceIn(0, maxPage)
        currentPage.value = clamped
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        val markRead = chapter.read || clamped >= maxPage
        viewModelScope.launch {
            repository.recordReadingProgress(
                mangaId = chapter.mangaId,
                chapterId = chapter.id,
                pageIndex = clamped,
                markRead = markRead,
                elapsedMs = elapsed,
            )
        }
    }

    fun switchChapter(delta: Int) {
        val state = uiState.value
        val idx = state.currentChapterIndex
        val next = state.chaptersAscending.getOrNull(idx + delta) ?: return
        openChapter(next.mangaId, next.id)
    }

    fun setReadingMode(mode: ReadingMode) {
        val manga = uiState.value.manga ?: return
        viewModelScope.launch { repository.updateMangaReadingMode(manga.id, mode) }
    }

    fun toggleBookmark() {
        val chapter = uiState.value.currentChapter ?: return
        viewModelScope.launch { repository.setChaptersBookmarked(listOf(chapter.id), !chapter.bookmark) }
    }

    fun updateFilter(transform: (ReaderFilterConfig) -> ReaderFilterConfig) {
        filterConfig.update(transform)
    }

    fun setBrightness(value: Int) = updateFilter { it.copy(customBrightness = value.coerceIn(-100, 100)) }
    fun setColorTint(enabled: Boolean, argb: Int? = null, blendMode: ColorFilterBlendMode? = null) {
        updateFilter {
            it.copy(
                colorTintEnabled = enabled,
                colorTintArgb = argb ?: it.colorTintArgb,
                blendMode = blendMode ?: it.blendMode,
            )
        }
    }

    fun setNovelTypography(fontSize: Float, lineHeight: Float) {
        viewModelScope.launch { repository.prefs.setNovelTypography(fontSize, lineHeight) }
    }

    fun translateCurrentPassage(text: String) {
        val series = uiState.value.manga?.title
        viewModelScope.launch {
            translationState.value = true to null
            when (val res = repository.translatePassage(text, series)) {
                is AiCallResult.Success -> translationState.value = false to res.text
                is AiCallResult.Error -> translationState.value = false to "Error: ${res.message}"
            }
        }
    }
}
