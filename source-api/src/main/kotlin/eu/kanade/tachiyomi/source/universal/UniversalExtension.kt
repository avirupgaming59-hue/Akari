package eu.kanade.tachiyomi.source.universal

import kotlinx.serialization.Serializable

/** Extension ecosystems Akari can catalogue and progressively bridge through reviewed adapters. */
@Serializable
enum class ExtensionEcosystem {
    MIHON,
    TACHIYOMI,
    ANIYOMI,
    FUSHI,
    SCANCORE,
    TSUKI,
    MANGAYOMI,
    CLOUDSTREAM,
    AIDOKU,
    PAPERBACK,
    SORA,
    SUWATTE,
    ECHO,
    HAYASE,
    IREADER,
    KOTATSU,
    KOTOTORO,
    LEGADO,
    LNREADER,
    SHOSETSU,
    TSUNDOKU,
    FUTON,
    USAGI,
    ANYMEX,
    DANTOTSU,
    GRIMOIRE,
    MIRUTIME,
    SEANIME,
    JAVASCRIPT,
    TYPESCRIPT,
    WASM,
    WEB_API,
    BROWSER_WEB_EXTENSION,
    ANDROID_PACKAGE,
    IOS_PACKAGE,
    DESKTOP_PACKAGE,
    REMOTE_PROTOCOL,
    UNKNOWN,
}

@Serializable
enum class HostPlatform {
    ANDROID,
    IOS,
    IPADOS,
    WINDOWS,
    MACOS,
    LINUX,
    WEB,
    CHROME,
    CHROMIUM,
    FIREFOX,
    SAFARI,
    UNKNOWN,
}

@Serializable
enum class ExtensionContentType {
    MANGA,
    COMIC,
    WEBTOON,
    ANIME,
    VIDEO,
    NOVEL,
    LIGHT_NOVEL,
    TEXT,
}

@Serializable
enum class ExtensionPackageFormat {
    APK,
    EAPK,
    DART,
    KOTLIN,
    JAVASCRIPT,
    TYPESCRIPT,
    LUA,
    WASM,
    SWIFT,
    RULES,
    WEB_API,
    APP_NATIVE,
    REMOTE_PROTOCOL,
    UNKNOWN,
}

@Serializable
enum class ExtensionCapability {
    CATALOGUE,
    MANGA_CATALOGUE,
    COMIC_CATALOGUE,
    SEARCH,
    METADATA,
    CHAPTER_LIST,
    PAGE_RESOLUTION,
    AUTHENTICATION,
    FILTERS,
    DOWNLOAD,
    READER_HANDOFF,
    VIDEO_CATALOGUE,
    VIDEO_PLAYBACK_HANDOFF,
    NOVEL_CATALOGUE,
    NOVEL_CONTENT,
    ANIME_CATALOGUE,
    VIDEO_STREAM_RESOLUTION,
    SUBTITLE_TRACKS,
}

@Serializable
enum class CompatibilityLevel { NATIVE, BRIDGED, REMOTE, UNSUPPORTED }

@Serializable
data class ExtensionPlatformRequirement(
    val platform: HostPlatform,
    val level: CompatibilityLevel,
    val runtimeId: String? = null,
)

@Serializable
data class UniversalExtensionManifest(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val id: String,
    val name: String,
    val version: String,
    val ecosystem: ExtensionEcosystem,
    val contentTypes: Set<ExtensionContentType> = emptySet(),
    val packageFormat: ExtensionPackageFormat = ExtensionPackageFormat.UNKNOWN,
    val capabilities: Set<ExtensionCapability> = emptySet(),
    val platformRequirements: List<ExtensionPlatformRequirement> = emptyList(),
    val entrypoint: String? = null,
    val permissions: Set<String> = emptySet(),
    val repositoryId: String? = null,
) {
    fun validate(): List<ManifestIssue> = buildList {
        if (schemaVersion != CURRENT_SCHEMA_VERSION) {
            add(ManifestIssue("schemaVersion", "Unsupported manifest schema: $schemaVersion"))
        }
        if (!ID_PATTERN.matches(id)) {
            add(ManifestIssue("id", "ID must be a stable 2-128 character identifier"))
        }
        if (name.isBlank() || name.length > MAX_NAME_LENGTH) {
            add(ManifestIssue("name", "Name must contain 1-160 characters"))
        }
        if (!VERSION_PATTERN.matches(version)) {
            add(ManifestIssue("version", "Version must use a numeric major.minor.patch form"))
        }
        if (contentTypes.isEmpty()) {
            add(ManifestIssue("contentTypes", "At least one content type must be declared"))
        }
        if (platformRequirements.map { it.platform }.distinct().size != platformRequirements.size) {
            add(ManifestIssue("platformRequirements", "A platform may only be declared once"))
        }
        if (platformRequirements.any { (it.runtimeId?.length ?: 0) > MAX_RUNTIME_ID_LENGTH }) {
            add(ManifestIssue("platformRequirements", "Runtime IDs must not exceed 128 characters"))
        }
        if (entrypoint != null && entrypoint.length > MAX_ENTRYPOINT_LENGTH) {
            add(ManifestIssue("entrypoint", "Entrypoints must not exceed 512 characters"))
        }
        if ((repositoryId?.length ?: 0) > MAX_REPOSITORY_ID_LENGTH) {
            add(ManifestIssue("repositoryId", "Repository IDs must not exceed 256 characters"))
        }
        if (permissions.any { it.isBlank() || it.length > MAX_PERMISSION_LENGTH }) {
            add(ManifestIssue("permissions", "Permission identifiers must contain 1-128 characters"))
        }
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        const val MAX_NAME_LENGTH = 160
        const val MAX_ENTRYPOINT_LENGTH = 512
        const val MAX_RUNTIME_ID_LENGTH = 128
        const val MAX_PERMISSION_LENGTH = 128
        const val MAX_REPOSITORY_ID_LENGTH = 256
        private val ID_PATTERN = Regex("[a-zA-Z0-9][a-zA-Z0-9._-]{1,127}")
        private val VERSION_PATTERN =
            Regex("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(?:[-+][0-9A-Za-z.-]+)?")
    }
}

@Serializable
data class ManifestIssue(val field: String, val message: String)

data class ExtensionCompatibility(
    val level: CompatibilityLevel,
    val missingCapabilities: Set<ExtensionCapability> = emptySet(),
    val reason: String? = null,
) {
    val isUsable: Boolean get() = level != CompatibilityLevel.UNSUPPORTED && missingCapabilities.isEmpty()
}
