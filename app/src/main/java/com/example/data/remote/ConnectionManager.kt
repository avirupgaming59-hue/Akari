package com.example.data.remote

import com.example.data.local.AppPreferencesState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit

data class ConnectivityTestResult(
    val reachable: Boolean,
    val latencyMs: Long,
    val statusText: String,
)

/**
 * Configures OkHttp clients respecting user Connection Settings:
 * timeout, retry count, proxy host/port, custom User-Agent, DoH preference headers, and offline mode.
 */
object ConnectionManager {

    fun buildClient(prefs: AppPreferencesState): OkHttpClient {
        val timeout = prefs.requestTimeoutSec.coerceIn(5, 60).toLong()
        val builder = OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout, TimeUnit.SECONDS)
            .writeTimeout(timeout, TimeUnit.SECONDS)
            .addInterceptor(OfflineAndHeaderInterceptor(prefs))
            .addInterceptor(RetryInterceptor(prefs.retryCount.coerceIn(0, 5)))

        if (prefs.proxyEnabled && prefs.proxyHost.isNotBlank()) {
            val port = prefs.proxyPort.coerceIn(1, 65535)
            builder.proxy(Proxy(Proxy.Type.HTTP, InetSocketAddress(prefs.proxyHost.trim(), port)))
        }
        return builder.build()
    }

    suspend fun testConnectivity(prefs: AppPreferencesState): ConnectivityTestResult = withContext(Dispatchers.IO) {
        if (prefs.offlineMode) {
            return@withContext ConnectivityTestResult(false, 0L, "Offline mode is enabled in Connection settings.")
        }
        val start = System.currentTimeMillis()
        val client = buildClient(prefs)
        val req = Request.Builder()
            .url("https://api.mangadex.org/ping")
            .get()
            .build()
        runCatching {
            client.newCall(req).execute().use { resp ->
                val elapsed = System.currentTimeMillis() - start
                if (resp.isSuccessful) {
                    ConnectivityTestResult(true, elapsed, "Connected (${resp.code}) in ${elapsed}ms")
                } else {
                    ConnectivityTestResult(false, elapsed, "HTTP ${resp.code} (${elapsed}ms)")
                }
            }
        }.getOrElse { err ->
            ConnectivityTestResult(false, System.currentTimeMillis() - start, err.message ?: "Network unreachable")
        }
    }

    private class OfflineAndHeaderInterceptor(
        private val prefs: AppPreferencesState,
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            if (prefs.offlineMode) {
                throw IOException("AKARI is in Offline Mode")
            }
            val ua = prefs.customUserAgent.ifBlank { "AKARI-Android/1.0" }
            val req = chain.request().newBuilder()
                .header("User-Agent", ua)
                .apply {
                    if (prefs.dohEnabled) {
                        header("X-AKARI-DNS-Mode", "DoH-Preferred")
                    }
                }
                .build()
            return chain.proceed(req)
        }
    }

    private class RetryInterceptor(private val maxRetries: Int) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            var attempt = 0
            var lastError: IOException? = null
            while (attempt <= maxRetries) {
                try {
                    val response = chain.proceed(chain.request())
                    if (response.isSuccessful || response.code < 500 || attempt == maxRetries) {
                        return response
                    }
                    response.close()
                } catch (e: IOException) {
                    lastError = e
                    if (attempt == maxRetries) throw e
                }
                attempt++
            }
            throw lastError ?: IOException("Request failed after $maxRetries retries")
        }
    }
}
