package com.example.ui.screens

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.example.model.ReaderPageSource
import com.example.model.ReaderScaleMode
import com.example.model.ReadingMode
import com.example.model.TapZonePreset
import com.example.ui.components.MangaCoverImage
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReaderScreen(
    readerViewModel: ReaderViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
) {
    val state by readerViewModel.uiState.collectAsStateWithLifecycle()
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showOverlays by remember { mutableStateOf(true) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val colorFilter = remember(prefs.readerGrayscale, prefs.readerContrast, prefs.readerBrightness) {
        val c = prefs.readerContrast.coerceIn(0.6f, 1.8f)
        val b = (prefs.readerBrightness - 1f) * 120f
        val base = ColorMatrix().apply {
            if (prefs.readerGrayscale) setToSaturation(0f)
        }
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, b,
                0f, c, 0f, 0f, b,
                0f, 0f, c, 0f, b,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        contrastMatrix.timesAssign(base)
        ColorFilter.colorMatrix(contrastMatrix)
    }

    val contentScale = remember(prefs.readerScaleMode) {
        when (prefs.readerScaleMode) {
            ReaderScaleMode.FIT_WIDTH -> ContentScale.FillWidth
            ReaderScaleMode.FIT_HEIGHT -> ContentScale.FillHeight
            ReaderScaleMode.ORIGINAL -> ContentScale.Inside
            ReaderScaleMode.FIT_SCREEN -> ContentScale.Fit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0B0E))
            .focusable()
            .onKeyEvent { event ->
                if (!prefs.volumeKeyNavigation || event.nativeKeyEvent.action != KeyEvent.ACTION_DOWN) {
                    return@onKeyEvent false
                }
                when (event.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_VOLUME_DOWN -> {
                        readerViewModel.onPageChanged(state.currentPage + 1)
                        true
                    }
                    KeyEvent.KEYCODE_VOLUME_UP -> {
                        readerViewModel.onPageChanged(state.currentPage - 1)
                        true
                    }
                    else -> false
                }
            },
    ) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.primary)
            }

            state.error != null -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(state.error ?: "Unable to load chapter", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { state.chapter?.let { readerViewModel.loadChapter(it.id) } }, shape = RectangleShape) {
                        Text("Retry")
                    }
                }
            }

            state.pages.isNotEmpty() -> {
                when (state.readingMode) {
                    ReadingMode.RIGHT_TO_LEFT, ReadingMode.LEFT_TO_RIGHT -> {
                        val reverse = state.readingMode == ReadingMode.RIGHT_TO_LEFT
                        val pagerState = rememberPagerState(
                            initialPage = state.currentPage.coerceIn(0, state.pages.lastIndex),
                            pageCount = { state.pages.size },
                        )
                        LaunchedEffect(state.chapter?.id) {
                            pagerState.scrollToPage(state.currentPage.coerceIn(0, state.pages.lastIndex))
                        }
                        LaunchedEffect(pagerState) {
                            snapshotFlow { pagerState.currentPage }
                                .distinctUntilChanged()
                                .collect { page -> readerViewModel.onPageChanged(page) }
                        }
                        LaunchedEffect(state.currentPage) {
                            if (pagerState.currentPage != state.currentPage) {
                                pagerState.animateScrollToPage(state.currentPage)
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                            reverseLayout = reverse,
                            modifier = Modifier.fillMaxSize(),
                        ) { pageIndex ->
                            ReaderPageItem(
                                page = state.pages[pageIndex],
                                contentScale = contentScale,
                                colorFilter = colorFilter,
                                cropBorders = prefs.cropBorders,
                                tapZonePreset = prefs.tapZonePreset,
                                onTapZone = { zone ->
                                    when (zone) {
                                        TapZone.CENTER -> showOverlays = !showOverlays
                                        TapZone.LEFT -> {
                                            val target = if (reverse) pageIndex + 1 else pageIndex - 1
                                            if (target in state.pages.indices) scope.launch { pagerState.animateScrollToPage(target) }
                                        }
                                        TapZone.RIGHT -> {
                                            val target = if (reverse) pageIndex - 1 else pageIndex + 1
                                            if (target in state.pages.indices) scope.launch { pagerState.animateScrollToPage(target) }
                                        }
                                    }
                                },
                            )
                        }
                    }

                    ReadingMode.DOUBLE_PAGE -> {
                        val spreadCount = ((state.pages.size + 1) / 2).coerceAtLeast(1)
                        val pagerState = rememberPagerState(
                            initialPage = (state.currentPage / 2).coerceIn(0, spreadCount - 1),
                            pageCount = { spreadCount },
                        )
                        LaunchedEffect(pagerState) {
                            snapshotFlow { pagerState.currentPage }
                                .distinctUntilChanged()
                                .collect { spreadIdx -> readerViewModel.onPageChanged(spreadIdx * 2) }
                        }
                        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { spreadIdx ->
                            val firstIdx = spreadIdx * 2
                            val secondIdx = firstIdx + 1
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    ReaderPageItem(
                                        page = state.pages[firstIdx],
                                        contentScale = contentScale,
                                        colorFilter = colorFilter,
                                        cropBorders = prefs.cropBorders,
                                        tapZonePreset = prefs.tapZonePreset,
                                        onTapZone = { showOverlays = !showOverlays },
                                    )
                                }
                                if (secondIdx < state.pages.size) {
                                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                        ReaderPageItem(
                                            page = state.pages[secondIdx],
                                            contentScale = contentScale,
                                            colorFilter = colorFilter,
                                            cropBorders = prefs.cropBorders,
                                            tapZonePreset = prefs.tapZonePreset,
                                            onTapZone = { showOverlays = !showOverlays },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ReadingMode.VERTICAL -> {
                        val pagerState = rememberPagerState(
                            initialPage = state.currentPage.coerceIn(0, state.pages.lastIndex),
                            pageCount = { state.pages.size },
                        )
                        LaunchedEffect(pagerState) {
                            snapshotFlow { pagerState.currentPage }
                                .distinctUntilChanged()
                                .collect { page -> readerViewModel.onPageChanged(page) }
                        }
                        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { pageIndex ->
                            ReaderPageItem(
                                page = state.pages[pageIndex],
                                contentScale = contentScale,
                                colorFilter = colorFilter,
                                cropBorders = prefs.cropBorders,
                                tapZonePreset = prefs.tapZonePreset,
                                onTapZone = { zone ->
                                    if (zone == TapZone.CENTER) showOverlays = !showOverlays
                                },
                            )
                        }
                    }

                    ReadingMode.LONG_STRIP, ReadingMode.LONG_STRIP_GAPS -> {
                        val listState = rememberLazyListState(
                            initialFirstVisibleItemIndex = state.currentPage.coerceIn(0, state.pages.lastIndex),
                        )
                        LaunchedEffect(listState) {
                            snapshotFlow { listState.firstVisibleItemIndex }
                                .distinctUntilChanged()
                                .collect { page -> readerViewModel.onPageChanged(page) }
                        }
                        val spacing = if (state.readingMode == ReadingMode.LONG_STRIP_GAPS) 14.dp else 0.dp
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(spacing),
                            contentPadding = PaddingValues(vertical = 8.dp),
                        ) {
                            itemsIndexed(state.pages) { _, page ->
                                Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.68f)) {
                                    ReaderPageItem(
                                        page = page,
                                        contentScale = contentScale,
                                        colorFilter = colorFilter,
                                        cropBorders = prefs.cropBorders,
                                        tapZonePreset = prefs.tapZonePreset,
                                        onTapZone = { showOverlays = !showOverlays },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.ocrBusy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
        }

        if (prefs.showPageNumbers && state.pages.isNotEmpty() && !showOverlays) {
            Surface(
                color = Color.Black.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                shape = RectangleShape,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp),
            ) {
                Text(
                    text = "${state.currentPage + 1} / ${state.pages.size}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = showOverlays,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Surface(color = Color(0xCC111319), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.manga?.title ?: "Reader",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${state.chapter?.name ?: ""} • ${state.readingMode.shortLabel}",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = { readerViewModel.runOcrTranslateOnCurrentPage() },
                        modifier = Modifier.testTag("reader_ocr_translate_button"),
                    ) {
                        Icon(Icons.Rounded.Translate, contentDescription = "OCR Translate Page", tint = Color.White)
                    }
                    IconButton(
                        onClick = { readerViewModel.addCurrentPageBookmark("Page ${state.currentPage + 1}") },
                        modifier = Modifier.testTag("reader_add_page_bookmark"),
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Pin page bookmark", tint = Color.White)
                    }
                    IconButton(
                        onClick = readerViewModel::toggleBookmark,
                        modifier = Modifier.testTag("reader_bookmark_button"),
                    ) {
                        Icon(
                            imageVector = if (state.chapter?.bookmark == true) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark chapter",
                            tint = Color.White,
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("reader_settings_button"),
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Reader settings", tint = Color.White)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showOverlays && state.pages.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(color = Color(0xCC111319), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = readerViewModel::openPreviousChapter,
                        enabled = state.hasPrevChapter,
                        modifier = Modifier.testTag("reader_prev_chapter"),
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous chapter", tint = if (state.hasPrevChapter) Color.White else Color.Gray)
                    }
                    Text("${state.currentPage + 1}", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = state.currentPage.toFloat(),
                        onValueChange = { readerViewModel.onPageChanged(it.toInt()) },
                        valueRange = 0f..(state.pages.size - 1).coerceAtLeast(1).toFloat(),
                        modifier = Modifier.weight(1f),
                    )
                    Text("${state.pages.size}", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    IconButton(
                        onClick = readerViewModel::openNextChapter,
                        enabled = state.hasNextChapter,
                        modifier = Modifier.testTag("reader_next_chapter"),
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next chapter", tint = if (state.hasNextChapter) Color.White else Color.Gray)
                    }
                }
            }
        }
    }

    if (state.ocrResult != null || state.ocrError != null) {
        AlertDialog(
            onDismissRequest = readerViewModel::clearOcrOverlay,
            shape = RectangleShape,
            title = {
                Text(if (state.ocrError != null) "Manga OCR Notice" else "Manga OCR (${state.ocrResult?.engineUsed})")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.ocrError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    state.ocrResult?.let { res ->
                        Text("Detected Speech Bubble:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(res.extractedText, style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider()
                        Text("Translation:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(res.translatedText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(onClick = readerViewModel::clearOcrOverlay, shape = RectangleShape) { Text("Close") }
            },
        )
    }

    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }, shape = RectangleShape) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Reading Mode", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadingMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.readingMode == mode,
                            onClick = { readerViewModel.setReadingMode(mode) },
                            label = { Text(mode.shortLabel) },
                        )
                    }
                }

                Text("Image Scale", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReaderScaleMode.entries.forEach { sm ->
                        FilterChip(
                            selected = prefs.readerScaleMode == sm,
                            onClick = { readerViewModel.updateReaderTweaks(scaleMode = sm) },
                            label = { Text(sm.label) },
                        )
                    }
                }

                Text("Tap Zones", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TapZonePreset.entries.forEach { tz ->
                        FilterChip(
                            selected = prefs.tapZonePreset == tz,
                            onClick = { readerViewModel.updateReaderTweaks(tapZonePreset = tz) },
                            label = { Text(tz.label) },
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Crop page margins")
                    Switch(checked = prefs.cropBorders, onCheckedChange = { readerViewModel.updateReaderTweaks(cropBorders = it) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Volume keys turn pages")
                    Switch(checked = prefs.volumeKeyNavigation, onCheckedChange = { readerViewModel.updateReaderTweaks(volumeKeys = it) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Grayscale page filter")
                    Switch(checked = prefs.readerGrayscale, onCheckedChange = { readerViewModel.updateReaderTweaks(grayscale = it) })
                }
                Text("Contrast: ${"%.2f".format(prefs.readerContrast)}x")
                Slider(value = prefs.readerContrast, onValueChange = { readerViewModel.updateReaderTweaks(contrast = it) }, valueRange = 0.7f..1.6f)
                Text("Brightness: ${"%.2f".format(prefs.readerBrightness)}x")
                Slider(value = prefs.readerBrightness, onValueChange = { readerViewModel.updateReaderTweaks(brightness = it) }, valueRange = 0.6f..1.4f)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Show page numbers")
                    Switch(checked = prefs.showPageNumbers, onCheckedChange = mainViewModel::setShowPageNumbers)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Keep screen on")
                    Switch(checked = prefs.keepScreenOn, onCheckedChange = mainViewModel::setKeepScreenOn)
                }
                if (state.bookmarks.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Pinned Page Bookmarks (${state.bookmarks.size})", style = MaterialTheme.typography.titleSmall)
                    state.bookmarks.take(4).forEach { bm ->
                        Text("• Ch.${bm.chapterId} Page ${bm.pageIndex + 1} (${bm.note})", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

private enum class TapZone { LEFT, CENTER, RIGHT }

@Composable
private fun ReaderPageItem(
    page: ReaderPageSource,
    contentScale: ContentScale,
    colorFilter: ColorFilter,
    cropBorders: Boolean,
    tapZonePreset: TapZonePreset,
    onTapZone: (TapZone) -> Unit,
) {
    var scale by remember { mutableFloatStateOf(if (cropBorders) 1.08f else 1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(tapZonePreset) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = if (cropBorders) 1.08f else 1f
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            scale = 2.1f
                        }
                    },
                    onTap = { tap ->
                        val ratioX = tap.x / size.width.toFloat().coerceAtLeast(1f)
                        val ratioY = tap.y / size.height.toFloat().coerceAtLeast(1f)
                        val zone = when (tapZonePreset) {
                            TapZonePreset.EDGE -> when {
                                ratioX < 0.18f -> TapZone.LEFT
                                ratioX > 0.82f -> TapZone.RIGHT
                                else -> TapZone.CENTER
                            }
                            TapZonePreset.KINDLE -> when {
                                ratioX < 0.22f -> TapZone.LEFT
                                ratioY > 0.3f -> TapZone.RIGHT
                                else -> TapZone.CENTER
                            }
                            else -> when {
                                ratioX < 0.28f -> TapZone.LEFT
                                ratioX > 0.72f -> TapZone.RIGHT
                                else -> TapZone.CENTER
                            }
                        }
                        onTapZone(zone)
                    },
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (scale * zoom).coerceIn(1f, 3.5f)
                    scale = nextScale
                    if (nextScale > 1f) {
                        offsetX += pan.x
                        offsetY += pan.y
                    } else {
                        offsetX = 0f
                        offsetY = 0f
                    }
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offsetX
                translationY = offsetY
            },
        contentAlignment = Alignment.Center,
    ) {
        when (page) {
            is ReaderPageSource.RemoteUrl -> {
                SubcomposeAsyncImage(
                    model = page.url,
                    contentDescription = "Page ${page.index + 1} of ${page.total}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale,
                    colorFilter = colorFilter,
                    loading = {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    },
                    error = {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Page ${page.index + 1} failed to load", color = Color.White)
                        }
                    },
                )
            }
            is ReaderPageSource.LocalPanel -> LocalMangaComicPage(page)
        }
    }
}

@Composable
private fun LocalMangaComicPage(page: ReaderPageSource.LocalPanel) {
    Surface(
        color = Color(0xFFF7F5F0),
        shape = RectangleShape,
        border = BorderStroke(1.dp, Color(0xFF111111)),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 14.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (page.pageIndex == 0) {
                MangaCoverImage(
                    coverUrl = "",
                    localCoverKey = page.coverKey,
                    contentDescription = page.mangaTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Surface(
                    color = Color(0xCC111319),
                    shape = RectangleShape,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(page.mangaTitle, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${page.chapterTitle} • Cover Spread", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                val inkColor = Color(0xFF111111)
                val accent = when ((page.accentSeed + page.pageIndex) % 3) {
                    0 -> Color(0xFF1E4C9A)
                    1 -> Color(0xFF8C2D2D)
                    else -> Color(0xFF2D5B4C)
                }
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    val w = size.width
                    val h = size.height
                    val gap = 14f

                    drawRect(color = accent.copy(alpha = 0.14f), topLeft = Offset(0f, 0f), size = Size(w, h * 0.30f))
                    drawRect(color = inkColor, topLeft = Offset(0f, 0f), size = Size(w, h * 0.30f), style = Stroke(width = 5f))

                    for (i in 1..6) {
                        val y = h * 0.05f * i
                        drawLine(inkColor.copy(alpha = 0.25f), Offset(16f, y), Offset(w - 16f, y + (page.pageIndex * 4f)), 2f)
                    }

                    val midTop = h * 0.30f + gap
                    val midH = h * 0.34f
                    val leftW = w * 0.56f
                    val rightX = leftW + gap
                    val rightW = w - rightX

                    drawRect(color = Color(0xFFE9E6DF), topLeft = Offset(0f, midTop), size = Size(leftW, midH))
                    drawRect(color = inkColor, topLeft = Offset(0f, midTop), size = Size(leftW, midH), style = Stroke(width = 5f))
                    drawCircle(color = accent.copy(alpha = 0.35f), radius = leftW * 0.24f, center = Offset(leftW * 0.45f, midTop + midH * 0.52f))

                    drawRect(color = accent.copy(alpha = 0.20f), topLeft = Offset(rightX, midTop), size = Size(rightW, midH))
                    drawRect(color = inkColor, topLeft = Offset(rightX, midTop), size = Size(rightW, midH), style = Stroke(width = 5f))

                    val botTop = midTop + midH + gap
                    val botH = h - botTop
                    drawRect(color = Color(0xFFECEAE2), topLeft = Offset(0f, botTop), size = Size(w, botH))
                    drawRect(color = inkColor, topLeft = Offset(0f, botTop), size = Size(w, botH), style = Stroke(width = 5f))
                }

                Surface(
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFF111111)),
                    shape = RectangleShape,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 32.dp, end = 32.dp),
                ) {
                    Text(
                        text = when (page.pageIndex % 4) {
                            1 -> "“The signal starts at the ridge…”"
                            2 -> "“Hold the line until dawn breaks!”"
                            3 -> "“We found the archived key.”"
                            else -> "“Next sector—keep moving.”"
                        },
                        color = Color(0xFF111111),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }

                Text(
                    text = "${page.chapterTitle} • Page ${page.pageIndex + 1} / ${page.totalPages}",
                    color = Color(0xFF3E4149),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 26.dp, bottom = 26.dp),
                )
            }
        }
    }
}
