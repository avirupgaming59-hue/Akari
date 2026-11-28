package com.akari.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.NovelFontFamily
import com.akari.reader.core.model.NovelSurfaceTheme
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.ui.theme.JakartaSansBodyFamily
import com.akari.reader.ui.theme.NewsreaderSerifFamily
import com.akari.reader.ui.theme.NotoBengaliFamily
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel
import com.akari.reader.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Locale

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
    onNavigateChapter: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val media by readerViewModel.selectedMedia.collectAsStateWithLifecycle()
    val chapters by readerViewModel.chapters.collectAsStateWithLifecycle()
    val bookmarks by readerViewModel.bookmarks.collectAsStateWithLifecycle()
    val aiOverlayState by aiViewModel.readerOverlayState.collectAsStateWithLifecycle()
    val targetLang by aiViewModel.targetLanguage.collectAsStateWithLifecycle()

    val currentIndex = chapters.indexOfFirst { it.id == chapterId }
    val currentChapter = chapters.getOrNull(currentIndex)
    val paragraphs = remember(currentChapter?.textContent) {
        currentChapter?.textContent
            ?.split(Regex("\n{2,}"))
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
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

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(currentChapter?.id, paragraphs.size) {
        val ch = currentChapter ?: return@LaunchedEffect
        if (paragraphs.isNotEmpty() && restoredForChapterId != ch.id) {
            val targetIdx = pendingBookmarkJumpParagraph
                ?: ch.lastPosition.toInt().coerceIn(0, paragraphs.lastIndex)
            pendingBookmarkJumpParagraph = null
            if (targetIdx > 0) {
                listState.scrollToItem(targetIdx)
            }
            restoredForChapterId = ch.id
            media?.let { m ->
                readerViewModel.recordProgress(m, ch, targetIdx.toLong(), ch.title)
            }
        }
    }

    LaunchedEffect(currentChapter?.id, listState) {
        val chId = currentChapter?.id ?: return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .debounce(500)
            .collect { visibleIdx ->
                if (restoredForChapterId == chId) {
                    readerViewModel.saveChapterPosition(chId, visibleIdx.toLong())
                }
            }
    }

    val progressFraction by remember(paragraphs.size) {
        derivedStateOf {
            if (paragraphs.isEmpty()) 0f
            else ((listState.firstVisibleItemIndex + 1).toFloat() / paragraphs.size.toFloat()).coerceIn(0f, 1f)
        }
    }

    val (surfaceColor, textColor) = when (readerPreferences.novelSurfaceTheme) {
        NovelSurfaceTheme.FOLLOW_APP -> MaterialTheme.colorScheme.background to MaterialTheme.colorScheme.onBackground
        NovelSurfaceTheme.PAPER_LIGHT -> Color(0xFFFAF6EE) to Color(0xFF1D1B18)
        NovelSurfaceTheme.WARM_SEPIA -> Color(0xFFF3E7D3) to Color(0xFF3E2D1C)
        NovelSurfaceTheme.DARK_INK -> Color(0xFF13151B) to Color(0xFFE7E9EF)
        NovelSurfaceTheme.AMOLED_BLACK -> Color(0xFF000000) to Color(0xFFEFF1F5)
    }

    val activeFontFamily = when (readerPreferences.novelFontFamily) {
        NovelFontFamily.SERIF -> NewsreaderSerifFamily
        NovelFontFamily.SANS -> JakartaSansBodyFamily
        NovelFontFamily.BENGALI -> NotoBengaliFamily
        NovelFontFamily.MONO -> FontFamily.Monospace
    }

    Scaffold(
        containerColor = surfaceColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor,
                    titleContentColor = textColor,
                    navigationIconContentColor = textColor,
                    actionIconContentColor = textColor
                ),
                title = {
                    Column {
                        Text(
                            text = media?.title ?: "Novel Reader",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentChapter?.title.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("novel_reader_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showChaptersSheet = true },
                        modifier = Modifier.testTag("novel_chapters_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Chapters")
                    }
                    IconButton(
                        onClick = { showBookmarksSheet = true },
                        modifier = Modifier.testTag("novel_bookmarks_button")
                    ) {
                        Icon(Icons.Filled.Bookmarks, contentDescription = "Bookmarks (${bookmarks.size})")
                    }
                    IconButton(
                        onClick = { showTypographySheet = true },
                        modifier = Modifier.testTag("novel_typography_button")
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = "Typography & Reading Surface")
                    }
                    IconButton(
                        onClick = {
                            val startIdx = listState.firstVisibleItemIndex.coerceAtLeast(0)
                            val excerpt = paragraphs.drop(startIdx).take(4).joinToString("\n\n")
                            if (excerpt.isNotBlank()) {
                                selectedParagraphIndex = startIdx
                                selectedParagraphText = excerpt
                                aiViewModel.runTextTranslation(excerpt, forReaderOverlay = true)
                            }
                        },
                        modifier = Modifier.testTag("novel_translate_chapter_button")
                    ) {
                        Icon(Icons.Filled.Translate, contentDescription = "AI Translate Section")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = surfaceColor,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        IconButton(
                            enabled = currentIndex > 0,
                            onClick = { chapters.getOrNull(currentIndex - 1)?.let { onNavigateChapter(it.id) } }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous chapter", tint = textColor)
                        }
                        Text(
                            text = if (paragraphs.isEmpty()) "No text"
                            else "Ch ${currentIndex + 1}/${chapters.size.coerceAtLeast(1)} • ${(progressFraction * 100).toInt()}% • Tap paragraph",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(
                            enabled = currentIndex in 0 until chapters.lastIndex,
                            onClick = { chapters.getOrNull(currentIndex + 1)?.let { onNavigateChapter(it.id) } }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next chapter", tint = textColor)
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (currentChapter == null || paragraphs.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceColor)
                    .padding(padding)
                    .padding(24.dp)
            ) {
                Text(
                    text = if (chapters.isEmpty()) "Loading novel chapters…" else "This chapter has no text content.",
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = readerPreferences.novelHorizontalMarginDp.dp,
                    end = readerPreferences.novelHorizontalMarginDp.dp,
                    top = padding.calculateTopPadding() + 14.dp,
                    bottom = padding.calculateBottomPadding() + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceColor)
            ) {
                item {
                    Text(
                        text = currentChapter.title,
                        color = textColor,
                        style = TextStyle(
                            fontFamily = activeFontFamily,
                            fontSize = (readerPreferences.novelFontSizeSp + 4f).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                itemsIndexed(paragraphs) { idx, paragraph ->
                    val isBookmarked = bookmarks.any { it.chapterId == chapterId && it.paragraphIndex == idx }
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isBookmarked) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "Bookmarked paragraph",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(16.dp)
                            )
                        }
                        Text(
                            text = paragraph,
                            color = textColor,
                            textAlign = if (readerPreferences.novelJustifyText) TextAlign.Justify else TextAlign.Start,
                            style = TextStyle(
                                fontFamily = activeFontFamily,
                                fontSize = readerPreferences.novelFontSizeSp.sp,
                                lineHeight = (readerPreferences.novelFontSizeSp * readerPreferences.novelLineHeightMultiplier).sp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedParagraphIndex = idx
                                    selectedParagraphText = paragraph
                                    aiViewModel.runTextTranslation(paragraph, forReaderOverlay = true)
                                }
                                .testTag("novel_paragraph_$idx")
                        )
                    }
                }
            }
        }
    }

    if (showChaptersSheet) {
        ModalBottomSheet(onDismissRequest = { showChaptersSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text("Chapters (${chapters.size})", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    modifier = Modifier.height(380.dp)
                ) {
                    items(chapters, key = { it.id }) { ch ->
                        val isCurrent = ch.id == chapterId
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showChaptersSheet = false
                                    if (!isCurrent) onNavigateChapter(ch.id)
                                }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = ch.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (isCurrent) "Reading" else if (ch.isRead) "Read" else "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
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
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Bookmarks (${bookmarks.size})", style = MaterialTheme.typography.titleLarge)
                    val curCh = currentChapter
                    val curPara = listState.firstVisibleItemIndex.coerceIn(0, paragraphs.lastIndex.coerceAtLeast(0))
                    if (curCh != null && paragraphs.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                readerViewModel.addBookmark(
                                    mediaId = mediaId,
                                    chapterId = curCh.id,
                                    chapterTitle = curCh.title,
                                    paragraphIndex = curPara,
                                    excerpt = paragraphs.getOrNull(curPara).orEmpty()
                                )
                            },
                            modifier = Modifier.testTag("novel_quick_bookmark_button")
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Bookmark Current")
                        }
                    }
                }
                if (bookmarks.isEmpty()) {
                    Text(
                        text = "No bookmarks yet. Tap any paragraph or 'Bookmark Current' to save a spot.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 28.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { bm ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showBookmarksSheet = false
                                        if (bm.chapterId == chapterId) {
                                            scope.launch { listState.animateScrollToItem(bm.paragraphIndex.coerceAtLeast(0)) }
                                        } else {
                                            pendingBookmarkJumpParagraph = bm.paragraphIndex
                                            onNavigateChapter(bm.chapterId)
                                        }
                                    }
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${bm.chapterTitle} • ¶${bm.paragraphIndex + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = bm.excerpt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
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
        ModalBottomSheet(onDismissRequest = { showTypographySheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("Typography, Margins & Surface", style = MaterialTheme.typography.titleLarge)

                Text("Font Family (Bengali / Unicode / Serif)", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NovelFontFamily.entries) { ff ->
                        val label = when (ff) {
                            NovelFontFamily.SERIF -> "Newsreader"
                            NovelFontFamily.SANS -> "Jakarta Sans"
                            NovelFontFamily.BENGALI -> "Noto Bengali"
                            NovelFontFamily.MONO -> "Monospace"
                        }
                        FilterChip(
                            selected = readerPreferences.novelFontFamily == ff,
                            onClick = {
                                onUpdateLayoutAndFont(
                                    readerPreferences.novelHorizontalMarginDp,
                                    ff,
                                    readerPreferences.novelJustifyText
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }

                Text("Font Size: ${readerPreferences.novelFontSizeSp.toInt()}sp")
                Slider(
                    value = readerPreferences.novelFontSizeSp,
                    onValueChange = { onUpdateTypography(it, readerPreferences.novelLineHeightMultiplier) },
                    valueRange = 13f..28f
                )

                Text("Line Spacing: ${String.format(Locale.getDefault(), "%.1f", readerPreferences.novelLineHeightMultiplier)}x")
                Slider(
                    value = readerPreferences.novelLineHeightMultiplier,
                    onValueChange = { onUpdateTypography(readerPreferences.novelFontSizeSp, it) },
                    valueRange = 1.2f..2.2f
                )

                Text("Horizontal Margin: ${readerPreferences.novelHorizontalMarginDp}dp")
                Slider(
                    value = readerPreferences.novelHorizontalMarginDp.toFloat(),
                    onValueChange = {
                        onUpdateLayoutAndFont(
                            it.toInt(),
                            readerPreferences.novelFontFamily,
                            readerPreferences.novelJustifyText
                        )
                    },
                    valueRange = 10f..44f
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !readerPreferences.novelJustifyText,
                        onClick = {
                            onUpdateLayoutAndFont(
                                readerPreferences.novelHorizontalMarginDp,
                                readerPreferences.novelFontFamily,
                                false
                            )
                        },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, contentDescription = null) },
                        label = { Text("Left Align") }
                    )
                    FilterChip(
                        selected = readerPreferences.novelJustifyText,
                        onClick = {
                            onUpdateLayoutAndFont(
                                readerPreferences.novelHorizontalMarginDp,
                                readerPreferences.novelFontFamily,
                                true
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.FormatAlignJustify, contentDescription = null) },
                        label = { Text("Justify") }
                    )
                }

                Text("Paper Surface", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NovelSurfaceTheme.entries) { theme ->
                        FilterChip(
                            selected = readerPreferences.novelSurfaceTheme == theme,
                            onClick = { onUpdateSurface(theme) },
                            label = { Text(theme.name.replace('_', ' ')) }
                        )
                    }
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
            }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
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
                                    excerpt = selectedParagraphText.orEmpty()
                                )
                            }
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Bookmark")
                        }
                    }
                }

                when (val state = aiOverlayState) {
                    is AiUiState.Loading -> CircularProgressIndicator()
                    is AiUiState.Streaming -> Text(state.text, style = MaterialTheme.typography.bodyLarge)
                    is AiUiState.Success -> Text(state.text, style = MaterialTheme.typography.bodyLarge)
                    is AiUiState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
                    AiUiState.Idle -> Unit
                }

                Text("Save Term to Glossary (Fushi/Manatan Anki Export Ready)", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = glossarySource,
                        onValueChange = { glossarySource = it },
                        label = { Text("Original term") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = glossaryTarget,
                        onValueChange = { glossaryTarget = it },
                        label = { Text("Translation") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        aiViewModel.saveGlossaryEntry(glossarySource, glossaryTarget, targetLang, "")
                        glossarySource = ""
                        glossaryTarget = ""
                    },
                    enabled = glossarySource.isNotBlank() && glossaryTarget.isNotBlank()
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
