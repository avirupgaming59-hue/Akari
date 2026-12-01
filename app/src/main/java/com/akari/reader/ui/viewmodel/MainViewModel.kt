package com.akari.reader.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.AkariApplication
import com.akari.reader.core.ecosystem.InstallProgressUpdate
import com.akari.reader.core.ecosystem.RuntimeExecutionInput
import com.akari.reader.core.model.AnimePreferences
import com.akari.reader.core.model.DownloadPreferences
import com.akari.reader.core.model.ExtensionManifest
import com.akari.reader.core.model.ExtensionValidationResult
import com.akari.reader.core.model.MangaPreferences
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.NovelFontFamily
import com.akari.reader.core.model.NovelPreferences
import com.akari.reader.core.model.NovelSurfaceTheme
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.core.model.ReadingStatus
import com.akari.reader.core.model.StorageBackend
import com.akari.reader.core.model.StoragePreferences
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.data.cloud.DriveAuthOutcome
import com.akari.reader.data.cloud.DriveFileItem
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.CustomLanguagePackEntity
import com.akari.reader.data.local.DependencyCacheEntity
import com.akari.reader.data.local.DownloadTaskEntity
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.ExtensionManifestEntity
import com.akari.reader.data.local.ExtensionRepoEntity
import com.akari.reader.data.local.HistoryEntryEntity
import com.akari.reader.data.local.LibraryCategoryEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.local.PreservedRepoArtifactEntity
import com.akari.reader.data.local.UniversalExtensionEntity
import com.akari.reader.data.network.EcosystemBridgeClient
import com.akari.reader.data.network.ExtensionValidator
import com.akari.reader.data.network.LocalImportResult
import com.akari.reader.data.network.LocalMediaImporter
import com.akari.reader.data.storage.StorageInspectionReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class BrowseState(
    val selectedType: MediaType = MediaType.MANGA,
    val selectedEcosystemSourceId: String? = null,
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<MediaItemEntity> = emptyList(),
    val errorMessage: String? = null,
)

data class PendingExtensionReview(
    val validation: ExtensionValidationResult,
    val rawJson: String,
)

data class DriveFolderCrumb(
    val id: String,
    val name: String,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AkariApplication
    private val repository = app.repository
    private val prefs = app.preferencesRepository
    private val discovery = app.discoveryClient
    private val ecosystemBridge = app.ecosystemBridgeClient
    private val backupManager = app.backupManager
    private val storageManager = app.storageManager
    val googleDriveManager = app.googleDriveManager
    val universalExtensionManager = app.universalExtensionManager
    private val importer = LocalMediaImporter(application)

    val libraryItems: StateFlow<List<MediaItemEntity>> = repository.libraryItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryCategories: StateFlow<List<LibraryCategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryUpdates: StateFlow<List<ChapterEntity>> = repository.libraryUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyEntries: StateFlow<List<HistoryEntryEntity>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadTaskEntity>> = repository.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val extensions: StateFlow<List<ExtensionManifestEntity>> = repository.extensions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val repos: StateFlow<List<ExtensionRepoEntity>> = repository.repos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ecosystemSources: StateFlow<List<EcosystemSourceEntity>> = repository.ecosystemSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customLanguagePacks: StateFlow<List<CustomLanguagePackEntity>> = repository.customLanguagePacks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeCustomization: StateFlow<ThemeCustomization> = prefs.themeCustomization
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeCustomization())

    val activeLanguageCode: StateFlow<String> = prefs.activeLanguageCode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en")

    val floatingAiOrbEnabled: StateFlow<Boolean> = prefs.floatingAiOrbEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val readerPreferences: StateFlow<ReaderPreferences> = prefs.readerPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderPreferences())

    val mangaPreferences: StateFlow<MangaPreferences> = prefs.mangaPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MangaPreferences())

    val novelPreferences: StateFlow<NovelPreferences> = prefs.novelPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NovelPreferences())

    val animePreferences: StateFlow<AnimePreferences> = prefs.animePreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnimePreferences())

    val downloadPreferences: StateFlow<DownloadPreferences> = prefs.downloadPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DownloadPreferences())

    val storagePreferences: StateFlow<StoragePreferences> = prefs.storagePreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StoragePreferences())

    val customPacksMap: StateFlow<Map<String, String>> = customLanguagePacks
        .combine(activeLanguageCode) { packs, _ ->
            packs.associate { it.code to it.translationsJson }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _browseState = MutableStateFlow(BrowseState())
    val browseState: StateFlow<BrowseState> = _browseState.asStateFlow()

    private val _pendingExtensionReview = MutableStateFlow<PendingExtensionReview?>(null)
    val pendingExtensionReview: StateFlow<PendingExtensionReview?> = _pendingExtensionReview.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _ecosystemBusy = MutableStateFlow(false)
    val ecosystemBusy: StateFlow<Boolean> = _ecosystemBusy.asStateFlow()

    private val _exportedImmersionTsv = MutableStateFlow<String?>(null)
    val exportedImmersionTsv: StateFlow<String?> = _exportedImmersionTsv.asStateFlow()

    private val _backupBusy = MutableStateFlow(false)
    val backupBusy: StateFlow<Boolean> = _backupBusy.asStateFlow()

    private val _backupStatus = MutableStateFlow<String?>(null)
    val backupStatus: StateFlow<String?> = _backupStatus.asStateFlow()

    private val _storageReport = MutableStateFlow<StorageInspectionReport?>(null)
    val storageReport: StateFlow<StorageInspectionReport?> = _storageReport.asStateFlow()

    private val _storageBusy = MutableStateFlow(false)
    val storageBusy: StateFlow<Boolean> = _storageBusy.asStateFlow()

    private val _driveConnected = MutableStateFlow(googleDriveManager.hasValidSession())
    val driveConnected: StateFlow<Boolean> = _driveConnected.asStateFlow()

    private val _driveFiles = MutableStateFlow<List<DriveFileItem>>(emptyList())
    val driveFiles: StateFlow<List<DriveFileItem>> = _driveFiles.asStateFlow()

    private val _driveFolderStack = MutableStateFlow(listOf(DriveFolderCrumb("root", "My Drive")))
    val driveFolderStack: StateFlow<List<DriveFolderCrumb>> = _driveFolderStack.asStateFlow()

    private val _driveNextPageToken = MutableStateFlow<String?>(null)
    val driveNextPageToken: StateFlow<String?> = _driveNextPageToken.asStateFlow()

    private val _driveBusy = MutableStateFlow(false)
    val driveBusy: StateFlow<Boolean> = _driveBusy.asStateFlow()

    private val _driveStatusMessage = MutableStateFlow<String?>(null)
    val driveStatusMessage: StateFlow<String?> = _driveStatusMessage.asStateFlow()

    private val _driveConsentSender = MutableStateFlow<android.content.IntentSender?>(null)
    val driveConsentSender: StateFlow<android.content.IntentSender?> = _driveConsentSender.asStateFlow()

    val universalExtensions: StateFlow<List<UniversalExtensionEntity>> = universalExtensionManager.universalExtensions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preservedRepoArtifacts: StateFlow<List<PreservedRepoArtifactEntity>> = universalExtensionManager.preservedRepoArtifacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _repoFetchBusy = MutableStateFlow(false)
    val repoFetchBusy: StateFlow<Boolean> = _repoFetchBusy.asStateFlow()

    private val _repoInlineStatus = MutableStateFlow<String?>(null)
    val repoInlineStatus: StateFlow<String?> = _repoInlineStatus.asStateFlow()

    private val _extensionInstallProgress = MutableStateFlow<Map<String, InstallProgressUpdate>>(emptyMap())
    val extensionInstallProgress: StateFlow<Map<String, InstallProgressUpdate>> = _extensionInstallProgress.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultsSeeded()
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearExportedTsv() {
        _exportedImmersionTsv.value = null
    }

    fun selectBrowseType(type: MediaType) {
        _browseState.value = _browseState.value.copy(
            selectedType = type,
            selectedEcosystemSourceId = null,
            errorMessage = null,
        )
        searchBrowse(_browseState.value.query)
    }

    fun selectEcosystemSourceForBrowse(source: EcosystemSourceEntity?) {
        _browseState.value = _browseState.value.copy(
            selectedEcosystemSourceId = source?.id,
            errorMessage = null,
        )
        searchBrowse(_browseState.value.query)
    }

    fun updateBrowseQuery(query: String) {
        _browseState.value = _browseState.value.copy(query = query)
    }

    fun searchBrowse(query: String = _browseState.value.query) {
        val stateSnapshot = _browseState.value
        val activeEcoSource = stateSnapshot.selectedEcosystemSourceId?.let { id ->
            ecosystemSources.value.find { it.id == id }
        }
        viewModelScope.launch {
            _browseState.value = _browseState.value.copy(
                query = query,
                isLoading = true,
                errorMessage = null,
            )
            val result = if (activeEcoSource != null) {
                repository.searchEcosystemSource(activeEcoSource, query)
            } else {
                when (stateSnapshot.selectedType) {
                    MediaType.MANGA -> discovery.searchMangaDex(query)
                    MediaType.NOVEL -> discovery.searchGutendexNovels(query)
                    MediaType.ANIME -> discovery.searchAniListAnime(query)
                }
            }
            result.onSuccess { items ->
                if (activeEcoSource == null) {
                    repository.upsertDiscoveredMedia(items)
                }
                _browseState.value = _browseState.value.copy(
                    isLoading = false,
                    results = items,
                    errorMessage = if (items.isEmpty()) "No matching titles found." else null,
                )
            }.onFailure { err ->
                _browseState.value = _browseState.value.copy(
                    isLoading = false,
                    errorMessage = err.localizedMessage ?: "Network request failed.",
                )
            }
        }
    }

    fun importLocalFile(uri: Uri) {
        viewModelScope.launch {
            when (val res = importer.importDocument(uri)) {
                is LocalImportResult.MediaImported -> {
                    repository.importLocalMedia(res.item, res.chapters)
                    _statusBanner.value = "Imported \"${res.item.title}\" to Library."
                }
                is LocalImportResult.TextPayload -> {
                    val validation = ExtensionValidator.validateJson(res.content)
                    if (validation.isValid && validation.manifest != null) {
                        _pendingExtensionReview.value = PendingExtensionReview(validation, res.content)
                    } else {
                        val tvOrLegado = runCatching {
                            when {
                                res.content.contains("bookSourceName") -> EcosystemBridgeClient.parseEcosystemPayload("legado", res.content)
                                (
                                    res.content.contains("\"sites\"") ||
                                        res.content.contains("\"lives\"")
                                    ) ->
                                    EcosystemBridgeClient.parseEcosystemPayload("tvbox", res.content)
                                else -> null
                            }
                        }.getOrNull()
                        if (tvOrLegado != null && tvOrLegado.sources.isNotEmpty()) {
                            repository.persistEcosystemOutcome(tvOrLegado)
                            _statusBanner.value = tvOrLegado.summary
                        } else {
                            _statusBanner.value = validation.errors.firstOrNull()
                                ?: "Unsupported JSON file (${res.fileName})."
                        }
                    }
                }
                is LocalImportResult.Failed -> {
                    _statusBanner.value = res.reason
                }
            }
        }
    }

    fun importEcosystemFromUrl(ecosystemId: String, url: String) {
        viewModelScope.launch {
            _ecosystemBusy.value = true
            ecosystemBridge.importFromUrl(ecosystemId, url)
                .onSuccess { outcome ->
                    repository.persistEcosystemOutcome(outcome)
                    _statusBanner.value = outcome.summary
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to import from $ecosystemId."
                }
            _ecosystemBusy.value = false
        }
    }

    fun importEcosystemPayload(ecosystemId: String, rawPayload: String) {
        viewModelScope.launch {
            _ecosystemBusy.value = true
            runCatching {
                EcosystemBridgeClient.parseEcosystemPayload(ecosystemId, rawPayload)
            }.onSuccess { outcome ->
                repository.persistEcosystemOutcome(outcome)
                _statusBanner.value = outcome.summary
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Invalid $ecosystemId payload."
            }
            _ecosystemBusy.value = false
        }
    }

    fun deleteEcosystemSource(id: String) {
        viewModelScope.launch { repository.deleteEcosystemSource(id) }
    }

    fun exportImmersionTsv() {
        viewModelScope.launch {
            val entries = repository.getGlossarySnapshot()
            _exportedImmersionTsv.value = EcosystemBridgeClient.exportImmersionTsv(entries)
        }
    }

    fun submitExtensionManifestForReview(rawJson: String) {
        val validation = ExtensionValidator.validateJson(rawJson)
        if (validation.isValid && validation.manifest != null) {
            _pendingExtensionReview.value = PendingExtensionReview(validation, rawJson)
        } else {
            _statusBanner.value = validation.errors.joinToString("\n")
        }
    }

    fun confirmExtensionInstall() {
        val pending = _pendingExtensionReview.value ?: return
        val manifest: ExtensionManifest = pending.validation.manifest ?: return
        viewModelScope.launch {
            repository.saveApprovedExtension(manifest, pending.rawJson)
            _pendingExtensionReview.value = null
            _statusBanner.value = "Extension \"${manifest.name}\" approved and installed."
        }
    }

    fun dismissExtensionReview() {
        _pendingExtensionReview.value = null
    }

    fun removeExtension(id: String) {
        viewModelScope.launch { repository.removeExtension(id) }
    }

    fun addRepo(url: String, name: String) {
        if (!url.startsWith("https://", ignoreCase = true)) {
            _statusBanner.value = "Repository URLs must use HTTPS."
            return
        }
        viewModelScope.launch {
            repository.addRepo(url.trim(), name.trim().ifBlank { "Custom Repo" })
        }
    }

    fun removeRepo(url: String) {
        viewModelScope.launch { repository.removeRepo(url) }
    }

    // Library Categories, Status & Favorites
    fun toggleLibrary(mediaId: String, inLibrary: Boolean) {
        viewModelScope.launch { repository.toggleLibrary(mediaId, inLibrary) }
    }

    fun updateReadingStatus(mediaId: String, status: ReadingStatus) {
        viewModelScope.launch { repository.updateReadingStatus(mediaId, status) }
    }

    fun toggleFavorite(mediaId: String, favorite: Boolean) {
        viewModelScope.launch { repository.updateFavorite(mediaId, favorite) }
    }

    fun updateMediaCategories(mediaId: String, categories: List<String>) {
        viewModelScope.launch { repository.updateMediaCategories(mediaId, categories) }
    }

    fun createCategory(name: String) {
        viewModelScope.launch { repository.createCategory(name) }
    }

    fun deleteCategory(name: String) {
        viewModelScope.launch { repository.deleteCategory(name) }
    }

    // History & Download Queue controls
    fun deleteHistoryEntry(mediaId: String) {
        viewModelScope.launch { repository.deleteHistoryEntry(mediaId) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun pauseDownload(id: String) {
        viewModelScope.launch { repository.pauseDownload(id) }
    }

    fun resumeDownload(id: String) {
        viewModelScope.launch { repository.resumeDownload(id) }
    }

    fun cancelDownload(id: String) {
        viewModelScope.launch { repository.cancelDownload(id) }
    }

    fun retryDownload(id: String) {
        viewModelScope.launch { repository.retryDownload(id) }
    }

    fun setDownloadPriority(id: String, priority: Int) {
        viewModelScope.launch { repository.setDownloadPriority(id, priority) }
    }

    fun deleteDownload(id: String) {
        viewModelScope.launch { repository.deleteDownload(id) }
    }

    fun clearCompletedDownloads() {
        viewModelScope.launch { repository.clearCompletedDownloads() }
    }

    // Storage Manager actions
    fun refreshStorageInspection() {
        viewModelScope.launch {
            _storageBusy.value = true
            val currentPrefs = prefs.storagePreferences.first()
            _storageReport.value = storageManager.inspectStorage(currentPrefs)
            _storageBusy.value = false
        }
    }

    fun selectSafTreeUri(treeUri: Uri) {
        viewModelScope.launch {
            storageManager.takeSafTreePermission(treeUri)
            val label = treeUri.lastPathSegment ?: "External SD / SAF"
            val updated = prefs.storagePreferences.first().copy(
                activeBackend = StorageBackend.EXTERNAL_SAF,
                safTreeUri = treeUri.toString(),
                safDisplayName = label,
            )
            prefs.updateStoragePreferences { updated }
            storageManager.ensureSafStructure(treeUri.toString())
            _storageReport.value = storageManager.inspectStorage(updated)
            _statusBanner.value = "SAF storage location linked: $label"
        }
    }

    fun switchStorageBackend(backend: StorageBackend) {
        viewModelScope.launch {
            val current = prefs.storagePreferences.first()
            if (backend == StorageBackend.EXTERNAL_SAF && current.safTreeUri.isBlank()) {
                _statusBanner.value = "Select an External SD / SAF folder first."
                return@launch
            }
            val updated = current.copy(activeBackend = backend)
            prefs.updateStoragePreferences { updated }
            _storageReport.value = storageManager.inspectStorage(updated)
        }
    }

    fun clearStorageCaches() {
        viewModelScope.launch {
            _storageBusy.value = true
            val current = prefs.storagePreferences.first()
            val freedBytes = storageManager.clearCaches(current)
            _storageReport.value = storageManager.inspectStorage(current)
            _storageBusy.value = false
            _statusBanner.value = "Cleared ${freedBytes / (1024 * 1024)} MB of cache."
        }
    }

    fun migrateInternalToSaf() {
        viewModelScope.launch {
            val current = prefs.storagePreferences.first()
            if (current.safTreeUri.isBlank()) {
                _statusBanner.value = "Select an External SD / SAF folder first."
                return@launch
            }
            _storageBusy.value = true
            val res = storageManager.migrateInternalToSaf(current.safTreeUri)
            _storageReport.value = storageManager.inspectStorage(current)
            _storageBusy.value = false
            _statusBanner.value = res.message
        }
    }

    // Google Drive actions
    fun startDriveAuthorization() {
        viewModelScope.launch {
            _driveBusy.value = true
            when (val res = googleDriveManager.requestDriveAuthorization(includeReadonlyBrowse = true)) {
                is DriveAuthOutcome.Authorized -> {
                    _driveConnected.value = true
                    _driveStatusMessage.value = "Google Drive connected."
                    loadDriveFiles(folderId = "root", searchQuery = "")
                }
                is DriveAuthOutcome.NeedsConsentIntent -> {
                    _driveConsentSender.value = res.intentSender
                }
                is DriveAuthOutcome.Failed -> {
                    _driveConnected.value = false
                    _driveStatusMessage.value = res.message
                }
            }
            _driveBusy.value = false
        }
    }

    fun consumeDriveConsentSender() {
        _driveConsentSender.value = null
    }

    fun handleDriveAuthResult(data: Intent?) {
        when (val outcome = googleDriveManager.handleAuthorizationActivityResult(data)) {
            is DriveAuthOutcome.Authorized -> {
                _driveConnected.value = true
                _driveStatusMessage.value = "Google Drive authorized."
                loadDriveFiles(folderId = "root", searchQuery = "")
            }
            is DriveAuthOutcome.Failed -> {
                _driveConnected.value = false
                _driveStatusMessage.value = outcome.message
            }
            is DriveAuthOutcome.NeedsConsentIntent -> Unit
        }
    }

    fun loadDriveFiles(
        folderId: String = _driveFolderStack.value.lastOrNull()?.id ?: "root",
        searchQuery: String = "",
        appendPageToken: String? = null,
    ) {
        viewModelScope.launch {
            _driveBusy.value = true
            googleDriveManager.listFiles(folderId = folderId, searchQuery = searchQuery, pageToken = appendPageToken)
                .onSuccess { page ->
                    _driveConnected.value = true
                    _driveFiles.value = if (appendPageToken == null) page.files else _driveFiles.value + page.files
                    _driveNextPageToken.value = page.nextPageToken
                    _driveStatusMessage.value = if (page.files.isEmpty()) "No files in this folder." else null
                }
                .onFailure { err ->
                    _driveConnected.value = googleDriveManager.hasValidSession()
                    _driveStatusMessage.value = err.localizedMessage ?: "Failed to list Google Drive files."
                }
            _driveBusy.value = false
        }
    }

    fun openDriveFolder(folder: DriveFileItem) {
        if (!folder.isFolder) return
        _driveFolderStack.value = _driveFolderStack.value + DriveFolderCrumb(folder.id, folder.name)
        loadDriveFiles(folderId = folder.id)
    }

    fun navigateDriveUp() {
        val stack = _driveFolderStack.value
        if (stack.size <= 1) return
        val trimmed = stack.dropLast(1)
        _driveFolderStack.value = trimmed
        loadDriveFiles(folderId = trimmed.last().id)
    }

    fun importDriveFileToLibrary(file: DriveFileItem) {
        viewModelScope.launch {
            _driveBusy.value = true
            _driveStatusMessage.value = "Downloading ${file.name}…"
            val prefsSnapshot = prefs.storagePreferences.first()
            googleDriveManager.downloadFile(
                file = file,
                prefs = prefsSnapshot,
                destSubFolder = "Imports",
                onProgress = { pct -> _driveStatusMessage.value = "Downloading ${file.name}: $pct%" },
            ).onSuccess { savedUri ->
                val uri = Uri.parse(savedUri)
                when (val imported = importer.importDocument(uri)) {
                    is LocalImportResult.MediaImported -> {
                        repository.importLocalMedia(imported.item, imported.chapters)
                        _driveStatusMessage.value = "Imported \"${imported.item.title}\" to Library."
                    }
                    is LocalImportResult.TextPayload -> {
                        _driveStatusMessage.value = "Saved ${imported.fileName} to AKARI/Imports."
                    }
                    is LocalImportResult.Failed -> {
                        _driveStatusMessage.value = imported.reason
                    }
                }
            }.onFailure { err ->
                _driveStatusMessage.value = err.localizedMessage ?: "Drive download failed."
            }
            _driveBusy.value = false
        }
    }

    fun uploadEncryptedBackupToDrive(passphrase: String) {
        viewModelScope.launch {
            if (!googleDriveManager.hasValidSession()) {
                _driveStatusMessage.value = "Authorize Google Drive before uploading a backup."
                return@launch
            }
            _driveBusy.value = true
            val backupFile = File(storageManager.ensureInternalStructure(), "Backups/akari_cloud_backup_${System.currentTimeMillis()}.akarienc")
            val exportRes = backupManager.exportEncryptedBackup(Uri.fromFile(backupFile), passphrase)
            exportRes.onSuccess {
                googleDriveManager.uploadEncryptedBackup(backupFile)
                    .onSuccess { uploaded ->
                        _driveStatusMessage.value = "Uploaded encrypted backup (${uploaded.name}) to Google Drive."
                    }
                    .onFailure { err ->
                        _driveStatusMessage.value = err.localizedMessage ?: "Drive upload failed."
                    }
            }.onFailure { err ->
                _driveStatusMessage.value = err.localizedMessage ?: "Failed to create backup."
            }
            _driveBusy.value = false
        }
    }

    fun disconnectDrive() {
        googleDriveManager.disconnect()
        _driveConnected.value = false
        _driveFiles.value = emptyList()
        _driveStatusMessage.value = "Disconnected from Google Drive. You may also revoke access at myaccount.google.com/permissions."
    }

    fun prepareDriveVideoStream(
        fileId: String,
        title: String,
        onReady: (mediaId: String, chapterId: String) -> Unit,
    ) {
        val mediaId = "drive_media_$fileId"
        val chapterId = "drive_ep_$fileId"
        viewModelScope.launch {
            val existing = repository.observeMedia(mediaId).first()
            if (existing == null) {
                val item = MediaItemEntity(
                    id = mediaId,
                    title = title,
                    author = "Google Drive",
                    synopsis = "Authenticated private video streamed from Google Drive.",
                    mediaType = MediaType.ANIME,
                    sourceId = "source_google_drive",
                    sourceName = "Google Drive",
                    coverUrl = "",
                    externalUrl = "drive://$fileId",
                    inLibrary = false,
                )
                val ep = ChapterEntity(
                    id = chapterId,
                    mediaId = mediaId,
                    chapterNumber = 1f,
                    title = title,
                    videoStreamUrl = "drive://$fileId",
                )
                repository.importLocalMedia(item, listOf(ep))
            }
            onReady(mediaId, chapterId)
        }
    }

    // Theme & Language settings
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setThemeColors(accentArgb: Long, secondaryArgb: Long) {
        viewModelScope.launch { prefs.setThemeColors(accentArgb, secondaryArgb) }
    }

    fun setThemePreset(preset: com.akari.reader.ui.theme.AkariEbookPreset) {
        viewModelScope.launch {
            prefs.setThemePreset(preset.id, preset.themeMode, preset.palette)
        }
    }

    fun updateCustomColorPalette(palette: com.akari.reader.core.model.AkariColorPalette) {
        viewModelScope.launch { prefs.setCustomColorPalette(palette) }
    }

    fun resetThemeToDefault() {
        viewModelScope.launch { prefs.resetThemeToBlackEbook() }
    }

    fun setLanguageCode(code: String) {
        viewModelScope.launch { prefs.setLanguageCode(code) }
    }

    fun saveCustomLanguagePack(code: String, displayName: String, nativeName: String, translationsJson: String) {
        viewModelScope.launch {
            repository.saveCustomLanguagePack(
                CustomLanguagePackEntity(
                    code = code.trim().lowercase(),
                    displayName = displayName.trim(),
                    nativeName = nativeName.trim(),
                    translationsJson = translationsJson,
                ),
            )
            prefs.setLanguageCode(code.trim().lowercase())
            _statusBanner.value = "Saved & activated language pack: $displayName"
        }
    }

    fun deleteCustomLanguagePack(code: String) {
        viewModelScope.launch {
            repository.deleteCustomLanguagePack(code)
            if (activeLanguageCode.value == code) {
                prefs.setLanguageCode("en")
            }
        }
    }

    fun setFloatingAiOrbEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setFloatingAiOrbEnabled(enabled) }
    }

    // Legacy & Consolidated Typed Reader/App Preferences
    fun setMangaReaderMode(mode: ReaderMode) {
        viewModelScope.launch { prefs.setMangaReaderMode(mode) }
    }

    fun setNovelTypography(fontSizeSp: Float, lineHeight: Float) {
        viewModelScope.launch { prefs.setNovelTypography(fontSizeSp, lineHeight) }
    }

    fun setNovelLayoutAndFont(marginDp: Int, fontFamily: NovelFontFamily, justify: Boolean) {
        viewModelScope.launch { prefs.setNovelLayoutAndFont(marginDp, fontFamily, justify) }
    }

    fun setNovelSurfaceTheme(surface: NovelSurfaceTheme) {
        viewModelScope.launch { prefs.setNovelSurfaceTheme(surface) }
    }

    fun updateMangaPreferences(transform: (MangaPreferences) -> MangaPreferences) {
        viewModelScope.launch { prefs.updateMangaPreferences(transform) }
    }

    fun updateNovelPreferences(transform: (NovelPreferences) -> NovelPreferences) {
        viewModelScope.launch { prefs.updateNovelPreferences(transform) }
    }

    fun resetNovelPreferences() {
        viewModelScope.launch { prefs.resetNovelPreferences() }
    }

    fun updateAnimePreferences(transform: (AnimePreferences) -> AnimePreferences) {
        viewModelScope.launch { prefs.updateAnimePreferences(transform) }
    }

    fun updateDownloadPreferences(transform: (DownloadPreferences) -> DownloadPreferences) {
        viewModelScope.launch { prefs.updateDownloadPreferences(transform) }
    }

    fun updateStoragePreferences(transform: (StoragePreferences) -> StoragePreferences) {
        viewModelScope.launch { prefs.updateStoragePreferences(transform) }
    }

    fun setCloudLibrarySettings(baseUrl: String, authHeader: String) {
        viewModelScope.launch { prefs.setCloudLibrarySettings(baseUrl, authHeader) }
    }

    fun exportEncryptedBackup(uri: Uri, passphrase: String) {
        viewModelScope.launch {
            _backupBusy.value = true
            backupManager.exportEncryptedBackup(uri, passphrase)
                .onSuccess { summary ->
                    val msg = "Encrypted backup saved (${summary.mediaCount} titles, ${summary.chapterCount} chapters, ${summary.glossaryCount} glossary)."
                    _backupStatus.value = msg
                    _statusBanner.value = msg
                }
                .onFailure { err ->
                    _backupStatus.value = err.localizedMessage ?: "Encrypted backup export failed."
                }
            _backupBusy.value = false
        }
    }

    fun restoreEncryptedBackup(uri: Uri, passphrase: String) {
        viewModelScope.launch {
            _backupBusy.value = true
            backupManager.restoreEncryptedBackup(uri, passphrase)
                .onSuccess { summary ->
                    val msg = "Restored ${summary.mediaCount} titles, ${summary.chapterCount} chapters," +
                        "${summary.glossaryCount} glossary & ${summary.ecosystemSourceCount} sources."
                    _backupStatus.value = msg
                    _statusBanner.value = msg
                }
                .onFailure { err ->
                    _backupStatus.value = err.localizedMessage ?: "Encrypted backup restore failed."
                }
            _backupBusy.value = false
        }
    }

    fun getFileDisplayName(uri: Uri): String {
        return app.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
        } ?: uri.lastPathSegment ?: "file"
    }

    // Universal Extension Manager lifecycle actions
    fun fetchUniversalRepository(url: String) {
        viewModelScope.launch {
            _repoFetchBusy.value = true
            _repoInlineStatus.value = null
            universalExtensionManager.inspectAndImportRepository(url)
                .onSuccess { result ->
                    if (result.extensions.isEmpty()) {
                        _repoInlineStatus.value = result.statusMessage
                    } else {
                        val cleanUrl = url.trim().trimEnd('/')
                        if (cleanUrl.startsWith("https://", ignoreCase = true)) {
                            repository.addRepo(cleanUrl, "${result.detectedEcosystemId} repo")
                        }
                        _repoInlineStatus.value = null
                    }
                }
                .onFailure { err ->
                    _repoInlineStatus.value = err.localizedMessage ?: "Repository fetch failed."
                }
            _repoFetchBusy.value = false
        }
    }

    fun observeUniversalExtension(extensionId: String) =
        universalExtensionManager.observeExtension(extensionId)

    fun observeExtensionDependencies(extensionId: String) =
        universalExtensionManager.observeDependencies(extensionId)

    fun checkExtensionCompatibility(extensionId: String) {
        viewModelScope.launch {
            universalExtensionManager.checkCompatibility(extensionId)
        }
    }

    fun installAndVerifyExtension(extensionId: String) {
        viewModelScope.launch {
            universalExtensionManager.installAndVerifyExtension(extensionId) { update ->
                _extensionInstallProgress.value = _extensionInstallProgress.value + (extensionId to update)
            }.onSuccess { ver ->
                _statusBanner.value = ver.summary
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Extension installation failed."
            }
        }
    }

    fun uninstallUniversalExtension(extensionId: String) {
        viewModelScope.launch {
            universalExtensionManager.uninstallExtension(extensionId)
            _extensionInstallProgress.value = _extensionInstallProgress.value - extensionId
            _statusBanner.value = "Extension uninstalled."
        }
    }

    fun testExecuteUniversalExtension(extensionId: String, query: String = "test") {
        viewModelScope.launch {
            universalExtensionManager.executeExtension(
                extensionId,
                RuntimeExecutionInput(action = "SEARCH", query = query),
            ).onSuccess { out ->
                _statusBanner.value = out.diagnostic
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Execution test failed."
            }
        }
    }
}
