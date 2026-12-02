package com.example.akari.ui.screens.more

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akari.data.model.AppTheme
import com.example.akari.data.model.LibraryStats
import com.example.akari.data.model.ReadingMode
import com.example.akari.data.model.ThemeMode
import com.example.akari.data.repository.AkariRepository
import com.example.akari.ui.components.AkariEmptyState
import com.example.akari.ui.screens.ai.EInkButton
import com.example.akari.ui.screens.ai.EInkCard
import com.example.akari.ui.screens.ai.EInkMetricTile
import com.example.akari.ui.screens.ai.EInkSectionHeader
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadQueueScreen(
    repository: AkariRepository,
    onBack: () -> Unit,
) {
    val queue by repository.downloadQueue.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Download Queue (${queue.size})") },
                actions = {
                    if (queue.isNotEmpty()) {
                        IconButton(onClick = { scope.launch { repository.clearDownloadQueue() } }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Clear queue")
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (queue.isEmpty()) {
            AkariEmptyState(
                icon = Icons.Rounded.Download,
                title = "No active downloads",
                subtitle = "Queued and downloading chapters appear here.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(queue, key = { it.id }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(item.manga.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${item.chapter.name} • ${item.status.label}", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(progress = { item.progress / 100f }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    repository: AkariRepository,
    onBack: () -> Unit,
) {
    val categories by repository.categories.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var newName by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Categories") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("New category name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                repository.createCategory(newName)
                                newName = ""
                            }
                        },
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Create category")
                    }
                }
            }
            items(categories, key = { it.id }) { cat ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(cat.name, style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { scope.launch { repository.deleteCategory(cat.id) } }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete category")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    repository: AkariRepository,
    onBack: () -> Unit,
) {
    val stats by repository.libraryStats.collectAsStateWithLifecycle(initialValue = LibraryStats())

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Statistics") },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                EInkMetricTile("IN LIBRARY", "${stats.libraryCount}", Modifier.weight(1f))
                EInkMetricTile("READ CH.", "${stats.readChapters}/${stats.totalChapters}", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                EInkMetricTile("DOWNLOADED", "${stats.downloadedChapters}", Modifier.weight(1f))
                EInkMetricTile("PAGES READ", "${stats.totalPagesRead}", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                EInkMetricTile("TRACKED", "${stats.trackedSeries}", Modifier.weight(1f))
                EInkMetricTile("COMPLETED", "${stats.completedSeries}", Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    repository: AkariRepository,
    onBack: () -> Unit,
    onOpenAiSettings: () -> Unit,
) {
    val appTheme by repository.preferences.appTheme.collectAsStateWithLifecycle()
    val themeMode by repository.preferences.themeMode.collectAsStateWithLifecycle()
    val amoled by repository.preferences.amoledDark.collectAsStateWithLifecycle()
    val readerMode by repository.preferences.defaultReadingMode.collectAsStateWithLifecycle()
    val keepScreenOn by repository.preferences.keepScreenOn.collectAsStateWithLifecycle()
    val wifiOnly by repository.preferences.wifiOnlyDownloads.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var backupPreview by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Settings") },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                EInkCard {
                    EInkSectionHeader(
                        title = "AKARI AI System Settings",
                        subtitle = "Configure Coordinator, Low-RAM, RAG, Security & all 19 AI Specialists",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EInkButton(text = "Open AI Settings", onClick = onOpenAiSettings, modifier = Modifier.fillMaxWidth())
                }
            }
            item { EInkSectionHeader(title = "Appearance") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEach { mode ->
                        OutlinedButton(
                            onClick = { repository.preferences.setThemeMode(mode) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (themeMode == mode) "[${mode.label.substringBefore(" ")}]" else mode.label.substringBefore(" "))
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(AppTheme.TOKYO_NIGHT, AppTheme.TACHIYOMI, AppTheme.CATPPUCCIN).forEach { t ->
                        OutlinedButton(
                            onClick = { repository.preferences.setAppTheme(t) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (appTheme == t) "* ${t.label.substringBefore(" ")}" else t.label.substringBefore(" "))
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { repository.preferences.setAmoledDark(!amoled) }.padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Pure Black AMOLED Dark Mode", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = amoled, onCheckedChange = repository.preferences::setAmoledDark)
                }
            }
            item { HorizontalDivider() }
            item { EInkSectionHeader(title = "Reader & Downloads") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    ReadingMode.entries.take(3).forEach { m ->
                        OutlinedButton(
                            onClick = { repository.preferences.setDefaultReadingMode(m) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (readerMode == m) "[${m.name.take(4)}]" else m.name.take(4))
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Keep screen on while reading")
                    Switch(checked = keepScreenOn, onCheckedChange = repository.preferences::setKeepScreenOn)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Wi-Fi only downloads")
                    Switch(checked = wifiOnly, onCheckedChange = repository.preferences::setWifiOnlyDownloads)
                }
            }
            item { HorizontalDivider() }
            item {
                Button(
                    onClick = {
                        scope.launch {
                            backupPreview = repository.exportBackupJson().take(360)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Export Library Backup JSON")
                }
            }
            backupPreview?.let { preview ->
                item {
                    EInkCard { Text(preview, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("About AKARI") },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            EInkCard {
                Text("AKARI — AI-Powered Reader & Universal Hub", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text("• 19 Modular AI Specialists + Low-RAM Coordinator + Local RAG", style = MaterialTheme.typography.bodySmall)
                Text("• Firebase AI Logic (gemini-4-hydrogen -> gemini-3.5-flash-lite) + App Check", style = MaterialTheme.typography.bodySmall)
                Text("• Metadata-safe HTTPS Universal Repositories (Zero untrusted code execution)", style = MaterialTheme.typography.bodySmall)
                Text("• Strict Voice AI Exclusion: 100% visual & text accessible", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
