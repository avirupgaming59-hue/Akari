package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.MangaCoverImage
import com.example.ui.components.formatDateBucket
import com.example.ui.components.formatRelativeDate
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    mainViewModel: MainViewModel,
    onOpenManga: (Long) -> Unit,
    onOpenReader: (Long, Long) -> Unit,
    onOpenUpcoming: () -> Unit,
) {
    val updates by mainViewModel.updateItems.collectAsStateWithLifecycle()
    val grouped = updates.groupBy { formatDateBucket(it.chapter.uploadedAt) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_updates)) },
                actions = {
                    IconButton(
                        onClick = onOpenUpcoming,
                        modifier = Modifier.testTag("updates_calendar_button"),
                    ) {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = stringResource(R.string.updates_upcoming_title),
                        )
                    }
                    IconButton(
                        onClick = mainViewModel::refreshLibraryUpdates,
                        modifier = Modifier.testTag("updates_refresh_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_refresh))
                    }
                },
            )
        },
    ) { padding ->
        if (updates.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.NewReleases,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Text(stringResource(R.string.updates_empty_title), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.updates_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                grouped.forEach { (bucket, itemsInBucket) ->
                    item(key = "header_$bucket") {
                        Text(
                            text = bucket,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        )
                    }
                    items(itemsInBucket, key = { "${it.manga.id}_${it.chapter.id}" }) { entry ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenReader(entry.manga.id, entry.chapter.id) }
                                .testTag("update_item_${entry.chapter.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                MangaCoverImage(
                                    coverUrl = entry.manga.coverUrl,
                                    localCoverKey = entry.manga.localCoverKey,
                                    contentDescription = entry.manga.title,
                                    modifier = Modifier
                                        .width(50.dp)
                                        .aspectRatio(0.72f)
                                        .clickable { onOpenManga(entry.manga.id) },
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.manga.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = entry.chapter.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (entry.chapter.read) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${entry.chapter.scanlator} • ${formatRelativeDate(entry.chapter.uploadedAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (entry.chapter.downloaded) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Downloaded",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                    )
                                } else {
                                    IconButton(
                                        onClick = {
                                            mainViewModel.repository.enqueueDownloads(
                                                entry.manga,
                                                listOf(entry.chapter),
                                            )
                                        },
                                    ) {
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
