package com.example.akari.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class ExtensionEcosystem {
    MIHON,
    MANGAYOMI,
    CLOUDSTREAM,
    AIDOKU,
    PAPERBACK,
    KOTATSU,
    LEGADO,
    LNREADER,
    JAVASCRIPT,
    WEB_API,
    UNKNOWN,
}

@Serializable
enum class HostPlatform {
    ANDROID,
    IOS,
    DESKTOP,
    WEB,
    UNKNOWN,
}

@Serializable
enum class ExtensionContentType {
    MANGA,
    COMIC,
    WEBTOON,
    NOVEL,
    LIGHT_NOVEL,
    ANIME,
    VIDEO,
}

@Serializable
enum class ExtensionPackageFormat {
    RULES,
    WEB_API,
    APP_NATIVE,
    JAVASCRIPT,
    APK,
    UNKNOWN,
}

@Serializable
enum class ExtensionCapability {
    CATALOGUE,
    SEARCH,
    METADATA,
    CHAPTER_LIST,
    PAGE_RESOLUTION,
    FILTERS,
    DOWNLOAD,
    NOVEL_CATALOGUE,
    NOVEL_CONTENT,
}

@Serializable
enum class CompatibilityLevel {
    NATIVE,
    BRIDGED,
    REMOTE,
    UNSUPPORTED,
}

@Serializable
enum class RepositoryTrust {
    UNVERIFIED,
    USER_TRUSTED,
    SIGNATURE_VERIFIED,
    REVOKED,
}

@Serializable
data class RepositoryIssue(
    val field: String,
    val message: String,
)

@Serializable
data class ExtensionPlatformRequirement(
    val platform: HostPlatform,
    val level: CompatibilityLevel,
    val runtimeId: String? = null,
)

@Serializable
data class UniversalExtensionManifest(
    val schemaVersion: Int = 1,
    val id: String,
    val name: String,
    val version: String,
    val ecosystem: ExtensionEcosystem = ExtensionEcosystem.UNKNOWN,
    val contentTypes: Set<ExtensionContentType> = setOf(ExtensionContentType.MANGA),
    val packageFormat: ExtensionPackageFormat = ExtensionPackageFormat.UNKNOWN,
    val capabilities: Set<ExtensionCapability> = emptySet(),
    val platformRequirements: List<ExtensionPlatformRequirement> = emptyList(),
    val permissions: Set<String> = emptySet(),
    val repositoryId: String? = null,
    val description: String = "",
) {
    fun validate(): List<RepositoryIssue> = buildList {
        if (schemaVersion != 1) add(RepositoryIssue("schemaVersion", "Unsupported schema: $schemaVersion"))
        if (!ID_REGEX.matches(id)) add(RepositoryIssue("id", "Invalid extension identifier"))
        if (name.isBlank()) add(RepositoryIssue("name", "Name cannot be blank"))
        if (version.isBlank()) add(RepositoryIssue("version", "Version cannot be blank"))
    }

    companion object {
        private val ID_REGEX = Regex("[a-zA-Z0-9][a-zA-Z0-9._-]{1,127}")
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
    fun validate(): List<RepositoryIssue> = buildList {
        if (id.isBlank()) add(RepositoryIssue("id", "Repository ID is required"))
        if (name.isBlank()) add(RepositoryIssue("name", "Repository name is required"))
        if (!indexUrl.startsWith("https://", ignoreCase = true)) {
            add(RepositoryIssue("indexUrl", "Repository URL must use HTTPS"))
        }
        if (extensionCatalogueUrl != null && !extensionCatalogueUrl.startsWith("https://", ignoreCase = true)) {
            add(RepositoryIssue("extensionCatalogueUrl", "Catalogue URL must use HTTPS"))
        }
    }
}

@Serializable
data class UniversalRepository(
    val manifest: UniversalRepositoryManifest,
    val trust: RepositoryTrust = RepositoryTrust.UNVERIFIED,
    val enabled: Boolean = false,
    val addedAtEpochMillis: Long = System.currentTimeMillis(),
    val lastSyncedAtEpochMillis: Long? = null,
    val extensions: List<UniversalExtensionManifest> = emptyList(),
) {
    val id: String get() = manifest.id
    val isTrustedAndEnabled: Boolean
        get() = enabled && (trust == RepositoryTrust.USER_TRUSTED || trust == RepositoryTrust.SIGNATURE_VERIFIED)
}

@Serializable
data class UniversalRepositoryIndexDocument(
    val schemaVersion: Int = 1,
    val repositories: List<UniversalRepositoryManifest> = emptyList(),
)

@Serializable
data class UniversalExtensionCatalogueDocument(
    val schemaVersion: Int = 1,
    val extensions: List<UniversalExtensionManifest> = emptyList(),
)

@Serializable
data class AkariUniversalSettings(
    val allowHttpsMetadataOnly: Boolean = true,
    val requireExplicitExtensionApproval: Boolean = true,
    val maxSyncDocumentKb: Int = 512,
    val showNsfwSources: Boolean = false,
) {
    fun normalized(): AkariUniversalSettings = copy(
        maxSyncDocumentKb = maxSyncDocumentKb.coerceIn(64, 2048),
    )
}
