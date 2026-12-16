package com.example.ui.viewmodel

import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AkariDatabase
import com.example.data.local.AppPreferencesState
import com.example.data.local.ExtensionStoreEntity
import com.example.data.remote.ConnectionManager
import com.example.data.remote.ConnectivityTestResult
import com.example.data.repository.AkariRepository
import com.example.data.security.SecurityManager
import com.example.data.storage.StorageAndSafManager
import com.example.data.storage.StorageOverview
import com.example.data.workers.AkariWorkScheduler
import com.example.model.Category
import com.example.model.DownloadItem
import com.example.model.HistoryItem
import com.example.model.LibraryDisplayMode
import com.example.model.LibraryMangaItem
import com.example.model.LibrarySortMode
import com.example.model.Manga
import com.example.model.MediaType
import com.example.model.ReadingMode
import com.example.model.UpdateItem
import com.example.ui.theme.AkariThemePreset
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val items: List<LibraryMangaItem> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryIndex: Int = 0,
    val selectedMediaFilter: String = "ALL",
    val searchQuery: String = "",
    val selectedMangaIds: Set<Long> = emptySet(),
    val isRefreshing: Boolean = false,
)

class MainViewModel(
    private val appContext: Context,
    val repository: AkariRepository,
    val storageManager: StorageAndSafManager,
    private val database: AkariDatabase,
) : ViewModel() {

    val preferences: StateFlow<AppPreferencesState> = repository.preferences.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppPreferencesState())

    val categories: StateFlow<List<Category>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val historyItems: StateFlow<List<HistoryItem>> = repository.historyItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val updateItems: StateFlow<List<UpdateItem>> = repository.updateItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val downloadQueue: StateFlow<List<DownloadItem>> = repository.downloadQueue
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val extensionStores: StateFlow<List<ExtensionStoreEntity>> = repository.extensionStores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _librarySearchQuery = MutableStateFlow("")
    private val _selectedCategoryIndex = MutableStateFlow(0)
    private val _selectedMediaFilter = MutableStateFlow("ALL")
    private val _selectedLibraryMangaIds = MutableStateFlow<Set<Long>>(emptySet())
    private val _isRefreshingLibrary = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _storageOverview = MutableStateFlow<StorageOverview?>(null)
    val storageOverview: StateFlow<StorageOverview?> = _storageOverview.asStateFlow()

    private val _connectivityResult = MutableStateFlow<ConnectivityTestResult?>(null)
    val connectivityResult: StateFlow<ConnectivityTestResult?> = _connectivityResult.asStateFlow()

    private val _dbIntegrityReport = MutableStateFlow<String?>(null)
    val dbIntegrityReport: StateFlow<String?> = _dbIntegrityReport.asStateFlow()

    val libraryState: StateFlow<LibraryUiState> = combine(
        repository.libraryItems,
        repository.categories,
        preferences,
        _librarySearchQuery,
        _selectedCategoryIndex,
        _selectedMediaFilter,
        _selectedLibraryMangaIds,
        _isRefreshingLibrary,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allItems = values[0] as List<LibraryMangaItem>
        @Suppress("UNCHECKED_CAST")
        val cats = values[1] as List<Category>
        val prefs = values[2] as AppPreferencesState
        val query = values[3] as String
        val catIdx = (values[4] as Int).coerceIn(0, cats.size)
        val mediaFilter = values[5] as String
        @Suppress("UNCHECKED_CAST")
        val selectedIds = values[6] as Set<Long>
        val refreshing = values[7] as Boolean

        val activeCategoryId = if (catIdx == 0) null else cats.getOrNull(catIdx - 1)?.id
        val filtered = allItems.filter { item ->
            val matchesCat = activeCategoryId == null || activeCategoryId in item.categoryIds
            val matchesMedia = when (mediaFilter) {
                "MANGA" -> item.manga.mediaType == MediaType.MANGA || item.manga.mediaType == MediaType.COMIC
                "NOVEL" -> item.manga.mediaType == MediaType.NOVEL || item.manga.mediaType == MediaType.LIGHT_NOVEL
                "ANIME" -> item.manga.mediaType == MediaType.ANIME || item.manga.mediaType == MediaType.VIDEO
                else -> true
            }
            val matchesQuery = query.isBlank() ||
                item.manga.title.contains(query, ignoreCase = true) ||
                item.manga.author.contains(query, ignoreCase = true) ||
                item.manga.genres.any { it.contains(query, ignoreCase = true) }
            val matchesUnread = !prefs.filterUnreadOnly || item.unreadCount > 0
            val matchesDownloaded = (!prefs.filterDownloadedOnly && !prefs.downloadedOnlyMode) ||
                item.downloadedCount > 0
            matchesCat && matchesMedia && matchesQuery && matchesUnread && matchesDownloaded
        }

        val sorted = when (prefs.librarySortMode) {
            LibrarySortMode.TITLE -> filtered.sortedBy { it.manga.title.lowercase() }
            LibrarySortMode.LAST_READ -> filtered.sortedBy { it.lastReadAt ?: 0L }
            LibrarySortMode.UNREAD_COUNT -> filtered.sortedBy { it.unreadCount }
            LibrarySortMode.DATE_ADDED -> filtered.sortedBy { it.manga.favoriteAt ?: 0L }
            LibrarySortMode.LATEST_CHAPTER -> filtered.sortedBy { it.manga.lastUpdatedAt }
        }.let { if (prefs.librarySortAscending) it else it.reversed() }

        LibraryUiState(
            items = sorted,
            categories = cats,
            selectedCategoryIndex = catIdx,
            selectedMediaFilter = mediaFilter,
            searchQuery = query,
            selectedMangaIds = selectedIds,
            isRefreshing = refreshing,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun setLibrarySearch(query: String) {
        _librarySearchQuery.value = query
    }

    fun selectCategoryIndex(index: Int) {
        _selectedCategoryIndex.value = index
    }

    fun setMediaFilter(filter: String) {
        _selectedMediaFilter.value = filter
    }

    fun toggleMangaSelection(mangaId: Long) {
        _selectedLibraryMangaIds.value = _selectedLibraryMangaIds.value.let { current ->
            if (mangaId in current) current - mangaId else current + mangaId
        }
    }

    fun clearLibrarySelection() {
        _selectedLibraryMangaIds.value = emptySet()
    }

    fun selectAllLibrary() {
        _selectedLibraryMangaIds.value = libraryState.value.items.map { it.manga.id }.toSet()
    }

    fun invertLibrarySelection() {
        val all = libraryState.value.items.map { it.manga.id }.toSet()
        _selectedLibraryMangaIds.value = all - _selectedLibraryMangaIds.value
    }

    fun markSelectionRead(read: Boolean) {
        val ids = _selectedLibraryMangaIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.markAllChaptersReadForManga(ids, read)
            _selectedLibraryMangaIds.value = emptySet()
            _statusMessage.value = if (read) "Marked chapters as read" else "Marked chapters as unread"
        }
    }

    fun removeSelectionFromLibrary() {
        val ids = _selectedLibraryMangaIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            ids.forEach { repository.toggleLibraryFavorite(it) }
            _selectedLibraryMangaIds.value = emptySet()
            _statusMessage.value = "Removed ${ids.size} title(s) from library"
        }
    }

    fun assignSelectionCategories(categoryIds: List<Long>) {
        val ids = _selectedLibraryMangaIds.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            ids.forEach { repository.setMangaCategories(it, categoryIds) }
            _selectedLibraryMangaIds.value = emptySet()
            _statusMessage.value = "Updated categories"
        }
    }

    fun refreshLibraryUpdates() {
        if (_isRefreshingLibrary.value) return
        viewModelScope.launch {
            _isRefreshingLibrary.value = true
            val result = repository.refreshLibraryUpdates()
            _isRefreshingLibrary.value = false
            _statusMessage.value = result.fold(
                onSuccess = { added ->
                    if (added > 0) "Found $added new chapter(s)" else "Library is up to date"
                },
                onFailure = { "Update check failed: ${it.message}" },
            )
        }
    }

    fun importLocalDocument(uri: Uri, displayName: String, onImported: (Long) -> Unit) {
        viewModelScope.launch {
            val prefs = preferences.value
            val existingDuplicates = if (prefs.duplicateTitleCheck) {
                repository.findDuplicateCandidates(displayName.substringBeforeLast('.'))
            } else {
                emptyList()
            }
            repository.importLocalBookFromUri(appContext, uri, displayName).fold(
                onSuccess = { newId ->
                    val dupNote = if (existingDuplicates.isNotEmpty()) " (Duplicate title detected)" else ""
                    _statusMessage.value = "Imported \"$displayName\"$dupNote"
                    onImported(newId)
                },
                onFailure = { err ->
                    _statusMessage.value = "Import failed: ${err.message}"
                },
            )
        }
    }

    suspend fun getFirstUnreadChapterId(mangaId: Long): Long? {
        return repository.getFirstUnreadChapter(mangaId)?.id
    }

    suspend fun getMangaById(mangaId: Long): Manga? {
        return repository.observeManga(mangaId).first()
    }

    fun updatePreferences(transform: (AppPreferencesState) -> AppPreferencesState) {
        viewModelScope.launch {
            repository.preferences.updatePreferences(transform)
            val updated = repository.preferences.state.first()
            AkariWorkScheduler.syncSchedules(appContext, updated)
        }
    }

    fun resetTheme() = viewModelScope.launch {
        repository.preferences.resetTheme()
        _statusMessage.value = "Theme reset to Permanent Square E-book default"
    }

    fun resetAllSettings() = viewModelScope.launch {
        repository.preferences.resetAllSettings()
        AkariWorkScheduler.syncSchedules(appContext, repository.preferences.state.first())
        _statusMessage.value = "All settings restored to defaults"
    }

    suspend fun exportSettingsJson(): String = repository.preferences.exportSettingsJson()

    fun importSettingsJson(raw: String) = viewModelScope.launch {
        repository.preferences.importSettingsJson(raw).fold(
            onSuccess = { _statusMessage.value = "Settings imported successfully" },
            onFailure = { _statusMessage.value = "Settings import failed: ${it.message}" },
        )
    }

    fun setDisplayMode(mode: LibraryDisplayMode) = viewModelScope.launch {
        repository.preferences.setLibraryDisplayMode(mode)
    }

    fun setSortMode(mode: LibrarySortMode, ascending: Boolean) = viewModelScope.launch {
        repository.preferences.setLibrarySort(mode, ascending)
    }

    fun setFilters(unreadOnly: Boolean, downloadedOnly: Boolean, bookmarkedOnly: Boolean) =
        viewModelScope.launch {
            repository.preferences.setLibraryFilters(unreadOnly, downloadedOnly, bookmarkedOnly)
        }

    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch {
        repository.preferences.setThemeMode(mode)
    }

    fun setThemePreset(preset: AkariThemePreset) = viewModelScope.launch {
        repository.preferences.setThemePreset(preset)
    }

    fun setAmoledBlack(enabled: Boolean) = viewModelScope.launch {
        repository.preferences.setAmoledBlack(enabled)
    }

    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch {
        repository.preferences.setDynamicColor(enabled)
    }

    fun setDefaultReadingMode(mode: ReadingMode) = viewModelScope.launch {
        repository.preferences.setDefaultReadingMode(mode)
    }

    fun setShowPageNumbers(show: Boolean) = viewModelScope.launch {
        repository.preferences.setShowPageNumbers(show)
    }

    fun setKeepScreenOn(keepOn: Boolean) = viewModelScope.launch {
        repository.preferences.setKeepScreenOn(keepOn)
    }

    fun setDownloadedOnlyMode(enabled: Boolean) = viewModelScope.launch {
        repository.preferences.setDownloadedOnlyMode(enabled)
    }

    fun setIncognitoMode(enabled: Boolean) = viewModelScope.launch {
        repository.preferences.setIncognitoMode(enabled)
    }

    fun setOnboardingCompleted(completed: Boolean) = viewModelScope.launch {
        repository.preferences.setOnboardingCompleted(completed)
    }

    fun persistSafFolder(uri: Uri) = viewModelScope.launch {
        val label = storageManager.persistSafPermission(uri)
        repository.preferences.updatePreferences {
            it.copy(safTreeUri = uri.toString(), safFolderDisplayName = label)
        }
        refreshStorageOverview()
        _statusMessage.value = "SAF directory configured: $label"
    }

    fun refreshStorageOverview() = viewModelScope.launch {
        val preferSd = preferences.value.sdCardPreferred
        _storageOverview.value = storageManager.inspectStorage(preferSd)
    }

    fun clearImageCache() = viewModelScope.launch {
        val freed = storageManager.clearImageAndTempCache()
        refreshStorageOverview()
        _statusMessage.value = "Cleared ${StorageAndSafManager.formatBytes(freed)} of cache"
    }

    fun clearAllDownloads() = viewModelScope.launch {
        val freed = storageManager.clearAllDownloads()
        refreshStorageOverview()
        _statusMessage.value = "Cleared ${StorageAndSafManager.formatBytes(freed)} of downloaded files"
    }

    fun testConnectivity() = viewModelScope.launch {
        val res = ConnectionManager.testConnectivity(preferences.value)
        _connectivityResult.value = res
    }

    fun runDatabaseIntegrityCheck() = viewModelScope.launch {
        val status = database.checkIntegrity()
        val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val lowRam = am?.isLowRamDevice ?: false
        val maxHeapMb = Runtime.getRuntime().maxMemory() / (1024 * 1024)
        _dbIntegrityReport.value = "SQLite PRAGMA integrity_check: $status • Low-RAM device: $lowRam • Max Heap: ${maxHeapMb}MB"
    }

    fun saveAppLockPin(pin: String) {
        if (pin.length < 4) {
            _statusMessage.value = "PIN must be at least 4 digits"
            return
        }
        val salt = SecurityManager.generateSaltHex()
        val hash = SecurityManager.hashPin(pin, salt)
        updatePreferences {
            it.copy(appLockEnabled = true, pinHash = hash, pinSalt = salt)
        }
        _statusMessage.value = "App Lock PIN saved"
    }

    fun verifyAppLockPin(pin: String): Boolean {
        val p = preferences.value
        return SecurityManager.verifyPin(pin, p.pinHash, p.pinSalt)
    }

    fun disableAppLock() {
        updatePreferences {
            it.copy(appLockEnabled = false, biometricLockEnabled = false, pinHash = null, pinSalt = null)
        }
        _statusMessage.value = "App Lock disabled"
    }

    fun saveCustomAiKey(rawKey: String) {
        val trimmed = rawKey.trim()
        if (trimmed.isEmpty()) return
        val encrypted = SecurityManager.encryptString(appContext, trimmed)
        updatePreferences { it.copy(customAiKeyEncrypted = encrypted) }
        _statusMessage.value = "Custom AI key encrypted in Keystore vault"
    }

    fun clearCustomAiKey() {
        updatePreferences { it.copy(customAiKeyEncrypted = null) }
        _statusMessage.value = "Custom AI key removed"
    }

    fun createCategory(name: String) = viewModelScope.launch { repository.createCategory(name) }
    fun renameCategory(id: Long, name: String) = viewModelScope.launch { repository.renameCategory(id, name) }
    fun moveCategory(id: Long, delta: Int) = viewModelScope.launch { repository.moveCategory(id, delta) }
    fun deleteCategory(id: Long) = viewModelScope.launch { repository.deleteCategory(id) }

    fun removeHistoryEntry(mangaId: Long) = viewModelScope.launch { repository.removeHistoryEntry(mangaId) }
    fun clearAllHistory() = viewModelScope.launch { repository.clearAllHistory() }

    fun cancelDownload(id: String) = repository.cancelDownload(id)
    fun pauseOrResumeDownload(id: String) = repository.pauseOrResumeDownload(id)
    fun clearCompletedDownloads() = repository.clearCompletedDownloads()

    fun addExtensionStore(name: String, url: String) = viewModelScope.launch {
        val ok = repository.addExtensionStore(name, url)
        _statusMessage.value = if (ok) "Extension store added" else "Enter a valid https:// store URL"
    }

    fun removeExtensionStore(url: String) = viewModelScope.launch {
        repository.removeExtensionStore(url)
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(raw: String) = viewModelScope.launch {
        repository.importBackupJson(raw).fold(
            onSuccess = { count -> _statusMessage.value = "Restored $count manga from backup" },
            onFailure = { _statusMessage.value = "Backup restore failed: ${it.message}" },
        )
    }

    companion object {
        fun factory(
            appContext: Context,
            repository: AkariRepository,
            storageManager: StorageAndSafManager,
            database: AkariDatabase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(appContext, repository, storageManager, database) as T
            }
        }
    }
}
