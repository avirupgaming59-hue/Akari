package com.example.akari.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object OnboardingRoute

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
data class SourceBrowseRoute(
    val sourceId: String,
    val sourceName: String,
    val initialQuery: String = "",
    val latest: Boolean = false,
)

@Serializable
data class GlobalSearchRoute(val initialQuery: String = "")

@Serializable
data object DownloadQueueRoute

@Serializable
data object CategoriesRoute

@Serializable
data object StatisticsRoute

@Serializable
data class SettingsRoute(val initialSection: String = "")

@Serializable
data object AboutRoute

@Serializable
data class AiWorkspaceRoute(
    val initialSpecialistId: String = "core",
    val initialMangaId: Long = -1L,
    val initialPrompt: String = "",
)

@Serializable
data object AiSpecialistsRoute

@Serializable
data class AiSpecialistSettingsRoute(val specialistId: String = "core")

@Serializable
data object AiModelsPerformanceRoute

@Serializable
data object AiKnowledgeRoute

@Serializable
data object AiSecurityAuditRoute

@Serializable
data object AiDiagnosticsSelfTestRoute
