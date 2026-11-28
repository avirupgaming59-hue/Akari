package com.akari.reader.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class MediaType {
    MANGA,
    NOVEL,
    ANIME
}

@Serializable
enum class ReaderMode {
    VERTICAL_WEBTOON,
    LEFT_TO_RIGHT,
    RIGHT_TO_LEFT
}

@Serializable
enum class NovelSurfaceTheme {
    FOLLOW_APP,
    PAPER_LIGHT,
    WARM_SEPIA,
    DARK_INK,
    AMOLED_BLACK
}

@Serializable
enum class NovelFontFamily {
    SERIF,
    SANS,
    BENGALI,
    MONO
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

@Serializable
enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    COMPLETED,
    FAILED
}

data class ThemeCustomization(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColorArgb: Long = 0xFFD94436L,
    val secondaryColorArgb: Long = 0xFF3E63DDL,
    val cardCornerDp: Int = 16
)

data class ReaderPreferences(
    val mangaReaderMode: ReaderMode = ReaderMode.VERTICAL_WEBTOON,
    val novelFontSizeSp: Float = 18f,
    val novelLineHeightMultiplier: Float = 1.6f,
    val novelHorizontalMarginDp: Int = 20,
    val novelFontFamily: NovelFontFamily = NovelFontFamily.SERIF,
    val novelJustifyText: Boolean = false,
    val novelSurfaceTheme: NovelSurfaceTheme = NovelSurfaceTheme.FOLLOW_APP
)
