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
import kotlinx.coroutines.flow.first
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

    suspend fun exportSnapshot(): PreferencesBackupSnapshot {
        val prefs = context.akariDataStore.data.first()
        return PreferencesBackupSnapshot(
            themeMode = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name,
            accentColorArgb = prefs[Keys.ACCENT_ARGB] ?: 0xFFD94436L,
            secondaryColorArgb = prefs[Keys.SECONDARY_ARGB] ?: 0xFF3E63DDL,
            cardCornerDp = prefs[Keys.CARD_CORNER_DP] ?: 16,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            floatingAiOrb = prefs[Keys.FLOATING_AI_ORB] ?: true,
            mangaReaderMode = prefs[Keys.MANGA_READER_MODE] ?: ReaderMode.VERTICAL_WEBTOON.name,
            novelFontSizeSp = prefs[Keys.NOVEL_FONT_SIZE] ?: 18f,
            novelLineHeight = prefs[Keys.NOVEL_LINE_HEIGHT] ?: 1.6f,
            novelHorizontalMarginDp = prefs[Keys.NOVEL_MARGIN_DP] ?: 20,
            novelFontFamily = prefs[Keys.NOVEL_FONT_FAMILY] ?: NovelFontFamily.SERIF.name,
            novelJustifyText = prefs[Keys.NOVEL_JUSTIFY] ?: false,
            novelSurfaceTheme = prefs[Keys.NOVEL_SURFACE] ?: NovelSurfaceTheme.FOLLOW_APP.name,
            aiTargetLanguage = prefs[Keys.AI_TARGET_LANG] ?: "bn",
            aiTranslationStyle = prefs[Keys.AI_STYLE] ?: TranslationStyle.NATURAL.name
        )
    }

    suspend fun restoreSnapshot(snapshot: PreferencesBackupSnapshot) {
        context.akariDataStore.edit {
            it[Keys.THEME_MODE] = snapshot.themeMode
            it[Keys.ACCENT_ARGB] = snapshot.accentColorArgb
            it[Keys.SECONDARY_ARGB] = snapshot.secondaryColorArgb
            it[Keys.CARD_CORNER_DP] = snapshot.cardCornerDp.coerceIn(4, 28)
            it[Keys.LANGUAGE_CODE] = snapshot.languageCode
            it[Keys.FLOATING_AI_ORB] = snapshot.floatingAiOrb
            it[Keys.MANGA_READER_MODE] = snapshot.mangaReaderMode
            it[Keys.NOVEL_FONT_SIZE] = snapshot.novelFontSizeSp.coerceIn(13f, 28f)
            it[Keys.NOVEL_LINE_HEIGHT] = snapshot.novelLineHeight.coerceIn(1.2f, 2.2f)
            it[Keys.NOVEL_MARGIN_DP] = snapshot.novelHorizontalMarginDp.coerceIn(10, 44)
            it[Keys.NOVEL_FONT_FAMILY] = snapshot.novelFontFamily
            it[Keys.NOVEL_JUSTIFY] = snapshot.novelJustifyText
            it[Keys.NOVEL_SURFACE] = snapshot.novelSurfaceTheme
            it[Keys.AI_TARGET_LANG] = snapshot.aiTargetLanguage
            it[Keys.AI_STYLE] = snapshot.aiTranslationStyle
        }
    }
}

@kotlinx.serialization.Serializable
data class PreferencesBackupSnapshot(
    val themeMode: String = ThemeMode.SYSTEM.name,
    val accentColorArgb: Long = 0xFFD94436L,
    val secondaryColorArgb: Long = 0xFF3E63DDL,
    val cardCornerDp: Int = 16,
    val languageCode: String = "en",
    val floatingAiOrb: Boolean = true,
    val mangaReaderMode: String = ReaderMode.VERTICAL_WEBTOON.name,
    val novelFontSizeSp: Float = 18f,
    val novelLineHeight: Float = 1.6f,
    val novelHorizontalMarginDp: Int = 20,
    val novelFontFamily: String = NovelFontFamily.SERIF.name,
    val novelJustifyText: Boolean = false,
    val novelSurfaceTheme: String = NovelSurfaceTheme.FOLLOW_APP.name,
    val aiTargetLanguage: String = "bn",
    val aiTranslationStyle: String = TranslationStyle.NATURAL.name
)

