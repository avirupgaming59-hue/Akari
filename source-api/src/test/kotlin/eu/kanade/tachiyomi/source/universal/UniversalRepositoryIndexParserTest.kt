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

    @Test
    fun parsesValidMetadataIndex() {
        assertTrue(UniversalRepositoryIndexParser.parse(validIndex) is RepositoryIndexResult.Valid)
    }

    @Test
    fun rejectsMalformedJson() {
        assertTrue(UniversalRepositoryIndexParser.parse("{not-json") is RepositoryIndexResult.Invalid)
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
        val duplicated = validIndex.replace(
            "          ]",
            """          ,
            {
              "id": "sample.repo",
              "name": "Second repository",
              "indexUrl": "https://example.org/index.json",
              "ecosystems": ["MIHON"],
              "contentTypes": ["MANGA"]
            }
          ]""",
        )
        val result = UniversalRepositoryIndexParser.parse(duplicated)

        assertTrue(result is RepositoryIndexResult.Invalid)
        val issues = (result as RepositoryIndexResult.Invalid).issues
        assertTrue(issues.any { it.message.contains("Duplicate repository ID") })
        assertTrue(issues.any { it.message.contains("Duplicate repository index URL") })
    }

    @Test
    fun enforcesDocumentSizeLimit() {
        val oversized = " ".repeat(UniversalRepositoryIndex.MAX_DOCUMENT_CHARS + 1)
        val result = UniversalRepositoryIndexParser.parse(oversized)

        assertTrue(result is RepositoryIndexResult.Invalid)
        assertTrue((result as RepositoryIndexResult.Invalid).issues.any { it.field == "document" })
    }
}
