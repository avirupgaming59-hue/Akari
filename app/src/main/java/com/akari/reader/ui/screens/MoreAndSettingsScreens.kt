package com.akari.reader.ui.screens

import android.text.format.Formatter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.akari.reader.core.media.SubtitleParser
import com.akari.reader.core.model.AnimePreferences
import com.akari.reader.core.model.DownloadPreferences
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.MangaPreferences
import com.akari.reader.core.model.MangaScaleMode
import com.akari.reader.core.model.NovelFontFamily
import com.akari.reader.core.model.NovelPreferences
import com.akari.reader.core.model.NovelReadingLayout
import com.akari.reader.core.model.NovelSurfaceTheme
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.core.model.ReaderOrientation
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.core.model.StoragePreferences
import com.akari.reader.data.local.DownloadTaskEntity
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.components.AkariSquareCard
import com.akari.reader.ui.components.AkariTopBar
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.LocalAkariDesignTokens

@Composable
fun MoreScreen(
    downloadsCount: Int,
    extensionsCount: Int,
    activeLanguageCode: String,
    driveConnected: Boolean = false,
    onOpenDownloads: () -> Unit,
    onOpenExtensions: () -> Unit,
    onOpenAiWorkspace: () -> Unit,
    onOpenStorageManager: () -> Unit = {},
    onOpenGoogleDrive: () -> Unit = {},
    onOpenCloudWebView: () -> Unit = {},
    onOpenThemeStudio: () -> Unit,
    onOpenLanguageManager: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAkariStrings.current

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Text(
                text = strings.navMore,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        item {
            MoreActionTile(
                icon = Icons.Filled.AutoAwesome,
                title = strings.aiWorkspace,
                subtitle = "Gemini, Custom APIs, OCR, Translation & Extension Author",
                tag = "more_ai_workspace",
                highlighted = true,
                onClick = onOpenAiWorkspace,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Download,
                title = strings.downloads,
                subtitle = "$downloadsCount queued or saved tasks",
                tag = "more_downloads",
                onClick = onOpenDownloads,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.FolderSpecial,
                title = "Storage & SD Card (SAF)",
                subtitle = "AKARI folders, duplicate scan, migration & cache cleanup",
                tag = "more_storage_manager",
                onClick = onOpenStorageManager,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.CloudQueue,
                title = "Google Drive Cloud",
                subtitle = if (driveConnected) "Connected • Browse, import, stream & backup" else "Connect Drive with explicit Google OAuth consent",
                tag = "more_google_drive",
                onClick = onOpenGoogleDrive,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Public,
                title = "Cloud Library WebView",
                subtitle = "HTTPS-locked personal web library",
                tag = "more_cloud_webview",
                onClick = onOpenCloudWebView,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Extension,
                title = strings.extensions,
                subtitle = "$extensionsCount installed sources",
                tag = "more_extensions",
                onClick = onOpenExtensions,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.ColorLens,
                title = strings.themeStudio,
                subtitle = "Light, Dark, AMOLED Black & accents",
                tag = "more_theme_studio",
                onClick = onOpenThemeStudio,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Language,
                title = strings.languageManager,
                subtitle = "Active: ${activeLanguageCode.uppercase()} • EN / বাংলা / 日本語",
                tag = "more_language_manager",
                onClick = onOpenLanguageManager,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Backup,
                title = "Encrypted Backup & Restore",
                subtitle = "AES-256-GCM .akarienc archive",
                tag = "more_backup_restore",
                onClick = onOpenBackupRestore,
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Settings,
                title = strings.coreSettings,
                subtitle = "Manga, Novel, Anime, Downloads, Storage & Privacy",
                tag = "more_core_settings",
                onClick = onOpenSettings,
            )
        }
    }
}

@Composable
private fun MoreActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    val tokens = LocalAkariDesignTokens.current
    AkariSquareCard(
        containerColor = if (highlighted) tokens.colors.highlightColor else tokens.colors.cardBackground,
        borderColor = if (highlighted) tokens.colors.primaryAccent else tokens.colors.borderColor,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) {
                    tokens.colors.primaryAccent
                } else {
                    tokens.colors.iconColor
                },
                modifier = Modifier.size(26.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (highlighted) {
                        tokens.colors.onHighlight
                    } else {
                        tokens.colors.textColor
                    },
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (highlighted) {
                        tokens.colors.onHighlight.copy(alpha = 0.8f)
                    } else {
                        tokens.colors.mutedText
                    },
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = tokens.colors.iconColor,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
    downloads: List<DownloadTaskEntity>,
    downloadPreferences: DownloadPreferences = DownloadPreferences(),
    onBack: () -> Unit,
    onPauseTask: (String) -> Unit = {},
    onResumeTask: (String) -> Unit = {},
    onCancelTask: (String) -> Unit = {},
    onRetryTask: (String) -> Unit = {},
    onBoostPriority: (String, Int) -> Unit = { _, _ -> },
    onDeleteTask: (String) -> Unit,
    onClearCompleted: () -> Unit,
    onUpdateDownloadPrefs: ((DownloadPreferences) -> DownloadPreferences) -> Unit = {},
) {
    val context = LocalContext.current
    val strings = LocalAkariStrings.current

    val tokens = LocalAkariDesignTokens.current
    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            AkariTopBar(
                title = { Text(strings.downloads) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("downloads_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (downloads.any { it.status == DownloadStatus.COMPLETED || it.status == DownloadStatus.CANCELLED }) {
                        TextButton(onClick = onClearCompleted) {
                            Text(strings.clearAll)
                        }
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 80.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text("Download Queue Settings", style = MaterialTheme.typography.titleMedium)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Concurrency:", style = MaterialTheme.typography.bodyMedium)
                            (1..4).forEach { count ->
                                FilterChip(
                                    selected = downloadPreferences.maxConcurrentDownloads == count,
                                    onClick = { onUpdateDownloadPrefs { it.copy(maxConcurrentDownloads = count) } },
                                    label = { Text("$count") },
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Wi-Fi Only Downloads")
                            Switch(
                                checked = downloadPreferences.wifiOnly,
                                onCheckedChange = { v -> onUpdateDownloadPrefs { it.copy(wifiOnly = v) } },
                            )
                        }
                    }
                }
            }

            if (downloads.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(52.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No queued or completed downloads.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(downloads, key = { it.id }) { task ->
                    AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.mediaTitle, style = MaterialTheme.typography.titleMedium)
                                    val bytesInfo = if (task.bytesDownloaded > 0L) {
                                        " • ${Formatter.formatFileSize(context, task.bytesDownloaded)}"
                                    } else {
                                        ""
                                    }
                                    Text(
                                        text = "${task.chapterTitle} • ${task.status.name}$bytesInfo",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    when (task.status) {
                                        DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING -> {
                                            IconButton(onClick = { onPauseTask(task.id) }) {
                                                Icon(Icons.Filled.Pause, contentDescription = "Pause download")
                                            }
                                            IconButton(onClick = { onBoostPriority(task.id, task.priority + 1) }) {
                                                Icon(Icons.Filled.ArrowUpward, contentDescription = "Prioritize download")
                                            }
                                            IconButton(onClick = { onCancelTask(task.id) }) {
                                                Icon(Icons.Filled.Cancel, contentDescription = "Cancel download")
                                            }
                                        }
                                        DownloadStatus.PAUSED -> {
                                            IconButton(onClick = { onResumeTask(task.id) }) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = "Resume download")
                                            }
                                            IconButton(onClick = { onCancelTask(task.id) }) {
                                                Icon(Icons.Filled.Cancel, contentDescription = "Cancel download")
                                            }
                                        }
                                        DownloadStatus.FAILED, DownloadStatus.CANCELLED -> {
                                            IconButton(onClick = { onRetryTask(task.id) }) {
                                                Icon(Icons.Filled.Refresh, contentDescription = "Retry download")
                                            }
                                            IconButton(onClick = { onDeleteTask(task.id) }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete download")
                                            }
                                        }
                                        DownloadStatus.COMPLETED -> {
                                            IconButton(onClick = { onDeleteTask(task.id) }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove task record")
                                            }
                                        }
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { task.progressPercent.coerceIn(0, 100) / 100f },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            task.errorMessage?.let { err ->
                                Text(
                                    text = err,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoreSettingsScreen(
    floatingAiOrbEnabled: Boolean,
    readerPreferences: ReaderPreferences,
    storagePreferences: StoragePreferences = readerPreferences.storage,
    onToggleFloatingOrb: (Boolean) -> Unit,
    onSetMangaReaderMode: (ReaderMode) -> Unit,
    onUpdateMangaPrefs: ((MangaPreferences) -> MangaPreferences) -> Unit = {},
    onUpdateNovelPrefs: ((NovelPreferences) -> NovelPreferences) -> Unit = {},
    onResetNovelPrefs: () -> Unit = {},
    onUpdateAnimePrefs: ((AnimePreferences) -> AnimePreferences) -> Unit = {},
    onUpdateDownloadPrefs: ((DownloadPreferences) -> DownloadPreferences) -> Unit = {},
    onUpdateStoragePrefs: ((StoragePreferences) -> StoragePreferences) -> Unit = {},
    onSaveCloudUrl: (String) -> Unit = {},
    onOpenStorageManager: () -> Unit = {},
    onOpenGoogleDrive: () -> Unit = {},
    onOpenBackupRestore: () -> Unit = {},
    onBack: () -> Unit,
) {
    val strings = LocalAkariStrings.current
    val mangaPrefs = readerPreferences.manga
    val novelPrefs = readerPreferences.novel
    val animePrefs = readerPreferences.anime
    val downloadPrefs = readerPreferences.downloads
    var cloudUrlDraft by remember(storagePreferences.cloudLibraryOriginUrl) {
        mutableStateOf(storagePreferences.cloudLibraryOriginUrl)
    }

    val tokens = LocalAkariDesignTokens.current
    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            AkariTopBar(
                title = { Text(strings.coreSettings) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SettingsSectionCard(title = "General") {
                    SettingsSwitchRow(
                        label = strings.floatingAiOrb,
                        checked = floatingAiOrbEnabled,
                        onCheckedChange = onToggleFloatingOrb,
                        modifier = Modifier.testTag("toggle_floating_orb_switch"),
                    )
                }
            }

            item {
                SettingsSectionCard(title = "Manga Reader Defaults") {
                    Text("Reading Direction / Layout", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        ReaderMode.entries.forEach { mode ->
                            val label = when (mode) {
                                ReaderMode.VERTICAL_WEBTOON -> "Webtoon"
                                ReaderMode.CONTINUOUS_VERTICAL -> "Continuous"
                                ReaderMode.LEFT_TO_RIGHT -> "LTR"
                                ReaderMode.RIGHT_TO_LEFT -> "RTL"
                                ReaderMode.DOUBLE_PAGE -> "Double"
                                ReaderMode.AUTO_SPREAD -> "Auto Spread"
                            }
                            FilterChip(
                                selected = mangaPrefs.readerMode == mode,
                                onClick = {
                                    onSetMangaReaderMode(mode)
                                    onUpdateMangaPrefs { it.copy(readerMode = mode) }
                                },
                                label = { Text(label) },
                            )
                        }
                    }
                    Text("Scale Mode", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        MangaScaleMode.entries.forEach { sm ->
                            FilterChip(
                                selected = mangaPrefs.scaleMode == sm,
                                onClick = { onUpdateMangaPrefs { it.copy(scaleMode = sm) } },
                                label = { Text(sm.label) },
                            )
                        }
                    }
                    Text("Orientation Lock", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReaderOrientation.entries.forEach { ori ->
                            FilterChip(
                                selected = mangaPrefs.orientation == ori,
                                onClick = { onUpdateMangaPrefs { it.copy(orientation = ori) } },
                                label = { Text(ori.label) },
                            )
                        }
                    }
                    SettingsSwitchRow("Auto Border Crop", mangaPrefs.borderCropEnabled) { v ->
                        onUpdateMangaPrefs { it.copy(borderCropEnabled = v) }
                    }
                    SettingsSwitchRow("Keep Screen Awake", mangaPrefs.keepScreenAwake) { v ->
                        onUpdateMangaPrefs { it.copy(keepScreenAwake = v) }
                    }
                    Text("Image Disk Cache Limit: ${mangaPrefs.diskCacheLimitMb} MB")
                    Slider(
                        value = mangaPrefs.diskCacheLimitMb.toFloat(),
                        onValueChange = { mb -> onUpdateMangaPrefs { it.copy(diskCacheLimitMb = mb.toInt()) } },
                        valueRange = 50f..1024f,
                    )
                }
            }

            item {
                SettingsSectionCard(title = "Novel Reader Defaults") {
                    Text("Layout Mode", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        NovelReadingLayout.entries.forEach { layout ->
                            FilterChip(
                                selected = novelPrefs.readingLayout == layout,
                                onClick = { onUpdateNovelPrefs { it.copy(readingLayout = layout) } },
                                label = { Text(layout.label) },
                            )
                        }
                    }
                    Text("Font Family", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        NovelFontFamily.entries.forEach { ff ->
                            FilterChip(
                                selected = novelPrefs.fontFamily == ff,
                                onClick = { onUpdateNovelPrefs { it.copy(fontFamily = ff) } },
                                label = { Text(ff.name) },
                            )
                        }
                    }
                    Text("Surface Theme", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        NovelSurfaceTheme.entries.forEach { st ->
                            FilterChip(
                                selected = novelPrefs.surfaceTheme == st,
                                onClick = { onUpdateNovelPrefs { it.copy(surfaceTheme = st) } },
                                label = { Text(st.name.replace('_', ' ')) },
                            )
                        }
                    }
                    Text("Font Size: ${novelPrefs.fontSizeSp.toInt()}sp")
                    Slider(
                        value = novelPrefs.fontSizeSp,
                        onValueChange = { sz -> onUpdateNovelPrefs { it.copy(fontSizeSp = sz) } },
                        valueRange = 13f..28f,
                    )
                    SettingsSwitchRow("Tap Edges to Turn Pages", novelPrefs.tapToTurnPages) { v ->
                        onUpdateNovelPrefs { it.copy(tapToTurnPages = v) }
                    }
                    SettingsSwitchRow("Show Reading Word/Time Stats", novelPrefs.showReadingStats) { v ->
                        onUpdateNovelPrefs { it.copy(showReadingStats = v) }
                    }
                    OutlinedButton(onClick = onResetNovelPrefs) {
                        Text("Reset Novel Defaults")
                    }
                }
            }

            item {
                SettingsSectionCard(title = "Anime Viewer Defaults") {
                    SettingsSwitchRow("Auto-Play Next Episode", animePrefs.autoPlayNextEpisode) { v ->
                        onUpdateAnimePrefs { it.copy(autoPlayNextEpisode = v) }
                    }
                    SettingsSwitchRow("Touch Gestures (Brightness/Volume/Seek)", animePrefs.gesturesEnabled) { v ->
                        onUpdateAnimePrefs { it.copy(gesturesEnabled = v) }
                    }
                    SettingsSwitchRow("Picture-in-Picture (PiP)", animePrefs.pipEnabled) { v ->
                        onUpdateAnimePrefs { it.copy(pipEnabled = v) }
                    }
                    SettingsSwitchRow("Keep Screen Awake", animePrefs.keepScreenAwake) { v ->
                        onUpdateAnimePrefs { it.copy(keepScreenAwake = v) }
                    }
                    Text("Skip Intro Jump: +${animePrefs.skipIntroSeconds}s")
                    Slider(
                        value = animePrefs.skipIntroSeconds.toFloat(),
                        onValueChange = { sec -> onUpdateAnimePrefs { it.copy(skipIntroSeconds = sec.toInt()) } },
                        valueRange = 15f..150f,
                    )
                    Text("Subtitle Charset", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        SubtitleParser.SUPPORTED_CHARSETS.forEach { cs ->
                            FilterChip(
                                selected = animePrefs.subtitleCharset == cs,
                                onClick = { onUpdateAnimePrefs { it.copy(subtitleCharset = cs) } },
                                label = { Text(cs) },
                            )
                        }
                    }
                }
            }

            item {
                SettingsSectionCard(title = "Downloads") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Max Concurrent:")
                        (1..4).forEach { count ->
                            FilterChip(
                                selected = downloadPrefs.maxConcurrentDownloads == count,
                                onClick = { onUpdateDownloadPrefs { it.copy(maxConcurrentDownloads = count) } },
                                label = { Text("$count") },
                            )
                        }
                    }
                    SettingsSwitchRow("Wi-Fi Only", downloadPrefs.wifiOnly) { v ->
                        onUpdateDownloadPrefs { it.copy(wifiOnly = v) }
                    }
                    SettingsSwitchRow("Skip Duplicate Tasks", downloadPrefs.skipDuplicates) { v ->
                        onUpdateDownloadPrefs { it.copy(skipDuplicates = v) }
                    }
                }
            }

            item {
                SettingsSectionCard(title = "Storage, Google Drive & Security") {
                    Text("Active Backend: ${storagePreferences.activeBackend.label}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenStorageManager) {
                            Text("Storage Manager")
                        }
                        OutlinedButton(onClick = onOpenGoogleDrive) {
                            Text("Google Drive")
                        }
                        OutlinedButton(onClick = onOpenBackupRestore) {
                            Text("Backups")
                        }
                    }
                    Text("Cache Cap: ${storagePreferences.cacheCapMb} MB")
                    Slider(
                        value = storagePreferences.cacheCapMb.toFloat(),
                        onValueChange = { mb -> onUpdateStoragePrefs { it.copy(cacheCapMb = mb.toInt()) } },
                        valueRange = 50f..2048f,
                    )
                }
            }

            item {
                SettingsSectionCard(title = "Cloud Library WebView Origin") {
                    OutlinedTextField(
                        value = cloudUrlDraft,
                        onValueChange = { cloudUrlDraft = it },
                        label = { Text("HTTPS Server URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { onSaveCloudUrl(cloudUrlDraft) },
                        enabled = cloudUrlDraft.isBlank() || cloudUrlDraft.startsWith("https://", ignoreCase = true),
                    ) {
                        Text("Save Origin URL")
                    }
                }
            }

            item {
                SettingsSectionCard(title = strings.noticesAndLicenses) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("AKARI (আকারি)", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Built on Kotlin & Jetpack Compose with Mihon-inspired navigation (Apache-2.0," +
                            "github.com/mihonapp/mihon), Media3 ExoPlayer, Room, Coil, Play Services Auth, and" +
                            "Firebase AI Logic.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val tokens = LocalAkariDesignTokens.current
    AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = tokens.colors.primaryAccent,
            )
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
