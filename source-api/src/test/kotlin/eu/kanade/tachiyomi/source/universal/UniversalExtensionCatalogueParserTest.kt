package eu.kanade.tachiyomi.source.universal

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UniversalExtensionCatalogueParserTest {

    private val repository = UniversalRepositoryManifest(
        id = "sample.repo",
        name = "Sample repository",
        indexUrl = "https://example.org/repositories.json",
        ecosystems = setOf(ExtensionEcosystem.MIHON),
        contentTypes = setOf(ExtensionContentType.MANGA),
    )

    private val manifest = UniversalExtensionManifest(
        id = "sample.extension",
        name = "Sample extension",
        version = "1.0.0",
        ecosystem = ExtensionEcosystem.MIHON,
        contentTypes = setOf(ExtensionContentType.MANGA),
        packageFormat = ExtensionPackageFormat.APK,
        capabilities = setOf(ExtensionCapability.CATALOGUE),
        repositoryId = "sample.repo",
    )

    @Test
    fun parsesCatalogueDeclaredByRepository() {
        val result = UniversalExtensionCatalogueParser.parse(
            """{"schemaVersion":1,"extensions":[${kotlinx.serialization.json.Json.encodeToString(manifest)}]}""",
            repository,
        )

        assertTrue(result is ExtensionCatalogueResult.Valid)
        assertEquals(1, (result as ExtensionCatalogueResult.Valid).catalogue.extensions.size)
    }

    @Test
    fun rejectsUndeclaredEcosystemAndContentType() {
        val result = UniversalExtensionCatalogueParser.parse(
            """{"schemaVersion":1,"extensions":[${kotlinx.serialization.json.Json.encodeToString(
                manifest.copy(
                    ecosystem = ExtensionEcosystem.CLOUDSTREAM,
                    contentTypes = setOf(ExtensionContentType.VIDEO),
                ),
            )}]}""",
            repository,
        )

        assertTrue(result is ExtensionCatalogueResult.Invalid)
    }

    @Test
    fun matchesRepositoryIdWithoutCaseSensitivity() {
        val result = UniversalExtensionCatalogueParser.parse(
            """{"schemaVersion":1,"extensions":[${kotlinx.serialization.json.Json.encodeToString(
                manifest.copy(repositoryId = "SAMPLE.REPO"),
            )}]}""",
            repository,
        )

        assertTrue(result is ExtensionCatalogueResult.Valid)
    }

    @Test
    fun rejectsDuplicateIdsWithoutCaseSensitivity() {
        val second = manifest.copy(id = "SAMPLE.EXTENSION")
        val encoded = listOf(manifest, second).joinToString(",") {
            kotlinx.serialization.json.Json.encodeToString(it)
        }
        val result = UniversalExtensionCatalogueParser.parse(
            """{"schemaVersion":1,"extensions":[$encoded]}""",
            repository,
        )

        assertTrue(result is ExtensionCatalogueResult.Invalid)
    }
}
