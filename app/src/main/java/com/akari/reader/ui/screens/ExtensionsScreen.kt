package com.akari.reader.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akari.reader.core.ecosystem.CompatibilityManager
import com.akari.reader.core.ecosystem.EcosystemCompatibilityMode
import com.akari.reader.core.ecosystem.EcosystemDescriptor
import com.akari.reader.core.ecosystem.EcosystemRegistry
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.ExtensionManifestEntity
import com.akari.reader.data.local.ExtensionRepoEntity
import com.akari.reader.data.local.UniversalExtensionEntity
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.components.AkariSquareCard
import com.akari.reader.ui.components.AkariTopBar
import com.akari.reader.ui.components.akariButtonColors
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.JakartaSansBodyFamily
import com.akari.reader.ui.theme.LocalAkariDesignTokens

private enum class EcosystemFilter(val label: String) {
    ALL("All 33"),
    LIVE("Live Servers"),
    MANGA("Manga"),
    NOVEL("Novels"),
    ANIME("Anime"),
    IMMERSION("Immersion"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionsScreen(
    extensions: List<ExtensionManifestEntity>,
    repos: List<ExtensionRepoEntity>,
    ecosystemSources: List<EcosystemSourceEntity>,
    universalExtensions: List<UniversalExtensionEntity> = emptyList(),
    repoFetchBusy: Boolean = false,
    repoInlineStatus: String? = null,
    isBusy: Boolean,
    exportedTsv: String?,
    onBack: () -> Unit,
    onFetchUniversalRepository: (String) -> Unit = {},
    onOpenUniversalExtension: (String) -> Unit = {},
    onImportJsonFile: () -> Unit,
    onSubmitManifestJson: (String) -> Unit,
    onRemoveExtension: (String) -> Unit,
    onAddRepo: (url: String, name: String) -> Unit,
    onRemoveRepo: (String) -> Unit,
    onImportEcosystemUrl: (ecosystemId: String, url: String) -> Unit,
    onImportEcosystemPayload: (ecosystemId: String, rawPayload: String) -> Unit,
    onDeleteEcosystemSource: (String) -> Unit,
    onBrowseEcosystemSource: (EcosystemSourceEntity) -> Unit,
    onExportImmersionTsv: () -> Unit,
    onDismissExportedTsv: () -> Unit,
) {
    val context = LocalContext.current
    val strings = LocalAkariStrings.current
    val tokens = LocalAkariDesignTokens.current
    var universalRepoLink by remember { mutableStateOf("") }
    var repoUrl by remember { mutableStateOf("") }
    var repoName by remember { mutableStateOf("") }
    var manifestJsonInput by remember { mutableStateOf("") }
    var ecoSearch by remember { mutableStateOf("") }
    var ecoFilter by remember { mutableStateOf(EcosystemFilter.ALL) }
    var selectedEcosystem by remember { mutableStateOf<EcosystemDescriptor?>(null) }
    val matrixById = remember {
        CompatibilityManager.buildVerificationMatrix().associateBy { it.descriptor.id }
    }

    val filteredEcosystems = remember(ecoSearch, ecoFilter) {
        EcosystemRegistry.all.filter { eco ->
            val matchesQuery = ecoSearch.isBlank() ||
                eco.name.contains(ecoSearch, ignoreCase = true) ||
                eco.protocolFamily.contains(ecoSearch, ignoreCase = true)
            val matchesFilter = when (ecoFilter) {
                EcosystemFilter.ALL -> true
                EcosystemFilter.LIVE ->
                    eco.compatibilityMode == EcosystemCompatibilityMode.LIVE_SERVER_CLIENT ||
                        eco.compatibilityMode == EcosystemCompatibilityMode.DECLARATIVE_RULE_RUNNER
                EcosystemFilter.MANGA -> MediaType.MANGA in eco.mediaTypes
                EcosystemFilter.NOVEL -> MediaType.NOVEL in eco.mediaTypes
                EcosystemFilter.ANIME -> MediaType.ANIME in eco.mediaTypes
                EcosystemFilter.IMMERSION -> eco.compatibilityMode == EcosystemCompatibilityMode.IMMERSION_BRIDGE
            }
            matchesQuery && matchesFilter
        }
    }

    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            AkariTopBar(
                title = { Text(strings.extensions) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("extensions_back")) {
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
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = universalRepoLink,
                            onValueChange = { universalRepoLink = it },
                            singleLine = true,
                            label = { Text(strings.repoLinkHint) },
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("universal_repo_url_input"),
                        )
                        Button(
                            onClick = { onFetchUniversalRepository(universalRepoLink) },
                            enabled = universalRepoLink.isNotBlank() && !repoFetchBusy,
                            colors = akariButtonColors(),
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("universal_repo_fetch_button"),
                        ) {
                            Text(strings.fetchRepository)
                        }
                    }

                    if (repoFetchBusy) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    if (!repoInlineStatus.isNullOrBlank()) {
                        Text(
                            text = repoInlineStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .testTag("universal_repo_status_banner"),
                        )
                    }
                }
            }

            if (universalExtensions.isNotEmpty()) {
                items(universalExtensions, key = { it.id }) { ext ->
                    val statusHint = when (ext.lifecycleState) {
                        "UNSUPPORTED" -> "Unsupported"
                        "ERROR" -> "Error"
                        else -> null
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onOpenUniversalExtension(ext.id) }
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                            .testTag("universal_extension_row_${ext.id}"),
                    ) {
                        Text(
                            text = ext.name,
                            fontFamily = JakartaSansBodyFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (statusHint != null) {
                            Text(
                                text = statusHint,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    )
                }
            }

            item {
                AkariSquareCard(
                    containerColor = tokens.colors.secondarySurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = "33 Universal Extension Ecosystems (${ecosystemSources.size} connected)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "Connect live Suwayomi/Sumidoku/Moku servers, run Legado BookSources & TVBox live" +
                                "channels, parse Mihon/Aidoku/Paperback/Mangayomi/CloudStream/LNReader/Sora repos, and" +
                                "export Fushi/Manatan Anki decks—without executing untrusted APKs or DEX.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        if (isBusy) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Syncing ecosystem catalog…", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (ecosystemSources.isNotEmpty()) {
                item {
                    Text(
                        text = "Connected Ecosystem Sources (${ecosystemSources.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                items(ecosystemSources, key = { it.id }) { src ->
                    val canLiveBrowse = src.ecosystemId in setOf("suwayomi", "sumidoku", "moku", "legado", "opds")
                    AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = src.healthStatus,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = src.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = "${src.ecosystemId.uppercase()} • ${src.healthStatus} • ${src.mediaTypesCsv}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = src.lastMessage.ifBlank { src.endpointUrl },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (canLiveBrowse) {
                                IconButton(onClick = { onBrowseEcosystemSource(src) }) {
                                    Icon(Icons.Filled.Explore, contentDescription = "Browse source")
                                }
                            }
                            IconButton(onClick = { onDeleteEcosystemSource(src.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove source")
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = ecoSearch,
                    onValueChange = { ecoSearch = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    label = { Text("Filter 33 ecosystems (e.g. Mihon, Suwayomi, TVBox, Legado)…") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ecosystem_search_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EcosystemFilter.entries) { filter ->
                        FilterChip(
                            selected = ecoFilter == filter,
                            onClick = { ecoFilter = filter },
                            label = { Text(filter.label) },
                        )
                    }
                }
            }

            items(filteredEcosystems, key = { it.id }) { eco ->
                val connectedCount = ecosystemSources.count { it.ecosystemId == eco.id }
                val matrixRow = matrixById[eco.id]
                AkariSquareCard(
                    onClick = { selectedEcosystem = eco },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ecosystem_card_${eco.id}"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "#${eco.rank} ${eco.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = if (connectedCount > 0) "$connectedCount active" else eco.compatibilityMode.badgeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = "${eco.mediaTypes.joinToString("/") { it.name }} • ${eco.protocolFamily} • ${eco.license}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (matrixRow != null) {
                            Text(
                                text = "Status: ${matrixRow.verificationCategory.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Installed Declarative Manifests (${extensions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            items(extensions, key = { it.id }) { ext ->
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = "Approved",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${ext.name} v${ext.version}",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Text(
                                text = "${ext.mediaTypesCsv} • ${ext.baseUrl}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Permissions: ${ext.permissionsCsv}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (!ext.id.startsWith("source.akari.")) {
                            IconButton(onClick = { onRemoveExtension(ext.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Uninstall extension")
                            }
                        }
                    }
                }
            }

            item {
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text("Import Custom AKARI Manifest JSON", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(
                            onClick = onImportJsonFile,
                            modifier = Modifier.testTag("import_extension_json_button"),
                        ) {
                            Icon(Icons.Filled.FileOpen, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Pick .json File via File Picker")
                        }
                        OutlinedTextField(
                            value = manifestJsonInput,
                            onValueChange = { manifestJsonInput = it },
                            label = { Text("Paste AKARI extension manifest JSON") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("extension_json_input"),
                        )
                        Button(
                            onClick = { onSubmitManifestJson(manifestJsonInput) },
                            enabled = manifestJsonInput.isNotBlank(),
                            modifier = Modifier.testTag("validate_extension_button"),
                        ) {
                            Text("Validate & Review Permissions")
                        }
                    }
                }
            }

            item {
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text("Saved Repository Bookmarks (${repos.size})", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = repoName,
                            onValueChange = { repoName = it },
                            singleLine = true,
                            label = { Text("Repository Name") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = repoUrl,
                            onValueChange = { repoUrl = it },
                            singleLine = true,
                            label = { Text("HTTPS Repository Index URL") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onAddRepo(repoUrl, repoName)
                                repoUrl = ""
                                repoName = ""
                            },
                            enabled = repoUrl.isNotBlank(),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Add Repository")
                        }
                        repos.forEach { repo ->
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(repo.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = repo.url,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onRemoveRepo(repo.url) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove repo")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedEcosystem?.let { eco ->
        var endpointUrl by remember(eco.id) { mutableStateOf("") }
        var rawPayload by remember(eco.id) { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { selectedEcosystem = null }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                val detailRow = matrixById[eco.id]
                Text("#${eco.rank} ${eco.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "${eco.compatibilityMode.badgeLabel} • ${eco.protocolFamily}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (detailRow != null) {
                    Text(
                        text = "Verification: ${detailRow.verificationCategory.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Text(
                    text = "Upstream: ${eco.upstreamRepo} (${eco.license})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = eco.runtimeBoundaryNote,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (detailRow != null) {
                            Text(
                                text = "Capabilities: ${detailRow.runtimeCapabilities.joinToString(" • ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Security Boundary: ${detailRow.nonExecutableSecurityReason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (eco.compatibilityMode == EcosystemCompatibilityMode.IMMERSION_BRIDGE) {
                    Button(
                        onClick = {
                            onExportImmersionTsv()
                            selectedEcosystem = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Export AKARI Glossary as ${eco.name}/Anki TSV")
                    }
                } else {
                    OutlinedTextField(
                        value = endpointUrl,
                        onValueChange = { endpointUrl = it },
                        singleLine = true,
                        label = { Text(eco.sampleUrlOrInputHint) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onImportEcosystemUrl(eco.id, endpointUrl)
                            selectedEcosystem = null
                        },
                        enabled = endpointUrl.isNotBlank() && !isBusy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Connect / Fetch ${eco.name} URL")
                    }
                }

                OutlinedTextField(
                    value = rawPayload,
                    onValueChange = { rawPayload = it },
                    label = { Text("Or paste ${eco.name} JSON / M3U / OPDS XML payload directly") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onImportEcosystemPayload(eco.id, rawPayload)
                            selectedEcosystem = null
                        },
                        enabled = rawPayload.isNotBlank(),
                    ) {
                        Text("Parse & Import Payload")
                    }
                    SuggestionChip(
                        onClick = onImportJsonFile,
                        label = { Text("Pick File") },
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (exportedTsv != null) {
        AlertDialog(
            onDismissRequest = onDismissExportedTsv,
            title = { Text("Anki / Fushi / Manatan TSV Export") },
            text = {
                Text(
                    text = exportedTsv.take(1500),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("AKARI Immersion TSV", exportedTsv))
                        onDismissExportedTsv()
                    },
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Copy TSV")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismissExportedTsv) {
                    Text(strings.cancel)
                }
            },
        )
    }
}
