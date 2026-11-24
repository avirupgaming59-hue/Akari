package eu.kanade.tachiyomi.extension

import eu.kanade.tachiyomi.source.universal.CompatibilityLevel
import eu.kanade.tachiyomi.source.universal.ExtensionCapability
import eu.kanade.tachiyomi.source.universal.ExtensionContentType
import eu.kanade.tachiyomi.source.universal.ExtensionEcosystem
import eu.kanade.tachiyomi.source.universal.ExtensionPackageFormat
import eu.kanade.tachiyomi.source.universal.HostPlatform
import eu.kanade.tachiyomi.source.universal.UniversalExtensionAdapter

/**
 * Adapter declaration for the APK extension API already implemented by Akari's
 * Mihon-derived ExtensionManager/ExtensionLoader. It does not load arbitrary APKs:
 * the existing package-signature and user-trust checks remain authoritative.
 */
object MihonNativeExtensionAdapter : UniversalExtensionAdapter {
    override val id = "akari.mihon.native.v1"
    override val ecosystems = setOf(ExtensionEcosystem.MIHON)
    override val packageFormats = setOf(ExtensionPackageFormat.APK)
    override val platforms = setOf(HostPlatform.ANDROID)
    override val contentTypes = setOf(
        ExtensionContentType.MANGA,
        ExtensionContentType.COMIC,
        ExtensionContentType.WEBTOON,
    )
    override val capabilities = setOf(
        ExtensionCapability.CATALOGUE,
        ExtensionCapability.MANGA_CATALOGUE,
        ExtensionCapability.COMIC_CATALOGUE,
        ExtensionCapability.SEARCH,
        ExtensionCapability.METADATA,
        ExtensionCapability.CHAPTER_LIST,
        ExtensionCapability.PAGE_RESOLUTION,
        ExtensionCapability.FILTERS,
        ExtensionCapability.DOWNLOAD,
        ExtensionCapability.READER_HANDOFF,
    )
    override val compatibilityLevel = CompatibilityLevel.NATIVE
}
