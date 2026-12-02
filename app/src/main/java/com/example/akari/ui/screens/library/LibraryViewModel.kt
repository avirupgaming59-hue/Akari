package com.example.akari.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.akari.data.model.Category
import com.example.akari.data.model.LibraryDisplayMode
import com.example.akari.data.model.LibrarySortMode
import com.example.akari.data.model.MangaWithStats
import com.example.akari.data.repository.AkariRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val categories: List<Category> = emptyList(),
    val allManga: List<MangaWithStats> = emptyList(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val filterUnreadOnly: Boolean = false,
    val filterDownloadedOnly: Boolean = false,
    val filterStartedOnly: Boolean = false,
    val displayMode: LibraryDisplayMode = LibraryDisplayMode.COMFORTABLE_GRID,
    val sortMode: LibrarySortMode = LibrarySortMode.ALPHABETICAL,
    val sortAscending: Boolean = true,
    val gridColumns: Int = 3,
    val showCategoryTabs: Boolean = true,
    val showUnreadBadges: Boolean = true,
    val showDownloadedBadges: Boolean = true,
    val globalDownloadedOnly: Boolean = false,
    val incognitoMode: Boolean = false,
    val selectedMangaIds: Set<Long> = emptySet(),
    val isRefreshing: Boolean = false,
) {
    val hasActiveFilters: Boolean
        get() = filterUnreadOnly || filterDownloadedOnly || filterStartedOnly

    fun itemsForCategory(categoryId: Long?): List<MangaWithStats> {
        val base = if (categoryId == null) {
            allManga
        } else {
            allManga.filter { categoryId in it.categoryIds || (it.categoryIds.isEmpty() && categoryId == categories.firstOrNull()?.id) }
        }
        val filtered = base.filter { item ->
            val matchesSearch = searchQuery.isBlank() ||
                item.manga.title.contains(searchQuery, ignoreCase = true) ||
                item.manga.author.contains(searchQuery, ignoreCase = true) ||
                item.manga.genres.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesUnread = !filterUnreadOnly || item.unreadCount > 0
            val matchesDownloaded = (!filterDownloadedOnly && !globalDownloadedOnly) || item.downloadedCount > 0
            val matchesStarted = !filterStartedOnly || item.unreadCount < item.totalChapters
            matchesSearch && matchesUnread && matchesDownloaded && matchesStarted
        }
        val comparator: Comparator<MangaWithStats> = when (sortMode) {
            LibrarySortMode.ALPHABETICAL -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.manga.title }
            LibrarySortMode.LAST_READ -> compareBy { it.lastReadAt }
            LibrarySortMode.UNREAD_COUNT -> compareBy { it.unreadCount }
            LibrarySortMode.TOTAL_CHAPTERS -> compareBy { it.totalChapters }
            LibrarySortMode.DATE_ADDED -> compareBy { it.manga.addedAt }
        }
        val sorted = filtered.sortedWith(comparator)
        return if (sortAscending) sorted else sorted.reversed()
    }
}

private data class LibraryFilterBundle(
    val searchQuery: String,
    val searchActive: Boolean,
    val unreadOnly: Boolean,
    val downloadedOnly: Boolean,
    val startedOnly: Boolean,
    val selectedIds: Set<Long>,
    val isRefreshing: Boolean,
)

class LibraryViewModel(
    private val repository: AkariRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val searchActive = MutableStateFlow(false)
    private val unreadOnly = MutableStateFlow(false)
    private val downloadedOnly = MutableStateFlow(false)
    private val startedOnly = MutableStateFlow(false)
    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val isRefreshing = MutableStateFlow(false)

    private val filterBundle = combine(
        searchQuery,
        searchActive,
        unreadOnly,
        downloadedOnly,
        startedOnly,
        selectedIds,
        isRefreshing,
    ) { values ->
        LibraryFilterBundle(
            searchQuery = values[0] as String,
            searchActive = values[1] as Boolean,
            unreadOnly = values[2] as Boolean,
            downloadedOnly = values[3] as Boolean,
            startedOnly = values[4] as Boolean,
            selectedIds = @Suppress("UNCHECKED_CAST") (values[5] as Set<Long>),
            isRefreshing = values[6] as Boolean,
        )
    }

    private val prefsFlow = combine<Any?, Array<Any?>>(
        repository.preferences.libraryDisplayMode,
        repository.preferences.librarySortMode,
        repository.preferences.librarySortAscending,
        repository.preferences.gridColumnsPortrait,
        repository.preferences.showCategoryTabs,
        repository.preferences.showUnreadBadges,
        repository.preferences.showDownloadedBadges,
        repository.preferences.downloadedOnly,
        repository.preferences.incognitoMode,
    ) { values ->
        values
    }

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.categories,
        repository.libraryMangaWithStats,
        filterBundle,
        prefsFlow,
    ) { categories, manga, filters, prefs ->
        LibraryUiState(
            categories = categories,
            allManga = manga,
            searchQuery = filters.searchQuery,
            isSearchActive = filters.searchActive,
            filterUnreadOnly = filters.unreadOnly,
            filterDownloadedOnly = filters.downloadedOnly,
            filterStartedOnly = filters.startedOnly,
            displayMode = prefs[0] as LibraryDisplayMode,
            sortMode = prefs[1] as LibrarySortMode,
            sortAscending = prefs[2] as Boolean,
            gridColumns = prefs[3] as Int,
            showCategoryTabs = prefs[4] as Boolean,
            showUnreadBadges = prefs[5] as Boolean,
            showDownloadedBadges = prefs[6] as Boolean,
            globalDownloadedOnly = prefs[7] as Boolean,
            incognitoMode = prefs[8] as Boolean,
            selectedMangaIds = filters.selectedIds,
            isRefreshing = filters.isRefreshing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(),
    )

    fun setSearchActive(active: Boolean) {
        searchActive.value = active
        if (!active) searchQuery.value = ""
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleUnreadFilter() {
        unreadOnly.value = !unreadOnly.value
    }

    fun toggleDownloadedFilter() {
        downloadedOnly.value = !downloadedOnly.value
    }

    fun toggleStartedFilter() {
        startedOnly.value = !startedOnly.value
    }

    fun setDisplayMode(mode: LibraryDisplayMode) = repository.preferences.setLibraryDisplayMode(mode)

    fun setSortMode(mode: LibrarySortMode) {
        if (repository.preferences.librarySortMode.value == mode) {
            repository.preferences.setLibrarySortAscending(!repository.preferences.librarySortAscending.value)
        } else {
            repository.preferences.setLibrarySortMode(mode)
        }
    }

    fun setGridColumns(cols: Int) = repository.preferences.setGridColumnsPortrait(cols)

    fun toggleSelection(mangaId: Long) {
        selectedIds.value = selectedIds.value.toMutableSet().apply {
            if (!add(mangaId)) remove(mangaId)
        }
    }

    fun selectAll(ids: List<Long>) {
        selectedIds.value = ids.toSet()
    }

    fun clearSelection() {
        selectedIds.value = emptySet()
    }

    fun refreshLibrary() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            repository.refreshAllLibraryUpdates()
            isRefreshing.value = false
        }
    }

    fun removeSelectedFromLibrary() {
        val ids = selectedIds.value.toList()
        viewModelScope.launch {
            ids.forEach { repository.toggleFavorite(it) }
            clearSelection()
        }
    }

    fun assignCategoriesToSelected(categoryIds: Set<Long>) {
        val ids = selectedIds.value.toList()
        viewModelScope.launch {
            ids.forEach { repository.setMangaCategories(it, categoryIds) }
            clearSelection()
        }
    }

    suspend fun getNextUnreadChapterId(mangaId: Long): Long? {
        val chapters = repository.observeChapters(mangaId)
        var targetId: Long? = null
        // Direct lookup via DAO through repository helper
        return targetId
    }

    class Factory(private val repository: AkariRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LibraryViewModel(repository) as T
    }
}
