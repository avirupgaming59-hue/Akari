package com.example.akari.ui.screens.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.akari.data.model.HistoryEntry
import com.example.akari.data.repository.AkariRepository
import com.example.akari.ui.components.AkariEmptyState
import com.example.akari.ui.components.MangaCoverImage
import com.example.akari.ui.components.StatusBanners
import com.example.akari.ui.components.formatDateHeader
import com.example.akari.ui.components.formatTimeShort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val entries: List<HistoryEntry> = emptyList(),
    val searchQuery: String = "",
    val searchActive: Boolean = false,
    val downloadedOnly: Boolean = false,
    val incognitoMode: Boolean = false,
)

class HistoryViewModel(
    private val repository: AkariRepository,
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val searchActive = MutableStateFlow(false)

    val uiState: StateFlow<HistoryUiState> = combine(
        repository.historyEntries,
        searchQuery,
        searchActive,
        repository.preferences.downloadedOnly,
        repository.preferences.incognitoMode,
    ) { entries, query, active, downloadedOnly, incognito ->
        val filtered = if (query.isBlank()) {
            entries
        } else {
            entries.filter {
                it.manga.title.contains(query, ignoreCase = true) ||
                    it.chapter.name.contains(query, ignoreCase = true)
            }
        }
        HistoryUiState(
            entries = filtered,
            searchQuery = query,
            searchActive = active,
            downloadedOnly = downloadedOnly,
            incognitoMode = incognito,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setSearchActive(active: Boolean) {
        searchActive.value = active
        if (!active) searchQuery.value = ""
    }

    fun setSearchQuery(q: String) {
        searchQuery.value = q
    }

    fun deleteEntry(historyId: Long) {
        viewModelScope.launch { repository.deleteHistoryEntry(historyId) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearAllHistory() }
    }

    class Factory(private val repository: AkariRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HistoryViewModel(repository) as T
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onOpenManga: (Long) -> Unit,
    onResumeChapter: (Long, Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = state.searchActive) {
        viewModel.setSearchActive(false)
    }

    val grouped = remember(state.entries) {
        state.entries.groupBy { formatDateHeader(it.readAt) }
    }

    Scaffold(
        topBar = {
            if (state.searchActive) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { viewModel.setSearchActive(false) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close search")
                        }
                    },
                    title = {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::setSearchQuery,
                            placeholder = { Text("Search history...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                )
            } else {
                TopAppBar(
                    title = { Text("History", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(
                            onClick = { viewModel.setSearchActive(true) },
                            modifier = Modifier.testTag("history_search_button"),
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search history")
                        }
                        IconButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.testTag("history_clear_button"),
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear history")
                        }
                    },
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            StatusBanners(
                downloadedOnly = state.downloadedOnly,
                incognitoMode = state.incognitoMode,
            )

            if (state.entries.isEmpty()) {
                AkariEmptyState(
                    icon = Icons.Rounded.History,
                    title = if (state.searchQuery.isNotBlank()) "No matching history" else "Nothing read recently",
                    subtitle = "Chapters you read will be recorded here so you can resume anytime.",
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    grouped.forEach { (dateLabel, groupItems) ->
                        item(key = "header_$dateLabel") {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                        items(groupItems, key = { it.historyId }) { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onResumeChapter(entry.manga.id, entry.chapter.id) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                MangaCoverImage(
                                    manga = entry.manga,
                                    modifier = Modifier
                                        .width(50.dp)
                                        .clickable { onOpenManga(entry.manga.id) },
                                    cornerRadius = 6,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.manga.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${entry.chapter.name} • ${formatTimeShort(entry.readAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteEntry(entry.historyId) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove from history",
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { onResumeChapter(entry.manga.id, entry.chapter.id) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Resume reading",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear all reading history?") },
            text = { Text("This removes your reading timeline without deleting library entries.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAll()
                        showClearDialog = false
                    },
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            },
        )
    }
}
