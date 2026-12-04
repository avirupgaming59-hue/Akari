package com.akari.reader.ecosystem

import com.akari.reader.data.model.ExtensionEcosystem
import com.akari.reader.data.model.UniversalExtensionManifest
import com.akari.reader.data.model.UniversalRepositoryManifest
import java.net.URI
import java.security.MessageDigest

/**
 * Validates repository & extension manifests, package identities, version strings,
 * permissions boundaries, and SHA-256 package/manifest integrity.
 */
class EcosystemManifestValidator {

    private val prohibitedPermissions = setOf(
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.MANAGE_EXTERNAL_STORAGE",
        "android.permission.READ_EXTERNAL_STORAGE",
        "runtime.dex.load",
        "runtime.native.dlopen",
        "shell.exec",
    )

    fun validateRepository(manifest: UniversalRepositoryManifest): List<String> = buildList {
        addAll(manifest.validate())
        val uri = runCatching { URI(manifest.indexUrl) }.getOrNull()
        if (uri == null || uri.host.isNullOrBlank()) {
            add("Invalid repository index URI")
        } else if (uri.userInfo != null) {
            add("Repository URL must not embed credentials")
        }
        if (manifest.ecosystems.isEmpty() || manifest.ecosystems.any { it == ExtensionEcosystem.UNKNOWN }) {
            add("Repository must declare at least one known registered ecosystem")
        }
        manifest.signingKeyFingerprint?.let { fp ->
            if (!fp.matches(Regex("[0-9a-fA-F]{8,64}"))) {
                add("Invalid SHA-256 fingerprint format")
            }
        }
    }

    fun validateExtension(manifest: UniversalExtensionManifest): List<String> = buildList {
        addAll(manifest.validate())
        if (manifest.ecosystem == ExtensionEcosystem.UNKNOWN) {
            add("Unknown ecosystem is not permitted for installation")
        }
        if (manifest.contentTypes.isEmpty()) {
            add("Extension must declare at least one supported content type")
        }
        val dangerous = manifest.permissions.intersect(prohibitedPermissions)
        if (dangerous.isNotEmpty()) {
            add("Blocked prohibited runtime permissions: ${dangerous.joinToString()}")
        }
    }

    fun computeSha256Hex(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }

    fun computeManifestDigest(manifest: UniversalExtensionManifest): String {
        val canonical = "${manifest.ecosystem.stableId}|${manifest.id}|${manifest.version}|${manifest.schemaVersion}"
        return computeSha256Hex(canonical.toByteArray())
    }
}
