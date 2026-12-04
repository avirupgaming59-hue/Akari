package com.akari.reader.ui.screens.browse

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.data.local.MangaWithDetails
import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.SourceInfo
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.data.repository.AkariRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BrowseUiState(
    val sources: List<SourceInfo> = emptyList(),
    val catalog: List<MangaWithDetails> = emptyList(),
    val repositories: List<UniversalRepository> = emptyList(),
    val searchQuery: String = "",
    val syncingRepoId: String? = null,
    val statusMessage: String? = null,
)

class BrowseViewModel(private val repository: AkariRepository) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val syncingRepoId = MutableStateFlow<String?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BrowseUiState> = combine(
        repository.observeSources(),
        repository.observeAllCatalog(),
        repository.settingsFlow,
        combine(searchQuery, syncingRepoId, statusMessage) { q, s, m -> Triple(q, s, m) },
    ) { sources, catalog, settings, extra ->
        val (q, syncing, msg) = extra
        BrowseUiState(
            sources = sources,
            catalog = catalog,
            repositories = settings.universalRepositories,
            searchQuery = q,
            syncingRepoId = syncing,
            statusMessage = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BrowseUiState())

    fun setSearchQuery(q: String) {
        searchQuery.value = q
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
