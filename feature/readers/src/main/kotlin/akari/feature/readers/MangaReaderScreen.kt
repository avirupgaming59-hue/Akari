package akari.feature.readers

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import akari.core.common.SafStorageHelper
import akari.core.database.BookmarkRepository
import akari.core.database.GlossaryRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.media.ChapterOrEpisode
import akari.core.media.LibraryEntry
import akari.core.media.ReadingDirection
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.AITaskType
import akari.feature.mangaocr.MangaOcrEngine
import akari.feature.mangaocr.OcrRegionResult
import akari.feature.mangaocr.OcrScriptMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private sealed interface MangaPageSource {
    data class ZipEntry(val archiveUri: Uri, val entryName: String) : MangaPageSource
    data class BuiltInPage(val pageNumber: Int, val totalPages: Int, val seriesTitle: String, val chapterTitle: String) : MangaPageSource
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaReaderScreen(
    entryId: String,
    chapterId: String,
    libraryRepository: LibraryRepository,
    progressRepository: ReadingProgressRepository,
    bookmarkRepository: BookmarkRepository,
    ocrEngine: MangaOcrEngine,
    aiEngine: AIExecutionEngine,
    glossaryRepository: GlossaryRepository,
    initialDirection: ReadingDirection,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var entry by remember { mutableStateOf<LibraryEntry?>(null) }
    var chapter by remember { mutableStateOf<ChapterOrEpisode?>(null) }
    var pages by remember { mutableStateOf<List<MangaPageSource>>(emptyList()) }
    var direction by remember { mutableStateOf(initialDirection) }
    var showChrome by remember { mutableStateOf(true) }
    var ocrOverlayActive by remember { mutableStateOf(false) }
    var ocrRegions by remember { mutableStateOf<List<OcrRegionResult>>(emptyList()) }
    var ocrStatus by remember { mutableStateOf<String?>(null) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var isBookmarked by remember { mutableStateOf(false) }

    val surfaceArgb = MaterialTheme.colorScheme.surfaceContainerHigh.toArgb()
    val accentArgb = MaterialTheme.colorScheme.primary.toArgb()
    val textArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val mutedArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    LaunchedEffect(entryId, chapterId) {
        val loadedEntry = libraryRepository.getById(entryId)
        val loadedChapter = progressRepository.getChapter(chapterId)
        entry = loadedEntry
        chapter = loadedChapter
        isBookmarked = loadedChapter?.isBookmarked ?: false
        currentPageIndex = loadedChapter?.lastPageIndex?.coerceAtLeast(0) ?: 0

        val safUriStr = loadedChapter?.localSafUri ?: loadedEntry?.localSafUri
        val loadedPages: List<MangaPageSource> = withContext(Dispatchers.IO) {
            if (!safUriStr.isNullOrBlank()) {
                val uri = Uri.parse(safUriStr)
                val entries = runCatching { SafStorageHelper.listZipImageEntries(context, uri) }.getOrDefault(emptyList())
                if (entries.isNotEmpty()) {
                    entries.map { MangaPageSource.ZipEntry(uri, it) }
                } else {
                    emptyList()
                }
            } else {
                emptyList()
            }
        }
        pages = if (loadedPages.isNotEmpty()) {
            loadedPages
        } else {
            val total = (loadedChapter?.totalPages ?: 0).takeIf { it > 0 } ?: 8
            (1..total).map { num ->
                MangaPageSource.BuiltInPage(
                    pageNumber = num,
                    totalPages = total,
                    seriesTitle = loadedEntry?.title ?: "Manga",
                    chapterTitle = loadedChapter?.title ?: "Chapter",
                )
            }
        }
        if (currentPageIndex >= pages.size) currentPageIndex = 0
    }

    fun persistPage(index: Int) {
        val e = entry ?: return
        val c = chapter ?: return
        val reachedEnd = pages.isNotEmpty() && index >= pages.lastIndex
        scope.launch {
            progressRepository.saveProgressAndRecordHistory(
                entry = e,
                chapterId = c.id,
                chapterTitle = c.title,
                pageIndex = index,
                isRead = c.isRead || reachedEnd,
            )
        }
    }

    suspend fun decodePageBitmap(source: MangaPageSource): Bitmap? = withContext(Dispatchers.IO) {
        when (source) {
            is MangaPageSource.ZipEntry -> {
                val bytes = SafStorageHelper.readZipEntryBytes(context, source.archiveUri, source.entryName) ?: return@withContext null
                val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)?.let { ocrEngine.prepareBoundedBitmap(it) }
            }
            is MangaPageSource.BuiltInPage -> {
                val bmp = Bitmap.createBitmap(900, 1300, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                canvas.drawColor(surfaceArgb)
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentArgb
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                }
                canvas.drawRoundRect(RectF(36f, 36f, 864f, 1264f), 28f, 28f, borderPaint)
                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textArgb
                    textSize = 42f
                }
                val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = mutedArgb
                    textSize = 30f
                }
                canvas.drawText(source.seriesTitle.take(28), 72f, 140f, titlePaint)
                canvas.drawText("${source.chapterTitle} — Page ${source.pageNumber}/${source.totalPages}", 72f, 200f, bodyPaint)
                canvas.drawRoundRect(RectF(84f, 260f, 816f, 640f), 18f, 18f, borderPaint)
                canvas.drawRoundRect(RectF(84f, 680f, 440f, 1180f), 18f, 18f, borderPaint)
                canvas.drawRoundRect(RectF(470f, 680f, 816f, 1180f), 18f, 18f, borderPaint)
                canvas.drawText("Panel ${source.pageNumber}.1 — Tap for controls", 114f, 450f, bodyPaint)
                canvas.drawText("Import .CBZ via SAF", 110f, 920f, bodyPaint)
                canvas.drawText("for full comic pages", 495f, 920f, bodyPaint)
                bmp
            }
        }
    }

    fun runOcrOnPage(pageIdx: Int) {
        val src = pages.getOrNull(pageIdx) ?: return
        scope.launch {
            ocrStatus = "Running on-device ML Kit OCR…"
            val bmp = decodePageBitmap(src) ?: return@launch
            runCatching {
                val detected = ocrEngine.recognizeRegions(
                    bitmap = bmp,
                    scriptMode = OcrScriptMode.JAPANESE,
                    rightToLeftReadingOrder = direction == ReadingDirection.RTL,
                )
                val enriched = detected.map { r ->
                    val cached = glossaryRepository.lookup(r.originalText, "English")
                    if (cached != null) r.copy(translatedText = cached.translatedText, fromGlossary = true) else r
                }
                ocrRegions = enriched
                ocrStatus = if (enriched.isEmpty()) {
                    "No text bubbles detected on page ${pageIdx + 1}."
                } else {
                    "OCR ready: ${enriched.size} regions."
                }
                if (enriched.isNotEmpty()) {
                    val prompt = "Translate concisely to English:\n" + enriched.joinToString("\n") { "${it.id}: ${it.originalText}" }
                    aiEngine.execute(AIRequest(AITaskType.OCR_TRANSLATION, prompt)).collect { ev ->
                        if (ev is AIStreamEvent.Completed) {
                            val lines = ev.finalText.lines()
                            ocrRegions = ocrRegions.mapIndexed { idx, reg ->
                                val match = lines.firstOrNull { it.startsWith("${reg.id}:") }?.substringAfter(":")?.trim()
                                    ?: lines.getOrNull(idx)?.takeIf { it.isNotBlank() }
                                if (match != null) reg.copy(translatedText = match) else reg
                            }
                        }
                    }
                }
            }.onFailure { err ->
                ocrStatus = "OCR error: ${err.localizedMessage}"
            }
        }
    }

    Scaffold(
        topBar = {
            if (showChrome) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = entry?.title ?: "Manga Reader",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${chapter?.title ?: ""} · ${currentPageIndex + 1}/${pages.size.coerceAtLeast(1)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("manga_reader_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                val next = !isBookmarked
                                isBookmarked = next
                                chapter?.let { ch -> scope.launch { bookmarkRepository.toggleBookmark(ch.id, next) } }
                            },
                            modifier = Modifier.testTag("manga_bookmark_btn"),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Toggle Bookmark",
                            )
                        }
                        IconButton(
                            onClick = {
                                ocrOverlayActive = !ocrOverlayActive
                                if (ocrOverlayActive) runOcrOnPage(currentPageIndex)
                                else {
                                    ocrRegions = emptyList()
                                    ocrStatus = null
                                }
                            },
                            modifier = Modifier.testTag("manga_ocr_toggle_btn"),
                        ) {
                            Icon(Icons.Default.Translate, contentDescription = "Toggle OCR Translation Overlay")
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (showChrome && pages.isNotEmpty()) {
                Surface(tonalElevation = 3.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilterChip(
                                selected = direction == ReadingDirection.RTL,
                                onClick = { direction = ReadingDirection.RTL },
                                leadingIcon = { Icon(Icons.Default.ViewCarousel, contentDescription = null) },
                                label = { Text("RTL") },
                                modifier = Modifier.testTag("manga_dir_rtl"),
                            )
                            FilterChip(
                                selected = direction == ReadingDirection.LTR,
                                onClick = { direction = ReadingDirection.LTR },
                                label = { Text("LTR") },
                                modifier = Modifier.testTag("manga_dir_ltr"),
                            )
                            FilterChip(
                                selected = direction == ReadingDirection.WEBTOON,
                                onClick = { direction = ReadingDirection.WEBTOON },
                                leadingIcon = { Icon(Icons.Default.ViewStream, contentDescription = null) },
                                label = { Text("Webtoon") },
                                modifier = Modifier.testTag("manga_dir_webtoon"),
                            )
                        }
                        if (pages.size > 1) {
                            Slider(
                                value = currentPageIndex.toFloat(),
                                onValueChange = {
                                    val next = it.roundToInt().coerceIn(0, pages.lastIndex)
                                    currentPageIndex = next
                                    persistPage(next)
                                },
                                valueRange = 0f..pages.lastIndex.toFloat(),
                            )
                        }
                        ocrStatus?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { showChrome = !showChrome },
        ) {
            if (pages.isEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
            } else if (direction == ReadingDirection.WEBTOON) {
                val listState = rememberLazyListState(initialFirstVisibleItemIndex = currentPageIndex)
                LaunchedEffect(listState.firstVisibleItemIndex) {
                    currentPageIndex = listState.firstVisibleItemIndex
                    persistPage(currentPageIndex)
                }
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(pages) { idx, src ->
                        MangaPageCanvas(
                            source = src,
                            decode = { decodePageBitmap(it) },
                            ocrRegions = if (ocrOverlayActive && idx == currentPageIndex) ocrRegions else emptyList(),
                            modifier = Modifier.fillMaxWidth().height(540.dp),
                        )
                    }
                }
            } else {
                val pagerState = rememberPagerState(initialPage = currentPageIndex, pageCount = { pages.size })
                LaunchedEffect(currentPageIndex) {
                    if (pagerState.currentPage != currentPageIndex && currentPageIndex in pages.indices) {
                        pagerState.scrollToPage(currentPageIndex)
                    }
                }
                LaunchedEffect(pagerState.currentPage) {
                    currentPageIndex = pagerState.currentPage
                    persistPage(currentPageIndex)
                    if (ocrOverlayActive) runOcrOnPage(currentPageIndex)
                }
                HorizontalPager(
                    state = pagerState,
                    reverseLayout = direction == ReadingDirection.RTL,
                    modifier = Modifier.fillMaxSize(),
                ) { pageIdx ->
                    MangaPageCanvas(
                        source = pages[pageIdx],
                        decode = { decodePageBitmap(it) },
                        ocrRegions = if (ocrOverlayActive && pageIdx == currentPageIndex) ocrRegions else emptyList(),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Spacer(Modifier.height(1.dp))
        }
    }
}

@Composable
private fun MangaPageCanvas(
    source: MangaPageSource,
    decode: suspend (MangaPageSource) -> Bitmap?,
    ocrRegions: List<OcrRegionResult>,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var bitmap by remember(source) { mutableStateOf<Bitmap?>(null) }
    var sizePx by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(source) {
        bitmap = decode(source)
    }

    Box(
        modifier = modifier.onSizeChanged { sizePx = it },
        contentAlignment = Alignment.Center,
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Manga Page",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
            if (ocrRegions.isNotEmpty() && sizePx.width > 0) {
                ocrRegions.forEach { reg ->
                    val x = (reg.normalizedLeft * sizePx.width).roundToInt()
                    val y = (reg.normalizedTop * sizePx.height).roundToInt()
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset { IntOffset(x, y) }
                            .widthIn(max = with(density) { (sizePx.width * 0.5f).toDp() })
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.9f),
                                RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = reg.translatedText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}
