package com.akari.reader.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AkariRoute {
    @Serializable data object Library : AkariRoute

    @Serializable data object Updates : AkariRoute

    @Serializable data object History : AkariRoute

    @Serializable data object Browse : AkariRoute

    @Serializable data object More : AkariRoute

    @Serializable data class MediaDetail(val mediaId: String) : AkariRoute

    @Serializable data class MangaReader(val mediaId: String, val chapterId: String) : AkariRoute

    @Serializable data class NovelReader(val mediaId: String, val chapterId: String) : AkariRoute

    @Serializable data class AnimePlayer(val mediaId: String, val chapterId: String) : AkariRoute

    @Serializable data object Downloads : AkariRoute

    @Serializable data object Extensions : AkariRoute

    @Serializable data class ExtensionDetail(val extensionId: String) : AkariRoute

    @Serializable data object AiWorkspace : AkariRoute

    @Serializable data object ThemeStudio : AkariRoute

    @Serializable data object LanguageManager : AkariRoute

    @Serializable data object CoreSettings : AkariRoute

    @Serializable data object BackupRestore : AkariRoute

    @Serializable data object StorageManager : AkariRoute

    @Serializable data object GoogleDrive : AkariRoute

    @Serializable data object CloudLibraryWebView : AkariRoute
}
