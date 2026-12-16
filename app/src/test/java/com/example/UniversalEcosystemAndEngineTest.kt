package com.example

import com.example.universal.AdapterRegistry
import com.example.universal.AkariSettingsValidator
import com.example.universal.CompatibilityLevel
import com.example.universal.ContentType
import com.example.universal.DeclarativeParserSpec
import com.example.universal.EcosystemId
import com.example.universal.HostPlatform
import com.example.universal.InstalledExtensionState
import com.example.universal.PackageFormat
import com.example.universal.SignedUniversalRepositoryDocument
import com.example.universal.SignatureVerifier
import com.example.universal.UniversalExtensionEngine
import com.example.universal.UniversalExtensionManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64

class UniversalEcosystemAndEngineTest {

    private val engine = UniversalExtensionEngine()

    @Test
    fun all33EcosystemsAreRegisteredAndDistinct() {
        val catalog = AdapterRegistry.builtInEcosystemCatalog()
        val expectedIds = EcosystemId.entries.filter { it != EcosystemId.UNKNOWN }.toSet()
        assertEquals(33, catalog.size)
        assertEquals(33, expectedIds.size)
        assertEquals(expectedIds, catalog.map { it.id }.toSet())
    }

    @Test
    fun compileBuilderSpecValidatesAndRoundTripsJson() {
        val result = engine.compileBuilderSpec(
            id = "org.akari.test.mangadex",
            name = "Test MangaDex Adapter",
            version = "1.2.0",
            ecosystem = EcosystemId.WEB_API,
            contentType = ContentType.MANGA,
            baseUrl = "https://api.mangadex.org/",
            searchPath = "/manga?title={query}",
            itemsJsonPath = "data",
            titleField = "attributes.title.en",
            idField = "id",
            coverField = "type",
            authorField = "attributes.status",
            language = "en",
            dependenciesRaw = "org.akari.core.auth, org.akari.core.dns",
        )
        assertTrue(result.isSuccess)
        val manifest = result.getOrThrow()
        assertEquals("https://api.mangadex.org", manifest.parserSpec?.baseUrl)
        assertEquals(listOf("org.akari.core.auth", "org.akari.core.dns"), manifest.dependencies)

        val encoded = engine.exportExtensionJson(manifest)
        val decoded = engine.importExtensionJson(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(manifest.id, decoded.getOrThrow().id)
        assertEquals(manifest.parserSpec, decoded.getOrThrow().parserSpec)
    }

    @Test
    fun builderRejectsInsecureHttpBaseUrl() {
        val result = engine.compileBuilderSpec(
            id = "org.akari.bad",
            name = "Insecure Source",
            version = "1.0.0",
            ecosystem = EcosystemId.WEB_API,
            contentType = ContentType.MANGA,
            baseUrl = "http://insecure.example.com",
            searchPath = "/search",
            itemsJsonPath = "items",
            titleField = "title",
            idField = "id",
            coverField = "cover",
            authorField = "author",
            language = "en",
            dependenciesRaw = "",
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun parseDeclarativeJsonExtractsNestedFields() {
        val raw = """
            {
              "result": "ok",
              "data": [
                {
                  "id": "m-101",
                  "type": "manga",
                  "attributes": {
                    "title": { "en": "Orbital Wind" },
                    "status": "ongoing"
                  }
                }
              ]
            }
        """.trimIndent()
        val spec = DeclarativeParserSpec(
            baseUrl = "https://api.example.org",
            itemsJsonPath = "data",
            titleField = "attributes.title.en",
            idField = "id",
            coverField = "type",
            authorField = "attributes.status",
        )
        val items = engine.parseDeclarativeJson(raw, spec, "ext.1", "Example")
        assertEquals(1, items.size)
        assertEquals("m-101", items[0].remoteId)
        assertEquals("Orbital Wind", items[0].title)
        assertEquals("ongoing", items[0].author)
    }

    @Test
    fun languageDetectionHandlesJapaneseKoreanChineseAndLatin() {
        assertEquals("ja", engine.detectLanguageFromText("こんにちは世界"))
        assertEquals("ko", engine.detectLanguageFromText("안녕하세요"))
        assertEquals("zh", engine.detectLanguageFromText("中文小说测试"))
        assertEquals("en", engine.detectLanguageFromText("The Lantern Chronicles"))
    }

    @Test
    fun selfTestDetectsMissingDepsAndOpenCircuitBreaker() {
        val manifest = UniversalExtensionManifest(
            id = "org.akari.dep.test",
            name = "Dependent Adapter",
            version = "1.0.0",
            ecosystem = EcosystemId.MIHON,
            contentTypes = listOf(ContentType.MANGA),
            packageFormat = PackageFormat.DECLARATIVE_JSON,
            dependencies = listOf("org.akari.base"),
            permissions = listOf("INTERNET"),
            parserSpec = DeclarativeParserSpec(baseUrl = "https://example.org"),
        )
        val brokenState = InstalledExtensionState(
            manifest = manifest,
            installed = true,
            enabled = true,
            permissionsApproved = false,
            circuitOpen = true,
            crashCount = 3,
        )
        val failReport = engine.runCompatibilitySelfTest(brokenState, installedIds = setOf(manifest.id))
        assertFalse(failReport.passed)
        assertEquals(3, failReport.issues.size)

        val healthyState = brokenState.copy(permissionsApproved = true, circuitOpen = false, crashCount = 0)
        val passReport = engine.runCompatibilitySelfTest(healthyState, installedIds = setOf(manifest.id, "org.akari.base"))
        assertTrue(passReport.passed)
        assertEquals(CompatibilityLevel.BRIDGED, passReport.compatibilityLevel)
    }

    @Test
    fun rsaSha256SignatureVerificationValidatesPayloadAndFingerprint() {
        val keyGen = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
        val pair = keyGen.generateKeyPair()
        val pubBytes = pair.public.encoded
        val pubB64 = Base64.getEncoder().encodeToString(pubBytes)
        val expectedFingerprint = SignatureVerifier.sha256Hex(pubBytes)

        val payload = """{"schemaVersion":1,"repositoryId":"repo.test","extensions":[]}"""
        val sig = Signature.getInstance("SHA256withRSA").apply {
            initSign(pair.private)
            update(payload.toByteArray(Charsets.UTF_8))
        }.sign()
        val sigB64 = Base64.getEncoder().encodeToString(sig)

        val doc = SignedUniversalRepositoryDocument(
            publicKeyBase64 = pubB64,
            signatureBase64 = sigB64,
            payloadJson = payload,
        )
        assertTrue(SignatureVerifier.verifyRsaSha256(doc, expectedFingerprint))
        assertFalse(SignatureVerifier.verifyRsaSha256(doc, "0".repeat(64)))
        assertFalse(SignatureVerifier.verifyRsaSha256(doc.copy(payloadJson = "${payload}tampered"), expectedFingerprint))
    }

    @Test
    fun adapterRegistryIsolatesNonAndroidHost() {
        val manifest = UniversalExtensionManifest(
            id = "org.akari.mihon.sample",
            name = "Sample",
            version = "1.0.0",
            ecosystem = EcosystemId.MIHON,
        )
        assertTrue(AdapterRegistry.resolve(manifest, HostPlatform.ANDROID).isSupported)
        assertFalse(AdapterRegistry.resolve(manifest, HostPlatform.IOS).isSupported)
    }

    @Test
    fun repositoryValidatorRejectsMalformedInputs() {
        val issues = AkariSettingsValidator.validateRepositoryInput(
            id = "!",
            name = "",
            indexUrl = "http://user:pass@bad.org/index.json",
            catalogueUrl = "ftp://bad.org",
            signingKeyFingerprint = "1234",
            mihonStoreIndexUrl = "http://not-https.org",
        )
        assertEquals(6, issues.size)
    }
}
