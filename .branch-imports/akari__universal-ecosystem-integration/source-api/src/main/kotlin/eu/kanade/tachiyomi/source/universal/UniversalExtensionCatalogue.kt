package eu.kanade.tachiyomi.source.universal

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class UniversalExtensionCatalogue(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val extensions: List<UniversalExtensionManifest>,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        const val MAX_EXTENSIONS = 500
    }
}

sealed interface ExtensionCatalogueResult {
    data class Valid(
        val catalogue: UniversalExtensionCatalogue,
        val signatureVerified: Boolean = false,
    ) : ExtensionCatalogueResult

    data class Invalid(val issues: List<RepositoryIssue>) : ExtensionCatalogueResult
}

object UniversalExtensionCatalogueParser {
    private val json = Json {
        ignoreUnknownKeys = false
        isLenient = false
    }

    fun parse(
        document: String,
        repository: UniversalRepositoryManifest,
    ): ExtensionCatalogueResult {
        if (document.length > UniversalRepositoryDocumentVerifier.MAX_DOCUMENT_BYTES) {
            return invalid("document", "Extension catalogue exceeds the 1 MB size limit")
        }
        val catalogue = runCatching {
            json.decodeFromString<UniversalExtensionCatalogue>(document)
        }.getOrElse {
            return invalid("document", "Extension catalogue is not valid JSON or does not match its schema")
        }

        val issues = buildList {
            if (catalogue.schemaVersion != UniversalExtensionCatalogue.CURRENT_SCHEMA_VERSION) {
                add(
                    RepositoryIssue(
                        "schemaVersion",
                        "Unsupported extension catalogue schema: ${catalogue.schemaVersion}",
                    ),
                )
            }
            if (catalogue.extensions.size > UniversalExtensionCatalogue.MAX_EXTENSIONS) {
                add(RepositoryIssue("extensions", "Extension catalogue exceeds the 500 extension limit"))
            }
            catalogue.extensions.forEachIndexed { index, manifest ->
                manifest.validate().forEach { issue ->
                    add(RepositoryIssue("extensions[$index].${issue.field}", issue.message))
                }
                if (manifest.ecosystem !in repository.ecosystems) {
                    add(
                        RepositoryIssue(
                            "extensions[$index].ecosystem",
                            "Extension ecosystem is not declared by this repository",
                        ),
                    )
                }
                if (!repository.contentTypes.containsAll(manifest.contentTypes)) {
                    add(
                        RepositoryIssue(
                            "extensions[$index].contentTypes",
                            "Extension content type is not declared by this repository",
                        ),
                    )
                }
                if (manifest.repositoryId != null && !manifest.repositoryId.equals(repository.id, ignoreCase = true)) {
                    add(
                        RepositoryIssue(
                            "extensions[$index].repositoryId",
                            "Extension references a different repository",
                        ),
                    )
                }
            }
            catalogue.extensions
                .groupBy { it.id.lowercase() }
                .filterValues { it.size > 1 }
                .keys
                .forEach { add(RepositoryIssue("extensions", "Duplicate extension ID: $it")) }
        }

        return if (issues.isEmpty()) {
            ExtensionCatalogueResult.Valid(catalogue)
        } else {
            ExtensionCatalogueResult.Invalid(issues)
        }
    }

    private fun invalid(field: String, message: String) =
        ExtensionCatalogueResult.Invalid(listOf(RepositoryIssue(field, message)))
}
