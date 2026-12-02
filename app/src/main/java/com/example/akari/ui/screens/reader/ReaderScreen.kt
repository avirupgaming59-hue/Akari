package com.example.akari.ui.screens.reader

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.akari.R
import com.example.akari.data.ai.AiSpecialistId
import com.example.akari.data.model.Chapter
import com.example.akari.data.model.ReaderColorFilter
import com.example.akari.data.model.ReadingMode
import com.example.akari.data.repository.AkariRepository
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    repository: AkariRepository,
    mangaId: Long,
    chapterId: Long,
    onBack: () -> Unit,
    onNavigateChapter: (Long) -> Unit,
    onOpenAiAssist: (specialistId: String, mangaId: Long, prompt: String) -> Unit,
) {
    val manga by repository.observeManga(mangaId).collectAsStateWithLifecycle(initialValue = null)
    val defaultMode by repository.preferences.defaultReadingMode.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var currentChapter by remember(chapterId) { mutableStateOf<Chapter?>(null) }
    var prevChapter by remember(chapterId) { mutableStateOf<Chapter?>(null) }
    var nextChapter by remember(chapterId) { mutableStateOf<Chapter?>(null) }
    var pages by remember(chapterId) { mutableStateOf<List<String>>(emptyList()) }
    var currentPage by remember(chapterId) { mutableIntStateOf(0) }
    var colorFilter by remember { mutableStateOf(ReaderColorFilter.NONE) }
    var loading by remember(chapterId) { mutableStateOf(true) }

    LaunchedEffect(chapterId, manga?.id) {
        loading = true
        val (cur, prev, next) = repository.getChapterWithAdjacent(chapterId)
        currentChapter = cur
        prevChapter = prev
        nextChapter = next
        val m = manga
        if (cur != null && m != null) {
            currentPage = cur.lastPageRead.coerceAtLeast(0)
            pages = repository.loadChapterPages(cur, m).getOrDefault(emptyList())
        }
        loading = false
    }

    LaunchedEffect(currentPage, pages.size) {
        if (pages.isNotEmpty()) {
            repository.recordReadingProgress(mangaId, chapterId, currentPage, pages.size)
        }
    }

    val activeMode = manga?.readingModeOverride?.let { ReadingMode.fromId(it) } ?: defaultMode
    val composeColorFilter = remember(colorFilter) {
        when (colorFilter) {
            ReaderColorFilter.NONE -> null
            ReaderColorFilter.GRAYSCALE -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            ReaderColorFilter.SEPIA -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.95f, 0f, 0f, 0f, 15f,
                        0f, 0.88f, 0f, 0f, 8f,
                        0f, 0f, 0.72f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
            ReaderColorFilter.INVERTED -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit reader")
                    }
                },
                title = {
                    Column {
                        Text(manga?.title ?: "Reader", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${currentChapter?.name.orEmpty()} (${activeMode.label})",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            onOpenAiAssist(
                                AiSpecialistId.OCR.id,
                                mangaId,
                                "Run OCR & Computer Vision analysis on page ${currentPage + 1} of ${currentChapter?.name ?: "chapter"}",
                            )
                        },
                        modifier = Modifier.testTag("reader_ocr_button"),
                    ) {
                        Icon(Icons.Rounded.DocumentScanner, contentDescription = "OCR Page")
                    }
                    IconButton(
                        onClick = {
                            onOpenAiAssist(
                                AiSpecialistId.TRANSLATION.id,
                                mangaId,
                                "Translate dialogue and terms for ${manga?.title.orEmpty()} ${currentChapter?.name.orEmpty()}",
                            )
                        },
                        modifier = Modifier.testTag("reader_translate_button"),
                    ) {
                        Icon(Icons.Rounded.Translate, contentDescription = "Translate Page")
                    }
                },
            )
        },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        enabled = prevChapter != null,
                        onClick = { prevChapter?.let { onNavigateChapter(it.id) } },
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Previous chapter")
                    }
                    if (pages.isNotEmpty()) {
                        Slider(
                            value = currentPage.toFloat(),
                            onValueChange = { currentPage = it.roundToInt().coerceIn(0, pages.lastIndex) },
                            valueRange = 0f..pages.lastIndex.toFloat().coerceAtLeast(1f),
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "${currentPage + 1}/${pages.size}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 6.dp),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    IconButton(
                        enabled = nextChapter != null,
                        onClick = { nextChapter?.let { onNavigateChapter(it.id) } },
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Next chapter")
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ReaderColorFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = colorFilter == filter,
                        onClick = { colorFilter = filter },
                        label = { Text(filter.label) },
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentAlignment = Alignment.Center,
            ) {
                if (loading) {
                    CircularProgressIndicator()
                } else {
                    val pageUrl = pages.getOrNull(currentPage).orEmpty()
                    if (pageUrl.startsWith("local://") || pageUrl.isBlank()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_reader_page_sample),
                            contentDescription = "Reader page ${currentPage + 1}",
                            contentScale = ContentScale.Fit,
                            colorFilter = composeColorFilter,
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                        )
                    } else {
                        AsyncImage(
                            model = pageUrl,
                            contentDescription = "Reader page ${currentPage + 1}",
                            contentScale = ContentScale.Fit,
                            colorFilter = composeColorFilter,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}
