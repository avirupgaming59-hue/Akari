package com.akari.reader.ui.screens

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel
import com.akari.reader.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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
    var showOcrSheet by remember { mutableStateOf(false) }

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(currentChapter?.id) {
        currentChapter?.let { ch ->
            readerViewModel.loadMangaPages(ch)
            media?.let { m ->
                readerViewModel.recordProgress(m, ch, 0L, ch.title)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { showChrome = !showChrome }
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            error != null -> {
                Text(
                    text = error ?: "Failed to load pages.",
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )
            }
            pages.isNotEmpty() -> {
                if (readerMode == ReaderMode.VERTICAL_WEBTOON) {
                    val listState = rememberLazyListState()
                    LaunchedEffect(listState.firstVisibleItemIndex) {
                        currentPageIndex = listState.firstVisibleItemIndex
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(pages) { idx, pageUrl ->
                            AsyncImage(
                                model = pageUrl,
                                contentDescription = "Manga page ${idx + 1}",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { pages.size })
                    LaunchedEffect(pagerState.currentPage) {
                        currentPageIndex = pagerState.currentPage
                    }
                    HorizontalPager(
                        state = pagerState,
                        reverseLayout = readerMode == ReaderMode.RIGHT_TO_LEFT,
                        modifier = Modifier.fillMaxSize()
                    ) { pageIdx ->
                        AsyncImage(
                            model = pages[pageIdx],
                            contentDescription = "Manga page ${pageIdx + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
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
                                val bmp = loadSoftwareBitmap(context, pageUrl)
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
                                Icons.Filled.NavigateBefore,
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
                                Icons.Filled.NavigateNext,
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

private suspend fun loadSoftwareBitmap(context: android.content.Context, model: String): Bitmap? {
    val loader = ImageLoader(context)
    val request = ImageRequest.Builder(context)
        .data(model)
        .allowHardware(false)
        .build()
    val result = loader.execute(request)
    return if (result is SuccessResult) {
        (result.drawable as? BitmapDrawable)?.bitmap
    } else null
}
