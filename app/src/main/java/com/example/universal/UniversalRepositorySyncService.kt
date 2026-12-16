package com.example.universal

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URI
import java.util.concurrent.TimeUnit

sealed interface RepositorySyncResult {
    data class Success(
        val manifest: UniversalRepositoryManifest?,
        val extensions: List<UniversalExtensionManifest>,
        val signatureVerified: Boolean,
        val message: String,
    ) : RepositorySyncResult

    data class Failure(val reason: String) : RepositorySyncResult
}

class UniversalRepositorySyncService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build(),
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun syncRepository(
        record: UniversalRepositoryRecord,
        syncCatalogue: Boolean,
    ): RepositorySyncResult = withContext(Dispatchers.IO) {
        val targetUrl = if (syncCatalogue && !record.manifest.extensionCatalogueUrl.isNullOrBlank()) {
            record.manifest.extensionCatalogueUrl
        } else {
            record.manifest.indexUrl
        }
        val body = try {
            fetchHttpsBounded(targetUrl)
        } catch (e: Exception) {
            return@withContext RepositorySyncResult.Failure(e.message ?: "HTTPS sync failed")
        }

        val pinnedFingerprint = record.manifest.signingKeyFingerprint
        // Check if payload is a signed wrapper document
        val signedDoc = runCatching {
            json.decodeFromString<SignedUniversalRepositoryDocument>(body)
        }.getOrNull()

        val (effectiveJson, signatureVerified) = if (signedDoc != null && signedDoc.signatureBase64.isNotBlank()) {
            val verified = SignatureVerifier.verifyRsaSha256(signedDoc, pinnedFingerprint)
            if (!verified) {
                return@withContext RepositorySyncResult.Failure(
                    "RSA-SHA256 signature or pinned fingerprint verification failed.",
                )
            }
            signedDoc.payloadJson to true
        } else {
            if (!pinnedFingerprint.isNullOrBlank()) {
                return@withContext RepositorySyncResult.Failure(
                    "Repository has a pinned SHA-256 fingerprint, so unsigned metadata was rejected.",
                )
            }
            body to false
        }

        // Try parsing as catalogue payload or repository manifest or direct list of extensions
        val catalogue = runCatching {
            json.decodeFromString<UniversalExtensionCataloguePayload>(effectiveJson)
        }.getOrNull()
        if (catalogue != null && catalogue.extensions.isNotEmpty()) {
            return@withContext RepositorySyncResult.Success(
                manifest = null,
                extensions = catalogue.extensions,
                signatureVerified = signatureVerified,
                message = "Synced ${catalogue.extensions.size} catalogue entries.",
            )
        }

        val extensionList = runCatching {
            json.decodeFromString<List<UniversalExtensionManifest>>(effectiveJson)
        }.getOrNull()
        if (extensionList != null) {
            return@withContext RepositorySyncResult.Success(
                manifest = null,
                extensions = extensionList,
                signatureVerified = signatureVerified,
                message = "Synced ${extensionList.size} extension manifests.",
            )
        }

        val manifest = runCatching {
            json.decodeFromString<UniversalRepositoryManifest>(effectiveJson)
        }.getOrNull()
        if (manifest != null) {
            return@withContext RepositorySyncResult.Success(
                manifest = manifest,
                extensions = record.extensions,
                signatureVerified = signatureVerified,
                message = "Repository manifest synced.",
            )
        }

        RepositorySyncResult.Failure("Unrecognized repository JSON schema.")
    }

    private fun fetchHttpsBounded(initialUrl: String): String {
        var currentUrl = initialUrl
        val visited = mutableSetOf<String>()
        val maxRedirects = 5
        val maxBytes = 2 * 1024 * 1024

        for (hop in 0..maxRedirects) {
            if (!AkariSettingsValidator.isValidHttpsUrl(currentUrl)) {
                throw IOException("Blocked non-HTTPS or credential-bearing URL.")
            }
            if (!visited.add(currentUrl)) {
                throw IOException("Redirect cycle detected.")
            }
            val request = Request.Builder()
                .url(currentUrl)
                .header("Accept", "application/json")
                .header("User-Agent", "AKARI-Android/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isRedirect) {
                    val location = response.header("Location")
                        ?: throw IOException("Redirect without Location header.")
                    val resolved = URI(currentUrl).resolve(location).toString()
                    currentUrl = resolved
                    return@use
                }
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code} from repository.")
                }
                val body = response.body ?: throw IOException("Empty response body.")
                val bytes = body.source().readByteArray()
                if (bytes.size > maxBytes) {
                    throw IOException("Repository document exceeded 2 MB safety limit.")
                }
                return bytes.toString(Charsets.UTF_8)
            }
        }
        throw IOException("Exceeded maximum of $maxRedirects HTTPS redirects.")
    }
}
