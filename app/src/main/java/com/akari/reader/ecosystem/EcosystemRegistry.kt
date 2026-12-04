package com.akari.reader.ecosystem

import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.ecosystem.adapters.AidokuAdapter
import com.akari.reader.ecosystem.adapters.AniyomiAdapter
import com.akari.reader.ecosystem.adapters.CalibreAdapter
import com.akari.reader.ecosystem.adapters.CloudStreamAdapter
import com.akari.reader.ecosystem.adapters.DantotsuAdapter
import com.akari.reader.ecosystem.adapters.Fmd2Adapter
import com.akari.reader.ecosystem.adapters.HakunekoAdapter
import com.akari.reader.ecosystem.adapters.IReaderAdapter
import com.akari.reader.ecosystem.adapters.JellyfinAdapter
import com.akari.reader.ecosystem.adapters.KavitaAdapter
import com.akari.reader.ecosystem.adapters.KomgaAdapter
import com.akari.reader.ecosystem.adapters.KomikkuAdapter
import com.akari.reader.ecosystem.adapters.KotatsuAdapter
import com.akari.reader.ecosystem.adapters.LanraragiAdapter
import com.akari.reader.ecosystem.adapters.LnReaderAdapter
import com.akari.reader.ecosystem.adapters.MangaDexApiAdapter
import com.akari.reader.ecosystem.adapters.MangayomiAdapter
import com.akari.reader.ecosystem.adapters.MihonAdapter
import com.akari.reader.ecosystem.adapters.MiruAdapter
import com.akari.reader.ecosystem.adapters.OpdsAdapter
import com.akari.reader.ecosystem.adapters.PaperbackAdapter
import com.akari.reader.ecosystem.adapters.QuickNovelAdapter
import com.akari.reader.ecosystem.adapters.RanobeAdapter
import com.akari.reader.ecosystem.adapters.SeanimeAdapter
import com.akari.reader.ecosystem.adapters.ShosetsuAdapter
import com.akari.reader.ecosystem.adapters.StremioAddonAdapter
import com.akari.reader.ecosystem.adapters.SuwayomiAdapter
import com.akari.reader.ecosystem.adapters.TachimangaAdapter
import com.akari.reader.ecosystem.adapters.TachiyomiJ2kAdapter
import com.akari.reader.ecosystem.adapters.TachiyomiSyAdapter
import com.akari.reader.ecosystem.adapters.WebApiRssAdapter
import com.akari.reader.ecosystem.adapters.YacReaderAdapter
import com.akari.reader.ecosystem.adapters.YokaiAdapter
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class EcosystemCatalogExport(
    val schemaVersion: Int = 1,
    val totalCount: Int,
    val ecosystems: List<EcosystemDescriptor>,
)

/**
 * Maps every one of the 33 registered third-party ecosystems to its dedicated protocol/format adapter.
 */
class EcosystemAdapterFactory(
    private val http: EcosystemHttpClient = EcosystemHttpClient(),
) {
    fun create(ecosystem: ExtensionEcosystem): AkariUniversalEcosystemContract = when (ecosystem) {
        // Group A — Reference & Mihon-lineage Manga/Comic ecosystems
        ExtensionEcosystem.MIHON -> MihonAdapter(http)
        ExtensionEcosystem.LNREADER -> LnReaderAdapter(http)
        ExtensionEcosystem.TACHIYOMI_SY -> TachiyomiSyAdapter(http)
        ExtensionEcosystem.TACHIYOMI_J2K -> TachiyomiJ2kAdapter(http)
        ExtensionEcosystem.YOKAI -> YokaiAdapter(http)
        ExtensionEcosystem.KOMIKKU -> KomikkuAdapter(http)
        ExtensionEcosystem.KOTATSU -> KotatsuAdapter(http)

        // Group B — Cross-platform & Multi-format Extension ecosystems
        ExtensionEcosystem.MANGAYOMI -> MangayomiAdapter(http)
        ExtensionEcosystem.AIDOKU -> AidokuAdapter(http)
        ExtensionEcosystem.PAPERBACK -> PaperbackAdapter(http)
        ExtensionEcosystem.TACHIMANGA -> TachimangaAdapter(http)
        ExtensionEcosystem.SUWAYOMI -> SuwayomiAdapter(http)
        ExtensionEcosystem.HAKUNEKO -> HakunekoAdapter(http)
        ExtensionEcosystem.FMD2 -> Fmd2Adapter(http)

        // Group C — Light Novel & Publication ecosystems
        ExtensionEcosystem.IREADER -> IReaderAdapter(http)
        ExtensionEcosystem.SHOSETSU -> ShosetsuAdapter(http)
        ExtensionEcosystem.QUICKNOVEL -> QuickNovelAdapter(http)
        ExtensionEcosystem.RANOBE -> RanobeAdapter(http)
        ExtensionEcosystem.OPDS -> OpdsAdapter(http)
        ExtensionEcosystem.CALIBRE -> CalibreAdapter(http)

        // Group D — Self-hosted Comic & Archive Servers
        ExtensionEcosystem.KOMGA -> KomgaAdapter(http)
        ExtensionEcosystem.KAVITA -> KavitaAdapter(http)
        ExtensionEcosystem.LANRARAGI -> LanraragiAdapter(http)
        ExtensionEcosystem.YACREADER -> YacReaderAdapter(http)

        // Group E — Anime, Video & Hybrid Streaming ecosystems
        ExtensionEcosystem.ANIYOMI -> AniyomiAdapter(http)
        ExtensionEcosystem.CLOUDSTREAM -> CloudStreamAdapter(http)
        ExtensionEcosystem.MIRU -> MiruAdapter(http)
        ExtensionEcosystem.DANTOTSU -> DantotsuAdapter(http)
        ExtensionEcosystem.SEANIME -> SeanimeAdapter(http)
        ExtensionEcosystem.STREMIO_ADDON -> StremioAddonAdapter(http)

        // Group F — Media Servers, Catalog APIs & Open Web Feeds
        ExtensionEcosystem.JELLYFIN -> JellyfinAdapter(http)
        ExtensionEcosystem.MANGADEX_API -> MangaDexApiAdapter(http)
        ExtensionEcosystem.WEB_API -> WebApiRssAdapter(http)

        ExtensionEcosystem.UNKNOWN -> error("Cannot instantiate adapter for UNKNOWN ecosystem")
    }
}

/**
 * Authoritative registry of all 33 third-party ecosystems in Akari.
 * Descriptors remain lightweight until an ecosystem is actually initialized by UniversalRuntimeManager.
 */
class EcosystemRegistry(
    http: EcosystemHttpClient = EcosystemHttpClient(),
) {
    private val factory = EcosystemAdapterFactory(http)
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    private val descriptorsByEcosystem: Map<ExtensionEcosystem, EcosystemDescriptor> by lazy {
        ExtensionEcosystem.registeredAll.associateWith { eco ->
            factory.create(eco).descriptor
        }
    }

    val allDescriptors: List<EcosystemDescriptor>
        get() = ExtensionEcosystem.registeredAll.map { descriptorsByEcosystem.getValue(it) }

    fun getDescriptor(ecosystem: ExtensionEcosystem): EcosystemDescriptor =
        descriptorsByEcosystem[ecosystem]
            ?: error("Ecosystem ${ecosystem.name} is not registered")

    fun findByStableId(stableId: String): EcosystemDescriptor? =
        ExtensionEcosystem.fromStableId(stableId)?.let { descriptorsByEcosystem[it] }

    fun createAdapter(ecosystem: ExtensionEcosystem): AkariUniversalEcosystemContract =
        factory.create(ecosystem)

    fun exportCatalogJson(): String {
        val list = allDescriptors
        return json.encodeToString(
            EcosystemCatalogExport(
                totalCount = list.size,
                ecosystems = list,
            ),
        )
    }
}
