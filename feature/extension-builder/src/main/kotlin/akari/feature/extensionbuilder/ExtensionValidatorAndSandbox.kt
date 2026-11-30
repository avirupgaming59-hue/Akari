package akari.feature.extensionbuilder

import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.media.ExtensionManifest
import org.jsoup.Jsoup

data class ExtensionValidationReport(
    val isValid: Boolean,
    val errors: List<String>,
    val warnings: List<String>,
    val grantedPermissions: List<String>,
)

data class SandboxTestResult(
    val passed: Boolean,
    val executionMs: Long,
    val extractedPreview: List<String>,
    val errorMessage: String? = null,
)

object ExtensionSecurityValidator {

    val ALLOWED_ECOSYSTEMS = setOf("AKARI_JS", "MANGAYOMI_JSON", "LNREADER_PLUGIN", "SEANIME_MANIFEST")
    val ALLOWED_PERMISSIONS = setOf("NETWORK_PUBLIC_HTTPS", "DOM_EXTRACT", "MEDIA_METADATA")

    private val FORBIDDEN_PATTERNS = listOf(
        "DexClassLoader" to "Dynamic class loading (.dex) is strictly prohibited.",
        "Runtime.getRuntime" to "Arbitrary shell execution is prohibited.",
        "ProcessBuilder" to "Process spawning is prohibited.",
        "System.load" to "Native library loading is prohibited.",
        "eval(" to "Dynamic eval() execution is blocked in sandbox.",
        "Function(" to "Dynamic Function() constructor is blocked in sandbox.",
        "file://" to "Local filesystem URI access is prohibited.",
        "KeyStore" to "Credential/Keystore access is prohibited.",
        "akari_encrypted_vault" to "Private vault access is prohibited.",
    )

    fun validate(manifest: ExtensionManifest): ExtensionValidationReport {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()

        if (manifest.id.isBlank() || !manifest.id.matches(Regex("^[a-z0-9._-]+$"))) {
            errors += "Extension ID must be lowercase alphanumeric/dot/underscore/dash."
        }
        if (manifest.name.isBlank()) {
            errors += "Extension name is required."
        }
        if (manifest.ecosystem !in ALLOWED_ECOSYSTEMS) {
            errors += "Unsupported ecosystem '${manifest.ecosystem}'. Allowed: $ALLOWED_ECOSYSTEMS"
        }

        when (val urlCheck = NetworkSecurityUtils.validatePublicHttpsUrl(manifest.baseUrl)) {
            is UrlValidationResult.Valid -> Unit
            is UrlValidationResult.Rejected -> errors += "Base URL rejected: ${urlCheck.reason}"
        }

        val unknownPerms = manifest.permissions.filter { it !in ALLOWED_PERMISSIONS }
        if (unknownPerms.isNotEmpty()) {
            errors += "Undeclared or restricted permissions requested: ${unknownPerms.joinToString()}"
        }
        if (manifest.permissions.isEmpty()) {
            warnings += "No permissions declared; sandbox will deny network/DOM capabilities."
        }

        for ((token, message) in FORBIDDEN_PATTERNS) {
            if (manifest.scriptBody.contains(token, ignoreCase = false)) {
                errors += "Security check failed: $message"
            }
        }

        if (manifest.scriptBody.length > 50_000) {
            errors += "Extension script exceeds 50 KB sandbox limit."
        }

        return ExtensionValidationReport(
            isValid = errors.isEmpty(),
            errors = errors,
            warnings = warnings,
            grantedPermissions = manifest.permissions.filter { it in ALLOWED_PERMISSIONS },
        )
    }

    /**
     * Executes declarative CSS selector extraction inside a non-privileged Jsoup sandbox.
     */
    fun runSandboxDryTest(manifest: ExtensionManifest, sampleHtml: String): SandboxTestResult {
        val start = System.currentTimeMillis()
        val validation = validate(manifest)
        if (!validation.isValid) {
            return SandboxTestResult(
                passed = false,
                executionMs = System.currentTimeMillis() - start,
                extractedPreview = emptyList(),
                errorMessage = validation.errors.firstOrNull(),
            )
        }

        return runCatching {
            val selectorRegex = Regex("""(?:listSelector|chapterSelector|titleSelector)\s*[:=]\s*['"]([^'"]+)['"]""")
            val selectors = selectorRegex.findAll(manifest.scriptBody).map { it.groupValues[1] }.toList()
            val doc = Jsoup.parse(sampleHtml, manifest.baseUrl)
            val hits = if (selectors.isEmpty()) {
                doc.select("a, h1, h2").take(5).map { "${it.tagName()}: ${it.text().take(60)}" }
            } else {
                selectors.flatMap { sel ->
                    doc.select(sel).take(4).map { "[$sel] -> ${it.text().ifBlank { it.attr("href") }.take(60)}" }
                }
            }
            SandboxTestResult(
                passed = true,
                executionMs = (System.currentTimeMillis() - start).coerceAtLeast(1L),
                extractedPreview = if (hits.isEmpty()) listOf("Sandbox ran cleanly (0 elements matched sample HTML).") else hits,
            )
        }.getOrElse { err ->
            SandboxTestResult(
                passed = false,
                executionMs = System.currentTimeMillis() - start,
                extractedPreview = emptyList(),
                errorMessage = err.localizedMessage ?: "Sandbox execution error",
            )
        }
    }
}
