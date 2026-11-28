package eu.kanade.tachiyomi.source.universal

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64

class UniversalRepositoryDocumentVerifierTest {

    private val keyPair: KeyPair by lazy {
        KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
    }

    private val payload = """{"schemaVersion":1,"repositories":[]}"""

    @Test
    fun acceptsDocumentSignedByPinnedKey() {
        val result = verify(signedDocument(payload), fingerprint())

        assertTrue(result is RepositoryDocumentResult.Valid)
        assertEquals(payload, (result as RepositoryDocumentResult.Valid).payload)
        assertTrue(result.signatureVerified)
    }

    @Test
    fun rejectsKeyThatDoesNotMatchPin() {
        val result = verify(signedDocument(payload), "0".repeat(64))

        assertTrue(result is RepositoryDocumentResult.Invalid)
    }

    @Test
    fun rejectsChangedPayload() {
        val envelope = signedEnvelope(payload).copy(
            payload = Base64.getEncoder().encodeToString("""{"schemaVersion":1,"repositories":[{}]}""".toByteArray()),
        )
        val result = verify(Json.encodeToString(envelope).toByteArray(), fingerprint())

        assertTrue(result is RepositoryDocumentResult.Invalid)
    }

    @Test
    fun requiresSignatureWhenRepositoryHasPinnedKey() {
        val result = verify(payload.toByteArray(), fingerprint())

        assertTrue(result is RepositoryDocumentResult.Invalid)
    }

    @Test
    fun requiresPinnedKeyForSignedDocument() {
        val result = verify(signedDocument(payload), null)

        assertTrue(result is RepositoryDocumentResult.Invalid)
        assertFalse((result as RepositoryDocumentResult.Invalid).issues.isEmpty())
    }

    private fun verify(document: ByteArray, fingerprint: String?) =
        UniversalRepositoryDocumentVerifier.verify(document, fingerprint)

    private fun signedDocument(payload: String): ByteArray =
        Json.encodeToString(signedEnvelope(payload)).toByteArray()

    private fun signedEnvelope(payload: String): SignedUniversalRepositoryDocument {
        val payloadBytes = payload.toByteArray()
        val signer = Signature.getInstance("SHA256withRSA")
        signer.initSign(keyPair.private)
        signer.update(payloadBytes)
        return SignedUniversalRepositoryDocument(
            format = SignedUniversalRepositoryDocument.FORMAT,
            publicKey = Base64.getEncoder().encodeToString(keyPair.public.encoded),
            payload = Base64.getEncoder().encodeToString(payloadBytes),
            signature = Base64.getEncoder().encodeToString(signer.sign()),
        )
    }

    private fun fingerprint() = UniversalRepositoryDocumentVerifier.fingerprint(keyPair.public.encoded)
}
