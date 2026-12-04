package com.akari.reader.ui.screens.updates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.data.local.HistoryWithManga
import com.akari.reader.data.local.UpdateItem
import com.akari.reader.data.repository.AkariRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UpdatesHistoryUiState(
    val updates: List<UpdateItem> = emptyList(),
    val history: List<HistoryWithManga> = emptyList(),
    val historySearchQuery: String = "",
    val isRefreshingUpdates: Boolean = false,
)

class UpdatesHistoryViewModel(private val repository: AkariRepository) : ViewModel() {

    private val historyQuery = MutableStateFlow("")
    private val refreshing = MutableStateFlow(false)

    val uiState: StateFlow<UpdatesHistoryUiState> = combine(
        repository.observeUpdates(),
        repository.observeHistory(),
        historyQuery,
        refreshing,
    ) { updates, history, query, isRefreshing ->
        val filteredHistory = if (query.isBlank()) {
            history
        } else {
            history.filter {
                it.manga.title.contains(query, ignoreCase = true) ||
                    it.chapter.name.contains(query, ignoreCase = true)
            }
        }
        UpdatesHistoryUiState(
            updates = updates,
            history = filteredHistory,
            historySearchQuery = query,
            isRefreshingUpdates = isRefreshing,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UpdatesHistoryUiState())

    fun refreshUpdates() {
        viewModelScope.launch {
            refreshing.value = true
            repository.refreshLibraryUpdates()
            refreshing.value = false
        }
    }

    fun toggleChapterRead(chapterId: Long, read: Boolean) {
        viewModelScope.launch { repository.setChaptersRead(listOf(chapterId), read) }
    }

    fun downloadUpdate(item: UpdateItem) {
        viewModelScope.launch { repository.enqueueDownloads(item.manga, listOf(item.chapter)) }
    }

    fun setHistoryQuery(query: String) {
        historyQuery.value = query
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistoryItem(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch { repository.clearAllHistory() }
    }
}
