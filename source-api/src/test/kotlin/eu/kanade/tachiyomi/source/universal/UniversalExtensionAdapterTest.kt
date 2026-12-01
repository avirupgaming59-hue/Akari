package eu.kanade.tachiyomi.source.universal

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UniversalExtensionAdapterTest {

    private class MangaAdapter : UniversalExtensionAdapter {
        override val id = "mihon-native"
        override val ecosystems = setOf(ExtensionEcosystem.MIHON)
        override val packageFormats = setOf(ExtensionPackageFormat.KOTLIN)
        override val platforms = setOf(HostPlatform.ANDROID)
        override val contentTypes = setOf(ExtensionContentType.MANGA)
        override val capabilities = setOf(ExtensionCapability.CATALOGUE, ExtensionCapability.SEARCH)
        override val compatibilityLevel = CompatibilityLevel.BRIDGED
    }

    private fun manifest() = UniversalExtensionManifest(
        id = "sample.extension",
        name = "Sample",
        version = "1.0.0",
        ecosystem = ExtensionEcosystem.MIHON,
        contentTypes = setOf(ExtensionContentType.MANGA),
        packageFormat = ExtensionPackageFormat.KOTLIN,
        capabilities = setOf(ExtensionCapability.CATALOGUE),
    )

    @Test
    fun emptyRegistryDoesNotClaimForeignRuntimeSupport() {
        val match = UniversalExtensionAdapterRegistry().resolve(manifest(), HostPlatform.ANDROID)

        assertFalse(match.isSupported)
        assertEquals(CompatibilityLevel.UNSUPPORTED, match.compatibility.level)
        assertEquals(null, match.adapter)
    }

    @Test
    fun resolvesOnlyMatchingPlatformEcosystemAndPackage() {
        val registry = UniversalExtensionAdapterRegistry()
        assertTrue(registry.register(MangaAdapter()))

        val supported = registry.resolve(manifest(), HostPlatform.ANDROID)
        val wrongPlatform = registry.resolve(manifest(), HostPlatform.IOS)
        val wrongFormat = registry.resolve(
            manifest().copy(packageFormat = ExtensionPackageFormat.APK),
            HostPlatform.ANDROID,
        )

        assertTrue(supported.isSupported)
        assertFalse(wrongPlatform.isSupported)
        assertFalse(wrongFormat.isSupported)
    }

    @Test
    fun reportsCapabilitiesTheAdapterDoesNotImplement() {
        val registry = UniversalExtensionAdapterRegistry()
        registry.register(MangaAdapter())

        val match = registry.resolve(
            manifest().copy(capabilities = setOf(ExtensionCapability.CATALOGUE, ExtensionCapability.DOWNLOAD)),
            HostPlatform.ANDROID,
        )

        assertFalse(match.isSupported)
        assertEquals(setOf(ExtensionCapability.DOWNLOAD), match.compatibility.missingCapabilities)
    }

    @Test
    fun rejectsInvalidManifestAndUnspecifiedContentTypes() {
        val registry = UniversalExtensionAdapterRegistry()
        registry.register(MangaAdapter())

        val invalidManifest = registry.resolve(manifest().copy(id = "x"), HostPlatform.ANDROID)
        val unspecifiedContent = registry.resolve(manifest().copy(contentTypes = emptySet()), HostPlatform.ANDROID)

        assertFalse(invalidManifest.isSupported)
        assertFalse(unspecifiedContent.isSupported)
    }

    @Test
    fun honorsDeclaredHostPlatformRequirements() {
        val registry = UniversalExtensionAdapterRegistry()
        registry.register(MangaAdapter())
        val unsupportedAndroid = manifest().copy(
            platformRequirements = listOf(
                ExtensionPlatformRequirement(HostPlatform.ANDROID, CompatibilityLevel.UNSUPPORTED),
            ),
        )

        val result = registry.resolve(unsupportedAndroid, HostPlatform.ANDROID)

        assertFalse(result.isSupported)
        assertEquals(CompatibilityLevel.UNSUPPORTED, result.compatibility.level)
    }

    @Test
    fun rejectsDuplicateAndIncompleteAdapters() {
        val registry = UniversalExtensionAdapterRegistry()
        assertTrue(registry.register(MangaAdapter()))
        assertFalse(registry.register(MangaAdapter()))
        assertFalse(
            registry.register(
                object : UniversalExtensionAdapter {
                    override val id = "invalid"
                    override val ecosystems = emptySet<ExtensionEcosystem>()
                    override val packageFormats = setOf(ExtensionPackageFormat.KOTLIN)
                    override val platforms = setOf(HostPlatform.ANDROID)
                    override val contentTypes = setOf(ExtensionContentType.MANGA)
                    override val capabilities = setOf(ExtensionCapability.CATALOGUE)
                    override val compatibilityLevel = CompatibilityLevel.BRIDGED
                },
            ),
        )
    }
}
