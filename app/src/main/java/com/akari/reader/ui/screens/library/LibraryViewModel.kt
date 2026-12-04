package com.akari.reader.ui.screens.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.data.local.CategoryEntity
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.MangaWithDetails
import com.akari.reader.data.model.LibraryDisplayMode
import com.akari.reader.data.model.LibraryFilterState
import com.akari.reader.data.model.LibraryFilterTriState
import com.akari.reader.data.model.LibrarySortMode
import com.akari.reader.data.model.MangaStatus
import com.akari.reader.data.preferences.AkariSettingsSnapshot
import com.akari.reader.data.repository.AkariRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryMangaUiItem(
    val details: MangaWithDetails,
    val unreadCount: Int,
    val downloadedCount: Int,
    val nextUnreadChapter: ChapterEntity?,
)

data class LibraryUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val itemsByCategory: Map<Long, List<LibraryMangaUiItem>> = emptyMap(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val filterState: LibraryFilterState = LibraryFilterState(),
    val selectedMangaIds: Set<Long> = emptySet(),
    val isRefreshing: Boolean = false,
    val settings: AkariSettingsSnapshot = AkariSettingsSnapshot(),
    val statusMessage: String? = null,
)

class LibraryViewModel(private val repository: AkariRepository) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val isSearchActive = MutableStateFlow(false)
    private val filterState = MutableStateFlow(LibraryFilterState())
    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val isRefreshing = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    private val interactionFlow = combine(
        searchQuery,
        isSearchActive,
        filterState,
        selectedIds,
        isRefreshing,
    ) { query, searchOpen, filters, selected, refreshing ->
        InteractionState(query, searchOpen, filters, selected, refreshing)
    }

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeLibrary(),
        repository.observeCategories(),
        repository.settingsFlow,
        interactionFlow,
        statusMessage,
    ) { library, categories, settings, interaction, message ->
        val effectiveCategories = categories.ifEmpty {
            listOf(CategoryEntity(id = 0L, name = "Default", sortOrder = 0))
        }

        val mapped = library.mapNotNull { entry ->
            val chapters = if (settings.downloadedOnly) {
                entry.chapters.filter { it.downloaded }
            } else {
                entry.chapters
            }
            if (settings.downloadedOnly && chapters.isEmpty()) return@mapNotNull null

            val unreadCount = chapters.count { !it.read }
            val downloadedCount = chapters.count { it.downloaded }
            val nextUnread = chapters.sortedBy { it.chapterNumber }.firstOrNull { !it.read }
                ?: chapters.maxByOrNull { it.chapterNumber }

            val item = LibraryMangaUiItem(
                details = entry,
                unreadCount = unreadCount,
                downloadedCount = downloadedCount,
                nextUnreadChapter = nextUnread,
            )
            if (matchesFilterAndQuery(item, interaction.query, interaction.filters)) item else null
        }

        val sorted = sortItems(mapped, settings.librarySortMode, settings.librarySortAscending)
        val byCategory = mutableMapOf<Long, List<LibraryMangaUiItem>>()
        effectiveCategories.forEach { cat ->
            byCategory[cat.id] = if (cat.id == 0L) {
                sorted
            } else {
                sorted.filter { item ->
                    item.details.categoryRefs.any { it.categoryId == cat.id } ||
                        (item.details.categoryRefs.isEmpty() && cat == effectiveCategories.first())
                }
            }
        }

        LibraryUiState(
            categories = effectiveCategories,
            itemsByCategory = byCategory,
            searchQuery = interaction.query,
            isSearchActive = interaction.searchOpen,
            filterState = interaction.filters,
            selectedMangaIds = interaction.selected,
            isRefreshing = interaction.refreshing,
            settings = settings,
            statusMessage = message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryUiState())

    private fun matchesFilterAndQuery(
        item: LibraryMangaUiItem,
        query: String,
        filters: LibraryFilterState,
    ): Boolean {
        val m = item.details.manga
        if (query.isNotBlank()) {
            val q = query.trim()
            val matchesText = m.title.contains(q, ignoreCase = true) ||
                m.author.contains(q, ignoreCase = true) ||
                m.genresCsv.contains(q, ignoreCase = true) ||
                m.notes.contains(q, ignoreCase = true)
            if (!matchesText) return false
        }

        fun checkTri(state: LibraryFilterTriState, condition: Boolean): Boolean = when (state) {
            LibraryFilterTriState.OFF -> true
            LibraryFilterTriState.INCLUDE -> condition
            LibraryFilterTriState.EXCLUDE -> !condition
        }

        if (!checkTri(filters.unread, item.unreadCount > 0)) return false
        if (!checkTri(filters.downloaded, item.downloadedCount > 0)) return false
        if (!checkTri(filters.completed, m.status == MangaStatus.COMPLETED)) return false
        if (!checkTri(filters.started, item.details.chapters.any { it.read || it.lastPageRead > 0 })) return false
        if (!checkTri(filters.bookmarked, item.details.chapters.any { it.bookmark })) return false
        return true
    }

    private fun sortItems(
        items: List<LibraryMangaUiItem>,
        mode: LibrarySortMode,
        ascending: Boolean,
    ): List<LibraryMangaUiItem> {
        val comparator: Comparator<LibraryMangaUiItem> = when (mode) {
            LibrarySortMode.ALPHABETICAL -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.details.manga.title }
            LibrarySortMode.LAST_READ -> compareBy { it.details.manga.lastUpdate }
            LibrarySortMode.UNREAD_COUNT -> compareBy { it.unreadCount }
            LibrarySortMode.LATEST_CHAPTER -> compareBy { it.details.chapters.maxOfOrNull { ch -> ch.dateUpload } ?: 0L }
            LibrarySortMode.DATE_ADDED -> compareBy { it.details.manga.favoriteAt ?: 0L }
        }
        return if (ascending) items.sortedWith(comparator) else items.sortedWith(comparator.reversed())
    }

    fun setSearchActive(active: Boolean) {
        isSearchActive.value = active
        if (!active) searchQuery.value = ""
    }

    fun updateSearchQuery(q: String) {
        searchQuery.value = q
    }

    fun cycleFilter(field: String) {
        fun next(cur: LibraryFilterTriState) = when (cur) {
            LibraryFilterTriState.OFF -> LibraryFilterTriState.INCLUDE
            LibraryFilterTriState.INCLUDE -> LibraryFilterTriState.EXCLUDE
            LibraryFilterTriState.EXCLUDE -> LibraryFilterTriState.OFF
        }
        filterState.update { cur ->
            when (field) {
                "unread" -> cur.copy(unread = next(cur.unread))
                "downloaded" -> cur.copy(downloaded = next(cur.downloaded))
                "completed" -> cur.copy(completed = next(cur.completed))
                "started" -> cur.copy(started = next(cur.started))
                "bookmarked" -> cur.copy(bookmarked = next(cur.bookmarked))
                else -> cur
            }
        }
    }

    fun resetFilters() {
        filterState.value = LibraryFilterState()
    }

    fun setDisplayMode(mode: LibraryDisplayMode) {
        viewModelScope.launch { repository.prefs.setLibraryDisplayMode(mode) }
    }

    fun setSort(mode: LibrarySortMode, ascending: Boolean) {
        viewModelScope.launch { repository.prefs.setLibrarySort(mode, ascending) }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { repository.prefs.setGridColumns(columns) }
    }

    fun toggleBadge(type: String, value: Boolean) {
        viewModelScope.launch {
            when (type) {
                "unread" -> repository.prefs.setShowUnreadBadge(value)
                "downloaded" -> repository.prefs.setShowDownloadedBadge(value)
                "continue" -> repository.prefs.setShowContinueReading(value)
                "tabs" -> repository.prefs.setShowCategoryTabs(value)
            }
        }
    }

    fun toggleSelection(mangaId: Long) {
        selectedIds.update { cur ->
            if (mangaId in cur) cur - mangaId else cur + mangaId
        }
    }

    fun clearSelection() {
        selectedIds.value = emptySet()
    }

    fun selectAllInCategory(categoryId: Long) {
        val ids = uiState.value.itemsByCategory[categoryId].orEmpty().map { it.details.manga.id }.toSet()
        selectedIds.value = ids
    }

    fun markSelectedRead(read: Boolean) {
        val ids = selectedIds.value.toList()
        val library = uiState.value.itemsByCategory.values.flatten().distinctBy { it.details.manga.id }
        val chapterIds = library.filter { it.details.manga.id in ids }
            .flatMap { it.details.chapters.map { ch -> ch.id } }
        viewModelScope.launch {
            repository.setChaptersRead(chapterIds, read)
            clearSelection()
            statusMessage.value = if (read) "Marked chapters as read" else "Marked chapters as unread"
        }
    }

    fun downloadSelected() {
        val ids = selectedIds.value
        val library = uiState.value.itemsByCategory.values.flatten().distinctBy { it.details.manga.id }
        viewModelScope.launch {
            library.filter { it.details.manga.id in ids }.forEach { item ->
                repository.enqueueDownloads(item.details.manga, item.details.chapters.filter { !it.downloaded })
            }
            clearSelection()
            statusMessage.value = "Added unread chapters to download queue"
        }
    }

    fun assignSelectedCategories(categoryIds: List<Long>) {
        val ids = selectedIds.value.toList()
        viewModelScope.launch {
            repository.assignCategories(ids, categoryIds)
            clearSelection()
            statusMessage.value = "Updated categories"
        }
    }

    fun removeSelectedFromLibrary() {
        val ids = selectedIds.value.toList()
        viewModelScope.launch {
            repository.removeMangasFromLibrary(ids)
            clearSelection()
            statusMessage.value = "Removed ${ids.size} title(s) from library"
        }
    }

    fun refreshLibrary() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            val newCount = repository.refreshLibraryUpdates()
            isRefreshing.value = false
            statusMessage.value = if (newCount > 0) {
                "Found $newCount new chapter update"
            } else {
                "Library is up to date"
            }
        }
    }

    fun importLocalFile(uri: Uri) {
        viewModelScope.launch {
            repository.importLocalArchiveUri(uri)
                .onSuccess { statusMessage.value = "Imported local title into Library" }
                .onFailure { statusMessage.value = it.message ?: "Import failed" }
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    private data class InteractionState(
        val query: String,
        val searchOpen: Boolean,
        val filters: LibraryFilterState,
        val selected: Set<Long>,
        val refreshing: Boolean,
    )
}
