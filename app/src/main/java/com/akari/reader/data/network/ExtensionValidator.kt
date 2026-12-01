package com.akari.reader.data.network

import com.akari.reader.core.model.ExtensionManifest
import com.akari.reader.core.model.ExtensionValidationResult
import kotlinx.serialization.json.Json

object ExtensionValidator {

    private val json = Json { ignoreUnknownKeys = true }

    private val prohibitedCodeMarkers = listOf(
        ".dex",
        ".jar",
        ".so",
        ".apk",
        "dexclassloader",
        "runtime.getruntime",
        "<script",
        "javascript:",
        "eval(",
    )

    fun validateJson(rawJson: String): ExtensionValidationResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return ExtensionValidationResult(isValid = false, errors = listOf("Manifest JSON is empty."))
        }

        val lowered = trimmed.lowercase()
        val foundProhibited = prohibitedCodeMarkers.filter { lowered.contains(it) }
        if (foundProhibited.isNotEmpty()) {
            return ExtensionValidationResult(
                isValid = false,
                errors = listOf(
                    "Rejected untrusted payload containing prohibited executable/script markers: ${foundProhibited.joinToString(", ")}",
                ),
            )
        }

        val manifest = try {
            json.decodeFromString<ExtensionManifest>(trimmed)
        } catch (e: Exception) {
            return ExtensionValidationResult(
                isValid = false,
                errors = listOf("Invalid extension manifest schema: ${e.localizedMessage ?: "parse error"}"),
            )
        }

        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()

        if (manifest.id.isBlank() || !manifest.id.matches(Regex("^[a-zA-Z0-9._-]{3,64}$"))) {
            errors.add("Extension id must be 3-64 safe alphanumeric/dot/dash/underscore characters.")
        }
        if (manifest.name.isBlank()) {
            errors.add("Extension name is required.")
        }
        if (manifest.version.isBlank()) {
            errors.add("Extension version is required.")
        }
        if (manifest.mediaTypes.isEmpty()) {
            errors.add("At least one media type (MANGA, NOVEL, or ANIME) must be declared.")
        }
        if (!manifest.baseUrl.startsWith("https://", ignoreCase = true)) {
            errors.add("Extension baseUrl must use HTTPS for transport security.")
        }
        if (manifest.isAiGenerated) {
            warnings.add("AI-authored manifest: verify endpoints and permissions before approving.")
        }
        if (manifest.permissions.isEmpty()) {
            warnings.add("No explicit permissions declared; adapter runs in read-only metadata mode.")
        }

        return ExtensionValidationResult(
            isValid = errors.isEmpty(),
            errors = errors,
            warnings = warnings,
            manifest = if (errors.isEmpty()) manifest else null,
        )
    }
}
