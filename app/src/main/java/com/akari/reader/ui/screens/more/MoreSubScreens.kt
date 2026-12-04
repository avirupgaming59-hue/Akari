package com.akari.reader.ui.screens.more

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akari.reader.data.local.CategoryEntity
import com.akari.reader.data.model.AppThemeId
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.ThemeMode
import com.akari.reader.ui.components.EmptyStateView
import com.akari.reader.ui.theme.paletteFor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    viewModel: MoreViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreate by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<CategoryEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Categories") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreate = true },
                modifier = Modifier.testTag("add_category_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add category")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.categories, key = { it.id }) { cat ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(cat.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.moveCategory(cat, up = true) }) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move up")
                        }
                        IconButton(onClick = { viewModel.moveCategory(cat, up = false) }) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move down")
                        }
                        IconButton(onClick = { renameTarget = cat }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Rename category")
                        }
                        if (cat.name != "Default") {
                            IconButton(onClick = { viewModel.deleteCategory(cat.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete category")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create category") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        viewModel.createCategory(name)
                        showCreate = false
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancel") }
            },
        )
    }

    renameTarget?.let { target ->
        var name by remember(target.id) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename category") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        viewModel.renameCategory(target, name)
                        renameTarget = null
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadQueueScreen(
    viewModel: MoreViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Download queue") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.downloads.isNotEmpty()) {
                        TextButton(onClick = viewModel::clearDownloads) {
                            Text("Clear")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        if (state.downloads.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Download,
                title = "Download queue is empty",
                subtitle = "Queue chapters from any title's detail page for offline reading.",
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.downloads, key = { it.id }) { dl ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dl.mangaTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${dl.chapterName} • ${dl.status.label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { viewModel.cancelDownload(dl.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove download")
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (dl.progress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: MoreViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stats = state.stats
    val hours = stats.totalReadDurationMs / 3_600_000L
    val mins = (stats.totalReadDurationMs % 3_600_000L) / 60_000L

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                StatCard(
                    title = "Library overview",
                    rows = listOf(
                        "In library" to stats.libraryCount.toString(),
                        "Started" to stats.startedCount.toString(),
                        "Completed" to stats.completedCount.toString(),
                        "Local titles" to stats.localCount.toString(),
                    ),
                )
            }
            item {
                StatCard(
                    title = "Chapters & reading time",
                    rows = listOf(
                        "Total chapters" to stats.totalChapters.toString(),
                        "Read chapters" to stats.readChapters.toString(),
                        "Downloaded" to stats.downloadedChapters.toString(),
                        "Read duration" to "${hours}h ${mins}m",
                    ),
                )
            }
            item {
                StatCard(
                    title = "Trackers",
                    rows = listOf(
                        "Tracked titles" to stats.trackedCount.toString(),
                        "Mean score" to if (stats.meanScore > 0f) "${"%.1f".format(stats.meanScore)} / 10" else "—",
                    ),
                )
            }
        }
    }
}

@Composable
private fun StatCard(title: String, rows: List<Pair<String, String>>) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            rows.forEach { (label, value) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataStorageScreen(
    viewModel: MoreViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray())
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar("Backup exported")
                }.onFailure {
                    snackbarHostState.showSnackbar("Export failed: ${it.message}")
                }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (raw != null) {
                    viewModel.restoreBackupJson(raw)
                }
            }
        }
    }

    LaunchedEffect(state.backupMessage) {
        state.backupMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBackupMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Data and storage") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Create a local JSON backup of your library, categories, notes, reading progress, trackers, and glossary.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { exportLauncher.launch("akari-backup.json") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_backup_button"),
            ) {
                Icon(Icons.Rounded.Backup, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Create backup (JSON)")
            }
            OutlinedButton(
                onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("restore_backup_button"),
            ) {
                Icon(Icons.Rounded.Restore, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Restore backup")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsMainScreen(
    onBack: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenUniversalExtensions: () -> Unit,
    onOpenAiWorkspace: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                SettingsNavCard(Icons.Rounded.Palette, "Appearance", "9 themes, Light/Dark/System, AMOLED", "settings_appearance") {
                    onOpenCategory("appearance")
                }
            }
            item {
                SettingsNavCard(Icons.Rounded.MenuBook, "Library & Reader", "Grid columns, default reading direction, display", "settings_reader") {
                    onOpenCategory("reader")
                }
            }
            item {
                SettingsNavCard(Icons.Rounded.Lock, "Security", "Biometric app lock and privacy", "settings_security") {
                    onOpenCategory("security")
                }
            }
            item {
                SettingsNavCard(Icons.Rounded.Extension, "Universal Extensions", "HTTPS repository trust and manifest guardrails", "settings_extensions") {
                    onOpenUniversalExtensions()
                }
            }
            item {
                SettingsNavCard(Icons.Rounded.AutoAwesome, "AKARI AI Workspace", "Optional endpoint, translation style & glossary", "settings_ai") {
                    onOpenAiWorkspace()
                }
            }
        }
    }
}

@Composable
private fun SettingsNavCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsDetailScreen(
    category: String,
    viewModel: MoreViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (category) {
                            "appearance" -> "Appearance"
                            "reader" -> "Library & Reader"
                            else -> "Security"
                        },
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (category) {
                "appearance" -> {
                    item {
                        Text("Theme mode", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    label = { Text(mode.label) },
                                )
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pure black dark mode (AMOLED)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "True #000000 background in dark mode",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(checked = settings.amoledDark, onCheckedChange = viewModel::setAmoledDark)
                        }
                    }
                    item {
                        Text("Color scheme", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(AppThemeId.entries) { themeId ->
                                val palette = paletteFor(themeId)
                                val selected = settings.appTheme == themeId
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.dark.surfaceContainer,
                                    modifier = Modifier
                                        .width(124.dp)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) palette.dark.primary else Color.Transparent,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { viewModel.setAppTheme(themeId) }
                                        .testTag("theme_swatch_${themeId.name.lowercase()}"),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(Modifier.size(18.dp).clip(CircleShape).background(palette.dark.primary))
                                            Box(Modifier.size(18.dp).clip(CircleShape).background(palette.dark.secondary))
                                            Box(Modifier.size(18.dp).clip(CircleShape).background(palette.dark.tertiary))
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = themeId.displayName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.dark.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "reader" -> {
                    item {
                        Text("Grid columns: ${settings.gridColumns}", style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = settings.gridColumns.toFloat(),
                            onValueChange = { viewModel.setGridColumns(it.toInt()) },
                            valueRange = 2f..5f,
                            steps = 2,
                        )
                    }
                    item {
                        Text("Default reading mode", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReadingMode.entries.filter { it != ReadingMode.DEFAULT }.forEach { mode ->
                                FilterChip(
                                    selected = settings.defaultReadingMode == mode,
                                    onClick = { viewModel.setDefaultReadingMode(mode) },
                                    label = { Text(mode.label) },
                                )
                            }
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Keep screen on while reading", modifier = Modifier.weight(1f))
                            Switch(checked = settings.keepScreenOn, onCheckedChange = viewModel::setKeepScreenOn)
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Show page number indicator", modifier = Modifier.weight(1f))
                            Switch(checked = settings.showPageNumber, onCheckedChange = viewModel::setShowPageNumber)
                        }
                    }
                }

                else -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Require unlock on launch", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Gates library access with biometric or device credential authentication.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.appLockEnabled,
                                onCheckedChange = viewModel::setAppLockEnabled,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AkariAiWorkspaceScreen(
    viewModel: MoreViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val cfg = state.settings.aiConfig

    var enabled by remember(cfg.enabled) { mutableStateOf(cfg.enabled) }
    var providerName by remember(cfg.providerName) { mutableStateOf(cfg.providerName) }
    var endpointUrl by remember(cfg.endpointUrl) { mutableStateOf(cfg.endpointUrl) }
    var modelName by remember(cfg.modelName) { mutableStateOf(cfg.modelName) }
    var timeout by remember(cfg.timeoutSeconds) { mutableIntStateOf(cfg.timeoutSeconds) }
    var targetLanguage by remember(cfg.targetLanguage) { mutableStateOf(cfg.targetLanguage) }
    var translationStyle by remember(cfg.translationStyle) { mutableStateOf(cfg.translationStyle) }
    var apiKeyInput by remember { mutableStateOf("") }
    var sampleText by remember { mutableStateOf("暁の空の下で、古い約束を思い出した。") }
    var showAddGlossary by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AKARI AI Workspace") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable AKARI AI features", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "User-owned HTTPS endpoint. Never bundled with hardcoded keys.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                            modifier = Modifier.testTag("ai_enable_switch"),
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = providerName,
                    onValueChange = { providerName = it },
                    label = { Text("Provider name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = endpointUrl,
                    onValueChange = { endpointUrl = it },
                    label = { Text("OpenAI-compatible HTTPS endpoint URL") },
                    placeholder = { Text("https://api.example.com/v1/chat/completions") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = modelName,
                    onValueChange = { modelName = it },
                    label = { Text("Model") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    label = {
                        Text(
                            if (state.settings.aiApiKeyConfigured) "API Key (stored locally — enter to replace)"
                            else "API Key (stored locally on device)",
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text("Timeout: ${timeout}s", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = timeout.toFloat(),
                    onValueChange = { timeout = it.toInt() },
                    valueRange = 10f..90f,
                )
            }

            item {
                Text("Target language", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English", "Spanish", "French", "Indonesian").forEach { lang ->
                        FilterChip(
                            selected = targetLanguage == lang,
                            onClick = { targetLanguage = lang },
                            label = { Text(lang) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Translation style", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Natural Manga", "Literal", "Light Novel").forEach { style ->
                        FilterChip(
                            selected = translationStyle == style,
                            onClick = { translationStyle = style },
                            label = { Text(style) },
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            viewModel.saveAiWorkspace(
                                cfg.copy(
                                    enabled = enabled,
                                    providerName = providerName,
                                    endpointUrl = endpointUrl,
                                    modelName = modelName,
                                    timeoutSeconds = timeout,
                                    targetLanguage = targetLanguage,
                                    translationStyle = translationStyle,
                                ),
                                newApiKey = apiKeyInput.takeIf { it.isNotBlank() },
                            )
                            apiKeyInput = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_save_button"),
                    ) {
                        Text("Save Settings")
                    }
                    OutlinedButton(
                        enabled = !state.isAiBusy,
                        onClick = viewModel::testAiConnection,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (state.isAiBusy) "Testing..." else "Test Connection")
                    }
                }
                state.aiStatusMessage?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Passage Sandbox", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = sampleText,
                    onValueChange = { sampleText = it },
                    label = { Text("Source text") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    enabled = !state.isAiBusy,
                    onClick = { viewModel.translateSample(sampleText, null) },
                ) {
                    Text("Translate Passage")
                }
                state.aiTranslationOutput?.let { out ->
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(out, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Translation Glossary", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showAddGlossary = true }) {
                        Text("Add Term")
                    }
                }
            }

            items(state.glossary, key = { it.id }) { term ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${term.sourceTerm} → ${term.targetTerm}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${term.seriesTitle}${if (term.note.isNotBlank()) " • ${term.note}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { viewModel.deleteGlossary(term.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete glossary term")
                        }
                    }
                }
            }
        }
    }

    if (showAddGlossary) {
        var source by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        var series by remember { mutableStateOf("Global") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddGlossary = false },
            title = { Text("Add glossary term") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Source term") }, singleLine = true)
                    OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target translation") }, singleLine = true)
                    OutlinedTextField(value = series, onValueChange = { series = it }, label = { Text("Series scope") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = source.isNotBlank() && target.isNotBlank(),
                    onClick = {
                        viewModel.addGlossary(source, target, note, series)
                        showAddGlossary = false
                    },
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddGlossary = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About AKARI") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("AKARI", style = MaterialTheme.typography.headlineMedium)
            Text("Version 1.0.0", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(
                "AKARI is an open-source Mihon-lineage reader for manga, webtoons, and light novels, combining a library-first local reader with universal extension repository security guardrails and optional user-owned AI translation tooling.",
                style = MaterialTheme.typography.bodyMedium,
            )
            HorizontalDivider()
            Text("License & Attribution", style = MaterialTheme.typography.titleMedium)
            Text(
                "Licensed under Apache-2.0. Built on Mihon (formerly Tachiyomi) concepts and clean-room architecture decisions documented in AKARI.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
