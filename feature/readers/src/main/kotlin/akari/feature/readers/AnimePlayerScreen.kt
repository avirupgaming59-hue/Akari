package akari.feature.readers

import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.BookmarkRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.core.media.ChapterOrEpisode
import akari.core.media.LibraryEntry
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimePlayerScreen(
    entryId: String,
    episodeId: String,
    libraryRepository: LibraryRepository,
    progressRepository: ReadingProgressRepository,
    bookmarkRepository: BookmarkRepository,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var entry by remember { mutableStateOf<LibraryEntry?>(null) }
    var episode by remember { mutableStateOf<ChapterOrEpisode?>(null) }
    var isBookmarked by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var subtitlesEnabled by remember { mutableStateOf(true) }
    var playableUri by remember { mutableStateOf<Uri?>(null) }
    var uriError by remember { mutableStateOf<String?>(null) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            val currentPos = exoPlayer.currentPosition
            val duration = exoPlayer.duration.takeIf { it > 0 } ?: 0L
            val e = entry
            val ep = episode
            if (e != null && ep != null) {
                scope.launch {
                    val finished = duration > 0 && currentPos >= (duration * 0.9)
                    progressRepository.saveProgressAndRecordHistory(
                        entry = e,
                        chapterId = ep.id,
                        chapterTitle = ep.title,
                        playbackPosMs = currentPos,
                        isRead = ep.isRead || finished,
                    )
                }
            }
            exoPlayer.release()
        }
    }

    LaunchedEffect(entryId, episodeId) {
        val loadedEntry = libraryRepository.getById(entryId)
        val loadedEp = progressRepository.getChapter(episodeId)
        entry = loadedEntry
        episode = loadedEp
        isBookmarked = loadedEp?.isBookmarked ?: false

        val localUri = loadedEp?.localSafUri ?: loadedEntry?.localSafUri
        val remoteUrl = loadedEp?.url ?: loadedEntry?.sourceUrl

        when {
            !localUri.isNullOrBlank() -> {
                playableUri = Uri.parse(localUri)
                uriError = null
            }
            !remoteUrl.isNullOrBlank() -> {
                when (val check = NetworkSecurityUtils.validatePublicHttpsUrl(remoteUrl)) {
                    is UrlValidationResult.Valid -> {
                        playableUri = Uri.parse(check.normalizedUrl)
                        uriError = null
                    }
                    is UrlValidationResult.Rejected -> {
                        playableUri = null
                        uriError = check.reason
                    }
                }
            }
            else -> {
                playableUri = null
                uriError = "Attach an MP4/MKV file via SAF or a valid HTTPS stream URL in the Anime library."
            }
        }

        playableUri?.let { uri ->
            exoPlayer.setMediaItem(MediaItem.fromUri(uri))
            exoPlayer.prepare()
            val resumeMs = loadedEp?.playbackPositionMs ?: 0L
            if (resumeMs > 0L) exoPlayer.seekTo(resumeMs)
            exoPlayer.playWhenReady = false
        }
    }

    LaunchedEffect(playableUri) {
        while (playableUri != null) {
            delay(5000L)
            val e = entry
            val ep = episode
            if (e != null && ep != null && exoPlayer.isPlaying) {
                val pos = exoPlayer.currentPosition
                val dur = exoPlayer.duration.takeIf { it > 0 } ?: 0L
                progressRepository.saveProgressAndRecordHistory(
                    entry = e,
                    chapterId = ep.id,
                    chapterTitle = ep.title,
                    playbackPosMs = pos,
                    isRead = ep.isRead || (dur > 0 && pos >= dur * 0.9),
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = {
                    Column {
                        Text(entry?.title ?: "Anime Player", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = episode?.title ?: "Episode",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("anime_player_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val next = !isBookmarked
                            isBookmarked = next
                            episode?.let { ep -> scope.launch { bookmarkRepository.toggleBookmark(ep.id, next) } }
                        },
                        modifier = Modifier.size(40.dp).testTag("anime_bookmark_btn"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Toggle Bookmark",
                            modifier = Modifier.size(19.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (playableUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = true
                            }
                        },
                    )
                }
            } else {
                AkariEmptyState(
                    icon = Icons.Default.PlayArrow,
                    title = "Ready to Play",
                    message = uriError ?: "Select a local video via SAF or attach an HTTPS stream.",
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AkariStatusPill(label = "Media3 ExoPlayer", icon = Icons.Default.PlayArrow)
                FilterChip(
                    selected = subtitlesEnabled,
                    onClick = {
                        subtitlesEnabled = !subtitlesEnabled
                        val params = exoPlayer.trackSelectionParameters.buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !subtitlesEnabled)
                            .build()
                        exoPlayer.trackSelectionParameters = params
                    },
                    leadingIcon = { Icon(Icons.Default.Subtitles, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    label = { Text(if (subtitlesEnabled) "Subs On" else "Subs Off", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp).testTag("anime_subtitles_chip"),
                )
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Playback Speed", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                            FilterChip(
                                selected = playbackSpeed == speed,
                                onClick = {
                                    playbackSpeed = speed
                                    exoPlayer.playbackParameters = PlaybackParameters(speed)
                                },
                                label = { Text("${speed}x", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.height(28.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
