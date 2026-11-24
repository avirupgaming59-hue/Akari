package eu.kanade.tachiyomi.source.universal

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * A bounded, metadata-only index format. It contains declarations, never executable
 * extension payloads. Network transport and signature verification are separate layers.
 */
@Serializable
data class UniversalRepositoryIndex(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val repositories: List<UniversalRepositoryManifest>,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        const val MAX_REPOSITORIES = 500
        const val MAX_DOCUMENT_CHARS = 1_000_000
    }
}

sealed interface RepositoryIndexResult {
    data class Valid(
        val index: UniversalRepositoryIndex,
        val signatureVerified: Boolean = false,
    ) : RepositoryIndexResult
    data class Invalid(val issues: List<RepositoryIssue>) : RepositoryIndexResult
}

object UniversalRepositoryIndexParser {
    private val json = Json {
        ignoreUnknownKeys = false
        isLenient = false
    }

    fun parse(document: String): RepositoryIndexResult {
        if (document.length > UniversalRepositoryIndex.MAX_DOCUMENT_CHARS) {
            return invalid("document", "Repository index exceeds the 1 MB size limit")
        }

        val index = runCatching {
            json.decodeFromString<UniversalRepositoryIndex>(document)
        }.getOrElse {
            return invalid("document", "Repository index is not valid JSON or does not match the supported schema")
        }

        val issues = buildList {
            if (index.schemaVersion != UniversalRepositoryIndex.CURRENT_SCHEMA_VERSION) {
                add(RepositoryIssue("schemaVersion", "Unsupported repository index schema: ${index.schemaVersion}"))
            }
            if (index.repositories.size > UniversalRepositoryIndex.MAX_REPOSITORIES) {
                add(RepositoryIssue("repositories", "Repository index exceeds the 500 repository limit"))
            }
            index.repositories.forEachIndexed { indexPosition, manifest ->
                manifest.validate().forEach { issue ->
                    add(RepositoryIssue("repositories[$indexPosition].${issue.field}", issue.message))
                }
            }
            val duplicateIds = index.repositories.groupingBy {
                it.id.lowercase()
            }.eachCount().filterValues { it > 1 }.keys
            duplicateIds.forEach { add(RepositoryIssue("repositories", "Duplicate repository ID: $it")) }
            val duplicateUrls = index.repositories
                .groupBy { it.indexUrl.lowercase() }
                .filterValues { it.size > 1 }
                .keys
            duplicateUrls.forEach { add(RepositoryIssue("repositories", "Duplicate repository index URL: $it")) }
        }

        return if (issues.isEmpty()) {
            RepositoryIndexResult.Valid(index)
        } else {
            RepositoryIndexResult.Invalid(issues)
        }
    }

    private fun invalid(field: String, message: String) =
        RepositoryIndexResult.Invalid(listOf(RepositoryIssue(field, message)))
}
