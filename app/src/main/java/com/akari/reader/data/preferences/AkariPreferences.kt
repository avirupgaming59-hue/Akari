package com.akari.reader.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.akari.reader.data.model.AiWorkspaceConfig
import com.akari.reader.data.model.AppThemeId
import com.akari.reader.data.model.LibraryDisplayMode
import com.akari.reader.data.model.LibrarySortMode
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.ThemeMode
import com.akari.reader.data.model.UniversalRepository
import com.akari.reader.ecosystem.EcosystemRuntimeConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "akari_preferences")

data class AkariSettingsSnapshot(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val appTheme: AppThemeId = AppThemeId.AKARI,
    val amoledDark: Boolean = false,
    val libraryDisplayMode: LibraryDisplayMode = LibraryDisplayMode.COMFORTABLE_GRID,
    val librarySortMode: LibrarySortMode = LibrarySortMode.LAST_READ,
    val librarySortAscending: Boolean = false,
    val gridColumns: Int = 3,
    val showUnreadBadge: Boolean = true,
    val showDownloadedBadge: Boolean = true,
    val showContinueReadingButton: Boolean = true,
    val showCategoryTabs: Boolean = true,
    val defaultReadingMode: ReadingMode = ReadingMode.RIGHT_TO_LEFT,
    val keepScreenOn: Boolean = true,
    val showPageNumber: Boolean = true,
    val downloadedOnly: Boolean = false,
    val incognitoMode: Boolean = false,
    val appLockEnabled: Boolean = false,
    val novelFontSizeSp: Float = 18f,
    val novelLineHeightMultiplier: Float = 1.55f,
    val pinnedSourceIds: Set<Long> = setOf(0L, 1001L),
    val aiConfig: AiWorkspaceConfig = AiWorkspaceConfig(),
    val aiApiKeyConfigured: Boolean = false,
    val universalRepositories: List<UniversalRepository> = emptyList(),
    val ecosystemConfigs: Map<String, EcosystemRuntimeConfig> = emptyMap(),
)

class AkariPreferences(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_THEME = stringPreferencesKey("app_theme")
        val AMOLED_DARK = booleanPreferencesKey("amoled_dark")
        val LIBRARY_DISPLAY_MODE = stringPreferencesKey("library_display_mode")
        val LIBRARY_SORT_MODE = stringPreferencesKey("library_sort_mode")
        val LIBRARY_SORT_ASC = booleanPreferencesKey("library_sort_asc")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val SHOW_UNREAD_BADGE = booleanPreferencesKey("show_unread_badge")
        val SHOW_DOWNLOADED_BADGE = booleanPreferencesKey("show_downloaded_badge")
        val SHOW_CONTINUE_READING = booleanPreferencesKey("show_continue_reading")
        val SHOW_CATEGORY_TABS = booleanPreferencesKey("show_category_tabs")
        val DEFAULT_READING_MODE = stringPreferencesKey("default_reading_mode")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val SHOW_PAGE_NUMBER = booleanPreferencesKey("show_page_number")
        val DOWNLOADED_ONLY = booleanPreferencesKey("downloaded_only")
        val INCOGNITO_MODE = booleanPreferencesKey("incognito_mode")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val NOVEL_FONT_SIZE = floatPreferencesKey("novel_font_size")
        val NOVEL_LINE_HEIGHT = floatPreferencesKey("novel_line_height")
        val PINNED_SOURCES = stringPreferencesKey("pinned_sources")
        val AI_CONFIG_JSON = stringPreferencesKey("ai_config_json")
        val AI_API_KEY = stringPreferencesKey("ai_api_key")
        val UNIVERSAL_REPOS_JSON = stringPreferencesKey("universal_repos_json")
        val ECOSYSTEM_CONFIGS_JSON = stringPreferencesKey("ecosystem_configs_json")
    }

    val settingsFlow: Flow<AkariSettingsSnapshot> = context.dataStore.data.map { prefs ->
        val aiConfig = prefs[Keys.AI_CONFIG_JSON]?.let {
            runCatching { json.decodeFromString<AiWorkspaceConfig>(it) }.getOrNull()
        } ?: AiWorkspaceConfig()

        val repos = prefs[Keys.UNIVERSAL_REPOS_JSON]?.let {
            runCatching { json.decodeFromString<List<UniversalRepository>>(it) }.getOrNull()
        } ?: emptyList()

        val ecoConfigs = prefs[Keys.ECOSYSTEM_CONFIGS_JSON]?.let {
            runCatching { json.decodeFromString<Map<String, EcosystemRuntimeConfig>>(it) }.getOrNull()
        } ?: emptyMap()

        val pinnedSources = prefs[Keys.PINNED_SOURCES]?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: setOf(0L, 1001L)

        AkariSettingsSnapshot(
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
            appTheme = enumOrDefault(prefs[Keys.APP_THEME], AppThemeId.AKARI),
            amoledDark = prefs[Keys.AMOLED_DARK] ?: false,
            libraryDisplayMode = enumOrDefault(prefs[Keys.LIBRARY_DISPLAY_MODE], LibraryDisplayMode.COMFORTABLE_GRID),
            librarySortMode = enumOrDefault(prefs[Keys.LIBRARY_SORT_MODE], LibrarySortMode.LAST_READ),
            librarySortAscending = prefs[Keys.LIBRARY_SORT_ASC] ?: false,
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 3).coerceIn(2, 5),
            showUnreadBadge = prefs[Keys.SHOW_UNREAD_BADGE] ?: true,
            showDownloadedBadge = prefs[Keys.SHOW_DOWNLOADED_BADGE] ?: true,
            showContinueReadingButton = prefs[Keys.SHOW_CONTINUE_READING] ?: true,
            showCategoryTabs = prefs[Keys.SHOW_CATEGORY_TABS] ?: true,
            defaultReadingMode = enumOrDefault(prefs[Keys.DEFAULT_READING_MODE], ReadingMode.RIGHT_TO_LEFT),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            showPageNumber = prefs[Keys.SHOW_PAGE_NUMBER] ?: true,
            downloadedOnly = prefs[Keys.DOWNLOADED_ONLY] ?: false,
            incognitoMode = prefs[Keys.INCOGNITO_MODE] ?: false,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            novelFontSizeSp = prefs[Keys.NOVEL_FONT_SIZE] ?: 18f,
            novelLineHeightMultiplier = prefs[Keys.NOVEL_LINE_HEIGHT] ?: 1.55f,
            pinnedSourceIds = pinnedSources,
            aiConfig = aiConfig,
            aiApiKeyConfigured = !prefs[Keys.AI_API_KEY].isNullOrBlank(),
            universalRepositories = repos,
            ecosystemConfigs = ecoConfigs,
        )
    }

    val aiApiKeyFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.AI_API_KEY].orEmpty()
    }

    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setAppTheme(theme: AppThemeId) = context.dataStore.edit { it[Keys.APP_THEME] = theme.name }
    suspend fun setAmoledDark(enabled: Boolean) = context.dataStore.edit { it[Keys.AMOLED_DARK] = enabled }
    suspend fun setLibraryDisplayMode(mode: LibraryDisplayMode) = context.dataStore.edit { it[Keys.LIBRARY_DISPLAY_MODE] = mode.name }
    suspend fun setLibrarySort(mode: LibrarySortMode, ascending: Boolean) = context.dataStore.edit {
        it[Keys.LIBRARY_SORT_MODE] = mode.name
        it[Keys.LIBRARY_SORT_ASC] = ascending
    }
    suspend fun setGridColumns(columns: Int) = context.dataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(2, 5) }
    suspend fun setShowUnreadBadge(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_UNREAD_BADGE] = show }
    suspend fun setShowDownloadedBadge(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_DOWNLOADED_BADGE] = show }
    suspend fun setShowContinueReading(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_CONTINUE_READING] = show }
    suspend fun setShowCategoryTabs(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_CATEGORY_TABS] = show }
    suspend fun setDefaultReadingMode(mode: ReadingMode) = context.dataStore.edit { it[Keys.DEFAULT_READING_MODE] = mode.name }
    suspend fun setKeepScreenOn(keep: Boolean) = context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = keep }
    suspend fun setShowPageNumber(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_PAGE_NUMBER] = show }
    suspend fun setDownloadedOnly(enabled: Boolean) = context.dataStore.edit { it[Keys.DOWNLOADED_ONLY] = enabled }
    suspend fun setIncognitoMode(enabled: Boolean) = context.dataStore.edit { it[Keys.INCOGNITO_MODE] = enabled }
    suspend fun setAppLockEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled }
    suspend fun setNovelTypography(fontSizeSp: Float, lineHeight: Float) = context.dataStore.edit {
        it[Keys.NOVEL_FONT_SIZE] = fontSizeSp.coerceIn(14f, 28f)
        it[Keys.NOVEL_LINE_HEIGHT] = lineHeight.coerceIn(1.2f, 2.2f)
    }

    suspend fun togglePinnedSource(sourceId: Long) = context.dataStore.edit { prefs ->
        val current = prefs[Keys.PINNED_SOURCES]?.split(",")?.mapNotNull { it.toLongOrNull() }?.toMutableSet()
            ?: mutableSetOf(0L, 1001L)
        if (!current.add(sourceId)) current.remove(sourceId)
        prefs[Keys.PINNED_SOURCES] = current.joinToString(",")
    }

    suspend fun saveAiConfig(config: AiWorkspaceConfig) = context.dataStore.edit { prefs ->
        prefs[Keys.AI_CONFIG_JSON] = json.encodeToString(config)
    }

    suspend fun saveAiApiKey(apiKey: String) = context.dataStore.edit { prefs ->
        val trimmed = apiKey.trim()
        if (trimmed.isEmpty()) {
            prefs.remove(Keys.AI_API_KEY)
        } else {
            prefs[Keys.AI_API_KEY] = trimmed
        }
    }

    suspend fun saveUniversalRepositories(repos: List<UniversalRepository>) = context.dataStore.edit { prefs ->
        prefs[Keys.UNIVERSAL_REPOS_JSON] = json.encodeToString(repos)
    }

    suspend fun saveEcosystemConfig(stableId: String, config: EcosystemRuntimeConfig) = context.dataStore.edit { prefs ->
        val current = prefs[Keys.ECOSYSTEM_CONFIGS_JSON]?.let {
            runCatching { json.decodeFromString<Map<String, EcosystemRuntimeConfig>>(it) }.getOrNull()
        }.orEmpty().toMutableMap()
        current[stableId] = config
        prefs[Keys.ECOSYSTEM_CONFIGS_JSON] = json.encodeToString(current)
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
