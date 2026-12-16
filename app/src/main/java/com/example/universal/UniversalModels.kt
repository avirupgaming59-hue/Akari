package com.example.universal

import kotlinx.serialization.Serializable
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/**
 * Complete 33-ecosystem registry preserving Mihon, Tachiyomi, Aniyomi, Fushi, SCANCORE,
 * Tsuki, and the full third-party extension catalog.
 */
@Serializable
enum class EcosystemId {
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
    REMOTE_PROTOCOL,
    UNKNOWN,
}

@Serializable
enum class ContentType {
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
enum class PackageFormat {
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
    DECLARATIVE_JSON,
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
    UNKNOWN,
}

@Serializable
enum class CompatibilityLevel(val label: String) {
    NATIVE("Native Reviewed"),
    BRIDGED("Declarative Bridge"),
    REMOTE("HTTPS / REST API"),
    UNSUPPORTED("Catalogued Only"),
}

enum class RepositoryTrust(val label: String) {
    UNVERIFIED("Unverified"),
    USER_TRUSTED("User Trusted"),
    SIGNATURE_VERIFIED("Signature Verified"),
    REVOKED("Revoked"),
}

@Serializable
data class PlatformRequirement(
    val platform: HostPlatform,
    val level: CompatibilityLevel,
    val runtimeId: String? = null,
)

@Serializable
data class DeclarativeParserSpec(
    val baseUrl: String,
    val searchPath: String = "/search?q={query}",
    val popularPath: String = "/popular",
    val itemsJsonPath: String = "data",
    val titleField: String = "title",
    val idField: String = "id",
    val coverField: String = "cover",
    val authorField: String = "author",
    val headers: Map<String, String> = emptyMap(),
    val timeoutSec: Int = 15,
    val language: String = "en",
)

@Serializable
data class UniversalExtensionManifest(
    val schemaVersion: Int = 2,
    val id: String,
    val name: String,
    val version: String,
    val ecosystem: EcosystemId = EcosystemId.UNKNOWN,
    val contentTypes: List<ContentType> = listOf(ContentType.MANGA),
    val packageFormat: PackageFormat = PackageFormat.UNKNOWN,
    val capabilities: List<String> = emptyList(),
    val platformRequirements: List<PlatformRequirement> = emptyList(),
    val entrypoint: String? = null,
    val permissions: List<String> = emptyList(),
    val repositoryId: String? = null,
    val language: String = "multi",
    val dependencies: List<String> = emptyList(),
    val minAkariVersion: Int = 1,
    val parserSpec: DeclarativeParserSpec? = null,
)

@Serializable
data class InstalledExtensionState(
    val manifest: UniversalExtensionManifest,
    val installed: Boolean = false,
    val enabled: Boolean = false,
    val trusted: Boolean = false,
    val permissionsApproved: Boolean = false,
    val autoUpdate: Boolean = true,
    val installedVersion: String = manifest.version,
    val latestVersion: String = manifest.version,
    val crashCount: Int = 0,
    val lastError: String? = null,
    val circuitOpen: Boolean = false,
    val cookies: Map<String, String> = emptyMap(),
    val customHeaders: Map<String, String> = emptyMap(),
    val customBaseUrl: String? = null,
)

@Serializable
data class UniversalRepositoryManifest(
    val schemaVersion: Int = 2,
    val id: String,
    val name: String,
    val indexUrl: String,
    val ecosystems: List<EcosystemId> = listOf(EcosystemId.MIHON),
    val contentTypes: List<ContentType> = listOf(ContentType.MANGA),
    val websiteUrl: String? = null,
    val signingKeyFingerprint: String? = null,
    val extensionCatalogueUrl: String? = null,
    val mihonStoreIndexUrl: String? = null,
    val authHeaderName: String? = null,
    val authTokenEncrypted: String? = null,
)

@Serializable
data class UniversalExtensionCataloguePayload(
    val schemaVersion: Int = 1,
    val repositoryId: String? = null,
    val extensions: List<UniversalExtensionManifest> = emptyList(),
)

@Serializable
data class SignedUniversalRepositoryDocument(
    val schemaVersion: Int = 1,
    val algorithm: String = "RSA-SHA256",
    val publicKeyBase64: String,
    val signatureBase64: String,
    val payloadJson: String,
)

data class UniversalRepositoryRecord(
    val manifest: UniversalRepositoryManifest,
    val trust: RepositoryTrust,
    val enabled: Boolean,
    val lastSyncedAt: Long?,
    val extensions: List<UniversalExtensionManifest>,
    val connectedMihonStore: Boolean = false,
)

@Serializable
data class AkariUniversalSettings(
    val schemaVersion: Int = 2,
    val showIncompatibleExtensions: Boolean = true,
    val filterAdultContent: Boolean = true,
    val requirePinnedSignatures: Boolean = false,
    val autoUpdateExtensions: Boolean = false,
    val defaultMangaReaderMode: String = "RIGHT_TO_LEFT",
    // Profile integration flags across ecosystems
    val scancoreOcrEnhance: Boolean = true,
    val mihonLegacyCompat: Boolean = true,
    val tsukiEbookGridDensity: String = "FIVE_COLUMN",
    val tachiyomiBackupCompat: Boolean = true,
    val aniyomiDualSubtitles: Boolean = true,
    val fushiMirrorFailover: Boolean = true,
    // Reader / Player / Storage / Connection / Backup / AI parity
    val extensionSandboxTimeoutMs: Long = 15_000L,
    val maxCrashThreshold: Int = 3,
    val wifiOnlyRepoSync: Boolean = false,
)

data class AdapterCompatibility(
    val level: CompatibilityLevel,
    val reason: String? = null,
)

data class AdapterMatch(
    val isSupported: Boolean,
    val compatibility: AdapterCompatibility,
    val profileName: String?,
)

data class EcosystemCatalogInfo(
    val id: EcosystemId,
    val name: String,
    val platforms: List<String>,
    val content: List<String>,
    val packageTypes: List<String>,
    val compatibility: CompatibilityLevel,
    val notes: String,
    val status: String,
    val primaryLanguage: String = "multi",
)

data class SettingDescriptor(
    val key: String,
    val category: String,
    val title: String,
    val description: String,
    val dependencies: List<String> = emptyList(),
)

object AkariSettingsValidator {
    private val idRegex = Regex("^[A-Za-z0-9][A-Za-z0-9._-]{1,127}$")
    private val sha256Regex = Regex("^[A-Fa-f0-9]{64}$")

    fun normalize(settings: AkariUniversalSettings): AkariUniversalSettings {
        return settings.copy(
            schemaVersion = 2,
            filterAdultContent = true,
            extensionSandboxTimeoutMs = settings.extensionSandboxTimeoutMs.coerceIn(3_000L, 60_000L),
            maxCrashThreshold = settings.maxCrashThreshold.coerceIn(1, 10),
        )
    }

    fun migrate(rawSettings: AkariUniversalSettings): AkariUniversalSettings {
        return if (rawSettings.schemaVersion < 2) {
            normalize(rawSettings.copy(schemaVersion = 2))
        } else {
            normalize(rawSettings)
        }
    }

    fun validateConflicts(settings: AkariUniversalSettings): List<String> {
        val warnings = mutableListOf<String>()
        if (settings.requirePinnedSignatures && settings.autoUpdateExtensions) {
            warnings += "Auto-update skips unsigned repositories when signature pinning is enforced."
        }
        return warnings
    }

    fun validateRepositoryInput(
        id: String,
        name: String,
        indexUrl: String,
        catalogueUrl: String,
        signingKeyFingerprint: String,
        mihonStoreIndexUrl: String,
    ): List<String> {
        val issues = mutableListOf<String>()
        val trimmedId = id.trim()
        val trimmedName = name.trim()
        val trimmedIndex = indexUrl.trim()

        if (!idRegex.matches(trimmedId)) {
            issues += "Repository ID must be 2–128 alphanumeric, dot, dash, or underscore characters."
        }
        if (trimmedName.isEmpty() || trimmedName.length > 160) {
            issues += "Display name is required (1–160 characters)."
        }
        if (!isValidHttpsUrl(trimmedIndex)) {
            issues += "Index URL must be a valid https:// URL without embedded credentials."
        }
        if (catalogueUrl.isNotBlank() && !isValidHttpsUrl(catalogueUrl.trim())) {
            issues += "Catalogue URL must be a valid https:// URL."
        }
        if (mihonStoreIndexUrl.isNotBlank() && !isValidHttpsUrl(mihonStoreIndexUrl.trim())) {
            issues += "Native Mihon store URL must be a valid https:// URL."
        }
        if (signingKeyFingerprint.isNotBlank() && !sha256Regex.matches(signingKeyFingerprint.trim())) {
            issues += "Pinned SHA-256 fingerprint must be exactly 64 hex characters."
        }
        return issues
    }

    fun isValidHttpsUrl(raw: String): Boolean {
        if (!raw.startsWith("https://", ignoreCase = true)) return false
        return runCatching {
            val uri = java.net.URI(raw)
            uri.scheme.equals("https", ignoreCase = true) &&
                !uri.host.isNullOrBlank() &&
                uri.userInfo == null
        }.getOrDefault(false)
    }

    fun validateManifest(manifest: UniversalExtensionManifest): List<String> {
        val issues = mutableListOf<String>()
        if (!idRegex.matches(manifest.id.trim())) {
            issues += "Extension ID must be 2–128 safe characters."
        }
        if (manifest.name.isBlank()) issues += "Extension name is required."
        if (manifest.version.isBlank()) issues += "Extension version is required."
        if (manifest.contentTypes.isEmpty()) issues += "At least one content type is required."
        manifest.parserSpec?.let { spec ->
            if (!isValidHttpsUrl(spec.baseUrl)) {
                issues += "Parser baseUrl must be a valid https:// URL."
            }
        }
        return issues
    }
}

object AdapterRegistry {
    val reviewedProfiles = listOf(
        "mihon-android-apk-v1",
        "akari-local-archive-v1",
        "mangadex-public-rest-v5",
        "akari-declarative-json-sandbox-v2",
        "akari-opds-novel-bridge-v1",
    )

    fun resolve(extension: UniversalExtensionManifest, platform: HostPlatform): AdapterMatch {
        if (platform != HostPlatform.ANDROID) {
            return AdapterMatch(
                isSupported = false,
                compatibility = AdapterCompatibility(
                    level = CompatibilityLevel.UNSUPPORTED,
                    reason = "Unsupported host platform $platform",
                ),
                profileName = null,
            )
        }
        if (extension.contentTypes.isEmpty()) {
            return AdapterMatch(
                isSupported = false,
                compatibility = AdapterCompatibility(
                    level = CompatibilityLevel.UNSUPPORTED,
                    reason = "Missing content type declaration",
                ),
                profileName = null,
            )
        }
        if (extension.packageFormat == PackageFormat.DECLARATIVE_JSON && extension.parserSpec != null) {
            return AdapterMatch(
                isSupported = true,
                compatibility = AdapterCompatibility(
                    level = CompatibilityLevel.BRIDGED,
                    reason = "Sandboxed Declarative JSON/HTTP Parser Adapter",
                ),
                profileName = "akari-declarative-json-sandbox-v2",
            )
        }
        return when (extension.ecosystem) {
            EcosystemId.MIHON, EcosystemId.TACHIYOMI, EcosystemId.TSUKI, EcosystemId.SCANCORE, EcosystemId.FUSHI -> {
                if (extension.packageFormat == PackageFormat.APK ||
                    extension.packageFormat == PackageFormat.DECLARATIVE_JSON ||
                    extension.packageFormat == PackageFormat.WEB_API ||
                    extension.packageFormat == PackageFormat.UNKNOWN
                ) {
                    AdapterMatch(
                        isSupported = true,
                        compatibility = AdapterCompatibility(
                            level = CompatibilityLevel.NATIVE,
                            reason = "Native ${extension.ecosystem.name} reviewed compatibility profile",
                        ),
                        profileName = "mihon-android-apk-v1",
                    )
                } else {
                    AdapterMatch(
                        isSupported = false,
                        compatibility = AdapterCompatibility(
                            level = CompatibilityLevel.UNSUPPORTED,
                            reason = "Unsupported package format ${extension.packageFormat}",
                        ),
                        profileName = null,
                    )
                }
            }
            EcosystemId.ANIYOMI -> AdapterMatch(
                isSupported = true,
                compatibility = AdapterCompatibility(
                    level = CompatibilityLevel.BRIDGED,
                    reason = "Media3 ExoPlayer Anime/Video metadata bridge",
                ),
                profileName = "akari-declarative-json-sandbox-v2",
            )
            EcosystemId.WEB_API, EcosystemId.REMOTE_PROTOCOL -> AdapterMatch(
                isSupported = true,
                compatibility = AdapterCompatibility(
                    level = CompatibilityLevel.REMOTE,
                    reason = "Reviewed HTTPS JSON / OPDS API bridge",
                ),
                profileName = "mangadex-public-rest-v5",
            )
            EcosystemId.LEGADO, EcosystemId.LNREADER, EcosystemId.SHOSETSU, EcosystemId.IREADER -> AdapterMatch(
                isSupported = extension.parserSpec != null,
                compatibility = AdapterCompatibility(
                    level = if (extension.parserSpec != null) CompatibilityLevel.BRIDGED else CompatibilityLevel.UNSUPPORTED,
                    reason = if (extension.parserSpec != null) {
                        "Declarative novel rule bridge into AKARI Novel Reader"
                    } else {
                        "Catalogued metadata (${extension.ecosystem.name} native package requires declarative spec)"
                    },
                ),
                profileName = if (extension.parserSpec != null) "akari-opds-novel-bridge-v1" else null,
            )
            else -> AdapterMatch(
                isSupported = false,
                compatibility = AdapterCompatibility(
                    level = CompatibilityLevel.UNSUPPORTED,
                    reason = "Catalogued metadata only (${extension.ecosystem.name} runtime isolated)",
                ),
                profileName = null,
            )
        }
    }

    /**
     * Full 33-Ecosystem Catalog matching Akari's complete ecosystem roster.
     */
    fun builtInEcosystemCatalog(): List<EcosystemCatalogInfo> = listOf(
        EcosystemCatalogInfo(EcosystemId.MIHON, "Mihon", listOf("ANDROID"), listOf("MANGA", "COMIC"), listOf("APK"), CompatibilityLevel.NATIVE, "Primary Android manga reader compatibility profile.", "Supported (Native)"),
        EcosystemCatalogInfo(EcosystemId.TACHIYOMI, "Tachiyomi", listOf("ANDROID"), listOf("MANGA", "COMIC"), listOf("APK"), CompatibilityLevel.NATIVE, "Legacy Android extension & backup schema bridge.", "Supported (Native)"),
        EcosystemCatalogInfo(EcosystemId.ANIYOMI, "Aniyomi", listOf("ANDROID"), listOf("ANIME", "MANGA"), listOf("APK"), CompatibilityLevel.BRIDGED, "Anime/manga episode metadata bridged to Media3 player.", "Bridged (Media3)"),
        EcosystemCatalogInfo(EcosystemId.FUSHI, "Fushi", listOf("ANDROID"), listOf("MANGA", "COMIC"), listOf("APK", "DECLARATIVE_JSON"), CompatibilityLevel.NATIVE, "Fushi mirror failover & source settings profile.", "Supported (Native)"),
        EcosystemCatalogInfo(EcosystemId.SCANCORE, "SCANCORE", listOf("ANDROID"), listOf("MANGA", "NOVEL"), listOf("DECLARATIVE_JSON", "WEB_API"), CompatibilityLevel.NATIVE, "OCR enhancement & bilingual reader metadata profile.", "Supported (Native)"),
        EcosystemCatalogInfo(EcosystemId.TSUKI, "Tsuki", listOf("ANDROID"), listOf("MANGA", "COMIC"), listOf("DECLARATIVE_JSON", "WEB_API"), CompatibilityLevel.NATIVE, "Permanent Square E-book UI & 5-column layout profile.", "Supported (Native)"),
        EcosystemCatalogInfo(EcosystemId.MANGAYOMI, "Mangayomi", listOf("ANDROID", "IOS"), listOf("MANGA", "ANIME", "NOVEL"), listOf("DART", "JAVASCRIPT"), CompatibilityLevel.UNSUPPORTED, "Multi-media catalogue metadata; Dart/JS binaries isolated.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.CLOUDSTREAM, "Cloudstream", listOf("ANDROID"), listOf("VIDEO"), listOf("KOTLIN"), CompatibilityLevel.UNSUPPORTED, "Video catalogue metadata; Kotlin DEX plugins disabled.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.AIDOKU, "Aidoku", listOf("IOS", "IPADOS"), listOf("MANGA"), listOf("SWIFT", "WASM"), CompatibilityLevel.UNSUPPORTED, "iOS/WASM manga source format catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.PAPERBACK, "Paperback", listOf("IOS", "IPADOS"), listOf("MANGA"), listOf("TYPESCRIPT"), CompatibilityLevel.UNSUPPORTED, "TypeScript iOS source ecosystem catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.SORA, "Sora", listOf("IOS", "IPADOS"), listOf("MANGA"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "iOS reader ecosystem catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.SUWATTE, "Suwatte", listOf("IOS", "IPADOS"), listOf("MANGA"), listOf("JAVASCRIPT"), CompatibilityLevel.UNSUPPORTED, "Suwatte JS runner manifest metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.ECHO, "Echo", listOf("ANDROID"), listOf("VIDEO"), listOf("APK", "EAPK"), CompatibilityLevel.UNSUPPORTED, "Echo EAPK video ecosystem metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.HAYASE, "Hayase", listOf("ANDROID"), listOf("VIDEO"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "Hayase video stream metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.IREADER, "IReader", listOf("ANDROID"), listOf("NOVEL", "MANGA"), listOf("APP_NATIVE", "RULES"), CompatibilityLevel.BRIDGED, "Novel rules bridged when paired with declarative parser.", "Bridged / Catalogued"),
        EcosystemCatalogInfo(EcosystemId.KOTATSU, "Kotatsu", listOf("ANDROID"), listOf("MANGA"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "Kotatsu bundled parser catalogue metadata.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.KOTOTORO, "Kototoro", listOf("ANDROID"), listOf("MANGA"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "Kotatsu fork ecosystem metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.LEGADO, "Legado", listOf("ANDROID"), listOf("NOVEL"), listOf("RULES", "DECLARATIVE_JSON"), CompatibilityLevel.BRIDGED, "JSON book-source rules bridged to AKARI Novel Reader.", "Bridged (Declarative)"),
        EcosystemCatalogInfo(EcosystemId.LNREADER, "LNReader", listOf("ANDROID"), listOf("NOVEL", "LIGHT_NOVEL"), listOf("JAVASCRIPT", "DECLARATIVE_JSON"), CompatibilityLevel.BRIDGED, "Light novel metadata & declarative HTTP parser bridge.", "Bridged (Declarative)"),
        EcosystemCatalogInfo(EcosystemId.SHOSETSU, "Shosetsu", listOf("ANDROID"), listOf("NOVEL"), listOf("LUA"), CompatibilityLevel.UNSUPPORTED, "Lua novel plugin metadata catalogued (Lua VM isolated).", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.TSUNDOKU, "Tsundoku", listOf("ANDROID"), listOf("NOVEL"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "Tsundoku novel catalog metadata.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.FUTON, "Futon", listOf("ANDROID"), listOf("MANGA"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "Futon reader source metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.USAGI, "Usagi", listOf("ANDROID"), listOf("MANGA"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "Usagi source metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.ANYMEX, "Anymex", listOf("ANDROID"), listOf("MANGA", "ANIME"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "Unified anime/manga frontend metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.DANTOTSU, "Dantotsu", listOf("ANDROID"), listOf("ANIME", "MANGA"), listOf("APP_NATIVE"), CompatibilityLevel.UNSUPPORTED, "AniList-centric anime/manga metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.GRIMOIRE, "Grimoire", listOf("ANDROID"), listOf("NOVEL"), listOf("APK"), CompatibilityLevel.UNSUPPORTED, "Grimoire APK novel plugin metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.MIRUTIME, "MiruTime", listOf("ANDROID"), listOf("MANGA", "NOVEL", "VIDEO"), listOf("LUA"), CompatibilityLevel.UNSUPPORTED, "MiruTime Lua multi-media plugin metadata catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.SEANIME, "Seanime", listOf("WINDOWS", "MACOS", "LINUX", "WEB"), listOf("ANIME", "MANGA"), listOf("JAVASCRIPT"), CompatibilityLevel.UNSUPPORTED, "Desktop/web server provider manifest catalogued.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.JAVASCRIPT, "JS Declarative DSL", listOf("ANDROID", "WEB"), listOf("MANGA", "NOVEL", "ANIME"), listOf("JAVASCRIPT", "DECLARATIVE_JSON"), CompatibilityLevel.BRIDGED, "Safe JSON/selector DSL manifests without arbitrary eval.", "Bridged (Sandbox)"),
        EcosystemCatalogInfo(EcosystemId.TYPESCRIPT, "TS Manifest", listOf("ANDROID", "WEB"), listOf("MANGA", "COMIC"), listOf("TYPESCRIPT", "DECLARATIVE_JSON"), CompatibilityLevel.BRIDGED, "Typed manifest schema compiled to AKARI declarative spec.", "Bridged (Sandbox)"),
        EcosystemCatalogInfo(EcosystemId.WASM, "WASM Bridge Spec", listOf("ANDROID"), listOf("MANGA"), listOf("WASM"), CompatibilityLevel.UNSUPPORTED, "Sandboxed WASM metadata descriptor; awaits WASI bridge.", "Catalogued"),
        EcosystemCatalogInfo(EcosystemId.WEB_API, "HTTPS Web REST", listOf("ANDROID", "WEB"), listOf("MANGA", "NOVEL", "ANIME", "VIDEO"), listOf("WEB_API", "DECLARATIVE_JSON"), CompatibilityLevel.REMOTE, "Live HTTPS JSON API adapter (MangaDex, Anilist, Jikan).", "Supported (Live)"),
        EcosystemCatalogInfo(EcosystemId.REMOTE_PROTOCOL, "OPDS / Remote", listOf("ANDROID", "WEB"), listOf("MANGA", "COMIC", "NOVEL"), listOf("REMOTE_PROTOCOL", "DECLARATIVE_JSON"), CompatibilityLevel.REMOTE, "OPDS/Komga/Kavita-style remote catalog protocol.", "Supported (Live)"),
    )
}

object SignatureVerifier {
    fun verifyRsaSha256(
        signedDoc: SignedUniversalRepositoryDocument,
        expectedFingerprintHex: String?,
    ): Boolean {
        return runCatching {
            val publicKeyBytes = Base64.getDecoder().decode(signedDoc.publicKeyBase64)
            val digest = MessageDigest.getInstance("SHA-256").digest(publicKeyBytes)
            val actualHex = digest.joinToString("") { "%02x".format(it) }
            if (!expectedFingerprintHex.isNullOrBlank() &&
                !actualHex.equals(expectedFingerprintHex.trim(), ignoreCase = true)
            ) {
                return false
            }
            val keySpec = X509EncodedKeySpec(publicKeyBytes)
            val publicKey = KeyFactory.getInstance("RSA").generatePublic(keySpec)
            val signature = Signature.getInstance("SHA256withRSA")
            signature.initVerify(publicKey)
            signature.update(signedDoc.payloadJson.toByteArray(Charsets.UTF_8))
            signature.verify(Base64.getDecoder().decode(signedDoc.signatureBase64))
        }.getOrDefault(false)
    }

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
