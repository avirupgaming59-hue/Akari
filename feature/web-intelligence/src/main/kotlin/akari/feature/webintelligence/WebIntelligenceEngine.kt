package akari.feature.webintelligence

import akari.core.common.NetworkSecurityUtils
import akari.core.common.UrlValidationResult
import org.jsoup.Jsoup
import java.security.MessageDigest

enum class PageClassification {
    MANGA_INDEX,
    MANGA_CHAPTER,
    NOVEL_CHAPTER,
    ANIME_CATALOG,
    ACCESS_BOUNDARY,
    GENERAL_ARTICLE,
}

data class SelectorCandidate(
    val purpose: String,
    val cssSelector: String,
    val matchCount: Int,
    val sampleText: String,
)

data class WebStructureReport(
    val url: String,
    val title: String,
    val description: String,
    val classification: PageClassification,
    val robotsPolicy: String,
    val hasAuthOrCaptchaBoundary: Boolean,
    val boundaryReason: String?,
    val structureFingerprint: String,
    val selectorCandidates: List<SelectorCandidate>,
    val extractedReaderText: String,
    val extractedImageUrls: List<String>,
    val paginationUrls: List<String>,
    val detectedLanguage: String = "en",
    val isSpaOrHydrated: Boolean = false,
    val hydrationSignals: List<String> = emptyList(),
    val detectedApiEndpoints: List<String> = emptyList(),
    val requiresWebViewFallback: Boolean = false,
    val recommendedListSelector: String = "article, .manga-card, .book-item, .card",
    val recommendedTitleSelector: String = "h1, h2, .title, a",
    val recommendedCoverSelector: String = "img[src], img[data-src]",
    val recommendedChapterSelector: String = "a[href*='chapter'], .chapter-list a",
    val recommendedPageImageSelector: String = "img.page, .reader img, #readerarea img, img[src], img[data-src]",
)

class WebIntelligenceAnalyzer {

    fun detectDomStructure(url: String, html: String): WebStructureReport = analyzeHtml(url, html)

    fun compareLayoutDiff(previousFingerprint: String, currentReport: WebStructureReport): Boolean =
        previousFingerprint.isNotBlank() && previousFingerprint != currentReport.structureFingerprint

    fun analyzeHtml(url: String, html: String): WebStructureReport {
        val doc = Jsoup.parse(html, url)
        val title = doc.title().ifBlank { doc.selectFirst("h1")?.text().orEmpty() }
        val description = doc.selectFirst("meta[name=description]")?.attr("content")
            ?: doc.selectFirst("meta[property=og:description]")?.attr("content").orEmpty()
        val robots = doc.selectFirst("meta[name=robots]")?.attr("content")?.lowercase() ?: "index,follow"

        val htmlLang = doc.selectFirst("html")?.attr("lang")?.trim()?.lowercase().orEmpty()
        val ogLocale = doc.selectFirst("meta[property=og:locale]")?.attr("content")?.trim()?.lowercase().orEmpty()
        val detectedLang = (htmlLang.ifBlank { ogLocale }).substringBefore('-').substringBefore('_').ifBlank { "en" }

        val hasCaptcha = html.contains("g-recaptcha", ignoreCase = true) ||
            html.contains("cf-turnstile", ignoreCase = true) ||
            html.contains("hcaptcha", ignoreCase = true)
        val hasLoginForm = doc.select("input[type=password]").isNotEmpty()
        val boundary = hasCaptcha || hasLoginForm
        val boundaryReason = when {
            hasCaptcha -> "CAPTCHA challenge detected. AKARI respects site protections and never bypasses CAPTCHAs."
            hasLoginForm -> "Authentication form detected. Please sign in manually inside the browser session."
            else -> null
        }

        val imageUrls = extractPublicImageUrls(doc, limit = 120)

        val paragraphs = doc.select("article p, main p, .chapter-content p, p")
            .map { it.text().trim() }
            .filter { it.length > 30 }
        val readerText = paragraphs.joinToString("\n\n").take(12_000)

        val pagination = doc.select("a[rel=next], a:matchesOwn((?i)next|older|chapter\\s+\\d+), nav.pagination a")
            .mapNotNull { el ->
                val href = el.absUrl("href")
                (NetworkSecurityUtils.validatePublicHttpsUrl(href) as? UrlValidationResult.Valid)?.normalizedUrl
            }
            .distinct()
            .take(8)

        val candidates = buildList {
            probe(doc, "Chapter Links", "a[href*='chapter'], .chapter-list a, .episodes a")?.let(::add)
            probe(doc, "Manga Pages", "img.page, .reader img, #readerarea img, .reading-content img, article img")?.let(::add)
            probe(doc, "Novel Prose", "article p, .chapter-content p, #chapter-body p")?.let(::add)
            probe(doc, "Video Streams", "video source[src], video[src]")?.let(::add)
            probe(doc, "Series Cards", "article, .manga-card, .manga-item, .book-item, .card")?.let(::add)
        }

        val hydrationSignals = detectHydrationSignals(doc, html)
        val isSpa = hydrationSignals.isNotEmpty()
        val visibleTextLength = doc.body()?.text()?.trim()?.length ?: 0
        val needsWebView = !boundary && (
            isSpa && imageUrls.isEmpty() && paragraphs.isEmpty() ||
                (doc.select("script[src]").isNotEmpty() && visibleTextLength < 120 && imageUrls.isEmpty())
            )

        val apiEndpoints = detectApiEndpoints(html, url)

        val classification = when {
            boundary -> PageClassification.ACCESS_BOUNDARY
            doc.select("video, source[type*=video]").isNotEmpty() -> PageClassification.ANIME_CATALOG
            paragraphs.sumOf { it.length } > 900 -> PageClassification.NOVEL_CHAPTER
            imageUrls.size >= 8 -> PageClassification.MANGA_CHAPTER
            candidates.any { it.purpose == "Chapter Links" && it.matchCount >= 3 } -> PageClassification.MANGA_INDEX
            else -> PageClassification.GENERAL_ARTICLE
        }

        val tagSignature = doc.body()?.children()?.joinToString(">") { it.tagName() }.orEmpty()
        val fingerprint = sha256Short("$tagSignature|${candidates.joinToString { "${it.purpose}:${it.matchCount}" }}")

        val listSel = candidates.firstOrNull { it.purpose == "Series Cards" }?.cssSelector
            ?: "article, .manga-card, .book-item, .card"
        val chapSel = candidates.firstOrNull { it.purpose == "Chapter Links" }?.cssSelector
            ?: "a[href*='chapter'], .chapter-list a"
        val pageImgSel = candidates.firstOrNull { it.purpose == "Manga Pages" }?.cssSelector
            ?: "img.page, .reader img, #readerarea img, img[src], img[data-src]"
        val titleSel = when {
            doc.select("h1.title, h2.title").isNotEmpty() -> "h1.title, h2.title, h1, h2"
            doc.select("h1, h2").isNotEmpty() -> "h1, h2, .title, a"
            else -> "h1, h2, .title, a"
        }

        return WebStructureReport(
            url = url,
            title = title.ifBlank { url },
            description = description,
            classification = classification,
            robotsPolicy = robots,
            hasAuthOrCaptchaBoundary = boundary,
            boundaryReason = boundaryReason,
            structureFingerprint = fingerprint,
            selectorCandidates = candidates,
            extractedReaderText = readerText,
            extractedImageUrls = imageUrls,
            paginationUrls = pagination,
            detectedLanguage = detectedLang,
            isSpaOrHydrated = isSpa,
            hydrationSignals = hydrationSignals,
            detectedApiEndpoints = apiEndpoints,
            requiresWebViewFallback = needsWebView,
            recommendedListSelector = listSel,
            recommendedTitleSelector = titleSel,
            recommendedCoverSelector = "img[src], img[data-src]",
            recommendedChapterSelector = chapSel,
            recommendedPageImageSelector = pageImgSel,
        )
    }

    fun extractPublicImageUrls(doc: org.jsoup.nodes.Document, limit: Int = 120): List<String> {
        val attrs = listOf("data-src", "data-lazy-src", "data-original", "src")
        return doc.select("img")
            .mapNotNull { el ->
                attrs.firstNotNullOfOrNull { attr ->
                    val resolved = el.absUrl(attr)
                    if (resolved.isBlank()) {
                        null
                    } else {
                        (NetworkSecurityUtils.validatePublicHttpsUrl(resolved) as? UrlValidationResult.Valid)?.normalizedUrl
                    }
                }
            }
            .distinct()
            .take(limit)
    }

    fun validateTargetUrl(raw: String): UrlValidationResult =
        NetworkSecurityUtils.validatePublicHttpsUrl(raw, allowPrivateLanForSelfHosted = false)

    private fun detectHydrationSignals(doc: org.jsoup.nodes.Document, html: String): List<String> {
        val signals = mutableListOf<String>()
        if (doc.selectFirst("#__NEXT_DATA__, #__NUXT__, [data-reactroot], #app[data-v-app]") != null) {
            signals += "SPA_MOUNT_ROOT"
        }
        if (html.contains("window.__INITIAL_STATE__", ignoreCase = true) ||
            html.contains("window.__NUXT__", ignoreCase = true) ||
            html.contains("__NEXT_DATA__", ignoreCase = true)
        ) {
            signals += "HYDRATION_STATE_PAYLOAD"
        }
        if (doc.select("img[data-src], img[data-lazy-src], img[data-original]").size >= 2) {
            signals += "LAZY_IMAGE_ATTRIBUTES"
        }
        val noscriptText = doc.select("noscript").text()
        if (noscriptText.contains("enable javascript", ignoreCase = true) ||
            noscriptText.contains("requires javascript", ignoreCase = true)
        ) {
            signals += "NOSCRIPT_JS_GATE"
        }
        return signals.distinct()
    }

    private fun detectApiEndpoints(html: String, baseUrl: String): List<String> {
        val apiRegex = Regex("""["']((?:https://[^"'\s]+|/(?:api|v1|v2|graphql)[^"'\s]*))["']""")
        return apiRegex.findAll(html)
            .map { it.groupValues[1] }
            .filter { candidate ->
                candidate.contains("/api", ignoreCase = true) ||
                    candidate.contains("graphql", ignoreCase = true) ||
                    candidate.endsWith(".json", ignoreCase = true)
            }
            .mapNotNull { raw ->
                val abs = runCatching { java.net.URI(baseUrl).resolve(raw).toString() }.getOrNull() ?: return@mapNotNull null
                (NetworkSecurityUtils.validatePublicHttpsUrl(abs) as? UrlValidationResult.Valid)?.normalizedUrl
            }
            .distinct()
            .take(12)
            .toList()
    }

    private fun probe(doc: org.jsoup.nodes.Document, purpose: String, selector: String): SelectorCandidate? {
        val els = doc.select(selector)
        if (els.isEmpty()) return null
        val sample = els.first()?.text()?.ifBlank { els.first()?.attr("src") ?: els.first()?.attr("href") }.orEmpty()
        return SelectorCandidate(
            purpose = purpose,
            cssSelector = selector,
            matchCount = els.size,
            sampleText = sample.take(80),
        )
    }

    private fun sha256Short(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.take(6).joinToString("") { "%02x".format(it) }
    }
}
