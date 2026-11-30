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
)

class WebIntelligenceAnalyzer {

    fun analyzeHtml(url: String, html: String): WebStructureReport {
        val doc = Jsoup.parse(html, url)
        val title = doc.title().ifBlank { doc.selectFirst("h1")?.text().orEmpty() }
        val description = doc.selectFirst("meta[name=description]")?.attr("content")
            ?: doc.selectFirst("meta[property=og:description]")?.attr("content").orEmpty()
        val robots = doc.selectFirst("meta[name=robots]")?.attr("content")?.lowercase() ?: "index,follow"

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

        val imageUrls = doc.select("img[src]")
            .mapNotNull { el -> el.absUrl("src").takeIf { it.startsWith("https://") } }
            .distinct()
            .take(40)

        val paragraphs = doc.select("article p, main p, .chapter-content p, p")
            .map { it.text().trim() }
            .filter { it.length > 30 }
        val readerText = paragraphs.joinToString("\n\n").take(12_000)

        val pagination = doc.select("a[rel=next], a:matchesOwn((?i)next|older|chapter\\s+\\d+), nav.pagination a")
            .mapNotNull { it.absUrl("href").takeIf { href -> href.startsWith("https://") } }
            .distinct()
            .take(8)

        val candidates = buildList {
            probe(doc, "Chapter Links", "a[href*='chapter'], .chapter-list a, .episodes a")?.let(::add)
            probe(doc, "Manga Pages", "img.page, .reader img, #readerarea img, article img")?.let(::add)
            probe(doc, "Novel Prose", "article p, .chapter-content p, #chapter-body p")?.let(::add)
            probe(doc, "Video Streams", "video source[src], video[src]")?.let(::add)
            probe(doc, "Series Cards", "article, .manga-card, .book-item, .card")?.let(::add)
        }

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
        )
    }

    fun validateTargetUrl(raw: String): UrlValidationResult =
        NetworkSecurityUtils.validatePublicHttpsUrl(raw, allowPrivateLanForSelfHosted = false)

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
