package com.akari.reader.ecosystem

import com.akari.reader.data.model.CompatibilityLevel
import com.akari.reader.data.model.ExtensionCapability
import com.akari.reader.data.model.ExtensionContentType
import com.akari.reader.data.model.ExtensionEcosystem

/**
 * Resolves honest capability matrices and compatibility stages from runtime configuration,
 * protocol boundaries, and persisted VerificationEvidence.
 * Never promotes unconfigured, offline, or metadata-only ecosystems to NATIVE_FULL / BRIDGED_FULL.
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
                        ExtensionCapability.PAGE_RESOLUTION ->
                            if (!supportsManga) "Ecosystem does not target paged Manga/Comic formats" else "Handled via primary reader pipeline"
                        ExtensionCapability.NOVEL_CONTENT ->
                            if (!supportsNovel) "Ecosystem does not target Novel/Text formats" else "Handled via Akari Novel Reader"
                        ExtensionCapability.STREAM_RESOLUTION, ExtensionCapability.ANIME_PLAYBACK ->
                            if (!supportsAnime) "Ecosystem does not target Anime/Video playback" else "Requires stream manifest resolution"
                        ExtensionCapability.FILTERS ->
                            "Search filters are not exposed by this protocol"
                        ExtensionCapability.DOWNLOAD ->
                            if (supportsAnime && !supportsManga && !supportsNovel) {
                                "Streaming-only protocol; offline video muxing is not implemented"
                            } else {
                                "Offline download managed via source protocol"
                            }
                        else -> "Not applicable to ${descriptor.displayName}'s ${descriptor.runtimeType.label}"
                    }
                    CapabilitySupportState.NotApplicable(reason)
                }
                descriptor.compatibilityLevel == CompatibilityLevel.UNSUPPORTED ->
                    CapabilitySupportState.Unsupported("Direct binary execution prohibited on Android")
                descriptor.compatibilityLevel == CompatibilityLevel.NATIVE ->
                    CapabilitySupportState.Native("Native Kotlin/Compose implementation (${descriptor.sourceProtocol})")
                descriptor.compatibilityLevel == CompatibilityLevel.REMOTE ->
                    if (descriptor.requiresUserConfiguration) {
                        CapabilitySupportState.Native("Native HTTPS/OPDS protocol client (${descriptor.sourceProtocol}); requires user server/feed URL")
                    } else {
                        CapabilitySupportState.Native("Direct official HTTPS REST client (${descriptor.sourceProtocol})")
                    }
                descriptor.compatibilityLevel == CompatibilityLevel.BRIDGED ->
                    CapabilitySupportState.Bridged(
                        mechanism = descriptor.executionBoundaryNote,
                        requiresBridgeConfig = descriptor.requiresUserConfiguration,
                    )
                else ->
                    CapabilitySupportState.Unsupported("Unsupported execution model")
            }
        }
    }

    fun resolveStage(
        adapter: AkariUniversalEcosystemContract,
        config: EcosystemRuntimeConfig,
        health: EcosystemHealthSnapshot?,
    ): EcosystemCompatibilityStage {
        val descriptor = adapter.descriptor
        if (descriptor.compatibilityLevel == CompatibilityLevel.UNSUPPORTED) {
            return EcosystemCompatibilityStage.UNSUPPORTED
        }
        if (adapter.capabilityMatrix.values.any { it is CapabilitySupportState.Unsupported }) {
            return EcosystemCompatibilityStage.UNSUPPORTED
        }
        if (adapter.capabilityMatrix.values.any { it is CapabilitySupportState.Blocked }) {
            return EcosystemCompatibilityStage.BLOCKED
        }

        val error = health?.lastError
        val evidence = health?.verificationEvidence
        if (!error.isNullOrBlank() || (evidence != null && evidence.failedChecks.isNotEmpty())) {
            val lower = (error ?: evidence?.lastError.orEmpty()).lowercase()
            return when {
                lower.contains("blocked") || lower.contains("prohibited") -> EcosystemCompatibilityStage.BLOCKED
                else -> EcosystemCompatibilityStage.NETWORK_UNAVAILABLE
            }
        }

        val liveVerified = evidence?.passedChecks?.any { it.startsWith("LIVE_INTEGRATION:") } == true

        if (evidence != null) {
            if (descriptor.ecosystem == ExtensionEcosystem.WEB_API && !config.hasConfiguredEndpoint) {
                return EcosystemCompatibilityStage.PARTIAL
            }
            if (descriptor.requiresUserConfiguration && !config.hasConfiguredEndpoint) {
                return EcosystemCompatibilityStage.CONFIGURATION_REQUIRED
            }
            if (liveVerified && evidence.failedChecks.isEmpty()) {
                return if (descriptor.compatibilityLevel == CompatibilityLevel.BRIDGED) {
                    EcosystemCompatibilityStage.BRIDGED_FULL
                } else {
                    EcosystemCompatibilityStage.NATIVE_FULL
                }
            }
            if (evidence.skippedChecks.isNotEmpty()) {
                return EcosystemCompatibilityStage.PARTIAL
            }
        }

        return when {
            health?.initialized == true && descriptor.requiresUserConfiguration && !config.hasConfiguredEndpoint ->
                EcosystemCompatibilityStage.CONFIGURATION_REQUIRED
            health?.initialized == true ->
                EcosystemCompatibilityStage.RUNTIME_AVAILABLE
            (health?.installedCount ?: 0) > 0 ->
                EcosystemCompatibilityStage.INSTALLABLE
            (health?.catalogCount ?: 0) > 0 ->
                EcosystemCompatibilityStage.CATALOG_AVAILABLE
            else ->
                EcosystemCompatibilityStage.REGISTERED_ONLY
        }
    }
}
