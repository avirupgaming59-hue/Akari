package akari.core.common

import okhttp3.Dns
import okhttp3.OkHttpClient
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.URI
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

sealed interface UrlValidationResult {
    data class Valid(val normalizedUrl: String) : UrlValidationResult
    data class Rejected(val reason: String) : UrlValidationResult
}

object NetworkSecurityUtils {

    private val BLOCKED_DANGEROUS_PORTS = setOf(
        20, 21, 22, 23, 25, 53, 67, 68, 69, 110, 111, 135, 137, 138, 139, 143,
        389, 445, 512, 513, 514, 636, 873, 1433, 1521, 2049, 2375, 2376,
        3306, 3389, 5432, 5900, 6379, 9200, 11211, 27017,
    )

    fun ssrfSafeDns(
        allowPrivateLanForSelfHosted: Boolean = false,
        delegateDns: Dns = Dns.SYSTEM,
    ): Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val resolved = delegateDns.lookup(hostname)
            if (!allowPrivateLanForSelfHosted) {
                val blocked = resolved.firstOrNull { isPrivateOrLoopbackAddress(it) }
                if (blocked != null) {
                    throw UnknownHostException("Blocked DNS resolution to private/loopback IP for $hostname")
                }
            }
            return resolved
        }
    }

    fun createOkHttpClient(
        connectTimeoutSec: Long = 20L,
        readTimeoutSec: Long = 45L,
        writeTimeoutSec: Long = 30L,
        allowPrivateLanForSelfHosted: Boolean = false,
        delegateDns: Dns = Dns.SYSTEM,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(connectTimeoutSec, TimeUnit.SECONDS)
        .readTimeout(readTimeoutSec, TimeUnit.SECONDS)
        .writeTimeout(writeTimeoutSec, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .dns(ssrfSafeDns(allowPrivateLanForSelfHosted, delegateDns))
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

        if (!uri.userInfo.isNullOrBlank()) {
            return UrlValidationResult.Rejected("Embedded credentials in URL are blocked.")
        }

        val rawHost = uri.host?.lowercase()?.takeIf { it.isNotBlank() }
            ?: return UrlValidationResult.Rejected("Missing valid hostname.")
        val host = rawHost.removePrefix("[").removeSuffix("]")

        val port = uri.port
        if (port != -1) {
            if (port in BLOCKED_DANGEROUS_PORTS || (port < 1024 && port != 443)) {
                return UrlValidationResult.Rejected("Port $port is blocked by security policy.")
            }
        }

        if (!allowPrivateLanForSelfHosted && isPrivateOrLoopbackHost(host)) {
            return UrlValidationResult.Rejected("Private, loopback, or link-local hosts are blocked (SSRF guard).")
        }

        return UrlValidationResult.Valid(uri.toString())
    }

    /**
     * Resolves all A/AAAA records for [host] and throws SecurityException if any address
     * targets loopback, private RFC1918/RFC4193, CGNAT, link-local, or cloud metadata IPs.
     */
    fun validateResolvedAddresses(
        host: String,
        allowPrivateLanForSelfHosted: Boolean = false,
        dns: Dns = Dns.SYSTEM,
    ) {
        val cleanHost = host.trim().lowercase().removePrefix("[").removeSuffix("]")
        if (cleanHost.isBlank()) throw SecurityException("Empty hostname.")
        if (!allowPrivateLanForSelfHosted && isPrivateOrLoopbackHost(cleanHost)) {
            throw SecurityException("Blocked private/loopback host: $cleanHost")
        }
        val ips = try {
            dns.lookup(cleanHost)
        } catch (err: UnknownHostException) {
            if (err.message?.contains("Blocked DNS", ignoreCase = true) == true) {
                throw SecurityException(err.message, err)
            }
            emptyList()
        }
        if (!allowPrivateLanForSelfHosted && ips.any { isPrivateOrLoopbackAddress(it) }) {
            throw SecurityException("Blocked DNS resolution to private/loopback IP for $cleanHost")
        }
    }

    fun isPrivateOrLoopbackHost(host: String): Boolean {
        val lower = host.trim().lowercase().removePrefix("[").removeSuffix("]")
        if (lower.isEmpty()) return true
        if (lower == "localhost" ||
            lower == "ip6-localhost" ||
            lower == "::" ||
            lower == "::1" ||
            lower == "0.0.0.0" ||
            lower.endsWith(".localhost") ||
            lower.endsWith(".local") ||
            lower.endsWith(".internal")
        ) {
            return true
        }
        val ipv4 = parseIpv4Literal(lower)
        if (ipv4 != null) {
            return isBlockedIpv4Bytes(ipv4)
        }
        if (lower.contains(":")) {
            val addr = runCatching { InetAddress.getByName(lower) }.getOrNull() ?: return true
            return isPrivateOrLoopbackAddress(addr)
        }
        return false
    }

    fun isPrivateOrLoopbackAddress(address: InetAddress): Boolean {
        if (address.isAnyLocalAddress ||
            address.isLoopbackAddress ||
            address.isLinkLocalAddress ||
            address.isSiteLocalAddress ||
            address.isMulticastAddress
        ) {
            return true
        }
        return when (address) {
            is Inet4Address -> isBlockedIpv4Bytes(address.address)
            is Inet6Address -> isBlockedIpv6Bytes(address.address)
            else -> true
        }
    }

    private fun parseIpv4Literal(host: String): ByteArray? {
        val parts = host.split(".")
        if (parts.size != 4) return null
        val bytes = ByteArray(4)
        for (i in 0 until 4) {
            val v = parts[i].toIntOrNull() ?: return null
            if (v !in 0..255) return null
            bytes[i] = v.toByte()
        }
        return bytes
    }

    private fun isBlockedIpv4Bytes(bytes: ByteArray): Boolean {
        if (bytes.size != 4) return true
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        val b2 = bytes[2].toInt() and 0xFF
        return when {
            b0 == 0 -> true // 0.0.0.0/8 ("this" network)
            b0 == 10 -> true // 10.0.0.0/8 (RFC1918)
            b0 == 100 && (b1 and 0xC0) == 64 -> true // 100.64.0.0/10 (CGNAT RFC6598)
            b0 == 127 -> true // 127.0.0.0/8 (loopback)
            b0 == 169 && b1 == 254 -> true // 169.254.0.0/16 (link-local / cloud metadata)
            b0 == 172 && b1 in 16..31 -> true // 172.16.0.0/12 (RFC1918)
            b0 == 192 && b1 == 0 && b2 == 0 -> true // 192.0.0.0/24 (IETF protocol)
            b0 == 192 && b1 == 168 -> true // 192.168.0.0/16 (RFC1918)
            b0 == 198 && (b1 == 18 || b1 == 19) -> true // 198.18.0.0/15 (benchmark)
            b0 >= 224 -> true // 224.0.0.0/4 multicast + 240.0.0.0/4 reserved
            else -> false
        }
    }

    private fun isBlockedIpv6Bytes(bytes: ByteArray): Boolean {
        if (bytes.size != 16) return true
        if (bytes.all { it == 0.toByte() }) return true // :: unspecified
        val isLoopbackV6 = (0..14).all { bytes[it] == 0.toByte() } && bytes[15] == 1.toByte()
        if (isLoopbackV6) return true // ::1
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        if ((b0 and 0xFE) == 0xFC) return true // fc00::/7 Unique Local Address
        if (b0 == 0xFE && (b1 and 0xC0) == 0x80) return true // fe80::/10 Link-Local
        if (b0 == 0xFF) return true // ff00::/8 Multicast
        // IPv4-mapped IPv6 ::ffff:a.b.c.d
        val isV4Mapped = (0..9).all { bytes[it] == 0.toByte() } &&
            bytes[10] == 0xFF.toByte() &&
            bytes[11] == 0xFF.toByte()
        if (isV4Mapped) {
            return isBlockedIpv4Bytes(byteArrayOf(bytes[12], bytes[13], bytes[14], bytes[15]))
        }
        return false
    }
}
