package eu.kanade.tachiyomi.extension

import eu.kanade.tachiyomi.source.universal.RepositoryIndexResult
import eu.kanade.tachiyomi.source.universal.UniversalRepositoryIndex
import eu.kanade.tachiyomi.source.universal.UniversalRepositoryIndexParser
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Downloads and validates metadata-only repository indexes.
 *
 * Redirects are accepted only when the final URL remains HTTPS. The response is
 * bounded while streaming so a hostile server cannot force an unbounded allocation.
 */
class UniversalRepositoryIndexClient(
    private val httpClient: OkHttpClient,
) {
    suspend fun fetch(indexUrl: String): RepositoryIndexResult = withContext(Dispatchers.IO) {
        val uri = runCatching { URI(indexUrl) }.getOrNull()
            ?: return@withContext invalid("Repository URL is invalid")
        if (!uri.scheme.equals("https", ignoreCase = true) || uri.host.isNullOrBlank() || uri.userInfo != null) {
            return@withContext invalid("Only valid HTTPS repository URLs are allowed")
        }

        val request = Request.Builder()
            .url(indexUrl)
            .header("Accept", "application/json")
            .header("User-Agent", "Akari-Repository-Client/1")
            .get()
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.request.url.isHttps) {
                    return@withContext invalid("Repository redirected away from HTTPS")
                }
                if (!response.isSuccessful) {
                    return@withContext invalid("Repository returned HTTP ${response.code}")
                }
                val body = response.body ?: return@withContext invalid("Repository returned an empty response")
                val declaredLength = body.contentLength()
                if (declaredLength > UniversalRepositoryIndex.MAX_DOCUMENT_CHARS) {
                    return@withContext invalid("Repository index exceeds the 1 MB size limit")
                }

                val output = ByteArrayOutputStream()
                body.byteStream().use { input ->
                    val buffer = ByteArray(8 * 1024)
                    var total = 0
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > UniversalRepositoryIndex.MAX_DOCUMENT_CHARS) {
                            return@withContext invalid("Repository index exceeds the 1 MB size limit")
                        }
                        output.write(buffer, 0, read)
                    }
                }
                val document = output.toString(Charsets.UTF_8.name())
                UniversalRepositoryIndexParser.parse(document)
            }
        } catch (error: CancellationException) {
            // Preserve structured concurrency when the caller cancels the sync.
            throw error
        } catch (error: CancellationException) {
            throw error
        } catch (error: IOException) {
            invalid("Could not download repository index: ${error.message ?: "network error"}")
        } catch (error: Exception) {
            invalid("Could not read repository index: ${error.message ?: "unknown error"}")
        }
    }

    private fun invalid(message: String) =
        RepositoryIndexResult.Invalid(
            listOf(eu.kanade.tachiyomi.source.universal.RepositoryIssue("network", message)),
        )
}
