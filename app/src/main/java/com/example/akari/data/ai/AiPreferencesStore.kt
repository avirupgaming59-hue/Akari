package com.example.akari.data.ai

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

class AiPreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("akari_ai_prefs_v1", Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val _generalSettings = MutableStateFlow(loadGeneralSettings())
    val generalSettings: StateFlow<GeneralAiSettings> = _generalSettings.asStateFlow()

    private val _memorySettings = MutableStateFlow(loadMemorySettings())
    val memorySettings: StateFlow<MemoryAiSettings> = _memorySettings.asStateFlow()

    private val _knowledgeSettings = MutableStateFlow(loadKnowledgeSettings())
    val knowledgeSettings: StateFlow<KnowledgeAiSettings> = _knowledgeSettings.asStateFlow()

    private val _specialistConfigs = MutableStateFlow(loadAllSpecialistConfigs())
    val specialistConfigs: StateFlow<Map<AiSpecialistId, SpecialistConfig>> = _specialistConfigs.asStateFlow()

    private val _activityLog = MutableStateFlow(loadActivityLog())
    val activityLog: StateFlow<List<AiActivityRecord>> = _activityLog.asStateFlow()

    private val _auditLog = MutableStateFlow(loadAuditLog())
    val auditLog: StateFlow<List<SecurityAuditEntry>> = _auditLog.asStateFlow()

    private val _translationGlossary = MutableStateFlow(loadGlossary())
    val translationGlossary: StateFlow<Map<String, String>> = _translationGlossary.asStateFlow()

    private val _automationRules = MutableStateFlow(loadAutomationRules())
    val automationRules: StateFlow<List<AutomationRule>> = _automationRules.asStateFlow()

    private val _learnedDocs = MutableStateFlow(loadLearnedDocs())
    val learnedDocs: StateFlow<List<KnowledgeDocument>> = _learnedDocs.asStateFlow()

    fun updateGeneralSettings(transform: (GeneralAiSettings) -> GeneralAiSettings) {
        val updated = transform(_generalSettings.value).normalized()
        prefs.edit().putString(KEY_GENERAL, json.encodeToString(updated)).commit()
        _generalSettings.value = updated
    }

    fun updateMemorySettings(transform: (MemoryAiSettings) -> MemoryAiSettings) {
        val updated = transform(_memorySettings.value).normalized()
        prefs.edit().putString(KEY_MEMORY, json.encodeToString(updated)).commit()
        _memorySettings.value = updated
    }

    fun updateKnowledgeSettings(transform: (KnowledgeAiSettings) -> KnowledgeAiSettings) {
        val updated = transform(_knowledgeSettings.value).normalized()
        prefs.edit().putString(KEY_KNOWLEDGE, json.encodeToString(updated)).commit()
        _knowledgeSettings.value = updated
    }

    fun getSpecialistConfig(id: AiSpecialistId): SpecialistConfig =
        _specialistConfigs.value[id] ?: SpecialistConfig(specialistId = id).normalized()

    fun updateSpecialistConfig(
        id: AiSpecialistId,
        transform: (SpecialistConfig) -> SpecialistConfig,
    ) {
        val currentMap = _specialistConfigs.value.toMutableMap()
        val existing = currentMap[id] ?: SpecialistConfig(specialistId = id)
        val updated = transform(existing).normalized()
        currentMap[id] = updated
        val serializedList = currentMap.values.sortedBy { it.specialistId.ordinal }
        prefs.edit().putString(KEY_SPECIALISTS, json.encodeToString(serializedList)).commit()
        _specialistConfigs.value = currentMap
    }

    fun resetAllToDefaults() {
        val defaults = defaultSpecialistMap()
        prefs.edit()
            .putString(KEY_GENERAL, json.encodeToString(GeneralAiSettings()))
            .putString(KEY_MEMORY, json.encodeToString(MemoryAiSettings()))
            .putString(KEY_KNOWLEDGE, json.encodeToString(KnowledgeAiSettings()))
            .putString(KEY_SPECIALISTS, json.encodeToString(defaults.values.toList()))
            .commit()
        _generalSettings.value = GeneralAiSettings()
        _memorySettings.value = MemoryAiSettings()
        _knowledgeSettings.value = KnowledgeAiSettings()
        _specialistConfigs.value = defaults
    }

    fun recordActivity(entry: AiActivityRecord) {
        val maxEntries = _generalSettings.value.maxActivityLogEntries
        val updated = (listOf(entry) + _activityLog.value).take(maxEntries)
        prefs.edit().putString(KEY_ACTIVITY, json.encodeToString(updated)).apply()
        _activityLog.value = updated
    }

    fun clearActivityLog() {
        prefs.edit().remove(KEY_ACTIVITY).commit()
        _activityLog.value = emptyList()
    }

    fun recordAudit(entry: SecurityAuditEntry) {
        val updated = (listOf(entry) + _auditLog.value).take(200)
        prefs.edit().putString(KEY_AUDIT, json.encodeToString(updated)).apply()
        _auditLog.value = updated
    }

    fun clearAuditLog() {
        prefs.edit().remove(KEY_AUDIT).commit()
        _auditLog.value = emptyList()
    }

    fun putGlossaryTerm(sourceTerm: String, targetTerm: String) {
        val cleanKey = sourceTerm.trim()
        val cleanVal = targetTerm.trim()
        if (cleanKey.isEmpty() || cleanVal.isEmpty()) return
        val updated = _translationGlossary.value.toMutableMap().apply { put(cleanKey, cleanVal) }
        prefs.edit().putString(KEY_GLOSSARY, json.encodeToString(updated)).commit()
        _translationGlossary.value = updated
    }

    fun saveAutomationRules(rules: List<AutomationRule>) {
        prefs.edit().putString(KEY_AUTOMATION_RULES, json.encodeToString(rules)).commit()
        _automationRules.value = rules
    }

    fun toggleAutomationRule(ruleId: String, enabled: Boolean) {
        val updated = _automationRules.value.map { rule ->
            if (rule.id == ruleId) rule.copy(enabled = enabled) else rule
        }
        saveAutomationRules(updated)
    }

    fun addOrUpdateLearnedDocument(doc: KnowledgeDocument) {
        val updated = (_learnedDocs.value.filterNot { it.id == doc.id } + doc).takeLast(120)
        prefs.edit().putString(KEY_LEARNED_DOCS, json.encodeToString(updated)).commit()
        _learnedDocs.value = updated
    }

    fun removeLearnedDocument(docId: String) {
        val updated = _learnedDocs.value.filterNot { it.id == docId }
        prefs.edit().putString(KEY_LEARNED_DOCS, json.encodeToString(updated)).commit()
        _learnedDocs.value = updated
    }

    private fun loadGeneralSettings(): GeneralAiSettings {
        val raw = prefs.getString(KEY_GENERAL, null) ?: return GeneralAiSettings()
        return runCatching { json.decodeFromString<GeneralAiSettings>(raw).normalized() }
            .getOrDefault(GeneralAiSettings())
    }

    private fun loadMemorySettings(): MemoryAiSettings {
        val raw = prefs.getString(KEY_MEMORY, null) ?: return MemoryAiSettings()
        return runCatching { json.decodeFromString<MemoryAiSettings>(raw).normalized() }
            .getOrDefault(MemoryAiSettings())
    }

    private fun loadKnowledgeSettings(): KnowledgeAiSettings {
        val raw = prefs.getString(KEY_KNOWLEDGE, null) ?: return KnowledgeAiSettings()
        return runCatching { json.decodeFromString<KnowledgeAiSettings>(raw).normalized() }
            .getOrDefault(KnowledgeAiSettings())
    }

    private fun loadAllSpecialistConfigs(): Map<AiSpecialistId, SpecialistConfig> {
        val defaults = defaultSpecialistMap().toMutableMap()
        val raw = prefs.getString(KEY_SPECIALISTS, null) ?: return defaults
        val stored = runCatching { json.decodeFromString<List<SpecialistConfig>>(raw) }
            .getOrDefault(emptyList())
        stored.forEach { cfg ->
            defaults[cfg.specialistId] = cfg.normalized()
        }
        return defaults
    }

    private fun defaultSpecialistMap(): Map<AiSpecialistId, SpecialistConfig> =
        AiSpecialistId.entries.associateWith { SpecialistConfig(specialistId = it).normalized() }

    private fun loadActivityLog(): List<AiActivityRecord> {
        val raw = prefs.getString(KEY_ACTIVITY, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<AiActivityRecord>>(raw) }
            .getOrDefault(emptyList())
    }

    private fun loadAuditLog(): List<SecurityAuditEntry> {
        val raw = prefs.getString(KEY_AUDIT, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<SecurityAuditEntry>>(raw) }
            .getOrDefault(emptyList())
    }

    private fun loadGlossary(): Map<String, String> {
        val raw = prefs.getString(KEY_GLOSSARY, null)
        if (raw != null) {
            return runCatching { json.decodeFromString<Map<String, String>>(raw) }
                .getOrDefault(defaultGlossary())
        }
        return defaultGlossary()
    }

    private fun defaultGlossary(): Map<String, String> = mapOf(
        "senpai" to "senior / senpai",
        "nakama" to "companion / ally",
        "isekai" to "other-world",
        "mangaka" to "manga creator",
        "tankobon" to "collected volume",
    )

    private fun loadAutomationRules(): List<AutomationRule> {
        val raw = prefs.getString(KEY_AUTOMATION_RULES, null)
        if (raw != null) {
            return runCatching { json.decodeFromString<List<AutomationRule>>(raw) }
                .getOrDefault(defaultAutomationRules())
        }
        return defaultAutomationRules()
    }

    private fun defaultAutomationRules(): List<AutomationRule> = listOf(
        AutomationRule(
            id = "rule-stalled-reminder",
            name = "Flag stalled reading series",
            triggerEvent = "On library inspection",
            actionDescription = "Surfaces favorite titles unread for >14 days in Reading Specialist digest",
            enabled = true,
            requiresApproval = false,
        ),
        AutomationRule(
            id = "rule-category-tag",
            name = "Auto-suggest sci-fi & completed tags",
            triggerEvent = "On new manga added",
            actionDescription = "Proposes category assignment based on genres and completion status",
            enabled = false,
            requiresApproval = true,
        ),
        AutomationRule(
            id = "rule-cache-trim",
            name = "Low-RAM cache trim at 80% pressure",
            triggerEvent = "On memory pressure warning",
            actionDescription = "Unloads idle specialists and trims LRU inference cache automatically",
            enabled = true,
            requiresApproval = false,
        ),
    )

    private fun loadLearnedDocs(): List<KnowledgeDocument> {
        val raw = prefs.getString(KEY_LEARNED_DOCS, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<KnowledgeDocument>>(raw) }
            .getOrDefault(emptyList())
    }

    companion object {
        private const val KEY_GENERAL = "general_settings"
        private const val KEY_MEMORY = "memory_settings"
        private const val KEY_KNOWLEDGE = "knowledge_settings"
        private const val KEY_SPECIALISTS = "specialist_configs"
        private const val KEY_ACTIVITY = "activity_log"
        private const val KEY_AUDIT = "audit_log"
        private const val KEY_GLOSSARY = "translation_glossary"
        private const val KEY_AUTOMATION_RULES = "automation_rules"
        private const val KEY_LEARNED_DOCS = "learned_docs"
    }
}
