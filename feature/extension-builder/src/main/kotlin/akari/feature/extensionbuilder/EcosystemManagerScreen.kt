package akari.feature.extensionbuilder

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.EcosystemStateEntity
import akari.core.database.EcosystemStateRepository
import akari.core.database.ExtensionRepository
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactOutlinedButton
import akari.core.designsystem.AkariCompactTextButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariStatusPill
import akari.core.media.EcosystemCompatibilityLevel
import akari.core.media.EcosystemDefinition
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import akari.core.media.RuntimeKind
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EcosystemManagerScreen(
    ecosystemStateRepository: EcosystemStateRepository,
    extensionRepository: ExtensionRepository,
    runtimeManager: ExtensionRuntimeManager,
    onNavigateBack: () -> Unit,
    onOpenRuntimeManager: () -> Unit,
    onOpenExtensionBuilder: (url: String, ecosystemId: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val states by ecosystemStateRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val installedExtensions by extensionRepository.observeAll().collectAsStateWithLifecycle(emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var mediaFilter by remember { mutableStateOf<MediaType?>(null) }
    var compatFilter by remember { mutableStateOf<EcosystemCompatibilityLevel?>(null) }
    var selectedDetailEco by remember { mutableStateOf<EcosystemDefinition?>(null) }
    var catalogSheetEco by remember { mutableStateOf<EcosystemDefinition?>(null) }
    var catalogPreviewItems by remember { mutableStateOf<List<ExtensionManifest>>(emptyList()) }
    var syncStatusNote by remember { mutableStateOf<String?>(null) }

    val stateMap = remember(states) { states.associateBy { it.ecosystemId } }
    val filteredEcosystems = remember(searchQuery, mediaFilter, compatFilter) {
        EcosystemRegistry.filter(searchQuery, mediaFilter, compatFilter)
    }

    fun buildInstallableFeedForEcosystem(
        eco: EcosystemDefinition,
        repoUrl: String,
        fetchedJson: String?,
    ): List<ExtensionManifest> {
        if (!fetchedJson.isNullOrBlank()) {
            val parsed = runCatching {
                val trimmed = fetchedJson.trim()
                val arr = if (trimmed.startsWith("[")) JSONArray(trimmed)
                else {
                    val obj = JSONObject(trimmed)
                    obj.optJSONArray("extensions")
                        ?: obj.optJSONArray("sources")
                        ?: obj.optJSONArray("plugins")
                        ?: obj.optJSONArray("sites")
                        ?: obj.optJSONArray("items")
                        ?: JSONArray()
                }
                val isApkOnly = eco.runtimeKind == RuntimeKind.APK_METADATA_INSPECTOR
                (0 until minOf(arr.length(), 30)).mapNotNull { idx ->
                    val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                    val name = o.optString("name")
                        .ifBlank { o.optString("bookSourceName") }
                        .ifBlank { o.optString("title") }
                        .ifBlank { o.optString("pkg") }
                        .ifBlank { return@mapNotNull null }
                    val id = o.optString("id", "${eco.id.lowercase()}_${name.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                    val base = o.optString("baseUrl")
                        .ifBlank { o.optString("bookSourceUrl") }
                        .ifBlank { o.optString("url") }
                        .ifBlank { repoUrl }
                    ExtensionManifest(
                        id = id,
                        name = name,
                        version = o.optString("version").ifBlank { o.optString("ver", "1.0.0") },
                        ecosystem = eco.id,
                        mediaTypes = eco.supportedMediaTypes,
                        baseUrl = base,
                        permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_DOM_EXTRACT),
                        scriptBody = "// Synced from ${eco.name} repository\nconst akariSource = { id: \"$id\", listSelector: \"article, .item\", titleSelector: \"h1, h2, a\", chapterSelector: \"a[href]\" };",
                        isEnabled = false,
                        isApprovedByUser = false,
                        healthStatus = if (isApkOnly) "CATALOG_ONLY_APK" else "CATALOG_SYNCED",
                        repositoryUrl = repoUrl.ifBlank { eco.upstreamUrl },
                        runtimeId = eco.runtimeId,
                        installSource = "ECOSYSTEM_CATALOG",
                    )
                }
            }.getOrDefault(emptyList())
            if (parsed.isNotEmpty()) return parsed
        }
        // Provide direct catalog manifest entry for verifiable open APIs / OPDS / companion endpoints
        val targetBase = repoUrl.ifBlank { eco.defaultRepoUrl }.ifBlank { return emptyList() }
        return listOf(
            ExtensionManifest(
                id = "${eco.id.lowercase()}_official_feed",
                name = "${eco.name} Source",
                version = "1.0.0",
                ecosystem = eco.id,
                mediaTypes = eco.supportedMediaTypes,
                baseUrl = targetBase,
                permissions = buildList {
                    add(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS)
                    add(ExtensionPermissionManager.PERM_DOM_EXTRACT)
                    if (eco.requiresCompanionServer) add(ExtensionPermissionManager.PERM_COMPANION_LAN)
                },
                scriptBody = "// ${eco.name} adapter feed\nconst akariSource = { id: \"${eco.id.lowercase()}_official_feed\", listSelector: \"article, entry, .item\", titleSelector: \"title, h1, h2\", chapterSelector: \"a[href], link[href]\" };",
                isEnabled = false,
                isApprovedByUser = false,
                healthStatus = "CATALOG_SYNCED",
                repositoryUrl = targetBase,
                runtimeId = eco.runtimeId,
                installSource = "ECOSYSTEM_CATALOG",
            ),
        )
    }

    suspend fun refreshCatalog(eco: EcosystemDefinition, customUrl: String) {
        val targetUrl = customUrl.trim().ifBlank { eco.defaultRepoUrl }
        if (targetUrl.isBlank()) {
            ecosystemStateRepository.upsert(
                EcosystemStateEntity(
                    ecosystemId = eco.id,
                    isEnabled = stateMap[eco.id]?.isEnabled ?: true,
                    customRepoUrl = customUrl,
                    lastSyncAt = System.currentTimeMillis(),
                    availableCount = 0,
                    updateCount = 0,
                    lastError = "No repository or companion URL configured for ${eco.name}. Add a valid HTTPS URL or import via SAF.",
                ),
            )
            catalogPreviewItems = emptyList()
            syncStatusNote = "${eco.name}: enter a repository/server HTTPS URL to fetch extensions."
            return
        }

        val check = NetworkSecurityUtils.validatePublicHttpsUrl(
            targetUrl,
            allowPrivateLanForSelfHosted = eco.requiresCompanionServer,
        )
        if (check is UrlValidationResult.Rejected) {
            ecosystemStateRepository.upsert(
                EcosystemStateEntity(
                    ecosystemId = eco.id,
                    isEnabled = stateMap[eco.id]?.isEnabled ?: true,
                    customRepoUrl = customUrl,
                    lastSyncAt = System.currentTimeMillis(),
                    availableCount = 0,
                    updateCount = 0,
                    lastError = check.reason,
                ),
            )
            syncStatusNote = check.reason
            return
        }

        val validUrl = (check as UrlValidationResult.Valid).normalizedUrl
        val fetched = runCatching {
            val stubManifest = ExtensionManifest(
                id = "sync_${eco.id.lowercase()}",
                name = eco.name,
                version = "1.0.0",
                ecosystem = eco.id,
                mediaTypes = eco.supportedMediaTypes,
                baseUrl = validUrl,
                permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_COMPANION_LAN),
                scriptBody = "",
                isApprovedByUser = true,
            )
            runtimeManager.sandbox.fetchBoundedText(stubManifest, validUrl, allowPrivateLan = eco.requiresCompanionServer)
        }
        val items = buildInstallableFeedForEcosystem(eco, validUrl, fetched.getOrNull())
        catalogPreviewItems = items
        val err = fetched.exceptionOrNull()?.localizedMessage
        ecosystemStateRepository.upsert(
            EcosystemStateEntity(
                ecosystemId = eco.id,
                isEnabled = stateMap[eco.id]?.isEnabled ?: true,
                customRepoUrl = validUrl,
                lastSyncAt = System.currentTimeMillis(),
                availableCount = items.size,
                updateCount = items.count { cand ->
                    val cur = installedExtensions.firstOrNull { it.id == cand.id }
                    cur != null && cur.version != cand.version
                },
                lastError = if (items.isEmpty()) err else null,
            ),
        )
        syncStatusNote = if (err == null) "Synced ${eco.name}: ${items.size} extension(s) indexed." else "Sync notice for ${eco.name}: $err"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Ecosystem Manager (${EcosystemRegistry.allEcosystems.size})", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("ecosystem_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    IconButton(onClick = onOpenRuntimeManager, modifier = Modifier.size(40.dp).testTag("open_runtime_from_eco_btn")) {
                        Icon(Icons.Default.Memory, contentDescription = "Runtime Manager", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = AkariCompactUi.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search all 33 Manga, Novel, Anime & JS ecosystems…", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().testTag("ecosystem_search_input"),
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = mediaFilter == null,
                    onClick = { mediaFilter = null },
                    label = { Text("All (${EcosystemRegistry.allEcosystems.size})", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp),
                )
                MediaType.entries.forEach { mt ->
                    FilterChip(
                        selected = mediaFilter == mt,
                        onClick = { mediaFilter = if (mediaFilter == mt) null else mt },
                        label = { Text(mt.name, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(28.dp).testTag("eco_filter_${mt.name.lowercase()}"),
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = compatFilter == null,
                    onClick = { compatFilter = null },
                    label = { Text("Any Status", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(28.dp),
                )
                listOf(
                    EcosystemCompatibilityLevel.REGISTERED to "Registered",
                    EcosystemCompatibilityLevel.CATALOG_AVAILABLE to "Catalog Available",
                    EcosystemCompatibilityLevel.RUNTIME_AVAILABLE to "Runtime Available",
                    EcosystemCompatibilityLevel.INSTALLABLE to "Installable",
                    EcosystemCompatibilityLevel.EXECUTION_VERIFIED to "Execution Verified",
                    EcosystemCompatibilityLevel.FULLY_COMPATIBLE to "Fully Compatible",
                    EcosystemCompatibilityLevel.UNSUPPORTED to "Unsupported",
                ).forEach { (lvl, label) ->
                    FilterChip(
                        selected = compatFilter == lvl,
                        onClick = { compatFilter = if (compatFilter == lvl) null else lvl },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(28.dp),
                    )
                }
            }

            syncStatusNote?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filteredEcosystems, key = { it.id }) { eco ->
                    val ecoState = stateMap[eco.id]
                    val enabled = ecoState?.isEnabled ?: true
                    val installedForEco = installedExtensions.filter { it.ecosystem == eco.id }
                    val runtimeDesc = ExtensionRuntimeRegistry.findById(eco.runtimeId)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier.fillMaxWidth().testTag("eco_card_${eco.id}"),
                    ) {
                        Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${eco.shortCode} · ${eco.name}", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${eco.supportedMediaTypes.joinToString(" · ")} · ${eco.extensionFormat.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = enabled,
                                    onCheckedChange = { checked ->
                                        scope.launch { ecosystemStateRepository.setEnabled(eco.id, checked) }
                                    },
                                    modifier = Modifier.scale(0.8f),
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                AkariStatusPill(
                                    label = eco.compatibilityLevel.displayLabel(),
                                    icon = if (eco.compatibilityLevel == EcosystemCompatibilityLevel.FULLY_COMPATIBLE ||
                                        eco.compatibilityLevel == EcosystemCompatibilityLevel.EXECUTION_VERIFIED
                                    ) Icons.Default.CheckCircle else Icons.Default.Info,
                                )
                                AkariStatusPill(
                                    label = runtimeDesc?.name ?: eco.runtimeId,
                                    icon = Icons.Default.Memory,
                                )
                                AkariStatusPill(
                                    label = "Installed: ${installedForEco.size} · Avail: ${ecoState?.availableCount ?: 0}",
                                    icon = Icons.Default.Extension,
                                )
                            }

                            Text(eco.compatibilityNote, style = MaterialTheme.typography.bodySmall)

                            if ((ecoState?.lastSyncAt ?: 0L) > 0L) {
                                val formatted = remember(ecoState?.lastSyncAt) {
                                    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(ecoState!!.lastSyncAt))
                                }
                                Text(
                                    "Last sync: $formatted · Updates: ${ecoState?.updateCount ?: 0}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            if (!ecoState?.lastError.isNullOrBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                                    Text(ecoState?.lastError.orEmpty(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AkariCompactTonalButton(
                                    enabled = enabled,
                                    onClick = {
                                        catalogPreviewItems = buildInstallableFeedForEcosystem(
                                            eco,
                                            ecoState?.customRepoUrl.orEmpty().ifBlank { eco.defaultRepoUrl },
                                            null,
                                        )
                                        catalogSheetEco = eco
                                    },
                                    modifier = Modifier.testTag("eco_browse_${eco.id}"),
                                ) {
                                    Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                    Text(" Catalog (${installedForEco.size})", style = MaterialTheme.typography.labelMedium)
                                }
                                AkariCompactOutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            refreshCatalog(eco, ecoState?.customRepoUrl.orEmpty())
                                        }
                                    },
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                    Text(" Refresh", style = MaterialTheme.typography.labelMedium)
                                }
                                AkariCompactOutlinedButton(onClick = { selectedDetailEco = eco }) {
                                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                    Text(" Compatibility", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(48.dp)) }
            }
        }
    }

    selectedDetailEco?.let { eco ->
        val runtimeDesc = ExtensionRuntimeRegistry.findById(eco.runtimeId)
        AlertDialog(
            onDismissRequest = { selectedDetailEco = null },
            title = { Text("${eco.name} Compatibility", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("Status: ${eco.compatibilityLevel.displayLabel()}", style = MaterialTheme.typography.titleSmall)
                    Text("Supported Media: ${eco.supportedMediaTypes.joinToString()}", style = MaterialTheme.typography.bodySmall)
                    Text("Upstream Repo: ${eco.upstreamUrl}", style = MaterialTheme.typography.bodySmall)
                    Text("Extension Format: ${eco.extensionFormat.name} (${eco.catalogFormat})", style = MaterialTheme.typography.bodySmall)
                    Text("Runtime Required: ${runtimeDesc?.name ?: eco.runtimeId} (${runtimeDesc?.memoryLimitMb ?: 16} MB cap)", style = MaterialTheme.typography.bodySmall)
                    Text("Details: ${eco.compatibilityNote}", style = MaterialTheme.typography.bodySmall)
                    if (eco.knownLimitations.isNotBlank()) {
                        Text("Limitations: ${eco.knownLimitations}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                AkariCompactButton(onClick = {
                    val targetUrl = eco.defaultRepoUrl.ifBlank { "https://example.org" }
                    val builderEco = if (eco.runtimeKind == RuntimeKind.APK_METADATA_INSPECTOR) "AKARI_JS" else eco.id
                    selectedDetailEco = null
                    onOpenExtensionBuilder(targetUrl, builderEco)
                }) {
                    Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                    Text(" Open AI Builder", style = MaterialTheme.typography.labelMedium)
                }
            },
            dismissButton = {
                AkariCompactTextButton(onClick = { selectedDetailEco = null }) { Text("Close", style = MaterialTheme.typography.labelMedium) }
            },
        )
    }

    catalogSheetEco?.let { eco ->
        val existingState = stateMap[eco.id]
        var repoUrlInput by remember(eco.id) {
            mutableStateOf(existingState?.customRepoUrl.orEmpty().ifBlank { eco.defaultRepoUrl })
        }
        val installedForEco = installedExtensions.filter { it.ecosystem == eco.id }

        ModalBottomSheet(onDismissRequest = { catalogSheetEco = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("${eco.name} Catalog & Extensions", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = repoUrlInput,
                    onValueChange = { repoUrlInput = it },
                    label = { Text(if (eco.requiresCompanionServer) "Companion Server URL" else "Repository / Feed HTTPS URL") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AkariCompactButton(onClick = { scope.launch { refreshCatalog(eco, repoUrlInput) } }) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Sync Catalog", style = MaterialTheme.typography.labelMedium)
                    }
                    if (eco.runtimeKind == RuntimeKind.APK_METADATA_INSPECTOR) {
                        AkariCompactOutlinedButton(onClick = {
                            catalogSheetEco = null
                            onOpenExtensionBuilder("https://example.org", "AKARI_JS")
                        }) {
                            Text("Build AKARI_JS Alternative", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (installedForEco.isNotEmpty()) {
                    Text("Installed (${installedForEco.size})", style = MaterialTheme.typography.titleSmall)
                    installedForEco.forEach { ext ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(AkariCompactUi.CardPadding),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ext.name} v${ext.version}", style = MaterialTheme.typography.titleSmall)
                                    Text("${ext.healthStatus} · ${ext.baseUrl}", style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { scope.launch { runtimeManager.lifecycleManager.uninstall(ext.id) } }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Uninstall", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Text("Available Catalog Entries (${catalogPreviewItems.size})", style = MaterialTheme.typography.titleSmall)
                if (catalogPreviewItems.isEmpty()) {
                    Text(
                        "Enter a valid HTTPS repository or companion endpoint above and tap Sync Catalog, or import an .akari/.zip/.json file via SAF.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    catalogPreviewItems.forEach { cand ->
                        val alreadyInstalled = installedForEco.any { it.id == cand.id }
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(AkariCompactUi.CardPadding),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cand.titleName(), style = MaterialTheme.typography.titleSmall)
                                    Text("${cand.ecosystem} · ${cand.baseUrl}", style = MaterialTheme.typography.labelSmall)
                                }
                                val canInstallDirectly = eco.runtimeKind != RuntimeKind.APK_METADATA_INSPECTOR &&
                                    eco.runtimeKind != RuntimeKind.WASM_SANDBOX_BRIDGE &&
                                    eco.compatibilityLevel != EcosystemCompatibilityLevel.REGISTERED &&
                                    eco.compatibilityLevel != EcosystemCompatibilityLevel.UNSUPPORTED
                                AkariCompactTonalButton(
                                    enabled = canInstallDirectly,
                                    onClick = {
                                        scope.launch {
                                            val approved = cand.copy(
                                                isApprovedByUser = true,
                                                isEnabled = true,
                                                healthStatus = "UNVERIFIED",
                                            )
                                            runtimeManager.lifecycleManager.installOrUpdate(approved)
                                                .onSuccess { syncStatusNote = "Installed '${approved.name}' into ${eco.name}." }
                                                .onFailure { err -> syncStatusNote = "Install blocked: ${err.localizedMessage}" }
                                        }
                                    },
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                    Text(
                                        when {
                                            !canInstallDirectly -> " Catalog Only"
                                            alreadyInstalled -> " Update"
                                            else -> " Install"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

private fun EcosystemCompatibilityLevel.displayLabel(): String = when (this) {
    EcosystemCompatibilityLevel.REGISTERED -> "Registered"
    EcosystemCompatibilityLevel.CATALOG_AVAILABLE -> "Catalog Available"
    EcosystemCompatibilityLevel.RUNTIME_AVAILABLE -> "Runtime Available"
    EcosystemCompatibilityLevel.INSTALLABLE -> "Installable"
    EcosystemCompatibilityLevel.EXECUTION_VERIFIED -> "Execution Verified"
    EcosystemCompatibilityLevel.FULLY_COMPATIBLE -> "Fully Compatible"
    EcosystemCompatibilityLevel.UNSUPPORTED -> "Unsupported"
}

private fun ExtensionManifest.titleName(): String = "$name v$version"
