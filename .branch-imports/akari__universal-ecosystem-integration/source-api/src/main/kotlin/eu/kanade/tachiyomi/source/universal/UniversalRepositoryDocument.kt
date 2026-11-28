package eu.kanade.tachiyomi.source.universal

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.nio.charset.CodingErrorAction
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.interfaces.RSAPublicKey
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

@Serializable
data class SignedUniversalRepositoryDocument(
    val format: String,
    val publicKey: String,
    val payload: String,
    val signature: String,
) {
    companion object {
        const val FORMAT = "akari-signed-document-v1"
    }
}

sealed interface RepositoryDocumentResult {
    data class Valid(
        val payload: String,
        val signatureVerified: Boolean,
    ) : RepositoryDocumentResult

    data class Invalid(val issues: List<RepositoryIssue>) : RepositoryDocumentResult
}

object UniversalRepositoryDocumentVerifier {
    const val MAX_DOCUMENT_BYTES = 1_000_000
    const val MAX_SIGNED_DOCUMENT_BYTES = 1_400_000

    private const val MAX_PUBLIC_KEY_BYTES = 16_384
    private const val MAX_SIGNATURE_BYTES = 1_024
    private const val MIN_RSA_KEY_BITS = 2_048
    private const val MAX_RSA_KEY_BITS = 8_192

    private val envelopeJson = Json {
        ignoreUnknownKeys = false
        isLenient = false
    }

    fun verify(document: ByteArray, expectedFingerprint: String?): RepositoryDocumentResult {
        if (document.size > MAX_SIGNED_DOCUMENT_BYTES) {
            return invalid("document", "Repository document exceeds the signed document size limit")
        }

        val documentText = decodeUtf8(document)
        val root = documentText?.let {
            runCatching { Json.parseToJsonElement(it) as? JsonObject }.getOrNull()
        }
        val format = (root?.get("format") as? JsonPrimitive)?.contentOrNull

        if (format == null) {
            if (expectedFingerprint != null) {
                return invalid("signature", "This repository requires a signed document")
            }
            if (document.size > MAX_DOCUMENT_BYTES) {
                return invalid("document", "Repository document exceeds the 1 MB size limit")
            }
            return documentText?.let { RepositoryDocumentResult.Valid(it, signatureVerified = false) }
                ?: invalid("document", "Repository document is not valid UTF-8")
        }

        if (format != SignedUniversalRepositoryDocument.FORMAT) {
            return invalid("format", "Unsupported signed repository document format")
        }
        if (expectedFingerprint == null) {
            return invalid("signature", "Pin this repository's SHA-256 signing-key fingerprint before syncing")
        }

        val envelope = runCatching {
            envelopeJson.decodeFromString<SignedUniversalRepositoryDocument>(documentText)
        }.getOrElse {
            return invalid("signature", "Signed repository document is malformed")
        }

        val publicKeyBytes = decodeBase64(envelope.publicKey)
            ?: return invalid("publicKey", "Repository signing key is not valid Base64")
        if (publicKeyBytes.size > MAX_PUBLIC_KEY_BYTES) {
            return invalid("publicKey", "Repository signing key exceeds the size limit")
        }
        val fingerprint = sha256(publicKeyBytes)
        if (!fingerprint.equals(expectedFingerprint, ignoreCase = true)) {
            return invalid("publicKey", "Repository signing key does not match the pinned fingerprint")
        }

        val payloadBytes = decodeBase64(envelope.payload)
            ?: return invalid("payload", "Signed repository payload is not valid Base64")
        if (payloadBytes.size > MAX_DOCUMENT_BYTES) {
            return invalid("payload", "Signed repository payload exceeds the 1 MB size limit")
        }
        val payload = decodeUtf8(payloadBytes)
            ?: return invalid("payload", "Signed repository payload is not valid UTF-8")

        val signatureBytes = decodeBase64(envelope.signature)
            ?: return invalid("signature", "Repository signature is not valid Base64")
        if (signatureBytes.size > MAX_SIGNATURE_BYTES) {
            return invalid("signature", "Repository signature exceeds the size limit")
        }

        val verified = runCatching {
            val key = KeyFactory.getInstance("RSA")
                .generatePublic(X509EncodedKeySpec(publicKeyBytes)) as? RSAPublicKey
                ?: return@runCatching false
            if (key.modulus.bitLength() !in MIN_RSA_KEY_BITS..MAX_RSA_KEY_BITS) {
                return@runCatching false
            }
            Signature.getInstance("SHA256withRSA").run {
                initVerify(key)
                update(payloadBytes)
                verify(signatureBytes)
            }
        }.getOrDefault(false)
        if (!verified) return invalid("signature", "Repository document signature is invalid")

        return RepositoryDocumentResult.Valid(payload, signatureVerified = true)
    }

    fun fingerprint(publicKey: ByteArray): String = sha256(publicKey)

    private fun decodeBase64(value: String): ByteArray? = runCatching {
        Base64.getDecoder().decode(value)
    }.getOrNull()

    private fun decodeUtf8(bytes: ByteArray): String? = runCatching {
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(java.nio.ByteBuffer.wrap(bytes))
            .toString()
    }.getOrNull()

    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val digits = "0123456789abcdef"
        return buildString(digest.size * 2) {
            digest.forEach { byte ->
                val value = byte.toInt() and 0xff
                append(digits[value ushr 4])
                append(digits[value and 0x0f])
            }
        }
    }

    private fun invalid(field: String, message: String) =
        RepositoryDocumentResult.Invalid(listOf(RepositoryIssue(field, message)))
}
