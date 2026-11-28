package com.akari.reader.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.akari.reader.core.model.NovelFontFamily
import com.akari.reader.core.model.NovelSurfaceTheme
import com.akari.reader.core.model.ReaderMode
import com.akari.reader.core.model.ReaderPreferences
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.core.model.TranslationStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.akariDataStore: DataStore<Preferences> by preferencesDataStore(name = "akari_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_ARGB = longPreferencesKey("accent_argb")
        val SECONDARY_ARGB = longPreferencesKey("secondary_argb")
        val CARD_CORNER_DP = intPreferencesKey("card_corner_dp")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val FLOATING_AI_ORB = booleanPreferencesKey("floating_ai_orb")
        val MANGA_READER_MODE = stringPreferencesKey("manga_reader_mode")
        val NOVEL_FONT_SIZE = floatPreferencesKey("novel_font_size")
        val NOVEL_LINE_HEIGHT = floatPreferencesKey("novel_line_height")
        val NOVEL_MARGIN_DP = intPreferencesKey("novel_margin_dp")
        val NOVEL_FONT_FAMILY = stringPreferencesKey("novel_font_family")
        val NOVEL_JUSTIFY = booleanPreferencesKey("novel_justify")
        val NOVEL_SURFACE = stringPreferencesKey("novel_surface")
        val AI_TARGET_LANG = stringPreferencesKey("ai_target_lang")
        val AI_STYLE = stringPreferencesKey("ai_style")
    }

    val themeCustomization: Flow<ThemeCustomization> = context.akariDataStore.data.map { prefs ->
        ThemeCustomization(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            accentColorArgb = prefs[Keys.ACCENT_ARGB] ?: 0xFFD94436L,
            secondaryColorArgb = prefs[Keys.SECONDARY_ARGB] ?: 0xFF3E63DDL,
            cardCornerDp = prefs[Keys.CARD_CORNER_DP] ?: 16
        )
    }

    val activeLanguageCode: Flow<String> = context.akariDataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE_CODE] ?: "en"
    }

    val floatingAiOrbEnabled: Flow<Boolean> = context.akariDataStore.data.map { prefs ->
        prefs[Keys.FLOATING_AI_ORB] ?: true
    }

    val readerPreferences: Flow<ReaderPreferences> = context.akariDataStore.data.map { prefs ->
        ReaderPreferences(
            mangaReaderMode = prefs[Keys.MANGA_READER_MODE]?.let { runCatching { ReaderMode.valueOf(it) }.getOrNull() }
                ?: ReaderMode.VERTICAL_WEBTOON,
            novelFontSizeSp = prefs[Keys.NOVEL_FONT_SIZE] ?: 18f,
            novelLineHeightMultiplier = prefs[Keys.NOVEL_LINE_HEIGHT] ?: 1.6f,
            novelHorizontalMarginDp = prefs[Keys.NOVEL_MARGIN_DP] ?: 20,
            novelFontFamily = prefs[Keys.NOVEL_FONT_FAMILY]?.let { runCatching { NovelFontFamily.valueOf(it) }.getOrNull() }
                ?: NovelFontFamily.SERIF,
            novelJustifyText = prefs[Keys.NOVEL_JUSTIFY] ?: false,
            novelSurfaceTheme = prefs[Keys.NOVEL_SURFACE]?.let { runCatching { NovelSurfaceTheme.valueOf(it) }.getOrNull() }
                ?: NovelSurfaceTheme.FOLLOW_APP
        )
    }

    val aiTargetLanguage: Flow<String> = context.akariDataStore.data.map { prefs ->
        prefs[Keys.AI_TARGET_LANG] ?: "bn"
    }

    val aiTranslationStyle: Flow<TranslationStyle> = context.akariDataStore.data.map { prefs ->
        prefs[Keys.AI_STYLE]?.let { runCatching { TranslationStyle.valueOf(it) }.getOrNull() }
            ?: TranslationStyle.NATURAL
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.akariDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setThemeColors(accentArgb: Long, secondaryArgb: Long) {
        context.akariDataStore.edit {
            it[Keys.ACCENT_ARGB] = accentArgb
            it[Keys.SECONDARY_ARGB] = secondaryArgb
        }
    }

    suspend fun setCardCornerDp(dp: Int) {
        context.akariDataStore.edit { it[Keys.CARD_CORNER_DP] = dp.coerceIn(4, 28) }
    }

    suspend fun setLanguageCode(code: String) {
        context.akariDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setFloatingAiOrbEnabled(enabled: Boolean) {
        context.akariDataStore.edit { it[Keys.FLOATING_AI_ORB] = enabled }
    }

    suspend fun setMangaReaderMode(mode: ReaderMode) {
        context.akariDataStore.edit { it[Keys.MANGA_READER_MODE] = mode.name }
    }

    suspend fun setNovelTypography(fontSizeSp: Float, lineHeight: Float) {
        context.akariDataStore.edit {
            it[Keys.NOVEL_FONT_SIZE] = fontSizeSp.coerceIn(13f, 28f)
            it[Keys.NOVEL_LINE_HEIGHT] = lineHeight.coerceIn(1.2f, 2.2f)
        }
    }

    suspend fun setNovelLayoutAndFont(marginDp: Int, fontFamily: NovelFontFamily, justify: Boolean) {
        context.akariDataStore.edit {
            it[Keys.NOVEL_MARGIN_DP] = marginDp.coerceIn(10, 44)
            it[Keys.NOVEL_FONT_FAMILY] = fontFamily.name
            it[Keys.NOVEL_JUSTIFY] = justify
        }
    }

    suspend fun setNovelSurfaceTheme(surface: NovelSurfaceTheme) {
        context.akariDataStore.edit { it[Keys.NOVEL_SURFACE] = surface.name }
    }

    suspend fun setAiTranslationSettings(targetLang: String, style: TranslationStyle) {
        context.akariDataStore.edit {
            it[Keys.AI_TARGET_LANG] = targetLang
            it[Keys.AI_STYLE] = style.name
        }
    }
}
