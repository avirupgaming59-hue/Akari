package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AkariRepository
import com.example.data.repository.MihonStoreConnectOutcome
import com.example.data.repository.RepositoryAddOutcome
import com.example.universal.AkariUniversalSettings
import com.example.universal.ContentType
import com.example.universal.DeclarativeSearchResult
import com.example.universal.EcosystemId
import com.example.universal.ExtensionSelfTestReport
import com.example.universal.InstalledExtensionState
import com.example.universal.RepositorySyncResult
import com.example.universal.UniversalExtensionManifest
import com.example.universal.UniversalRepositoryRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UniversalViewModel(
    private val repository: AkariRepository,
) : ViewModel() {

    val repositories: StateFlow<List<UniversalRepositoryRecord>> = repository.universalRepositories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val installedExtensions: StateFlow<List<InstalledExtensionState>> = repository.installedExtensions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _syncingRepoId = MutableStateFlow<String?>(null)
    val syncingRepoId: StateFlow<String?> = _syncingRepoId.asStateFlow()

    private val _selfTestReports = MutableStateFlow<Map<String, ExtensionSelfTestReport>>(emptyMap())
    val selfTestReports: StateFlow<Map<String, ExtensionSelfTestReport>> = _selfTestReports.asStateFlow()

    private val _declarativeSearchResults = MutableStateFlow<List<DeclarativeSearchResult>>(emptyList())
    val declarativeSearchResults: StateFlow<List<DeclarativeSearchResult>> = _declarativeSearchResults.asStateFlow()

    fun clearMessage() {
        _message.value = null
    }

    fun updateUniversalSettings(updated: AkariUniversalSettings) {
        viewModelScope.launch {
            repository.preferences.updateUniversalSettings(updated)
        }
    }

    fun installExtension(manifest: UniversalExtensionManifest, approvePermissions: Boolean = false) {
        viewModelScope.launch {
            repository.installExtension(manifest, approvePermissions)
            _message.value = "Installed ${manifest.name} (${manifest.version})"
        }
    }

    fun uninstallExtension(extensionId: String) {
        viewModelScope.launch {
            repository.uninstallExtension(extensionId)
            _message.value = "Uninstalled $extensionId"
        }
    }

    fun setExtensionEnabled(extensionId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.setExtensionEnabled(extensionId, enabled)
            _message.value = if (enabled) "Extension enabled" else "Extension disabled"
        }
    }

    fun approvePermissions(extensionId: String, approved: Boolean) {
        viewModelScope.launch {
            repository.approveExtensionPermissions(extensionId, approved)
            _message.value = if (approved) "Permissions granted" else "Permissions revoked"
        }
    }

    fun updateExtensionConfig(
        extensionId: String,
        customBaseUrl: String?,
        customHeadersRaw: String,
        autoUpdate: Boolean,
    ) {
        val headers = customHeadersRaw.lines()
            .mapNotNull { line ->
                val idx = line.indexOf(':')
                if (idx > 0) line.substring(0, idx).trim() to line.substring(idx + 1).trim() else null
            }
            .toMap()
        viewModelScope.launch {
            repository.updateExtensionConfig(extensionId, customBaseUrl, headers, autoUpdate)
            _message.value = "Saved extension configuration"
        }
    }

    fun runSelfTest(state: InstalledExtensionState) {
        val installedIds = installedExtensions.value.map { it.manifest.id }.toSet()
        val report = repository.extensionEngine.runCompatibilitySelfTest(state, installedIds)
        _selfTestReports.value = _selfTestReports.value + (state.manifest.id to report)
        _message.value = if (report.passed) {
            "${state.manifest.name} self-test passed (${report.latencyMs}ms)"
        } else {
            "Self-test issues: ${report.issues.joinToString("; ")}"
        }
    }

    fun simulateCrashAndCircuitBreaker(extensionId: String) {
        viewModelScope.launch {
            repository.recordExtensionCrash(extensionId, "Simulated HTTP 500 parser fault")
            _message.value = "Recorded crash for $extensionId"
        }
    }

    fun recoverExtensionCircuit(extensionId: String) {
        viewModelScope.launch {
            repository.recoverExtensionCircuit(extensionId)
            _message.value = "Circuit breaker recovered & reset"
        }
    }

    fun compileAndInstallBuilderExtension(
        id: String,
        name: String,
        version: String,
        ecosystem: EcosystemId,
        contentType: ContentType,
        baseUrl: String,
        searchPath: String,
        itemsJsonPath: String,
        titleField: String,
        idField: String,
        coverField: String,
        authorField: String,
        language: String,
        dependenciesRaw: String,
        onInstalled: () -> Unit,
    ) {
        val compiled = repository.extensionEngine.compileBuilderSpec(
            id = id,
            name = name,
            version = version,
            ecosystem = ecosystem,
            contentType = contentType,
            baseUrl = baseUrl,
            searchPath = searchPath,
            itemsJsonPath = itemsJsonPath,
            titleField = titleField,
            idField = idField,
            coverField = coverField,
            authorField = authorField,
            language = language,
            dependenciesRaw = dependenciesRaw,
        )
        compiled.fold(
            onSuccess = { manifest ->
                viewModelScope.launch {
                    repository.installExtension(manifest, approvePermissions = true)
                    _message.value = "Compiled & installed sandboxed extension: ${manifest.name}"
                    onInstalled()
                }
            },
            onFailure = { err ->
                _message.value = "Validation error: ${err.message}"
            },
        )
    }

    fun exportExtensionJson(manifest: UniversalExtensionManifest): String {
        return repository.extensionEngine.exportExtensionJson(manifest)
    }

    fun importExtensionJson(rawJson: String) {
        repository.extensionEngine.importExtensionJson(rawJson).fold(
            onSuccess = { manifest ->
                installExtension(manifest, approvePermissions = false)
            },
            onFailure = { err ->
                _message.value = "Extension import invalid: ${err.message}"
            },
        )
    }

    fun testDeclarativeExtensionSearch(state: InstalledExtensionState, query: String) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                repository.extensionEngine.executeDeclarativeSearch(state, query)
            }
            res.fold(
                onSuccess = { hits ->
                    _declarativeSearchResults.value = hits
                    _message.value = "${state.manifest.name}: returned ${hits.size} result(s)"
                },
                onFailure = { err ->
                    repository.recordExtensionCrash(state.manifest.id, err.message ?: "Execution failed")
                    _message.value = "Search failed: ${err.message}"
                },
            )
        }
    }

    fun addRepository(
        id: String,
        name: String,
        indexUrl: String,
        catalogueUrl: String,
        signingKeyFingerprint: String,
        mihonStoreIndexUrl: String,
        onAdded: () -> Unit,
    ) {
        viewModelScope.launch {
            when (
                val result = repository.addUniversalRepository(
                    id = id,
                    name = name,
                    indexUrl = indexUrl,
                    extensionCatalogueUrl = catalogueUrl,
                    signingKeyFingerprint = signingKeyFingerprint,
                    mihonStoreIndexUrl = mihonStoreIndexUrl,
                )
            ) {
                RepositoryAddOutcome.Added -> {
                    _message.value = "Added as unverified and disabled. Review before trusting."
                    onAdded()
                }
                is RepositoryAddOutcome.Invalid -> {
                    _message.value = result.issues.joinToString(" ")
                }
                RepositoryAddOutcome.DuplicateId -> {
                    _message.value = "That repository ID already exists."
                }
                RepositoryAddOutcome.DuplicateUrl -> {
                    _message.value = "That repository URL already exists."
                }
            }
        }
    }

    fun trustRepository(id: String) = viewModelScope.launch {
        repository.trustUniversalRepository(id)
        _message.value = "Repository trusted. Foreign catalogue entries remain metadata-only."
    }

    fun setRepositoryEnabled(id: String, enabled: Boolean) = viewModelScope.launch {
        repository.setUniversalRepositoryEnabled(id, enabled)
        _message.value = if (enabled) "Repository enabled." else "Repository disabled."
    }

    fun revokeRepository(id: String) = viewModelScope.launch {
        repository.revokeUniversalRepository(id)
        _message.value = "Repository revoked and disabled."
    }

    fun removeRepository(id: String) = viewModelScope.launch {
        repository.removeUniversalRepository(id)
        _message.value = "Repository removed."
    }

    fun syncRepository(id: String, syncCatalogue: Boolean) = viewModelScope.launch {
        _syncingRepoId.value = id
        _message.value = if (syncCatalogue) "Syncing extension catalogue…" else "Syncing repository index…"
        val result = repository.syncUniversalRepository(id, syncCatalogue)
        _syncingRepoId.value = null
        _message.value = when (result) {
            is RepositorySyncResult.Success -> {
                val sig = if (result.signatureVerified) " Signature verified." else " Metadata only."
                result.message + sig
            }
            is RepositorySyncResult.Failure -> "Sync failed: ${result.reason}"
        }
    }

    fun connectMihonStore(repositoryId: String, onConnected: () -> Unit) = viewModelScope.launch {
        when (val result = repository.connectMihonStore(repositoryId)) {
            MihonStoreConnectOutcome.Connected -> {
                _message.value = "Mihon extension store added."
                onConnected()
            }
            MihonStoreConnectOutcome.AlreadyConnected -> {
                _message.value = "Mihon extension store is already connected."
            }
            is MihonStoreConnectOutcome.Failed -> {
                _message.value = "Could not add Mihon store: ${result.reason}"
            }
        }
    }

    companion object {
        fun factory(repository: AkariRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UniversalViewModel(repository) as T
                }
            }
    }
}
