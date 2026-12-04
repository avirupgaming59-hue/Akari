package com.akari.reader.ui.screens.browse

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.data.local.MangaWithDetails
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.SourceInfo
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.data.repository.AkariRepository
import com.akari.reader.ecosystem.EcosystemCompatibilityStage
import com.akari.reader.ecosystem.EcosystemContentUnit
import com.akari.reader.ecosystem.EcosystemMediaDetails
import com.akari.reader.ecosystem.EcosystemMediaItem
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import com.akari.reader.ecosystem.EcosystemSource
import com.akari.reader.ecosystem.EcosystemUiSummary
import com.akari.reader.ui.navigation.AnimePlayerRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrowseUiState(
    val sources: List<SourceInfo> = emptyList(),
    val catalog: List<MangaWithDetails> = emptyList(),
    val repositories: List<UniversalRepository> = emptyList(),
    val ecosystems: List<EcosystemUiSummary> = emptyList(),
    val searchQuery: String = "",
    val ecosystemSearchQuery: String = "",
    val selectedContentType: ExtensionContentType? = null,
    val selectedStageFilter: EcosystemCompatibilityStage? = null,
    val syncingRepoId: String? = null,
    val verifyingEcosystem: ExtensionEcosystem? = null,
    val isVerifyingAll: Boolean = false,
    val statusMessage: String? = null,
) {
    val filteredEcosystems: List<EcosystemUiSummary>
        get() = ecosystems.filter { summary ->
            val q = ecosystemSearchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                summary.descriptor.displayName.contains(q, ignoreCase = true) ||
                summary.descriptor.originalPlatform.contains(q, ignoreCase = true) ||
                summary.descriptor.sourceProtocol.contains(q, ignoreCase = true) ||
                summary.descriptor.packageFormat.contains(q, ignoreCase = true)
            val matchesContent = selectedContentType == null ||
                selectedContentType in summary.descriptor.supportedContentTypes
            val matchesStage = selectedStageFilter == null ||
                summary.stage == selectedStageFilter
            matchesQuery && matchesContent && matchesStage
        }
}

data class EcosystemBrowserUiState(
    val ecosystem: ExtensionEcosystem? = null,
    val sources: List<EcosystemSource> = emptyList(),
    val selectedSourceId: String? = null,
    val query: String = "",
    val mediaItems: List<EcosystemMediaItem> = emptyList(),
    val selectedMedia: EcosystemMediaItem? = null,
    val selectedDetails: EcosystemMediaDetails? = null,
    val units: List<EcosystemContentUnit> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

private data class EcosystemFilterState(
    val query: String = "",
    val contentType: ExtensionContentType? = null,
    val stage: EcosystemCompatibilityStage? = null,
    val verifyingEco: ExtensionEcosystem? = null,
    val verifyingAll: Boolean = false,
)

class BrowseViewModel(private val repository: AkariRepository) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val syncingRepoId = MutableStateFlow<String?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val ecoFilter = MutableStateFlow(EcosystemFilterState())

    private val _browserState = MutableStateFlow(EcosystemBrowserUiState())
    val browserState: StateFlow<EcosystemBrowserUiState> = _browserState.asStateFlow()

    val uiState: StateFlow<BrowseUiState> = combine(
        repository.observeSources(),
        repository.observeAllCatalog(),
        repository.settingsFlow,
        repository.ecosystemManager.ecosystemSummariesFlow,
        combine(searchQuery, syncingRepoId, statusMessage, ecoFilter) { q, s, m, f ->
            listOf(q, s, m, f)
        },
    ) { sources, catalog, settings, ecosystems, extra ->
        val q = extra[0] as String
        val syncing = extra[1] as String?
        val msg = extra[2] as String?
        val f = extra[3] as EcosystemFilterState
        BrowseUiState(
            sources = sources,
            catalog = catalog,
            repositories = settings.universalRepositories,
            ecosystems = ecosystems,
            searchQuery = q,
            ecosystemSearchQuery = f.query,
            selectedContentType = f.contentType,
            selectedStageFilter = f.stage,
            syncingRepoId = syncing,
            verifyingEcosystem = f.verifyingEco,
            isVerifyingAll = f.verifyingAll,
            statusMessage = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BrowseUiState())

    fun setSearchQuery(q: String) {
        searchQuery.value = q
    }

    fun setEcosystemSearchQuery(q: String) {
        ecoFilter.update { it.copy(query = q) }
    }

    fun setEcosystemContentTypeFilter(type: ExtensionContentType?) {
        ecoFilter.update { it.copy(contentType = type) }
    }

    fun setEcosystemStageFilter(stage: EcosystemCompatibilityStage?) {
        ecoFilter.update { it.copy(stage = stage) }
    }

    fun verifyEcosystem(ecosystem: ExtensionEcosystem) {
        viewModelScope.launch {
            ecoFilter.update { it.copy(verifyingEco = ecosystem) }
            repository.ecosystemManager.verifyEcosystemContract(ecosystem)
                .onSuccess {
                    statusMessage.value = "${ecosystem.label} verified: ${it.stage.label} (${it.lastLatencyMs ?: 1} ms)"
                }
                .onFailure {
                    statusMessage.value = "${ecosystem.label} check issue: ${it.message}"
                }
            ecoFilter.update { it.copy(verifyingEco = null) }
        }
    }

    fun verifyAllEcosystems() {
        viewModelScope.launch {
            ecoFilter.update { it.copy(verifyingAll = true) }
            val results = repository.ecosystemManager.verifyAllEcosystems()
            val verifiedCount = results.values.count { it.stage.isFullyCompatible }
            val configRequiredCount = results.values.count {
                it.stage == EcosystemCompatibilityStage.CONFIGURATION_REQUIRED
            }
            statusMessage.value = "Verified ${results.size} contracts: $verifiedCount Full Compatible, $configRequiredCount Config Required"
            ecoFilter.update { it.copy(verifyingAll = false) }
        }
    }

    fun saveEcosystemConfig(ecosystem: ExtensionEcosystem, config: EcosystemRuntimeConfig) {
        viewModelScope.launch {
            repository.ecosystemManager.saveConfig(ecosystem, config)
                .onSuccess { statusMessage.value = "Saved ${ecosystem.label} runtime configuration" }
                .onFailure { statusMessage.value = it.message ?: "Invalid configuration" }
        }
    }

    fun disableEcosystemRuntime(ecosystem: ExtensionEcosystem) {
        repository.ecosystemManager.disableRuntime(ecosystem)
        statusMessage.value = "${ecosystem.label} runtime stopped and requests cancelled"
    }

    fun installEcosystemExtension(manifest: UniversalExtensionManifest, repositoryId: String) {
        viewModelScope.launch {
            repository.ecosystemManager.installExtension(manifest, repositoryId)
                .onSuccess { statusMessage.value = "Installed ${manifest.name} v${manifest.version}" }
                .onFailure { statusMessage.value = it.message ?: "Installation failed" }
        }
    }

    fun enableEcosystemExtension(ecosystem: ExtensionEcosystem, extensionId: String) {
        viewModelScope.launch {
            repository.enableExtension(ecosystem, extensionId)
                .onSuccess { statusMessage.value = "Enabled ${it.manifest.name}" }
                .onFailure { statusMessage.value = it.message ?: "Enable failed" }
        }
    }

    fun disableEcosystemExtension(ecosystem: ExtensionEcosystem, extensionId: String) {
        viewModelScope.launch {
            repository.disableExtension(ecosystem, extensionId)
                .onSuccess { statusMessage.value = "Disabled ${it.manifest.name}" }
                .onFailure { statusMessage.value = it.message ?: "Disable failed" }
        }
    }

    fun uninstallEcosystemExtension(ecosystem: ExtensionEcosystem, extensionId: String) {
        viewModelScope.launch {
            repository.ecosystemManager.uninstallExtension(ecosystem, extensionId)
                .onSuccess { statusMessage.value = "Uninstalled extension" }
                .onFailure { statusMessage.value = it.message ?: "Uninstall failed" }
        }
    }

    // --- Ecosystem Live Browser ---

    fun loadEcosystemBrowser(ecosystem: ExtensionEcosystem) {
        viewModelScope.launch {
            _browserState.value = EcosystemBrowserUiState(
                ecosystem = ecosystem,
                isLoading = true,
            )
            repository.ecosystemManager.enumerateSources(ecosystem)
                .onSuccess { sources ->
                    val firstId = sources.firstOrNull()?.id
                    _browserState.update {
                        it.copy(
                            sources = sources,
                            selectedSourceId = firstId,
                            isLoading = false,
                        )
                    }
                    if (firstId != null) {
                        searchEcosystem("")
                    }
                }
                .onFailure { err ->
                    _browserState.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Failed to load sources for ${ecosystem.label}",
                        )
                    }
                }
        }
    }

    fun selectEcosystemSource(sourceId: String) {
        _browserState.update { it.copy(selectedSourceId = sourceId) }
        searchEcosystem(_browserState.value.query)
    }

    fun searchEcosystem(query: String) {
        val eco = _browserState.value.ecosystem ?: return
        val sourceId = _browserState.value.selectedSourceId ?: return
        viewModelScope.launch {
            _browserState.update { it.copy(query = query, isLoading = true, error = null) }
            repository.ecosystemManager.search(eco, sourceId, query)
                .onSuccess { items ->
                    _browserState.update { it.copy(mediaItems = items, isLoading = false) }
                }
                .onFailure { err ->
                    _browserState.update {
                        it.copy(
                            mediaItems = emptyList(),
                            isLoading = false,
                            error = err.message ?: "Search failed",
                        )
                    }
                }
        }
    }

    fun openMediaDetails(item: EcosystemMediaItem) {
        val eco = _browserState.value.ecosystem ?: return
        viewModelScope.launch {
            _browserState.update {
                it.copy(selectedMedia = item, selectedDetails = null, units = emptyList(), isLoading = true, error = null)
            }
            val detailsRes = repository.ecosystemManager.getDetails(eco, item)
            val unitsRes = repository.ecosystemManager.getUnits(eco, item)
            _browserState.update {
                it.copy(
                    selectedDetails = detailsRes.getOrNull(),
                    units = unitsRes.getOrDefault(emptyList()),
                    isLoading = false,
                    error = detailsRes.exceptionOrNull()?.message ?: unitsRes.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun clearSelectedMedia() {
        _browserState.update {
            it.copy(selectedMedia = null, selectedDetails = null, units = emptyList(), error = null)
        }
    }

    fun launchEcosystemUnit(
        unit: EcosystemContentUnit,
        onOpenReader: (Long, Long) -> Unit,
        onOpenAnimePlayer: (AnimePlayerRoute) -> Unit,
    ) {
        val state = _browserState.value
        val eco = state.ecosystem ?: return
        val media = state.selectedMedia ?: return

        viewModelScope.launch {
            _browserState.update { it.copy(isLoading = true, error = null) }
            if (unit.contentType == ExtensionContentType.ANIME) {
                repository.ecosystemManager.resolveAnimeStreams(eco, unit)
                    .onSuccess { streams ->
                        val primary = streams.first()
                        repository.lastResolvedAnimeStreams = streams
                        repository.recordAnimeWatchProgress(
                            ecosystem = eco,
                            media = media,
                            unit = unit,
                            elapsedMs = 0L,
                            completed = false,
                        )
                        _browserState.update { it.copy(isLoading = false) }
                        onOpenAnimePlayer(
                            AnimePlayerRoute(
                                ecosystemId = eco.stableId,
                                title = media.title,
                                episodeTitle = unit.title,
                                streamUrl = primary.streamUrl,
                                mimeType = primary.mimeType,
                                subtitleUrl = primary.subtitleUrl,
                            ),
                        )
                    }
                    .onFailure { err ->
                        _browserState.update { it.copy(isLoading = false, error = err.message ?: "No streams resolved") }
                    }
            } else {
                val isNovel = unit.contentType == ExtensionContentType.NOVEL ||
                    unit.contentType == ExtensionContentType.LIGHT_NOVEL
                repository.openEcosystemMangaOrNovelUnitInAkari(eco, media, unit, isNovel)
                    .onSuccess { (mangaId, chapterId) ->
                        _browserState.update { it.copy(isLoading = false) }
                        onOpenReader(mangaId, chapterId)
                    }
                    .onFailure { err ->
                        _browserState.update { it.copy(isLoading = false, error = err.message ?: "Failed to open unit") }
                    }
            }
        }
    }

    fun togglePinSource(sourceId: Long) {
        viewModelScope.launch { repository.prefs.togglePinnedSource(sourceId) }
    }

    fun toggleFavorite(mangaId: Long, inLibrary: Boolean) {
        viewModelScope.launch { repository.toggleFavorite(mangaId, inLibrary) }
    }

    fun importLocalFile(uri: Uri) {
        viewModelScope.launch {
            repository.importLocalArchiveUri(uri)
                .onSuccess { statusMessage.value = "Imported local title into Local Source & Library" }
                .onFailure { statusMessage.value = it.message ?: "Import failed" }
        }
    }

    fun addRepository(
        name: String,
        indexUrl: String,
        catalogueUrl: String?,
        fingerprint: String?,
        ecosystems: Set<ExtensionEcosystem>,
    ) {
        viewModelScope.launch {
            repository.addUniversalRepository(name, indexUrl, catalogueUrl, fingerprint, ecosystems)
                .onSuccess { statusMessage.value = "Added repository (unverified — review trust before syncing)" }
                .onFailure { statusMessage.value = it.message ?: "Invalid repository" }
        }
    }

    fun trustRepository(repoId: String) {
        viewModelScope.launch {
            repository.trustUniversalRepository(repoId)
            statusMessage.value = "Repository trusted & enabled"
        }
    }

    fun toggleRepositoryEnabled(repoId: String, enabled: Boolean) {
        viewModelScope.launch { repository.toggleUniversalRepositoryEnabled(repoId, enabled) }
    }

    fun revokeRepository(repoId: String) {
        viewModelScope.launch {
            repository.revokeUniversalRepository(repoId)
            statusMessage.value = "Repository trust revoked"
        }
    }

    fun removeRepository(repoId: String) {
        viewModelScope.launch {
            repository.removeUniversalRepository(repoId)
            statusMessage.value = "Repository removed"
        }
    }

    fun syncRepository(repoId: String) {
        viewModelScope.launch {
            syncingRepoId.value = repoId
            repository.syncUniversalRepository(repoId)
                .onSuccess { statusMessage.value = it }
                .onFailure { statusMessage.value = it.message ?: "Sync failed" }
            syncingRepoId.value = null
        }
    }

    fun toggleExtensionInstalled(repoId: String, extensionId: String) {
        viewModelScope.launch {
            repository.toggleExtensionInstalled(repoId, extensionId)
        }
    }

    fun migrateManga(mangaId: Long, targetTitle: String, targetSourceName: String) {
        viewModelScope.launch {
            repository.migrateMangaToSource(mangaId, targetTitle, targetSourceName)
            statusMessage.value = "Migrated entry to $targetSourceName"
        }
    }

    fun clearMessage() {
        statusMessage.value = null
    }
}
