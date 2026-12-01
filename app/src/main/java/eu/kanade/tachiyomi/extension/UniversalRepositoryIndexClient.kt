package eu.kanade.tachiyomi.extension

import eu.kanade.tachiyomi.source.universal.ExtensionCatalogueResult
import eu.kanade.tachiyomi.source.universal.RepositoryDocumentResult
import eu.kanade.tachiyomi.source.universal.RepositoryIndexResult
import eu.kanade.tachiyomi.source.universal.UniversalExtensionCatalogueParser
import eu.kanade.tachiyomi.source.universal.UniversalRepositoryDocumentVerifier
import eu.kanade.tachiyomi.source.universal.UniversalRepositoryIndexParser
import eu.kanade.tachiyomi.source.universal.UniversalRepositoryManifest
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI

class UniversalRepositoryIndexClient(
    private val httpClient: OkHttpClient,
) {
    suspend fun fetch(indexUrl: String, signingKeyFingerprint: String? = null): RepositoryIndexResult {
        return when (val document = fetchDocument(indexUrl, signingKeyFingerprint)) {
            is RepositoryDocumentResult.Invalid -> RepositoryIndexResult.Invalid(document.issues)
            is RepositoryDocumentResult.Valid -> when (
                val result = UniversalRepositoryIndexParser.parse(
                    document.payload,
                )
            ) {
                is RepositoryIndexResult.Invalid -> result
                is RepositoryIndexResult.Valid -> result.copy(signatureVerified = document.signatureVerified)
            }
        }
    }

    suspend fun fetchCatalogue(
        catalogueUrl: String,
        signingKeyFingerprint: String?,
        repository: UniversalRepositoryManifest,
    ): ExtensionCatalogueResult {
        return when (val document = fetchDocument(catalogueUrl, signingKeyFingerprint)) {
            is RepositoryDocumentResult.Invalid -> ExtensionCatalogueResult.Invalid(document.issues)
            is RepositoryDocumentResult.Valid ->
                when (val result = UniversalExtensionCatalogueParser.parse(document.payload, repository)) {
                    is ExtensionCatalogueResult.Invalid -> result
                    is ExtensionCatalogueResult.Valid -> result.copy(signatureVerified = document.signatureVerified)
                }
        }
    }

    private suspend fun fetchDocument(
        indexUrl: String,
        signingKeyFingerprint: String?,
    ): RepositoryDocumentResult {
        val uri = runCatching { URI(indexUrl) }.getOrNull()
            ?: return invalidDocument("Repository URL is invalid")
        if (!uri.scheme.equals("https", ignoreCase = true) || uri.host.isNullOrBlank() || uri.userInfo != null) {
            return invalidDocument("Only valid HTTPS repository URLs are allowed")
        }

        val client = httpClient.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
        val visitedUrls = mutableSetOf<String>()
        var currentUrl = indexUrl

        for (redirectCount in 0..MAX_REDIRECTS) {
            val request = runCatching {
                Request.Builder()
                    .url(currentUrl)
                    .header("Accept", "application/json")
                    .header("User-Agent", "Akari-Repository-Client/1")
                    .get()
                    .build()
            }.getOrElse {
                return invalidDocument("Repository URL is invalid")
            }
            if (!visitedUrls.add(request.url.toString())) {
                return invalidDocument("Repository redirect cycle detected")
            }

            when (val step = fetchResponse(client, request, signingKeyFingerprint)) {
                is FetchStep.Document -> return step.result
                is FetchStep.Redirect -> {
                    if (redirectCount == MAX_REDIRECTS) {
                        return invalidDocument("Repository redirect limit exceeded")
                    }
                    currentUrl = step.url
                }
            }
        }

        return invalidDocument("Repository redirect limit exceeded")
    }

    private suspend fun fetchResponse(
        client: OkHttpClient,
        request: Request,
        signingKeyFingerprint: String?,
    ): FetchStep = suspendCancellableCoroutine { continuation ->
        val call = client.newCall(request)
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(
            object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isCancelled) return
                    continuation.resumeWith(
                        Result.success(
                            FetchStep.Document(
                                invalidDocument(
                                    "Could not download repository document: ${e.message ?: "network error"}",
                                ),
                            ),
                        ),
                    )
                }

                override fun onResponse(call: Call, response: Response) {
                    if (continuation.isCancelled) {
                        response.close()
                        return
                    }
                    val result = try {
                        parseResponse(response, signingKeyFingerprint)
                    } catch (error: Exception) {
                        if (!continuation.isActive) return
                        FetchStep.Document(
                            invalidDocument("Could not read repository document: ${error.message ?: "unknown error"}"),
                        )
                    }
                    continuation.resumeWith(Result.success(result))
                }
            },
        )
    }

    private fun parseResponse(response: Response, signingKeyFingerprint: String?): FetchStep =
        response.use { finalResponse ->
            val body = finalResponse.body
            when {
                finalResponse.code in REDIRECT_STATUS_CODES -> {
                    val location = finalResponse.header("Location")
                    val nextUrl = location?.let(finalResponse.request.url::resolve)
                    when {
                        location == null -> FetchStep.Document(
                            invalidDocument("Repository redirect has no Location header"),
                        )
                        nextUrl == null -> FetchStep.Document(
                            invalidDocument("Repository redirect URL is invalid"),
                        )
                        !nextUrl.isHttps ||
                            nextUrl.host.isBlank() ||
                            nextUrl.username.isNotEmpty() ||
                            nextUrl.password.isNotEmpty() -> FetchStep.Document(
                            invalidDocument("Repository redirects must remain on valid HTTPS URLs"),
                        )
                        else -> FetchStep.Redirect(nextUrl.toString())
                    }
                }
                !finalResponse.isSuccessful -> FetchStep.Document(
                    invalidDocument("Repository returned HTTP ${finalResponse.code}"),
                )
                body.contentLength() > UniversalRepositoryDocumentVerifier.MAX_SIGNED_DOCUMENT_BYTES ->
                    FetchStep.Document(invalidDocument("Repository document exceeds the size limit"))
                else -> {
                    val document = readBoundedBody(body)
                    if (document == null) {
                        FetchStep.Document(invalidDocument("Repository document exceeds the size limit"))
                    } else if (document.isEmpty()) {
                        FetchStep.Document(invalidDocument("Repository returned an empty response"))
                    } else {
                        FetchStep.Document(
                            UniversalRepositoryDocumentVerifier.verify(document, signingKeyFingerprint),
                        )
                    }
                }
            }
        }

    private fun readBoundedBody(body: ResponseBody): ByteArray? {
        val output = ByteArrayOutputStream()
        body.byteStream().use { input ->
            val buffer = ByteArray(8 * 1024)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > UniversalRepositoryDocumentVerifier.MAX_SIGNED_DOCUMENT_BYTES) return null
                output.write(buffer, 0, read)
            }
        }
        return output.toByteArray()
    }

    private fun invalidDocument(message: String) =
        RepositoryDocumentResult.Invalid(
            listOf(eu.kanade.tachiyomi.source.universal.RepositoryIssue("network", message)),
        )

    private sealed interface FetchStep {
        data class Redirect(val url: String) : FetchStep
        data class Document(val result: RepositoryDocumentResult) : FetchStep
    }

    private companion object {
        const val MAX_REDIRECTS = 5
        val REDIRECT_STATUS_CODES = 300..399
    }
}
