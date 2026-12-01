package com.akari.reader.core.ecosystem

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class ProtoSchemaDescriptor(
    val schemaId: String,
    val version: String,
    val ecosystemId: String,
    val officialSchemaUrl: String,
    val rootRequiredFields: Set<Int>,
    val entryMessageFieldTag: Int,
    val entryRequiredFields: Set<Int>,
    val magicSignature: String? = null,
)

data class ProtoDecodedExtensionEntry(
    val id: String,
    val name: String,
    val ecosystemId: String,
    val version: String,
    val runtimeTypeRaw: String,
    val packageUrl: String,
    val endpointUrl: String,
    val sha256: String,
    val abis: List<String> = emptyList(),
    val minSdk: Int = 30,
)

data class ProtoRepoParseResult(
    val isSupported: Boolean,
    val schemaId: String? = null,
    val schemaVersion: String? = null,
    val repoName: String = "",
    val entries: List<ProtoDecodedExtensionEntry> = emptyList(),
    val statusBanner: String,
)

/**
 * Strict Protocol Buffer (.pb) wire-format parser & schema verifier.
 *
 * Security & correctness rule:
 * Never guess an arbitrary binary file's schema. Only decode `.pb` payloads whose
 * wire layout, required fields, and schema signature strictly validate against a
 * registered `.proto` descriptor. Unrecognized binaries return [isSupported = false]
 * with status `"UNSUPPORTED FORMAT — SCHEMA MISSING"`.
 */
object ProtobufRepoParser {

    const val STATUS_SCHEMA_MISSING = "UNSUPPORTED FORMAT — SCHEMA MISSING"

    val registeredSchemas: List<ProtoSchemaDescriptor> = listOf(
        ProtoSchemaDescriptor(
            schemaId = "akari.extension.repo.v1",
            version = "1.0",
            ecosystemId = "akari_universal",
            officialSchemaUrl = "https://raw.githubusercontent.com/akari-reader/schemas/main/akari_extension_repo_v1.proto",
            rootRequiredFields = setOf(1, 2), // 1 = magicHeader, 2 = repoName
            entryMessageFieldTag = 4, // 4 = repeated ExtensionEntry
            entryRequiredFields = setOf(1, 2), // 1 = id, 2 = name
            magicSignature = "AKARI_PB_REPO_V1",
        ),
        ProtoSchemaDescriptor(
            schemaId = "mihon.tachiyomi.repo.v1",
            version = "1.0",
            ecosystemId = "mihon",
            officialSchemaUrl = "https://raw.githubusercontent.com/mihonapp/mihon/main/schema/repo_v1.proto",
            rootRequiredFields = setOf(1, 2), // 1 = schemaTag, 2 = repoTitle
            entryMessageFieldTag = 3, // 3 = repeated MihonExtensionEntry
            entryRequiredFields = setOf(1, 2, 3), // 1 = pkg, 2 = name, 3 = apk/url
            magicSignature = "MIHON_PB_V1",
        ),
    )

    fun findOfficialSchemaByHeader(schemaHeader: String?): ProtoSchemaDescriptor? {
        if (schemaHeader.isNullOrBlank()) return null
        val normalized = schemaHeader.trim()
        return registeredSchemas.firstOrNull {
            it.schemaId.equals(normalized, ignoreCase = true) ||
                normalized.contains(it.schemaId, ignoreCase = true)
        }
    }

    fun parseStrict(
        bytes: ByteArray,
        declaredSchemaHeader: String? = null,
    ): ProtoRepoParseResult {
        if (bytes.isEmpty()) {
            return ProtoRepoParseResult(
                isSupported = false,
                statusBanner = "$STATUS_SCHEMA_MISSING (empty binary payload)",
            )
        }

        // Reject text/HTML/JSON masquerading as .pb
        val headText = bytes.take(64).toByteArray().decodeToString().trimStart()
        if (headText.startsWith("<") || headText.startsWith("{") || headText.startsWith("[")) {
            return ProtoRepoParseResult(
                isSupported = false,
                statusBanner = "$STATUS_SCHEMA_MISSING (payload is text/HTML/JSON, not valid protobuf binary)",
            )
        }

        val rootFields = decodeMessageFields(bytes)
            ?: return ProtoRepoParseResult(
                isSupported = false,
                statusBanner = "$STATUS_SCHEMA_MISSING (invalid protobuf wire framing)",
            )

        val candidates = declaredSchemaHeader?.let { hdr ->
            findOfficialSchemaByHeader(hdr)?.let { listOf(it) } ?: emptyList()
        } ?: registeredSchemas

        if (declaredSchemaHeader != null && candidates.isEmpty()) {
            return ProtoRepoParseResult(
                isSupported = false,
                statusBanner = "$STATUS_SCHEMA_MISSING (declared schema '$declaredSchemaHeader' not verified)",
            )
        }

        for (schema in candidates) {
            val decoded = tryDecodeWithSchema(rootFields, schema)
            if (decoded != null) {
                return decoded
            }
        }

        return ProtoRepoParseResult(
            isSupported = false,
            statusBanner = STATUS_SCHEMA_MISSING,
        )
    }

    private fun tryDecodeWithSchema(
        rootFields: List<WireField>,
        schema: ProtoSchemaDescriptor,
    ): ProtoRepoParseResult? {
        val fieldNumbers = rootFields.map { it.fieldNumber }.toSet()
        if (!schema.rootRequiredFields.all { it in fieldNumbers }) return null

        val magicField = rootFields.firstOrNull { it.fieldNumber == 1 && it.wireType == WIRE_LENGTH_DELIMITED }
            ?.bytesValue?.let { decodeStrictUtf8(it) }
            ?: return null

        if (schema.magicSignature != null && magicField != schema.magicSignature) {
            return null
        }

        val repoName = rootFields.firstOrNull { it.fieldNumber == 2 && it.wireType == WIRE_LENGTH_DELIMITED }
            ?.bytesValue?.let { decodeStrictUtf8(it) }
            ?: return null

        if (repoName.isBlank()) return null

        val entryRawMessages = rootFields
            .filter { it.fieldNumber == schema.entryMessageFieldTag && it.wireType == WIRE_LENGTH_DELIMITED }

        if (entryRawMessages.isEmpty()) return null

        val parsedEntries = mutableListOf<ProtoDecodedExtensionEntry>()
        for (entryField in entryRawMessages) {
            val subFields = decodeMessageFields(entryField.bytesValue ?: return null) ?: return null
            val subTags = subFields.map { it.fieldNumber }.toSet()
            if (!schema.entryRequiredFields.all { it in subTags }) return null

            val entry = if (schema.schemaId == "akari.extension.repo.v1") {
                decodeAkariEntry(subFields) ?: return null
            } else {
                decodeMihonEntry(subFields) ?: return null
            }
            parsedEntries.add(entry)
        }

        return ProtoRepoParseResult(
            isSupported = true,
            schemaId = schema.schemaId,
            schemaVersion = schema.version,
            repoName = repoName,
            entries = parsedEntries,
            statusBanner = "Decoded ${parsedEntries.size} extension(s) via verified ${schema.schemaId}",
        )
    }

    private fun decodeAkariEntry(fields: List<WireField>): ProtoDecodedExtensionEntry? {
        val id = fields.stringField(1) ?: return null
        val name = fields.stringField(2) ?: return null
        if (id.isBlank() || name.isBlank()) return null
        val ecosystemId = fields.stringField(3) ?: "mihon"
        val version = fields.stringField(4) ?: "1.0.0"
        val runtimeRaw = fields.stringField(5) ?: "HTTP_API_BRIDGE"
        val packageUrl = fields.stringField(6).orEmpty()
        val endpointUrl = fields.stringField(7).orEmpty()
        val sha256 = fields.stringField(8).orEmpty()
        val abisRaw = fields.stringField(9).orEmpty()
        val minSdk = fields.varintField(10)?.toInt() ?: 30
        return ProtoDecodedExtensionEntry(
            id = id,
            name = name,
            ecosystemId = ecosystemId,
            version = version,
            runtimeTypeRaw = runtimeRaw,
            packageUrl = packageUrl,
            endpointUrl = endpointUrl,
            sha256 = sha256,
            abis = abisRaw.split(",").map { it.trim() }.filter { it.isNotBlank() },
            minSdk = minSdk,
        )
    }

    private fun decodeMihonEntry(fields: List<WireField>): ProtoDecodedExtensionEntry? {
        val pkg = fields.stringField(1) ?: return null
        val name = fields.stringField(2) ?: return null
        val apkOrUrl = fields.stringField(3) ?: return null
        if (pkg.isBlank() || name.isBlank()) return null
        val version = fields.stringField(4) ?: "1.0.0"
        val sha256 = fields.stringField(5).orEmpty()
        val lang = fields.stringField(6) ?: "all"
        return ProtoDecodedExtensionEntry(
            id = "pb_mihon_${pkg}_$lang",
            name = name,
            ecosystemId = "mihon",
            version = version,
            runtimeTypeRaw = if (apkOrUrl.endsWith(".apk", ignoreCase = true)) {
                "NATIVE_BINARY_UNSUPPORTED"
            } else {
                "HTTP_API_BRIDGE"
            },
            packageUrl = apkOrUrl,
            endpointUrl = apkOrUrl,
            sha256 = sha256,
        )
    }

    /**
     * Helper to build deterministic `akari.extension.repo.v1` protobuf wire payloads
     * (used by tests & local export).
     */
    fun encodeAkariRepoV1(
        repoName: String,
        entries: List<ProtoDecodedExtensionEntry>,
    ): ByteArray {
        val out = ByteArrayOutputStream()
        writeLengthDelimited(out, 1, "AKARI_PB_REPO_V1".encodeToByteArray())
        writeLengthDelimited(out, 2, repoName.encodeToByteArray())
        writeLengthDelimited(out, 3, "1.0".encodeToByteArray())
        entries.forEach { entry ->
            val msg = ByteArrayOutputStream()
            writeLengthDelimited(msg, 1, entry.id.encodeToByteArray())
            writeLengthDelimited(msg, 2, entry.name.encodeToByteArray())
            writeLengthDelimited(msg, 3, entry.ecosystemId.encodeToByteArray())
            writeLengthDelimited(msg, 4, entry.version.encodeToByteArray())
            writeLengthDelimited(msg, 5, entry.runtimeTypeRaw.encodeToByteArray())
            if (entry.packageUrl.isNotBlank()) writeLengthDelimited(msg, 6, entry.packageUrl.encodeToByteArray())
            if (entry.endpointUrl.isNotBlank()) writeLengthDelimited(msg, 7, entry.endpointUrl.encodeToByteArray())
            if (entry.sha256.isNotBlank()) writeLengthDelimited(msg, 8, entry.sha256.encodeToByteArray())
            if (entry.abis.isNotEmpty()) writeLengthDelimited(msg, 9, entry.abis.joinToString(",").encodeToByteArray())
            writeVarintField(msg, 10, entry.minSdk.toLong())
            writeLengthDelimited(out, 4, msg.toByteArray())
        }
        return out.toByteArray()
    }

    private data class WireField(
        val fieldNumber: Int,
        val wireType: Int,
        val varintValue: Long = 0L,
        val bytesValue: ByteArray? = null,
    )

    private fun List<WireField>.stringField(number: Int): String? {
        val raw = firstOrNull { it.fieldNumber == number && it.wireType == WIRE_LENGTH_DELIMITED }?.bytesValue
            ?: return null
        return decodeStrictUtf8(raw)
    }

    private fun List<WireField>.varintField(number: Int): Long? =
        firstOrNull { it.fieldNumber == number && it.wireType == WIRE_VARINT }?.varintValue

    private fun decodeStrictUtf8(bytes: ByteArray): String? {
        val decoded = runCatching {
            val decoder = Charsets.UTF_8.newDecoder()
            decoder.decode(ByteBuffer.wrap(bytes)).toString()
        }.getOrNull() ?: return null
        // Reject raw control bytes (except tab/newline) to avoid false matches on random binary garbage
        if (decoded.any { it.code < 0x20 && it != '\n' && it != '\r' && it != '\t' }) {
            return null
        }
        return decoded
    }

    private fun decodeMessageFields(bytes: ByteArray): List<WireField>? {
        val fields = mutableListOf<WireField>()
        var offset = 0
        while (offset < bytes.size) {
            val (tag, afterTag) = readVarint(bytes, offset) ?: return null
            offset = afterTag
            val fieldNumber = (tag ushr 3).toInt()
            val wireType = (tag and 0x07).toInt()
            if (fieldNumber <= 0) return null

            when (wireType) {
                WIRE_VARINT -> {
                    val (value, next) = readVarint(bytes, offset) ?: return null
                    fields.add(WireField(fieldNumber, wireType, varintValue = value))
                    offset = next
                }
                WIRE_FIXED_64 -> {
                    if (offset + 8 > bytes.size) return null
                    val v = ByteBuffer.wrap(bytes, offset, 8).order(ByteOrder.LITTLE_ENDIAN).long
                    fields.add(WireField(fieldNumber, wireType, varintValue = v))
                    offset += 8
                }
                WIRE_LENGTH_DELIMITED -> {
                    val (lenLong, afterLen) = readVarint(bytes, offset) ?: return null
                    if (lenLong < 0 || lenLong > Int.MAX_VALUE) return null
                    val len = lenLong.toInt()
                    if (afterLen + len > bytes.size) return null
                    val slice = bytes.copyOfRange(afterLen, afterLen + len)
                    fields.add(WireField(fieldNumber, wireType, bytesValue = slice))
                    offset = afterLen + len
                }
                WIRE_FIXED_32 -> {
                    if (offset + 4 > bytes.size) return null
                    val v = ByteBuffer.wrap(bytes, offset, 4).order(ByteOrder.LITTLE_ENDIAN).int.toLong()
                    fields.add(WireField(fieldNumber, wireType, varintValue = v))
                    offset += 4
                }
                else -> return null
            }
        }
        return fields
    }

    private fun readVarint(bytes: ByteArray, start: Int): Pair<Long, Int>? {
        var result = 0L
        var shift = 0
        var index = start
        while (index < bytes.size && shift < 64) {
            val b = bytes[index].toInt() and 0xFF
            result = result or ((b and 0x7F).toLong() shl shift)
            index++
            if ((b and 0x80) == 0) {
                return result to index
            }
            shift += 7
        }
        return null
    }

    private fun writeVarintField(out: ByteArrayOutputStream, fieldNumber: Int, value: Long) {
        writeRawVarint(out, ((fieldNumber shl 3) or WIRE_VARINT).toLong())
        writeRawVarint(out, value)
    }

    private fun writeLengthDelimited(out: ByteArrayOutputStream, fieldNumber: Int, payload: ByteArray) {
        writeRawVarint(out, ((fieldNumber shl 3) or WIRE_LENGTH_DELIMITED).toLong())
        writeRawVarint(out, payload.size.toLong())
        out.write(payload)
    }

    private fun writeRawVarint(out: ByteArrayOutputStream, vInput: Long) {
        var v = vInput
        while (true) {
            if ((v and 0x7FL.inv()) == 0L) {
                out.write(v.toInt())
                return
            }
            out.write(((v.toInt() and 0x7F) or 0x80))
            v = v ushr 7
        }
    }

    private const val WIRE_VARINT = 0
    private const val WIRE_FIXED_64 = 1
    private const val WIRE_LENGTH_DELIMITED = 2
    private const val WIRE_FIXED_32 = 5
}
