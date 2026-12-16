package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.NovelReaderTheme
import com.example.model.NovelTextAlign
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.NovelViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NovelReaderScreen(
    novelViewModel: NovelViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
) {
    val state by novelViewModel.uiState.collectAsStateWithLifecycle()
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        novelViewModel.initTts(context)
    }

    var showTocSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }

    val themeColors = prefs.novelReaderTheme
    val bgColor = Color(themeColors.bgHex)
    val fgColor = Color(themeColors.textHex)
    val resolvedFont = when (prefs.novelFontChoice) {
        AppFontChoice.OUTFIT -> OutfitFontFamily
        AppFontChoice.PLUS_JAKARTA -> PlusJakartaSansFontFamily
        AppFontChoice.MONO -> JetBrainsMonoFontFamily
        AppFontChoice.SERIF -> androidx.compose.ui.text.font.FontFamily.Serif
        AppFontChoice.SYSTEM -> androidx.compose.ui.text.font.FontFamily.Default
    }
    val textAlign = when (prefs.novelTextAlign) {
        NovelTextAlign.LEFT -> TextAlign.Start
        NovelTextAlign.JUSTIFY -> TextAlign.Justify
        NovelTextAlign.CENTER -> TextAlign.Center
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor,
                    titleContentColor = fgColor,
                    navigationIconContentColor = fgColor,
                    actionIconContentColor = fgColor,
                ),
                title = {
                    Column {
                        Text(
                            text = state.manga?.title ?: "Novel Reader",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = state.chapter?.name ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = fgColor.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("novel_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showSearchBar = !showSearchBar }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search in chapter")
                    }
                    IconButton(
                        onClick = novelViewModel::toggleTts,
                        modifier = Modifier.testTag("novel_tts_button"),
                    ) {
                        Icon(
                            imageVector = if (state.isSpeaking) Icons.Rounded.Stop else Icons.Rounded.RecordVoiceOver,
                            contentDescription = if (state.isSpeaking) "Stop narration" else "Read aloud",
                        )
                    }
                    IconButton(onClick = { showTocSheet = true }) {
                        Icon(Icons.Rounded.List, contentDescription = "Table of contents")
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("novel_settings_button"),
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Novel typography settings")
                    }
                },
            )
        },
        bottomBar = {
            val idx = state.allChapters.indexOfFirst { it.id == state.chapter?.id }
            val hasPrev = idx > 0
            val hasNext = idx in 0 until state.allChapters.lastIndex
            Surface(
                color = bgColor,
                border = BorderStroke(1.dp, fgColor.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { if (hasPrev) novelViewModel.loadChapter(state.allChapters[idx - 1].id) },
                        enabled = hasPrev,
                        shape = RectangleShape,
                    ) { Text("Prev Ch.") }

                    OutlinedButton(
                        onClick = novelViewModel::translateSelection,
                        shape = RectangleShape,
                        modifier = Modifier.testTag("novel_translate_button"),
                    ) {
                        Icon(Icons.Rounded.Translate, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("AI Translate")
                    }

                    Button(
                        onClick = {
                            novelViewModel.markCompleted()
                            if (hasNext) novelViewModel.loadChapter(state.allChapters[idx + 1].id)
                        },
                        shape = RectangleShape,
                    ) { Text(if (hasNext) "Next Ch." else "Finish") }
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(padding),
        ) {
            if (showSearchBar) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = novelViewModel::updateSearch,
                    placeholder = { Text("Search text in chapter…") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            novelViewModel.updateSearch("")
                            showSearchBar = false
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close search")
                        }
                    },
                )
            }

            if (state.aiBusy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                prefs.novelPagedMode -> {
                    val pages = remember(state.paragraphs) {
                        state.paragraphs.chunked(3).map { it.joinToString("\n\n") }
                    }.ifEmpty { listOf("") }
                    val pagerState = rememberPagerState(pageCount = { pages.size })
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { pageIdx ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = prefs.novelMarginDp.dp, vertical = 20.dp),
                        ) {
                            Text(
                                text = pages[pageIdx],
                                color = fgColor,
                                fontFamily = resolvedFont,
                                fontSize = prefs.novelFontSizeSp.sp,
                                lineHeight = (prefs.novelFontSizeSp * prefs.novelLineHeightMultiplier).sp,
                                textAlign = textAlign,
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Page ${pageIdx + 1} / ${pages.size}",
                                color = fgColor.copy(alpha = 0.6f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
                else -> {
                    val visibleParagraphs = remember(state.paragraphs, state.searchQuery) {
                        if (state.searchQuery.isBlank()) {
                            state.paragraphs
                        } else {
                            state.paragraphs.filter { it.contains(state.searchQuery, ignoreCase = true) }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = prefs.novelMarginDp.dp,
                            vertical = 20.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(prefs.novelParagraphSpacingDp.dp),
                    ) {
                        item {
                            Text(
                                text = state.chapter?.name ?: "",
                                color = fgColor,
                                fontFamily = resolvedFont,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 10.dp),
                                color = fgColor.copy(alpha = 0.25f),
                            )
                        }
                        itemsIndexed(visibleParagraphs) { _, para ->
                            val selected = state.selectedText == para
                            Surface(
                                color = if (selected) fgColor.copy(alpha = 0.08f) else Color.Transparent,
                                shape = RectangleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { novelViewModel.selectPassage(para) },
                            ) {
                                Column(modifier = Modifier.padding(4.dp)) {
                                    Text(
                                        text = para,
                                        color = fgColor,
                                        fontFamily = resolvedFont,
                                        fontSize = prefs.novelFontSizeSp.sp,
                                        lineHeight = (prefs.novelFontSizeSp * prefs.novelLineHeightMultiplier).sp,
                                        textAlign = textAlign,
                                    )
                                    if (selected) {
                                        Row(
                                            modifier = Modifier.padding(top = 6.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            OutlinedButton(
                                                onClick = novelViewModel::translateSelection,
                                                shape = RectangleShape,
                                            ) { Text("Translate") }
                                            OutlinedButton(
                                                onClick = novelViewModel::lookupDictionary,
                                                shape = RectangleShape,
                                            ) { Text("Dictionary / Notes") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.aiResult != null || state.dictionaryDefinition != null || state.aiError != null) {
        AlertDialog(
            onDismissRequest = novelViewModel::clearAiOverlays,
            shape = RectangleShape,
            title = {
                Text(
                    when {
                        state.aiError != null -> "AI Assistant Notice"
                        state.dictionaryDefinition != null -> "Dictionary & Literary Notes"
                        else -> "Translation (${state.aiResult?.engineUsed})"
                    },
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.aiError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    state.aiResult?.let { res ->
                        Text("Original:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(res.extractedText, style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider()
                        Text("Translation:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(res.translatedText, style = MaterialTheme.typography.bodyMedium)
                    }
                    state.dictionaryDefinition?.let { def ->
                        Text(def, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(onClick = novelViewModel::clearAiOverlays, shape = RectangleShape) {
                    Text("Close")
                }
            },
        )
    }

    if (showTocSheet) {
        ModalBottomSheet(onDismissRequest = { showTocSheet = false }, shape = RectangleShape) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Table of Contents", style = MaterialTheme.typography.titleMedium)
                state.allChapters.forEach { ch ->
                    Surface(
                        color = if (ch.id == state.chapter?.id) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RectangleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                novelViewModel.loadChapter(ch.id)
                                showTocSheet = false
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null)
                            Text(ch.name, modifier = Modifier.weight(1f))
                            if (ch.read) Text("Read", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }, shape = RectangleShape) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Novel Typography & Layout", style = MaterialTheme.typography.titleMedium)

                Text("Reader Theme", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NovelReaderTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = prefs.novelReaderTheme == theme,
                            onClick = { novelViewModel.updateNovelPreferences(theme = theme) },
                            label = { Text(theme.label) },
                        )
                    }
                }

                Text("Font Family", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppFontChoice.entries.forEach { fc ->
                        FilterChip(
                            selected = prefs.novelFontChoice == fc,
                            onClick = { novelViewModel.updateNovelPreferences(fontChoice = fc) },
                            label = { Text(fc.label) },
                        )
                    }
                }

                Text("Font Size: ${prefs.novelFontSizeSp.toInt()} sp")
                Slider(
                    value = prefs.novelFontSizeSp,
                    onValueChange = { novelViewModel.updateNovelPreferences(fontSizeSp = it) },
                    valueRange = 12f..28f,
                )

                Text("Line Spacing: ${"%.2f".format(prefs.novelLineHeightMultiplier)}x")
                Slider(
                    value = prefs.novelLineHeightMultiplier,
                    onValueChange = { novelViewModel.updateNovelPreferences(lineHeight = it) },
                    valueRange = 1.15f..2.2f,
                )

                Text("Margins: ${prefs.novelMarginDp} dp")
                Slider(
                    value = prefs.novelMarginDp.toFloat(),
                    onValueChange = { novelViewModel.updateNovelPreferences(marginDp = it.toInt()) },
                    valueRange = 8f..40f,
                )

                Text("Alignment", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NovelTextAlign.entries.forEach { align ->
                        FilterChip(
                            selected = prefs.novelTextAlign == align,
                            onClick = { novelViewModel.updateNovelPreferences(textAlign = align) },
                            label = { Text(align.label) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Paged turning mode (off = vertical scroll)")
                    Switch(
                        checked = prefs.novelPagedMode,
                        onCheckedChange = { novelViewModel.updateNovelPreferences(pagedMode = it) },
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
