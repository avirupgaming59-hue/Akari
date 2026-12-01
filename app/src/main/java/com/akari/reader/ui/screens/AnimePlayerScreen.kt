package com.akari.reader.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.akari.reader.core.media.SubtitleCue
import com.akari.reader.core.media.SubtitleParser
import com.akari.reader.core.model.StreamCandidate
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.domain.ResolvedStream
import com.akari.reader.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.json.JSONObject
import kotlin.math.abs

private data class MediaTrackOption(
    val group: Tracks.Group,
    val trackIndex: Int,
    val label: String,
    val selected: Boolean,
)

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@OptIn(UnstableApi::class)
@Composable
fun AnimePlayerScreen(
    mediaId: String,
    chapterId: String,
    readerViewModel: ReaderViewModel,
    isInPictureInPictureMode: Boolean = false,
    onRequestPiP: () -> Boolean = { false },
    onOpenGoogleDrive: () -> Unit = {},
    onBack: () -> Unit,
    onNavigateEpisode: (String) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }
    val audioManager = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    val media by readerViewModel.selectedMedia.collectAsStateWithLifecycle()
    val chapters by readerViewModel.chapters.collectAsStateWithLifecycle()
    val animePrefs by readerViewModel.animePreferences.collectAsStateWithLifecycle()

    val currentIndex = chapters.indexOfFirst { it.id == chapterId }
    val currentChapter = chapters.getOrNull(currentIndex)
    val streamCandidates = remember(currentChapter?.streamCandidatesJson, currentChapter?.videoStreamUrl) {
        val decoded = EcosystemBridgeClient.decodeStreamCandidates(currentChapter?.streamCandidatesJson.orEmpty())
        val baseUrl = currentChapter?.videoStreamUrl.orEmpty()
        if (decoded.isNotEmpty()) {
            decoded
        } else if (baseUrl.isNotBlank()) {
            listOf(StreamCandidate(baseUrl, "Primary Stream", "Auto"))
        } else {
            emptyList()
        }
    }

    var activeCandidate by remember(chapterId, streamCandidates) {
        mutableStateOf(
            streamCandidates.firstOrNull()
                ?: currentChapter?.videoStreamUrl?.takeIf { it.isNotBlank() }?.let { StreamCandidate(it, "Primary", "Auto") },
        )
    }
    var urlInput by remember(chapterId, currentChapter?.videoStreamUrl) {
        mutableStateOf(currentChapter?.videoStreamUrl.orEmpty())
    }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isScreenLocked by remember { mutableStateOf(false) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var gestureFeedback by remember { mutableStateOf<String?>(null) }
    var nextEpisodeCountdown by remember { mutableIntStateOf(-1) }

    var audioTracks by remember { mutableStateOf<List<MediaTrackOption>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<MediaTrackOption>>(emptyList()) }
    var externalCues by remember { mutableStateOf<List<SubtitleCue>>(emptyList()) }
    var externalSubtitleUri by remember { mutableStateOf<Uri?>(null) }
    var externalSubtitleName by remember { mutableStateOf<String?>(null) }
    var subtitleOffsetMs by remember { mutableLongStateOf(0L) }
    var activeSubtitleText by remember { mutableStateOf("") }

    var showAudioSheet by remember { mutableStateOf(false) }
    var showSubtitleSheet by remember { mutableStateOf(false) }
    var showEpisodesSheet by remember { mutableStateOf(false) }
    var showServersSheet by remember { mutableStateOf(false) }
    var restoredChapterId by remember { mutableStateOf<String?>(null) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
            }
            val candidate = StreamCandidate(uri.toString(), "Local Video", "Local")
            activeCandidate = candidate
            urlInput = uri.toString()
            playerError = null
            readerViewModel.saveVideoStreamUrl(chapterId, uri.toString(), "Local File")
        }
    }

    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            externalSubtitleUri = uri
            scope.launch {
                readerViewModel.parseSubtitleUri(uri, animePrefs.subtitleCharset)
                    .onSuccess { cues ->
                        externalCues = cues
                        externalSubtitleName = uri.lastPathSegment ?: "External Subtitles (${cues.size} cues)"
                    }
                    .onFailure { err ->
                        playerError = err.localizedMessage ?: "Failed to parse subtitle file."
                    }
            }
        }
    }

    val sharedOkHttp = remember { OkHttpClient() }
    val exoPlayer = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(animePrefs.keepScreenAwake, activity) {
        val window = activity?.window
        if (animePrefs.keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(exoPlayer, animePrefs.autoPlayNextEpisode, currentIndex, chapters.size) {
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
                } else if (playbackState == Player.STATE_ENDED) {
                    if (animePrefs.autoPlayNextEpisode && currentIndex in 0 until chapters.lastIndex) {
                        nextEpisodeCountdown = 5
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

    LaunchedEffect(nextEpisodeCountdown) {
        if (nextEpisodeCountdown > 0) {
            delay(1000L)
            nextEpisodeCountdown -= 1
        } else if (nextEpisodeCountdown == 0) {
            nextEpisodeCountdown = -1
            chapters.getOrNull(currentIndex + 1)?.let { nextEp ->
                onNavigateEpisode(nextEp.id)
            }
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer, currentChapter?.id) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                    if (pos > 0L) {
                        readerViewModel.saveChapterPosition(chapterId, pos)
                    }
                    if (!isInPictureInPictureMode && activity?.isInPictureInPictureMode != true) {
                        exoPlayer.pause()
                    }
                }
                Lifecycle.Event.ON_STOP -> {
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

    DisposableEffect(isFullscreen, activity, isInPictureInPictureMode) {
        if (activity != null && !isInPictureInPictureMode) {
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
            if (activity != null && isFullscreen && !isInPictureInPictureMode) {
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

    BackHandler(enabled = isFullscreen || isScreenLocked) {
        if (isScreenLocked) {
            isScreenLocked = false
        } else {
            isFullscreen = false
        }
    }

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(currentChapter?.id) {
        restoredChapterId = null
        nextEpisodeCountdown = -1
        currentChapter?.let { ep ->
            media?.let { m ->
                readerViewModel.recordProgress(m, ep, ep.lastPosition, ep.title)
            }
        }
    }

    LaunchedEffect(activeCandidate, chapterId) {
        val cand = activeCandidate ?: return@LaunchedEffect
        val rawUrl = cand.url
        if (rawUrl.isBlank()) return@LaunchedEffect

        playerError = null
        val customHeaders = parseHeaderMap(cand.headersJson).toMutableMap()
        val finalUri: String = if (rawUrl.startsWith("drive://")) {
            val fileId = rawUrl.removePrefix("drive://")
            val driveStream = readerViewModel.buildDriveStreamForFileId(fileId).getOrElse { err ->
                playerError = err.localizedMessage ?: "Google Drive authorization expired."
                return@LaunchedEffect
            }
            customHeaders.putAll(driveStream.headers)
            driveStream.streamUrl
        } else if (rawUrl.contains("googleapis.com/drive/v3/files/")) {
            val fileId = rawUrl.substringAfter("/files/").substringBefore("?").substringBefore("/")
            val driveStream = readerViewModel.buildDriveStreamForFileId(fileId).getOrNull()
            if (driveStream != null) {
                customHeaders.putAll(driveStream.headers)
                driveStream.streamUrl
            } else {
                rawUrl
            }
        } else {
            rawUrl
        }

        val httpFactory = OkHttpDataSource.Factory(sharedOkHttp)
            .setUserAgent("AKARI-Android/1.0")
            .apply {
                if (customHeaders.isNotEmpty()) {
                    setDefaultRequestProperties(customHeaders)
                }
            }
        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
        val mediaSource = DefaultMediaSourceFactory(dataSourceFactory)
            .createMediaSource(MediaItem.fromUri(finalUri))

        exoPlayer.setMediaSource(mediaSource)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.setPlaybackSpeed(playbackSpeed)
    }

    LaunchedEffect(gestureFeedback) {
        if (gestureFeedback != null) {
            delay(1100L)
            gestureFeedback = null
        }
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

    val effectiveFullscreen = isFullscreen || isInPictureInPictureMode
    val activeStreamUrl = activeCandidate?.url.orEmpty()

    val tokens = com.akari.reader.ui.theme.LocalAkariDesignTokens.current
    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            if (!effectiveFullscreen) {
                com.akari.reader.ui.components.AkariTopBar(
                    title = {
                        Column {
                            Text(
                                text = media?.title ?: "Anime Player",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = currentChapter?.title ?: "Episode",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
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
                    },
                )
            }
        },
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (effectiveFullscreen) {
                        Modifier
                    } else {
                        Modifier
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    },
                ),
        ) {
            var playerBoxSize by remember { mutableStateOf(IntSize.Zero) }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (effectiveFullscreen) Modifier.fillMaxSize() else Modifier.aspectRatio(16f / 9f))
                    .background(Color.Black, if (effectiveFullscreen) RoundedCornerShape(0.dp) else MaterialTheme.shapes.medium)
                    .onSizeChanged { playerBoxSize = it }
                    .then(
                        if (!isScreenLocked && !isInPictureInPictureMode && activeStreamUrl.isNotBlank() && animePrefs.gesturesEnabled) {
                            Modifier
                                .pointerInput(animePrefs.doubleTapSeekSeconds, playerBoxSize) {
                                    detectTapGestures(
                                        onDoubleTap = { tap ->
                                            val width = playerBoxSize.width.coerceAtLeast(1)
                                            val ratio = tap.x / width.toFloat()
                                            val deltaMs = animePrefs.doubleTapSeekSeconds * 1000L
                                            if (ratio < 0.35f) {
                                                exoPlayer.seekTo((exoPlayer.currentPosition - deltaMs).coerceAtLeast(0L))
                                                gestureFeedback = "−${animePrefs.doubleTapSeekSeconds}s"
                                            } else if (ratio > 0.65f) {
                                                exoPlayer.seekTo(exoPlayer.currentPosition + deltaMs)
                                                gestureFeedback = "+${animePrefs.doubleTapSeekSeconds}s"
                                            } else {
                                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                            }
                                        },
                                    )
                                }
                                .pointerInput(animePrefs.gestureSensitivity, playerBoxSize) {
                                    var horizAccum = 0f
                                    var vertAccum = 0f
                                    detectDragGestures(
                                        onDragStart = {
                                            horizAccum = 0f
                                            vertAccum = 0f
                                        },
                                        onDragEnd = {
                                            if (abs(horizAccum) > 36f && abs(horizAccum) > abs(vertAccum)) {
                                                val seekMs = (horizAccum * 120f * animePrefs.gestureSensitivity).toLong()
                                                exoPlayer.seekTo((exoPlayer.currentPosition + seekMs).coerceAtLeast(0L))
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            horizAccum += dragAmount.x
                                            vertAccum += dragAmount.y
                                            if (abs(vertAccum) > abs(horizAccum) && abs(dragAmount.y) > 2f) {
                                                val isLeftHalf = change.position.x < playerBoxSize.width / 2f
                                                val deltaFactor = (-dragAmount.y / 500f) * animePrefs.gestureSensitivity
                                                if (isLeftHalf && activity != null) {
                                                    val attrs = activity.window.attributes
                                                    val cur = if (attrs.screenBrightness < 0f) 0.5f else attrs.screenBrightness
                                                    val next = (cur + deltaFactor).coerceIn(0.05f, 1.0f)
                                                    attrs.screenBrightness = next
                                                    activity.window.attributes = attrs
                                                    gestureFeedback = "Brightness ${(next * 100).toInt()}%"
                                                } else if (!isLeftHalf) {
                                                    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                                    val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                                    val step = if (dragAmount.y < 0) 1 else -1
                                                    if (abs(vertAccum) > 28f) {
                                                        val targetVol = (curVol + step).coerceIn(0, maxVol)
                                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                                        vertAccum = 0f
                                                        gestureFeedback = "Volume ${(targetVol * 100) / maxVol}%"
                                                    }
                                                }
                                            } else if (abs(horizAccum) > 36f) {
                                                val previewSec = ((horizAccum * 120f * animePrefs.gestureSensitivity) / 1000f).toInt()
                                                val sign = if (previewSec >= 0) "+" else ""
                                                gestureFeedback = "Seek $sign${previewSec}s"
                                            }
                                        },
                                    )
                                }
                        } else {
                            Modifier
                        },
                    ),
            ) {
                if (activeStreamUrl.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = !isScreenLocked && !isInPictureInPictureMode
                            }
                        },
                        update = { pv ->
                            pv.player = exoPlayer
                            pv.useController = !isScreenLocked && !isInPictureInPictureMode
                        },
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (activeSubtitleText.isNotBlank()) {
                        Text(
                            text = activeSubtitleText,
                            color = Color(animePrefs.subtitleTextArgb.toInt()),
                            textAlign = TextAlign.Center,
                            fontSize = animePrefs.subtitleFontSizeSp.sp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 24.dp, vertical = animePrefs.subtitleBottomPaddingDp.dp)
                                .background(
                                    Color.Black.copy(alpha = animePrefs.subtitleBgOpacity.coerceIn(0f, 0.95f)),
                                    com.akari.reader.ui.theme.AkariDesignContract.SquareContainerShape,
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    if (gestureFeedback != null && !isInPictureInPictureMode) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.78f),
                            shape = com.akari.reader.ui.theme.AkariDesignContract.SquareContainerShape,
                            border = androidx.compose.foundation.BorderStroke(1.dp, tokens.colors.borderColor),
                            modifier = Modifier.align(Alignment.Center),
                        ) {
                            Text(
                                text = gestureFeedback.orEmpty(),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                    }

                    if (nextEpisodeCountdown >= 0 && !isInPictureInPictureMode) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text("Next episode in ${nextEpisodeCountdown}s")
                                TextButton(onClick = { nextEpisodeCountdown = -1 }) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = {
                                        nextEpisodeCountdown = -1
                                        chapters.getOrNull(currentIndex + 1)?.let { onNavigateEpisode(it.id) }
                                    },
                                ) {
                                    Text("Play Now")
                                }
                            }
                        }
                    }

                    if (!isInPictureInPictureMode) {
                        if (isScreenLocked) {
                            OutlinedButton(
                                onClick = { isScreenLocked = false },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(16.dp)
                                    .testTag("anime_unlock_button"),
                            ) {
                                Icon(Icons.Filled.LockOpen, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Unlock Screen", color = Color.White)
                            }
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val jump = animePrefs.skipIntroSeconds * 1000L
                                        exoPlayer.seekTo(exoPlayer.currentPosition + jump)
                                        gestureFeedback = "+${animePrefs.skipIntroSeconds}s"
                                    },
                                    modifier = Modifier.testTag("anime_skip_intro_button"),
                                ) {
                                    Icon(Icons.Filled.FastForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("Skip +${animePrefs.skipIntroSeconds}s", color = Color.White)
                                }
                                if (animePrefs.pipEnabled) {
                                    IconButton(
                                        onClick = { onRequestPiP() },
                                        modifier = Modifier
                                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                            .testTag("anime_pip_button"),
                                    ) {
                                        Icon(Icons.Filled.PictureInPictureAlt, contentDescription = "Picture in Picture", tint = Color.White)
                                    }
                                }
                                IconButton(
                                    onClick = { isScreenLocked = true },
                                    modifier = Modifier
                                        .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                        .testTag("anime_lock_button"),
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Lock Screen Controls", tint = Color.White)
                                }
                                IconButton(
                                    onClick = { isFullscreen = !isFullscreen },
                                    modifier = Modifier
                                        .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                        .testTag("anime_fullscreen_button"),
                                ) {
                                    Icon(
                                        imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                        contentDescription = if (isFullscreen) "Exit Fullscreen" else "Fullscreen",
                                        tint = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    if (playerError != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(14.dp),
                            ) {
                                Text(
                                    text = playerError.orEmpty(),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Button(
                                    onClick = {
                                        playerError = null
                                        exoPlayer.prepare()
                                        exoPlayer.playWhenReady = true
                                    },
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
                        modifier = Modifier.padding(16.dp),
                    ) {
                        val isAniList = media?.sourceId?.contains("anilist", ignoreCase = true) == true
                        Text(
                            text = if (isAniList) {
                                "AniList provides metadata & episode tracking—attach a local video, Google Drive stream, or HTTPS stream URL below."
                            } else {
                                "No video stream attached to this episode yet."
                            },
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { videoPickerLauncher.launch(arrayOf("video/*")) },
                                modifier = Modifier.testTag("anime_pick_local_video"),
                            ) {
                                Icon(Icons.Filled.FileOpen, contentDescription = null)
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Local Video")
                            }
                            OutlinedButton(onClick = onOpenGoogleDrive) {
                                Icon(Icons.Filled.CloudQueue, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Drive", color = Color.White)
                            }
                        }
                    }
                }
            }

            if (!effectiveFullscreen) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)) },
                            modifier = Modifier.testTag("anime_replay_10s"),
                        ) {
                            Icon(Icons.Filled.Replay10, contentDescription = "Back 10s", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("-10s")
                        }
                        OutlinedButton(
                            onClick = { exoPlayer.seekTo(exoPlayer.currentPosition + 10_000L) },
                            modifier = Modifier.testTag("anime_forward_10s"),
                        ) {
                            Icon(Icons.Filled.Forward10, contentDescription = "Forward 10s", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("+10s")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { showServersSheet = true },
                            modifier = Modifier.testTag("anime_servers_button"),
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Streams (${streamCandidates.size})")
                        }
                        OutlinedButton(
                            onClick = { showAudioSheet = true },
                            modifier = Modifier.testTag("anime_audio_track_button"),
                        ) {
                            Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Audio")
                        }
                        OutlinedButton(
                            onClick = { showSubtitleSheet = true },
                            modifier = Modifier.testTag("anime_subtitle_button"),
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
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        enabled = currentIndex > 0,
                        onClick = { chapters.getOrNull(currentIndex - 1)?.let { onNavigateEpisode(it.id) } },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                        Text("Prev Ep")
                    }
                    Text(
                        text = "Episode ${currentIndex + 1} / ${chapters.size.coerceAtLeast(1)}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedButton(
                        enabled = currentIndex in 0 until chapters.lastIndex,
                        onClick = { chapters.getOrNull(currentIndex + 1)?.let { onNavigateEpisode(it.id) } },
                    ) {
                        Text("Next Ep")
                        Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item { Icon(Icons.Filled.Speed, contentDescription = "Playback speed") }
                    items(listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)) { spd ->
                        FilterChip(
                            selected = playbackSpeed == spd,
                            onClick = { playbackSpeed = spd },
                            label = { Text("${spd}x") },
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text("Stream Source (HTTPS MP4/HLS/DASH, Drive, or SAF)", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            singleLine = true,
                            label = { Text("Stream URL or content:// URI") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("anime_stream_url_input"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    when (val resolved = readerViewModel.resolveAnimeStream(urlInput)) {
                                        is ResolvedStream.Ready -> {
                                            activeCandidate = StreamCandidate(resolved.uriString, "Custom URL", "Auto")
                                            playerError = null
                                            readerViewModel.saveVideoStreamUrl(chapterId, resolved.uriString, "Attached URL")
                                        }
                                        is ResolvedStream.Invalid -> {
                                            playerError = resolved.reason
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("anime_play_url_button"),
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

    if (showServersSheet) {
        ModalBottomSheet(onDismissRequest = { showServersSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text("Stream Sources & Player Options", style = MaterialTheme.typography.titleLarge)
                if (streamCandidates.isEmpty()) {
                    Text(
                        text = "No extra server/quality streams attached to this episode yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    streamCandidates.forEach { cand ->
                        val isSelected = activeCandidate?.url == cand.url
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeCandidate = cand
                                    urlInput = cand.url
                                    showServersSheet = false
                                },
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cand.label, style = MaterialTheme.typography.titleMedium)
                                    Text(cand.url, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(cand.quality, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Auto-Play Next Episode")
                    Switch(
                        checked = animePrefs.autoPlayNextEpisode,
                        onCheckedChange = { v -> readerViewModel.updateAnimePreferences { it.copy(autoPlayNextEpisode = v) } },
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Touch Gestures (Brightness/Volume/Seek)")
                    Switch(
                        checked = animePrefs.gesturesEnabled,
                        onCheckedChange = { v -> readerViewModel.updateAnimePreferences { it.copy(gesturesEnabled = v) } },
                    )
                }
                Text("Skip Intro Jump: +${animePrefs.skipIntroSeconds}s")
                Slider(
                    value = animePrefs.skipIntroSeconds.toFloat(),
                    onValueChange = { s -> readerViewModel.updateAnimePreferences { it.copy(skipIntroSeconds = s.toInt()) } },
                    valueRange = 15f..150f,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAudioSheet) {
        ModalBottomSheet(onDismissRequest = { showAudioSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text("Audio Tracks (${audioTracks.size})", style = MaterialTheme.typography.titleLarge)
                if (audioTracks.isEmpty()) {
                    Text(
                        text = "Current container exposes only one default audio track.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    audioTracks.forEach { track ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (track.selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setOverrideForType(TrackSelectionOverride(track.group.mediaTrackGroup, track.trackIndex))
                                        .build()
                                    showAudioSheet = false
                                },
                        ) {
                            Text(
                                text = if (track.selected) "✓ ${track.label}" else track.label,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(14.dp),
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text("Subtitles, Encoding & Style", style = MaterialTheme.typography.titleLarge)

                Button(
                    onClick = {
                        subtitlePickerLauncher.launch(arrayOf("text/*", "application/x-subrip", "application/octet-stream"))
                    },
                    modifier = Modifier.testTag("anime_load_external_subtitle"),
                ) {
                    Icon(Icons.Filled.FileOpen, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Load External .srt / .vtt / .ass")
                }

                Text("Subtitle Charset", style = MaterialTheme.typography.labelLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    SubtitleParser.SUPPORTED_CHARSETS.forEach { cs ->
                        FilterChip(
                            selected = animePrefs.subtitleCharset == cs,
                            onClick = {
                                readerViewModel.updateAnimePreferences { it.copy(subtitleCharset = cs) }
                                val uri = externalSubtitleUri
                                if (uri != null) {
                                    scope.launch {
                                        readerViewModel.parseSubtitleUri(uri, cs).onSuccess { cues ->
                                            externalCues = cues
                                        }
                                    }
                                }
                            },
                            label = { Text(cs) },
                        )
                    }
                }

                if (externalSubtitleName != null) {
                    Text(
                        text = "Loaded: $externalSubtitleName (${externalCues.size} cues)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text("Sync Offset: ${subtitleOffsetMs}ms")
                    Slider(
                        value = subtitleOffsetMs.toFloat(),
                        onValueChange = { subtitleOffsetMs = (it / 250f).toLong() * 250L },
                        valueRange = -5000f..5000f,
                    )
                    OutlinedButton(
                        onClick = {
                            externalCues = emptyList()
                            externalSubtitleUri = null
                            externalSubtitleName = null
                            activeSubtitleText = ""
                            subtitleOffsetMs = 0L
                        },
                    ) {
                        Text("Clear External Subtitles")
                    }
                }

                Text("Font Size: ${animePrefs.subtitleFontSizeSp.toInt()}sp")
                Slider(
                    value = animePrefs.subtitleFontSizeSp,
                    onValueChange = { s -> readerViewModel.updateAnimePreferences { it.copy(subtitleFontSizeSp = s) } },
                    valueRange = 12f..28f,
                )

                Text("Background Opacity: ${(animePrefs.subtitleBgOpacity * 100).toInt()}%")
                Slider(
                    value = animePrefs.subtitleBgOpacity,
                    onValueChange = { op -> readerViewModel.updateAnimePreferences { it.copy(subtitleBgOpacity = op) } },
                    valueRange = 0f..0.95f,
                )

                Text("Bottom Padding: ${animePrefs.subtitleBottomPaddingDp}dp")
                Slider(
                    value = animePrefs.subtitleBottomPaddingDp.toFloat(),
                    onValueChange = { bp -> readerViewModel.updateAnimePreferences { it.copy(subtitleBottomPaddingDp = bp.toInt()) } },
                    valueRange = 16f..96f,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Text Color:", style = MaterialTheme.typography.labelLarge)
                    listOf(0xFFFFFFFFL, 0xFFFFEB3BL, 0xFF80DEEAAL.coerceAtMost(0xFFFFFFFFL)).forEachIndexed { idx, argb ->
                        val colorArgb = when (idx) {
                            0 -> 0xFFFFFFFFL
                            1 -> 0xFFFFEB3BL
                            else -> 0xFF80DEEAL
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(colorArgb.toInt()))
                                .border(
                                    width = if (animePrefs.subtitleTextArgb == colorArgb) 3.dp else 1.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape,
                                )
                                .clickable {
                                    readerViewModel.updateAnimePreferences { it.copy(subtitleTextArgb = colorArgb) }
                                },
                        )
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
                    },
                ) {
                    Text("Disable Embedded Subtitles")
                }
                subtitleTracks.forEach { track ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (track.selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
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
                            },
                    ) {
                        Text(
                            text = if (track.selected) "✓ ${track.label}" else track.label,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(14.dp),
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
                    .padding(horizontal = 20.dp),
            ) {
                Text("Episodes (${chapters.size})", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    modifier = Modifier.height(340.dp),
                ) {
                    items(chapters, key = { it.id }) { ep ->
                        val isCurrent = ep.id == chapterId
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showEpisodesSheet = false
                                    if (!isCurrent) onNavigateEpisode(ep.id)
                                },
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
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

private fun parseHeaderMap(headersJson: String): Map<String, String> {
    if (headersJson.isBlank() || headersJson == "{}") return emptyMap()
    return runCatching {
        val obj = JSONObject(headersJson)
        buildMap {
            obj.keys().forEach { k ->
                put(k, obj.optString(k))
            }
        }
    }.getOrDefault(emptyMap())
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
