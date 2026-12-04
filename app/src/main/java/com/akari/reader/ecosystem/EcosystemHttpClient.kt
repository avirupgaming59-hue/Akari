package com.akari.reader.ecosystem

import com.akari.reader.data.model.ExtensionEcosystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Shared cancellation-aware, secret-redacting HTTP client for Universal Ecosystem adapters.
 * Enforces HTTPS for external hosts, blocks embedded URL credentials, bounds response sizes,
 * and permits loopback/LAN HTTP only when explicitly enabled for self-hosted local servers.
 */
class EcosystemHttpClient(
    private val baseClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build(),
) {
    private val inFlightCalls = ConcurrentHashMap<ExtensionEcosystem, MutableSet<Call>>()

    fun validateEndpointUrl(url: String, allowLocalLanHttp: Boolean): Result<URI> {
        val trimmed = url.trim()
        val uri = runCatching { URI(trimmed) }.getOrNull()
            ?: return Result.failure(IllegalArgumentException("Malformed endpoint URL"))
        if (uri.userInfo != null) {
            return Result.failure(IllegalArgumentException("Embedded credentials in URLs are prohibited"))
        }
        val host = uri.host?.lowercase()
            ?: return Result.failure(IllegalArgumentException("Endpoint URL missing host"))
        val scheme = uri.scheme?.lowercase()
            ?: return Result.failure(IllegalArgumentException("Endpoint URL missing scheme"))
        val isLoopback = host == "localhost" || host == "127.0.0.1"
        val isPrivateLan = host.startsWith("192.168.") || host.startsWith("10.") || host.endsWith(".local")

        return when {
            scheme == "https" -> Result.success(uri)
            scheme == "http" && (isLoopback || (allowLocalLanHttp && isPrivateLan)) -> Result.success(uri)
            else -> Result.failure(IllegalArgumentException("External endpoints must use HTTPS (blocked: $scheme://$host)"))
        }
    }

    suspend fun getString(
        ecosystem: ExtensionEcosystem,
        url: String,
        config: EcosystemRuntimeConfig,
        headers: Map<String, String> = emptyMap(),
        maxBytes: Int = MAX_TEXT_BYTES,
    ): Result<String> = getBytes(ecosystem, url, config, headers, maxBytes).map { it.decodeToString() }

    suspend fun getBytes(
        ecosystem: ExtensionEcosystem,
        url: String,
        config: EcosystemRuntimeConfig,
        headers: Map<String, String> = emptyMap(),
        maxBytes: Int = MAX_TEXT_BYTES,
    ): Result<ByteArray> = withContext(Dispatchers.IO) {
        val uriCheck = validateEndpointUrl(url, config.allowLocalLanHttp)
        if (uriCheck.isFailure) {
            return@withContext Result.failure(uriCheck.exceptionOrNull()!!)
        }

        val client = if (config.timeoutSeconds == 15) {
            baseClient
        } else {
            baseClient.newBuilder()
                .connectTimeout(config.timeoutSeconds.coerceIn(5, 60).toLong(), TimeUnit.SECONDS)
                .readTimeout(config.timeoutSeconds.coerceIn(5, 60).toLong(), TimeUnit.SECONDS)
                .build()
        }

        val builder = Request.Builder()
            .url(url.trim())
            .header("User-Agent", "Akari-Universal-Ecosystem/1.0")
            .get()
        headers.forEach { (k, v) -> builder.header(k, v) }
        if (config.apiToken.isNotBlank() && !headers.containsKey("Authorization")) {
            builder.header("Authorization", "Bearer ${config.apiToken.trim()}")
        }

        val call = client.newCall(builder.build())
        val set = inFlightCalls.computeIfAbsent(ecosystem) { ConcurrentHashMap.newKeySet() }
        set.add(call)

        try {
            val response = call.execute()
            response.use { resp ->
                if (resp.code in 300..399) {
                    return@withContext Result.failure(IllegalStateException("Blocked unverified HTTP redirect (${resp.code})"))
                }
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Endpoint returned HTTP ${resp.code}"))
                }
                val body = resp.body ?: return@withContext Result.failure(IllegalStateException("Empty HTTP body"))
                if (body.contentLength() > maxBytes) {
                    return@withContext Result.failure(IllegalStateException("Payload exceeds ${maxBytes / (1024 * 1024)} MB safety limit"))
                }
                val out = ByteArrayOutputStream()
                body.byteStream().use { input ->
                    val buf = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = input.read(buf)
                        if (read < 0) break
                        total += read
                        if (total > maxBytes) {
                            return@withContext Result.failure(IllegalStateException("Streamed payload exceeds safety limit"))
                        }
                        out.write(buf, 0, read)
                    }
                }
                Result.success(out.toByteArray())
            }
        } catch (e: Exception) {
            // Never leak bearer tokens or secrets in error messages
            val safeMsg = (e.message ?: "Request failed")
                .let { if (config.apiToken.isNotBlank()) it.replace(config.apiToken, "[REDACTED]") else it }
            Result.failure(IllegalStateException(safeMsg))
        } finally {
            set.remove(call)
        }
    }

    fun cancelAll(ecosystem: ExtensionEcosystem) {
        inFlightCalls[ecosystem]?.forEach { call ->
            runCatching { call.cancel() }
        }
        inFlightCalls[ecosystem]?.clear()
    }

    companion object {
        const val MAX_TEXT_BYTES = 5 * 1024 * 1024
    }
}
