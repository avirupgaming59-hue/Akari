package com.akari.reader.ui.screens.updates

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.ui.components.EmptyStateView
import com.akari.reader.ui.components.MangaCoverImage
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    viewModel: UpdatesHistoryViewModel,
    onOpenManga: (Long) -> Unit,
    onOpenChapter: (Long, Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Updates") },
                actions = {
                    IconButton(onClick = viewModel::refreshUpdates) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh updates")
                    }
                },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshingUpdates,
            onRefresh = viewModel::refreshUpdates,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (state.updates.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.NewReleases,
                    title = "No recent updates",
                    subtitle = "Pull down or tap refresh to check your library for new chapters.",
                    actionLabel = "Check now",
                    onAction = viewModel::refreshUpdates,
                )
            } else {
                val grouped = state.updates.groupBy {
                    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(it.chapter.dateUpload))
                }
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    grouped.forEach { (dateLabel, itemsForDate) ->
                        item(key = "header_$dateLabel") {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                            )
                        }
                        items(itemsForDate, key = { it.chapter.id }) { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenChapter(item.manga.id, item.chapter.id) }
                                    .alpha(if (item.chapter.read) 0.62f else 1f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    MangaCoverImage(
                                        coverKey = item.manga.coverKey,
                                        contentDescription = item.manga.title,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onOpenManga(item.manga.id) },
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.manga.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = item.chapter.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (item.chapter.downloaded) {
                                        IconButton(onClick = { viewModel.toggleChapterRead(item.chapter.id, !item.chapter.read) }) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = "Downloaded",
                                                tint = MaterialTheme.colorScheme.tertiary,
                                            )
                                        }
                                    } else {
                                        IconButton(onClick = { viewModel.downloadUpdate(item) }) {
                                            Icon(Icons.Rounded.Download, contentDescription = "Download chapter")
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
