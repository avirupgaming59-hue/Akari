package com.akari.reader.ecosystem

import com.akari.reader.data.model.CompatibilityLevel
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType

/**
 * Resolves exact compatibility stages and per-capability support matrices from verified adapter state,
 * never allowing unverified or untested ecosystems to claim FULLY_COMPATIBLE.
 */
class EcosystemCompatibilityResolver {

    fun buildCapabilityMatrix(
        descriptor: EcosystemDescriptor,
        declaredCapabilities: Set<ExtensionCapability>,
    ): Map<ExtensionCapability, CapabilitySupportState> {
        val supportsManga = descriptor.supportedContentTypes.any {
            it == ExtensionContentType.MANGA || it == ExtensionContentType.COMIC || it == ExtensionContentType.WEBTOON
        }
        val supportsNovel = descriptor.supportedContentTypes.any {
            it == ExtensionContentType.NOVEL || it == ExtensionContentType.LIGHT_NOVEL
        }
        val supportsAnime = ExtensionContentType.ANIME in descriptor.supportedContentTypes

        return ExtensionCapability.entries.associateWith { cap ->
            when {
                cap !in declaredCapabilities -> {
                    val reason = when (cap) {
                        ExtensionCapability.PAGE_RESOLUTION -> if (!supportsManga) "Ecosystem does not target paged Manga/Comic formats" else "Pages served via primary reader bridge"
                        ExtensionCapability.NOVEL_CONTENT -> if (!supportsNovel) "Ecosystem does not target Novel/Text formats" else "Handled via Akari Novel Reader"
                        ExtensionCapability.STREAM_RESOLUTION, ExtensionCapability.ANIME_PLAYBACK ->
                            if (!supportsAnime) "Ecosystem does not target Anime/Video playback" else "Requires explicit stream manifest"
                        ExtensionCapability.FILTERS -> "Filtering handled at catalog query level"
                        else -> "Not applicable to ${descriptor.displayName}'s ${descriptor.runtimeType.label}"
                    }
                    CapabilitySupportState.NotApplicable(reason)
                }
                descriptor.compatibilityLevel == CompatibilityLevel.NATIVE ->
                    CapabilitySupportState.SupportedVerified("Native Kotlin/Compose adapter for ${descriptor.displayName}")
                descriptor.compatibilityLevel == CompatibilityLevel.REMOTE ->
                    CapabilitySupportState.SupportedVerified("Live HTTPS REST/OPDS protocol client (${descriptor.sourceProtocol})")
                descriptor.compatibilityLevel == CompatibilityLevel.BRIDGED ->
                    CapabilitySupportState.BridgedVerified("Safe protocol/descriptor bridge (${descriptor.executionBoundaryNote})")
                else ->
                    CapabilitySupportState.Unsupported("Direct binary execution prohibited on Android")
            }
        }
    }

    fun resolveStage(
        adapter: AkariUniversalEcosystemContract,
        health: EcosystemHealthSnapshot?,
    ): EcosystemCompatibilityStage {
        if (adapter.descriptor.compatibilityLevel == CompatibilityLevel.UNSUPPORTED) {
            return EcosystemCompatibilityStage.UNSUPPORTED
        }
        if (health?.lastError != null) {
            return EcosystemCompatibilityStage.TEMPORARILY_UNAVAILABLE
        }
        val hasUnsupportedRequired = adapter.capabilityMatrix.values.any { it is CapabilitySupportState.Unsupported }
        if (hasUnsupportedRequired) {
            return EcosystemCompatibilityStage.UNSUPPORTED
        }
        return when {
            health?.lastVerifiedEpochMillis != null && health.lastError == null ->
                EcosystemCompatibilityStage.FULLY_COMPATIBLE
            health?.initialized == true ->
                EcosystemCompatibilityStage.RUNTIME_AVAILABLE
            (health?.installedCount ?: 0) > 0 ->
                EcosystemCompatibilityStage.INSTALLABLE
            (health?.catalogCount ?: 0) > 0 ->
                EcosystemCompatibilityStage.CATALOG_AVAILABLE
            else ->
                EcosystemCompatibilityStage.REGISTERED
        }
    }
}
