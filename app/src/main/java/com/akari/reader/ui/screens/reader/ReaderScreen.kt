package com.akari.reader.ui.screens.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.model.ColorFilterBlendMode
import com.akari.reader.data.model.ReaderFilterConfig
import com.akari.reader.data.model.ReadingMode
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReaderScreen(
    mangaId: Long,
    chapterId: Long,
    viewModel: ReaderViewModel,
    onBack: () -> Unit,
) {
    LaunchedEffect(mangaId, chapterId) {
        viewModel.openChapter(mangaId, chapterId)
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val chapter = state.currentChapter
    val manga = state.manga

    var showControls by remember { mutableStateOf(true) }
    var showModeSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showTranslateSheet by remember { mutableStateOf(false) }

    val pageModels: List<Any> = remember(chapter?.localArchivePath) {
        val path = chapter?.localArchivePath ?: return@remember emptyList()
        val target = File(path)
        when {
            target.exists() && target.isFile && target.extension.equals("json", ignoreCase = true) -> {
                runCatching {
                    Json.decodeFromString<List<String>>(target.readText())
                }.getOrDefault(emptyList())
            }
            target.exists() && target.isDirectory -> {
                target.listFiles()?.sortedBy { it.name }?.filter {
                    it.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp")
                }.orEmpty()
            }
            else -> emptyList()
        }
    }

    val totalPages = when {
        chapter == null -> 1
        chapter.textContent != null -> 1
        pageModels.isNotEmpty() -> pageModels.size
        else -> chapter.totalPages.coerceAtLeast(1)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0B0F)),
    ) {
        if (chapter == null || manga == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            when (state.effectiveReadingMode) {
                ReadingMode.NOVEL_TEXT -> {
                    NovelTextViewer(
                        chapter = chapter,
                        fontSizeSp = state.settings.novelFontSizeSp,
                        lineHeightMultiplier = state.settings.novelLineHeightMultiplier,
                        filterConfig = state.filterConfig,
                        onToggleControls = { showControls = !showControls },
                    )
                }

                ReadingMode.LONG_STRIP -> {
                    LongStripViewer(
                        chapter = chapter,
                        totalPages = totalPages,
                        pageModels = pageModels,
                        filterConfig = state.filterConfig,
                        onPageVisible = viewModel::setPage,
                        onToggleControls = { showControls = !showControls },
                    )
                }

                ReadingMode.VERTICAL -> {
                    val pagerState = rememberPagerState(
                        initialPage = state.currentPageIndex.coerceIn(0, totalPages - 1),
                        pageCount = { totalPages },
                    )
                    LaunchedEffect(chapter.id) {
                        pagerState.scrollToPage(state.currentPageIndex.coerceIn(0, totalPages - 1))
                    }
                    LaunchedEffect(pagerState) {
                        snapshotFlow { pagerState.currentPage }.collect { viewModel.setPage(it) }
                    }
                    VerticalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { pageIndex ->
                        ZoomableMangaPage(
                            chapter = chapter,
                            pageIndex = pageIndex,
                            totalPages = totalPages,
                            pageModel = pageModels.getOrNull(pageIndex),
                            filterConfig = state.filterConfig,
                            onTapCenter = { showControls = !showControls },
                            onTapLeft = { /* unused in vertical */ },
                            onTapRight = { /* unused in vertical */ },
                        )
                    }
                }

                ReadingMode.LEFT_TO_RIGHT, ReadingMode.RIGHT_TO_LEFT, ReadingMode.DEFAULT -> {
                    val isRtl = state.effectiveReadingMode == ReadingMode.RIGHT_TO_LEFT ||
                        state.effectiveReadingMode == ReadingMode.DEFAULT
                    val pagerState = rememberPagerState(
                        initialPage = state.currentPageIndex.coerceIn(0, totalPages - 1),
                        pageCount = { totalPages },
                    )
                    val scope = rememberCoroutineScope()

                    LaunchedEffect(chapter.id) {
                        pagerState.scrollToPage(state.currentPageIndex.coerceIn(0, totalPages - 1))
                    }
                    LaunchedEffect(pagerState) {
                        snapshotFlow { pagerState.currentPage }.collect { viewModel.setPage(it) }
                    }

                    HorizontalPager(
                        state = pagerState,
                        reverseLayout = isRtl,
                        modifier = Modifier.fillMaxSize(),
                    ) { pageIndex ->
                        ZoomableMangaPage(
                            chapter = chapter,
                            pageIndex = pageIndex,
                            totalPages = totalPages,
                            pageModel = pageModels.getOrNull(pageIndex),
                            filterConfig = state.filterConfig,
                            onTapCenter = { showControls = !showControls },
                            onTapLeft = {
                                val target = if (isRtl) pageIndex + 1 else pageIndex - 1
                                if (target in 0 until totalPages) {
                                    scope.launch { pagerState.animateScrollToPage(target) }
                                }
                            },
                            onTapRight = {
                                val target = if (isRtl) pageIndex - 1 else pageIndex + 1
                                if (target in 0 until totalPages) {
                                    scope.launch { pagerState.animateScrollToPage(target) }
                                }
                            },
                        )
                    }
                }
            }

            // Custom brightness + color tint overlay (mirrors Mihon ReaderContentOverlay)
            ReaderFilterOverlay(config = state.filterConfig)

            // Persistent compact page indicator
            if (state.settings.showPageNumber && state.effectiveReadingMode != ReadingMode.NOVEL_TEXT) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (showControls) 136.dp else 12.dp),
                ) {
                    Text(
                        text = "${state.currentPageIndex + 1} / $totalPages",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Top Bar overlay
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .statusBarsPadding()
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("reader_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close reader")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = manga.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = chapter.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = viewModel::toggleBookmark) {
                            Icon(
                                imageVector = if (chapter.bookmark) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Toggle bookmark",
                                tint = if (chapter.bookmark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Bottom Navigator + Action Bar
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            IconButton(
                                enabled = state.hasPrevChapter,
                                onClick = { viewModel.switchChapter(-1) },
                                modifier = Modifier.testTag("reader_prev_chapter_button"),
                            ) {
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous chapter")
                            }
                            if (totalPages > 1) {
                                Text(
                                    text = "${state.currentPageIndex + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                                Slider(
                                    value = state.currentPageIndex.toFloat(),
                                    onValueChange = { viewModel.setPage(it.toInt()) },
                                    valueRange = 0f..(totalPages - 1).toFloat(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp),
                                )
                                Text(
                                    text = "$totalPages",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            } else {
                                Text(
                                    text = chapter.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            IconButton(
                                enabled = state.hasNextChapter,
                                onClick = { viewModel.switchChapter(1) },
                                modifier = Modifier.testTag("reader_next_chapter_button"),
                            ) {
                                Icon(Icons.Rounded.ChevronRight, contentDescription = "Next chapter")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            IconButton(
                                onClick = { showModeSheet = true },
                                modifier = Modifier.testTag("reader_mode_button"),
                            ) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = "Reading mode")
                            }
                            IconButton(
                                onClick = { showFilterSheet = true },
                                modifier = Modifier.testTag("reader_filter_button"),
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = "Color filter and brightness")
                            }
                            IconButton(
                                onClick = { showTranslateSheet = true },
                                modifier = Modifier.testTag("reader_translate_button"),
                            ) {
                                Icon(Icons.Rounded.Translate, contentDescription = "Translate passage")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showModeSheet && chapter != null) {
        ModalBottomSheet(onDismissRequest = { showModeSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Reading mode", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadingMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.effectiveReadingMode == mode,
                            onClick = { viewModel.setReadingMode(mode) },
                            label = { Text(mode.label) },
                        )
                    }
                }
                if (state.effectiveReadingMode == ReadingMode.NOVEL_TEXT) {
                    Text(
                        "Novel font size: ${state.settings.novelFontSizeSp.toInt()} sp",
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Slider(
                        value = state.settings.novelFontSizeSp,
                        onValueChange = {
                            viewModel.setNovelTypography(it, state.settings.novelLineHeightMultiplier)
                        },
                        valueRange = 14f..28f,
                    )
                    Text(
                        "Line spacing: ${"%.2f".format(state.settings.novelLineHeightMultiplier)}x",
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Slider(
                        value = state.settings.novelLineHeightMultiplier,
                        onValueChange = {
                            viewModel.setNovelTypography(state.settings.novelFontSizeSp, it)
                        },
                        valueRange = 1.2f..2.1f,
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showFilterSheet) {
        val cfg = state.filterConfig
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Brightness6, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Custom brightness (${cfg.customBrightness})", style = MaterialTheme.typography.titleMedium)
                }
                Slider(
                    value = cfg.customBrightness.toFloat(),
                    onValueChange = { viewModel.setBrightness(it.toInt()) },
                    valueRange = -100f..100f,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Color tint filter", modifier = Modifier.weight(1f))
                    Switch(
                        checked = cfg.colorTintEnabled,
                        onCheckedChange = { viewModel.setColorTint(it) },
                    )
                }
                if (cfg.colorTintEnabled) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Warm Amber" to 0x38FFB74D,
                            "Sepia Paper" to 0x42D7CCC8,
                            "Night Indigo" to 0x3C3F51B5,
                            "Mint Soft" to 0x3080CBC4,
                        ).forEach { (label, argb) ->
                            FilterChip(
                                selected = cfg.colorTintArgb == argb,
                                onClick = { viewModel.setColorTint(true, argb = argb) },
                                label = { Text(label) },
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ColorFilterBlendMode.entries.forEach { blend ->
                            FilterChip(
                                selected = cfg.blendMode == blend,
                                onClick = { viewModel.setColorTint(true, blendMode = blend) },
                                label = { Text(blend.label) },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Grayscale", modifier = Modifier.weight(1f))
                    Switch(
                        checked = cfg.grayscale,
                        onCheckedChange = { g -> viewModel.updateFilter { it.copy(grayscale = g) } },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Invert colors", modifier = Modifier.weight(1f))
                    Switch(
                        checked = cfg.inverted,
                        onCheckedChange = { inv -> viewModel.updateFilter { it.copy(inverted = inv) } },
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showTranslateSheet && chapter != null) {
        val defaultText = remember(chapter.id, state.currentPageIndex) {
            chapter.textContent?.take(360)
                ?: "Page ${state.currentPageIndex + 1} of ${chapter.name}: \"The lantern signal still burns above Sector Nine.\""
        }
        var passage by remember(defaultText) { mutableStateOf(defaultText) }

        ModalBottomSheet(onDismissRequest = { showTranslateSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("AKARI Passage Translation", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (state.settings.aiConfig.enabled) {
                        "Target: ${state.settings.aiConfig.targetLanguage} • Style: ${state.settings.aiConfig.translationStyle}"
                    } else {
                        "Configure an optional HTTPS endpoint in More > AKARI AI Workspace to enable live translation."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = passage,
                    onValueChange = { passage = it },
                    label = { Text("Source passage") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { viewModel.translateCurrentPassage(passage) },
                    enabled = !state.isTranslating,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (state.isTranslating) "Translating..." else "Translate with AKARI AI")
                }
                state.translationResult?.let { result ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ZoomableMangaPage(
    chapter: ChapterEntity,
    pageIndex: Int,
    totalPages: Int,
    pageModel: Any?,
    filterConfig: ReaderFilterConfig,
    onTapCenter: () -> Unit,
    onTapLeft: () -> Unit,
    onTapRight: () -> Unit,
) {
    var scale by remember(chapter.id, pageIndex) { mutableFloatStateOf(1f) }
    var offsetX by remember(chapter.id, pageIndex) { mutableFloatStateOf(0f) }
    var offsetY by remember(chapter.id, pageIndex) { mutableFloatStateOf(0f) }

    val colorFilter = remember(filterConfig.grayscale, filterConfig.inverted) {
        buildImageColorFilter(filterConfig.grayscale, filterConfig.inverted)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(chapter.id, pageIndex) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.05f) {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            scale = 2f
                        }
                    },
                    onTap = { pos ->
                        val w = size.width.toFloat()
                        when {
                            pos.x < w * 0.28f -> onTapLeft()
                            pos.x > w * 0.72f -> onTapRight()
                            else -> onTapCenter()
                        }
                    },
                )
            }
            .pointerInput(chapter.id, pageIndex) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                    scale = newScale
                    if (newScale > 1.01f) {
                        offsetX += pan.x
                        offsetY += pan.y
                    } else {
                        offsetX = 0f
                        offsetY = 0f
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                },
            contentAlignment = Alignment.Center,
        ) {
            if (pageModel != null) {
                AsyncImage(
                    model = pageModel,
                    contentDescription = "${chapter.name} page ${pageIndex + 1}",
                    contentScale = ContentScale.Fit,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                IllustratedMangaPage(
                    chapter = chapter,
                    pageIndex = pageIndex,
                    totalPages = totalPages,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.68f)
                        .padding(12.dp),
                )
            }
        }
    }
}

@Composable
private fun LongStripViewer(
    chapter: ChapterEntity,
    totalPages: Int,
    pageModels: List<Any>,
    filterConfig: ReaderFilterConfig,
    onPageVisible: (Int) -> Unit,
    onToggleControls: () -> Unit,
) {
    val colorFilter = remember(filterConfig.grayscale, filterConfig.inverted) {
        buildImageColorFilter(filterConfig.grayscale, filterConfig.inverted)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleControls,
            ),
        contentPadding = PaddingValues(vertical = 8.dp),
    ) {
        itemsIndexed(List(totalPages) { it }) { idx, _ ->
            LaunchedEffect(idx) { onPageVisible(idx) }
            val model = pageModels.getOrNull(idx)
            if (model != null) {
                AsyncImage(
                    model = model,
                    contentDescription = "${chapter.name} strip ${idx + 1}",
                    contentScale = ContentScale.FillWidth,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                IllustratedMangaPage(
                    chapter = chapter,
                    pageIndex = idx,
                    totalPages = totalPages,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.62f)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun NovelTextViewer(
    chapter: ChapterEntity,
    fontSizeSp: Float,
    lineHeightMultiplier: Float,
    filterConfig: ReaderFilterConfig,
    onToggleControls: () -> Unit,
) {
    val bgColor = if (filterConfig.inverted) Color(0xFFF6F2EA) else Color(0xFF14151C)
    val textColor = if (filterConfig.inverted) Color(0xFF1C1B1F) else Color(0xFFE9E7F2)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .verticalScroll(rememberScrollState())
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleControls,
            )
            .padding(horizontal = 24.dp, vertical = 72.dp),
    ) {
        Text(
            text = chapter.name,
            style = MaterialTheme.typography.headlineSmall,
            color = textColor,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = chapter.textContent.orEmpty(),
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
            color = textColor,
        )
        Spacer(Modifier.height(72.dp))
    }
}

@Composable
private fun IllustratedMangaPage(
    chapter: ChapterEntity,
    pageIndex: Int,
    totalPages: Int,
    modifier: Modifier = Modifier,
) {
    val palette = when (chapter.artworkStyle) {
        "cyber" -> listOf(Color(0xFF1A1F3C), Color(0xFF3E2982), Color(0xFF56CCF2))
        "fantasy" -> listOf(Color(0xFF1D2C28), Color(0xFF315E4D), Color(0xFFF3B375))
        else -> listOf(Color(0xFF1E1E28), Color(0xFF363544), Color(0xFFC4B5FD))
    }
    val captions = listOf(
        "The sky above Sector Nine flickered like wet ink.",
        "\"Stay close to the lantern line. Don't look down.\"",
        "Footsteps echoed along the rain-slick catwalk.",
        "A faint chime answered from the sunken tower.",
        "\"We have three minutes before the gate seals.\"",
        "To be continued in the next chapter...",
    )

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF6F4EE),
        shadowElevation = 4.dp,
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
            ) {
                val w = size.width
                val h = size.height
                val gap = 10.dp.toPx()

                // Top wide panel
                val topH = h * 0.42f
                drawRoundRect(
                    brush = Brush.linearGradient(palette),
                    topLeft = Offset.Zero,
                    size = Size(w, topH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF121218),
                    topLeft = Offset.Zero,
                    size = Size(w, topH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx()),
                )
                // Sun/moon accent shifted by page index
                val orbX = w * (0.25f + ((pageIndex % 3) * 0.25f))
                drawCircle(
                    color = Color(0xFFFFD8A8).copy(alpha = 0.85f),
                    radius = topH * 0.22f,
                    center = Offset(orbX, topH * 0.36f),
                )

                // Middle split panels
                val midY = topH + gap
                val midH = h * 0.28f
                val leftW = w * (if (pageIndex % 2 == 0) 0.54f else 0.42f)
                val rightW = w - leftW - gap

                drawRoundRect(
                    color = palette[1].copy(alpha = 0.85f),
                    topLeft = Offset(0f, midY),
                    size = Size(leftW, midH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF121218),
                    topLeft = Offset(0f, midY),
                    size = Size(leftW, midH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx()),
                )

                drawRoundRect(
                    color = palette[0].copy(alpha = 0.9f),
                    topLeft = Offset(leftW + gap, midY),
                    size = Size(rightW, midH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF121218),
                    topLeft = Offset(leftW + gap, midY),
                    size = Size(rightW, midH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx()),
                )

                // Bottom wide panel
                val botY = midY + midH + gap
                val botH = (h - botY).coerceAtLeast(40f)
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(palette[0], palette[2].copy(alpha = 0.7f))),
                    topLeft = Offset(0f, botY),
                    size = Size(w, botH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF121218),
                    topLeft = Offset(0f, botY),
                    size = Size(w, botH),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx()),
                )
            }

            // Dialogue speech bubble
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 28.dp),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = captions[pageIndex % captions.size],
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF16151D),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${chapter.name} • Panel ${pageIndex + 1}/$totalPages",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6B687A),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderFilterOverlay(config: ReaderFilterConfig) {
    val brightness = config.customBrightness
    if (brightness != 0) {
        val alpha = (abs(brightness) / 100f) * 0.72f
        val overlayColor = if (brightness < 0) Color.Black.copy(alpha = alpha) else Color.White.copy(alpha = alpha * 0.45f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(overlayColor),
        )
    }

    if (config.colorTintEnabled) {
        val tintColor = Color(config.colorTintArgb)
        val blend = when (config.blendMode) {
            ColorFilterBlendMode.DEFAULT -> BlendMode.SrcOver
            ColorFilterBlendMode.MULTIPLY -> BlendMode.Multiply
            ColorFilterBlendMode.SCREEN -> BlendMode.Screen
            ColorFilterBlendMode.OVERLAY -> BlendMode.Overlay
            ColorFilterBlendMode.LIGHTEN -> BlendMode.Lighten
            ColorFilterBlendMode.DARKEN -> BlendMode.Darken
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = tintColor, blendMode = blend)
        }
    }
}

private fun buildImageColorFilter(grayscale: Boolean, inverted: Boolean): ColorFilter? {
    if (!grayscale && !inverted) return null
    val matrix = ColorMatrix()
    if (grayscale) {
        matrix.setToSaturation(0f)
    }
    if (inverted) {
        val inv = ColorMatrix(
            floatArrayOf(
                -1f, 0f, 0f, 0f, 255f,
                0f, -1f, 0f, 0f, 255f,
                0f, 0f, -1f, 0f, 255f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        matrix.timesAssign(inv)
    }
    return ColorFilter.colorMatrix(matrix)
}
