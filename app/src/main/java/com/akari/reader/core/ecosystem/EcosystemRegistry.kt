package com.akari.reader.core.ecosystem

import com.akari.reader.core.model.MediaType

enum class EcosystemCompatibilityMode(val badgeLabel: String) {
    LIVE_SERVER_CLIENT("Live Server Client"),
    DECLARATIVE_RULE_RUNNER("Live Declarative Engine"),
    REPO_INDEX_PARSER("Repo Index + Adapter Bridge"),
    IMMERSION_BRIDGE("Immersion & Anki Bridge")
}

data class EcosystemDescriptor(
    val rank: Int,
    val id: String,
    val name: String,
    val upstreamRepo: String,
    val license: String,
    val protocolFamily: String,
    val mediaTypes: List<MediaType>,
    val compatibilityMode: EcosystemCompatibilityMode,
    val runtimeBoundaryNote: String,
    val sampleUrlOrInputHint: String
)

object EcosystemRegistry {

    val all: List<EcosystemDescriptor> = listOf(
        EcosystemDescriptor(
            rank = 1,
            id = "mihon",
            name = "Mihon",
            upstreamRepo = "https://github.com/mihonapp/mihon",
            license = "Apache-2.0",
            protocolFamily = "index.min.json + APK repo metadata",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses official Mihon index.min.json repos and registers safe HTTPS baseUrl catalogs." +
                "Native APK DEX bytecode is never dynamically loaded per Play Policy; route full APK" +
                "sources via Suwayomi Server.",
            sampleUrlOrInputHint = "https://example.org/repo/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 2,
            id = "tachiyomi",
            name = "Tachiyomi",
            upstreamRepo = "https://github.com/tachiyomiorg/tachiyomi-extensions",
            license = "Apache-2.0",
            protocolFamily = "index.min.json legacy catalog",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Tachiyomi index.min.json repo catalogs and extracts source endpoints & language" +
                "metadata without executing third-party APKs.",
            sampleUrlOrInputHint = "https://example.org/tachiyomi/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 3,
            id = "aniyomi",
            name = "Aniyomi",
            upstreamRepo = "https://github.com/aniyomiorg/aniyomi",
            license = "Apache-2.0",
            protocolFamily = "index.min.json (Anime + Manga)",
            mediaTypes = listOf(MediaType.ANIME, MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Aniyomi anime & manga index.min.json repos. Direct stream URLs play in Media3;" +
                "APK extractors require a companion server or direct HLS/MP4 bindings.",
            sampleUrlOrInputHint = "https://example.org/aniyomi/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 4,
            id = "aidoku",
            name = "Aidoku",
            upstreamRepo = "https://github.com/Aidoku/Aidoku",
            license = "GPL-3.0",
            protocolFamily = "index.min.json / source.json (.aix WASM)",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Aidoku index.min.json and source.json metadata. Full .aix WASM modules bridge" +
                "cleanly through a user-hosted Sumidoku server.",
            sampleUrlOrInputHint = "https://example.org/aidoku/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 5,
            id = "paperback",
            name = "Paperback",
            upstreamRepo = "https://github.com/Paperback-iOS",
            license = "GPL-3.0",
            protocolFamily = "versioning.json",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Paperback versioning.json repositories (sources[], websiteBaseURL, tags," +
                "contentRating). iOS JS bundles are never executed on-device.",
            sampleUrlOrInputHint = "https://example.org/paperback/versioning.json"
        ),
        EcosystemDescriptor(
            rank = 6,
            id = "mangayomi",
            name = "Mangayomi",
            upstreamRepo = "https://github.com/kodjodevf/mangayomi",
            license = "Apache-2.0",
            protocolFamily = "index.json / anime_index.json / novel_index.json",
            mediaTypes = listOf(MediaType.MANGA, MediaType.ANIME, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Mangayomi unified Manga/Anime/Novel JSON indices (itemType 0/1/2) and registers safe HTTPS source endpoints.",
            sampleUrlOrInputHint = "https://example.org/mangayomi/index.json"
        ),
        EcosystemDescriptor(
            rank = 7,
            id = "venera",
            name = "Venera",
            upstreamRepo = "https://github.com/wgh136/venera",
            license = "GPL-3.0",
            protocolFamily = "sources.json / JS header metadata",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Venera sources.json indexes and declarative source metadata safely without running untrusted JS scripts.",
            sampleUrlOrInputHint = "https://example.org/venera/sources.json"
        ),
        EcosystemDescriptor(
            rank = 8,
            id = "veneranext",
            name = "VeneraNext",
            upstreamRepo = "https://github.com/venera-app/venera",
            license = "GPL-3.0",
            protocolFamily = "sources.json v2 manifest",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses VeneraNext v2 sources.json feeds and extracts safe HTTPS catalog descriptors.",
            sampleUrlOrInputHint = "https://example.org/veneranext/sources.json"
        ),
        EcosystemDescriptor(
            rank = 9,
            id = "kototoro",
            name = "Kototoro",
            upstreamRepo = "https://github.com/KotatsuApp/Kotatsu",
            license = "GPL-3.0",
            protocolFamily = "index.min.json / parser catalog JSON",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Kototoro parser JSON descriptors and repo manifests into AKARI's source registry.",
            sampleUrlOrInputHint = "https://example.org/kototoro/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 10,
            id = "kotatsu",
            name = "Kotatsu",
            upstreamRepo = "https://github.com/KotatsuApp/kotatsu-parsers",
            license = "GPL-3.0",
            protocolFamily = "kotatsu-parsers catalog JSON",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Imports Kotatsu parser source descriptors (domain, locale, contentType) as safe HTTPS catalog entries.",
            sampleUrlOrInputHint = "https://example.org/kotatsu/sources.json"
        ),
        EcosystemDescriptor(
            rank = 11,
            id = "suwayomi",
            name = "Suwayomi",
            upstreamRepo = "https://github.com/Suwayomi/Suwayomi-Server",
            license = "MPL-2.0",
            protocolFamily = "GraphQL (/api/graphql) + OPDS v1.2",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.LIVE_SERVER_CLIENT,
            runtimeBoundaryNote = "Full live client for Suwayomi-Server: connects over HTTPS (or localhost) via" +
                "GraphQL/OPDS to browse server manga, chapters, and pages directly inside AKARI.",
            sampleUrlOrInputHint = "https://suwayomi.example.org (or http://localhost:4567)"
        ),
        EcosystemDescriptor(
            rank = 12,
            id = "nyora",
            name = "Nyora",
            upstreamRepo = "https://github.com/KotatsuApp/Kotatsu",
            license = "GPL-3.0",
            protocolFamily = "Nyora JSON parser index",
            mediaTypes = listOf(MediaType.MANGA, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Nyora repo JSON manifests and registers HTTPS source descriptors after user consent.",
            sampleUrlOrInputHint = "https://example.org/nyora/sources.json"
        ),
        EcosystemDescriptor(
            rank = 13,
            id = "legado",
            name = "Legado",
            upstreamRepo = "https://github.com/gedoor/legado",
            license = "GPL-3.0",
            protocolFamily = "bookSource JSON rules",
            mediaTypes = listOf(MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.DECLARATIVE_RULE_RUNNER,
            runtimeBoundaryNote = "Full declarative BookSource JSON parser & live HTTPS search bridge for Legado novel" +
                "sources (bookSourceName, bookSourceUrl, searchUrl).",
            sampleUrlOrInputHint = "Paste Legado bookSource JSON or https://example.org/bookSource.json"
        ),
        EcosystemDescriptor(
            rank = 14,
            id = "ireader",
            name = "IReader",
            upstreamRepo = "https://github.com/IReaderorg/IReader",
            license = "Apache-2.0",
            protocolFamily = "plugins.min.json / repo index",
            mediaTypes = listOf(MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses IReader novel repository index JSON and extracts site endpoints and language codes safely.",
            sampleUrlOrInputHint = "https://example.org/ireader/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 15,
            id = "lnreader",
            name = "LNReader",
            upstreamRepo = "https://github.com/LNReader/lnreader-plugins",
            license = "GPL-3.0",
            protocolFamily = "plugins.min.json",
            mediaTypes = listOf(MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses LNReader plugins.min.json indexes (id, name, site, lang, version, iconUrl) without executing raw JS plugin bundles.",
            sampleUrlOrInputHint = "https://example.org/lnreader/plugins.min.json"
        ),
        EcosystemDescriptor(
            rank = 16,
            id = "shosetsu",
            name = "Shosetsu",
            upstreamRepo = "https://github.com/shosetsuorg/shosetsu",
            license = "GPL-3.0",
            protocolFamily = "index.json (Shosetsu Repo)",
            mediaTypes = listOf(MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Shosetsu index.json repository manifests (scripts[], libraries[], md5 metadata) without executing Lua bytecode.",
            sampleUrlOrInputHint = "https://example.org/shosetsu/index.json"
        ),
        EcosystemDescriptor(
            rank = 17,
            id = "sora",
            name = "Sora",
            upstreamRepo = "https://github.com/cranci1/Sora",
            license = "GPL-3.0",
            protocolFamily = "module.json",
            mediaTypes = listOf(MediaType.ANIME, MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Sora module.json descriptors (sourceName, baseUrl, searchBaseUrl) as declarative AKARI catalog entries.",
            sampleUrlOrInputHint = "https://example.org/sora/module.json"
        ),
        EcosystemDescriptor(
            rank = 18,
            id = "tsundoku",
            name = "Tsundoku",
            upstreamRepo = "https://github.com/TsundokuApp",
            license = "Apache-2.0",
            protocolFamily = "index.min.json / tracker catalog",
            mediaTypes = listOf(MediaType.MANGA, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Tsundoku JSON catalog indices and registers safe HTTPS endpoints.",
            sampleUrlOrInputHint = "https://example.org/tsundoku/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 19,
            id = "cloudstream",
            name = "CloudStream",
            upstreamRepo = "https://github.com/recloudstream/cloudstream",
            license = "GPL-3.0",
            protocolFamily = "repo.json -> pluginLists -> plugins.json",
            mediaTypes = listOf(MediaType.ANIME),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses CloudStream repo.json and automatically resolves HTTPS pluginLists into" +
                "plugins.json provider catalogs. Compiled .cs3 DEX plugins are not loaded per Play" +
                "Policy.",
            sampleUrlOrInputHint = "https://example.org/cloudstream/repo.json"
        ),
        EcosystemDescriptor(
            rank = 20,
            id = "tvbox",
            name = "TVBox",
            upstreamRepo = "https://github.com/CatVodTVOfficial/TVBoxOSC",
            license = "GPL-3.0",
            protocolFamily = "box.json (sites / lives / parses)",
            mediaTypes = listOf(MediaType.ANIME),
            compatibilityMode = EcosystemCompatibilityMode.DECLARATIVE_RULE_RUNNER,
            runtimeBoundaryNote = "Full live TVBox config parser: extracts sites[], parses[], and lives[] (HTTPS M3U8/MP4 &" +
                "M3U playlists) directly into Browse -> Anime for Media3 playback.",
            sampleUrlOrInputHint = "https://example.org/tvbox/box.json"
        ),
        EcosystemDescriptor(
            rank = 21,
            id = "hakuneko",
            name = "HakuNeko",
            upstreamRepo = "https://github.com/manga-download/hakuneko",
            license = "Unlicense",
            protocolFamily = "Connector descriptor JSON",
            mediaTypes = listOf(MediaType.MANGA, MediaType.ANIME, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses HakuNeko website connector metadata (id, label, url, tags) into AKARI's trusted catalog registry.",
            sampleUrlOrInputHint = "https://example.org/hakuneko/websites.json"
        ),
        EcosystemDescriptor(
            rank = 22,
            id = "komikku",
            name = "Komikku",
            upstreamRepo = "https://github.com/komikku-app/komikku",
            license = "Apache-2.0",
            protocolFamily = "index.min.json (Mihon-compatible)",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Full Mihon/Komikku index.min.json repo compatibility with zero-trust permission review.",
            sampleUrlOrInputHint = "https://example.org/komikku/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 23,
            id = "cimoc",
            name = "Cimoc",
            upstreamRepo = "https://github.com/Haleydu/Cimoc",
            license = "Apache-2.0",
            protocolFamily = "Cimoc JSON source rules",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Cimoc source descriptor JSON (title, type, cid, url) into declarative HTTPS entries.",
            sampleUrlOrInputHint = "https://example.org/cimoc/sources.json"
        ),
        EcosystemDescriptor(
            rank = 24,
            id = "houdoku",
            name = "Houdoku",
            upstreamRepo = "https://github.com/xgi/houdoku",
            license = "MIT",
            protocolFamily = "Houdoku extension manifest JSON",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Houdoku extension metadata JSON (id, name, url, version, languages) safely.",
            sampleUrlOrInputHint = "https://example.org/houdoku/extensions.json"
        ),
        EcosystemDescriptor(
            rank = 25,
            id = "uma_plugin",
            name = "UMA Plugin",
            upstreamRepo = "https://github.com/KotatsuApp/Kotatsu",
            license = "GPL-3.0",
            protocolFamily = "Unified Media Adapter JSON",
            mediaTypes = listOf(MediaType.MANGA, MediaType.NOVEL, MediaType.ANIME),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses UMA unified plugin descriptors and maps media types & HTTPS search endpoints into AKARI.",
            sampleUrlOrInputHint = "https://example.org/uma/plugins.json"
        ),
        EcosystemDescriptor(
            rank = 26,
            id = "fushi",
            name = "Fushi",
            upstreamRepo = "https://github.com/FooIbar/EhViewer",
            license = "GPL-3.0",
            protocolFamily = "Immersion Vocabulary JSON + Anki TSV",
            mediaTypes = listOf(MediaType.NOVEL, MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.IMMERSION_BRIDGE,
            runtimeBoundaryNote = "Native Fushi-style immersion bridge: import Fushi vocabulary JSON into AKARI Glossary" +
                "and export mined terms/excerpts as Anki TSV.",
            sampleUrlOrInputHint = "Paste Fushi vocabulary JSON or export TSV from Glossary"
        ),
        EcosystemDescriptor(
            rank = 27,
            id = "anymex",
            name = "Anymex",
            upstreamRepo = "https://github.com/RyanYuuki/AnymeX",
            license = "MIT",
            protocolFamily = "Multi-ecosystem index (Mangayomi/Sora/Aniyomi)",
            mediaTypes = listOf(MediaType.ANIME, MediaType.MANGA, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Anymex multi-ecosystem extension lists (Mangayomi index.json, Sora module.json," +
                "Aniyomi index.min.json) in one unified bridge.",
            sampleUrlOrInputHint = "https://example.org/anymex/index.json"
        ),
        EcosystemDescriptor(
            rank = 28,
            id = "dantotsu",
            name = "Dantotsu",
            upstreamRepo = "https://github.com/rebelonion/Dantotsu",
            license = "GPL-3.0",
            protocolFamily = "Aniyomi index.min.json + AniList bridge",
            mediaTypes = listOf(MediaType.ANIME, MediaType.MANGA, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Dantotsu/Aniyomi repo indices and links discovered anime/manga with AKARI's AniList catalog.",
            sampleUrlOrInputHint = "https://example.org/dantotsu/index.min.json"
        ),
        EcosystemDescriptor(
            rank = 29,
            id = "dartotsu",
            name = "Dartotsu",
            upstreamRepo = "https://github.com/aayush2622/Dartotsu",
            license = "MIT",
            protocolFamily = "Mangayomi/Aniyomi repo index JSON",
            mediaTypes = listOf(MediaType.ANIME, MediaType.MANGA, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Dartotsu extension repositories across Manga, Anime, and Novel schemas.",
            sampleUrlOrInputHint = "https://example.org/dartotsu/index.json"
        ),
        EcosystemDescriptor(
            rank = 30,
            id = "usagi",
            name = "Usagi",
            upstreamRepo = "https://github.com/KotatsuApp/kotatsu-parsers",
            license = "GPL-3.0",
            protocolFamily = "Usagi / Kotatsu parser JSON",
            mediaTypes = listOf(MediaType.MANGA),
            compatibilityMode = EcosystemCompatibilityMode.REPO_INDEX_PARSER,
            runtimeBoundaryNote = "Parses Usagi parser catalogs and registers safe HTTPS endpoints for manga discovery.",
            sampleUrlOrInputHint = "https://example.org/usagi/sources.json"
        ),
        EcosystemDescriptor(
            rank = 31,
            id = "moku",
            name = "Moku",
            upstreamRepo = "https://github.com/moku-project/Moku",
            license = "GPL-3.0",
            protocolFamily = "Tsunagu HTTP/OPDS server + Moku JSON",
            mediaTypes = listOf(MediaType.MANGA, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.LIVE_SERVER_CLIENT,
            runtimeBoundaryNote = "Live Moku/Tsunagu companion bridge: connects to user-hosted Tsunagu OPDS/JSON servers or parses Moku source catalogs.",
            sampleUrlOrInputHint = "https://tsunagu.example.org/opds"
        ),
        EcosystemDescriptor(
            rank = 32,
            id = "manatan",
            name = "Manatan",
            upstreamRepo = "https://github.com/Manatan-Reader/Manatan",
            license = "GPL-3.0",
            protocolFamily = "Immersion OCR + Anki Mining TSV/JSON",
            mediaTypes = listOf(MediaType.MANGA, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.IMMERSION_BRIDGE,
            runtimeBoundaryNote = "Native Manatan-style immersion bridge: pairs AKARI Gemini Manga OCR & Novel tap-lookup" +
                "with Anki-compatible TSV/JSON mining deck export.",
            sampleUrlOrInputHint = "Export mined OCR/Novel glossary as Manatan/Anki TSV"
        ),
        EcosystemDescriptor(
            rank = 33,
            id = "sumidoku",
            name = "Sumidoku",
            upstreamRepo = "https://github.com/Sumidoku/Sumidoku",
            license = "AGPL-3.0",
            protocolFamily = "OPDS Atom XML + REST Server Bridge",
            mediaTypes = listOf(MediaType.MANGA, MediaType.NOVEL),
            compatibilityMode = EcosystemCompatibilityMode.LIVE_SERVER_CLIENT,
            runtimeBoundaryNote = "Live OPDS/REST client for self-hosted Sumidoku servers (running Aidoku WASM sources" +
                "remotely while keeping AKARI Play-compliant).",
            sampleUrlOrInputHint = "https://sumidoku.example.org/opds (or http://localhost:8080/opds)"
        )
    )

    fun findById(id: String): EcosystemDescriptor? = all.find { it.id == id }
}
