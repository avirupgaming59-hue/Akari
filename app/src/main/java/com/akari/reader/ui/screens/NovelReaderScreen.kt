package com.akari.reader.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.NovelFontFamily
import com.akari.reader.core.model.NovelPreferences
import com.akari.reader.core.model.NovelReadingLayout
import com.akari.reader.core.model.NovelSurfaceTheme
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.data.local.TitleReaderOverrideEntity
import com.akari.reader.ui.theme.JakartaSansBodyFamily
import com.akari.reader.ui.theme.NewsreaderSerifFamily
import com.akari.reader.ui.theme.NotoBengaliFamily
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel
import com.akari.reader.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Locale

private data class NovelPageSlice(
    val startParagraphIdx: Int,
    val paragraphs: List<Pair<Int, String>>,
)

@kotlin.OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun NovelReaderScreen(
    mediaId: String,
    chapterId: String,
    readerPreferences: ReaderPreferences,
    onUpdateTypography: (Float, Float) -> Unit,
    onUpdateLayoutAndFont: (Int, NovelFontFamily, Boolean) -> Unit,
    onUpdateSurface: (NovelSurfaceTheme) -> Unit,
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
    val bookmarks by readerViewModel.bookmarks.collectAsStateWithLifecycle()
    val aiOverlayState by aiViewModel.readerOverlayState.collectAsStateWithLifecycle()
    val targetLang by aiViewModel.targetLanguage.collectAsStateWithLifecycle()
    val globalNovelPrefs by readerViewModel.novelPreferences.collectAsStateWithLifecycle()
    val titleOverride by readerViewModel.titleOverride.collectAsStateWithLifecycle()

    val effectivePrefs = remember(globalNovelPrefs, readerPreferences, titleOverride) {
        val ov = titleOverride
        if (ov?.useCustom == true) {
            globalNovelPrefs.copy(
                readingLayout = runCatching { NovelReadingLayout.valueOf(ov.novelLayout) }.getOrDefault(globalNovelPrefs.readingLayout),
                fontSizeSp = ov.novelFontSizeSp,
                lineHeightMultiplier = ov.novelLineHeight,
                horizontalMarginDp = ov.novelMarginDp,
                paragraphSpacingDp = ov.novelParagraphSpacingDp,
                firstLineIndentDp = ov.novelFirstLineIndentDp,
                fontFamily = runCatching { NovelFontFamily.valueOf(ov.novelFontFamily) }.getOrDefault(globalNovelPrefs.fontFamily),
                justifyText = ov.novelJustify,
                surfaceTheme = runCatching { NovelSurfaceTheme.valueOf(ov.novelSurface) }.getOrDefault(globalNovelPrefs.surfaceTheme),
                customBgArgb = ov.novelCustomBgArgb,
                customTextArgb = ov.novelCustomTextArgb,
            )
        } else {
            globalNovelPrefs
        }
    }

    val currentIndex = chapters.indexOfFirst { it.id == chapterId }
    val currentChapter = chapters.getOrNull(currentIndex)
    val paragraphs = remember(currentChapter?.textContent) {
        currentChapter?.textContent
            ?.split(Regex("\n{2,}"))
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
    }
    val wordCount = remember(currentChapter?.textContent) {
        currentChapter?.textContent
            ?.split(Regex("\\s+"))
            ?.count { it.isNotBlank() } ?: 0
    }
    val estMinutes = remember(currentChapter?.estimatedReadMinutes, wordCount) {
        val stored = currentChapter?.estimatedReadMinutes ?: 0
        if (stored > 0) stored else (wordCount / 220).coerceAtLeast(if (wordCount > 0) 1 else 0)
    }

    val listState = rememberLazyListState()
    var showTypographySheet by remember { mutableStateOf(false) }
    var showChaptersSheet by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var selectedParagraphIndex by remember { mutableIntStateOf(-1) }
    var selectedParagraphText by remember { mutableStateOf<String?>(null) }
    var glossarySource by remember { mutableStateOf("") }
    var glossaryTarget by remember { mutableStateOf("") }
    var restoredForChapterId by remember { mutableStateOf<String?>(null) }
    var pendingBookmarkJumpParagraph by remember { mutableStateOf<Int?>(null) }
    var autoScrollRunning by remember(effectivePrefs.autoScrollEnabled) {
        mutableStateOf(effectivePrefs.autoScrollEnabled)
    }

    val charsPerPageBudget = remember(effectivePrefs.fontSizeSp, effectivePrefs.lineHeightMultiplier, effectivePrefs.readingLayout) {
        val fontFactor = (18f / effectivePrefs.fontSizeSp.coerceIn(13f, 28f))
        val baseChars = if (effectivePrefs.readingLayout == NovelReadingLayout.DOUBLE_PAGE) 720f else 1100f
        (baseChars * fontFactor).toInt().coerceIn(360, 1800)
    }

    val novelPages = remember(paragraphs, charsPerPageBudget) {
        paginateNovelParagraphs(paragraphs, charsPerPageBudget)
    }
    val pagerState = rememberPagerState(pageCount = {
        if (effectivePrefs.readingLayout == NovelReadingLayout.DOUBLE_PAGE) {
            ((novelPages.size + 1) / 2).coerceAtLeast(1)
        } else {
            novelPages.size.coerceAtLeast(1)
        }
    })

    DisposableEffect(effectivePrefs.keepScreenAwake, activity) {
        val window = activity?.window
        if (effectivePrefs.keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(autoScrollRunning, effectivePrefs.autoScrollSpeedWpm, effectivePrefs.readingLayout) {
        if (autoScrollRunning && effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
            val pxPerTick = (effectivePrefs.autoScrollSpeedWpm / 220f) * 2.4f
            while (autoScrollRunning) {
                listState.scrollBy(pxPerTick)
                delay(32L)
            }
        }
    }

    LaunchedEffect(currentChapter?.id, paragraphs.size, effectivePrefs.readingLayout, novelPages.size) {
        val ch = currentChapter ?: return@LaunchedEffect
        if (paragraphs.isNotEmpty() && restoredForChapterId != ch.id) {
            val targetPara = (pendingBookmarkJumpParagraph ?: ch.lastPosition.toInt()).coerceIn(0, paragraphs.lastIndex)
            pendingBookmarkJumpParagraph = null
            if (effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
                if (targetPara > 0) listState.scrollToItem(targetPara)
            } else {
                val pageIdx = novelPages.indexOfFirst { slice ->
                    slice.paragraphs.any { it.first >= targetPara }
                }.coerceAtLeast(0)
                val targetPagerPage = if (effectivePrefs.readingLayout == NovelReadingLayout.DOUBLE_PAGE) {
                    (pageIdx / 2).coerceIn(0, pagerState.pageCount - 1)
                } else {
                    pageIdx.coerceIn(0, pagerState.pageCount - 1)
                }
                pagerState.scrollToPage(targetPagerPage)
            }
            restoredForChapterId = ch.id
            media?.let { m ->
                readerViewModel.recordProgress(m, ch, targetPara.toLong(), ch.title)
            }
        }
    }

    LaunchedEffect(currentChapter?.id, effectivePrefs.readingLayout, novelPages.size) {
        val chId = currentChapter?.id ?: return@LaunchedEffect
        if (paragraphs.isEmpty()) return@LaunchedEffect
        if (effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
            snapshotFlow { listState.firstVisibleItemIndex }
                .distinctUntilChanged()
                .debounce(500)
                .collect { visibleIdx ->
                    if (restoredForChapterId == chId) {
                        readerViewModel.saveChapterPosition(chId, visibleIdx.toLong())
                    }
                }
        } else {
            snapshotFlow { pagerState.currentPage }
                .distinctUntilChanged()
                .debounce(500)
                .collect { pageIdx ->
                    if (restoredForChapterId == chId) {
                        val sliceIdx = if (effectivePrefs.readingLayout == NovelReadingLayout.DOUBLE_PAGE) pageIdx * 2 else pageIdx
                        val paraIdx = novelPages.getOrNull(sliceIdx)?.startParagraphIdx ?: 0
                        readerViewModel.saveChapterPosition(chId, paraIdx.toLong())
                    }
                }
        }
    }

    val progressFraction by remember(paragraphs.size, effectivePrefs.readingLayout, novelPages.size) {
        derivedStateOf {
            if (paragraphs.isEmpty()) {
                0f
            } else if (effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
                ((listState.firstVisibleItemIndex + 1).toFloat() / paragraphs.size.toFloat()).coerceIn(0f, 1f)
            } else {
                ((pagerState.currentPage + 1).toFloat() / pagerState.pageCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            }
        }
    }

    val (surfaceColor, textColor) = when (effectivePrefs.surfaceTheme) {
        NovelSurfaceTheme.FOLLOW_APP -> MaterialTheme.colorScheme.background to MaterialTheme.colorScheme.onBackground
        NovelSurfaceTheme.PAPER_LIGHT -> Color(0xFFFAF6EE) to Color(0xFF1D1B18)
        NovelSurfaceTheme.WARM_SEPIA -> Color(0xFFF3E7D3) to Color(0xFF3E2D1C)
        NovelSurfaceTheme.DARK_INK -> Color(0xFF13151B) to Color(0xFFE7E9EF)
        NovelSurfaceTheme.AMOLED_BLACK -> Color(0xFF000000) to Color(0xFFEFF1F5)
        NovelSurfaceTheme.CUSTOM -> Color(effectivePrefs.customBgArgb.toInt()) to Color(effectivePrefs.customTextArgb.toInt())
    }

    val activeFontFamily = when (effectivePrefs.fontFamily) {
        NovelFontFamily.SERIF -> NewsreaderSerifFamily
        NovelFontFamily.SANS -> JakartaSansBodyFamily
        NovelFontFamily.BENGALI -> NotoBengaliFamily
        NovelFontFamily.MONO -> FontFamily.Monospace
    }

    fun applyNovelSetting(update: (NovelPreferences) -> NovelPreferences) {
        val ov = titleOverride
        if (ov?.useCustom == true) {
            val next = update(effectivePrefs)
            readerViewModel.saveTitleOverride(
                ov.copy(
                    useCustom = true,
                    novelLayout = next.readingLayout.name,
                    novelFontSizeSp = next.fontSizeSp,
                    novelLineHeight = next.lineHeightMultiplier,
                    novelMarginDp = next.horizontalMarginDp,
                    novelParagraphSpacingDp = next.paragraphSpacingDp,
                    novelFirstLineIndentDp = next.firstLineIndentDp,
                    novelFontFamily = next.fontFamily.name,
                    novelJustify = next.justifyText,
                    novelSurface = next.surfaceTheme.name,
                    novelCustomBgArgb = next.customBgArgb,
                    novelCustomTextArgb = next.customTextArgb,
                ),
            )
        } else {
            readerViewModel.updateNovelPreferences(update)
        }
    }

    Scaffold(
        containerColor = surfaceColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor,
                    titleContentColor = textColor,
                    navigationIconContentColor = textColor,
                    actionIconContentColor = textColor,
                ),
                title = {
                    Column {
                        Text(
                            text = media?.title ?: "Novel Reader",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val subtitle = buildString {
                            append(currentChapter?.title.orEmpty())
                            if (effectivePrefs.showReadingStats && wordCount > 0) {
                                append(" • ${wordCount}w • ~${estMinutes}m")
                            }
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("novel_reader_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
                        IconButton(
                            onClick = { autoScrollRunning = !autoScrollRunning },
                            modifier = Modifier.testTag("novel_autoscroll_toggle"),
                        ) {
                            Icon(
                                if (autoScrollRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (autoScrollRunning) "Pause auto-scroll" else "Start auto-scroll",
                            )
                        }
                    }
                    IconButton(
                        onClick = { showChaptersSheet = true },
                        modifier = Modifier.testTag("novel_chapters_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Chapters")
                    }
                    IconButton(
                        onClick = { showBookmarksSheet = true },
                        modifier = Modifier.testTag("novel_bookmarks_button"),
                    ) {
                        Icon(Icons.Filled.Bookmarks, contentDescription = "Bookmarks (${bookmarks.size})")
                    }
                    IconButton(
                        onClick = { showTypographySheet = true },
                        modifier = Modifier.testTag("novel_typography_button"),
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = "Typography & Reading Surface")
                    }
                    IconButton(
                        onClick = {
                            val startIdx = if (effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
                                listState.firstVisibleItemIndex.coerceAtLeast(0)
                            } else {
                                novelPages.getOrNull(pagerState.currentPage)?.startParagraphIdx ?: 0
                            }
                            val excerpt = paragraphs.drop(startIdx).take(4).joinToString("\n\n")
                            if (excerpt.isNotBlank()) {
                                selectedParagraphIndex = startIdx
                                selectedParagraphText = excerpt
                                aiViewModel.runTextTranslation(excerpt, forReaderOverlay = true)
                            }
                        },
                        modifier = Modifier.testTag("novel_translate_chapter_button"),
                    ) {
                        Icon(Icons.Filled.Translate, contentDescription = "AI Translate Section")
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                color = surfaceColor,
                tonalElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                ) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        IconButton(
                            enabled = currentIndex > 0,
                            onClick = { chapters.getOrNull(currentIndex - 1)?.let { onNavigateChapter(it.id) } },
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous chapter", tint = textColor)
                        }
                        val posLabel = if (paragraphs.isEmpty()) {
                            "No text"
                        } else if (effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
                            "Ch ${currentIndex + 1}/${chapters.size.coerceAtLeast(1)} • ${(progressFraction * 100).toInt()}% • Tap paragraph"
                        } else {
                            "Ch ${currentIndex + 1}/${chapters.size.coerceAtLeast(1)} • Page ${pagerState.currentPage + 1}/${pagerState.pageCount}"
                        }
                        Text(
                            text = posLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(
                            enabled = currentIndex in 0 until chapters.lastIndex,
                            onClick = { chapters.getOrNull(currentIndex + 1)?.let { onNavigateChapter(it.id) } },
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next chapter", tint = textColor)
                        }
                    }
                }
            }
        },
    ) { padding ->
        if (currentChapter == null || paragraphs.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceColor)
                    .padding(padding)
                    .padding(24.dp),
            ) {
                Text(
                    text = if (chapters.isEmpty()) "Loading novel chapters…" else "This chapter has no text content.",
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        } else if (effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = effectivePrefs.horizontalMarginDp.dp,
                    end = effectivePrefs.horizontalMarginDp.dp,
                    top = padding.calculateTopPadding() + 14.dp,
                    bottom = padding.calculateBottomPadding() + 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(effectivePrefs.paragraphSpacingDp.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceColor),
            ) {
                item {
                    Text(
                        text = currentChapter.title,
                        color = textColor,
                        style = TextStyle(
                            fontFamily = activeFontFamily,
                            fontSize = (effectivePrefs.fontSizeSp + 4f).sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                itemsIndexed(paragraphs) { idx, paragraph ->
                    NovelParagraphRow(
                        paragraphIndex = idx,
                        paragraph = paragraph,
                        isBookmarked = bookmarks.any { it.chapterId == chapterId && it.paragraphIndex == idx },
                        textColor = textColor,
                        activeFontFamily = activeFontFamily,
                        prefs = effectivePrefs,
                        onSelect = {
                            selectedParagraphIndex = idx
                            selectedParagraphText = paragraph
                            aiViewModel.runTextTranslation(paragraph, forReaderOverlay = true)
                        },
                    )
                }
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceColor)
                    .padding(padding),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { pagerPage ->
                    val isDouble = effectivePrefs.readingLayout == NovelReadingLayout.DOUBLE_PAGE && maxWidth >= 560.dp
                    if (isDouble) {
                        val leftSlice = novelPages.getOrNull(pagerPage * 2)
                        val rightSlice = novelPages.getOrNull(pagerPage * 2 + 1)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = effectivePrefs.horizontalMarginDp.dp, vertical = 14.dp),
                        ) {
                            NovelSliceColumn(
                                slice = leftSlice,
                                showChapterHeader = pagerPage == 0,
                                chapterTitle = currentChapter.title,
                                chapterId = chapterId,
                                bookmarks = bookmarks,
                                textColor = textColor,
                                activeFontFamily = activeFontFamily,
                                prefs = effectivePrefs,
                                onSelectParagraph = { idx, text ->
                                    selectedParagraphIndex = idx
                                    selectedParagraphText = text
                                    aiViewModel.runTextTranslation(text, forReaderOverlay = true)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            NovelSliceColumn(
                                slice = rightSlice,
                                showChapterHeader = false,
                                chapterTitle = currentChapter.title,
                                chapterId = chapterId,
                                bookmarks = bookmarks,
                                textColor = textColor,
                                activeFontFamily = activeFontFamily,
                                prefs = effectivePrefs,
                                onSelectParagraph = { idx, text ->
                                    selectedParagraphIndex = idx
                                    selectedParagraphText = text
                                    aiViewModel.runTextTranslation(text, forReaderOverlay = true)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    } else {
                        val sliceIndex = if (effectivePrefs.readingLayout == NovelReadingLayout.DOUBLE_PAGE) {
                            (pagerPage * 2).coerceIn(0, (novelPages.size - 1).coerceAtLeast(0))
                        } else {
                            pagerPage
                        }
                        val slice = novelPages.getOrNull(sliceIndex)
                        NovelSliceColumn(
                            slice = slice,
                            showChapterHeader = pagerPage == 0,
                            chapterTitle = currentChapter.title,
                            chapterId = chapterId,
                            bookmarks = bookmarks,
                            textColor = textColor,
                            activeFontFamily = activeFontFamily,
                            prefs = effectivePrefs,
                            onSelectParagraph = { idx, text ->
                                selectedParagraphIndex = idx
                                selectedParagraphText = text
                                aiViewModel.runTextTranslation(text, forReaderOverlay = true)
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = effectivePrefs.horizontalMarginDp.dp, vertical = 14.dp),
                        )
                    }
                }

                if (effectivePrefs.tapToTurnPages) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxHeight()
                            .fillMaxWidth(0.14f)
                            .clickable {
                                val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                scope.launch { pagerState.animateScrollToPage(prev) }
                            },
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .fillMaxWidth(0.14f)
                            .clickable {
                                val next = (pagerState.currentPage + 1).coerceAtMost(pagerState.pageCount - 1)
                                scope.launch { pagerState.animateScrollToPage(next) }
                            },
                    )
                }
            }
        }
    }

    if (showChaptersSheet) {
        ModalBottomSheet(onDismissRequest = { showChaptersSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Text("Chapters (${chapters.size})", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    modifier = Modifier.height(380.dp),
                ) {
                    items(chapters, key = { it.id }) { ch ->
                        val isCurrent = ch.id == chapterId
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
                                    showChaptersSheet = false
                                    if (!isCurrent) onNavigateChapter(ch.id)
                                },
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                            ) {
                                Text(
                                    text = ch.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = if (isCurrent) {
                                        "Reading"
                                    } else if (ch.isRead) {
                                        "Read"
                                    } else {
                                        ""
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBookmarksSheet) {
        ModalBottomSheet(onDismissRequest = { showBookmarksSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Bookmarks (${bookmarks.size})", style = MaterialTheme.typography.titleLarge)
                    val curCh = currentChapter
                    val curPara = if (effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
                        listState.firstVisibleItemIndex.coerceIn(0, paragraphs.lastIndex.coerceAtLeast(0))
                    } else {
                        (novelPages.getOrNull(pagerState.currentPage)?.startParagraphIdx ?: 0).coerceIn(0, paragraphs.lastIndex.coerceAtLeast(0))
                    }
                    if (curCh != null && paragraphs.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                readerViewModel.addBookmark(
                                    mediaId = mediaId,
                                    chapterId = curCh.id,
                                    chapterTitle = curCh.title,
                                    paragraphIndex = curPara,
                                    excerpt = paragraphs.getOrNull(curPara).orEmpty(),
                                )
                            },
                            modifier = Modifier.testTag("novel_quick_bookmark_button"),
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Bookmark Current")
                        }
                    }
                }
                if (bookmarks.isEmpty()) {
                    Text(
                        text = "No bookmarks yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 28.dp),
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        modifier = Modifier.height(340.dp),
                    ) {
                        items(bookmarks, key = { it.id }) { bm ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showBookmarksSheet = false
                                        if (bm.chapterId == chapterId && effectivePrefs.readingLayout == NovelReadingLayout.CONTINUOUS_SCROLL) {
                                            scope.launch { listState.animateScrollToItem(bm.paragraphIndex.coerceAtLeast(0)) }
                                        } else {
                                            pendingBookmarkJumpParagraph = bm.paragraphIndex
                                            restoredForChapterId = null
                                            if (bm.chapterId != chapterId) onNavigateChapter(bm.chapterId)
                                        }
                                    },
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${bm.chapterTitle} • ¶${bm.paragraphIndex + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = bm.excerpt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(onClick = { readerViewModel.deleteBookmark(bm.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete bookmark")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTypographySheet) {
        val currentOverride = titleOverride ?: TitleReaderOverrideEntity(
            mediaId = mediaId,
            novelFontSizeSp = effectivePrefs.fontSizeSp,
            novelLineHeight = effectivePrefs.lineHeightMultiplier,
            novelMarginDp = effectivePrefs.horizontalMarginDp,
            novelParagraphSpacingDp = effectivePrefs.paragraphSpacingDp,
            novelFirstLineIndentDp = effectivePrefs.firstLineIndentDp,
            novelFontFamily = effectivePrefs.fontFamily.name,
            novelJustify = effectivePrefs.justifyText,
            novelLayout = effectivePrefs.readingLayout.name,
            novelSurface = effectivePrefs.surfaceTheme.name,
            novelCustomBgArgb = effectivePrefs.customBgArgb,
            novelCustomTextArgb = effectivePrefs.customTextArgb,
        )
        ModalBottomSheet(onDismissRequest = { showTypographySheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Novel Display & Typography", style = MaterialTheme.typography.titleLarge)
                    TextButton(
                        onClick = {
                            if (titleOverride?.useCustom == true) {
                                readerViewModel.deleteTitleOverride(mediaId)
                            } else {
                                readerViewModel.resetNovelPreferences()
                            }
                        },
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Reset")
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Custom settings for this novel", style = MaterialTheme.typography.titleMedium)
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

                Text("Reading Layout", style = MaterialTheme.typography.titleMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    NovelReadingLayout.entries.forEach { layout ->
                        FilterChip(
                            selected = effectivePrefs.readingLayout == layout,
                            onClick = { applyNovelSetting { it.copy(readingLayout = layout) } },
                            label = { Text(layout.label) },
                        )
                    }
                }

                Text("Font Family (Unicode & Bengali)", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NovelFontFamily.entries) { ff ->
                        val label = when (ff) {
                            NovelFontFamily.SERIF -> "Newsreader"
                            NovelFontFamily.SANS -> "Jakarta Sans"
                            NovelFontFamily.BENGALI -> "Noto Bengali"
                            NovelFontFamily.MONO -> "Monospace"
                        }
                        FilterChip(
                            selected = effectivePrefs.fontFamily == ff,
                            onClick = {
                                applyNovelSetting { it.copy(fontFamily = ff) }
                                onUpdateLayoutAndFont(effectivePrefs.horizontalMarginDp, ff, effectivePrefs.justifyText)
                            },
                            label = { Text(label) },
                        )
                    }
                }

                Text("Font Size: ${effectivePrefs.fontSizeSp.toInt()}sp")
                Slider(
                    value = effectivePrefs.fontSizeSp,
                    onValueChange = { sz ->
                        applyNovelSetting { it.copy(fontSizeSp = sz) }
                        onUpdateTypography(sz, effectivePrefs.lineHeightMultiplier)
                    },
                    valueRange = 13f..28f,
                )

                Text("Line Spacing: ${String.format(Locale.getDefault(), "%.1f", effectivePrefs.lineHeightMultiplier)}x")
                Slider(
                    value = effectivePrefs.lineHeightMultiplier,
                    onValueChange = { lh ->
                        applyNovelSetting { it.copy(lineHeightMultiplier = lh) }
                        onUpdateTypography(effectivePrefs.fontSizeSp, lh)
                    },
                    valueRange = 1.2f..2.2f,
                )

                Text("Paragraph Spacing: ${effectivePrefs.paragraphSpacingDp}dp")
                Slider(
                    value = effectivePrefs.paragraphSpacingDp.toFloat(),
                    onValueChange = { ps -> applyNovelSetting { it.copy(paragraphSpacingDp = ps.toInt()) } },
                    valueRange = 4f..32f,
                )

                Text("First-Line Indent: ${effectivePrefs.firstLineIndentDp}dp")
                Slider(
                    value = effectivePrefs.firstLineIndentDp.toFloat(),
                    onValueChange = { ind -> applyNovelSetting { it.copy(firstLineIndentDp = ind.toInt()) } },
                    valueRange = 0f..32f,
                )

                Text("Horizontal Margin: ${effectivePrefs.horizontalMarginDp}dp")
                Slider(
                    value = effectivePrefs.horizontalMarginDp.toFloat(),
                    onValueChange = { mg ->
                        applyNovelSetting { it.copy(horizontalMarginDp = mg.toInt()) }
                        onUpdateLayoutAndFont(mg.toInt(), effectivePrefs.fontFamily, effectivePrefs.justifyText)
                    },
                    valueRange = 10f..44f,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !effectivePrefs.justifyText,
                        onClick = {
                            applyNovelSetting { it.copy(justifyText = false) }
                            onUpdateLayoutAndFont(effectivePrefs.horizontalMarginDp, effectivePrefs.fontFamily, false)
                        },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, contentDescription = null) },
                        label = { Text("Left Align") },
                    )
                    FilterChip(
                        selected = effectivePrefs.justifyText,
                        onClick = {
                            applyNovelSetting { it.copy(justifyText = true) }
                            onUpdateLayoutAndFont(effectivePrefs.horizontalMarginDp, effectivePrefs.fontFamily, true)
                        },
                        leadingIcon = { Icon(Icons.Filled.FormatAlignJustify, contentDescription = null) },
                        label = { Text("Justify") },
                    )
                }

                Text("Paper Surface", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NovelSurfaceTheme.entries) { theme ->
                        FilterChip(
                            selected = effectivePrefs.surfaceTheme == theme,
                            onClick = {
                                applyNovelSetting { it.copy(surfaceTheme = theme) }
                                onUpdateSurface(theme)
                            },
                            label = { Text(theme.name.replace('_', ' ')) },
                        )
                    }
                }

                if (effectivePrefs.surfaceTheme == NovelSurfaceTheme.CUSTOM) {
                    Text("Custom Surface & Text Palette", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(
                            0xFFFAF6EEL to 0xFF1D1B18L,
                            0xFFEEE8D5L to 0xFF073642L,
                            0xFFE8F4EAL to 0xFF132A19L,
                            0xFF181A20L to 0xFFEAECEFL,
                            0xFF0B0E14L to 0xFFD9E1F2L,
                        ).forEach { (bgArgb, fgArgb) ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(com.akari.reader.ui.theme.AkariDesignContract.SquareContainerShape)
                                    .background(Color(bgArgb.toInt()))
                                    .border(
                                        width = if (effectivePrefs.customBgArgb == bgArgb) 2.dp else 1.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = com.akari.reader.ui.theme.AkariDesignContract.SquareContainerShape,
                                    )
                                    .clickable {
                                        applyNovelSetting {
                                            it.copy(customBgArgb = bgArgb, customTextArgb = fgArgb)
                                        }
                                    },
                            )
                        }
                    }
                }

                Text("Auto-Scroll Speed: ${effectivePrefs.autoScrollSpeedWpm} WPM")
                Slider(
                    value = effectivePrefs.autoScrollSpeedWpm.toFloat(),
                    onValueChange = { wpm -> readerViewModel.updateNovelPreferences { it.copy(autoScrollSpeedWpm = wpm.toInt()) } },
                    valueRange = 100f..600f,
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Tap Edges to Turn Pages")
                    Switch(
                        checked = effectivePrefs.tapToTurnPages,
                        onCheckedChange = { v -> readerViewModel.updateNovelPreferences { it.copy(tapToTurnPages = v) } },
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Keep Screen Awake")
                    Switch(
                        checked = effectivePrefs.keepScreenAwake,
                        onCheckedChange = { v -> readerViewModel.updateNovelPreferences { it.copy(keepScreenAwake = v) } },
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (selectedParagraphText != null) {
        ModalBottomSheet(
            onDismissRequest = {
                selectedParagraphText = null
                selectedParagraphIndex = -1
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
                    Text("Paragraph Tools ($targetLang)", style = MaterialTheme.typography.titleLarge)
                    val curCh = currentChapter
                    if (curCh != null && selectedParagraphIndex >= 0) {
                        OutlinedButton(
                            onClick = {
                                readerViewModel.addBookmark(
                                    mediaId = mediaId,
                                    chapterId = curCh.id,
                                    chapterTitle = curCh.title,
                                    paragraphIndex = selectedParagraphIndex,
                                    excerpt = selectedParagraphText.orEmpty(),
                                )
                            },
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Bookmark")
                        }
                    }
                }

                when (val state = aiOverlayState) {
                    is AiUiState.Loading -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            OutlinedButton(onClick = { aiViewModel.stopTranslation(forReaderOverlay = true) }) {
                                Icon(Icons.Filled.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Stop")
                            }
                        }
                    }
                    is AiUiState.Streaming -> {
                        Text(state.text, style = MaterialTheme.typography.bodyLarge)
                        OutlinedButton(onClick = { aiViewModel.stopTranslation(forReaderOverlay = true) }) {
                            Icon(Icons.Filled.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Stop")
                        }
                    }
                    is AiUiState.Success -> {
                        Text(state.text, style = MaterialTheme.typography.bodyLarge)
                        OutlinedButton(onClick = { aiViewModel.retryTranslation(forReaderOverlay = true) }) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Retry Fresh")
                        }
                    }
                    is AiUiState.Error -> {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = { aiViewModel.retryTranslation(forReaderOverlay = true) }) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Retry")
                        }
                    }
                    AiUiState.Idle -> Unit
                }

                Text("Save Term to Glossary", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = glossarySource,
                        onValueChange = { glossarySource = it },
                        label = { Text("Original term") },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = glossaryTarget,
                        onValueChange = { glossaryTarget = it },
                        label = { Text("Translation") },
                        modifier = Modifier.weight(1f),
                    )
                }
                Button(
                    onClick = {
                        aiViewModel.saveGlossaryEntry(glossarySource, glossaryTarget, targetLang, "")
                        glossarySource = ""
                        glossaryTarget = ""
                    },
                    enabled = glossarySource.isNotBlank() && glossaryTarget.isNotBlank(),
                ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text("Save Glossary Term")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun NovelSliceColumn(
    slice: NovelPageSlice?,
    showChapterHeader: Boolean,
    chapterTitle: String,
    chapterId: String,
    bookmarks: List<com.akari.reader.data.local.BookmarkEntity>,
    textColor: Color,
    activeFontFamily: FontFamily,
    prefs: NovelPreferences,
    onSelectParagraph: (Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(prefs.paragraphSpacingDp.dp),
        modifier = modifier.verticalScroll(rememberScrollState()),
    ) {
        if (showChapterHeader) {
            Text(
                text = chapterTitle,
                color = textColor,
                style = TextStyle(
                    fontFamily = activeFontFamily,
                    fontSize = (prefs.fontSizeSp + 4f).sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        slice?.paragraphs.orEmpty().forEach { (idx, paragraph) ->
            NovelParagraphRow(
                paragraphIndex = idx,
                paragraph = paragraph,
                isBookmarked = bookmarks.any { it.chapterId == chapterId && it.paragraphIndex == idx },
                textColor = textColor,
                activeFontFamily = activeFontFamily,
                prefs = prefs,
                onSelect = { onSelectParagraph(idx, paragraph) },
            )
        }
    }
}

@Composable
private fun NovelParagraphRow(
    paragraphIndex: Int,
    paragraph: String,
    isBookmarked: Boolean,
    textColor: Color,
    activeFontFamily: FontFamily,
    prefs: NovelPreferences,
    onSelect: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (isBookmarked) {
            Icon(
                imageVector = Icons.Filled.Bookmark,
                contentDescription = "Bookmarked paragraph",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(16.dp),
            )
        }
        Text(
            text = paragraph,
            color = textColor,
            textAlign = if (prefs.justifyText) TextAlign.Justify else TextAlign.Start,
            style = TextStyle(
                fontFamily = activeFontFamily,
                fontSize = prefs.fontSizeSp.sp,
                lineHeight = (prefs.fontSizeSp * prefs.lineHeightMultiplier).sp,
                textIndent = if (prefs.firstLineIndentDp > 0) TextIndent(firstLine = prefs.firstLineIndentDp.sp) else TextIndent.None,
            ),
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onSelect)
                .testTag("novel_paragraph_$paragraphIndex"),
        )
    }
}

private fun paginateNovelParagraphs(paragraphs: List<String>, charsPerPage: Int): List<NovelPageSlice> {
    if (paragraphs.isEmpty()) return emptyList()
    val result = mutableListOf<NovelPageSlice>()
    var currentBatch = mutableListOf<Pair<Int, String>>()
    var currentChars = 0
    for ((idx, text) in paragraphs.withIndex()) {
        if (currentBatch.isNotEmpty() && currentChars + text.length > charsPerPage) {
            result.add(NovelPageSlice(currentBatch.first().first, currentBatch.toList()))
            currentBatch = mutableListOf()
            currentChars = 0
        }
        currentBatch.add(idx to text)
        currentChars += text.length
    }
    if (currentBatch.isNotEmpty()) {
        result.add(NovelPageSlice(currentBatch.first().first, currentBatch.toList()))
    }
    return result
}
