package com.akari.reader.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.akari.reader.core.media.SubtitleCue
import com.akari.reader.core.media.SubtitleParser
import com.akari.reader.domain.ResolvedStream
import com.akari.reader.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.delay

private data class MediaTrackOption(
    val group: Tracks.Group,
    val trackIndex: Int,
    val label: String,
    val selected: Boolean
)

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@OptIn(UnstableApi::class)
@Composable
fun AnimePlayerScreen(
    mediaId: String,
    chapterId: String,
    readerViewModel: ReaderViewModel,
    onBack: () -> Unit,
    onNavigateEpisode: (String) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }

    val media by readerViewModel.selectedMedia.collectAsStateWithLifecycle()
    val chapters by readerViewModel.chapters.collectAsStateWithLifecycle()
    val currentIndex = chapters.indexOfFirst { it.id == chapterId }
    val currentChapter = chapters.getOrNull(currentIndex)

    var activeStreamUrl by remember(chapterId, currentChapter?.videoStreamUrl) {
        mutableStateOf(currentChapter?.videoStreamUrl.orEmpty())
    }
    var urlInput by remember(chapterId, currentChapter?.videoStreamUrl) {
        mutableStateOf(currentChapter?.videoStreamUrl.orEmpty())
    }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var isFullscreen by remember { mutableStateOf(false) }
    var playerError by remember { mutableStateOf<String?>(null) }

    var audioTracks by remember { mutableStateOf<List<MediaTrackOption>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<MediaTrackOption>>(emptyList()) }
    var externalCues by remember { mutableStateOf<List<SubtitleCue>>(emptyList()) }
    var externalSubtitleName by remember { mutableStateOf<String?>(null) }
    var subtitleOffsetMs by remember { mutableLongStateOf(0L) }
    var activeSubtitleText by remember { mutableStateOf("") }

    var showAudioSheet by remember { mutableStateOf(false) }
    var showSubtitleSheet by remember { mutableStateOf(false) }
    var showEpisodesSheet by remember { mutableStateOf(false) }
    var restoredChapterId by remember { mutableStateOf<String?>(null) }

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
            playerError = null
            readerViewModel.saveVideoStreamUrl(chapterId, uri.toString())
        }
    }

    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val raw = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.getOrDefault("")
            val cues = SubtitleParser.parse(raw)
            externalCues = cues
            externalSubtitleName = uri.lastPathSegment ?: "External Subtitles (${cues.size} cues)"
        }
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onTracksChanged(tracks: Tracks) {
                val audios = mutableListOf<MediaTrackOption>()
                val subs = mutableListOf<MediaTrackOption>()
                for (group in tracks.groups) {
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        val lang = format.language?.uppercase() ?: "UND"
                        val name = format.label ?: format.sampleMimeType ?: "Track ${i + 1}"
                        val label = "$name ($lang)"
                        val selected = group.isTrackSelected(i)
                        when (group.type) {
                            C.TRACK_TYPE_AUDIO -> audios.add(MediaTrackOption(group, i, label, selected))
                            C.TRACK_TYPE_TEXT -> subs.add(MediaTrackOption(group, i, label, selected))
                        }
                    }
                }
                audioTracks = audios
                subtitleTracks = subs
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    playerError = null
                    val ch = currentChapter
                    if (ch != null && restoredChapterId != ch.id && ch.lastPosition > 1000L) {
                        exoPlayer.seekTo(ch.lastPosition)
                        restoredChapterId = ch.id
                    } else if (ch != null) {
                        restoredChapterId = ch.id
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                playerError = error.localizedMessage ?: "Video playback failed (${error.errorCodeName})."
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer, currentChapter?.id) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                    if (pos > 0L) {
                        readerViewModel.saveChapterPosition(chapterId, pos)
                    }
                    exoPlayer.pause()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(isFullscreen, activity) {
        if (activity != null) {
            val window = activity.window
            val controller = WindowCompat.getInsetsController(window, view)
            if (isFullscreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            if (activity != null && isFullscreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(activity.window, view).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            if (pos > 0L) {
                readerViewModel.saveChapterPosition(chapterId, pos)
            }
            exoPlayer.release()
        }
    }

    BackHandler(enabled = isFullscreen) {
        isFullscreen = false
    }

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(currentChapter?.id) {
        restoredChapterId = null
        currentChapter?.let { ep ->
            media?.let { m ->
                readerViewModel.recordProgress(m, ep, ep.lastPosition, ep.title)
            }
        }
    }

    LaunchedEffect(activeStreamUrl, chapterId) {
        if (activeStreamUrl.isNotBlank()) {
            playerError = null
            exoPlayer.setMediaItem(MediaItem.fromUri(activeStreamUrl))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.setPlaybackSpeed(playbackSpeed)
    }

    LaunchedEffect(exoPlayer, externalCues, subtitleOffsetMs, chapterId) {
        var tick = 0
        while (true) {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            if (externalCues.isNotEmpty()) {
                activeSubtitleText = SubtitleParser.findActiveCueText(externalCues, pos, subtitleOffsetMs)
            } else if (activeSubtitleText.isNotEmpty()) {
                activeSubtitleText = ""
            }
            tick++
            if (tick % 20 == 0 && exoPlayer.isPlaying && pos > 0L) {
                readerViewModel.saveChapterPosition(chapterId, pos)
            }
            delay(250)
        }
    }

    Scaffold(
        topBar = {
            if (!isFullscreen) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = media?.title ?: "Anime Player",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentChapter?.title ?: "Episode",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("anime_player_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showEpisodesSheet = true }) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Episodes")
                        }
                    }
                )
            }
        }
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .then(if (isFullscreen) Modifier else Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp))
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isFullscreen) Modifier.fillMaxSize() else Modifier.aspectRatio(16f / 9f))
                    .background(Color.Black, if (isFullscreen) RoundedCornerShape(0.dp) else MaterialTheme.shapes.medium)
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

                    if (activeSubtitleText.isNotBlank()) {
                        Text(
                            text = activeSubtitleText,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 24.dp, vertical = 48.dp)
                                .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = { isFullscreen = !isFullscreen },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .testTag("anime_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = if (isFullscreen) "Exit Fullscreen" else "Fullscreen",
                            tint = Color.White
                        )
                    }

                    if (playerError != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    text = playerError.orEmpty(),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Button(
                                    onClick = {
                                        playerError = null
                                        exoPlayer.prepare()
                                        exoPlayer.playWhenReady = true
                                    }
                                ) {
                                    Text("Retry Stream")
                                }
                            }
                        }
                    }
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

            if (!isFullscreen) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                            },
                            modifier = Modifier.testTag("anime_replay_10s")
                        ) {
                            Icon(Icons.Filled.Replay10, contentDescription = "Back 10s", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("-10s")
                        }
                        OutlinedButton(
                            onClick = {
                                exoPlayer.seekTo(exoPlayer.currentPosition + 10_000L)
                            },
                            modifier = Modifier.testTag("anime_forward_10s")
                        ) {
                            Icon(Icons.Filled.Forward10, contentDescription = "Forward 10s", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("+10s")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { showAudioSheet = true },
                            modifier = Modifier.testTag("anime_audio_track_button")
                        ) {
                            Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Audio")
                        }
                        OutlinedButton(
                            onClick = { showSubtitleSheet = true },
                            modifier = Modifier.testTag("anime_subtitle_button")
                        ) {
                            Icon(Icons.Filled.ClosedCaption, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Subs")
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        enabled = currentIndex > 0,
                        onClick = { chapters.getOrNull(currentIndex - 1)?.let { onNavigateEpisode(it.id) } }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                        Text("Prev Ep")
                    }
                    Text(
                        text = "Episode ${currentIndex + 1} / ${chapters.size.coerceAtLeast(1)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedButton(
                        enabled = currentIndex in 0 until chapters.lastIndex,
                        onClick = { chapters.getOrNull(currentIndex + 1)?.let { onNavigateEpisode(it.id) } }
                    ) {
                        Text("Next Ep")
                        Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item { Icon(Icons.Filled.Speed, contentDescription = "Playback speed") }
                    items(listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)) { spd ->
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
                        Text("Video Source (HTTPS MP4/HLS/DASH or Local SAF File)", style = MaterialTheme.typography.titleMedium)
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
                                    when (val resolved = readerViewModel.resolveAnimeStream(urlInput)) {
                                        is ResolvedStream.Ready -> {
                                            activeStreamUrl = resolved.uriString
                                            playerError = null
                                            readerViewModel.saveVideoStreamUrl(chapterId, resolved.uriString)
                                        }
                                        is ResolvedStream.Invalid -> {
                                            playerError = resolved.reason
                                        }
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

    if (showAudioSheet) {
        ModalBottomSheet(onDismissRequest = { showAudioSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("Audio Tracks (${audioTracks.size})", style = MaterialTheme.typography.titleLarge)
                if (audioTracks.isEmpty()) {
                    Text(
                        text = "No selectable multi-audio tracks exposed by the current stream.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    audioTracks.forEach { track ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (track.selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setOverrideForType(TrackSelectionOverride(track.group.mediaTrackGroup, track.trackIndex))
                                        .build()
                                    showAudioSheet = false
                                }
                        ) {
                            Text(
                                text = if (track.selected) "✓ ${track.label}" else track.label,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showSubtitleSheet) {
        ModalBottomSheet(onDismissRequest = { showSubtitleSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("Subtitles & Sync", style = MaterialTheme.typography.titleLarge)

                Button(
                    onClick = {
                        subtitlePickerLauncher.launch(arrayOf("text/*", "application/x-subrip", "application/octet-stream"))
                    },
                    modifier = Modifier.testTag("anime_load_external_subtitle")
                ) {
                    Icon(Icons.Filled.FileOpen, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Load External .srt / .vtt / .ass")
                }

                if (externalSubtitleName != null) {
                    Text(
                        text = "Loaded: $externalSubtitleName (${externalCues.size} cues)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Subtitle Sync Offset: ${subtitleOffsetMs}ms")
                    Slider(
                        value = subtitleOffsetMs.toFloat(),
                        onValueChange = { subtitleOffsetMs = (it / 250f).toLong() * 250L },
                        valueRange = -5000f..5000f
                    )
                    OutlinedButton(
                        onClick = {
                            externalCues = emptyList()
                            externalSubtitleName = null
                            activeSubtitleText = ""
                            subtitleOffsetMs = 0L
                        }
                    ) {
                        Text("Clear External Subtitles")
                    }
                }

                Text("Embedded Subtitle Tracks (${subtitleTracks.size})", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                            .build()
                        showSubtitleSheet = false
                    }
                ) {
                    Text("Disable Embedded Subtitles")
                }
                subtitleTracks.forEach { track ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (track.selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                    .setOverrideForType(TrackSelectionOverride(track.group.mediaTrackGroup, track.trackIndex))
                                    .build()
                                showSubtitleSheet = false
                            }
                    ) {
                        Text(
                            text = if (track.selected) "✓ ${track.label}" else track.label,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showEpisodesSheet) {
        ModalBottomSheet(onDismissRequest = { showEpisodesSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text("Episodes (${chapters.size})", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(chapters, key = { it.id }) { ep ->
                        val isCurrent = ep.id == chapterId
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showEpisodesSheet = false
                                    if (!isCurrent) onNavigateEpisode(ep.id)
                                }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Text(ep.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                                if (isCurrent) {
                                    Text("Playing", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
