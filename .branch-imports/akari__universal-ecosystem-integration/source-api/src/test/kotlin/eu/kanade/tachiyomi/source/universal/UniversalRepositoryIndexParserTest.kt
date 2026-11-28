package eu.kanade.tachiyomi.source.universal

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UniversalRepositoryIndexParserTest {

    private val validIndex = """
        {
          "schemaVersion": 1,
          "repositories": [
            {
              "id": "sample.repo",
              "name": "Sample repository",
              "indexUrl": "https://example.org/index.json",
              "ecosystems": ["MIHON"],
              "contentTypes": ["MANGA"]
            }
          ]
        }
    """.trimIndent()

    private fun repositoryJson(id: String, indexUrl: String) = """
        {
          "id": "$id",
          "name": "Sample repository",
          "indexUrl": "$indexUrl",
          "ecosystems": ["MIHON"],
          "contentTypes": ["MANGA"]
        }
    """.trimIndent()

    private fun indexWithRepositories(vararg repositories: String) =
        """{"schemaVersion":1,"repositories":[${repositories.joinToString()}]}"""

    @Test
    fun parsesValidMetadataIndex() {
        assertTrue(UniversalRepositoryIndexParser.parse(validIndex) is RepositoryIndexResult.Valid)
    }

    @Test
    fun rejectsMalformedJson() {
        assertTrue(UniversalRepositoryIndexParser.parse("{not-json") is RepositoryIndexResult.Invalid)
    }

    @Test
    fun rejectsUnknownIndexFields() {
        val result = UniversalRepositoryIndexParser.parse(
            """{"schemaVersion":1,"repositories":[],"unexpected":true}""",
        )

        assertTrue(result is RepositoryIndexResult.Invalid)
    }

    @Test
    fun rejectsInvalidManifestInsideIndex() {
        val invalid = validIndex.replace("https://example.org/index.json", "http://example.org/index.json")
        val result = UniversalRepositoryIndexParser.parse(invalid)

        assertTrue(result is RepositoryIndexResult.Invalid)
        assertTrue((result as RepositoryIndexResult.Invalid).issues.any { it.field.contains("indexUrl") })
    }

    @Test
    fun rejectsDuplicateRepositoryIdsAndUrls() {
        val duplicated = indexWithRepositories(
            repositoryJson("sample.repo", "https://example.org/index.json"),
            repositoryJson("sample.repo", "https://example.org/index.json"),
        )
        val result = UniversalRepositoryIndexParser.parse(duplicated)

        assertTrue(result is RepositoryIndexResult.Invalid)
        val issues = (result as RepositoryIndexResult.Invalid).issues
        assertTrue(issues.any { it.message.contains("Duplicate repository ID") })
        assertTrue(issues.any { it.message.contains("Duplicate repository index URL") })
    }

    @Test
    fun rejectsRepositoryIdsThatDifferOnlyByCase() {
        val duplicated = indexWithRepositories(
            repositoryJson("sample.repo", "https://example.org/first.json"),
            repositoryJson("SAMPLE.REPO", "https://example.org/second.json"),
        )
        val result = UniversalRepositoryIndexParser.parse(duplicated)

        assertTrue(result is RepositoryIndexResult.Invalid)
        assertTrue(
            (result as RepositoryIndexResult.Invalid).issues.any {
                it.message.contains("Duplicate repository ID")
            },
        )
    }

    @Test
    fun enforcesDocumentSizeLimit() {
        val oversized = " ".repeat(UniversalRepositoryIndex.MAX_DOCUMENT_CHARS + 1)
        val result = UniversalRepositoryIndexParser.parse(oversized)

        assertTrue(result is RepositoryIndexResult.Invalid)
        assertTrue((result as RepositoryIndexResult.Invalid).issues.any { it.field == "document" })
    }
}
