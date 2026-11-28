package com.akari.reader.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.akari.reader.ui.viewmodel.ReaderViewModel

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@OptIn(UnstableApi::class)
@Composable
fun AnimePlayerScreen(
    mediaId: String,
    chapterId: String,
    readerViewModel: ReaderViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val media by readerViewModel.selectedMedia.collectAsStateWithLifecycle()
    val chapters by readerViewModel.chapters.collectAsStateWithLifecycle()
    val currentChapter = chapters.find { it.id == chapterId }

    var activeStreamUrl by remember(currentChapter?.videoStreamUrl) {
        mutableStateOf(currentChapter?.videoStreamUrl.orEmpty())
    }
    var urlInput by remember(currentChapter?.videoStreamUrl) {
        mutableStateOf(currentChapter?.videoStreamUrl.orEmpty())
    }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            activeStreamUrl = uri.toString()
            urlInput = uri.toString()
            readerViewModel.saveVideoStreamUrl(chapterId, uri.toString())
        }
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(currentChapter?.id) {
        currentChapter?.let { ep ->
            media?.let { m ->
                readerViewModel.recordProgress(m, ep, 0L, ep.title)
            }
        }
    }

    LaunchedEffect(activeStreamUrl) {
        if (activeStreamUrl.isNotBlank()) {
            exoPlayer.setMediaItem(MediaItem.fromUri(activeStreamUrl))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.setPlaybackSpeed(playbackSpeed)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(media?.title ?: "Anime Player", maxLines = 1)
                        Text(
                            text = currentChapter?.title ?: "Episode",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("anime_player_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black, MaterialTheme.shapes.medium)
            ) {
                if (activeStreamUrl.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = true
                            }
                        },
                        update = { view ->
                            view.player = exoPlayer
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "No video stream attached to this episode yet.",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Button(
                            onClick = { videoPickerLauncher.launch(arrayOf("video/*")) },
                            modifier = Modifier.testTag("anime_pick_local_video")
                        ) {
                            Icon(Icons.Filled.FileOpen, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Select Local Video File")
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Speed, contentDescription = null)
                listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                    FilterChip(
                        selected = playbackSpeed == spd,
                        onClick = { playbackSpeed = spd },
                        label = { Text("${spd}x") }
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text("Bind Video Source (HTTPS MP4/HLS or Local SAF File)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        singleLine = true,
                        label = { Text("Stream URL or content:// URI") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("anime_stream_url_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val clean = urlInput.trim()
                                if (clean.startsWith("https://") || clean.startsWith("content://")) {
                                    activeStreamUrl = clean
                                    readerViewModel.saveVideoStreamUrl(chapterId, clean)
                                }
                            },
                            modifier = Modifier.testTag("anime_play_url_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Play Stream")
                        }
                        OutlinedButton(onClick = { videoPickerLauncher.launch(arrayOf("video/*")) }) {
                            Icon(Icons.Filled.FileOpen, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Pick Video")
                        }
                    }
                }
            }
        }
    }
}
