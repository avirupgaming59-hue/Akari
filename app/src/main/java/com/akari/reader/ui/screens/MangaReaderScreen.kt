package com.akari.reader.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.akari.reader.core.media.BorderCropTransformation
import com.akari.reader.core.media.ImageCacheManager
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.MangaScaleMode
import com.akari.reader.core.model.MangaTapZonePreset
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.core.model.ReaderOrientation
import com.akari.reader.data.local.TitleReaderOverrideEntity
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
    onNavigateChapter: (String) -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val media by readerViewModel.selectedMedia.collectAsStateWithLifecycle()
    val chapters by readerViewModel.chapters.collectAsStateWithLifecycle()
    val pages by readerViewModel.mangaPages.collectAsStateWithLifecycle()
    val isLoading by readerViewModel.isLoadingPages.collectAsStateWithLifecycle()
    val error by readerViewModel.pagesError.collectAsStateWithLifecycle()
    val ocrState by aiViewModel.readerOverlayState.collectAsStateWithLifecycle()
    val mangaPrefs by readerViewModel.mangaPreferences.collectAsStateWithLifecycle()
    val titleOverride by readerViewModel.titleOverride.collectAsStateWithLifecycle()

    val effectiveMode = remember(mangaPrefs.readerMode, readerMode, titleOverride) {
        if (titleOverride?.useCustom == true) {
            runCatching { ReaderMode.valueOf(titleOverride!!.mangaMode) }.getOrDefault(mangaPrefs.readerMode)
        } else {
            mangaPrefs.readerMode
        }
    }
    val effectiveScaleMode = remember(mangaPrefs.scaleMode, titleOverride) {
        if (titleOverride?.useCustom == true) {
            runCatching { MangaScaleMode.valueOf(titleOverride!!.mangaScaleMode) }.getOrDefault(mangaPrefs.scaleMode)
        } else {
            mangaPrefs.scaleMode
        }
    }
    val effectiveCustomScale = if (titleOverride?.useCustom == true) titleOverride!!.mangaCustomScale else mangaPrefs.customScaleFactor
    val effectiveBorderCrop = if (titleOverride?.useCustom == true) titleOverride!!.mangaBorderCrop else mangaPrefs.borderCropEnabled
    val effectiveRotation = if (titleOverride?.useCustom == true) titleOverride!!.mangaRotationDeg else mangaPrefs.rotationDegrees

    val currentIndex = chapters.indexOfFirst { it.id == chapterId }
    val currentChapter = chapters.getOrNull(currentIndex)
    var showChrome by remember { mutableStateOf(true) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var restoredForChapterId by remember { mutableStateOf<String?>(null) }
    var showOcrSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    val isVerticalStream = effectiveMode == ReaderMode.VERTICAL_WEBTOON || effectiveMode == ReaderMode.CONTINUOUS_VERTICAL

    DisposableEffect(mangaPrefs.keepScreenAwake, activity) {
        val window = activity?.window
        if (mangaPrefs.keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(mangaPrefs.orientation, activity) {
        val prev = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (activity != null) {
            activity.requestedOrientation = when (mangaPrefs.orientation) {
                ReaderOrientation.SYSTEM -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                ReaderOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                ReaderOrientation.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
        }
        onDispose {
            if (activity != null) {
                activity.requestedOrientation = prev
            }
        }
    }

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(currentChapter?.id) {
        restoredForChapterId = null
        currentChapter?.let { ch ->
            readerViewModel.loadMangaPages(ch)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        val isWide = maxWidth >= 600.dp
        val isSpreadMode = effectiveMode == ReaderMode.DOUBLE_PAGE ||
            (effectiveMode == ReaderMode.AUTO_SPREAD && isWide)

        val spreadPages: List<Pair<Int, Int?>> = remember(pages, isSpreadMode) {
            if (!isSpreadMode) {
                pages.indices.map { it to null }
            } else {
                buildList {
                    var i = 0
                    while (i < pages.size) {
                        val next = if (i + 1 < pages.size) i + 1 else null
                        add(i to next)
                        i += 2
                    }
                }
            }
        }

        val pagerState = rememberPagerState(pageCount = {
            if (isSpreadMode) spreadPages.size.coerceAtLeast(1) else pages.size.coerceAtLeast(1)
        })

        LaunchedEffect(currentChapter?.id, pages.size, isVerticalStream, isSpreadMode) {
            val ch = currentChapter ?: return@LaunchedEffect
            if (pages.isNotEmpty() && restoredForChapterId != ch.id) {
                val savedIdx = ch.lastPosition.toInt().coerceIn(0, pages.lastIndex)
                currentPageIndex = savedIdx
                if (isVerticalStream) {
                    listState.scrollToItem(savedIdx)
                } else if (isSpreadMode) {
                    val spreadIdx = (savedIdx / 2).coerceIn(0, (spreadPages.size - 1).coerceAtLeast(0))
                    pagerState.scrollToPage(spreadIdx)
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

        LaunchedEffect(currentChapter?.id, isVerticalStream, isSpreadMode, pages.size) {
            val chId = currentChapter?.id ?: return@LaunchedEffect
            if (pages.isEmpty()) return@LaunchedEffect
            if (isVerticalStream) {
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
                    .collect { pagerIdx ->
                        val actualIdx = if (isSpreadMode) {
                            (spreadPages.getOrNull(pagerIdx)?.first ?: 0).coerceIn(0, pages.lastIndex)
                        } else {
                            pagerIdx.coerceIn(0, pages.lastIndex)
                        }
                        currentPageIndex = actualIdx
                        if (restoredForChapterId == chId) {
                            readerViewModel.saveChapterPosition(chId, actualIdx.toLong())
                        }
                    }
            }
        }

        val handleTapZone: (Offset, IntSize) -> Unit = { tapOffset, size ->
            val xRatio = if (size.width > 0) tapOffset.x / size.width.toFloat() else 0.5f
            val isRtl = effectiveMode == ReaderMode.RIGHT_TO_LEFT
            val stepAction: (Int) -> Unit = { delta ->
                if (isVerticalStream) {
                    val target = (currentPageIndex + delta).coerceIn(0, pages.lastIndex)
                    scope.launch {
                        if (mangaPrefs.pageTransitionAnimated) {
                            listState.animateScrollToItem(target)
                        } else {
                            listState.scrollToItem(target)
                        }
                    }
                } else {
                    val target = (pagerState.currentPage + delta).coerceIn(0, pagerState.pageCount - 1)
                    scope.launch {
                        if (mangaPrefs.pageTransitionAnimated) {
                            pagerState.animateScrollToPage(target)
                        } else {
                            pagerState.scrollToPage(target)
                        }
                    }
                }
            }
            when (mangaPrefs.tapZonePreset) {
                MangaTapZonePreset.CENTER_ONLY -> showChrome = !showChrome
                MangaTapZonePreset.EDGES_NEXT_PREV -> {
                    when {
                        xRatio < 0.28f -> stepAction(if (isRtl) 1 else -1)
                        xRatio > 0.72f -> stepAction(if (isRtl) -1 else 1)
                        else -> showChrome = !showChrome
                    }
                }
                MangaTapZonePreset.KINDLE_TAP -> {
                    when {
                        xRatio < 0.22f -> stepAction(if (isRtl) 1 else -1)
                        xRatio > 0.55f -> stepAction(if (isRtl) -1 else 1)
                        else -> showChrome = !showChrome
                    }
                }
            }
        }

        val resolvedContentScale = when (effectiveScaleMode) {
            MangaScaleMode.FIT_WIDTH -> ContentScale.FillWidth
            MangaScaleMode.FIT_HEIGHT -> ContentScale.FillHeight
            MangaScaleMode.FIT_SCREEN -> ContentScale.Fit
            MangaScaleMode.ORIGINAL -> ContentScale.None
            MangaScaleMode.CUSTOM -> ContentScale.Fit
        }

        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            error != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                ) {
                    Text(
                        text = error ?: "Failed to load pages.",
                        color = Color.White,
                    )
                    Button(
                        onClick = { currentChapter?.let { readerViewModel.loadMangaPages(it) } },
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("Retry Chapter")
                    }
                }
            }
            pages.isNotEmpty() -> {
                if (isVerticalStream) {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(
                            if (effectiveMode == ReaderMode.CONTINUOUS_VERTICAL) 8.dp else 0.dp,
                        ),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        itemsIndexed(pages, key = { idx, url -> "${idx}_$url" }) { idx, pageUrl ->
                            ZoomableMangaPage(
                                pageUrl = pageUrl,
                                pageNumber = idx + 1,
                                contentScale = if (effectiveScaleMode == MangaScaleMode.FIT_WIDTH) ContentScale.FillWidth else resolvedContentScale,
                                baseScale = if (effectiveScaleMode == MangaScaleMode.CUSTOM) effectiveCustomScale else 1f,
                                rotationDeg = effectiveRotation,
                                borderCrop = effectiveBorderCrop,
                                fillMaxSize = false,
                                onTapAt = handleTapZone,
                            )
                        }
                    }
                } else {
                    HorizontalPager(
                        state = pagerState,
                        reverseLayout = effectiveMode == ReaderMode.RIGHT_TO_LEFT,
                        modifier = Modifier.fillMaxSize(),
                    ) { pagerIdx ->
                        if (isSpreadMode) {
                            val pair = spreadPages[pagerIdx]
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                val firstIdx = if (effectiveMode == ReaderMode.RIGHT_TO_LEFT && pair.second != null) pair.second!! else pair.first
                                val secondIdx = if (effectiveMode == ReaderMode.RIGHT_TO_LEFT && pair.second != null) pair.first else pair.second
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                ) {
                                    ZoomableMangaPage(
                                        pageUrl = pages[firstIdx],
                                        pageNumber = firstIdx + 1,
                                        contentScale = ContentScale.Fit,
                                        baseScale = if (effectiveScaleMode == MangaScaleMode.CUSTOM) effectiveCustomScale else 1f,
                                        rotationDeg = effectiveRotation,
                                        borderCrop = effectiveBorderCrop,
                                        fillMaxSize = true,
                                        onTapAt = handleTapZone,
                                    )
                                }
                                if (secondIdx != null) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    ) {
                                        ZoomableMangaPage(
                                            pageUrl = pages[secondIdx],
                                            pageNumber = secondIdx + 1,
                                            contentScale = ContentScale.Fit,
                                            baseScale = if (effectiveScaleMode == MangaScaleMode.CUSTOM) effectiveCustomScale else 1f,
                                            rotationDeg = effectiveRotation,
                                            borderCrop = effectiveBorderCrop,
                                            fillMaxSize = true,
                                            onTapAt = handleTapZone,
                                        )
                                    }
                                }
                            }
                        } else {
                            ZoomableMangaPage(
                                pageUrl = pages[pagerIdx],
                                pageNumber = pagerIdx + 1,
                                contentScale = resolvedContentScale,
                                baseScale = if (effectiveScaleMode == MangaScaleMode.CUSTOM) effectiveCustomScale else 1f,
                                rotationDeg = effectiveRotation,
                                borderCrop = effectiveBorderCrop,
                                fillMaxSize = true,
                                onTapAt = handleTapZone,
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showChrome,
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.84f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("manga_reader_back")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media?.title ?: "Manga Reader",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                        )
                        Text(
                            text = "${currentChapter?.title.orEmpty()} • ${currentPageIndex + 1}/${pages.size.coerceAtLeast(1)}",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("manga_display_settings_button"),
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Manga reader display settings", tint = Color.White)
                    }
                    IconButton(
                        onClick = {
                            val pageUrl = pages.getOrNull(currentPageIndex)
                            showOcrSheet = true
                            scope.launch {
                                val bmp = if (!pageUrl.isNullOrBlank()) {
                                    ImageCacheManager.loadSoftwareBitmapForOcr(context, pageUrl)
                                } else {
                                    null
                                }
                                aiViewModel.runMangaPageOcrTranslation(bmp)
                            }
                        },
                        modifier = Modifier.testTag("manga_ai_ocr_button"),
                    ) {
                        Icon(
                            Icons.Filled.Translate,
                            contentDescription = "AI Manga OCR & Translate",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showChrome,
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.86f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    if (pages.size > 1) {
                        Slider(
                            value = currentPageIndex.toFloat().coerceIn(0f, pages.lastIndex.toFloat()),
                            onValueChange = { target ->
                                val page = target.toInt().coerceIn(0, pages.lastIndex)
                                currentPageIndex = page
                                scope.launch {
                                    if (isVerticalStream) {
                                        listState.scrollToItem(page)
                                    } else if (isSpreadMode) {
                                        pagerState.scrollToPage((page / 2).coerceIn(0, pagerState.pageCount - 1))
                                    } else {
                                        pagerState.scrollToPage(page)
                                    }
                                }
                            },
                            valueRange = 0f..pages.lastIndex.toFloat(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("manga_page_slider"),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        listOf(
                            ReaderMode.VERTICAL_WEBTOON to "Webtoon",
                            ReaderMode.CONTINUOUS_VERTICAL to "Continuous",
                            ReaderMode.LEFT_TO_RIGHT to "LTR",
                            ReaderMode.RIGHT_TO_LEFT to "RTL",
                            ReaderMode.DOUBLE_PAGE to "Double",
                            ReaderMode.AUTO_SPREAD to "Auto Spread",
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = effectiveMode == mode,
                                onClick = {
                                    onChangeReaderMode(mode)
                                    if (titleOverride?.useCustom == true) {
                                        readerViewModel.saveTitleOverride(
                                            titleOverride!!.copy(mangaMode = mode.name),
                                        )
                                    }
                                },
                                label = { Text(label) },
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        IconButton(
                            enabled = currentIndex > 0,
                            onClick = { chapters.getOrNull(currentIndex - 1)?.let { onNavigateChapter(it.id) } },
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.NavigateBefore,
                                contentDescription = "Previous chapter",
                                tint = if (currentIndex > 0) Color.White else Color.Gray,
                            )
                        }
                        Text(
                            text = "Page ${currentPageIndex + 1} / ${pages.size.coerceAtLeast(1)}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        IconButton(
                            enabled = currentIndex in 0 until chapters.lastIndex,
                            onClick = { chapters.getOrNull(currentIndex + 1)?.let { onNavigateChapter(it.id) } },
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.NavigateNext,
                                contentDescription = "Next chapter",
                                tint = if (currentIndex in 0 until chapters.lastIndex) Color.White else Color.Gray,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        val currentOverride = titleOverride ?: TitleReaderOverrideEntity(
            mediaId = mediaId,
            mangaMode = mangaPrefs.readerMode.name,
            mangaScaleMode = mangaPrefs.scaleMode.name,
            mangaCustomScale = mangaPrefs.customScaleFactor,
            mangaBorderCrop = mangaPrefs.borderCropEnabled,
            mangaRotationDeg = mangaPrefs.rotationDegrees,
        )
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text("Manga Display & Controls", style = MaterialTheme.typography.titleLarge)

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Custom settings for this title", style = MaterialTheme.typography.titleMedium)
                    Switch(
                        checked = titleOverride?.useCustom == true,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                readerViewModel.saveTitleOverride(currentOverride.copy(useCustom = true))
                            } else {
                                readerViewModel.deleteTitleOverride(mediaId)
                            }
                        },
                    )
                }

                Text("Scale Mode", style = MaterialTheme.typography.titleMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    MangaScaleMode.entries.forEach { sm ->
                        FilterChip(
                            selected = effectiveScaleMode == sm,
                            onClick = {
                                if (titleOverride?.useCustom == true) {
                                    readerViewModel.saveTitleOverride(currentOverride.copy(useCustom = true, mangaScaleMode = sm.name))
                                } else {
                                    readerViewModel.updateMangaPreferences { it.copy(scaleMode = sm) }
                                }
                            },
                            label = { Text(sm.label) },
                        )
                    }
                }

                if (effectiveScaleMode == MangaScaleMode.CUSTOM) {
                    Text("Custom Scale: ${"%.2f".format(effectiveCustomScale)}x")
                    Slider(
                        value = effectiveCustomScale,
                        onValueChange = { f ->
                            if (titleOverride?.useCustom == true) {
                                readerViewModel.saveTitleOverride(currentOverride.copy(useCustom = true, mangaCustomScale = f))
                            } else {
                                readerViewModel.updateMangaPreferences { it.copy(customScaleFactor = f) }
                            }
                        },
                        valueRange = 0.6f..2.5f,
                    )
                }

                Text("Orientation Lock", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReaderOrientation.entries.forEach { ori ->
                        FilterChip(
                            selected = mangaPrefs.orientation == ori,
                            onClick = { readerViewModel.updateMangaPreferences { it.copy(orientation = ori) } },
                            label = { Text(ori.label) },
                        )
                    }
                }

                Text("Tap Zones", style = MaterialTheme.typography.titleMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    MangaTapZonePreset.entries.forEach { tz ->
                        FilterChip(
                            selected = mangaPrefs.tapZonePreset == tz,
                            onClick = { readerViewModel.updateMangaPreferences { it.copy(tapZonePreset = tz) } },
                            label = { Text(tz.label) },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = effectiveBorderCrop,
                        onClick = {
                            val next = !effectiveBorderCrop
                            if (titleOverride?.useCustom == true) {
                                readerViewModel.saveTitleOverride(currentOverride.copy(useCustom = true, mangaBorderCrop = next))
                            } else {
                                readerViewModel.updateMangaPreferences { it.copy(borderCropEnabled = next) }
                            }
                        },
                        leadingIcon = { Icon(Icons.Filled.Crop, contentDescription = null) },
                        label = { Text("Crop Borders") },
                    )
                    FilterChip(
                        selected = effectiveRotation != 0,
                        onClick = {
                            val nextRot = (effectiveRotation + 90) % 360
                            if (titleOverride?.useCustom == true) {
                                readerViewModel.saveTitleOverride(currentOverride.copy(useCustom = true, mangaRotationDeg = nextRot))
                            } else {
                                readerViewModel.updateMangaPreferences { it.copy(rotationDegrees = nextRot) }
                            }
                        },
                        leadingIcon = { Icon(Icons.Filled.Rotate90DegreesCw, contentDescription = null) },
                        label = { Text("Rotate $effectiveRotation°") },
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Animated Page Transitions")
                    Switch(
                        checked = mangaPrefs.pageTransitionAnimated,
                        onCheckedChange = { v -> readerViewModel.updateMangaPreferences { it.copy(pageTransitionAnimated = v) } },
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Keep Screen Awake")
                    Switch(
                        checked = mangaPrefs.keepScreenAwake,
                        onCheckedChange = { v -> readerViewModel.updateMangaPreferences { it.copy(keepScreenAwake = v) } },
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showOcrSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showOcrSheet = false
                aiViewModel.resetReaderOverlay()
            },
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "AI Manga OCR (Page ${currentPageIndex + 1})",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    if (ocrState is AiUiState.Loading || ocrState is AiUiState.Streaming) {
                        OutlinedButton(onClick = { aiViewModel.resetReaderOverlay() }) {
                            Icon(Icons.Filled.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Stop")
                        }
                    }
                }
                when (val state = ocrState) {
                    is AiUiState.Loading -> {
                        CircularProgressIndicator()
                        Text("Scanning page text and translating…")
                    }
                    is AiUiState.Streaming -> Text(state.text, style = MaterialTheme.typography.bodyLarge)
                    is AiUiState.Success -> {
                        Text(state.text, style = MaterialTheme.typography.bodyLarge)
                        OutlinedButton(
                            onClick = {
                                val pageUrl = pages.getOrNull(currentPageIndex)
                                scope.launch {
                                    val bmp = if (!pageUrl.isNullOrBlank()) {
                                        ImageCacheManager.loadSoftwareBitmapForOcr(context, pageUrl)
                                    } else {
                                        null
                                    }
                                    aiViewModel.runMangaPageOcrTranslation(bmp)
                                }
                            },
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Rescan Page")
                        }
                    }
                    is AiUiState.Error -> {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Button(
                            onClick = {
                                val pageUrl = pages.getOrNull(currentPageIndex)
                                scope.launch {
                                    val bmp = if (!pageUrl.isNullOrBlank()) {
                                        ImageCacheManager.loadSoftwareBitmapForOcr(context, pageUrl)
                                    } else {
                                        null
                                    }
                                    aiViewModel.runMangaPageOcrTranslation(bmp)
                                }
                            },
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Retry OCR")
                        }
                    }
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
    baseScale: Float,
    rotationDeg: Int,
    borderCrop: Boolean,
    fillMaxSize: Boolean,
    onTapAt: (Offset, IntSize) -> Unit,
) {
    val context = LocalContext.current
    var retryTick by remember(pageUrl) { mutableIntStateOf(0) }
    var scale by remember(pageUrl, baseScale) { mutableFloatStateOf(baseScale.coerceIn(0.6f, 3.5f)) }
    var offset by remember(pageUrl) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val baseModifier = if (fillMaxSize) Modifier.fillMaxSize() else Modifier.fillMaxWidth()

    Box(
        contentAlignment = Alignment.Center,
        modifier = baseModifier
            .onSizeChanged { containerSize = it }
            .pointerInput(pageUrl, containerSize) {
                detectTapGestures(
                    onTap = { tap -> onTapAt(tap, containerSize) },
                    onDoubleTap = {
                        if (scale > baseScale + 0.1f) {
                            scale = baseScale
                            offset = Offset.Zero
                        } else {
                            scale = (baseScale * 2.1f).coerceAtMost(3.5f)
                        }
                    },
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
                            val newScale = (scale * zoomChange).coerceIn(0.6f, 3.5f)
                            scale = newScale
                            if (newScale > 1.05f) {
                                val maxX = (containerSize.width * (newScale - 1f)) / 2f
                                val maxY = (containerSize.height * (newScale - 1f)) / 2f
                                offset = Offset(
                                    x = (offset.x + panChange.x).coerceIn(-maxX, maxX),
                                    y = (offset.y + panChange.y).coerceIn(-maxY, maxY),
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
            },
    ) {
        val imageRequest = remember(pageUrl, retryTick, borderCrop) {
            ImageRequest.Builder(context)
                .data(pageUrl)
                .apply {
                    if (borderCrop) {
                        transformations(BorderCropTransformation())
                    }
                }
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
                    rotationZ = rotationDeg.toFloat()
                    translationX = offset.x
                    translationY = offset.y
                },
            loading = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = if (fillMaxSize) Modifier.fillMaxSize() else Modifier.fillMaxWidth().height(320.dp),
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            },
            error = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text(
                        text = "Page $pageNumber failed to load.",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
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
            },
        )
    }
}
