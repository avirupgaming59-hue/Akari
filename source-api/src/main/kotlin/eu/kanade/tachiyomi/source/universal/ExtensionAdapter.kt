package eu.kanade.tachiyomi.source.universal

/** Adapter for a specific third-party package ecosystem and host runtime. */
interface ExtensionAdapter {
    val id: String
    val ecosystem: ExtensionEcosystem
    val supportedEcosystems: Set<ExtensionEcosystem> get() = setOf(ecosystem)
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
    fun findFor(manifest: UniversalExtensionManifest, platform: HostPlatform): List<ExtensionAdapter> =
        adapters.values.filter { manifest.ecosystem in it.supportedEcosystems && platform in it.supportedPlatforms }

    fun resolve(manifest: UniversalExtensionManifest, platform: HostPlatform, requiredCapabilities: Set<ExtensionCapability> = emptySet()): List<AdapterResolution> {
        if (manifest.validate().isNotEmpty()) return emptyList()
        return findFor(manifest, platform).map { adapter ->
            val result = adapter.inspect(manifest, platform)
            AdapterResolution(adapter.id, result.copy(missingCapabilities = result.missingCapabilities + (requiredCapabilities - manifest.capabilities)))
        }.filter { it.compatibility.isUsable }
    }
}

data class AdapterResolution(val adapterId: String, val compatibility: ExtensionCompatibility)

/** Empty by design until a format-specific runtime adapter passes security and integration tests. */
fun createDefaultExtensionAdapterRegistry(): ExtensionAdapterRegistry = ExtensionAdapterRegistry()
