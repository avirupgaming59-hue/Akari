package akari.feature.extensionbuilder

import android.content.Context
import android.net.Uri
import akari.core.common.SafStorageHelper
import akari.core.media.ExtensionManifest
import akari.core.media.MediaType
import kotlinx.serialization.json.Json
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipInputStream

enum class ImportedPackageFormat {
    AKARI_PACKAGE,
    ZIP_BUNDLE,
    JSON_MANIFEST,
    JS_SCRIPT,
    WASM_BINARY,
    APK_ARCHIVE,
    UNSUPPORTED,
}

data class PackageInspectionResult(
    val isValidForPreview: Boolean,
    val isExecutableInAkari: Boolean,
    val format: ImportedPackageFormat,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    val candidateManifest: ExtensionManifest?,
    val extractedFiles: Map<String, ByteArray>,
    val validationErrors: List<String>,
    val validationWarnings: List<String>,
)

/**
 * Validates SAF-selected extension packages without executing untrusted code during inspection.
 */
object ExtensionPackageImporter {

    private const val MAX_COMPRESSED_BYTES = 8 * 1024 * 1024
    private const val MAX_UNCOMPRESSED_BYTES = 16 * 1024 * 1024
    private const val MAX_ENTRY_UNCOMPRESSED_BYTES = 8 * 1024 * 1024
    private const val MAX_ZIP_ENTRIES = 256

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun inspectSafPackage(context: Context, uri: Uri): PackageInspectionResult {
        val docInfo = SafStorageHelper.inspectDocument(context, uri)
        val rawBytes = readBoundedBytes(context, uri, MAX_COMPRESSED_BYTES)
            ?: return reject(docInfo.displayName, docInfo.sizeBytes, ImportedPackageFormat.UNSUPPORTED, "File unreadable or exceeds 8 MB limit.")
        return inspectRawBytes(context, docInfo.displayName, rawBytes)
    }

    fun inspectRawBytes(
        context: Context? = null,
        fileName: String,
        rawBytes: ByteArray,
    ): PackageInspectionResult {
        if (rawBytes.isEmpty()) {
            return reject(fileName, 0L, ImportedPackageFormat.UNSUPPORTED, "Package file is empty.")
        }
        val sha256 = sha256Hex(rawBytes)
        val lower = fileName.lowercase()

        // Never trust filename extensions alone: inspect magic bytes too.
        val isZipHeader = rawBytes.size >= 4 && rawBytes[0] == 0x50.toByte() && rawBytes[1] == 0x4B.toByte()
        val isWasmHeader = rawBytes.size >= 8 && rawBytes[0] == 0x00.toByte() &&
            rawBytes[1] == 0x61.toByte() && rawBytes[2] == 0x73.toByte() && rawBytes[3] == 0x6D.toByte()

        val format = when {
            lower.endsWith(".akari") && isZipHeader -> ImportedPackageFormat.AKARI_PACKAGE
            lower.endsWith(".apk") && isZipHeader -> ImportedPackageFormat.APK_ARCHIVE
            lower.endsWith(".zip") && isZipHeader -> ImportedPackageFormat.ZIP_BUNDLE
            lower.endsWith(".wasm") || isWasmHeader -> ImportedPackageFormat.WASM_BINARY
            lower.endsWith(".json") -> ImportedPackageFormat.JSON_MANIFEST
            lower.endsWith(".js") -> ImportedPackageFormat.JS_SCRIPT
            isZipHeader -> ImportedPackageFormat.ZIP_BUNDLE
            else -> ImportedPackageFormat.UNSUPPORTED
        }

        return when (format) {
            ImportedPackageFormat.AKARI_PACKAGE,
            ImportedPackageFormat.ZIP_BUNDLE -> inspectZipArchive(fileName, rawBytes, sha256, format)
            ImportedPackageFormat.JSON_MANIFEST -> inspectJsonManifest(fileName, rawBytes, sha256)
            ImportedPackageFormat.JS_SCRIPT -> inspectStandaloneJs(fileName, rawBytes, sha256)
            ImportedPackageFormat.WASM_BINARY -> reject(
                fileName,
                rawBytes.size.toLong(),
                ImportedPackageFormat.WASM_BINARY,
                "Standalone .wasm files require a validated .akari or .zip bundle containing manifest.json.",
                sha256 = sha256,
            )
            ImportedPackageFormat.APK_ARCHIVE -> inspectApkArchive(context, fileName, rawBytes, sha256)
            ImportedPackageFormat.UNSUPPORTED -> reject(
                fileName,
                rawBytes.size.toLong(),
                ImportedPackageFormat.UNSUPPORTED,
                "Unsupported package format '$fileName'. Accepted: .akari, .zip, .json, .js, .apk (inspection), or .wasm inside .akari.",
                sha256 = sha256,
            )
        }
    }

    private fun inspectZipArchive(
        fileName: String,
        rawBytes: ByteArray,
        sha256: String,
        format: ImportedPackageFormat,
    ): PackageInspectionResult {
        val files = linkedMapOf<String, ByteArray>()
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        var totalDecompressed = 0L
        var entryCount = 0

        runCatching {
            ZipInputStream(BufferedInputStream(ByteArrayInputStream(rawBytes))).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    entryCount++
                    if (entryCount > MAX_ZIP_ENTRIES) {
                        errors += "Archive exceeds $MAX_ZIP_ENTRIES entries limit."
                        break
                    }
                    val entryName = entry.name.replace('\\', '/')
                    if (entryName.startsWith("/") || entryName.contains("..") || entryName.contains("\u0000")) {
                        errors += "Blocked path traversal attempt in archive entry '$entryName'."
                        break
                    }
                    if (!entry.isDirectory) {
                        val buf = ByteArray(8192)
                        val out = ByteArrayOutputStream()
                        var entryBytes = 0L
                        while (true) {
                            val n = zis.read(buf)
                            if (n <= 0) break
                            entryBytes += n
                            totalDecompressed += n
                            if (entryBytes > MAX_ENTRY_UNCOMPRESSED_BYTES) {
                                errors += "Archive entry '$entryName' exceeds 8 MB single-file decompression limit."
                                break
                            }
                            if (totalDecompressed > MAX_UNCOMPRESSED_BYTES) {
                                errors += "Archive decompression exceeds 16 MB safety cap."
                                break
                            }
                            out.write(buf, 0, n)
                        }
                        if (errors.isNotEmpty()) break
                        files[entryName] = out.toByteArray()
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }.onFailure {
            errors += "Corrupted archive: ${it.localizedMessage}"
        }

        if (errors.isNotEmpty()) {
            return PackageInspectionResult(
                isValidForPreview = false,
                isExecutableInAkari = false,
                format = format,
                fileName = fileName,
                sizeBytes = rawBytes.size.toLong(),
                sha256 = sha256,
                candidateManifest = null,
                extractedFiles = emptyMap(),
                validationErrors = errors,
                validationWarnings = warnings,
            )
        }

        val hasDex = files.keys.any { it.endsWith(".dex") || it.endsWith(".so") }
        if (hasDex) {
            errors += "Executable .dex or native .so binaries are not permitted inside .akari/.zip bundles."
        }

        val manifestBytes = files["manifest.json"] ?: files.entries.firstOrNull { it.key.endsWith("/manifest.json") }?.value
        if (manifestBytes == null) {
            errors += "Missing manifest.json inside archive."
        }

        val parsedManifest = manifestBytes?.let { bytes ->
            runCatching {
                json.decodeFromString(ExtensionManifest.serializer(), bytes.toString(Charsets.UTF_8))
            }.getOrElse {
                errors += "Invalid manifest.json schema: ${it.localizedMessage}"
                null
            }
        }

        val scriptEntry = files["source.js"] ?: files["index.js"]
            ?: files.entries.firstOrNull { it.key.endsWith(".js") }?.value
        val finalManifest = parsedManifest?.let { m ->
            val mergedScript = if (m.scriptBody.isBlank() && scriptEntry != null) scriptEntry.toString(Charsets.UTF_8) else m.scriptBody
            m.copy(
                scriptBody = mergedScript,
                checksumSha256 = sha256,
                installSource = "SAF_IMPORT",
                isApprovedByUser = false,
                isEnabled = false,
            )
        }

        if (finalManifest != null) {
            val sec = ExtensionSecurityValidator.validate(finalManifest)
            errors += sec.errors
            warnings += sec.warnings
        }

        val wasmEntry = files["module.wasm"] ?: files.entries.firstOrNull { it.key.endsWith(".wasm") }?.value
        var containsWasm = false
        if (wasmEntry != null) {
            containsWasm = true
            val wasmValid = wasmEntry.size in 8..(8 * 1024 * 1024) &&
                wasmEntry[0] == 0x00.toByte() &&
                wasmEntry[1] == 0x61.toByte() &&
                wasmEntry[2] == 0x73.toByte() &&
                wasmEntry[3] == 0x6D.toByte() &&
                wasmEntry[4] == 0x01.toByte() &&
                wasmEntry[5] == 0x00.toByte() &&
                wasmEntry[6] == 0x00.toByte() &&
                wasmEntry[7] == 0x00.toByte()
            if (!wasmValid) {
                errors += "Invalid WebAssembly binary magic/version header in bundled .wasm file."
            } else {
                warnings += "Contains WASM binary (${wasmEntry.size} bytes). AKARI performs validation only; in-app WASI execution is unsupported."
            }
        }

        val executable = isExecutableInAkari(errors, finalManifest, containsWasm)

        return PackageInspectionResult(
            isValidForPreview = errors.isEmpty() && finalManifest != null,
            isExecutableInAkari = executable,
            format = format,
            fileName = fileName,
            sizeBytes = rawBytes.size.toLong(),
            sha256 = sha256,
            candidateManifest = finalManifest,
            extractedFiles = files,
            validationErrors = errors,
            validationWarnings = warnings,
        )
    }

    private fun inspectJsonManifest(fileName: String, rawBytes: ByteArray, sha256: String): PackageInspectionResult {
        val text = rawBytes.toString(Charsets.UTF_8).trim()
        // Detect Legado bookSource.json format (object or array containing bookSourceName/bookSourceUrl)
        val legadoPair: Pair<ExtensionManifest, String?>? = runCatching {
            val obj = when {
                text.startsWith("[") -> org.json.JSONArray(text).optJSONObject(0)
                text.startsWith("{") -> org.json.JSONObject(text)
                else -> null
            }
            if (obj != null && (obj.has("bookSourceName") || obj.has("bookSourceUrl"))) {
                val (mapped, warn) = DeclarativeJsoupRuntimeAdapter.mapLegadoBookSource(obj)
                if (mapped != null) mapped to warn else null
            } else null
        }.getOrNull()

        val parsed = legadoPair?.first ?: runCatching {
            json.decodeFromString(ExtensionManifest.serializer(), text)
        }.getOrElse { err ->
            return reject(
                fileName,
                rawBytes.size.toLong(),
                ImportedPackageFormat.JSON_MANIFEST,
                "Invalid JSON extension manifest: ${err.localizedMessage}",
                sha256 = sha256,
            )
        }
        val candidate = parsed.copy(
            checksumSha256 = sha256,
            installSource = "SAF_IMPORT",
            isApprovedByUser = false,
            isEnabled = false,
        )
        val sec = ExtensionSecurityValidator.validate(candidate)
        val executable = isExecutableInAkari(sec.errors, candidate, containsWasm = false)
        val notes = buildList {
            addAll(sec.warnings)
            legadoPair?.second?.let { add(it) }
            add("JSON declarative manifest (contains no native binary code).")
        }
        return PackageInspectionResult(
            isValidForPreview = sec.isValid,
            isExecutableInAkari = executable,
            format = ImportedPackageFormat.JSON_MANIFEST,
            fileName = fileName,
            sizeBytes = rawBytes.size.toLong(),
            sha256 = sha256,
            candidateManifest = candidate,
            extractedFiles = mapOf("manifest.json" to rawBytes),
            validationErrors = sec.errors,
            validationWarnings = notes,
        )
    }

    private fun inspectStandaloneJs(fileName: String, rawBytes: ByteArray, sha256: String): PackageInspectionResult {
        val script = rawBytes.toString(Charsets.UTF_8)
        val baseName = fileName.substringBeforeLast('.').lowercase().replace(Regex("[^a-z0-9._-]"), "_").ifBlank { "js_import" }
        val urlMatch = Regex("""https://[a-zA-Z0-9.-]+(?:/[^\s'"]*)?""").find(script)?.value ?: "https://example.org"
        val candidate = ExtensionManifest(
            id = baseName,
            name = fileName.substringBeforeLast('.').ifBlank { "Imported JS" },
            version = "1.0.0",
            ecosystem = "AKARI_JS",
            mediaTypes = listOf(MediaType.MANGA, MediaType.NOVEL),
            baseUrl = urlMatch,
            permissions = listOf(ExtensionPermissionManager.PERM_NETWORK_PUBLIC_HTTPS, ExtensionPermissionManager.PERM_DOM_EXTRACT),
            scriptBody = script,
            runtimeId = "quickjs_sandbox",
            installSource = "SAF_DEV_JS",
            checksumSha256 = sha256,
        )
        val sec = ExtensionSecurityValidator.validate(candidate)
        return PackageInspectionResult(
            isValidForPreview = sec.isValid,
            isExecutableInAkari = sec.isValid,
            format = ImportedPackageFormat.JS_SCRIPT,
            fileName = fileName,
            sizeBytes = rawBytes.size.toLong(),
            sha256 = sha256,
            candidateManifest = candidate,
            extractedFiles = mapOf("source.js" to rawBytes),
            validationErrors = sec.errors,
            validationWarnings = sec.warnings + "Standalone .js developer import; verify baseUrl and target permissions before approving.",
        )
    }

    private fun inspectApkArchive(
        context: Context?,
        fileName: String,
        rawBytes: ByteArray,
        sha256: String,
    ): PackageInspectionResult {
        var pkgMeta = "Android APK archive (${rawBytes.size / 1024} KB)"
        if (context != null) {
            runCatching {
                val inspector = ApkMetadataRuntimeAdapter(context)
                val zipSummary = inspector.inspectApkBytesReadOnly(rawBytes)
                pkgMeta = zipSummary.summary
                val tmp = File.createTempFile("akari_apk_inspect_", ".apk", context.cacheDir)
                try {
                    tmp.writeBytes(rawBytes)
                    inspector.inspectApkFileReadOnly(tmp)?.let { pmMeta ->
                        pkgMeta = "$pmMeta · ${zipSummary.summary}"
                    }
                } finally {
                    tmp.delete()
                }
            }
        }
        return PackageInspectionResult(
            isValidForPreview = false,
            isExecutableInAkari = false,
            format = ImportedPackageFormat.APK_ARCHIVE,
            fileName = fileName,
            sizeBytes = rawBytes.size.toLong(),
            sha256 = sha256,
            candidateManifest = null,
            extractedFiles = emptyMap(),
            validationErrors = listOf(
                "Inspected '$pkgMeta'. Direct .apk DEX execution is blocked inside AKARI for security and Google Play compliance. Connect a Suwayomi-Server companion or convert the source website to .akari via AI Extension Builder.",
            ),
            validationWarnings = emptyList(),
        )
    }

    private fun readBoundedBytes(context: Context, uri: Uri, maxBytes: Int): ByteArray? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { raw ->
            val buf = ByteArray(8192)
            val out = ByteArrayOutputStream()
            var total = 0
            while (true) {
                val n = raw.read(buf)
                if (n <= 0) break
                total += n
                if (total > maxBytes) return null
                out.write(buf, 0, n)
            }
            out.toByteArray()
        }
    }.getOrNull()

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun isExecutableInAkari(
        errors: List<String>,
        manifest: ExtensionManifest?,
        containsWasm: Boolean,
    ): Boolean {
        if (errors.isNotEmpty() || manifest == null || containsWasm) return false
        val eco = EcosystemRegistry.findById(manifest.ecosystem) ?: return false
        val runtime = ExtensionRuntimeRegistry.findById(manifest.runtimeId) ?: return false
        if (!ExtensionCompatibilityResolver.isRuntimeAllowedForEcosystem(eco, runtime)) return false
        val capabilityOk = runtime.capabilityLevel == akari.core.media.RuntimeCapabilityLevel.FULL_EXECUTION ||
            runtime.capabilityLevel == akari.core.media.RuntimeCapabilityLevel.LIMITED_BRIDGE
        val ecoEligible = eco.compatibilityLevel in setOf(
            akari.core.media.EcosystemCompatibilityLevel.RUNTIME_AVAILABLE,
            akari.core.media.EcosystemCompatibilityLevel.INSTALLABLE,
            akari.core.media.EcosystemCompatibilityLevel.EXECUTION_VERIFIED,
            akari.core.media.EcosystemCompatibilityLevel.FULLY_COMPATIBLE,
        )
        return capabilityOk && ecoEligible
    }

    private fun reject(
        fileName: String,
        size: Long,
        format: ImportedPackageFormat,
        reason: String,
        sha256: String = "",
    ) = PackageInspectionResult(
        isValidForPreview = false,
        isExecutableInAkari = false,
        format = format,
        fileName = fileName,
        sizeBytes = size,
        sha256 = sha256,
        candidateManifest = null,
        extractedFiles = emptyMap(),
        validationErrors = listOf(reason),
        validationWarnings = emptyList(),
    )
}
