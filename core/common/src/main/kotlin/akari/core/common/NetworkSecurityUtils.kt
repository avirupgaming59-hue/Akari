package akari.core.common

import okhttp3.OkHttpClient
import java.net.InetAddress
import java.net.URI
import java.util.concurrent.TimeUnit

sealed interface UrlValidationResult {
    data class Valid(val normalizedUrl: String) : UrlValidationResult
    data class Rejected(val reason: String) : UrlValidationResult
}

object NetworkSecurityUtils {

    fun createOkHttpClient(
        connectTimeoutSec: Long = 20L,
        readTimeoutSec: Long = 45L,
        writeTimeoutSec: Long = 30L,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(connectTimeoutSec, TimeUnit.SECONDS)
        .readTimeout(readTimeoutSec, TimeUnit.SECONDS)
        .writeTimeout(writeTimeoutSec, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun validatePublicHttpsUrl(
        rawUrl: String,
        allowPrivateLanForSelfHosted: Boolean = false,
    ): UrlValidationResult {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return UrlValidationResult.Rejected("URL cannot be empty.")

        val withScheme = if (!trimmed.contains("://")) "https://$trimmed" else trimmed
        val uri = runCatching { URI(withScheme) }.getOrNull()
            ?: return UrlValidationResult.Rejected("Malformed URL syntax.")

        val scheme = uri.scheme?.lowercase()
        if (scheme != "https") {
            return UrlValidationResult.Rejected("Only HTTPS endpoints are permitted for security.")
        }

        val host = uri.host?.lowercase()?.takeIf { it.isNotBlank() }
            ?: return UrlValidationResult.Rejected("Missing valid hostname.")

        if (!allowPrivateLanForSelfHosted && isPrivateOrLoopbackHost(host)) {
            return UrlValidationResult.Rejected("Private, loopback, or link-local hosts are blocked (SSRF guard).")
        }

        return UrlValidationResult.Valid(uri.toString())
    }

    fun isPrivateOrLoopbackHost(host: String): Boolean {
        val lower = host.lowercase()
        if (lower == "localhost" || lower == "::1" || lower.endsWith(".local") || lower.endsWith(".internal")) {
            return true
        }
        val ip = runCatching { InetAddress.getByName(lower) }.getOrNull() ?: return false
        return ip.isAnyLocalAddress ||
            ip.isLoopbackAddress ||
            ip.isLinkLocalAddress ||
            ip.isSiteLocalAddress
    }
}
