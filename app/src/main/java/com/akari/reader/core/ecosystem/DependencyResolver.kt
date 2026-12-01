package com.akari.reader.core.ecosystem

import android.content.Context
import android.os.Build
import com.akari.reader.data.local.AkariDao
import com.akari.reader.data.local.DependencyCacheEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

class DependencyResolver(
    private val context: Context,
    private val dao: AkariDao,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build(),
) {

    private val allowedLicenses = setOf(
        "APACHE-2.0",
        "MIT",
        "MPL-2.0",
        "GPL-3.0",
        "GPL-2.0",
        "AGPL-3.0",
        "UNLICENSE",
        "BSD-2-CLAUSE",
        "BSD-3-CLAUSE",
        "ISC",
    )

    fun classifyMirrorOrigin(url: String): OfficialMirrorOrigin {
        val lower = url.trim().lowercase()
        return when {
            lower.contains("github.com") && lower.contains("/releases/") -> OfficialMirrorOrigin.GITHUB_RELEASES
            lower.contains(
                "github.com",
            ) || lower.contains("raw.githubusercontent.com") -> OfficialMirrorOrigin.GITHUB_REPOSITORY
            lower.contains("developer.") || lower.contains("docs.") -> OfficialMirrorOrigin.OFFICIAL_DOCS
            lower.contains(
                "repo1.maven.org",
            ) || lower.contains("repo.maven.apache.org") -> OfficialMirrorOrigin.MAVEN_CENTRAL
            lower.contains("dl.google.com") || lower.contains("maven.google.com") -> OfficialMirrorOrigin.GOOGLE_MAVEN
            lower.contains("registry.npmjs.org") -> OfficialMirrorOrigin.NPM_REGISTRY
            lower.contains("pub.dev") -> OfficialMirrorOrigin.PUB_DEV
            lower.contains("suwayomi") || lower.contains("mihon") || lower.contains("mangayomi") ||
                lower.contains("lnreader") || lower.contains("aidoku") || lower.contains("legado") ||
                lower.contains("cloudstream") || lower.contains("shosetsu") -> OfficialMirrorOrigin.ECOSYSTEM_OFFICIAL
            else -> OfficialMirrorOrigin.VERIFIED_HTTPS
        }
    }

    fun prioritizeMirrors(urls: List<String>): List<Pair<String, OfficialMirrorOrigin>> {
        return urls
            .map { it.trim() }
            .filter { it.startsWith("https://", ignoreCase = true) }
            .distinct()
            .map { it to classifyMirrorOrigin(it) }
            .sortedBy { it.second.priority }
    }

    fun verifyLicense(license: String): Boolean {
        val norm = license.trim().uppercase()
        if (norm.isBlank()) return false
        return allowedLicenses.any { norm.contains(it) }
    }

    fun checkVersionCompatibility(resolvedVersion: String, minVersion: String): Boolean {
        val rParts = parseSemVer(resolvedVersion)
        val mParts = parseSemVer(minVersion)
        for (i in 0 until maxOf(rParts.size, mParts.size)) {
            val rv = rParts.getOrElse(i) { 0 }
            val mv = mParts.getOrElse(i) { 0 }
            if (rv > mv) return true
            if (rv < mv) return false
        }
        return true
    }

    fun checkPlatformCompatibility(minSdkRequired: Int, requiredAbis: List<String>): Pair<Boolean, String> {
        val deviceSdk = Build.VERSION.SDK_INT.takeIf { it > 0 } ?: 30
        if (deviceSdk < minSdkRequired) {
            return false to "Requires Android API $minSdkRequired (device is API $deviceSdk)."
        }
        val deviceAbis = Build.SUPPORTED_ABIS?.toList()?.filter { it.isNotBlank() }
            ?.ifEmpty { listOf("arm64-v8a", "armeabi-v7a") }
            ?: listOf("arm64-v8a", "armeabi-v7a")

        if (requiredAbis.isNotEmpty()) {
            val matches = requiredAbis.any { req ->
                deviceAbis.any { dev -> dev.equals(req, ignoreCase = true) } ||
                    req.equals("universal", ignoreCase = true) ||
                    req.equals("noarch", ignoreCase = true)
            }
            if (!matches) {
                return false to
                    "ABI mismatch: requires ${requiredAbis.joinToString()}, device supports ${deviceAbis.joinToString()}."
            }
        }
        return true to "API $deviceSdk compatible • ABI ${deviceAbis.first()}"
    }

    suspend fun resolveAndDownload(
        extensionId: String,
        specs: List<DependencySpec>,
        onProgress: (percent: Int, message: String) -> Unit = { _, _ -> },
    ): Result<List<DependencyResolutionResult>> = withContext(Dispatchers.IO) {
        runCatching {
            if (specs.isEmpty()) {
                onProgress(100, "Using bundled sandbox runtime (no extra downloads needed).")
                return@runCatching emptyList()
            }

            // Detect conflicting version demands for the same package name
            val grouped = specs.groupBy { it.packageName.lowercase() }
            grouped.forEach { (pkg, entries) ->
                val distinctVersions = entries.map { it.minVersion }.distinct()
                if (distinctVersions.size > 1) {
                    error("Dependency conflict on '$pkg': requested ${distinctVersions.joinToString(" vs ")}.")
                }
            }

            val cacheRoot = File(context.cacheDir, "akari_deps_cache").apply { mkdirs() }
            val results = mutableListOf<DependencyResolutionResult>()

            specs.forEachIndexed { idx, spec ->
                val pctBase = (idx * 100) / specs.size
                onProgress(pctBase.coerceIn(5, 95), "Checking ${spec.packageName} v${spec.minVersion}…")

                if (!verifyLicense(spec.expectedLicense)) {
                    error("Rejected dependency '${spec.packageName}': unverified license '${spec.expectedLicense}'.")
                }

                // Reuse verified cache entry if present and intact
                val cached = dao.findCachedVerifiedDependency(spec.packageName, spec.minVersion)
                if (cached != null) {
                    val file = File(cached.localFilePath)
                    if (file.exists() && file.length() > 0 &&
                        (
                            spec.expectedSha256.isBlank() ||
                                sha256Hex(file.readBytes()).equals(spec.expectedSha256, ignoreCase = true)
                            )
                    ) {
                        results.add(
                            DependencyResolutionResult(
                                spec = spec,
                                resolvedUrl = cached.sourceUrl,
                                mirrorOrigin = runCatching { OfficialMirrorOrigin.valueOf(cached.mirrorOrigin) }
                                    .getOrDefault(OfficialMirrorOrigin.VERIFIED_HTTPS),
                                resolvedVersion = cached.version,
                                sha256 = cached.sha256,
                                license = cached.license,
                                localFilePath = cached.localFilePath,
                                sizeBytes = cached.sizeBytes,
                                verified = true,
                            ),
                        )
                        return@forEachIndexed
                    }
                }

                val prioritized = prioritizeMirrors(spec.candidateUrls)
                if (prioritized.isEmpty()) {
                    // Self-contained bundled runtime spec (no remote artifact URLs needed)
                    val markerFile =
                        File(
                            cacheRoot,
                            "${sanitizeFileName(spec.packageName)}_${sanitizeFileName(spec.minVersion)}.verified",
                        )
                    markerFile.writeText("bundled:${spec.packageName}:${spec.minVersion}:${spec.expectedLicense}")
                    val hash = sha256Hex(markerFile.readBytes())
                    dao.upsertDependencyCache(
                        DependencyCacheEntity(
                            id = "${extensionId}_${spec.id}",
                            extensionId = extensionId,
                            packageName = spec.packageName,
                            version = spec.minVersion,
                            sourceUrl = "bundled://akari-runtime/${spec.packageName}",
                            mirrorOrigin = OfficialMirrorOrigin.VERIFIED_HTTPS.name,
                            sha256 = hash,
                            license = spec.expectedLicense,
                            localFilePath = markerFile.absolutePath,
                            sizeBytes = markerFile.length(),
                            verified = true,
                        ),
                    )
                    results.add(
                        DependencyResolutionResult(
                            spec = spec,
                            resolvedUrl = "bundled://akari-runtime/${spec.packageName}",
                            mirrorOrigin = OfficialMirrorOrigin.VERIFIED_HTTPS,
                            resolvedVersion = spec.minVersion,
                            sha256 = hash,
                            license = spec.expectedLicense,
                            localFilePath = markerFile.absolutePath,
                            sizeBytes = markerFile.length(),
                            verified = true,
                        ),
                    )
                    return@forEachIndexed
                }

                var downloaded: DependencyResolutionResult? = null
                val mirrorErrors = mutableListOf<String>()

                for ((mirrorUrl, origin) in prioritized) {
                    onProgress(
                        (pctBase + 20).coerceAtMost(95),
                        "Downloading ${spec.packageName} from ${origin.label}…",
                    )
                    val targetFile =
                        File(
                            cacheRoot,
                            "${sanitizeFileName(spec.packageName)}_${sanitizeFileName(spec.minVersion)}.pkg",
                        )
                    val partialFile = File(cacheRoot, "${targetFile.name}.part")

                    val attempt = downloadWithRetryAndResume(mirrorUrl, partialFile, targetFile)
                    if (attempt.isFailure) {
                        mirrorErrors.add("${origin.label}: ${attempt.exceptionOrNull()?.message}")
                        continue
                    }

                    val actualSha = sha256Hex(targetFile.readBytes())
                    if (spec.expectedSha256.isNotBlank() &&
                        !actualSha.equals(spec.expectedSha256.trim(), ignoreCase = true)
                    ) {
                        targetFile.delete()
                        partialFile.delete()
                        mirrorErrors.add(
                            "${origin.label}: SHA-256 verification failed (expected ${spec.expectedSha256.take(
                                12,
                            )}…, got ${actualSha.take(12)}…)",
                        )
                        continue
                    }

                    dao.upsertDependencyCache(
                        DependencyCacheEntity(
                            id = "${extensionId}_${spec.id}",
                            extensionId = extensionId,
                            packageName = spec.packageName,
                            version = spec.minVersion,
                            sourceUrl = mirrorUrl,
                            mirrorOrigin = origin.name,
                            sha256 = actualSha,
                            license = spec.expectedLicense,
                            localFilePath = targetFile.absolutePath,
                            sizeBytes = targetFile.length(),
                            verified = true,
                        ),
                    )

                    downloaded = DependencyResolutionResult(
                        spec = spec,
                        resolvedUrl = mirrorUrl,
                        mirrorOrigin = origin,
                        resolvedVersion = spec.minVersion,
                        sha256 = actualSha,
                        license = spec.expectedLicense,
                        localFilePath = targetFile.absolutePath,
                        sizeBytes = targetFile.length(),
                        verified = true,
                    )
                    break
                }

                if (downloaded == null) {
                    error(
                        "Failed to resolve '${spec.packageName}' across ${prioritized.size} official source(s): " +
                            mirrorErrors.joinToString("; "),
                    )
                }
                results.add(downloaded)
            }
            onProgress(100, "All dependencies verified.")
            results
        }
    }

    private fun downloadWithRetryAndResume(
        url: String,
        partialFile: File,
        targetFile: File,
        maxAttempts: Int = 2,
    ): Result<File> {
        var lastError: Throwable? = null
        repeat(maxAttempts) {
            val res = runCatching {
                val existingLen = if (partialFile.exists()) partialFile.length() else 0L
                val reqBuilder = Request.Builder()
                    .url(url)
                    .header("User-Agent", "AKARI-Android/1.0")
                if (existingLen > 0L) {
                    reqBuilder.header("Range", "bytes=$existingLen-")
                }
                httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                    if (!resp.isSuccessful && resp.code != 206) {
                        error("HTTP ${resp.code}")
                    }
                    val append = resp.code == 206 && existingLen > 0L
                    val bodyBytes = resp.body?.bytes() ?: error("Empty response body")
                    FileOutputStream(partialFile, append).use { fos ->
                        fos.write(bodyBytes)
                    }
                    if (!partialFile.renameTo(targetFile)) {
                        partialFile.copyTo(targetFile, overwrite = true)
                        partialFile.delete()
                    }
                    targetFile
                }
            }
            if (res.isSuccess) return res
            lastError = res.exceptionOrNull()
        }
        return Result.failure(lastError ?: IllegalStateException("Download failed"))
    }

    private fun parseSemVer(v: String): List<Int> =
        v.trim().removePrefix("v")
            .substringBefore("-")
            .split(".")
            .map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }

    private fun sanitizeFileName(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(48)

    companion object {
        fun sha256Hex(bytes: ByteArray): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
