package akari.feature.readers

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.common.SafStorageHelper
import akari.core.database.BookmarkRepository
import akari.core.database.LibraryRepository
import akari.core.database.ReadingProgressRepository
import akari.core.database.SettingsRepository
import akari.core.designsystem.AkariCompactTextButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.SquareShape
import akari.core.media.ChapterOrEpisode
import akari.core.media.LibraryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.io.BufferedInputStream
import java.util.zip.ZipInputStream
import kotlin.math.roundToInt

private data class EpubSection(
    val title: String,
    val paragraphs: List<String>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovelReaderScreen(
    entryId: String,
    chapterId: String,
    libraryRepository: LibraryRepository,
    progressRepository: ReadingProgressRepository,
    bookmarkRepository: BookmarkRepository,
    settingsRepository: SettingsRepository,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)

    var entry by remember { mutableStateOf<LibraryEntry?>(null) }
    var chapter by remember { mutableStateOf<ChapterOrEpisode?>(null) }
    var sections by remember { mutableStateOf<List<EpubSection>>(emptyList()) }
    var activeSectionIndex by remember { mutableIntStateOf(0) }
    var isBookmarked by remember { mutableStateOf(false) }
    var showTocSheet by remember { mutableStateOf(false) }
    var showTypographySheet by remember { mutableStateOf(false) }

    val fontSizeSp = settings?.novelFontSizeSp ?: 18
    val lineHeightMult = settings?.novelLineHeightMultiplier ?: 1.55f
    val scrollState = rememberScrollState()

    LaunchedEffect(entryId, chapterId) {
        val loadedEntry = libraryRepository.getById(entryId)
        val loadedChapter = progressRepository.getChapter(chapterId)
        entry = loadedEntry
        chapter = loadedChapter
        isBookmarked = loadedChapter?.isBookmarked ?: false

        val safUriStr = loadedChapter?.localSafUri ?: loadedEntry?.localSafUri
        val parsedSections: List<EpubSection> = withContext(Dispatchers.IO) {
            if (!safUriStr.isNullOrBlank()) {
                val uri = Uri.parse(safUriStr)
                val info = SafStorageHelper.inspectDocument(context, uri)
                if (info.displayName.endsWith(".epub", ignoreCase = true) || info.mimeType.contains("epub")) {
                    parseEpubSections(context, uri)
                } else {
                    val raw = SafStorageHelper.readTextDocument(context, uri).removePrefix("\uFEFF")
                    if (raw.isNotBlank()) {
                        listOf(
                            EpubSection(
                                title = loadedChapter?.title ?: info.displayName,
                                paragraphs = raw.split(Regex("""\r?\n\s*\r?\n""")).map { it.trim() }.filter { it.isNotEmpty() },
                            ),
                        )
                    } else {
                        emptyList()
                    }
                }
            } else {
                emptyList()
            }
        }
        sections = if (parsedSections.isNotEmpty()) {
            parsedSections
        } else {
            listOf(
                EpubSection(
                    title = loadedChapter?.title ?: "Chapter 1",
                    paragraphs = listOf(
                        "${loadedEntry?.title ?: "AKARI Novel"} · Local Reader",
                        loadedEntry?.description?.takeIf { it.isNotBlank() }
                            ?: "Import .EPUB or .TXT volumes via Android SAF from the Novels tab.",
                    ),
                ),
            )
        }
        val savedScroll = loadedChapter?.scrollOffsetPx ?: 0
        if (savedScroll > 0) {
            scrollState.scrollTo(savedScroll)
        }
    }

    LaunchedEffect(scrollState.isScrollInProgress, scrollState.value) {
        if (!scrollState.isScrollInProgress && entry != null && chapter != null) {
            val reachedEnd = scrollState.maxValue > 0 && scrollState.value >= (scrollState.maxValue * 0.92f)
            progressRepository.saveProgressAndRecordHistory(
                entry = entry!!,
                chapterId = chapter!!.id,
                chapterTitle = chapter!!.title,
                scrollOffsetPx = scrollState.value,
                isRead = chapter!!.isRead || reachedEnd,
            )
        }
    }

    val activeSection = sections.getOrNull(activeSectionIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = {
                    Column {
                        Text(entry?.title ?: "Novel Reader", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = activeSection?.title ?: chapter?.title.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("novel_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { showTocSheet = true }, modifier = Modifier.size(40.dp).testTag("novel_toc_btn")) {
                        Icon(Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = "Table of Contents", modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = { showTypographySheet = true }, modifier = Modifier.size(40.dp).testTag("novel_typography_btn")) {
                        Icon(Icons.Default.TextFields, contentDescription = "Typography Settings", modifier = Modifier.size(19.dp))
                    }
                    IconButton(
                        onClick = {
                            val next = !isBookmarked
                            isBookmarked = next
                            chapter?.let { ch -> scope.launch { bookmarkRepository.toggleBookmark(ch.id, next) } }
                        },
                        modifier = Modifier.size(40.dp).testTag("novel_bookmark_btn"),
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
                .verticalScroll(scrollState)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = activeSection?.title ?: "Chapter",
                    style = MaterialTheme.typography.titleLarge,
                )
                activeSection?.paragraphs?.forEach { para ->
                    Text(
                        text = para,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * lineHeightMult).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (sections.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AkariCompactTextButton(
                            enabled = activeSectionIndex > 0,
                            onClick = {
                                activeSectionIndex -= 1
                                scope.launch { scrollState.scrollTo(0) }
                            },
                        ) {
                            Text("Previous Section", style = MaterialTheme.typography.labelMedium)
                        }
                        AkariCompactTextButton(
                            enabled = activeSectionIndex < sections.lastIndex,
                            onClick = {
                                activeSectionIndex += 1
                                scope.launch { scrollState.scrollTo(0) }
                            },
                        ) {
                            Text("Next Section", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    if (showTocSheet) {
        ModalBottomSheet(onDismissRequest = { showTocSheet = false }, shape = SquareShape) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Table of Contents (${sections.size})", style = MaterialTheme.typography.titleMedium)
                sections.forEachIndexed { idx, sec ->
                    AkariCompactTextButton(
                        onClick = {
                            activeSectionIndex = idx
                            showTocSheet = false
                            scope.launch { scrollState.scrollTo(0) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("${idx + 1}. ${sec.title}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showTypographySheet) {
        ModalBottomSheet(onDismissRequest = { showTypographySheet = false }, shape = SquareShape) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Novel Typography", style = MaterialTheme.typography.titleMedium)
                Text("Font Size: ${fontSizeSp}sp", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = fontSizeSp.toFloat(),
                    onValueChange = { next ->
                        scope.launch { settingsRepository.updateNovelTypography(next.roundToInt(), lineHeightMult) }
                    },
                    valueRange = 13f..28f,
                    modifier = Modifier.height(28.dp),
                )
                Text("Line Height: ${String.format("%.2f", lineHeightMult)}x", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = lineHeightMult,
                    onValueChange = { next ->
                        scope.launch { settingsRepository.updateNovelTypography(fontSizeSp, next) }
                    },
                    valueRange = 1.2f..2.1f,
                    modifier = Modifier.height(28.dp),
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

private fun parseEpubSections(context: android.content.Context, uri: Uri): List<EpubSection> {
    val htmlEntries = mutableListOf<Pair<String, String>>()
    context.contentResolver.openInputStream(uri)?.use { raw ->
        ZipInputStream(BufferedInputStream(raw)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val lower = entry.name.lowercase()
                if (!entry.isDirectory && (lower.endsWith(".xhtml") || lower.endsWith(".html") || lower.endsWith(".htm"))) {
                    val content = zis.readBytes().toString(Charsets.UTF_8)
                    val doc = Jsoup.parse(content)
                    val title = doc.title().ifBlank {
                        doc.select("h1, h2").firstOrNull()?.text()?.ifBlank { entry.name.substringAfterLast('/') }
                            ?: entry.name.substringAfterLast('/')
                    }
                    val paragraphs = doc.select("p, h1, h2, h3").map { it.text().trim() }.filter { it.isNotEmpty() }
                    if (paragraphs.isNotEmpty()) {
                        htmlEntries += title to paragraphs.joinToString("\n\n")
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }
    return htmlEntries.take(60).map { (title, body) ->
        EpubSection(title = title, paragraphs = body.split("\n\n"))
    }
}
