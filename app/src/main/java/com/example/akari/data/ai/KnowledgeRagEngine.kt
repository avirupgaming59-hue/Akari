package com.example.akari.data.ai

import com.example.akari.data.local.AkariDao
import com.example.akari.data.repository.AkariRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.ln

data class KnowledgeIndexStats(
    val totalDocuments: Int = 0,
    val duplicateCount: Int = 0,
    val staleCount: Int = 0,
    val verifiedCount: Int = 0,
    val lastIndexedAtMs: Long = 0L,
)

class KnowledgeRagEngine(
    private val dao: AkariDao,
    private val repository: AkariRepository,
    private val store: AiPreferencesStore,
) {
    private val _documents = MutableStateFlow<List<KnowledgeDocument>>(emptyList())
    val documents: StateFlow<List<KnowledgeDocument>> = _documents.asStateFlow()

    private val _stats = MutableStateFlow(KnowledgeIndexStats())
    val stats: StateFlow<KnowledgeIndexStats> = _stats.asStateFlow()

    suspend fun rebuildIndex(): KnowledgeIndexStats = withContext(Dispatchers.IO) {
        val kSettings = store.knowledgeSettings.value
        val now = System.currentTimeMillis()
        val rawDocs = mutableListOf<KnowledgeDocument>()

        // 1. Built-in AKARI architecture & extension safety reference docs
        rawDocs += builtInArchitectureDocs(now)

        // 2. Real Room Library Manga & Notes + Chapters
        if (kSettings.autoIndexLibrary) {
            val libraryManga = dao.getLibraryMangaList()
            libraryManga.forEach { manga ->
                val chapters = dao.getChaptersForMangaAsc(manga.id)
                val unread = chapters.count { !it.read }
                val downloaded = chapters.count { it.downloadStatus == 3 }
                rawDocs += KnowledgeDocument(
                    id = "manga-${manga.id}",
                    title = manga.title,
                    content = buildString {
                        append("Title: ${manga.title}. Author: ${manga.author}. ")
                        append("Genres: ${manga.genres.joinToString(", ")}. ")
                        append("Chapters: ${chapters.size} total, $unread unread, $downloaded downloaded. ")
                        append(manga.description)
                        if (manga.notes.isNotBlank()) {
                            append(" User Notes: ${manga.notes}")
                        }
                    },
                    kind = KnowledgeSourceKind.LIBRARY_MANGA,
                    sourceUri = "akari://library/manga/${manga.id}",
                    updatedAtEpochMs = manga.lastUpdatedAt.takeIf { it > 0L } ?: now,
                    verified = true,
                    confidence = 1.0f,
                    tags = (manga.genres + manga.sourceName).distinct(),
                )

                if (manga.notes.isNotBlank()) {
                    rawDocs += KnowledgeDocument(
                        id = "note-manga-${manga.id}",
                        title = "${manga.title} — Reader Notes",
                        content = manga.notes,
                        kind = KnowledgeSourceKind.CHAPTER_NOTE,
                        sourceUri = "akari://library/manga/${manga.id}/notes",
                        updatedAtEpochMs = manga.lastUpdatedAt.takeIf { it > 0L } ?: now,
                        verified = true,
                        confidence = 0.95f,
                        tags = listOf("notes", manga.title),
                    )
                }
            }
        }

        // 3. Universal Repositories & Extensions Metadata
        if (kSettings.autoIndexExtensions) {
            repository.preferences.universalRepositories.value.forEach { repo ->
                rawDocs += KnowledgeDocument(
                    id = "repo-${repo.id}",
                    title = repo.manifest.name,
                    content = "Repository ${repo.manifest.name} (${repo.manifest.indexUrl}) trust=${repo.trust.name} enabled=${repo.enabled} ecosystems=${repo.manifest.ecosystems.joinToString()}",
                    kind = KnowledgeSourceKind.EXTENSION_MANIFEST,
                    sourceUri = repo.manifest.indexUrl,
                    updatedAtEpochMs = repo.lastSyncedAtEpochMillis ?: repo.addedAtEpochMillis,
                    verified = repo.isTrustedAndEnabled,
                    confidence = if (repo.isTrustedAndEnabled) 0.95f else 0.55f,
                    tags = repo.manifest.ecosystems.map { it.name },
                )
                repo.extensions.forEach { ext ->
                    rawDocs += KnowledgeDocument(
                        id = "ext-${repo.id}-${ext.id}",
                        title = "${ext.name} (${ext.version})",
                        content = "Extension ${ext.name} id=${ext.id} ecosystem=${ext.ecosystem} capabilities=${ext.capabilities.joinToString()} ${ext.description}",
                        kind = KnowledgeSourceKind.EXTENSION_MANIFEST,
                        sourceUri = "akari://extension/${ext.id}",
                        updatedAtEpochMs = repo.lastSyncedAtEpochMillis ?: now,
                        verified = repo.isTrustedAndEnabled && ext.validate().isEmpty(),
                        confidence = if (ext.validate().isEmpty()) 0.9f else 0.4f,
                        tags = ext.contentTypes.map { it.name },
                    )
                }
            }
        }

        // 4. Translation Glossary
        store.translationGlossary.value.forEach { (term, meaning) ->
            rawDocs += KnowledgeDocument(
                id = "glossary-${term.lowercase(Locale.US)}",
                title = "Glossary: $term",
                content = "$term -> $meaning",
                kind = KnowledgeSourceKind.TRANSLATION_GLOSSARY,
                sourceUri = "akari://ai/glossary/$term",
                updatedAtEpochMs = now,
                verified = true,
                confidence = 1.0f,
                tags = listOf("glossary", "translation", term),
            )
        }

        // 5. User-Learned Knowledge Docs
        rawDocs += store.learnedDocs.value

        val seenSignatures = HashSet<String>()
        var duplicateCount = 0
        val finalDocs = mutableListOf<KnowledgeDocument>()
        for (doc in rawDocs) {
            val sig = normalizeText("${doc.title} ${doc.content}")
            if (!seenSignatures.add(sig)) {
                duplicateCount++
                if (kSettings.deduplicateOnIndex) continue
            }
            finalDocs += doc
        }

        val staleCutoffMs = now - kSettings.staleAfterDays * 86_400_000L
        val staleCount = finalDocs.count { it.updatedAtEpochMs in 1 until staleCutoffMs }
        val newStats = KnowledgeIndexStats(
            totalDocuments = finalDocs.size,
            duplicateCount = duplicateCount,
            staleCount = staleCount,
            verifiedCount = finalDocs.count { it.verified },
            lastIndexedAtMs = now,
        )
        _documents.value = finalDocs
        _stats.value = newStats
        newStats
    }

    suspend fun search(
        query: String,
        topK: Int = store.knowledgeSettings.value.topKRetrieval,
        minThreshold: Float = store.knowledgeSettings.value.minSimilarityThreshold,
    ): List<KnowledgeSearchHit> {
        if (_documents.value.isEmpty()) {
            rebuildIndex()
        }
        val kSettings = store.knowledgeSettings.value
        val docs = _documents.value
        val queryTokens = tokenize(query)
        if (queryTokens.isEmpty() || docs.isEmpty()) return emptyList()

        val staleCutoffMs = System.currentTimeMillis() - kSettings.staleAfterDays * 86_400_000L
        val totalDocs = docs.size.toFloat()

        val docFreq = HashMap<String, Int>()
        val docTokensList = docs.map { doc ->
            val tokens = tokenize("${doc.title} ${doc.tags.joinToString(" ")} ${doc.content}").toSet()
            tokens.forEach { t -> docFreq[t] = (docFreq[t] ?: 0) + 1 }
            tokens
        }

        val hits = docs.mapIndexedNotNull { idx, doc ->
            val tokens = docTokensList[idx]
            val titleTokens = tokenize(doc.title).toSet()
            val matched = mutableListOf<String>()
            var scoreSum = 0f

            queryTokens.distinct().forEach { qt ->
                val exactMatch = qt in tokens
                val prefixMatch = !exactMatch && tokens.any { it.startsWith(qt) || qt.startsWith(it) }
                if (exactMatch || prefixMatch) {
                    matched += qt
                    val df = (docFreq[qt] ?: 1).toFloat()
                    val idf = ln((totalDocs + 1f) / (df + 0.5f)) + 1f
                    val titleBoost = if (qt in titleTokens) 1.75f else 1.0f
                    val matchWeight = if (exactMatch) 1.0f else 0.65f
                    scoreSum += idf * titleBoost * matchWeight
                }
            }

            if (matched.isEmpty()) return@mapIndexedNotNull null
            val normalizedScore = (scoreSum / (queryTokens.size * 2.5f)).coerceIn(0f, 1f) *
                (0.75f + 0.25f * doc.confidence)
            if (normalizedScore < minThreshold) return@mapIndexedNotNull null

            KnowledgeSearchHit(
                document = doc,
                score = normalizedScore,
                matchedTerms = matched,
                isStale = doc.updatedAtEpochMs in 1 until staleCutoffMs,
            )
        }

        return hits.sortedByDescending { it.score }.take(topK)
    }

    fun pruneLowConfidenceAndDuplicates(): Int {
        val current = store.learnedDocs.value
        val seen = HashSet<String>()
        val kept = current.filter { doc ->
            val okConf = doc.confidence >= 0.45f
            val unique = seen.add(normalizeText("${doc.title} ${doc.content}"))
            okConf && unique
        }
        val removed = current.size - kept.size
        if (removed > 0) {
            current.filter { it !in kept }.forEach { store.removeLearnedDocument(it.id) }
        }
        return removed
    }

    private fun builtInArchitectureDocs(now: Long): List<KnowledgeDocument> = listOf(
        KnowledgeDocument(
            id = "doc-akari-eink-ui",
            title = "AKARI E-Ink & Mihon Design Spec",
            content = "AKARI follows a crisp E-Ink-inspired square-corner UI with high contrast, dark/light/AMOLED themes, 48dp accessibility touch targets, and bottom tabs: Library, Updates, History, Browse, More.",
            kind = KnowledgeSourceKind.DOCUMENTATION,
            sourceUri = "akari://docs/ui-reference",
            updatedAtEpochMs = now,
            verified = true,
            confidence = 1.0f,
            tags = listOf("ui", "e-ink", "accessibility"),
        ),
        KnowledgeDocument(
            id = "doc-akari-universal-security",
            title = "AKARI Universal Extension Safety Boundary",
            content = "Third-party repositories start unverified and disabled. Only HTTPS metadata indexes are allowed; no remote executable APK/DEX/JS code execution is ever permitted.",
            kind = KnowledgeSourceKind.DOCUMENTATION,
            sourceUri = "akari://docs/architecture-decisions",
            updatedAtEpochMs = now,
            verified = true,
            confidence = 1.0f,
            tags = listOf("security", "extension", "https", "w2e"),
        ),
        KnowledgeDocument(
            id = "doc-akari-low-ram",
            title = "AKARI Low-RAM AI Execution Architecture",
            content = "On Android 11+ low-RAM devices, AKARI uses a shared AI core, on-demand specialist LRU loading, prompt compression, INT4 budget sizing, and local RAG to minimize heap and memory pressure.",
            kind = KnowledgeSourceKind.DOCUMENTATION,
            sourceUri = "akari://docs/low-ram-ai",
            updatedAtEpochMs = now,
            verified = true,
            confidence = 1.0f,
            tags = listOf("ram", "performance", "low-ram", "cache"),
        ),
    )

    private fun tokenize(text: String): List<String> =
        normalizeText(text)
            .split(' ')
            .filter { it.length >= 2 && it !in STOP_WORDS }

    private fun normalizeText(text: String): String =
        text.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    companion object {
        private val STOP_WORDS = setOf(
            "the", "and", "for", "with", "that", "this", "from", "into", "are", "was", "have",
            "has", "you", "your", "about", "what", "how", "can", "use", "all",
        )
    }
}
