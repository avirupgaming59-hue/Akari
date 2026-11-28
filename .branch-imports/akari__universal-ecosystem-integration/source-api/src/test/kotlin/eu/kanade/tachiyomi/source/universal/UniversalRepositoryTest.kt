package eu.kanade.tachiyomi.source.universal

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UniversalRepositoryTest {

    private fun validManifest(
        id: String = "test.repo",
        indexUrl: String = "https://example.org/index.json",
    ) = UniversalRepositoryManifest(
        id = id,
        name = "Test repository",
        indexUrl = indexUrl,
        ecosystems = setOf(ExtensionEcosystem.MIHON),
        contentTypes = setOf(ExtensionContentType.MANGA),
    )

    @Test
    fun rejectsNonHttpsAndCredentialBearingUrls() {
        assertTrue(validManifest(indexUrl = "http://example.org/index.json").validate().any { it.field == "indexUrl" })
        assertTrue(
            validManifest(indexUrl = "https://user:pass@example.org/index.json").validate().any {
                it.field ==
                    "indexUrl"
            },
        )
        assertTrue(validManifest(indexUrl = "not a url").validate().any { it.field == "indexUrl" })
        assertTrue(
            validManifest().copy(extensionCatalogueUrl = "http://example.org/catalogue.json")
                .validate().any { it.field == "extensionCatalogueUrl" },
        )
        assertTrue(
            validManifest().copy(mihonStoreIndexUrl = "http://example.org/repo.json")
                .validate().any { it.field == "mihonStoreIndexUrl" },
        )
    }

    @Test
    fun rejectsUnsupportedSchemaAndMissingDeclarations() {
        val issues = validManifest().copy(
            schemaVersion = 99,
            ecosystems = emptySet(),
            contentTypes = emptySet(),
        ).validate()

        assertTrue(issues.any { it.field == "schemaVersion" })
        assertTrue(issues.any { it.field == "ecosystems" })
        assertTrue(issues.any { it.field == "contentTypes" })
    }

    @Test
    fun repositoryStartsDisabledUntilExplicitlyTrusted() {
        val registry = UniversalRepositoryRegistry()
        val result = registry.add(validManifest(), nowEpochMillis = 123L)

        assertTrue(result is RepositoryAddResult.Added)
        val added = (result as RepositoryAddResult.Added).repository
        assertEquals(RepositoryTrust.UNVERIFIED, added.trust)
        assertFalse(added.enabled)

        assertTrue(registry.setEnabled(added.id, true))
        assertFalse(registry.get(added.id)!!.enabled)

        assertTrue(registry.trustByUser(added.id))
        assertEquals(RepositoryTrust.USER_TRUSTED, registry.get(added.id)!!.trust)
        assertTrue(registry.get(added.id)!!.enabled)
    }

    @Test
    fun revokedRepositoryCannotBeReenabledOrRetrusted() {
        val registry = UniversalRepositoryRegistry()
        val added = registry.add(validManifest(), nowEpochMillis = 1L) as RepositoryAddResult.Added

        assertTrue(registry.trustByUser(added.repository.id))
        assertTrue(registry.revoke(added.repository.id))
        assertFalse(registry.get(added.repository.id)!!.enabled)
        assertEquals(RepositoryTrust.REVOKED, registry.get(added.repository.id)!!.trust)

        assertTrue(registry.trustByUser(added.repository.id))
        assertTrue(registry.setEnabled(added.repository.id, true))
        assertEquals(RepositoryTrust.REVOKED, registry.get(added.repository.id)!!.trust)
        assertFalse(registry.get(added.repository.id)!!.enabled)
    }

    @Test
    fun rejectsDuplicateIdsAndUrls() {
        val registry = UniversalRepositoryRegistry()
        assertTrue(registry.add(validManifest(), 1L) is RepositoryAddResult.Added)
        assertEquals(RepositoryAddResult.DuplicateId, registry.add(validManifest(), 2L))
        assertEquals(
            RepositoryAddResult.DuplicateUrl,
            registry.add(validManifest(id = "another.repo"), 3L),
        )
    }

    @Test
    fun removesRepository() {
        val registry = UniversalRepositoryRegistry()
        registry.add(validManifest(), 1L)

        assertTrue(registry.remove("test.repo"))
        assertFalse(registry.remove("test.repo"))
        assertTrue(registry.getAll().isEmpty())
    }
}
