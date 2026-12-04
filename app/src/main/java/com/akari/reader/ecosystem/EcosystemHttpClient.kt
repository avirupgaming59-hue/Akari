package com.akari.reader.ecosystem

import com.akari.reader.data.model.ExtensionEcosystem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Shared cancellation-aware, SSRF-hardened, secret-redacting HTTP client for Universal Ecosystem adapters.
 * - Blocks unspecified (0.0.0.0 / ::) and link-local/cloud-metadata (169.254.0.0/16, fe80::) hosts unconditionally.
 * - Blocks embedded credentials in URLs.
 * - Enforces HTTPS for external hosts; permits private LAN HTTP only when allowLocalLanHttp = true.
 * - Handles up to 5 redirects with cycle detection and cross-origin auth header stripping.
 * - Bounds response payloads and performs 1x bounded retry on transient GET IO/5xx errors.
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
        val rawHost = uri.host?.lowercase()
            ?: return Result.failure(IllegalArgumentException("Endpoint URL missing host"))
        val cleanHost = rawHost.removePrefix("[").removeSuffix("]")
        val scheme = uri.scheme?.lowercase()
            ?: return Result.failure(IllegalArgumentException("Endpoint URL missing scheme"))
        if (scheme != "http" && scheme != "https") {
            return Result.failure(IllegalArgumentException("Unsupported URI scheme: $scheme"))
        }

        // Unconditionally block unspecified & cloud-metadata / link-local addresses
        val ipv4Parts = cleanHost.split('.')
        val isIpv4 = ipv4Parts.size == 4 && ipv4Parts.all { it.toIntOrNull() in 0..255 }
        val o0 = if (isIpv4) ipv4Parts[0].toInt() else -1
        val o1 = if (isIpv4) ipv4Parts[1].toInt() else -1

        val isAlwaysBlocked =
            cleanHost == "0.0.0.0" ||
                cleanHost == "::" ||
                cleanHost == "0:0:0:0:0:0:0:0" ||
                (isIpv4 && (o0 == 0 || (o0 == 169 && o1 == 254))) ||
                cleanHost.startsWith("fe80:") ||
                cleanHost.startsWith("fe80")
        if (isAlwaysBlocked) {
            return Result.failure(IllegalArgumentException("Blocked link-local or unspecified host: $cleanHost"))
        }

        val isLoopback = cleanHost == "localhost" || (isIpv4 && o0 == 127)
        val isIpv6Loopback = cleanHost == "::1" || cleanHost == "0:0:0:0:0:0:0:1"
        val isPrivateLan =
            (isIpv4 && (o0 == 10 || (o0 == 192 && o1 == 168) || (o0 == 172 && o1 in 16..31))) ||
                cleanHost.endsWith(".local") ||
                cleanHost.startsWith("fc") ||
                cleanHost.startsWith("fd") ||
                isIpv6Loopback

        return when {
            scheme == "https" -> Result.success(uri)
            scheme == "http" && isLoopback -> Result.success(uri)
            scheme == "http" && allowLocalLanHttp && isPrivateLan -> Result.success(uri)
            else -> Result.failure(
                IllegalArgumentException("Blocked non-HTTPS or private endpoint (host=$cleanHost, allowLan=$allowLocalLanHttp)"),
            )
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
        executeWithRetryAndRedirects(
            ecosystem = ecosystem,
            initialUrl = url,
            config = config,
            headers = headers,
            method = "GET",
            jsonBody = null,
            maxBytes = maxBytes,
        )
    }

    suspend fun postJson(
        ecosystem: ExtensionEcosystem,
        url: String,
        config: EcosystemRuntimeConfig,
        jsonBody: String,
        headers: Map<String, String> = emptyMap(),
        maxBytes: Int = MAX_TEXT_BYTES,
    ): Result<String> = withContext(Dispatchers.IO) {
        executeWithRetryAndRedirects(
            ecosystem = ecosystem,
            initialUrl = url,
            config = config,
            headers = headers,
            method = "POST",
            jsonBody = jsonBody,
            maxBytes = maxBytes,
        ).map { it.decodeToString() }
    }

    private fun executeWithRetryAndRedirects(
        ecosystem: ExtensionEcosystem,
        initialUrl: String,
        config: EcosystemRuntimeConfig,
        headers: Map<String, String>,
        method: String,
        jsonBody: String?,
        maxBytes: Int,
    ): Result<ByteArray> {
        val initialUri = validateEndpointUrl(initialUrl, config.allowLocalLanHttp).getOrElse {
            return Result.failure(it)
        }

        val client = if (config.timeoutSeconds == 15) {
            baseClient
        } else {
            val sec = config.timeoutSeconds.coerceIn(5, 60).toLong()
            baseClient.newBuilder()
                .connectTimeout(sec, TimeUnit.SECONDS)
                .readTimeout(sec, TimeUnit.SECONDS)
                .build()
        }

        val maxAttempts = if (method == "GET") 2 else 1
        var lastFailure: Result<ByteArray>? = null

        for (attempt in 1..maxAttempts) {
            val attemptResult = executeSingleWithRedirects(
                client = client,
                ecosystem = ecosystem,
                initialUri = initialUri,
                initialUrl = initialUrl.trim(),
                config = config,
                headers = headers,
                method = method,
                jsonBody = jsonBody,
                maxBytes = maxBytes,
            )
            if (attemptResult.isSuccess) return attemptResult
            lastFailure = attemptResult
            val msg = attemptResult.exceptionOrNull()?.message.orEmpty()
            val transient = msg.contains("HTTP 502") ||
                msg.contains("HTTP 503") ||
                msg.contains("HTTP 504") ||
                msg.contains("timeout", ignoreCase = true) ||
                msg.contains("connection", ignoreCase = true)
            if (!transient || attempt == maxAttempts) {
                return attemptResult
            }
        }
        return lastFailure ?: Result.failure(IllegalStateException("Request failed"))
    }

    private fun executeSingleWithRedirects(
        client: OkHttpClient,
        ecosystem: ExtensionEcosystem,
        initialUri: URI,
        initialUrl: String,
        config: EcosystemRuntimeConfig,
        headers: Map<String, String>,
        method: String,
        jsonBody: String?,
        maxBytes: Int,
    ): Result<ByteArray> {
        val visited = mutableSetOf<String>()
        var currentUrl = initialUrl
        var activeHeaders = buildAuthHeaders(config, headers)

        for (step in 0..MAX_REDIRECTS) {
            if (!visited.add(currentUrl)) {
                return Result.failure(IllegalStateException("Redirect cycle detected"))
            }

            val builder = Request.Builder()
                .url(currentUrl)
                .header("User-Agent", "Akari-Universal-Ecosystem/2.0")
            if (method == "POST" && jsonBody != null && step == 0) {
                builder.post(jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType()))
            } else {
                builder.get()
            }
            activeHeaders.forEach { (k, v) -> builder.header(k, v) }

            val call = client.newCall(builder.build())
            val set = inFlightCalls.computeIfAbsent(ecosystem) { ConcurrentHashMap.newKeySet() }
            set.add(call)

            try {
                val response = call.execute()
                response.use { resp ->
                    if (resp.code in 300..399) {
                        if (step == MAX_REDIRECTS) {
                            return Result.failure(IllegalStateException("Redirect limit exceeded"))
                        }
                        val location = resp.header("Location")
                            ?: return Result.failure(IllegalStateException("Redirect missing Location header"))
                        val resolved = resp.request.url.resolve(location)
                            ?: return Result.failure(IllegalStateException("Invalid redirect target"))
                        val resolvedUri = validateEndpointUrl(resolved.toString(), config.allowLocalLanHttp)
                            .getOrElse { return Result.failure(it) }
                        if (!isSameOrigin(initialUri, resolvedUri)) {
                            activeHeaders = activeHeaders.filterKeys { key ->
                                !SENSITIVE_HEADERS.contains(key.lowercase())
                            }
                        }
                        currentUrl = resolved.toString()
                        continue
                    }

                    if (!resp.isSuccessful) {
                        return Result.failure(IllegalStateException("Endpoint returned HTTP ${resp.code}"))
                    }
                    val body = resp.body ?: return Result.failure(IllegalStateException("Empty HTTP body"))
                    if (body.contentLength() > maxBytes) {
                        return Result.failure(IllegalStateException("Payload exceeds ${maxBytes / (1024 * 1024)} MB safety limit"))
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
                                return Result.failure(IllegalStateException("Streamed payload exceeds safety limit"))
                            }
                            out.write(buf, 0, read)
                        }
                    }
                    return Result.success(out.toByteArray())
                }
            } catch (e: IOException) {
                return Result.failure(IllegalStateException(redactSecrets(e.message ?: "Network error", config)))
            } catch (e: Exception) {
                return Result.failure(IllegalStateException(redactSecrets(e.message ?: "Request failed", config)))
            } finally {
                set.remove(call)
            }
        }
        return Result.failure(IllegalStateException("Redirect limit exceeded"))
    }

    private fun buildAuthHeaders(
        config: EcosystemRuntimeConfig,
        callerHeaders: Map<String, String>,
    ): Map<String, String> {
        val merged = linkedMapOf<String, String>()
        merged.putAll(callerHeaders)
        val hasExplicitAuth = callerHeaders.keys.any { it.lowercase() in SENSITIVE_HEADERS }
        if (!hasExplicitAuth && config.username.isNotBlank() && config.apiToken.isNotBlank()) {
            val encoded = Base64.getEncoder().encodeToString("${config.username}:${config.apiToken}".toByteArray())
            merged["Authorization"] = "Basic $encoded"
        } else if (!hasExplicitAuth && config.apiToken.isNotBlank()) {
            merged["Authorization"] = "Bearer ${config.apiToken.trim()}"
        }
        return merged
    }

    private fun isSameOrigin(a: URI, b: URI): Boolean {
        val aPort = if (a.port != -1) a.port else if (a.scheme.equals("https", true)) 443 else 80
        val bPort = if (b.port != -1) b.port else if (b.scheme.equals("https", true)) 443 else 80
        return a.scheme.equals(b.scheme, ignoreCase = true) &&
            a.host.equals(b.host, ignoreCase = true) &&
            aPort == bPort
    }

    private fun redactSecrets(message: String, config: EcosystemRuntimeConfig): String {
        var result = message
        if (config.apiToken.isNotBlank()) {
            result = result.replace(config.apiToken, "[REDACTED]")
        }
        if (config.username.isNotBlank() && config.apiToken.isNotBlank()) {
            val basic = Base64.getEncoder().encodeToString("${config.username}:${config.apiToken}".toByteArray())
            result = result.replace(basic, "[REDACTED]")
        }
        return result
    }

    fun cancelAll(ecosystem: ExtensionEcosystem) {
        inFlightCalls[ecosystem]?.forEach { call ->
            runCatching { call.cancel() }
        }
        inFlightCalls[ecosystem]?.clear()
    }

    companion object {
        const val MAX_TEXT_BYTES = 5 * 1024 * 1024
        private const val MAX_REDIRECTS = 5
        private val SENSITIVE_HEADERS = setOf("authorization", "x-api-key", "x-emby-token")
    }
}
