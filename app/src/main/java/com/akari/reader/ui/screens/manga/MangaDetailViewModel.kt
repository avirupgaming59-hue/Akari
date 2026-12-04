package com.akari.reader.ui.screens.manga

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.data.local.CategoryEntity
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MangaWithDetails
import com.akari.reader.data.local.TrackEntity
import com.akari.reader.data.model.ChapterFilterMode
import com.akari.reader.data.model.ChapterSortMode
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.TrackReadingStatus
import com.akari.reader.data.model.TrackerService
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

data class MangaDetailUiState(
    val details: MangaWithDetails? = null,
    val filteredChapters: List<ChapterEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val tracks: List<TrackEntity> = emptyList(),
    val filterMode: ChapterFilterMode = ChapterFilterMode.ALL,
    val sortMode: ChapterSortMode = ChapterSortMode.CHAPTER_NUMBER,
    val sortDescending: Boolean = true,
    val selectedChapterIds: Set<Long> = emptySet(),
    val isRefreshing: Boolean = false,
)

class MangaDetailViewModel(private val repository: AkariRepository) : ViewModel() {

    private val mangaIdFlow = MutableStateFlow<Long?>(null)
    private val filterMode = MutableStateFlow(ChapterFilterMode.ALL)
    private val sortMode = MutableStateFlow(ChapterSortMode.CHAPTER_NUMBER)
    private val sortDescending = MutableStateFlow(true)
    private val selectedChapterIds = MutableStateFlow<Set<Long>>(emptySet())
    private val isRefreshing = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<MangaDetailUiState> = mangaIdFlow.flatMapLatest { id ->
        if (id == null) {
            flowOf(MangaDetailUiState())
        } else {
            combine(
                repository.observeMangaDetails(id),
                repository.observeCategories(),
                repository.observeTracks(id),
                combine(filterMode, sortMode, sortDescending, selectedChapterIds, isRefreshing) { f, s, desc, sel, ref ->
                    Controls(f, s, desc, sel, ref)
                },
            ) { details, cats, tracks, controls ->
                val rawChapters = details?.chapters.orEmpty()
                val filtered = rawChapters.filter { ch ->
                    when (controls.filter) {
                        ChapterFilterMode.ALL -> true
                        ChapterFilterMode.UNREAD -> !ch.read
                        ChapterFilterMode.READ -> ch.read
                        ChapterFilterMode.BOOKMARKED -> ch.bookmark
                        ChapterFilterMode.DOWNLOADED -> ch.downloaded
                    }
                }
                val sorted = when (controls.sort) {
                    ChapterSortMode.CHAPTER_NUMBER ->
                        if (controls.desc) filtered.sortedByDescending { it.chapterNumber } else filtered.sortedBy { it.chapterNumber }
                    ChapterSortMode.UPLOAD_DATE ->
                        if (controls.desc) filtered.sortedByDescending { it.dateUpload } else filtered.sortedBy { it.dateUpload }
                    ChapterSortMode.SOURCE_ORDER ->
                        if (controls.desc) filtered.sortedByDescending { it.id } else filtered.sortedBy { it.id }
                }
                MangaDetailUiState(
                    details = details,
                    filteredChapters = sorted,
                    categories = cats,
                    tracks = tracks,
                    filterMode = controls.filter,
                    sortMode = controls.sort,
                    sortDescending = controls.desc,
                    selectedChapterIds = controls.selected,
                    isRefreshing = controls.refreshing,
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MangaDetailUiState())

    fun load(mangaId: Long) {
        if (mangaIdFlow.value != mangaId) {
            selectedChapterIds.value = emptySet()
            mangaIdFlow.value = mangaId
        }
    }

    fun toggleFavorite() {
        val m = uiState.value.details?.manga ?: return
        viewModelScope.launch { repository.toggleFavorite(m.id, !m.inLibrary) }
    }

    fun saveNotes(notes: String) {
        val m = uiState.value.details?.manga ?: return
        viewModelScope.launch { repository.updateNotes(m.id, notes) }
    }

    fun setCategories(categoryIds: List<Long>) {
        val m = uiState.value.details?.manga ?: return
        viewModelScope.launch { repository.assignCategories(listOf(m.id), categoryIds) }
    }

    fun setReadingMode(mode: ReadingMode) {
        val m = uiState.value.details?.manga ?: return
        viewModelScope.launch { repository.updateMangaReadingMode(m.id, mode) }
    }

    fun setFilterMode(mode: ChapterFilterMode) {
        filterMode.value = mode
    }

    fun setSort(mode: ChapterSortMode, descending: Boolean) {
        sortMode.value = mode
        sortDescending.value = descending
    }

    fun toggleChapterSelection(chapterId: Long) {
        selectedChapterIds.update { cur -> if (chapterId in cur) cur - chapterId else cur + chapterId }
    }

    fun selectAllChapters() {
        selectedChapterIds.value = uiState.value.filteredChapters.map { it.id }.toSet()
    }

    fun clearChapterSelection() {
        selectedChapterIds.value = emptySet()
    }

    fun markSelectedRead(read: Boolean) {
        val ids = selectedChapterIds.value.toList()
        viewModelScope.launch {
            repository.setChaptersRead(ids, read)
            clearChapterSelection()
        }
    }

    fun bookmarkSelected(bookmarked: Boolean) {
        val ids = selectedChapterIds.value.toList()
        viewModelScope.launch {
            repository.setChaptersBookmarked(ids, bookmarked)
            clearChapterSelection()
        }
    }

    fun downloadSelected() {
        val m = uiState.value.details?.manga ?: return
        val ids = selectedChapterIds.value
        val targets = uiState.value.filteredChapters.filter { it.id in ids }
        viewModelScope.launch {
            repository.enqueueDownloads(m, targets)
            clearChapterSelection()
        }
    }

    fun downloadChapter(chapter: ChapterEntity) {
        val m = uiState.value.details?.manga ?: return
        viewModelScope.launch { repository.enqueueDownloads(m, listOf(chapter)) }
    }

    fun deleteDownloadedSelected() {
        val ids = selectedChapterIds.value.toList()
        viewModelScope.launch {
            repository.deleteDownloadedChapters(ids)
            clearChapterSelection()
        }
    }

    fun upsertTrack(
        tracker: TrackerService,
        remoteTitle: String,
        status: TrackReadingStatus,
        lastChapter: Float,
        totalChapters: Int,
        score: Float,
    ) {
        val m = uiState.value.details?.manga ?: return
        viewModelScope.launch {
            repository.upsertTrack(m.id, tracker, remoteTitle, status, lastChapter, totalChapters, score)
        }
    }

    fun deleteTrack(trackId: Long) {
        viewModelScope.launch { repository.deleteTrack(trackId) }
    }

    fun refreshChapters() {
        viewModelScope.launch {
            isRefreshing.value = true
            repository.refreshLibraryUpdates()
            isRefreshing.value = false
        }
    }

    private data class Controls(
        val filter: ChapterFilterMode,
        val sort: ChapterSortMode,
        val desc: Boolean,
        val selected: Set<Long>,
        val refreshing: Boolean,
    )
}
