package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class MangaDetailRoute(val mangaId: Long)

@Serializable
data class ReaderRoute(val mangaId: Long, val chapterId: Long)

@Serializable
data class NovelReaderRoute(val mangaId: Long, val chapterId: Long)

@Serializable
data class VideoPlayerRoute(val mangaId: Long, val episodeId: Long)

@Serializable
data object CategoriesRoute

@Serializable
data object DownloadQueueRoute

@Serializable
data object StatsRoute

@Serializable
data object UpcomingRoute

@Serializable
data object SettingsRoute

@Serializable
data class SettingsCategoryRoute(val categoryKey: String)

@Serializable
data object CloudBackupRoute

@Serializable
data object ExtensionManagerRoute

@Serializable
data object UniversalRepositoriesRoute

@Serializable
data object UniversalSettingsRoute

@Serializable
data object ExtensionStoresRoute

@Serializable
data object OnboardingRoute

@Serializable
data object AboutRoute
