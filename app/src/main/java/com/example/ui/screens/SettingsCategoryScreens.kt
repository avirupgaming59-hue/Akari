package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferencesState
import com.example.model.LibraryDisplayMode
import com.example.model.LibrarySortMode
import com.example.model.NovelReaderTheme
import com.example.model.NovelTextAlign
import com.example.model.ReaderScaleMode
import com.example.model.ReadingMode
import com.example.model.TapZonePreset
import com.example.model.VideoAspectRatio
import com.example.ui.components.AkariSectionHeader
import com.example.ui.components.AkariSquareButton
import com.example.ui.theme.AkariThemePreset
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalAkariDesignTokens
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UniversalViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsCategoryScreen(
    categoryKey: String,
    mainViewModel: MainViewModel,
    universalViewModel: UniversalViewModel,
    onBack: () -> Unit,
    onOpenCloudBackup: () -> Unit,
    onOpenExtensionManager: () -> Unit,
    onOpenUniversalRepositories: () -> Unit,
) {
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val title = remember(categoryKey) {
        AkariSettingsCatalog.firstOrNull { it.key == categoryKey }?.title ?: "Settings"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$title Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_category_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (categoryKey) {
                "appearance" -> item { AppearanceSettingsSection(prefs, mainViewModel) }
                "library" -> item { LibrarySettingsSection(prefs, mainViewModel) }
                "manga_reader" -> item { MangaReaderSettingsSection(prefs, mainViewModel) }
                "novel_reader" -> item { NovelReaderSettingsSection(prefs, mainViewModel) }
                "video_player" -> item { VideoPlayerSettingsSection(prefs, mainViewModel) }
                "interface_nav" -> item { InterfaceSettingsSection(prefs, mainViewModel) }
                "ai_ocr" -> item { AiOcrSettingsSection(prefs, mainViewModel) }
                else -> item {
                    SystemSettingsCategoryContent(
                        categoryKey = categoryKey,
                        prefs = prefs,
                        mainViewModel = mainViewModel,
                        universalViewModel = universalViewModel,
                        onOpenCloudBackup = onOpenCloudBackup,
                        onOpenExtensionManager = onOpenExtensionManager,
                        onOpenUniversalRepositories = onOpenUniversalRepositories,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSettingsSection(prefs: AppPreferencesState, vm: MainViewModel) {
    val tokens = LocalAkariDesignTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AkariSectionHeader("Theme Mode", prefs.themeMode.label)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = prefs.themeMode == mode,
                    onClick = { vm.setThemeMode(mode) },
                    label = { Text(mode.label) },
                )
            }
        }

        AkariSectionHeader("Theme Presets", prefs.themePreset.label)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AkariThemePreset.entries.forEach { preset ->
                val selected = prefs.themePreset == preset
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { vm.setThemePreset(preset) },
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(preset.accentPreview, RoundedCornerShape(tokens.cornerRadius))
                            .border(if (selected) 3.dp else 1.dp, tokens.borderColor, RoundedCornerShape(tokens.cornerRadius)),
                    )
                    Text(preset.label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        SettingsSwitchRow("Pure White Background Override (#FFFFFF)", prefs.customBackgroundHex == 0xFFFFFFFFL) { on ->
            vm.updatePreferences { it.copy(customBackgroundHex = if (on) 0xFFFFFFFFL else null) }
        }
        SettingsSwitchRow("Black Border (#111111)", prefs.customBorderHex == 0xFF111111L) { on ->
            vm.updatePreferences { it.copy(customBorderHex = if (on) 0xFF111111L else null) }
        }
        SettingsSwitchRow("Preserve Original Full Color Artwork", prefs.preserveArtworkColor) { on ->
            vm.updatePreferences { it.copy(preserveArtworkColor = on) }
        }
        SettingsSwitchRow("AMOLED Pure Black Dark Mode", prefs.amoledBlack) { vm.setAmoledBlack(it) }
        SettingsSwitchRow("Material You Dynamic Color", prefs.dynamicColor) { vm.setDynamicColor(it) }
        SettingsSwitchRow("UI Motion Animations", prefs.enableAnimations) { on ->
            vm.updatePreferences { it.copy(enableAnimations = on) }
        }

        AkariSectionHeader("Square Geometry & Spacing")
        Text("Button & Card Corner Radius: ${prefs.cornerRadiusDp}dp (0dp = Square E-book)", style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = prefs.cornerRadiusDp.toFloat(),
            onValueChange = { v -> vm.updatePreferences { it.copy(cornerRadiusDp = v.roundToInt()) } },
            valueRange = 0f..16f,
        )
        Text("Border Thickness: ${prefs.borderThicknessDp}dp", style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = prefs.borderThicknessDp.toFloat(),
            onValueChange = { v -> vm.updatePreferences { it.copy(borderThicknessDp = v.roundToInt()) } },
            valueRange = 0f..3f,
            steps = 2,
        )
        Text("Spacing Unit: ${prefs.spacingUnitDp}dp", style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = prefs.spacingUnitDp.toFloat(),
            onValueChange = { v -> vm.updatePreferences { it.copy(spacingUnitDp = v.roundToInt()) } },
            valueRange = 4f..16f,
        )

        AkariSectionHeader("Typography & Icons")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppFontChoice.entries.forEach { font ->
                FilterChip(
                    selected = prefs.fontChoice == font,
                    onClick = { vm.updatePreferences { it.copy(fontChoice = font) } },
                    label = { Text(font.label) },
                )
            }
        }
        Text("Font Scale: ${"%.2f".format(prefs.fontScale)}x", style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = prefs.fontScale,
            onValueChange = { v -> vm.updatePreferences { it.copy(fontScale = v) } },
            valueRange = 0.8f..1.4f,
        )
        Text("Font Weight Bias: ${prefs.fontWeightBias}", style = MaterialTheme.typography.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(300 to "Light", 400 to "Regular", 500 to "Medium", 700 to "Bold").forEach { (w, lbl) ->
                FilterChip(
                    selected = prefs.fontWeightBias == w,
                    onClick = { vm.updatePreferences { it.copy(fontWeightBias = w) } },
                    label = { Text(lbl) },
                )
            }
        }
        Text("Icon Theme: ${prefs.iconTheme}", style = MaterialTheme.typography.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("OUTLINED_SQUARE", "FILLED_SQUARE", "HIGH_CONTRAST").forEach { style ->
                FilterChip(
                    selected = prefs.iconTheme == style,
                    onClick = { vm.updatePreferences { it.copy(iconTheme = style) } },
                    label = { Text(style.replace('_', ' ')) },
                )
            }
        }

        AkariSectionHeader("Custom Color Swatches (Primary / Accent / Surface / Text)")
        val swatches = listOf(0xFF111111L to "Ink", 0xFF0B57D0L to "Cobalt", 0xFF006D5BL to "Jade", 0xFFB3261EL to "Crimson", 0xFFF5F5F5L to "Paper")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            swatches.forEach { (hex, name) ->
                OutlinedButton(
                    onClick = { vm.updatePreferences { it.copy(customPrimaryHex = hex, customAccentHex = hex) } },
                    shape = RoundedCornerShape(tokens.cornerRadius),
                ) {
                    Box(Modifier.size(12.dp).background(Color(hex)))
                    Text(" Primary: $name", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        AkariSquareButton(onClick = vm::resetTheme, outlined = true, modifier = Modifier.fillMaxWidth()) {
            Text("Reset Theme to Square E-book Default")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibrarySettingsSection(prefs: AppPreferencesState, vm: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AkariSectionHeader("Display & Sorting")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LibraryDisplayMode.entries.forEach { mode ->
                FilterChip(selected = prefs.libraryDisplayMode == mode, onClick = { vm.setDisplayMode(mode) }, label = { Text(mode.label) })
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LibrarySortMode.entries.forEach { mode ->
                FilterChip(
                    selected = prefs.librarySortMode == mode,
                    onClick = { vm.setSortMode(mode, prefs.librarySortAscending) },
                    label = { Text(mode.label) },
                )
            }
        }
        SettingsSwitchRow("Auto-Update Library", prefs.autoUpdateLibrary) { on ->
            vm.updatePreferences { it.copy(autoUpdateLibrary = on) }
        }
        Text("Update Interval: Every ${prefs.autoUpdateFrequencyHours}h", style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = prefs.autoUpdateFrequencyHours.toFloat(),
            onValueChange = { v -> vm.updatePreferences { it.copy(autoUpdateFrequencyHours = v.roundToInt()) } },
            valueRange = 1f..72f,
        )
        SettingsSwitchRow("Auto-Download New Chapters", prefs.autoDownloadNewChapters) { on ->
            vm.updatePreferences { it.copy(autoDownloadNewChapters = on) }
        }
        SettingsSwitchRow("Duplicate Title Detection on Import", prefs.duplicateTitleCheck) { on ->
            vm.updatePreferences { it.copy(duplicateTitleCheck = on) }
        }
        SettingsSwitchRow("Auto-Sync Reading Trackers (AniList / MAL)", prefs.trackerAutoSync) { on ->
            vm.updatePreferences { it.copy(trackerAutoSync = on) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MangaReaderSettingsSection(prefs: AppPreferencesState, vm: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AkariSectionHeader("Reading Direction & Scale")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ReadingMode.entries.forEach { mode ->
                FilterChip(selected = prefs.defaultReadingMode == mode, onClick = { vm.setDefaultReadingMode(mode) }, label = { Text(mode.label) })
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ReaderScaleMode.entries.forEach { scale ->
                FilterChip(
                    selected = prefs.readerScaleMode == scale,
                    onClick = { vm.updatePreferences { it.copy(readerScaleMode = scale) } },
                    label = { Text(scale.label) },
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TapZonePreset.entries.forEach { tap ->
                FilterChip(
                    selected = prefs.tapZonePreset == tap,
                    onClick = { vm.updatePreferences { it.copy(tapZonePreset = tap) } },
                    label = { Text("Tap: ${tap.label}") },
                )
            }
        }
        SettingsSwitchRow("Double-Page Spread Mode", prefs.doublePageSpread) { on ->
            vm.updatePreferences { it.copy(doublePageSpread = on) }
        }
        SettingsSwitchRow("Crop White Borders", prefs.cropBorders) { on ->
            vm.updatePreferences { it.copy(cropBorders = on) }
        }
        SettingsSwitchRow("Volume Key Page Navigation", prefs.volumeKeyNavigation) { on ->
            vm.updatePreferences { it.copy(volumeKeyNavigation = on) }
        }
        SettingsSwitchRow("Grayscale Image Filter (E-Ink Aid)", prefs.readerGrayscale) { on ->
            vm.updatePreferences { it.copy(readerGrayscale = on) }
        }
        SettingsSwitchRow("Show Page Numbers", prefs.showPageNumbers) { vm.setShowPageNumbers(it) }
        SettingsSwitchRow("Keep Screen On", prefs.keepScreenOn) { vm.setKeepScreenOn(it) }
        Text("Reader Contrast: ${"%.2f".format(prefs.readerContrast)}x")
        Slider(value = prefs.readerContrast, onValueChange = { v -> vm.updatePreferences { it.copy(readerContrast = v) } }, valueRange = 0.6f..1.6f)
        Text("Reader Brightness: ${"%.2f".format(prefs.readerBrightness)}x")
        Slider(value = prefs.readerBrightness, onValueChange = { v -> vm.updatePreferences { it.copy(readerBrightness = v) } }, valueRange = 0.5f..1.3f)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NovelReaderSettingsSection(prefs: AppPreferencesState, vm: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AkariSectionHeader("Prose Typography & Reader Theme")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppFontChoice.entries.forEach { font ->
                FilterChip(
                    selected = prefs.novelFontChoice == font,
                    onClick = { vm.updatePreferences { it.copy(novelFontChoice = font) } },
                    label = { Text(font.label) },
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NovelReaderTheme.entries.forEach { theme ->
                FilterChip(
                    selected = prefs.novelReaderTheme == theme,
                    onClick = { vm.updatePreferences { it.copy(novelReaderTheme = theme) } },
                    label = { Text(theme.label) },
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NovelTextAlign.entries.forEach { align ->
                FilterChip(
                    selected = prefs.novelTextAlign == align,
                    onClick = { vm.updatePreferences { it.copy(novelTextAlign = align) } },
                    label = { Text(align.label) },
                )
            }
        }
        SettingsSwitchRow("Paginated Turning Mode (vs Scroll)", prefs.novelPagedMode) { on ->
            vm.updatePreferences { it.copy(novelPagedMode = on) }
        }
        Text("Font Size: ${prefs.novelFontSizeSp.toInt()}sp")
        Slider(value = prefs.novelFontSizeSp, onValueChange = { v -> vm.updatePreferences { it.copy(novelFontSizeSp = v) } }, valueRange = 12f..28f)
        Text("Line Spacing: ${"%.2f".format(prefs.novelLineHeightMultiplier)}x")
        Slider(value = prefs.novelLineHeightMultiplier, onValueChange = { v -> vm.updatePreferences { it.copy(novelLineHeightMultiplier = v) } }, valueRange = 1.1f..2.2f)
        Text("Page Margins: ${prefs.novelMarginDp}dp")
        Slider(value = prefs.novelMarginDp.toFloat(), onValueChange = { v -> vm.updatePreferences { it.copy(novelMarginDp = v.roundToInt()) } }, valueRange = 8f..40f)
        Text("TTS Speech Rate: ${"%.2f".format(prefs.novelTtsRate)}x")
        Slider(value = prefs.novelTtsRate, onValueChange = { v -> vm.updatePreferences { it.copy(novelTtsRate = v) } }, valueRange = 0.6f..2.2f)
        Text("TTS Voice Pitch: ${"%.2f".format(prefs.novelTtsPitch)}x")
        Slider(value = prefs.novelTtsPitch, onValueChange = { v -> vm.updatePreferences { it.copy(novelTtsPitch = v) } }, valueRange = 0.6f..1.8f)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VideoPlayerSettingsSection(prefs: AppPreferencesState, vm: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AkariSectionHeader("Media3 Playback Controls")
        Text("Preferred Resolution")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Auto", "1080p", "720p", "480p", "360p").forEach { q ->
                FilterChip(
                    selected = prefs.videoDefaultQuality == q,
                    onClick = { vm.updatePreferences { it.copy(videoDefaultQuality = q) } },
                    label = { Text(q) },
                )
            }
        }
        Text("Aspect Ratio")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VideoAspectRatio.entries.forEach { ratio ->
                FilterChip(
                    selected = prefs.videoAspectRatio == ratio,
                    onClick = { vm.updatePreferences { it.copy(videoAspectRatio = ratio) } },
                    label = { Text(ratio.label) },
                )
            }
        }
        Text("Playback Speed: ${prefs.videoPlaybackSpeed}x")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                FilterChip(
                    selected = prefs.videoPlaybackSpeed == spd,
                    onClick = { vm.updatePreferences { it.copy(videoPlaybackSpeed = spd) } },
                    label = { Text("${spd}x") },
                )
            }
        }
        SettingsSwitchRow("Picture-in-Picture (PiP)", prefs.videoPipEnabled) { on ->
            vm.updatePreferences { it.copy(videoPipEnabled = on) }
        }
        SettingsSwitchRow("Auto-Skip Intro / Outro Markers", prefs.videoSkipIntroOutro) { on ->
            vm.updatePreferences { it.copy(videoSkipIntroOutro = on) }
        }
        SettingsSwitchRow("Auto-Advance Next Episode", prefs.videoAutoNextEpisode) { on ->
            vm.updatePreferences { it.copy(videoAutoNextEpisode = on) }
        }
        SettingsSwitchRow("Hardware Video Acceleration", prefs.videoPreferHardwareDecode) { on ->
            vm.updatePreferences { it.copy(videoPreferHardwareDecode = on) }
        }
        SettingsSwitchRow("Background Audio Playback", prefs.videoBackgroundPlay) { on ->
            vm.updatePreferences { it.copy(videoBackgroundPlay = on) }
        }
        Text("Subtitle Font Size: ${prefs.videoSubtitleSizeSp.toInt()}sp")
        Slider(value = prefs.videoSubtitleSizeSp, onValueChange = { v -> vm.updatePreferences { it.copy(videoSubtitleSizeSp = v) } }, valueRange = 12f..28f)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterfaceSettingsSection(prefs: AppPreferencesState, vm: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AkariSectionHeader("Navigation & Window Controls")
        SettingsSwitchRow("5-Column Square Settings Grid", prefs.fiveColumnSettingsGrid) { on ->
            vm.updatePreferences { it.copy(fiveColumnSettingsGrid = on) }
        }
        SettingsSwitchRow("Compact Interface Mode", prefs.compactInterfaceMode) { on ->
            vm.updatePreferences { it.copy(compactInterfaceMode = on) }
        }
        SettingsSwitchRow("Gesture Reader Navigation", prefs.gestureNavigationEnabled) { on ->
            vm.updatePreferences { it.copy(gestureNavigationEnabled = on) }
        }
        SettingsSwitchRow("Show System Status Bar", prefs.showStatusBar) { on ->
            vm.updatePreferences { it.copy(showStatusBar = on) }
        }
        SettingsSwitchRow("Show System Navigation Bar", prefs.showNavigationBar) { on ->
            vm.updatePreferences { it.copy(showNavigationBar = on) }
        }
        Text("Screen Orientation")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("SYSTEM", "PORTRAIT", "LANDSCAPE").forEach { orient ->
                FilterChip(
                    selected = prefs.screenOrientation == orient,
                    onClick = { vm.updatePreferences { it.copy(screenOrientation = orient) } },
                    label = { Text(orient) },
                )
            }
        }
        Text("Library Grid Columns: ${prefs.gridSpanCount}")
        Slider(
            value = prefs.gridSpanCount.toFloat(),
            onValueChange = { v -> vm.updatePreferences { it.copy(gridSpanCount = v.roundToInt()) } },
            valueRange = 2f..5f,
            steps = 2,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiOcrSettingsSection(prefs: AppPreferencesState, vm: MainViewModel) {
    var endpoint by remember(prefs.customAiEndpoint) { mutableStateOf(prefs.customAiEndpoint) }
    var model by remember(prefs.customAiModel) { mutableStateOf(prefs.customAiModel) }
    var keyInput by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AkariSectionHeader("AI, Manga OCR & Translation")
        Text("Engine Mode", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("HYBRID" to "Hybrid (Firebase AI + ML Kit)", "FIREBASE_AI" to "Firebase AI", "MLKIT_ONLY" to "On-Device ML Kit Only", "CUSTOM_KEY" to "Custom HTTPS API").forEach { (id, lbl) ->
                FilterChip(
                    selected = prefs.aiEngineMode == id,
                    onClick = { vm.updatePreferences { it.copy(aiEngineMode = id) } },
                    label = { Text(lbl) },
                )
            }
        }
        Text("Target Translation Language", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("en" to "English", "ja" to "Japanese", "es" to "Spanish", "fr" to "French", "de" to "German", "ko" to "Korean", "zh" to "Chinese").forEach { (code, lbl) ->
                FilterChip(
                    selected = prefs.aiTargetLanguage == code,
                    onClick = { vm.updatePreferences { it.copy(aiTargetLanguage = code) } },
                    label = { Text(lbl) },
                )
            }
        }
        SettingsSwitchRow("Auto-Translate Reader Overlay", prefs.aiAutoTranslateOverlay) { on ->
            vm.updatePreferences { it.copy(aiAutoTranslateOverlay = on) }
        }
        HorizontalDivider()
        Text("Optional Custom AI Endpoint (AES-256-GCM Encrypted Key)", style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, label = { Text("HTTPS Completions Endpoint") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = keyInput,
            onValueChange = { keyInput = it },
            label = { Text(if (prefs.customAiKeyEncrypted != null) "API Key Stored (Enter to Replace)" else "Enter API Key") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    vm.updatePreferences { it.copy(customAiEndpoint = endpoint.trim(), customAiModel = model.trim()) }
                    if (keyInput.isNotBlank()) {
                        vm.saveCustomAiKey(keyInput)
                        keyInput = ""
                    } else {
                        vm.postMessage("Saved custom AI endpoint")
                    }
                },
            ) { Text("Save AI Config") }
            if (prefs.customAiKeyEncrypted != null) {
                OutlinedButton(onClick = vm::clearCustomAiKey) { Text("Clear Key") }
            }
        }
    }
}

@Composable
fun SettingsSwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
