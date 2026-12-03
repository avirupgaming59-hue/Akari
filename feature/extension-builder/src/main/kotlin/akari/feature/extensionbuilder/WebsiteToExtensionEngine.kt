package akari.feature.extensionbuilder

import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.ExtensionVersionRepository
import akari.core.database.WebsiteAnalysisRepository
import akari.core.media.ExtensionManifest
import akari.core.media.ExtensionVersionRecord
import akari.core.media.MediaType
import akari.core.media.W2EAnalysisRecord
import akari.core.media.W2EStageResult
import akari.core.media.W2EStageStatus
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.AITaskType
import akari.feature.webintelligence.WebIntelligenceAnalyzer
import akari.feature.webintelligence.WebStructureReport
import akari.feature.webintelligence.WebViewCompatibilityEngine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class W2EGenerationResult(
    val manifest: ExtensionManifest,
    val stages: List<W2EStageResult>,
    val webReport: WebStructureReport,
    val validationReport: FullBuildValidationReport,
    val analysisRecord: W2EAnalysisRecord,
    val exportedZipFile: File?,
    val requiresExplicitApproval: Boolean = true,
)

/**
 * 19-Step AI-Assisted Website-to-Extension (W2E) Pipeline.
 * Never auto-enables or installs extensions without explicit user confirmation via [approveAndInstall].
 */
class WebsiteToExtensionEngine(
    private val runtimeManager: ExtensionRuntimeManager,
    private val webAnalyzer: WebIntelligenceAnalyzer,
    private val webViewEngine: WebViewCompatibilityEngine,
    private val aiEngine: AIExecutionEngine,
    private val websiteAnalysisRepository: WebsiteAnalysisRepository,
    private val extensionVersionRepository: ExtensionVersionRepository,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    suspend fun generateExtension(
        targetUrl: String,
        preferredName: String? = null,
        mediaTypes: List<MediaType> = listOf(MediaType.MANGA),
        allowWebViewFallback: Boolean = true,
        sampleHtmlOverride: String? = null,
        onStageProgress: ((List<W2EStageResult>) -> Unit)? = null,
    ): Result<W2EGenerationResult> {
        val stages = MutableList(19) { idx ->
            W2EStageResult(
                stepNumber = idx + 1,
                name = STAGE_TITLES[idx],
                status = W2EStageStatus.PENDING,
            )
        }
        fun record(step: Int, status: W2EStageStatus, detail: String) {
            stages[step - 1] = W2EStageResult(step, STAGE_TITLES[step - 1], status, detail)
            onStageProgress?.invoke(stages.toList())
        }

        // Step 1: URL Normalization & SSRF Gate
        val urlCheck = NetworkSecurityUtils.validatePublicHttpsUrl(targetUrl, allowPrivateLanForSelfHosted = false)
        val validUrl = when (urlCheck) {
            is UrlValidationResult.Valid -> {
                record(1, W2EStageStatus.PASSED, "Normalized HTTPS URL: ${urlCheck.normalizedUrl}")
                urlCheck.normalizedUrl
            }
            is UrlValidationResult.Rejected -> {
                record(1, W2EStageStatus.FAILED, urlCheck.reason)
                return Result.failure(SecurityException(urlCheck.reason))
            }
        }
        val domain = runCatching { URI(validUrl).host?.lowercase().orEmpty() }.getOrDefault("example.org")

        // Step 2: Robots & Boundary Pre-Check
        record(2, W2EStageStatus.RUNNING, "Inspecting robots & access boundaries")

        // Step 3: Native Bounded HTTP Fetch (or supplied sample HTML)
        val probeManifest = ExtensionManifest(
            id = "w2e_probe_${domain.replace('.', '_')}",
            name = "W2E Probe",
            version = "1.0.0",
            ecosystem = "AKARI_JS",
            mediaTypes = mediaTypes.ifEmpty { listOf(MediaType.MANGA) },
            baseUrl = validUrl,
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_DOM_EXTRACT),
            isApprovedByUser = true,
        )

        var activeHtml = sampleHtmlOverride?.takeIf { it.isNotBlank() }
        if (activeHtml != null) {
            record(3, W2EStageStatus.PASSED, "Using provided DOM HTML (${activeHtml.length} chars)")
        } else {
            val fetched = runCatching { runtimeManager.sandbox.fetchBoundedText(probeManifest, validUrl) }
            if (fetched.isSuccess && fetched.getOrThrow().isNotBlank()) {
                activeHtml = fetched.getOrThrow()
                record(3, W2EStageStatus.PASSED, "Fetched ${activeHtml.length} bytes via bounded HTTPS client")
            } else {
                record(3, W2EStageStatus.FALLBACK, "Native fetch unavailable: ${fetched.exceptionOrNull()?.localizedMessage ?: "empty"}")
            }
        }

        var report = webAnalyzer.analyzeHtml(validUrl, activeHtml ?: "<html><body></body></html>")
        if (report.hasAuthOrCaptchaBoundary) {
            record(2, W2EStageStatus.FAILED, report.boundaryReason ?: "Auth/CAPTCHA boundary detected")
            return Result.failure(SecurityException(report.boundaryReason ?: "Auth or CAPTCHA boundary detected."))
        } else {
            record(2, W2EStageStatus.PASSED, "Robots: ${report.robotsPolicy}")
        }

        // Step 4: SPA Hydration & JS Runtime Detection
        record(
            4,
            if (report.isSpaOrHydrated) W2EStageStatus.FALLBACK else W2EStageStatus.PASSED,
            if (report.isSpaOrHydrated) "Signals: ${report.hydrationSignals.joinToString()}" else "Static HTML DOM sufficient",
        )

        // Step 5: Controlled WebView Compatibility DOM Fallback
        var usedWebView = false
        if ((report.requiresWebViewFallback || activeHtml.isNullOrBlank()) && allowWebViewFallback) {
            val wvRes = webViewEngine.fetchDomWithWebView(validUrl, allowPrivateLan = false, scrollForLazyImages = true)
            if (wvRes.isSuccess) {
                val snap = wvRes.getOrThrow()
                activeHtml = snap.html
                usedWebView = true
                report = webAnalyzer.analyzeHtml(snap.finalUrl, snap.html)
                record(5, W2EStageStatus.FALLBACK, "WebView hydrated DOM captured (${snap.imageUrls.size} images)")
            } else {
                record(5, W2EStageStatus.SKIPPED, "WebView fallback skipped/failed: ${wvRes.exceptionOrNull()?.localizedMessage}")
            }
        } else {
            record(5, W2EStageStatus.SKIPPED, "WebView fallback not required")
        }

        val finalHtml = activeHtml ?: "<html><body><article><h1>${report.title}</h1></article></body></html>"

        // Step 6: Language & Charset Detection
        record(6, W2EStageStatus.PASSED, "Detected language='${report.detectedLanguage}'")

        // Step 7: Structural Fingerprinting & Layout Diff
        val prevRecord = runCatching { websiteAnalysisRepository.getLatestForDomain(domain) }.getOrNull()
        val diffNote = if (prevRecord != null) {
            "Fingerprint=${report.structureFingerprint} (previous domain scan present)"
        } else {
            "Fingerprint=${report.structureFingerprint}"
        }
        record(7, W2EStageStatus.PASSED, diffNote)

        // Step 8-12: Selector Discovery
        val listSelector = report.recommendedListSelector
        record(8, W2EStageStatus.PASSED, "List: $listSelector")
        val titleSelector = report.recommendedTitleSelector
        val coverSelector = report.recommendedCoverSelector
        record(9, W2EStageStatus.PASSED, "Title: $titleSelector · Cover: $coverSelector")
        val detailSelector = "meta[name=description], .description, .summary, p"
        record(10, W2EStageStatus.PASSED, "Detail: $detailSelector")
        val chapterSelector = report.recommendedChapterSelector
        record(11, W2EStageStatus.PASSED, "Chapter: $chapterSelector")
        val contentSelector = report.recommendedPageImageSelector
        record(12, W2EStageStatus.PASSED, "Reader pages: $contentSelector")

        // Step 13: API / JSON Endpoint Discovery
        record(
            13,
            if (report.detectedApiEndpoints.isNotEmpty()) W2EStageStatus.PASSED else W2EStageStatus.SKIPPED,
            if (report.detectedApiEndpoints.isNotEmpty()) {
                "Found ${report.detectedApiEndpoints.size} endpoint(s)"
            } else {
                "No embedded JSON/GraphQL endpoints detected"
            },
        )

        // Step 14: AI Parser Strategy Synthesis
        val safeName = (preferredName?.trim()?.takeIf { it.isNotBlank() })
            ?: domain.removePrefix("www.").substringBefore('.')
                .replaceFirstChar { it.uppercase() }
                .plus(" W2E")
        val safeId = "w2e_${domain.replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "source" }}"
        var aiScriptOutput = ""
        val aiPrompt = "Create an AKARI QuickJS akariSource config object for $validUrl (name='$safeName', id='$safeId', listSelector='$listSelector', titleSelector='$titleSelector', chapterSelector='$chapterSelector', contentSelector='$contentSelector'). Keep strictly declarative without eval or filesystem calls."
        runCatching {
            aiEngine.execute(AIRequest(AITaskType.EXTENSION_BUILD, aiPrompt)).collect { ev ->
                if (ev is AIStreamEvent.Completed) aiScriptOutput = ev.finalText
            }
        }
        val aiUseful = aiScriptOutput.contains("akariSource") && !aiScriptOutput.contains("eval(")
        record(
            14,
            if (aiUseful) W2EStageStatus.PASSED else W2EStageStatus.FALLBACK,
            if (aiUseful) "AI synthesized akariSource parser strategy" else "Used deterministic selector template",
        )

        // Step 15: Manifest Assembly (QuickJS)
        val deterministicScript = buildQuickJsScript(
            id = safeId,
            listSelector = listSelector,
            titleSelector = titleSelector,
            chapterSelector = chapterSelector,
            contentSelector = contentSelector,
        )
        val scriptBody = if (aiUseful && aiScriptOutput.length <= 20_000) aiScriptOutput else deterministicScript
        val stagedManifest = ExtensionManifest(
            id = safeId,
            name = safeName,
            version = "1.0.0",
            ecosystem = "AKARI_JS",
            mediaTypes = mediaTypes.ifEmpty { listOf(MediaType.MANGA) },
            baseUrl = validUrl,
            permissions = listOf(
                ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS,
                ExtensionPermissionManager.PERM_DOM_EXTRACT,
            ),
            scriptBody = scriptBody,
            isEnabled = false,
            isApprovedByUser = false,
            healthStatus = "PENDING_APPROVAL",
            runtimeId = "quickjs_sandbox",
            installSource = "W2E_STUDIO",
            listSelector = listSelector,
            titleSelector = titleSelector,
            coverSelector = coverSelector,
            detailSelector = detailSelector,
            chapterSelector = chapterSelector,
            contentSelector = contentSelector,
        )
        record(15, W2EStageStatus.PASSED, "Assembled QuickJS manifest '${stagedManifest.id}'")

        // Step 16: Security Policy Check
        val secReport = ExtensionSecurityValidator.validate(stagedManifest)
        if (!secReport.isValid) {
            record(16, W2EStageStatus.FAILED, secReport.errors.joinToString("; "))
            return Result.failure(SecurityException(secReport.errors.joinToString("; ")))
        }
        record(16, W2EStageStatus.PASSED, "Security & SSRF validation passed")

        // Step 17: 4-Stage Sandbox Dry-Run
        val validationReport = ExtensionSecurityValidator.runFourStageValidation(stagedManifest, finalHtml)
        record(
            17,
            if (validationReport.allPassed) W2EStageStatus.PASSED else W2EStageStatus.FAILED,
            validationReport.stages.joinToString(" | ") { "${it.stageName}=${it.passed}" },
        )

        val finalManifest = stagedManifest.copy(
            checksumSha256 = validationReport.checksumSha256,
            validationReportSummary = validationReport.stages.joinToString(" | ") { "${it.stageName}=${it.passed}" },
            healthStatus = if (validationReport.allPassed) "STAGED_VERIFIED" else "DRAFT",
        )

        // Step 18: Portable .akari ZIP Export
        val exportedZip = runCatching {
            exportAkariPackageZip(finalManifest, stages)
        }.getOrNull()
        record(
            18,
            if (exportedZip != null) W2EStageStatus.PASSED else W2EStageStatus.SKIPPED,
            exportedZip?.let { "Exported ${it.name}" } ?: "Package export skipped",
        )

        // Step 19: Persist Analysis Record + Gate User Approval
        val analysisRecord = W2EAnalysisRecord(
            id = UUID.randomUUID().toString(),
            targetUrl = validUrl,
            domain = domain,
            mediaType = mediaTypes.firstOrNull() ?: MediaType.MANGA,
            detectedLanguage = report.detectedLanguage,
            structureSummary = "${report.classification.name} · ${report.selectorCandidates.size} selectors",
            requiresWebViewFallback = usedWebView || report.requiresWebViewFallback,
            detectedApiEndpoints = report.detectedApiEndpoints,
            recommendedSelectorsJson = json.encodeToString(
                mapOf(
                    "list" to listSelector,
                    "title" to titleSelector,
                    "cover" to coverSelector,
                    "detail" to detailSelector,
                    "chapter" to chapterSelector,
                    "content" to contentSelector,
                ),
            ),
            confidenceScore = if (validationReport.allPassed) 0.92f else 0.55f,
            stagesSummary = stages.joinToString(";") { "${it.stepNumber}:${it.status.name}" },
            generatedExtensionId = finalManifest.id,
        )
        runCatching { websiteAnalysisRepository.save(analysisRecord) }
        record(19, W2EStageStatus.PASSED, "Awaiting explicit user approval before installation")

        return Result.success(
            W2EGenerationResult(
                manifest = finalManifest,
                stages = stages.toList(),
                webReport = report,
                validationReport = validationReport,
                analysisRecord = analysisRecord,
                exportedZipFile = exportedZip,
                requiresExplicitApproval = true,
            ),
        )
    }

    suspend fun approveAndInstall(
        result: W2EGenerationResult,
        userApproved: Boolean,
    ): Result<ExtensionManifest> {
        if (!userApproved) {
            return Result.failure(SecurityException("Explicit user approval is required before installing W2E extension."))
        }
        if (!result.validationReport.allPassed) {
            return Result.failure(IllegalStateException("All 4 sandbox validation stages must pass before installation."))
        }

        val approvedManifest = result.manifest.copy(
            isApprovedByUser = true,
            isEnabled = true,
            healthStatus = "HEALTHY",
        )
        runtimeManager.seedRequiredRuntimes()
        val installRes = runtimeManager.lifecycleManager.installOrUpdate(
            manifest = approvedManifest,
            packageFiles = mapOf(
                "manifest.json" to json.encodeToString(approvedManifest).toByteArray(Charsets.UTF_8),
                "source.js" to approvedManifest.scriptBody.toByteArray(Charsets.UTF_8),
            ),
        )
        if (installRes.isSuccess) {
            runCatching {
                extensionVersionRepository.recordVersion(
                    ExtensionVersionRecord(
                        id = "${approvedManifest.id}_${approvedManifest.version}_${System.currentTimeMillis()}",
                        extensionId = approvedManifest.id,
                        version = approvedManifest.version,
                        checksumSha256 = approvedManifest.checksumSha256,
                        changelog = "Generated via 19-Step W2E Studio (${result.analysisRecord.domain})",
                        manifestJson = json.encodeToString(approvedManifest),
                        packageZipPath = result.exportedZipFile?.absolutePath,
                    ),
                )
            }
        }
        return installRes.map { approvedManifest }
    }

    fun exportAkariPackageZip(manifest: ExtensionManifest, stages: List<W2EStageResult>): File {
        val exportDir = File(runtimeManager.appContext.filesDir, "akari_w2e_packages").apply { mkdirs() }
        val outFile = File(exportDir, "${manifest.id}_v${manifest.version}.akari")
        val manifestBytes = json.encodeToString(manifest).toByteArray(Charsets.UTF_8)
        val scriptBytes = manifest.scriptBody.toByteArray(Charsets.UTF_8)
        val stageBytes = json.encodeToString(stages).toByteArray(Charsets.UTF_8)

        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("manifest.json"))
            zos.write(manifestBytes)
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("source.js"))
            zos.write(scriptBytes)
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("w2e_stages.json"))
            zos.write(stageBytes)
            zos.closeEntry()
        }
        val bytes = baos.toByteArray()
        outFile.writeBytes(bytes)
        return outFile
    }

    private fun buildQuickJsScript(
        id: String,
        listSelector: String,
        titleSelector: String,
        chapterSelector: String,
        contentSelector: String,
    ): String {
        val qId = org.json.JSONObject.quote(id)
        val qList = org.json.JSONObject.quote(listSelector)
        val qTitle = org.json.JSONObject.quote(titleSelector)
        val qChap = org.json.JSONObject.quote(chapterSelector)
        val qContent = org.json.JSONObject.quote(contentSelector)
        return """
            // AKARI 19-Step W2E Sandboxed Source
            const akariSource = {
              id: $qId,
              listSelector: $qList,
              titleSelector: $qTitle,
              chapterSelector: $qChap,
              contentSelector: $qContent,
              parseSearch: function(query) {
                return akariDom.selectItems(this.listSelector, this.titleSelector, "a[href]", "img[src], img[data-src]", "p");
              }
            };
        """.trimIndent()
    }

    companion object {
        val STAGE_TITLES = listOf(
            "1. HTTPS & SSRF URL Check",
            "2. Robots & Boundary Gate",
            "3. Native Bounded HTTP Fetch",
            "4. SPA Hydration Detection",
            "5. WebView DOM Fallback",
            "6. Language & Charset Probe",
            "7. Structure Fingerprint Diff",
            "8. Series Card Selector Probe",
            "9. Title & Cover Selector Probe",
            "10. Synopsis Selector Probe",
            "11. Chapter Link Selector Probe",
            "12. Page Image Selector Probe",
            "13. API / JSON Endpoint Scan",
            "14. AI Parser Strategy Build",
            "15. QuickJS Manifest Assembly",
            "16. Security Policy Audit",
            "17. 4-Stage Sandbox Dry-Run",
            "18. Export .akari ZIP Bundle",
            "19. Stage & Approval Gate",
        )
    }
}
