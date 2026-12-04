package com.akari.reader.data.network

import com.akari.reader.data.model.UniversalExtensionCataloguePayload
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepositoryIndexPayload
import com.akari.reader.data.model.UniversalRepositoryManifest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.net.URI
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

sealed interface RepoFetchResult<out T> {
    data class Success<T>(val data: T, val signatureVerified: Boolean) : RepoFetchResult<T>
    data class Failure(val reason: String) : RepoFetchResult<Nothing>
}

/**
 * Hardened HTTPS-only client for Akari's Universal Repository index & extension catalogue.
 * Ported from UniversalRepositoryIndexClient: enforces HTTPS, redirect limits, bounded reads,
 * and SHA-256 fingerprint checks without executing remote payloads.
 */
class UniversalRepositoryClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchIndex(
        indexUrl: String,
        expectedFingerprint: String? = null,
    ): RepoFetchResult<List<UniversalRepositoryManifest>> = withContext(Dispatchers.IO) {
        when (val doc = fetchBoundedDocument(indexUrl, expectedFingerprint)) {
            is RepoFetchResult.Failure -> doc
            is RepoFetchResult.Success -> {
                runCatching {
                    val payload = json.decodeFromString<UniversalRepositoryIndexPayload>(doc.data.decodeToString())
                    val valid = payload.repositories.filter { it.validate().isEmpty() }
                    RepoFetchResult.Success(valid, doc.signatureVerified)
                }.getOrElse {
                    RepoFetchResult.Failure("Invalid repository index JSON: ${it.message ?: "parse error"}")
                }
            }
        }
    }

    suspend fun fetchCatalogue(
        catalogueUrl: String,
        expectedFingerprint: String? = null,
    ): RepoFetchResult<List<UniversalExtensionManifest>> = withContext(Dispatchers.IO) {
        when (val doc = fetchBoundedDocument(catalogueUrl, expectedFingerprint)) {
            is RepoFetchResult.Failure -> doc
            is RepoFetchResult.Success -> {
                runCatching {
                    val payload = json.decodeFromString<UniversalExtensionCataloguePayload>(doc.data.decodeToString())
                    val valid = payload.extensions.filter { it.validate().isEmpty() }
                    RepoFetchResult.Success(valid, doc.signatureVerified)
                }.getOrElse {
                    RepoFetchResult.Failure("Invalid extension catalogue JSON: ${it.message ?: "parse error"}")
                }
            }
        }
    }

    suspend fun fetchRawDocument(
        documentUrl: String,
        expectedFingerprint: String? = null,
    ): RepoFetchResult<ByteArray> = withContext(Dispatchers.IO) {
        fetchBoundedDocument(documentUrl, expectedFingerprint)
    }

    private fun isBlockedSsrfHost(rawHost: String): Boolean {
        val clean = rawHost.lowercase().removePrefix("[").removeSuffix("]")
        val parts = clean.split('.')
        val isIpv4 = parts.size == 4 && parts.all { it.toIntOrNull() in 0..255 }
        val o0 = if (isIpv4) parts[0].toInt() else -1
        val o1 = if (isIpv4) parts[1].toInt() else -1
        return clean == "0.0.0.0" ||
            clean == "::" ||
            clean == "0:0:0:0:0:0:0:0" ||
            (isIpv4 && (o0 == 0 || (o0 == 169 && o1 == 254))) ||
            clean.startsWith("fe80:") ||
            clean.startsWith("fe80")
    }

    private fun fetchBoundedDocument(
        url: String,
        expectedFingerprint: String?,
    ): RepoFetchResult<ByteArray> {
        val uri = runCatching { URI(url) }.getOrNull()
            ?: return RepoFetchResult.Failure("Repository URL is malformed")
        if (!uri.scheme.equals("https", ignoreCase = true) || uri.host.isNullOrBlank() || uri.userInfo != null) {
            return RepoFetchResult.Failure("Only valid HTTPS repository URLs are allowed")
        }
        if (isBlockedSsrfHost(uri.host)) {
            return RepoFetchResult.Failure("Blocked link-local or unspecified repository host")
        }

        val visited = mutableSetOf<String>()
        var currentUrl = url

        for (step in 0..MAX_REDIRECTS) {
            if (!visited.add(currentUrl)) {
                return RepoFetchResult.Failure("Redirect cycle detected")
            }
            val request = Request.Builder()
                .url(currentUrl)
                .header("Accept", "application/json")
                .header("User-Agent", "Akari-Repository-Client/1")
                .get()
                .build()

            val response = try {
                client.newCall(request).execute()
            } catch (e: Exception) {
                return RepoFetchResult.Failure("Network error: ${e.message ?: "unreachable"}")
            }

            response.use { resp ->
                if (resp.code in 300..399) {
                    if (step == MAX_REDIRECTS) {
                        return RepoFetchResult.Failure("Redirect limit exceeded")
                    }
                    val location = resp.header("Location")
                        ?: return RepoFetchResult.Failure("Redirect missing Location header")
                    val resolved = resp.request.url.resolve(location)
                        ?: return RepoFetchResult.Failure("Invalid redirect URL")
                    if (!resolved.isHttps || resolved.host.isBlank() || resolved.username.isNotEmpty() || resolved.password.isNotEmpty()) {
                        return RepoFetchResult.Failure("Redirects must stay on valid HTTPS URLs")
                    }
                    currentUrl = resolved.toString()
                } else if (!resp.isSuccessful) {
                    return RepoFetchResult.Failure("Repository returned HTTP ${resp.code}")
                } else {
                    val body = resp.body
                        ?: return RepoFetchResult.Failure("Empty response body")
                    if (body.contentLength() > MAX_DOCUMENT_BYTES) {
                        return RepoFetchResult.Failure("Document exceeds 2 MB safety limit")
                    }
                    val bytes = ByteArrayOutputStream()
                    body.byteStream().use { input ->
                        val buf = ByteArray(8 * 1024)
                        var total = 0
                        while (true) {
                            val read = input.read(buf)
                            if (read < 0) break
                            total += read
                            if (total > MAX_DOCUMENT_BYTES) {
                                return RepoFetchResult.Failure("Document exceeds 2 MB safety limit")
                            }
                            bytes.write(buf, 0, read)
                        }
                    }
                    val payload = bytes.toByteArray()
                    if (payload.isEmpty()) {
                        return RepoFetchResult.Failure("Repository returned empty JSON")
                    }
                    val verified = if (!expectedFingerprint.isNullOrBlank()) {
                        val sha256 = MessageDigest.getInstance("SHA-256")
                            .digest(payload)
                            .joinToString("") { "%02x".format(it) }
                        sha256.equals(expectedFingerprint.trim().lowercase(), ignoreCase = true)
                    } else {
                        false
                    }
                    return RepoFetchResult.Success(payload, verified)
                }
            }
        }
        return RepoFetchResult.Failure("Redirect limit exceeded")
    }

    private companion object {
        const val MAX_REDIRECTS = 5
        const val MAX_DOCUMENT_BYTES = 2 * 1024 * 1024
    }
}
