package com.akari.reader.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object LibraryRoute

@Serializable
data object UpdatesRoute

@Serializable
data object HistoryRoute

@Serializable
data object BrowseRoute

@Serializable
data object MoreRoute

@Serializable
data class MangaDetailRoute(val mangaId: Long)

@Serializable
data class ReaderRoute(val mangaId: Long, val chapterId: Long)

@Serializable
data class BrowseSourceRoute(val sourceId: Long, val sourceName: String)

@Serializable
data class GlobalSearchRoute(val initialQuery: String = "")

@Serializable
data object CategoriesRoute

@Serializable
data object DownloadsRoute

@Serializable
data object StatsRoute

@Serializable
data object DataStorageRoute

@Serializable
data object SettingsRoute

@Serializable
data class SettingsDetailRoute(val category: String)

@Serializable
data object UniversalExtensionsRoute

@Serializable
data class EcosystemBrowserRoute(val ecosystemId: String)

@Serializable
data class AnimePlayerRoute(
    val ecosystemId: String,
    val title: String,
    val episodeTitle: String,
    val streamUrl: String,
    val mimeType: String = "application/x-mpegURL",
    val subtitleUrl: String? = null,
)

@Serializable
data object AkariAiWorkspaceRoute

@Serializable
data object AboutRoute
