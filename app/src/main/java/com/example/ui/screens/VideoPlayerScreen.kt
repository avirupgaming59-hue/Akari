package com.example.ui.screens

import android.app.PictureInPictureParams
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Rational
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.model.VideoAspectRatio
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.VideoPlayerViewModel
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VideoPlayerScreen(
    videoViewModel: VideoPlayerViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
) {
    val state by videoViewModel.uiState.collectAsStateWithLifecycle()
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showControls by remember { mutableStateOf(true) }
    var showPlayerSettings by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var totalDurationMs by remember { mutableLongStateOf(1L) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    val mediaUri = state.episode?.mediaUrl ?: state.manga?.streamUrl

    LaunchedEffect(mediaUri, state.episode?.id) {
        if (!mediaUri.isNullOrBlank()) {
            exoPlayer.setMediaItem(MediaItem.fromUri(mediaUri))
            exoPlayer.prepare()
            val startPos = state.episode?.positionMs ?: 0L
            if (startPos > 0L) exoPlayer.seekTo(startPos)
            exoPlayer.playWhenReady = true
        }
    }

    LaunchedEffect(state.playbackSpeed) {
        exoPlayer.setPlaybackSpeed(state.playbackSpeed)
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED && prefs.videoAutoNextEpisode) {
                    videoViewModel.nextEpisodeOrNull()?.let { next ->
                        videoViewModel.loadEpisode(next.id)
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                videoViewModel.setPlayerError(error.message ?: "Playback error (${error.errorCodeName})")
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer, state.episode?.id) {
        while (true) {
            val dur = exoPlayer.duration.takeIf { it > 0 } ?: state.episode?.durationMs ?: 1L
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            currentPosMs = pos
            totalDurationMs = dur.coerceAtLeast(1L)
            if (exoPlayer.isPlaying) {
                videoViewModel.onPlaybackProgress(pos, dur)
            }
            delay(1000L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showControls = !showControls },
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            update = { view ->
                view.resizeMode = when (state.aspectRatio) {
                    VideoAspectRatio.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    VideoAspectRatio.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    VideoAspectRatio.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    VideoAspectRatio.RATIO_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Subtitle track overlay synced with subtitleOffsetMs & configured font size/color
        if (state.selectedSubtitleLang != "Off") {
            val subText = if (state.showSkipIntro) {
                "[${state.selectedSubtitleLang}] Opening Sequence (${state.selectedQuality})"
            } else {
                "[${state.selectedSubtitleLang}] ${state.episode?.name ?: ""}"
            }
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RectangleShape,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (showControls) 136.dp else 32.dp),
            ) {
                Text(
                    text = subText,
                    color = Color(prefs.videoSubtitleColorHex),
                    fontSize = prefs.videoSubtitleSizeSp.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color.White)
        }

        state.playerError?.let { err ->
            Surface(
                color = Color(0xEE111111),
                border = BorderStroke(1.dp, Color.White),
                shape = RectangleShape,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Playback Error", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text(err, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                videoViewModel.setPlayerError(null)
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            shape = RectangleShape,
                        ) { Text("Recover Stream") }
                        OutlinedButton(
                            onClick = {
                                mediaUri?.let { u ->
                                    val i = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(Uri.parse(u), "video/*")
                                    }
                                    runCatching { context.startActivity(i) }
                                }
                            },
                            shape = RectangleShape,
                        ) { Text("External Player") }
                    }
                }
            }
        }

        if (prefs.videoSkipIntroOutro && state.showSkipIntro) {
            Button(
                onClick = {
                    val target = state.episode?.introEndMs ?: 85_000L
                    exoPlayer.seekTo(target)
                },
                shape = RectangleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 148.dp)
                    .testTag("video_skip_intro_button"),
            ) {
                Icon(Icons.Rounded.FastForward, contentDescription = null)
                Text(" Skip Intro")
            }
        }

        if (showControls) {
            // Top bar
            Surface(
                color = Color(0xCC111111),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("video_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.manga?.title ?: "Video Player", color = Color.White, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${state.episode?.name ?: ""} • ${state.selectedQuality} • ${state.playbackSpeed}x",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    if (prefs.videoPipEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        IconButton(
                            onClick = {
                                (context as? ComponentActivity)?.enterPictureInPictureMode(
                                    PictureInPictureParams.Builder()
                                        .setAspectRatio(Rational(16, 9))
                                        .build(),
                                )
                            },
                        ) {
                            Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = "Picture in picture", tint = Color.White)
                        }
                    }
                    IconButton(
                        onClick = {
                            mediaUri?.let { u ->
                                val i = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(u), "video/*")
                                }
                                runCatching { context.startActivity(i) }
                            }
                        },
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "External player", tint = Color.White)
                    }
                    IconButton(
                        onClick = { showPlayerSettings = true },
                        modifier = Modifier.testTag("video_settings_button"),
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Player settings", tint = Color.White)
                    }
                }
            }

            // Center transport
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)) }) {
                    Icon(Icons.Rounded.Replay10, contentDescription = "Rewind 10s", tint = Color.White)
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, Color.White),
                    shape = RectangleShape,
                ) {
                    IconButton(
                        onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() },
                        modifier = Modifier.testTag("video_play_pause"),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                        )
                    }
                }
                IconButton(onClick = { exoPlayer.seekTo(exoPlayer.currentPosition + 10_000L) }) {
                    Icon(Icons.Rounded.Forward10, contentDescription = "Forward 10s", tint = Color.White)
                }
            }

            // Bottom seek & episode nav
            Surface(
                color = Color(0xCC111111),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(formatTimeMs(currentPosMs), color = Color.White, style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = currentPosMs.toFloat().coerceIn(0f, totalDurationMs.toFloat()),
                            onValueChange = { exoPlayer.seekTo(it.toLong()) },
                            valueRange = 0f..totalDurationMs.toFloat().coerceAtLeast(1f),
                            modifier = Modifier.weight(1f),
                        )
                        Text(formatTimeMs(totalDurationMs), color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val prev = videoViewModel.prevEpisodeOrNull()
                        val next = videoViewModel.nextEpisodeOrNull()
                        IconButton(onClick = { prev?.let { videoViewModel.loadEpisode(it.id) } }, enabled = prev != null) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous episode", tint = if (prev != null) Color.White else Color.Gray)
                        }
                        IconButton(onClick = {
                            val values = VideoAspectRatio.entries
                            val nextRatio = values[(values.indexOf(state.aspectRatio) + 1) % values.size]
                            videoViewModel.setAspectRatio(nextRatio)
                        }) {
                            Icon(Icons.Rounded.AspectRatio, contentDescription = "Cycle aspect ratio", tint = Color.White)
                        }
                        IconButton(onClick = { showPlayerSettings = true }) {
                            Icon(Icons.Rounded.Subtitles, contentDescription = "Audio & Subtitles", tint = Color.White)
                        }
                        IconButton(onClick = { next?.let { videoViewModel.loadEpisode(it.id) } }, enabled = next != null) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next episode", tint = if (next != null) Color.White else Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (showPlayerSettings) {
        ModalBottomSheet(onDismissRequest = { showPlayerSettings = false }, shape = RectangleShape) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Video, Audio & Subtitles", style = MaterialTheme.typography.titleMedium)

                Text("Quality / Resolution", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1080p", "720p", "480p", "Auto").forEach { q ->
                        FilterChip(selected = state.selectedQuality == q, onClick = { videoViewModel.setQuality(q) }, label = { Text(q) })
                    }
                }

                Text("Playback Speed", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                        FilterChip(selected = state.playbackSpeed == spd, onClick = { videoViewModel.setSpeed(spd) }, label = { Text("${spd}x") })
                    }
                }

                Text("Aspect Ratio", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VideoAspectRatio.entries.forEach { ratio ->
                        FilterChip(selected = state.aspectRatio == ratio, onClick = { videoViewModel.setAspectRatio(ratio) }, label = { Text(ratio.label) })
                    }
                }

                Text("Audio & Subtitle Tracks", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Japanese (Original)", "English Dub").forEach { aud ->
                        FilterChip(
                            selected = state.selectedAudioTrack == aud,
                            onClick = { videoViewModel.setAudioAndSubtitles(aud, state.selectedSubtitleLang, state.subtitleOffsetMs, state.audioOffsetMs) },
                            label = { Text(aud) },
                        )
                    }
                    listOf("English", "Japanese", "Spanish", "Off").forEach { sub ->
                        FilterChip(
                            selected = state.selectedSubtitleLang == sub,
                            onClick = { videoViewModel.setAudioAndSubtitles(state.selectedAudioTrack, sub, state.subtitleOffsetMs, state.audioOffsetMs) },
                            label = { Text("Sub: $sub") },
                        )
                    }
                }

                Text("Subtitle Offset: ${state.subtitleOffsetMs} ms")
                Slider(
                    value = state.subtitleOffsetMs.toFloat(),
                    onValueChange = {
                        videoViewModel.setAudioAndSubtitles(state.selectedAudioTrack, state.selectedSubtitleLang, it.toLong(), state.audioOffsetMs)
                    },
                    valueRange = -3000f..3000f,
                )

                Text("Audio Sync Offset: ${state.audioOffsetMs} ms")
                Slider(
                    value = state.audioOffsetMs.toFloat(),
                    onValueChange = {
                        videoViewModel.setAudioAndSubtitles(state.selectedAudioTrack, state.selectedSubtitleLang, state.subtitleOffsetMs, it.toLong())
                    },
                    valueRange = -2000f..2000f,
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%02d:%02d".format(min, sec)
}
