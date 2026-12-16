package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AkariSectionHeader
import com.example.ui.components.AkariSquareButton
import com.example.ui.components.AkariSquareCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.UniversalViewModel
import com.example.universal.AdapterRegistry
import com.example.universal.ContentType
import com.example.universal.EcosystemId
import com.example.universal.HostPlatform
import com.example.universal.InstalledExtensionState
import com.example.universal.PackageFormat
import com.example.universal.PlatformRequirement
import com.example.universal.UniversalExtensionManifest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExtensionManagerScreen(
    universalViewModel: UniversalViewModel,
    onBack: () -> Unit,
    onOpenRepositories: () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val installed by universalViewModel.installedExtensions.collectAsStateWithLifecycle()
    val reports by universalViewModel.selfTestReports.collectAsStateWithLifecycle()
    val searchHits by universalViewModel.declarativeSearchResults.collectAsStateWithLifecycle()
    val message by universalViewModel.message.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var searchQuery by remember { mutableStateOf("") }
    var contentFilter by remember { mutableStateOf<ContentType?>(null) }
    var configTarget by remember { mutableStateOf<InstalledExtensionState?>(null) }
    var pendingExportManifest by remember { mutableStateOf<UniversalExtensionManifest?>(null) }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            universalViewModel.clearMessage()
        }
    }

    val importExtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!raw.isNullOrBlank()) universalViewModel.importExtensionJson(raw)
        }
    }

    val exportExtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val m = pendingExportManifest
        if (uri != null && m != null) {
            val raw = universalViewModel.exportExtensionJson(m)
            context.contentResolver.openOutputStream(uri)?.use { it.write(raw.toByteArray(Charsets.UTF_8)) }
            Toast.makeText(context, "Exported ${m.name}.akari-ext.json", Toast.LENGTH_SHORT).show()
            pendingExportManifest = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("33-Ecosystem Extension Hub", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ext_manager_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { importExtLauncher.launch(arrayOf("application/json", "*/*")) }) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = "Import extension JSON")
                    }
                    IconButton(onClick = onOpenRepositories) {
                        Icon(Icons.Rounded.Hub, contentDescription = "Repositories")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Installed (${installed.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("33 Ecosystems") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Builder") })
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (searchHits.isNotEmpty()) {
                            item {
                                AkariSectionHeader("Live Extension Test Results", "${searchHits.size} hits")
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                                    searchHits.take(6).forEach { hit ->
                                        Text("• ${hit.title} — ${hit.author} (${hit.sourceName})", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        items(installed, key = { it.manifest.id }) { ext ->
                            val report = reports[ext.manifest.id]
                            AkariSquareCard(modifier = Modifier.fillMaxWidth().testTag("installed_ext_${ext.manifest.id}")) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(ext.manifest.name, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${ext.manifest.id} • v${ext.installedVersion} • ${ext.manifest.ecosystem.name} • Lang: ${ext.manifest.language}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = JetBrainsMonoFontFamily,
                                            )
                                        }
                                        Switch(
                                            checked = ext.enabled,
                                            onCheckedChange = { universalViewModel.setExtensionEnabled(ext.manifest.id, it) },
                                        )
                                    }

                                    if (ext.manifest.permissions.isNotEmpty()) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "Permissions: ${ext.manifest.permissions.joinToString()}",
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.weight(1f),
                                            )
                                            FilterChip(
                                                selected = ext.permissionsApproved,
                                                onClick = { universalViewModel.approvePermissions(ext.manifest.id, !ext.permissionsApproved) },
                                                label = { Text(if (ext.permissionsApproved) "Approved" else "Approve") },
                                            )
                                        }
                                    }

                                    if (ext.circuitOpen || ext.crashCount > 0) {
                                        Text(
                                            "Faults: ${ext.crashCount} • Circuit: ${if (ext.circuitOpen) "OPEN" else "OK"} • ${ext.lastError.orEmpty()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }

                                    report?.let { r ->
                                        Text(
                                            if (r.passed) "Self-Test PASS (${r.compatibilityLevel}, ${r.latencyMs}ms)"
                                            else "Self-Test FAIL: ${r.issues.joinToString()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (r.passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        )
                                    }

                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { universalViewModel.runSelfTest(ext) }) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Self-Test")
                                        }
                                        if (ext.manifest.parserSpec != null) {
                                            OutlinedButton(onClick = { universalViewModel.testDeclarativeExtensionSearch(ext, "solstice") }) {
                                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Run Search")
                                            }
                                        }
                                        OutlinedButton(onClick = { configTarget = ext }) {
                                            Text("Config")
                                        }
                                        OutlinedButton(onClick = {
                                            pendingExportManifest = ext.manifest
                                            exportExtLauncher.launch("${ext.manifest.id}.akari-ext.json")
                                        }) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Export")
                                        }
                                        if (ext.circuitOpen) {
                                            Button(onClick = { universalViewModel.recoverExtensionCircuit(ext.manifest.id) }) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Recover")
                                            }
                                        } else {
                                            OutlinedButton(onClick = { universalViewModel.simulateCrashAndCircuitBreaker(ext.manifest.id) }) {
                                                Icon(Icons.Rounded.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Test Crash")
                                            }
                                        }
                                        IconButton(onClick = { universalViewModel.uninstallExtension(ext.manifest.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Uninstall")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val catalog = remember { AdapterRegistry.builtInEcosystemCatalog() }
                    val filtered = remember(searchQuery, contentFilter) {
                        catalog.filter { eco ->
                            val matchesQ = searchQuery.isBlank() ||
                                eco.name.contains(searchQuery, ignoreCase = true) ||
                                eco.notes.contains(searchQuery, ignoreCase = true)
                            val matchesC = contentFilter == null || contentFilter?.name in eco.content
                            matchesQ && matchesC
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search 33 ecosystems (Mihon, Fushi, Tsuki, Aniyomi, Legado…)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("ecosystems_search_input"),
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(selected = contentFilter == null, onClick = { contentFilter = null }, label = { Text("All (${catalog.size})") })
                                listOf(ContentType.MANGA, ContentType.COMIC, ContentType.NOVEL, ContentType.ANIME, ContentType.VIDEO).forEach { ct ->
                                    FilterChip(selected = contentFilter == ct, onClick = { contentFilter = ct }, label = { Text(ct.name) })
                                }
                            }
                        }
                        items(filtered, key = { it.id.name }) { eco ->
                            val alreadyInstalled = installed.any { it.manifest.ecosystem == eco.id }
                            AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Text(eco.name, fontWeight = FontWeight.Bold)
                                        }
                                        Text(eco.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text("${eco.platforms.joinToString()} • ${eco.content.joinToString()} • ${eco.packageTypes.joinToString()}", style = MaterialTheme.typography.labelSmall)
                                    Text(eco.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (!alreadyInstalled) {
                                        AkariSquareButton(
                                            onClick = {
                                                universalViewModel.installExtension(
                                                    UniversalExtensionManifest(
                                                        id = "org.akari.bridge.${eco.id.name.lowercase()}",
                                                        name = "${eco.name} Bridge",
                                                        version = "1.0.0",
                                                        ecosystem = eco.id,
                                                        contentTypes = eco.content.mapNotNull { runCatching { ContentType.valueOf(it) }.getOrNull() }.ifEmpty { listOf(ContentType.MANGA) },
                                                        packageFormat = PackageFormat.DECLARATIVE_JSON,
                                                        platformRequirements = listOf(PlatformRequirement(HostPlatform.ANDROID, eco.compatibility)),
                                                        permissions = listOf("INTERNET"),
                                                    ),
                                                )
                                            },
                                            outlined = true,
                                        ) { Text("Install Bridge Adapter") }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> ExtensionBuilderTab(universalViewModel = universalViewModel, onBuilt = { selectedTab = 0 })
            }
        }
    }

    configTarget?.let { ext ->
        var baseUrl by remember(ext.manifest.id) { mutableStateOf(ext.customBaseUrl.orEmpty()) }
        var headers by remember(ext.manifest.id) {
            mutableStateOf(ext.customHeaders.entries.joinToString("\n") { "${it.key}: ${it.value}" })
        }
        var autoUpdate by remember(ext.manifest.id) { mutableStateOf(ext.autoUpdate) }
        AlertDialog(
            onDismissRequest = { configTarget = null },
            title = { Text("Configure ${ext.manifest.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(baseUrl, { baseUrl = it }, label = { Text("Custom HTTPS Base URL (optional)") }, singleLine = true)
                    OutlinedTextField(headers, { headers = it }, label = { Text("Headers (Key: Value per line)") }, minLines = 2)
                    SettingsSwitchRow("Auto-Update When Checked", autoUpdate) { autoUpdate = it }
                }
            },
            confirmButton = {
                Button(onClick = {
                    universalViewModel.updateExtensionConfig(ext.manifest.id, baseUrl, headers, autoUpdate)
                    configTarget = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { configTarget = null }) { Text("Cancel") } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtensionBuilderTab(
    universalViewModel: UniversalViewModel,
    onBuilt: () -> Unit,
) {
    var extId by remember { mutableStateOf("org.akari.custom.mangadex_lite") }
    var extName by remember { mutableStateOf("Custom MangaDex JSON Adapter") }
    var version by remember { mutableStateOf("1.0.0") }
    var ecosystem by remember { mutableStateOf(EcosystemId.WEB_API) }
    var contentType by remember { mutableStateOf(ContentType.MANGA) }
    var baseUrl by remember { mutableStateOf("https://api.mangadex.org") }
    var searchPath by remember { mutableStateOf("/manga?title={query}&limit=10") }
    var itemsPath by remember { mutableStateOf("data") }
    var titleField by remember { mutableStateOf("attributes.title.en") }
    var idField by remember { mutableStateOf("id") }
    var coverField by remember { mutableStateOf("type") }
    var authorField by remember { mutableStateOf("attributes.status") }
    var language by remember { mutableStateOf("en") }
    var dependencies by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Sandboxed Declarative Extension Builder", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Builds Google Play-compliant HTTPS JSON parser manifests. Zero executable APK/DEX/JAR code is ever loaded.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        item {
            OutlinedTextField(extId, { extId = it }, label = { Text("Reverse-Domain ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(extName, { extName = it }, label = { Text("Extension Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(version, { version = it }, label = { Text("SemVer") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(language, { language = it }, label = { Text("Lang") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Text("Content Type", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(ContentType.MANGA, ContentType.COMIC, ContentType.NOVEL, ContentType.LIGHT_NOVEL, ContentType.ANIME, ContentType.VIDEO).forEach { ct ->
                    FilterChip(selected = contentType == ct, onClick = { contentType = ct }, label = { Text(ct.name) })
                }
            }
            OutlinedTextField(baseUrl, { baseUrl = it }, label = { Text("HTTPS Base URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(searchPath, { searchPath = it }, label = { Text("Search Endpoint Template ({query})") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(itemsPath, { itemsPath = it }, label = { Text("Items JSON Path") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(titleField, { titleField = it }, label = { Text("Title Field") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(idField, { idField = it }, label = { Text("ID Field") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(coverField, { coverField = it }, label = { Text("Cover Field") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(authorField, { authorField = it }, label = { Text("Author/Meta Field") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(dependencies, { dependencies = it }, label = { Text("Dependencies (comma-separated IDs)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            AkariSquareButton(
                onClick = {
                    universalViewModel.compileAndInstallBuilderExtension(
                        id = extId,
                        name = extName,
                        version = version,
                        ecosystem = ecosystem,
                        contentType = contentType,
                        baseUrl = baseUrl,
                        searchPath = searchPath,
                        itemsJsonPath = itemsPath,
                        titleField = titleField,
                        idField = idField,
                        coverField = coverField,
                        authorField = authorField,
                        language = language,
                        dependenciesRaw = dependencies,
                        onInstalled = onBuilt,
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("builder_compile_install"),
            ) {
                Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Validate, Compile & Install Extension")
            }
        }
    }
}
