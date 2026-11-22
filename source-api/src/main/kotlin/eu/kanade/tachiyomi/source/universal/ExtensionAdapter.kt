package eu.kanade.tachiyomi.source.universal

/**
 * Connects one extension package ecosystem to a host platform and runtime.
 * Adapters must inspect untrusted metadata without executing extension code.
 */
interface ExtensionAdapter {
    val id: String
    val ecosystem: ExtensionEcosystem
    val supportedEcosystems: Set<ExtensionEcosystem>
        get() = setOf(ecosystem)
    val supportedPlatforms: Set<HostPlatform>

    fun inspect(manifest: UniversalExtensionManifest, platform: HostPlatform): ExtensionCompatibility
}

class ExtensionAdapterRegistry {
    private val adapters = LinkedHashMap<String, ExtensionAdapter>()

    @Synchronized
    fun register(adapter: ExtensionAdapter) {
        require(adapter.id.isNotBlank()) { "Adapter ID must not be blank" }
        require(adapter.supportedPlatforms.isNotEmpty()) { "Adapter must declare at least one platform" }
        require(adapters[adapter.id] == null) { "Adapter already registered: ${adapter.id}" }
        adapters[adapter.id] = adapter
    }

    @Synchronized
    fun unregister(adapterId: String): Boolean = adapters.remove(adapterId) != null

    @Synchronized
    fun findFor(
        manifest: UniversalExtensionManifest,
        platform: HostPlatform,
    ): List<ExtensionAdapter> = adapters.values.filter {
        manifest.ecosystem in it.supportedEcosystems && platform in it.supportedPlatforms
    }

    fun resolve(
        manifest: UniversalExtensionManifest,
        platform: HostPlatform,
        requiredCapabilities: Set<ExtensionCapability> = emptySet(),
    ): List<AdapterResolution> {
        val issues = manifest.validate()
        if (issues.isNotEmpty()) return emptyList()

        return findFor(manifest, platform).map { adapter ->
            val compatibility = adapter.inspect(manifest, platform)
            val missing = requiredCapabilities - manifest.capabilities
            AdapterResolution(
                adapterId = adapter.id,
                compatibility = compatibility.copy(
                    missingCapabilities = compatibility.missingCapabilities + missing,
                ),
            )
        }.filter { it.compatibility.isUsable }
    }
}

data class AdapterResolution(
    val adapterId: String,
    val compatibility: ExtensionCompatibility,
)

/**
 * Declares support for the existing in-process Mihon/Tachiyomi Source API.
 * It does not claim that Android extension APKs can execute on other platforms.
 */
class MihonAndroidAdapter : ExtensionAdapter {
    override val id: String = "mihon.android.source-api"
    override val ecosystem: ExtensionEcosystem = ExtensionEcosystem.MIHON
    override val supportedEcosystems: Set<ExtensionEcosystem> = setOf(
        ExtensionEcosystem.MIHON,
        ExtensionEcosystem.TACHIYOMI,
    )
    override val supportedPlatforms: Set<HostPlatform> = setOf(HostPlatform.ANDROID)

    override fun inspect(
        manifest: UniversalExtensionManifest,
        platform: HostPlatform,
    ): ExtensionCompatibility {
        if (platform !in supportedPlatforms) {
            return ExtensionCompatibility(
                level = CompatibilityLevel.UNSUPPORTED,
                reason = "Mihon source extensions require the Android host runtime",
            )
        }
        val declared = manifest.platformRequirements.firstOrNull { it.platform == platform }
        if (declared?.level == CompatibilityLevel.UNSUPPORTED) {
            return ExtensionCompatibility(
                level = CompatibilityLevel.UNSUPPORTED,
                reason = "Manifest explicitly marks Android as unsupported",
            )
        }
        return ExtensionCompatibility(
            level = CompatibilityLevel.NATIVE,
            reason = "Uses the host's existing Mihon Source API",
        )
    }
}

fun createDefaultExtensionAdapterRegistry(): ExtensionAdapterRegistry =
    ExtensionAdapterRegistry().apply {
        register(MihonAndroidAdapter())
    }
