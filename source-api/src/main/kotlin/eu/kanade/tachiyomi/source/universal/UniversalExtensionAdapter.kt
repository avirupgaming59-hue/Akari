package eu.kanade.tachiyomi.source.universal

/**
 * A reviewed adapter describes a real bridge implemented by Akari.
 *
 * Implementations must parse metadata and delegate operations through an explicit,
 * constrained interface. They must not execute an imported APK or script directly.
 */
interface UniversalExtensionAdapter {
    val id: String
    val ecosystems: Set<ExtensionEcosystem>
    val packageFormats: Set<ExtensionPackageFormat>
    val platforms: Set<HostPlatform>
    val contentTypes: Set<ExtensionContentType>
    val capabilities: Set<ExtensionCapability>
    val compatibilityLevel: CompatibilityLevel
}

data class AdapterMatch(
    val adapter: UniversalExtensionAdapter?,
    val compatibility: ExtensionCompatibility,
) {
    val isSupported: Boolean
        get() = adapter != null && compatibility.isUsable
}

/**
 * Registry starts empty by design: an ecosystem name in the catalogue is not
 * evidence that its binary/plugin API is compatible with Akari.
 */
class UniversalExtensionAdapterRegistry {
    private val adapters = linkedMapOf<String, UniversalExtensionAdapter>()

    @Synchronized
    fun register(adapter: UniversalExtensionAdapter): Boolean {
        if (adapter.id.isBlank() || adapter.ecosystems.isEmpty()) return false
        if (adapter.packageFormats.isEmpty() || adapter.platforms.isEmpty()) return false
        if (adapters.containsKey(adapter.id)) return false
        adapters[adapter.id] = adapter
        return true
    }

    @Synchronized
    fun all(): List<UniversalExtensionAdapter> = adapters.values.toList()

    @Synchronized
    fun find(id: String): UniversalExtensionAdapter? = adapters[id]

    @Synchronized
    fun resolve(
        manifest: UniversalExtensionManifest,
        hostPlatform: HostPlatform,
    ): AdapterMatch {
        val adapter = adapters.values.firstOrNull {
            manifest.ecosystem in it.ecosystems &&
                manifest.packageFormat in it.packageFormats &&
                hostPlatform in it.platforms &&
                manifest.contentTypes.all { type -> type in it.contentTypes }
        } ?: return AdapterMatch(
            adapter = null,
            compatibility = ExtensionCompatibility(
                level = CompatibilityLevel.UNSUPPORTED,
                reason = "No reviewed adapter supports this ecosystem, package format, platform, and content type combination.",
            ),
        )

        val missing = manifest.capabilities - adapter.capabilities
        return AdapterMatch(
            adapter = adapter,
            compatibility = ExtensionCompatibility(
                level = adapter.compatibilityLevel,
                missingCapabilities = missing,
                reason = if (missing.isEmpty()) null else "Adapter does not implement: ${missing.joinToString()}",
            ),
        )
    }
}
