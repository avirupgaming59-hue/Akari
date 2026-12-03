package akari.feature.extensionbuilder

import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import akari.core.database.ExtensionRepository
import akari.core.media.ChapterOrEpisode
import akari.core.media.ExtensionManifest
import akari.core.media.LibraryEntry
import akari.core.media.MangaChapterPageSpec
import akari.core.media.MangaPageFetchStatus
import akari.core.media.MediaType
import akari.core.media.RemoteChapterPageResolution
import akari.core.media.RemoteChapterPageResolver
import akari.feature.webintelligence.WebIntelligenceAnalyzer
import akari.feature.webintelligence.WebViewCompatibilityEngine
import org.jsoup.Jsoup

/**
 * Option C Hybrid Chapter Resolver:
 * 1. Tries native ExtensionExecutionEngine / bounded HTTP + Jsoup extraction first.
 * 2. Invokes controlled WebViewCompatibilityEngine DOM fallback only when forced or SPA hydration requires it.
 * 3. Validates every discovered image URL with SSRF/HTTPS policy before returning page specs.
 */
class AkariRemoteChapterResolver(
    private val extensionRepository: ExtensionRepository,
    private val runtimeManager: ExtensionRuntimeManager,
    private val analyzer: WebIntelligenceAnalyzer,
    private val webViewEngine: WebViewCompatibilityEngine,
) : RemoteChapterPageResolver {

    override suspend fun resolveChapterPages(
        libraryEntry: LibraryEntry,
        chapter: ChapterOrEpisode,
        forceWebViewFallback: Boolean,
    ): Result<RemoteChapterPageResolution> {
        val rawUrl = chapter.url?.trim().orEmpty()
        if (rawUrl.isBlank()) {
            return Result.failure(IllegalArgumentException("Remote chapter '${chapter.title}' has no URL."))
        }

        val installed = runCatching { extensionRepository.getById(libraryEntry.sourceId) }.getOrNull()
        val eco = installed?.let { EcosystemRegistry.findById(it.ecosystem) }
        val allowLan = installed != null &&
            ExtensionPermissionManager.PERM_COMPANION_LAN in installed.permissions &&
            (eco?.requiresCompanionServer == true)

        val urlCheck = NetworkSecurityUtils.validatePublicHttpsUrl(rawUrl, allowPrivateLanForSelfHosted = allowLan)
        val validChapterUrl = when (urlCheck) {
            is UrlValidationResult.Valid -> urlCheck.normalizedUrl
            is UrlValidationResult.Rejected -> return Result.failure(SecurityException(urlCheck.reason))
        }

        val effectiveManifest = installed ?: ExtensionManifest(
            id = libraryEntry.sourceId.ifBlank { "akari_dom_fallback" },
            name = "Remote Source",
            version = "1.0.0",
            ecosystem = "AKARI_DOM",
            mediaTypes = listOf(MediaType.MANGA),
            baseUrl = validChapterUrl,
            permissions = listOf(
                ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS,
                ExtensionPermissionManager.PERM_DOM_EXTRACT,
            ),
            runtimeId = "declarative_jsoup",
            contentSelector = "img.page, .reader img, #readerarea img, .reading-content img, img[data-src], img[src]",
            isApprovedByUser = true,
            isEnabled = true,
        )

        var usedWebView = false
        val imageUrls = linkedSetOf<String>()
        var diagnostic = ""

        if (!forceWebViewFallback) {
            // Try registered extension runtime execution first when runnable
            if (installed != null) {
                val compat = runtimeManager.compatibilityResolver.resolve(installed)
                if (compat.isRunnable) {
                    val runtimeHits = runtimeManager.executionEngine.loadContentPreview(installed, validChapterUrl)
                        .getOrDefault(emptyList())
                        .filter { candidate ->
                            NetworkSecurityUtils.validatePublicHttpsUrl(
                                candidate,
                                allowPrivateLanForSelfHosted = allowLan,
                            ) is UrlValidationResult.Valid && looksLikeImageOrDirectUrl(candidate)
                        }
                    imageUrls += runtimeHits
                    if (imageUrls.isNotEmpty()) {
                        diagnostic = "Resolved ${imageUrls.size} pages via ${installed.runtimeId}."
                    }
                }
            }

            // Bounded HTTP + Jsoup extraction if runtime returned none
            if (imageUrls.isEmpty()) {
                val hybridRes = webViewEngine.fetchHybridHtml(
                    url = validChapterUrl,
                    nativeFetcher = { target ->
                        runtimeManager.sandbox.fetchBoundedText(
                            manifest = effectiveManifest.copy(isApprovedByUser = true),
                            url = target,
                            allowPrivateLan = allowLan,
                        )
                    },
                    forceWebViewFallback = false,
                    allowPrivateLan = allowLan,
                )
                if (hybridRes.isSuccess) {
                    val hybrid = hybridRes.getOrThrow()
                    usedWebView = hybrid.usedWebViewFallback
                    val domHelper = DeclarativeJsoupRuntimeAdapter(
                        sandbox = runtimeManager.sandbox,
                        permissionManager = runtimeManager.permissionManager,
                    )
                    val selectorHits = runCatching {
                        domHelper.extractContentPreviewFromHtml(effectiveManifest, hybrid.html, hybrid.finalUrl)
                    }.getOrDefault(emptyList())
                    val allCandidates = (selectorHits + hybrid.imageUrls +
                        analyzer.extractPublicImageUrls(Jsoup.parse(hybrid.html, hybrid.finalUrl)))
                    allCandidates.forEach { raw ->
                        val c = NetworkSecurityUtils.validatePublicHttpsUrl(raw, allowPrivateLanForSelfHosted = allowLan)
                        if (c is UrlValidationResult.Valid && looksLikeImageOrDirectUrl(c.normalizedUrl)) {
                            imageUrls += c.normalizedUrl
                        }
                    }
                    diagnostic = if (usedWebView) {
                        "Resolved ${imageUrls.size} pages via WebView DOM fallback."
                    } else {
                        "Resolved ${imageUrls.size} pages via native Jsoup extraction."
                    }
                } else {
                    diagnostic = hybridRes.exceptionOrNull()?.localizedMessage ?: "Chapter fetch failed."
                }
            }
        } else {
            val wvRes = webViewEngine.fetchDomWithWebView(
                url = validChapterUrl,
                allowPrivateLan = allowLan,
                scrollForLazyImages = true,
            )
            if (wvRes.isSuccess) {
                usedWebView = true
                val snap = wvRes.getOrThrow()
                val analyzerImgs = analyzer.extractPublicImageUrls(Jsoup.parse(snap.html, snap.finalUrl))
                (snap.imageUrls + analyzerImgs).forEach { raw ->
                    val c = NetworkSecurityUtils.validatePublicHttpsUrl(raw, allowPrivateLanForSelfHosted = allowLan)
                    if (c is UrlValidationResult.Valid) {
                        imageUrls += c.normalizedUrl
                    }
                }
                diagnostic = "Resolved ${imageUrls.size} pages via explicit WebView DOM retry."
            } else {
                return Result.failure(
                    wvRes.exceptionOrNull() ?: IllegalStateException("WebView DOM retry failed."),
                )
            }
        }

        if (imageUrls.isEmpty()) {
            return Result.failure(
                IllegalStateException(
                    diagnostic.ifBlank { "No valid HTTPS manga page images found at $validChapterUrl." },
                ),
            )
        }

        val specs = imageUrls.toList().mapIndexed { idx, imgUrl ->
            MangaChapterPageSpec(
                id = "${chapter.id}_p_$idx",
                chapterId = chapter.id,
                libraryEntryId = libraryEntry.id,
                pageIndex = idx,
                imageUrl = imgUrl,
                refererUrl = validChapterUrl,
                status = MangaPageFetchStatus.PENDING,
            )
        }

        return Result.success(
            RemoteChapterPageResolution(
                chapterId = chapter.id,
                sourceId = libraryEntry.sourceId,
                pages = specs,
                usedWebViewFallback = usedWebView,
                diagnosticNote = diagnostic,
            ),
        )
    }

    private fun looksLikeImageOrDirectUrl(url: String): Boolean {
        val lower = url.lowercase().substringBefore('?').substringBefore('#')
        if (lower.endsWith(".html") || lower.endsWith(".htm") || lower.endsWith(".css") || lower.endsWith(".js")) {
            return false
        }
        return true
    }
}
