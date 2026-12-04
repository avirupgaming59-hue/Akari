package com.akari.reader.ui.screens.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akari.reader.data.local.CategoryEntity
import com.akari.reader.data.local.DownloadEntity
import com.akari.reader.data.local.GlossaryEntity
import com.akari.reader.data.model.AiWorkspaceConfig
import com.akari.reader.data.model.AppThemeId
import com.akari.reader.data.model.MangaStatus
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.ThemeMode
import com.akari.reader.data.network.AiCallResult
import com.akari.reader.data.preferences.AkariSettingsSnapshot
import com.akari.reader.data.repository.AkariRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StatsSnapshot(
    val libraryCount: Int = 0,
    val completedCount: Int = 0,
    val startedCount: Int = 0,
    val localCount: Int = 0,
    val totalChapters: Int = 0,
    val readChapters: Int = 0,
    val downloadedChapters: Int = 0,
    val totalReadDurationMs: Long = 0L,
    val trackedCount: Int = 0,
    val meanScore: Float = 0f,
)

data class MoreUiState(
    val settings: AkariSettingsSnapshot = AkariSettingsSnapshot(),
    val categories: List<CategoryEntity> = emptyList(),
    val downloads: List<DownloadEntity> = emptyList(),
    val glossary: List<GlossaryEntity> = emptyList(),
    val stats: StatsSnapshot = StatsSnapshot(),
    val aiStatusMessage: String? = null,
    val aiTranslationOutput: String? = null,
    val isAiBusy: Boolean = false,
    val backupMessage: String? = null,
)

class MoreViewModel(private val repository: AkariRepository) : ViewModel() {

    private val aiStatus = MutableStateFlow<String?>(null)
    private val aiOutput = MutableStateFlow<String?>(null)
    private val aiBusy = MutableStateFlow(false)
    private val backupMessage = MutableStateFlow<String?>(null)

    private val statsFlow = combine(
        repository.observeLibrary(),
        repository.observeHistory(),
        repository.observeAllTracks(),
    ) { library, history, tracks ->
        val allChapters = library.flatMap { it.chapters }
        val scoredTracks = tracks.filter { it.score > 0f }
        StatsSnapshot(
            libraryCount = library.size,
            completedCount = library.count { it.manga.status == MangaStatus.COMPLETED },
            startedCount = library.count { it.chapters.any { ch -> ch.read || ch.lastPageRead > 0 } },
            localCount = library.count { it.manga.sourceId == 0L },
            totalChapters = allChapters.size,
            readChapters = allChapters.count { it.read },
            downloadedChapters = allChapters.count { it.downloaded },
            totalReadDurationMs = history.sumOf { it.history.readDurationMs },
            trackedCount = tracks.map { it.mangaId }.distinct().size,
            meanScore = if (scoredTracks.isEmpty()) 0f else scoredTracks.map { it.score }.average().toFloat(),
        )
    }

    val uiState: StateFlow<MoreUiState> = combine(
        repository.settingsFlow,
        repository.observeCategories(),
        repository.observeDownloads(),
        repository.observeGlossary(),
        combine(statsFlow, aiStatus, aiOutput, aiBusy, backupMessage) { st, aSt, aOut, busy, bMsg ->
            AuxState(st, aSt, aOut, busy, bMsg)
        },
    ) { settings, cats, downloads, glossary, aux ->
        MoreUiState(
            settings = settings,
            categories = cats,
            downloads = downloads,
            glossary = glossary,
            stats = aux.stats,
            aiStatusMessage = aux.aiStatus,
            aiTranslationOutput = aux.aiOutput,
            isAiBusy = aux.aiBusy,
            backupMessage = aux.backupMsg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MoreUiState())

    fun setDownloadedOnly(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.setDownloadedOnly(enabled) }
    }

    fun setIncognitoMode(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.setIncognitoMode(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.prefs.setThemeMode(mode) }
    }

    fun setAppTheme(theme: AppThemeId) {
        viewModelScope.launch { repository.prefs.setAppTheme(theme) }
    }

    fun setAmoledDark(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.setAmoledDark(enabled) }
    }

    fun setDefaultReadingMode(mode: ReadingMode) {
        viewModelScope.launch { repository.prefs.setDefaultReadingMode(mode) }
    }

    fun setKeepScreenOn(keep: Boolean) {
        viewModelScope.launch { repository.prefs.setKeepScreenOn(keep) }
    }

    fun setShowPageNumber(show: Boolean) {
        viewModelScope.launch { repository.prefs.setShowPageNumber(show) }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.setAppLockEnabled(enabled) }
    }

    fun setGridColumns(cols: Int) {
        viewModelScope.launch { repository.prefs.setGridColumns(cols) }
    }

    // Categories
    fun createCategory(name: String) {
        viewModelScope.launch { repository.createCategory(name) }
    }

    fun renameCategory(category: CategoryEntity, newName: String) {
        viewModelScope.launch { repository.renameCategory(category, newName) }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch { repository.deleteCategory(categoryId) }
    }

    fun moveCategory(category: CategoryEntity, up: Boolean) {
        viewModelScope.launch { repository.reorderCategory(category, up) }
    }

    // Downloads
    fun cancelDownload(id: Long) {
        viewModelScope.launch { repository.cancelDownload(id) }
    }

    fun clearDownloads() {
        viewModelScope.launch { repository.clearDownloadQueue() }
    }

    // Backup & Restore
    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun restoreBackupJson(raw: String) {
        viewModelScope.launch {
            repository.restoreBackupJson(raw)
                .onSuccess { count -> backupMessage.value = "Restored $count library title(s)" }
                .onFailure { backupMessage.value = "Restore failed: ${it.message ?: "invalid JSON"}" }
        }
    }

    fun clearBackupMessage() {
        backupMessage.value = null
    }

    // Glossary & AI Workspace
    fun addGlossary(source: String, target: String, note: String, seriesTitle: String) {
        viewModelScope.launch { repository.addGlossaryEntry(source, target, note, seriesTitle) }
    }

    fun deleteGlossary(id: Long) {
        viewModelScope.launch { repository.deleteGlossaryEntry(id) }
    }

    fun saveAiWorkspace(config: AiWorkspaceConfig, newApiKey: String?) {
        viewModelScope.launch {
            repository.saveAiWorkspace(config, newApiKey)
            aiStatus.value = "Workspace configuration saved locally"
        }
    }

    fun testAiConnection() {
        viewModelScope.launch {
            aiBusy.value = true
            aiStatus.value = null
            when (val res = repository.testAiConnection()) {
                is AiCallResult.Success -> aiStatus.value = "Connected (${res.latencyMs} ms): ${res.text}"
                is AiCallResult.Error -> aiStatus.value = "Connection failed: ${res.message}"
            }
            aiBusy.value = false
        }
    }

    fun translateSample(text: String, seriesTitle: String?) {
        if (text.isBlank()) return
        viewModelScope.launch {
            aiBusy.value = true
            when (val res = repository.translatePassage(text, seriesTitle)) {
                is AiCallResult.Success -> {
                    aiOutput.value = res.text
                    aiStatus.value = "Translated in ${res.latencyMs} ms"
                }
                is AiCallResult.Error -> {
                    aiStatus.value = res.message
                }
            }
            aiBusy.value = false
        }
    }

    private data class AuxState(
        val stats: StatsSnapshot,
        val aiStatus: String?,
        val aiOutput: String?,
        val aiBusy: Boolean,
        val backupMsg: String?,
    )
}
