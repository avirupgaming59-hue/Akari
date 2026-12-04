package com.akari.reader.data.model

import kotlinx.serialization.Serializable

enum class MangaStatus(val label: String) {
    UNKNOWN("Unknown"),
    ONGOING("Ongoing"),
    COMPLETED("Completed"),
    LICENSED("Licensed"),
    PUBLISHING_FINISHED("Publishing Finished"),
    CANCELLED("Cancelled"),
    ON_HIATUS("On Hiatus"),
}

enum class ContentFormat(val label: String) {
    MANGA("Manga"),
    WEBTOON("Webtoon"),
    COMIC("Comic"),
    NOVEL("Light Novel"),
}

enum class ReadingMode(val label: String) {
    DEFAULT("Default"),
    LEFT_TO_RIGHT("Left to Right"),
    RIGHT_TO_LEFT("Right to Left"),
    VERTICAL("Vertical Paged"),
    LONG_STRIP("Long Strip"),
    NOVEL_TEXT("Novel Text"),
}

enum class LibraryDisplayMode(val label: String) {
    COMPACT_GRID("Compact grid"),
    COMFORTABLE_GRID("Comfortable grid"),
    LIST("List"),
}

enum class LibrarySortMode(val label: String) {
    ALPHABETICAL("Alphabetically"),
    LAST_READ("Last read"),
    UNREAD_COUNT("Unread"),
    LATEST_CHAPTER("Latest chapter"),
    DATE_ADDED("Date added"),
}

enum class LibraryFilterTriState {
    OFF,
    INCLUDE,
    EXCLUDE,
}

data class LibraryFilterState(
    val unread: LibraryFilterTriState = LibraryFilterTriState.OFF,
    val downloaded: LibraryFilterTriState = LibraryFilterTriState.OFF,
    val completed: LibraryFilterTriState = LibraryFilterTriState.OFF,
    val started: LibraryFilterTriState = LibraryFilterTriState.OFF,
    val bookmarked: LibraryFilterTriState = LibraryFilterTriState.OFF,
) {
    val hasActiveFilters: Boolean
        get() = unread != LibraryFilterTriState.OFF ||
            downloaded != LibraryFilterTriState.OFF ||
            completed != LibraryFilterTriState.OFF ||
            started != LibraryFilterTriState.OFF ||
            bookmarked != LibraryFilterTriState.OFF
}

enum class ChapterFilterMode {
    ALL,
    UNREAD,
    READ,
    BOOKMARKED,
    DOWNLOADED,
}

enum class ChapterSortMode(val label: String) {
    CHAPTER_NUMBER("By chapter number"),
    UPLOAD_DATE("By upload date"),
    SOURCE_ORDER("By source"),
}

enum class AppThemeId(val displayName: String) {
    AKARI("Akari Lantern"),
    MIDNIGHT_DUSK("Midnight Dusk"),
    TOKYO_NIGHT("Tokyo Night"),
    NORD("Nord"),
    CATPPUCCIN("Catppuccin"),
    STRAWBERRY("Strawberry Daiquiri"),
    GREEN_APPLE("Green Apple"),
    TAKO("Tako"),
    YIN_YANG("Yin & Yang"),
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class ColorFilterBlendMode(val label: String) {
    DEFAULT("Default"),
    MULTIPLY("Multiply"),
    SCREEN("Screen"),
    OVERLAY("Overlay"),
    LIGHTEN("Lighten"),
    DARKEN("Darken"),
}

data class ReaderFilterConfig(
    val customBrightness: Int = 0, // -100..100
    val colorTintEnabled: Boolean = false,
    val colorTintArgb: Int = 0x33FFB74D,
    val blendMode: ColorFilterBlendMode = ColorFilterBlendMode.MULTIPLY,
    val grayscale: Boolean = false,
    val inverted: Boolean = false,
)

enum class TrackerService(val displayName: String, val maxScore: Int) {
    ANILIST("AniList", 10),
    MYANIMELIST("MyAnimeList", 10),
    KITSU("Kitsu", 10),
    MANGAUPDATES("MangaUpdates", 10),
    MANGABAKA("MangaBaka", 10),
}

enum class TrackReadingStatus(val label: String) {
    READING("Reading"),
    COMPLETED("Completed"),
    ON_HOLD("On Hold"),
    DROPPED("Dropped"),
    PLAN_TO_READ("Plan to Read"),
}

enum class DownloadStatus(val label: String) {
    QUEUED("Queued"),
    DOWNLOADING("Downloading"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    ERROR("Error"),
}

// --- Universal Extension Ecosystem (ported from Akari universal-ecosystem-integration) ---

@Serializable
enum class ExtensionEcosystem(val label: String, val stableId: String) {
    // Group A — Reference & Mihon-lineage Manga/Comic ecosystems
    MIHON("Mihon", "mihon"),
    LNREADER("LNReader", "lnreader"),
    TACHIYOMI_SY("TachiyomiSY", "tachiyomi_sy"),
    TACHIYOMI_J2K("TachiyomiJ2K", "tachiyomi_j2k"),
    YOKAI("Yokāi", "yokai"),
    KOMIKKU("Komikku", "komikku"),
    KOTATSU("Kotatsu", "kotatsu"),

    // Group B — Cross-platform & Multi-format Extension ecosystems
    MANGAYOMI("Mangayomi", "mangayomi"),
    AIDOKU("Aidoku", "aidoku"),
    PAPERBACK("Paperback", "paperback"),
    TACHIMANGA("Tachimanga", "tachimanga"),
    SUWAYOMI("Suwayomi", "suwayomi"),
    HAKUNEKO("HakuNeko", "hakuneko"),
    FMD2("FMD2", "fmd2"),

    // Group C — Light Novel & Publication ecosystems
    IREADER("IReader", "ireader"),
    SHOSETSU("Shosetsu", "shosetsu"),
    QUICKNOVEL("QuickNovel", "quicknovel"),
    RANOBE("Ranobe", "ranobe"),
    OPDS("OPDS", "opds"),
    CALIBRE("Calibre Server", "calibre"),

    // Group D — Self-hosted Comic & Archive Servers
    KOMGA("Komga", "komga"),
    KAVITA("Kavita", "kavita"),
    LANRARAGI("LANraragi", "lanraragi"),
    YACREADER("YACReaderLibrary", "yacreader"),

    // Group E — Anime, Video & Hybrid Streaming ecosystems
    ANIYOMI("Aniyomi", "aniyomi"),
    CLOUDSTREAM("CloudStream", "cloudstream"),
    MIRU("Miru", "miru"),
    DANTOTSU("Dantotsu", "dantotsu"),
    SEANIME("Seanime", "seanime"),
    STREMIO_ADDON("Stremio Addon", "stremio_addon"),

    // Group F — Media Servers, Catalog APIs & Open Web Feeds
    JELLYFIN("Jellyfin", "jellyfin"),
    MANGADEX_API("MangaDex API", "mangadex_api"),
    WEB_API("Web API / RSS & Atom", "web_api"),

    UNKNOWN("Unknown", "unknown");

    companion object {
        val registeredAll: List<ExtensionEcosystem>
            get() = entries.filter { it != UNKNOWN }

        fun fromStableId(id: String): ExtensionEcosystem? =
            registeredAll.firstOrNull { it.stableId.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true) }
    }
}

@Serializable
enum class ExtensionContentType(val label: String) {
    MANGA("Manga"),
    COMIC("Comic"),
    WEBTOON("Webtoon"),
    NOVEL("Novel"),
    LIGHT_NOVEL("Light Novel"),
    ANIME("Anime"),
}

@Serializable
enum class ExtensionCapability(val label: String) {
    CATALOGUE("Catalogue"),
    SEARCH("Search"),
    METADATA("Metadata"),
    CHAPTER_LIST("Chapter / Episode List"),
    PAGE_RESOLUTION("Page Resolution"),
    FILTERS("Filters"),
    DOWNLOAD("Download"),
    READER_HANDOFF("Reader Handoff"),
    NOVEL_CONTENT("Novel Content"),
    STREAM_RESOLUTION("Stream Resolution"),
    ANIME_PLAYBACK("Anime Playback"),
}

@Serializable
enum class CompatibilityLevel(val label: String) {
    NATIVE("Native"),
    BRIDGED("Bridged"),
    REMOTE("Remote"),
    UNSUPPORTED("Unsupported"),
}

@Serializable
enum class RepositoryTrust(val label: String) {
    UNVERIFIED("Unverified"),
    USER_TRUSTED("User Trusted"),
    SIGNATURE_VERIFIED("Signature Verified"),
    REVOKED("Revoked"),
}

@Serializable
data class UniversalExtensionManifest(
    val schemaVersion: Int = 1,
    val id: String,
    val name: String,
    val version: String,
    val ecosystem: ExtensionEcosystem,
    val contentTypes: Set<ExtensionContentType> = emptySet(),
    val capabilities: Set<ExtensionCapability> = emptySet(),
    val permissions: Set<String> = emptySet(),
    val language: String = "en",
    val compatibility: CompatibilityLevel = CompatibilityLevel.NATIVE,
    val installed: Boolean = false,
) {
    fun validate(): List<String> = buildList {
        if (schemaVersion != 1) add("Unsupported schema version: $schemaVersion")
        if (!ID_PATTERN.matches(id)) add("Invalid extension ID: $id")
        if (name.isBlank()) add("Extension name cannot be blank")
        if (!VERSION_PATTERN.matches(version)) add("Invalid semver version: $version")
    }

    companion object {
        private val ID_PATTERN = Regex("[a-zA-Z0-9][a-zA-Z0-9._-]{1,127}")
        private val VERSION_PATTERN = Regex("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(?:[-+][0-9A-Za-z.-]+)?")
    }
}

@Serializable
data class UniversalRepositoryManifest(
    val id: String,
    val name: String,
    val indexUrl: String,
    val ecosystems: Set<ExtensionEcosystem> = setOf(ExtensionEcosystem.MIHON),
    val contentTypes: Set<ExtensionContentType> = setOf(ExtensionContentType.MANGA),
    val signingKeyFingerprint: String? = null,
    val extensionCatalogueUrl: String? = null,
) {
    fun validate(): List<String> = buildList {
        if (id.isBlank()) add("Repository ID cannot be blank")
        if (name.isBlank()) add("Repository name cannot be blank")
        if (!indexUrl.startsWith("https://", ignoreCase = true)) {
            add("Repository URL must use HTTPS")
        }
        extensionCatalogueUrl?.let {
            if (!it.startsWith("https://", ignoreCase = true)) {
                add("Catalogue URL must use HTTPS")
            }
        }
    }
}

@Serializable
data class UniversalRepository(
    val manifest: UniversalRepositoryManifest,
    val trust: RepositoryTrust = RepositoryTrust.UNVERIFIED,
    val enabled: Boolean = false,
    val addedAtEpochMillis: Long = System.currentTimeMillis(),
    val lastSyncedEpochMillis: Long? = null,
    val extensions: List<UniversalExtensionManifest> = emptyList(),
) {
    val id: String get() = manifest.id
    fun isTrustedAndEnabled(): Boolean =
        enabled && (trust == RepositoryTrust.USER_TRUSTED || trust == RepositoryTrust.SIGNATURE_VERIFIED)
}

@Serializable
data class UniversalRepositoryIndexPayload(
    val repositories: List<UniversalRepositoryManifest> = emptyList(),
)

@Serializable
data class UniversalExtensionCataloguePayload(
    val extensions: List<UniversalExtensionManifest> = emptyList(),
)

// --- AKARI AI & Translation Workspace ---

@Serializable
data class AiWorkspaceConfig(
    val enabled: Boolean = false,
    val providerName: String = "OpenAI-Compatible Endpoint",
    val endpointUrl: String = "",
    val modelName: String = "gpt-4o-mini",
    val timeoutSeconds: Int = 30,
    val targetLanguage: String = "English",
    val translationStyle: String = "Natural Manga",
    val redactDiagnostics: Boolean = true,
)

data class SourceInfo(
    val id: Long,
    val name: String,
    val lang: String,
    val description: String,
    val contentFormat: ContentFormat,
    val isLocal: Boolean = false,
    val isPinned: Boolean = false,
    val titleCount: Int = 0,
    val ecosystemStableId: String? = null,
)
