package com.akari.reader.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.AkariApplication
import com.akari.reader.core.model.ExtensionManifest
import com.akari.reader.core.model.ExtensionValidationResult
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.NovelSurfaceTheme
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.data.local.ChapterEntity
import com.akari.reader.data.local.CustomLanguagePackEntity
import com.akari.reader.data.local.DownloadTaskEntity
import com.akari.reader.data.local.ExtensionManifestEntity
import com.akari.reader.data.local.ExtensionRepoEntity
import com.akari.reader.data.local.HistoryEntryEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.network.ExtensionValidator
import com.akari.reader.data.network.LocalImportResult
import com.akari.reader.data.network.LocalMediaImporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BrowseState(
    val selectedType: MediaType = MediaType.MANGA,
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<MediaItemEntity> = emptyList(),
    val errorMessage: String? = null
)

data class PendingExtensionReview(
    val validation: ExtensionValidationResult,
    val rawJson: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AkariApplication
    private val repository = app.repository
    private val prefs = app.preferencesRepository
    private val discovery = app.discoveryClient
    private val importer = LocalMediaImporter(application)

    val libraryItems: StateFlow<List<MediaItemEntity>> = repository.libraryItems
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

    init {
        viewModelScope.launch {
            repository.ensureDefaultsSeeded()
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun selectBrowseType(type: MediaType) {
        _browseState.value = _browseState.value.copy(selectedType = type, errorMessage = null)
        searchBrowse(_browseState.value.query)
    }

    fun updateBrowseQuery(query: String) {
        _browseState.value = _browseState.value.copy(query = query)
    }

    fun searchBrowse(query: String = _browseState.value.query) {
        val targetType = _browseState.value.selectedType
        viewModelScope.launch {
            _browseState.value = _browseState.value.copy(
                query = query,
                isLoading = true,
                errorMessage = null
            )
            val result = when (targetType) {
                MediaType.MANGA -> discovery.searchMangaDex(query)
                MediaType.NOVEL -> discovery.searchGutendexNovels(query)
                MediaType.ANIME -> discovery.searchAniListAnime(query)
            }
            result.onSuccess { items ->
                repository.upsertDiscoveredMedia(items)
                _browseState.value = _browseState.value.copy(
                    isLoading = false,
                    results = items,
                    errorMessage = if (items.isEmpty()) "No matching titles found." else null
                )
            }.onFailure { err ->
                _browseState.value = _browseState.value.copy(
                    isLoading = false,
                    errorMessage = err.localizedMessage ?: "Network request failed."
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
                        _statusBanner.value = validation.errors.firstOrNull()
                            ?: "Unsupported JSON file (${res.fileName})."
                    }
                }
                is LocalImportResult.Failed -> {
                    _statusBanner.value = res.reason
                }
            }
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
        viewModelScope.launch {
            repository.removeExtension(id)
        }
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
        viewModelScope.launch {
            repository.removeRepo(url)
        }
    }

    fun toggleLibrary(mediaId: String, inLibrary: Boolean) {
        viewModelScope.launch {
            repository.toggleLibrary(mediaId, inLibrary)
        }
    }

    fun deleteHistoryEntry(mediaId: String) {
        viewModelScope.launch {
            repository.deleteHistoryEntry(mediaId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun deleteDownload(id: String) {
        viewModelScope.launch {
            repository.deleteDownload(id)
        }
    }

    fun clearCompletedDownloads() {
        viewModelScope.launch {
            repository.clearCompletedDownloads()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setThemeColors(accentArgb: Long, secondaryArgb: Long) {
        viewModelScope.launch { prefs.setThemeColors(accentArgb, secondaryArgb) }
    }

    fun setCardCornerDp(dp: Int) {
        viewModelScope.launch { prefs.setCardCornerDp(dp) }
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
                    translationsJson = translationsJson
                )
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

    fun setMangaReaderMode(mode: ReaderMode) {
        viewModelScope.launch { prefs.setMangaReaderMode(mode) }
    }

    fun setNovelTypography(fontSizeSp: Float, lineHeight: Float) {
        viewModelScope.launch { prefs.setNovelTypography(fontSizeSp, lineHeight) }
    }

    fun setNovelSurfaceTheme(surface: NovelSurfaceTheme) {
        viewModelScope.launch { prefs.setNovelSurfaceTheme(surface) }
    }
}
