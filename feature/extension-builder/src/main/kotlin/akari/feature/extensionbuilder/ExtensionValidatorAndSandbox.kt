package akari.feature.extensionbuilder

import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.media.EcosystemCompatibilityLevel
import akari.core.media.ExtensionManifest
import akari.core.media.RuntimeCapabilityLevel
import akari.core.media.RuntimeKind
import org.jsoup.Jsoup
import java.security.MessageDigest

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

data class BuildStageStatus(
    val stageName: String,
    val passed: Boolean,
    val detail: String,
)

data class FullBuildValidationReport(
    val allPassed: Boolean,
    val stages: List<BuildStageStatus>,
    val securityReport: ExtensionValidationReport,
    val sandboxResult: SandboxTestResult,
    val checksumSha256: String,
)

object ExtensionSecurityValidator {

    val ALLOWED_ECOSYSTEMS: Set<String>
        get() = (EcosystemRegistry.allEcosystems + EcosystemRegistry.builtInPresets).map { it.id }.toSet()

    val ALLOWED_PERMISSIONS: Set<String> = ExtensionPermissionManager.ALL_ALLOWED_PERMISSIONS

    private val FORBIDDEN_PATTERNS = listOf(
        "DexClassLoader" to "Dynamic class loading (.dex) is strictly prohibited.",
        "PathClassLoader" to "Dynamic class loading is strictly prohibited.",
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
        if (manifest.mediaTypes.isEmpty()) {
            errors += "Select at least one content type (Manga, Novel, or Anime)."
        }
        val eco = EcosystemRegistry.findById(manifest.ecosystem)
        if (eco == null) {
            errors += "Unsupported ecosystem '${manifest.ecosystem}'."
        } else {
            if (eco.compatibilityLevel == EcosystemCompatibilityLevel.UNSUPPORTED) {
                errors += "Ecosystem '${eco.name}' is unsupported for direct execution."
            }
            if (eco.runtimeKind == RuntimeKind.APK_METADATA_INSPECTOR) {
                warnings += "${eco.name} uses APK DEX format; convert source to AKARI_JS/AKARI_DOM or connect Suwayomi-Server for execution."
            } else if (eco.runtimeKind == RuntimeKind.WASM_SANDBOX_BRIDGE || manifest.runtimeId == "wasm_sandbox_bridge") {
                warnings += "WASM runtime is validation-only; in-app WASI/Aidoku execution is not supported."
            }
        }

        val allowLan = ExtensionPermissionManager.PERM_COMPANION_LAN in manifest.permissions &&
            (eco?.requiresCompanionServer == true)
        when (val urlCheck = NetworkSecurityUtils.validatePublicHttpsUrl(manifest.baseUrl, allowPrivateLanForSelfHosted = allowLan)) {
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
            val selectorRegex = Regex("""(?:listSelector|chapterSelector|titleSelector|detailSelector|contentSelector)\s*[:=]\s*['"]([^'"]+)['"]""")
            val selectors = (
                listOf(manifest.listSelector, manifest.titleSelector, manifest.chapterSelector, manifest.contentSelector) +
                    selectorRegex.findAll(manifest.scriptBody).map { it.groupValues[1] }.toList()
                )
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()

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

    /**
     * 4-stage validation gate for AI Extension Builder before installation is permitted.
     */
    fun runFourStageValidation(
        manifest: ExtensionManifest,
        sampleHtml: String,
    ): FullBuildValidationReport {
        val stages = mutableListOf<BuildStageStatus>()

        val security = validate(manifest)
        stages += BuildStageStatus(
            stageName = "1. Manifest & Security Policy",
            passed = security.isValid,
            detail = if (security.isValid) "Schema v${manifest.schemaVersion} valid (${manifest.mediaTypes.joinToString()})"
            else security.errors.joinToString("; "),
        )

        val runtimeDesc = ExtensionRuntimeRegistry.findById(manifest.runtimeId)
        val eco = EcosystemRegistry.findById(manifest.ecosystem)
        val runtimeMatchesEco = eco != null &&
            runtimeDesc != null &&
            ExtensionCompatibilityResolver.isRuntimeAllowedForEcosystem(eco, runtimeDesc)
        val runtimeCapabilityOk = runtimeDesc != null &&
            (runtimeDesc.capabilityLevel == RuntimeCapabilityLevel.FULL_EXECUTION ||
                runtimeDesc.capabilityLevel == RuntimeCapabilityLevel.LIMITED_BRIDGE)
        val ecoEligible = eco != null &&
            eco.extensionFormat != akari.core.media.ExtensionFormat.APK_MODULE &&
            eco.extensionFormat != akari.core.media.ExtensionFormat.WASM_MODULE &&
            eco.compatibilityLevel in setOf(
                EcosystemCompatibilityLevel.RUNTIME_AVAILABLE,
                EcosystemCompatibilityLevel.INSTALLABLE,
                EcosystemCompatibilityLevel.EXECUTION_VERIFIED,
                EcosystemCompatibilityLevel.FULLY_COMPATIBLE,
            )
        val runtimeOk = runtimeMatchesEco && runtimeCapabilityOk && ecoEligible
        stages += BuildStageStatus(
            stageName = "2. Runtime Compatibility",
            passed = runtimeOk,
            detail = when {
                runtimeOk -> "Bound to ${runtimeDesc!!.name} (${runtimeDesc.memoryLimitMb}MB cap)"
                runtimeDesc?.capabilityLevel == RuntimeCapabilityLevel.VALIDATION_ONLY ->
                    "Runtime '${runtimeDesc.name}' is validation-only and cannot execute generated extensions."
                runtimeDesc?.capabilityLevel == RuntimeCapabilityLevel.CATALOG_ONLY ->
                    "Runtime '${runtimeDesc.name}' is catalog-only and cannot execute extensions."
                eco?.runtimeKind == RuntimeKind.APK_METADATA_INSPECTOR ->
                    "APK DEX execution is disabled; use AKARI_JS, AKARI_DOM, or Suwayomi."
                eco != null && runtimeDesc != null && !runtimeMatchesEco ->
                    "Runtime '${runtimeDesc.id}' does not match ecosystem '${eco.name}' mapping '${eco.runtimeId}'."
                eco != null && !ecoEligible ->
                    "Ecosystem '${eco.name}' (${eco.compatibilityLevel.name}) requires AKARI_JS/AKARI_DOM adaptation."
                else -> "Incompatible or unmapped runtime '${manifest.runtimeId}'."
            },
        )

        val sandbox = runSandboxDryTest(manifest, sampleHtml)
        stages += BuildStageStatus(
            stageName = "3. Sandbox Execution",
            passed = sandbox.passed,
            detail = if (sandbox.passed) "Completed in ${sandbox.executionMs}ms (${sandbox.extractedPreview.size} items)"
            else sandbox.errorMessage ?: "Sandbox execution failed.",
        )

        val doc = runCatching { Jsoup.parse(sampleHtml, manifest.baseUrl) }.getOrNull()
        val listHits = doc?.select(manifest.listSelector.ifBlank { "article, a" })?.size ?: 0
        val titleHits = doc?.select(manifest.titleSelector.ifBlank { "h1, h2, title" })?.size ?: 0
        val chapterHits = doc?.select(manifest.chapterSelector.ifBlank { "a[href]" })?.size ?: 0
        val contentHits = doc?.select(manifest.contentSelector.ifBlank { "p, img, video" })?.size ?: 0
        val e2eOk = security.isValid && sandbox.passed && (listHits + titleHits + chapterHits + contentHits > 0)
        stages += BuildStageStatus(
            stageName = "4. Search, Detail, Chapter & Content Extraction",
            passed = e2eOk,
            detail = if (e2eOk) {
                "List=$listHits · Title=$titleHits · Chapters=$chapterHits · Content=$contentHits"
            } else {
                "Selectors matched 0 elements on analyzed HTML; refine CSS selectors before installing."
            },
        )

        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${manifest.id}:${manifest.version}:${manifest.scriptBody}".toByteArray())
            .joinToString("") { "%02x".format(it) }

        return FullBuildValidationReport(
            allPassed = stages.all { it.passed },
            stages = stages,
            securityReport = security,
            sandboxResult = sandbox,
            checksumSha256 = digest,
        )
    }
}
