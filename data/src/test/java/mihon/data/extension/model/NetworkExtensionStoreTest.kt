package mihon.data.extension.model

import io.kotest.matchers.shouldBe
import mihon.domain.extension.model.ExtensionStore
import org.junit.jupiter.api.Test

class NetworkExtensionStoreTest {

    private val store = ExtensionStore(
        indexUrl = "https://example.org/index.min.json",
        name = "Example",
        badgeLabel = "Example",
        signingKey = "test-key",
        contact = ExtensionStore.Contact("https://example.org", null),
        isLegacy = false,
        extensionListUrl = null,
    )

    private fun extension(extensionLib: String) = NetworkExtensionStore.Extension(
        name = "Example Source",
        packageName = "example.source",
        resources = NetworkExtensionStore.Resources(
            apkUrl = "https://example.org/source.apk",
            iconUrl = "https://example.org/icon.png",
        ),
        extensionLib = extensionLib,
        versionCode = 1L,
        versionName = "1.0",
        contentWarning = NetworkExtensionStore.ContentWarning.SAFE,
        sources = listOf(
            NetworkExtensionStore.Source(
                id = 1L,
                name = "Example",
                language = "en",
            ),
        ),
    )

    @Test
    fun `keeps valid finite non-negative extension library versions`() {
        listOf("0", "1", "1.25").forEach { version ->
            NetworkExtensionStore.ExtensionList(listOf(extension(version)))
                .toAvailableExtensions(store)
                .size shouldBe 1
        }
    }

    @Test
    fun `skips malformed non-finite and negative extension library versions`() {
        listOf("", "not-a-version", "NaN", "Infinity", "-Infinity", "-1").forEach { version ->
            NetworkExtensionStore.ExtensionList(listOf(extension(version)))
                .toAvailableExtensions(store)
                .shouldBeEmpty()
        }
    }

    @Test
    fun `does not discard valid entries when another entry has an invalid version`() {
        NetworkExtensionStore.ExtensionList(
            listOf(
                extension("1.2"),
                extension("NaN"),
                extension("2.0"),
            ),
        ).toAvailableExtensions(store).map { it.libVersion } shouldBe listOf(1.2, 2.0)
    }
}
