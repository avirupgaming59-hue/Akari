package com.example.akari.ui.screens.updates

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveDone
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.akari.data.model.DownloadStatus
import com.example.akari.data.model.UpdateItem
import com.example.akari.data.repository.AkariRepository
import com.example.akari.ui.components.AkariEmptyState
import com.example.akari.ui.components.MangaCoverImage
import com.example.akari.ui.components.StatusBanners
import com.example.akari.ui.components.formatDateHeader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UpdatesUiState(
    val items: List<UpdateItem> = emptyList(),
    val selectedChapterIds: Set<Long> = emptySet(),
    val isRefreshing: Boolean = false,
    val downloadedOnly: Boolean = false,
    val incognitoMode: Boolean = false,
)

class UpdatesViewModel(
    private val repository: AkariRepository,
) : ViewModel() {
    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val isRefreshing = MutableStateFlow(false)

    val uiState: StateFlow<UpdatesUiState> = combine(
        repository.recentUpdates,
        selectedIds,
        isRefreshing,
        repository.preferences.downloadedOnly,
        repository.preferences.incognitoMode,
    ) { items, selected, refreshing, downloadedOnly, incognito ->
        val filtered = if (downloadedOnly) {
            items.filter { it.chapter.downloadStatus == DownloadStatus.DOWNLOADED.code }
        } else {
            items
        }
        UpdatesUiState(
            items = filtered,
            selectedChapterIds = selected,
            isRefreshing = refreshing,
            downloadedOnly = downloadedOnly,
            incognitoMode = incognito,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UpdatesUiState())

    fun refresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            repository.refreshAllLibraryUpdates()
            isRefreshing.value = false
        }
    }

    fun toggleSelection(chapterId: Long) {
        selectedIds.value = selectedIds.value.toMutableSet().apply {
            if (!add(chapterId)) remove(chapterId)
        }
    }

    fun selectAll(ids: List<Long>) {
        selectedIds.value = ids.toSet()
    }

    fun clearSelection() {
        selectedIds.value = emptySet()
    }

    fun downloadChapter(item: UpdateItem) {
        repository.enqueueDownload(item.chapter)
    }

    fun deleteSelectedDownloads() {
        val ids = selectedIds.value.toList()
        viewModelScope.launch {
            repository.deleteDownloadedChapters(ids)
            clearSelection()
        }
    }

    fun markSelectedRead(read: Boolean) {
        val ids = selectedIds.value.toList()
        viewModelScope.launch {
            repository.setChaptersRead(ids, read)
            clearSelection()
        }
    }

    fun toggleSelectedBookmarks(bookmark: Boolean) {
        val ids = selectedIds.value.toList()
        viewModelScope.launch {
            repository.setChaptersBookmarked(ids, bookmark)
            clearSelection()
        }
    }

    class Factory(private val repository: AkariRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = UpdatesViewModel(repository) as T
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun UpdatesScreen(
    viewModel: UpdatesViewModel,
    onOpenManga: (Long) -> Unit,
    onOpenChapter: (Long, Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectionMode = state.selectedChapterIds.isNotEmpty()

    BackHandler(enabled = selectionMode) {
        viewModel.clearSelection()
    }

    val grouped = remember(state.items) {
        state.items.groupBy { formatDateHeader(it.chapter.uploadedAt) }
    }

    Scaffold(
        topBar = {
            if (selectionMode) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = viewModel::clearSelection) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel selection")
                        }
                    },
                    title = { Text("${state.selectedChapterIds.size} selected") },
                    actions = {
                        IconButton(onClick = { viewModel.selectAll(state.items.map { it.chapter.id }) }) {
                            Icon(Icons.Rounded.SelectAll, contentDescription = "Select all")
                        }
                    },
                )
            } else {
                TopAppBar(
                    title = { Text("Updates", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(
                            onClick = viewModel::refresh,
                            modifier = Modifier.testTag("updates_refresh_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Check for updates")
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (selectionMode) {
                BottomAppBar {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IconButton(onClick = { viewModel.toggleSelectedBookmarks(true) }) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = "Bookmark")
                        }
                        IconButton(onClick = { viewModel.markSelectedRead(true) }) {
                            Icon(Icons.Rounded.DoneAll, contentDescription = "Mark read")
                        }
                        IconButton(onClick = { viewModel.markSelectedRead(false) }) {
                            Icon(Icons.Rounded.RemoveDone, contentDescription = "Mark unread")
                        }
                        IconButton(onClick = viewModel::deleteSelectedDownloads) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete download")
                        }
                    }
                }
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

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.weight(1f),
            ) {
                if (state.items.isEmpty()) {
                    AkariEmptyState(
                        icon = Icons.Rounded.Newspaper,
                        title = "No recent updates",
                        subtitle = "New chapters from titles in your library will appear here.",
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
                            items(groupItems, key = { it.chapter.id }) { item ->
                                val isSelected = item.chapter.id in state.selectedChapterIds
                                val dlStatus = DownloadStatus.fromCode(item.chapter.downloadStatus)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                            else Color.Transparent,
                                        )
                                        .combinedClickable(
                                            onClick = {
                                                if (selectionMode) {
                                                    viewModel.toggleSelection(item.chapter.id)
                                                } else {
                                                    onOpenChapter(item.manga.id, item.chapter.id)
                                                }
                                            },
                                            onLongClick = { viewModel.toggleSelection(item.chapter.id) },
                                        )
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(46.dp)
                                            .combinedClickable(onClick = { onOpenManga(item.manga.id) }),
                                    ) {
                                        MangaCoverImage(manga = item.manga, cornerRadius = 6)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .alpha(if (item.chapter.read) 0.55f else 1f),
                                    ) {
                                        Text(
                                            text = item.manga.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (item.chapter.bookmark) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bookmark,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Spacer(Modifier.width(4.dp))
                                            }
                                            Text(
                                                text = item.chapter.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    when (dlStatus) {
                                        DownloadStatus.DOWNLOADED -> {
                                            IconButton(onClick = {}) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DownloadDone,
                                                    contentDescription = "Downloaded",
                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                )
                                            }
                                        }
                                        DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING -> {
                                            Box(
                                                modifier = Modifier.size(48.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                CircularProgressIndicator(
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                        else -> {
                                            IconButton(onClick = { viewModel.downloadChapter(item) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Download,
                                                    contentDescription = "Download chapter",
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
