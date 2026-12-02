package com.example.akari.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.akari.data.model.AkariUniversalSettings
import com.example.akari.data.model.AppTheme
import com.example.akari.data.model.ExtensionContentType
import com.example.akari.data.model.ExtensionEcosystem
import com.example.akari.data.model.LibraryDisplayMode
import com.example.akari.data.model.LibrarySortMode
import com.example.akari.data.model.ReadingMode
import com.example.akari.data.model.RepositoryTrust
import com.example.akari.data.model.ThemeMode
import com.example.akari.data.model.UniversalRepository
import com.example.akari.data.model.UniversalRepositoryManifest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("akari_prefs", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _appTheme = MutableStateFlow(AppTheme.fromId(prefs.getString("app_theme", AppTheme.TOKYO_NIGHT.id) ?: AppTheme.TOKYO_NIGHT.id))
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.fromId(prefs.getString("theme_mode", ThemeMode.SYSTEM.id) ?: ThemeMode.SYSTEM.id))
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _amoledDark = MutableStateFlow(prefs.getBoolean("amoled_dark", false))
    val amoledDark: StateFlow<Boolean> = _amoledDark.asStateFlow()

    private val _dynamicColor = MutableStateFlow(prefs.getBoolean("dynamic_color", false))
    val dynamicColor: StateFlow<Boolean> = _dynamicColor.asStateFlow()

    private val _downloadedOnly = MutableStateFlow(prefs.getBoolean("downloaded_only", false))
    val downloadedOnly: StateFlow<Boolean> = _downloadedOnly.asStateFlow()

    private val _incognitoMode = MutableStateFlow(prefs.getBoolean("incognito_mode", false))
    val incognitoMode: StateFlow<Boolean> = _incognitoMode.asStateFlow()

    private val _libraryDisplayMode = MutableStateFlow(
        LibraryDisplayMode.fromId(prefs.getString("library_display_mode", LibraryDisplayMode.COMFORTABLE_GRID.id) ?: LibraryDisplayMode.COMFORTABLE_GRID.id),
    )
    val libraryDisplayMode: StateFlow<LibraryDisplayMode> = _libraryDisplayMode.asStateFlow()

    private val _librarySortMode = MutableStateFlow(
        LibrarySortMode.fromId(prefs.getString("library_sort_mode", LibrarySortMode.ALPHABETICAL.id) ?: LibrarySortMode.ALPHABETICAL.id),
    )
    val librarySortMode: StateFlow<LibrarySortMode> = _librarySortMode.asStateFlow()

    private val _librarySortAscending = MutableStateFlow(prefs.getBoolean("library_sort_asc", true))
    val librarySortAscending: StateFlow<Boolean> = _librarySortAscending.asStateFlow()

    private val _gridColumnsPortrait = MutableStateFlow(prefs.getInt("grid_cols_portrait", 3))
    val gridColumnsPortrait: StateFlow<Int> = _gridColumnsPortrait.asStateFlow()

    private val _showCategoryTabs = MutableStateFlow(prefs.getBoolean("show_category_tabs", true))
    val showCategoryTabs: StateFlow<Boolean> = _showCategoryTabs.asStateFlow()

    private val _showUnreadBadges = MutableStateFlow(prefs.getBoolean("show_unread_badges", true))
    val showUnreadBadges: StateFlow<Boolean> = _showUnreadBadges.asStateFlow()

    private val _showDownloadedBadges = MutableStateFlow(prefs.getBoolean("show_downloaded_badges", true))
    val showDownloadedBadges: StateFlow<Boolean> = _showDownloadedBadges.asStateFlow()

    private val _defaultReadingMode = MutableStateFlow(ReadingMode.fromId(prefs.getInt("default_reading_mode", ReadingMode.RIGHT_TO_LEFT.id)))
    val defaultReadingMode: StateFlow<ReadingMode> = _defaultReadingMode.asStateFlow()

    private val _keepScreenOn = MutableStateFlow(prefs.getBoolean("keep_screen_on", true))
    val keepScreenOn: StateFlow<Boolean> = _keepScreenOn.asStateFlow()

    private val _showPageNumber = MutableStateFlow(prefs.getBoolean("show_page_number", true))
    val showPageNumber: StateFlow<Boolean> = _showPageNumber.asStateFlow()

    private val _autoDownloadChapters = MutableStateFlow(prefs.getBoolean("auto_download_chapters", false))
    val autoDownloadChapters: StateFlow<Boolean> = _autoDownloadChapters.asStateFlow()

    private val _wifiOnlyDownloads = MutableStateFlow(prefs.getBoolean("wifi_only_downloads", true))
    val wifiOnlyDownloads: StateFlow<Boolean> = _wifiOnlyDownloads.asStateFlow()

    private val _hideContentInRecents = MutableStateFlow(prefs.getBoolean("hide_content_in_recents", false))
    val hideContentInRecents: StateFlow<Boolean> = _hideContentInRecents.asStateFlow()

    private val _onboardingCompleted = MutableStateFlow(prefs.getBoolean("onboarding_completed", false))
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    private val _pinnedSources = MutableStateFlow(
        prefs.getStringSet("pinned_sources", setOf("mangadex", "local")) ?: setOf("mangadex", "local"),
    )
    val pinnedSources: StateFlow<Set<String>> = _pinnedSources.asStateFlow()

    private val _disabledSources = MutableStateFlow(
        prefs.getStringSet("disabled_sources", emptySet()) ?: emptySet(),
    )
    val disabledSources: StateFlow<Set<String>> = _disabledSources.asStateFlow()

    private val _universalSettings = MutableStateFlow(loadUniversalSettings())
    val universalSettings: StateFlow<AkariUniversalSettings> = _universalSettings.asStateFlow()

    private val _universalRepositories = MutableStateFlow(loadUniversalRepositories())
    val universalRepositories: StateFlow<List<UniversalRepository>> = _universalRepositories.asStateFlow()

    fun setAppTheme(value: AppTheme) {
        prefs.edit().putString("app_theme", value.id).apply()
        _appTheme.value = value
    }

    fun setThemeMode(value: ThemeMode) {
        prefs.edit().putString("theme_mode", value.id).apply()
        _themeMode.value = value
    }

    fun setAmoledDark(value: Boolean) {
        prefs.edit().putBoolean("amoled_dark", value).apply()
        _amoledDark.value = value
    }

    fun setDynamicColor(value: Boolean) {
        prefs.edit().putBoolean("dynamic_color", value).apply()
        _dynamicColor.value = value
    }

    fun setDownloadedOnly(value: Boolean) {
        prefs.edit().putBoolean("downloaded_only", value).apply()
        _downloadedOnly.value = value
    }

    fun setIncognitoMode(value: Boolean) {
        prefs.edit().putBoolean("incognito_mode", value).apply()
        _incognitoMode.value = value
    }

    fun setLibraryDisplayMode(value: LibraryDisplayMode) {
        prefs.edit().putString("library_display_mode", value.id).apply()
        _libraryDisplayMode.value = value
    }

    fun setLibrarySortMode(value: LibrarySortMode) {
        prefs.edit().putString("library_sort_mode", value.id).apply()
        _librarySortMode.value = value
    }

    fun setLibrarySortAscending(value: Boolean) {
        prefs.edit().putBoolean("library_sort_asc", value).apply()
        _librarySortAscending.value = value
    }

    fun setGridColumnsPortrait(value: Int) {
        val clamped = value.coerceIn(2, 5)
        prefs.edit().putInt("grid_cols_portrait", clamped).apply()
        _gridColumnsPortrait.value = clamped
    }

    fun setShowCategoryTabs(value: Boolean) {
        prefs.edit().putBoolean("show_category_tabs", value).apply()
        _showCategoryTabs.value = value
    }

    fun setShowUnreadBadges(value: Boolean) {
        prefs.edit().putBoolean("show_unread_badges", value).apply()
        _showUnreadBadges.value = value
    }

    fun setShowDownloadedBadges(value: Boolean) {
        prefs.edit().putBoolean("show_downloaded_badges", value).apply()
        _showDownloadedBadges.value = value
    }

    fun setDefaultReadingMode(value: ReadingMode) {
        prefs.edit().putInt("default_reading_mode", value.id).apply()
        _defaultReadingMode.value = value
    }

    fun setKeepScreenOn(value: Boolean) {
        prefs.edit().putBoolean("keep_screen_on", value).apply()
        _keepScreenOn.value = value
    }

    fun setShowPageNumber(value: Boolean) {
        prefs.edit().putBoolean("show_page_number", value).apply()
        _showPageNumber.value = value
    }

    fun setAutoDownloadChapters(value: Boolean) {
        prefs.edit().putBoolean("auto_download_chapters", value).apply()
        _autoDownloadChapters.value = value
    }

    fun setWifiOnlyDownloads(value: Boolean) {
        prefs.edit().putBoolean("wifi_only_downloads", value).apply()
        _wifiOnlyDownloads.value = value
    }

    fun setHideContentInRecents(value: Boolean) {
        prefs.edit().putBoolean("hide_content_in_recents", value).apply()
        _hideContentInRecents.value = value
    }

    fun setOnboardingCompleted(value: Boolean) {
        prefs.edit().putBoolean("onboarding_completed", value).apply()
        _onboardingCompleted.value = value
    }

    fun toggleSourcePinned(sourceId: String) {
        val updated = _pinnedSources.value.toMutableSet().apply {
            if (!add(sourceId)) remove(sourceId)
        }
        prefs.edit().putStringSet("pinned_sources", updated).apply()
        _pinnedSources.value = updated
    }

    fun toggleSourceEnabled(sourceId: String) {
        val updated = _disabledSources.value.toMutableSet().apply {
            if (!add(sourceId)) remove(sourceId)
        }
        prefs.edit().putStringSet("disabled_sources", updated).apply()
        _disabledSources.value = updated
    }

    fun updateUniversalSettings(transform: (AkariUniversalSettings) -> AkariUniversalSettings) {
        val updated = transform(_universalSettings.value).normalized()
        prefs.edit().putString("universal_settings_v1", json.encodeToString(updated)).apply()
        _universalSettings.value = updated
    }

    fun saveUniversalRepositories(repos: List<UniversalRepository>) {
        prefs.edit().putString("universal_repos_v1", json.encodeToString(repos)).apply()
        _universalRepositories.value = repos
    }

    private fun loadUniversalSettings(): AkariUniversalSettings {
        val raw = prefs.getString("universal_settings_v1", null) ?: return AkariUniversalSettings()
        return runCatching {
            json.decodeFromString<AkariUniversalSettings>(raw).normalized()
        }.getOrDefault(AkariUniversalSettings())
    }

    private fun loadUniversalRepositories(): List<UniversalRepository> {
        val raw = prefs.getString("universal_repos_v1", null)
        if (raw != null) {
            return runCatching {
                json.decodeFromString<List<UniversalRepository>>(raw)
            }.getOrDefault(defaultRepositories())
        }
        return defaultRepositories()
    }

    private fun defaultRepositories(): List<UniversalRepository> = listOf(
        UniversalRepository(
            manifest = UniversalRepositoryManifest(
                id = "akari-community-index",
                name = "AKARI Verified Metadata Index",
                indexUrl = "https://raw.githubusercontent.com/avirupgaming59-hue/Akari/main/index.json",
                ecosystems = setOf(ExtensionEcosystem.MIHON, ExtensionEcosystem.WEB_API),
                contentTypes = setOf(ExtensionContentType.MANGA, ExtensionContentType.COMIC, ExtensionContentType.NOVEL),
                signingKeyFingerprint = "sha256:akari-metadata-only",
            ),
            trust = RepositoryTrust.UNVERIFIED,
            enabled = false,
        ),
    )
}
