package com.akari.reader.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class ExtensionPermission(val riskLabel: String) {
    NETWORK_HTTPS("HTTPS network requests to declared base URL"),
    READ_LOCAL_DOCUMENT("Read user-selected local files via Storage Access Framework"),
    AI_TRANSLATION_BRIDGE("Send selected text or page excerpts to active AI provider"),
}

@Serializable
data class ExtensionManifest(
    val id: String,
    val name: String,
    val version: String,
    val author: String = "Community",
    val description: String,
    val mediaTypes: List<MediaType>,
    val baseUrl: String,
    val searchPath: String = "/search?q={query}",
    val permissions: List<ExtensionPermission> = listOf(ExtensionPermission.NETWORK_HTTPS),
    val isAiGenerated: Boolean = false,
)

data class ExtensionValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList(),
    val warnings: List<String> = emptyList(),
    val manifest: ExtensionManifest? = null,
)
