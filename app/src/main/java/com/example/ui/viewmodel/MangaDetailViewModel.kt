package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AkariRepository
import com.example.model.Category
import com.example.model.Chapter
import com.example.model.ChapterSortMode
import com.example.model.Manga
import com.example.model.ReadingMode
import com.example.model.TrackEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MangaDetailUiState(
    val manga: Manga? = null,
    val chapters: List<Chapter> = emptyList(),
    val categories: List<Category> = emptyList(),
    val tracks: List<TrackEntry> = emptyList(),
    val sortMode: ChapterSortMode = ChapterSortMode.CHAPTER_NUMBER,
    val sortDescending: Boolean = true,
    val filterUnreadOnly: Boolean = false,
    val filterBookmarkedOnly: Boolean = false,
    val filterDownloadedOnly: Boolean = false,
    val selectedChapterIds: Set<Long> = emptySet(),
    val isRefreshing: Boolean = false,
    val message: String? = null,
)

class MangaDetailViewModel(
    private val mangaId: Long,
    private val repository: AkariRepository,
) : ViewModel() {

    private val _sortMode = MutableStateFlow(ChapterSortMode.CHAPTER_NUMBER)
    private val _sortDescending = MutableStateFlow(true)
    private val _filterUnread = MutableStateFlow(false)
    private val _filterBookmarked = MutableStateFlow(false)
    private val _filterDownloaded = MutableStateFlow(false)
    private val _selectedChapterIds = MutableStateFlow<Set<Long>>(emptySet())
    private val _isRefreshing = MutableStateFlow(false)
    private val _message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<MangaDetailUiState> = combine(
        repository.observeManga(mangaId),
        repository.observeChapters(mangaId),
        repository.categories,
        repository.observeTracks(mangaId),
        _sortMode,
        _sortDescending,
        _filterUnread,
        _filterBookmarked,
        _filterDownloaded,
        _selectedChapterIds,
        _isRefreshing,
        _message,
    ) { values ->
        val manga = values[0] as Manga?
        @Suppress("UNCHECKED_CAST")
        val rawChapters = values[1] as List<Chapter>
        @Suppress("UNCHECKED_CAST")
        val cats = values[2] as List<Category>
        @Suppress("UNCHECKED_CAST")
        val tracks = values[3] as List<TrackEntry>
        val sortMode = values[4] as ChapterSortMode
        val sortDesc = values[5] as Boolean
        val fUnread = values[6] as Boolean
        val fBookmarked = values[7] as Boolean
        val fDownloaded = values[8] as Boolean
        @Suppress("UNCHECKED_CAST")
        val selectedIds = values[9] as Set<Long>
        val refreshing = values[10] as Boolean
        val msg = values[11] as String?

        val filtered = rawChapters.filter { ch ->
            (!fUnread || !ch.read) &&
                (!fBookmarked || ch.bookmark) &&
                (!fDownloaded || ch.downloaded)
        }
        val sorted = when (sortMode) {
            ChapterSortMode.CHAPTER_NUMBER -> filtered.sortedBy { it.chapterNumber }
            ChapterSortMode.SOURCE_ORDER -> filtered.sortedBy { it.id }
            ChapterSortMode.UPLOAD_DATE -> filtered.sortedBy { it.uploadedAt }
        }.let { if (sortDesc) it.reversed() else it }

        MangaDetailUiState(
            manga = manga,
            chapters = sorted,
            categories = cats,
            tracks = tracks,
            sortMode = sortMode,
            sortDescending = sortDesc,
            filterUnreadOnly = fUnread,
            filterBookmarkedOnly = fBookmarked,
            filterDownloadedOnly = fDownloaded,
            selectedChapterIds = selectedIds,
            isRefreshing = refreshing,
            message = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MangaDetailUiState())

    fun clearMessage() {
        _message.value = null
    }

    fun toggleFavorite() = viewModelScope.launch {
        val added = repository.toggleLibraryFavorite(mangaId)
        _message.value = if (added) "Added to Library" else "Removed from Library"
    }

    fun assignCategories(categoryIds: List<Long>) = viewModelScope.launch {
        repository.setMangaCategories(mangaId, categoryIds)
        _message.value = "Categories updated"
    }

    fun updateNotes(notes: String) = viewModelScope.launch {
        repository.updateMangaNotes(mangaId, notes)
        _message.value = "Notes saved"
    }

    fun setReadingModeOverride(mode: ReadingMode?) = viewModelScope.launch {
        repository.updateMangaReadingMode(mangaId, mode)
    }

    fun refreshChapters() = viewModelScope.launch {
        _isRefreshing.value = true
        repository.refreshMangaChapters(mangaId).fold(
            onSuccess = { added ->
                _message.value = if (added > 0) "Synced $added new chapter(s)" else "Chapters up to date"
            },
            onFailure = { _message.value = "Refresh failed: ${it.message}" },
        )
        _isRefreshing.value = false
    }

    fun setChapterSort(mode: ChapterSortMode, descending: Boolean) {
        _sortMode.value = mode
        _sortDescending.value = descending
    }

    fun setChapterFilters(unreadOnly: Boolean, bookmarkedOnly: Boolean, downloadedOnly: Boolean) {
        _filterUnread.value = unreadOnly
        _filterBookmarked.value = bookmarkedOnly
        _filterDownloaded.value = downloadedOnly
    }

    fun toggleChapterSelection(chapterId: Long) {
        _selectedChapterIds.value = _selectedChapterIds.value.let {
            if (chapterId in it) it - chapterId else it + chapterId
        }
    }

    fun clearChapterSelection() {
        _selectedChapterIds.value = emptySet()
    }

    fun selectAllChapters() {
        _selectedChapterIds.value = uiState.value.chapters.map { it.id }.toSet()
    }

    fun markSelectedRead(read: Boolean) = viewModelScope.launch {
        repository.markChaptersRead(_selectedChapterIds.value.toList(), read)
        _selectedChapterIds.value = emptySet()
    }

    fun markPreviousChaptersRead(targetChapter: Chapter) = viewModelScope.launch {
        val ids = uiState.value.chapters
            .filter { it.chapterNumber < targetChapter.chapterNumber }
            .map { it.id }
        repository.markChaptersRead(ids, true)
        _selectedChapterIds.value = emptySet()
        _message.value = "Marked previous chapters as read"
    }

    fun bookmarkSelected(bookmarked: Boolean) = viewModelScope.launch {
        repository.bookmarkChapters(_selectedChapterIds.value.toList(), bookmarked)
        _selectedChapterIds.value = emptySet()
    }

    fun downloadSelected() {
        val manga = uiState.value.manga ?: return
        val selected = uiState.value.chapters.filter { it.id in _selectedChapterIds.value }
        repository.enqueueDownloads(manga, selected)
        _selectedChapterIds.value = emptySet()
        _message.value = "Queued ${selected.size} chapter(s) for download"
    }

    fun downloadSingleChapter(chapter: Chapter) {
        val manga = uiState.value.manga ?: return
        repository.enqueueDownloads(manga, listOf(chapter))
        _message.value = "Downloading ${chapter.name}"
    }

    fun deleteSelectedDownloads() = viewModelScope.launch {
        repository.deleteChapterDownloads(_selectedChapterIds.value.toList())
        _selectedChapterIds.value = emptySet()
        _message.value = "Removed downloaded chapters"
    }

    fun upsertTrack(trackerName: String, status: String, lastChapterRead: Double, score: Int) =
        viewModelScope.launch {
            val total = uiState.value.chapters.size
            repository.upsertTrack(mangaId, trackerName, status, lastChapterRead, total, score)
            _message.value = "Updated $trackerName tracker"
        }

    fun deleteTrack(trackId: Long) = viewModelScope.launch {
        repository.deleteTrack(trackId)
    }

    suspend fun getResumeChapterId(): Long? = repository.getFirstUnreadChapter(mangaId)?.id

    companion object {
        fun factory(mangaId: Long, repository: AkariRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MangaDetailViewModel(mangaId, repository) as T
                }
            }
    }
}
