package com.akari.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.core.model.AiUiState
import com.akari.reader.core.model.NovelSurfaceTheme
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.ui.theme.NewsreaderSerifFamily
import com.akari.reader.ui.viewmodel.AiWorkspaceViewModel
import com.akari.reader.ui.viewmodel.ReaderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovelReaderScreen(
    mediaId: String,
    chapterId: String,
    readerPreferences: ReaderPreferences,
    onUpdateTypography: (Float, Float) -> Unit,
    onUpdateSurface: (NovelSurfaceTheme) -> Unit,
    readerViewModel: ReaderViewModel,
    aiViewModel: AiWorkspaceViewModel,
    onBack: () -> Unit,
    onNavigateChapter: (String) -> Unit
) {
    val media by readerViewModel.selectedMedia.collectAsStateWithLifecycle()
    val chapters by readerViewModel.chapters.collectAsStateWithLifecycle()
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

    var showTypographySheet by remember { mutableStateOf(false) }
    var selectedParagraph by remember { mutableStateOf<String?>(null) }
    var glossarySource by remember { mutableStateOf("") }
    var glossaryTarget by remember { mutableStateOf("") }

    LaunchedEffect(mediaId) {
        readerViewModel.observeMediaAndChapters(mediaId)
    }

    LaunchedEffect(currentChapter?.id) {
        currentChapter?.let { ch ->
            media?.let { m ->
                readerViewModel.recordProgress(m, ch, 0L, ch.title)
            }
        }
    }

    val (surfaceColor, textColor) = when (readerPreferences.novelSurfaceTheme) {
        NovelSurfaceTheme.FOLLOW_APP -> MaterialTheme.colorScheme.background to MaterialTheme.colorScheme.onBackground
        NovelSurfaceTheme.PAPER_LIGHT -> Color(0xFFFAF6EE) to Color(0xFF1D1B18)
        NovelSurfaceTheme.WARM_SEPIA -> Color(0xFFF3E7D3) to Color(0xFF3E2D1C)
        NovelSurfaceTheme.DARK_INK -> Color(0xFF13151B) to Color(0xFFE7E9EF)
        NovelSurfaceTheme.AMOLED_BLACK -> Color(0xFF000000) to Color(0xFFEFF1F5)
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
                            maxLines = 1
                        )
                        Text(
                            text = currentChapter?.title.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.7f)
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
                        onClick = { showTypographySheet = true },
                        modifier = Modifier.testTag("novel_typography_button")
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = "Typography & Reading Surface")
                    }
                    IconButton(
                        onClick = {
                            val excerpt = paragraphs.take(4).joinToString("\n\n")
                            if (excerpt.isNotBlank()) {
                                selectedParagraph = excerpt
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
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    IconButton(
                        enabled = currentIndex > 0,
                        onClick = { chapters.getOrNull(currentIndex - 1)?.let { onNavigateChapter(it.id) } }
                    ) {
                        Icon(Icons.Filled.NavigateBefore, contentDescription = "Previous", tint = textColor)
                    }
                    Text(
                        text = "Tap any paragraph for AI translation",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor.copy(alpha = 0.65f)
                    )
                    IconButton(
                        enabled = currentIndex in 0 until chapters.lastIndex,
                        onClick = { chapters.getOrNull(currentIndex + 1)?.let { onNavigateChapter(it.id) } }
                    ) {
                        Icon(Icons.Filled.NavigateNext, contentDescription = "Next", tint = textColor)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(surfaceColor)
        ) {
            itemsIndexed(paragraphs) { idx, paragraph ->
                Text(
                    text = paragraph,
                    color = textColor,
                    style = TextStyle(
                        fontFamily = NewsreaderSerifFamily,
                        fontSize = readerPreferences.novelFontSizeSp.sp,
                        lineHeight = (readerPreferences.novelFontSizeSp * readerPreferences.novelLineHeightMultiplier).sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedParagraph = paragraph
                            aiViewModel.runTextTranslation(paragraph, forReaderOverlay = true)
                        }
                        .testTag("novel_paragraph_$idx")
                )
            }
        }
    }

    if (showTypographySheet) {
        ModalBottomSheet(onDismissRequest = { showTypographySheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("Reading Surface & Typography", style = MaterialTheme.typography.titleLarge)
                Text("Font Size: ${readerPreferences.novelFontSizeSp.toInt()}sp")
                Slider(
                    value = readerPreferences.novelFontSizeSp,
                    onValueChange = { onUpdateTypography(it, readerPreferences.novelLineHeightMultiplier) },
                    valueRange = 13f..28f
                )
                Text("Line Spacing: ${String.format("%.1f", readerPreferences.novelLineHeightMultiplier)}x")
                Slider(
                    value = readerPreferences.novelLineHeightMultiplier,
                    onValueChange = { onUpdateTypography(readerPreferences.novelFontSizeSp, it) },
                    valueRange = 1.2f..2.2f
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NovelSurfaceTheme.entries.take(3).forEach { theme ->
                        FilterChip(
                            selected = readerPreferences.novelSurfaceTheme == theme,
                            onClick = { onUpdateSurface(theme) },
                            label = { Text(theme.name.replace('_', ' ')) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NovelSurfaceTheme.entries.drop(3).forEach { theme ->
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

    if (selectedParagraph != null) {
        ModalBottomSheet(
            onDismissRequest = {
                selectedParagraph = null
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
                Text("AI Paragraph Translation ($targetLang)", style = MaterialTheme.typography.titleLarge)
                when (val state = aiOverlayState) {
                    is AiUiState.Loading -> CircularProgressIndicator()
                    is AiUiState.Streaming -> Text(state.text, style = MaterialTheme.typography.bodyLarge)
                    is AiUiState.Success -> Text(state.text, style = MaterialTheme.typography.bodyLarge)
                    is AiUiState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
                    AiUiState.Idle -> Unit
                }
                Text("Quick Save to Glossary", style = MaterialTheme.typography.titleMedium)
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
                    }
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
