package com.akari.reader.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.akari.reader.core.media.ImageCacheManager
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel
import com.akari.reader.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun MangaReaderScreen(
    mediaId: String,
    chapterId: String,
    readerMode: ReaderMode,
    onChangeReaderMode: (ReaderMode) -> Unit,
    readerViewModel: ReaderViewModel,
    aiViewModel: AiWorkspaceViewModel,
    onBack: () -> Unit,
    onNavigateChapter: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val media by readerViewModel.selectedMedia.collectAsStateWithLifecycle()
    val chapters by readerViewModel.chapters.collectAsStateWithLifecycle()
    val pages by readerViewModel.mangaPages.collectAsStateWithLifecycle()
    val isLoading by readerViewModel.isLoadingPages.collectAsStateWithLifecycle()
    val error by readerViewModel.pagesError.collectAsStateWithLifecycle()
    val ocrState by aiViewModel.readerOverlayState.collectAsStateWithLifecycle()

    val currentIndex = chapters.indexOfFirst { it.id == chapterId }
    val currentChapter = chapters.getOrNull(currentIndex)
    var showChrome by remember { mutableStateOf(true) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var restoredForChapterId by remember { mutableStateOf<String?>(null) }
    var showOcrSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(currentChapter?.id) {
        restoredForChapterId = null
        currentChapter?.let { ch ->
            readerViewModel.loadMangaPages(ch)
        }
    }

    LaunchedEffect(currentChapter?.id, pages.size, readerMode) {
        val ch = currentChapter ?: return@LaunchedEffect
        if (pages.isNotEmpty() && restoredForChapterId != ch.id) {
            val savedIdx = ch.lastPosition.toInt().coerceIn(0, pages.lastIndex)
            currentPageIndex = savedIdx
            if (readerMode == ReaderMode.VERTICAL_WEBTOON) {
                listState.scrollToItem(savedIdx)
            } else {
                pagerState.scrollToPage(savedIdx)
            }
            restoredForChapterId = ch.id
            media?.let { m ->
                readerViewModel.recordProgress(m, ch, savedIdx.toLong(), ch.title)
            }
        }
    }

    LaunchedEffect(pages, currentPageIndex) {
        if (pages.isNotEmpty()) {
            readerViewModel.preloadMangaPages(pages, currentPageIndex)
        }
    }

    LaunchedEffect(currentChapter?.id, readerMode, pages.size) {
        val chId = currentChapter?.id ?: return@LaunchedEffect
        if (pages.isEmpty()) return@LaunchedEffect
        if (readerMode == ReaderMode.VERTICAL_WEBTOON) {
            snapshotFlow { listState.firstVisibleItemIndex }
                .distinctUntilChanged()
                .debounce(400)
                .collect { visibleIdx ->
                    val clamped = visibleIdx.coerceIn(0, pages.lastIndex)
                    currentPageIndex = clamped
                    if (restoredForChapterId == chId) {
                        readerViewModel.saveChapterPosition(chId, clamped.toLong())
                    }
                }
        } else {
            snapshotFlow { pagerState.currentPage }
                .distinctUntilChanged()
                .debounce(400)
                .collect { pageIdx ->
                    val clamped = pageIdx.coerceIn(0, pages.lastIndex)
                    currentPageIndex = clamped
                    if (restoredForChapterId == chId) {
                        readerViewModel.saveChapterPosition(chId, clamped.toLong())
                    }
                }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            error != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                ) {
                    Text(
                        text = error ?: "Failed to load pages.",
                        color = Color.White
                    )
                    Button(
                        onClick = { currentChapter?.let { readerViewModel.loadMangaPages(it) } }
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("Retry Chapter")
                    }
                }
            }
            pages.isNotEmpty() -> {
                if (readerMode == ReaderMode.VERTICAL_WEBTOON) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(pages, key = { idx, url -> "${idx}_$url" }) { idx, pageUrl ->
                            ZoomableMangaPage(
                                pageUrl = pageUrl,
                                pageNumber = idx + 1,
                                contentScale = ContentScale.FillWidth,
                                fillMaxSize = false,
                                onSingleTap = { showChrome = !showChrome }
                            )
                        }
                    }
                } else {
                    HorizontalPager(
                        state = pagerState,
                        reverseLayout = readerMode == ReaderMode.RIGHT_TO_LEFT,
                        modifier = Modifier.fillMaxSize()
                    ) { pageIdx ->
                        ZoomableMangaPage(
                            pageUrl = pages[pageIdx],
                            pageNumber = pageIdx + 1,
                            contentScale = ContentScale.Fit,
                            fillMaxSize = true,
                            onSingleTap = { showChrome = !showChrome }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showChrome,
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.82f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("manga_reader_back")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media?.title ?: "Manga Reader",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                        Text(
                            text = "${currentChapter?.title.orEmpty()} • ${currentPageIndex + 1}/${pages.size.coerceAtLeast(1)}",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    IconButton(
                        onClick = {
                            val pageUrl = pages.getOrNull(currentPageIndex) ?: return@IconButton
                            showOcrSheet = true
                            scope.launch {
                                val bmp = ImageCacheManager.loadSoftwareBitmapForOcr(context, pageUrl)
                                if (bmp != null) {
                                    aiViewModel.runMangaPageOcrTranslation(bmp)
                                }
                            }
                        },
                        modifier = Modifier.testTag("manga_ai_ocr_button")
                    ) {
                        Icon(
                            Icons.Filled.Translate,
                            contentDescription = "AI Manga OCR & Translate",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showChrome,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.86f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (pages.size > 1) {
                        Slider(
                            value = currentPageIndex.toFloat().coerceIn(0f, pages.lastIndex.toFloat()),
                            onValueChange = { target ->
                                val page = target.toInt().coerceIn(0, pages.lastIndex)
                                currentPageIndex = page
                                scope.launch {
                                    if (readerMode == ReaderMode.VERTICAL_WEBTOON) {
                                        listState.scrollToItem(page)
                                    } else {
                                        pagerState.scrollToPage(page)
                                    }
                                }
                            },
                            valueRange = 0f..pages.lastIndex.toFloat(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("manga_page_slider")
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = readerMode == ReaderMode.VERTICAL_WEBTOON,
                            onClick = { onChangeReaderMode(ReaderMode.VERTICAL_WEBTOON) },
                            label = { Text("Webtoon") }
                        )
                        FilterChip(
                            selected = readerMode == ReaderMode.LEFT_TO_RIGHT,
                            onClick = { onChangeReaderMode(ReaderMode.LEFT_TO_RIGHT) },
                            label = { Text("LTR") }
                        )
                        FilterChip(
                            selected = readerMode == ReaderMode.RIGHT_TO_LEFT,
                            onClick = { onChangeReaderMode(ReaderMode.RIGHT_TO_LEFT) },
                            label = { Text("RTL") }
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            enabled = currentIndex > 0,
                            onClick = { chapters.getOrNull(currentIndex - 1)?.let { onNavigateChapter(it.id) } }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.NavigateBefore,
                                contentDescription = "Previous chapter",
                                tint = if (currentIndex > 0) Color.White else Color.Gray
                            )
                        }
                        Text(
                            text = "Page ${currentPageIndex + 1} / ${pages.size.coerceAtLeast(1)}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        IconButton(
                            enabled = currentIndex in 0 until chapters.lastIndex,
                            onClick = { chapters.getOrNull(currentIndex + 1)?.let { onNavigateChapter(it.id) } }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.NavigateNext,
                                contentDescription = "Next chapter",
                                tint = if (currentIndex in 0 until chapters.lastIndex) Color.White else Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }

    if (showOcrSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showOcrSheet = false
                aiViewModel.resetReaderOverlay()
            }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "AI Manga OCR & Translation (Page ${currentPageIndex + 1})",
                    style = MaterialTheme.typography.titleLarge
                )
                when (val state = ocrState) {
                    is AiUiState.Loading -> {
                        CircularProgressIndicator()
                        Text("Scanning speech bubbles and translating…")
                    }
                    is AiUiState.Streaming -> Text(state.text, style = MaterialTheme.typography.bodyLarge)
                    is AiUiState.Success -> Text(state.text, style = MaterialTheme.typography.bodyLarge)
                    is AiUiState.Error -> Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    AiUiState.Idle -> Text("Tap translate to scan this page.")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ZoomableMangaPage(
    pageUrl: String,
    pageNumber: Int,
    contentScale: ContentScale,
    fillMaxSize: Boolean,
    onSingleTap: () -> Unit
) {
    val context = LocalContext.current
    var retryTick by remember(pageUrl) { mutableIntStateOf(0) }
    var scale by remember(pageUrl) { mutableFloatStateOf(1f) }
    var offset by remember(pageUrl) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val baseModifier = if (fillMaxSize) Modifier.fillMaxSize() else Modifier.fillMaxWidth()

    Box(
        contentAlignment = Alignment.Center,
        modifier = baseModifier
            .onSizeChanged { containerSize = it }
            .pointerInput(pageUrl) {
                detectTapGestures(
                    onTap = { onSingleTap() },
                    onDoubleTap = {
                        if (scale > 1.05f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.2f
                        }
                    }
                )
            }
            .pointerInput(pageUrl, containerSize) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount >= 2 || scale > 1.05f) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val newScale = (scale * zoomChange).coerceIn(1f, 3.5f)
                            scale = newScale
                            if (newScale > 1.05f) {
                                val maxX = (containerSize.width * (newScale - 1f)) / 2f
                                val maxY = (containerSize.height * (newScale - 1f)) / 2f
                                offset = Offset(
                                    x = (offset.x + panChange.x).coerceIn(-maxX, maxX),
                                    y = (offset.y + panChange.y).coerceIn(-maxY, maxY)
                                )
                            } else {
                                offset = Offset.Zero
                            }
                            if (pressedCount >= 2 || (scale > 1.05f && (abs(panChange.x) > 0.5f || abs(panChange.y) > 0.5f || abs(zoomChange - 1f) > 0.001f))) {
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        val imageRequest = remember(pageUrl, retryTick) {
            ImageRequest.Builder(context)
                .data(pageUrl)
                .setParameter("retry", retryTick, memoryCacheKey = null)
                .crossfade(false)
                .build()
        }
        SubcomposeAsyncImage(
            model = imageRequest,
            contentDescription = "Manga page $pageNumber",
            contentScale = contentScale,
            modifier = (if (fillMaxSize) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
            loading = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = if (fillMaxSize) Modifier.fillMaxSize() else Modifier.fillMaxWidth().height(320.dp)
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            },
            error = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Page $pageNumber failed to load.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(onClick = { retryTick++ }) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("Retry", color = Color.White)
                    }
                }
            },
            success = {
                SubcomposeAsyncImageContent()
            }
        )
    }
}

