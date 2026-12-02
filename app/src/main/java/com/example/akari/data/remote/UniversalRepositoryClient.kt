package com.example.akari.data.remote

import com.example.akari.data.model.UniversalExtensionCatalogueDocument
import com.example.akari.data.model.UniversalExtensionManifest
import com.example.akari.data.model.UniversalRepositoryIndexDocument
import com.example.akari.data.model.UniversalRepositoryManifest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.net.URI

class UniversalRepositoryClient(
    private val httpClient: OkHttpClient,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    suspend fun fetchIndex(
        indexUrl: String,
        maxBytes: Int = DEFAULT_MAX_BYTES,
    ): Result<List<UniversalRepositoryManifest>> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = fetchHttpsDocument(indexUrl, maxBytes)
            val parsed = json.decodeFromString<UniversalRepositoryIndexDocument>(payload)
            parsed.repositories.filter { it.validate().isEmpty() }
        }
    }

    suspend fun fetchCatalogue(
        catalogueUrl: String,
        repositoryId: String,
        maxBytes: Int = DEFAULT_MAX_BYTES,
    ): Result<List<UniversalExtensionManifest>> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = fetchHttpsDocument(catalogueUrl, maxBytes)
            val parsed = json.decodeFromString<UniversalExtensionCatalogueDocument>(payload)
            parsed.extensions
                .map { it.copy(repositoryId = repositoryId) }
                .filter { it.validate().isEmpty() }
        }
    }

    private fun fetchHttpsDocument(rawUrl: String, maxBytes: Int): String {
        val uri = runCatching { URI(rawUrl) }.getOrNull()
            ?: error("Repository URL is invalid")
        require(uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank() && uri.userInfo == null) {
            "Only valid HTTPS repository URLs are allowed"
        }

        val client = httpClient.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()

        var currentUrl = rawUrl
        val visited = mutableSetOf<String>()

        for (step in 0..MAX_REDIRECTS) {
            require(visited.add(currentUrl)) { "Redirect cycle detected" }
            val request = Request.Builder()
                .url(currentUrl)
                .header("Accept", "application/json")
                .header("User-Agent", "Akari-Repository-Client/1")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (response.code in 300..399) {
                    val location = response.header("Location")
                        ?: error("Redirect missing Location header")
                    val resolved = response.request.url.resolve(location)
                        ?: error("Invalid redirect URL")
                    require(resolved.isHttps && resolved.host.isNotBlank() && resolved.username.isEmpty() && resolved.password.isEmpty()) {
                        "Redirects must remain on HTTPS"
                    }
                    currentUrl = resolved.toString()
                    if (step == MAX_REDIRECTS) error("Too many redirects")
                } else {
                    require(response.isSuccessful) { "HTTP ${response.code}" }
                    val body = response.body
                    val contentLength = body.contentLength()
                    require(contentLength <= maxBytes) { "Document exceeds size limit" }
                    val output = ByteArrayOutputStream()
                    body.byteStream().use { input ->
                        val buffer = ByteArray(8 * 1024)
                        var total = 0
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            total += read
                            require(total <= maxBytes) { "Document exceeds size limit" }
                            output.write(buffer, 0, read)
                        }
                    }
                    val text = output.toString(Charsets.UTF_8.name())
                    require(text.isNotBlank()) { "Repository returned empty document" }
                    return text
                }
            }
        }
        error("Too many redirects")
    }

    companion object {
        private const val MAX_REDIRECTS = 4
        private const val DEFAULT_MAX_BYTES = 512 * 1024
    }
}
