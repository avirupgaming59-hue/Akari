package com.akari.reader.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.akari.reader.core.model.DownloadStatus
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.data.local.DownloadTaskEntity
import com.akari.reader.localization.LocalAkariStrings

@Composable
fun MoreScreen(
    downloadsCount: Int,
    extensionsCount: Int,
    activeLanguageCode: String,
    onOpenDownloads: () -> Unit,
    onOpenExtensions: () -> Unit,
    onOpenAiWorkspace: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onOpenLanguageManager: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAkariStrings.current

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = strings.navMore,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        item {
            MoreActionTile(
                icon = Icons.Filled.AutoAwesome,
                title = strings.aiWorkspace,
                subtitle = "Built-in Gemini, Custom AI APIs, OCR, Translation & Extension Author",
                tag = "more_ai_workspace",
                highlighted = true,
                onClick = onOpenAiWorkspace
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Download,
                title = strings.downloads,
                subtitle = "$downloadsCount download tasks",
                tag = "more_downloads",
                onClick = onOpenDownloads
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Extension,
                title = strings.extensions,
                subtitle = "$extensionsCount approved declarative adapters",
                tag = "more_extensions",
                onClick = onOpenExtensions
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.ColorLens,
                title = strings.themeStudio,
                subtitle = "Light, Dark, Pure AMOLED Black & custom accent colors",
                tag = "more_theme_studio",
                onClick = onOpenThemeStudio
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Language,
                title = strings.languageManager,
                subtitle = "Active: ${activeLanguageCode.uppercase()} • EN / বাংলা / 日本語 + Custom",
                tag = "more_language_manager",
                onClick = onOpenLanguageManager
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Backup,
                title = "Encrypted Backup & Restore",
                subtitle = "AES-256-GCM encrypted library, progress & settings export",
                tag = "more_backup_restore",
                onClick = onOpenBackupRestore
            )
        }
        item {
            MoreActionTile(
                icon = Icons.Filled.Settings,
                title = strings.coreSettings,
                subtitle = "Reader defaults, floating AI orb flag & licenses",
                tag = "more_core_settings",
                onClick = onOpenSettings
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
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(26.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (highlighted) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (highlighted) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(
    downloads: List<DownloadTaskEntity>,
    onBack: () -> Unit,
    onDeleteTask: (String) -> Unit,
    onClearCompleted: () -> Unit
) {
    val strings = LocalAkariStrings.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.downloads) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (downloads.any { it.status == DownloadStatus.COMPLETED }) {
                        TextButton(onClick = onClearCompleted) {
                            Text(strings.clearAll)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (downloads.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No queued or completed chapter downloads.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = 80.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(downloads, key = { it.id }) { task ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.mediaTitle, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${task.chapterTitle} • ${task.status.name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete download")
                                }
                            }
                            LinearProgressIndicator(
                                progress = { task.progressPercent / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            task.errorMessage?.let { err ->
                                Text(
                                    text = err,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium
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
    onToggleFloatingOrb: (Boolean) -> Unit,
    onSetMangaReaderMode: (ReaderMode) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAkariStrings.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.coreSettings) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 80.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.floatingAiOrb, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Show draggable AI entry orb over primary reading screens",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = floatingAiOrbEnabled,
                            onCheckedChange = onToggleFloatingOrb,
                            modifier = Modifier.testTag("toggle_floating_orb_switch")
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(strings.readerPreferences, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Default Manga Reading Direction",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReaderMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = readerPreferences.mangaReaderMode == mode,
                                    onClick = { onSetMangaReaderMode(mode) },
                                    label = {
                                        Text(
                                            when (mode) {
                                                ReaderMode.VERTICAL_WEBTOON -> "Webtoon"
                                                ReaderMode.LEFT_TO_RIGHT -> "LTR"
                                                ReaderMode.RIGHT_TO_LEFT -> "RTL"
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.noticesAndLicenses, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "AKARI (আকারি) preserves the Mihon-style reading workflow as its UX reference (Apache-2.0, github.com/mihonapp/mihon). Built with Jetpack Compose, Media3, Room, Coil, and Firebase AI Logic.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
