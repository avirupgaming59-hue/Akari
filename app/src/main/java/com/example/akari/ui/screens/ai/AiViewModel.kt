package com.example.akari.ui.screens.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.akari.data.ai.AiActivityRecord
import com.example.akari.data.ai.AiCoordinator
import com.example.akari.data.ai.AiPendingApproval
import com.example.akari.data.ai.AiRuntimeSnapshot
import com.example.akari.data.ai.AiSpecialistId
import com.example.akari.data.ai.AiTaskResult
import com.example.akari.data.ai.AutomationRule
import com.example.akari.data.ai.GeneralAiSettings
import com.example.akari.data.ai.KnowledgeAiSettings
import com.example.akari.data.ai.KnowledgeDocument
import com.example.akari.data.ai.KnowledgeIndexStats
import com.example.akari.data.ai.KnowledgeSearchHit
import com.example.akari.data.ai.KnowledgeSourceKind
import com.example.akari.data.ai.MemoryAiSettings
import com.example.akari.data.ai.SecurityAuditEntry
import com.example.akari.data.ai.SelfTestSuiteReport
import com.example.akari.data.ai.SpecialistConfig
import com.example.akari.data.ai.AiSelfTestRunner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiTaskUiState {
    data object Idle : AiTaskUiState
    data object Loading : AiTaskUiState
    data class Streaming(val specialist: AiSpecialistId, val partialText: String) : AiTaskUiState
    data class Success(val result: AiTaskResult) : AiTaskUiState
    data class NeedsApproval(val pending: AiPendingApproval) : AiTaskUiState
    data class Error(val message: String, val localFallbackText: String? = null) : AiTaskUiState
}

class AiViewModel(
    private val coordinator: AiCoordinator,
    private val selfTestRunner: AiSelfTestRunner,
) : ViewModel() {

    val generalSettings: StateFlow<GeneralAiSettings> = coordinator.store.generalSettings
    val memorySettings: StateFlow<MemoryAiSettings> = coordinator.store.memorySettings
    val knowledgeSettings: StateFlow<KnowledgeAiSettings> = coordinator.store.knowledgeSettings
    val specialistConfigs: StateFlow<Map<AiSpecialistId, SpecialistConfig>> = coordinator.store.specialistConfigs
    val runtimeSnapshot: StateFlow<AiRuntimeSnapshot> = coordinator.runtime.snapshot
    val knowledgeDocs: StateFlow<List<KnowledgeDocument>> = coordinator.knowledge.documents
    val knowledgeStats: StateFlow<KnowledgeIndexStats> = coordinator.knowledge.stats
    val activityLog: StateFlow<List<AiActivityRecord>> = coordinator.store.activityLog
    val auditLog: StateFlow<List<SecurityAuditEntry>> = coordinator.store.auditLog
    val glossary: StateFlow<Map<String, String>> = coordinator.store.translationGlossary
    val automationRules: StateFlow<List<AutomationRule>> = coordinator.store.automationRules

    private val _selectedSpecialist = MutableStateFlow(AiSpecialistId.CORE)
    val selectedSpecialist: StateFlow<AiSpecialistId> = _selectedSpecialist.asStateFlow()

    private val _autoRouteMode = MutableStateFlow(true)
    val autoRouteMode: StateFlow<Boolean> = _autoRouteMode.asStateFlow()

    private val _taskState = MutableStateFlow<AiTaskUiState>(AiTaskUiState.Idle)
    val taskState: StateFlow<AiTaskUiState> = _taskState.asStateFlow()

    private val _ragSearchHits = MutableStateFlow<List<KnowledgeSearchHit>>(emptyList())
    val ragSearchHits: StateFlow<List<KnowledgeSearchHit>> = _ragSearchHits.asStateFlow()

    private val _selfTestReport = MutableStateFlow<SelfTestSuiteReport?>(null)
    val selfTestReport: StateFlow<SelfTestSuiteReport?> = _selfTestReport.asStateFlow()

    private val _isRunningSelfTests = MutableStateFlow(false)
    val isRunningSelfTests: StateFlow<Boolean> = _isRunningSelfTests.asStateFlow()

    init {
        viewModelScope.launch {
            coordinator.knowledge.rebuildIndex()
            coordinator.runtime.refreshSnapshot()
        }
    }

    fun selectSpecialist(id: AiSpecialistId, autoRoute: Boolean = false) {
        _selectedSpecialist.value = id
        _autoRouteMode.value = autoRoute
    }

    fun setAutoRoute(enabled: Boolean) {
        _autoRouteMode.value = enabled
    }

    fun submitTask(
        prompt: String,
        targetMangaId: Long? = null,
        urlInput: String? = null,
        explicitApproval: Boolean = false,
        overrideSpecialist: AiSpecialistId? = null,
    ) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) {
            _taskState.value = AiTaskUiState.Error("Enter a question, URL, or task for AKARI AI.")
            return
        }
        val chosen = overrideSpecialist ?: if (_autoRouteMode.value) null else _selectedSpecialist.value

        viewModelScope.launch {
            _taskState.value = AiTaskUiState.Loading
            val result = coordinator.execute(
                prompt = trimmed,
                preferredSpecialist = chosen,
                explicitApprovalGranted = explicitApproval,
                targetMangaId = targetMangaId,
                urlInput = urlInput?.takeIf { it.isNotBlank() },
                onStreamUpdate = { partial ->
                    _taskState.value = AiTaskUiState.Streaming(
                        specialist = chosen ?: _selectedSpecialist.value,
                        partialText = partial,
                    )
                },
            )
            _selectedSpecialist.value = result.specialistId
            _taskState.value = when {
                result.pendingApproval != null -> AiTaskUiState.NeedsApproval(result.pendingApproval)
                result.errorMessage != null -> AiTaskUiState.Error(
                    message = result.errorMessage,
                    localFallbackText = result.responseText.takeIf { it.isNotBlank() },
                )
                else -> AiTaskUiState.Success(result)
            }
        }
    }

    fun confirmPendingApproval(pending: AiPendingApproval) {
        submitTask(
            prompt = pending.prompt,
            targetMangaId = pending.mangaId,
            urlInput = pending.urlInput,
            explicitApproval = true,
            overrideSpecialist = pending.specialistId,
        )
    }

    fun dismissPendingApproval() {
        _taskState.value = AiTaskUiState.Idle
    }

    fun saveInsightToKnowledge(title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        coordinator.store.addOrUpdateLearnedDocument(
            KnowledgeDocument(
                id = "learned-${UUID.randomUUID()}",
                title = title.trim().take(80),
                content = content.trim().take(1200),
                kind = KnowledgeSourceKind.USER_LEARNED,
                sourceUri = "akari://ai/learned",
                updatedAtEpochMs = System.currentTimeMillis(),
                verified = true,
                confidence = 0.95f,
                tags = listOf("user-saved", _selectedSpecialist.value.id),
            ),
        )
        rebuildRagIndex()
    }

    fun rebuildRagIndex() {
        viewModelScope.launch {
            coordinator.knowledge.rebuildIndex()
        }
    }

    fun searchRag(query: String) {
        viewModelScope.launch {
            _ragSearchHits.value = coordinator.knowledge.search(query)
        }
    }

    fun pruneLowConfidenceKnowledge() {
        viewModelScope.launch {
            coordinator.knowledge.pruneLowConfidenceAndDuplicates()
            coordinator.knowledge.rebuildIndex()
        }
    }

    fun addGlossaryTerm(term: String, translation: String) {
        coordinator.store.putGlossaryTerm(term, translation)
        rebuildRagIndex()
    }

    fun unloadSpecialist(id: AiSpecialistId) {
        coordinator.runtime.unloadSpecialist(id)
    }

    fun unloadAllIdle() {
        coordinator.runtime.unloadAllIdle(forceAll = true)
    }

    fun clearInferenceCache() {
        coordinator.runtime.clearAllCache()
    }

    fun refreshRuntimeStats() {
        coordinator.runtime.refreshSnapshot()
    }

    fun updateGeneralSettings(transform: (GeneralAiSettings) -> GeneralAiSettings) {
        coordinator.store.updateGeneralSettings(transform)
    }

    fun updateMemorySettings(transform: (MemoryAiSettings) -> MemoryAiSettings) {
        coordinator.store.updateMemorySettings(transform)
        coordinator.runtime.refreshSnapshot()
    }

    fun updateKnowledgeSettings(transform: (KnowledgeAiSettings) -> KnowledgeAiSettings) {
        coordinator.store.updateKnowledgeSettings(transform)
    }

    fun updateSpecialistConfig(
        id: AiSpecialistId,
        transform: (SpecialistConfig) -> SpecialistConfig,
    ) {
        coordinator.store.updateSpecialistConfig(id, transform)
    }

    fun resetAllAiSettings() {
        coordinator.store.resetAllToDefaults()
        coordinator.runtime.refreshSnapshot()
    }

    fun toggleAutomationRule(ruleId: String, enabled: Boolean) {
        coordinator.store.toggleAutomationRule(ruleId, enabled)
    }

    fun clearActivityHistory() = coordinator.store.clearActivityLog()
    fun clearAuditLog() = coordinator.store.clearAuditLog()

    fun runSelfTests() {
        if (_isRunningSelfTests.value) return
        viewModelScope.launch {
            _isRunningSelfTests.value = true
            _selfTestReport.value = selfTestRunner.runFullSuite()
            _isRunningSelfTests.value = false
        }
    }

    class Factory(
        private val coordinator: AiCoordinator,
        private val selfTestRunner: AiSelfTestRunner,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AiViewModel(coordinator, selfTestRunner) as T
    }
}
