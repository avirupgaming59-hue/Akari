package akari.core.common

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore-backed AES-256-GCM credential vault.
 * Secrets are encrypted under a device-bound hardware-backed key and never
 * stored in plaintext or exported in portable backups.
 */
open class KeystoreCryptoVault(
    private val context: Context,
    private val keyAlias: String = DEFAULT_KEY_ALIAS,
) {
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun getOrCreateMasterKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getEntry(keyAlias, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey

        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGen.init(spec)
        return keyGen.generateKey()
    }

    open fun storeSecret(secretId: String, plaintext: String) {
        if (plaintext.isBlank()) {
            deleteSecret(secretId)
            return
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateMasterKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))
        val encoded = Base64.encodeToString(iv, Base64.NO_WRAP) + ":" +
            Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        prefs.edit().putString(KEY_PREFIX + secretId, encoded).commit()
    }

    open fun readSecret(secretId: String): String? {
        val stored = prefs.getString(KEY_PREFIX + secretId, null) ?: return null
        val parts = stored.split(":", limit = 2)
        if (parts.size != 2) return null
        return runCatching {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateMasterKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8)
        }.getOrNull()
    }

    fun hasSecret(secretId: String): Boolean = prefs.contains(KEY_PREFIX + secretId)

    fun deleteSecret(secretId: String) {
        prefs.edit().remove(KEY_PREFIX + secretId).commit()
    }

    fun clearAllSecrets() {
        prefs.edit().clear().commit()
    }

    fun listStoredSecretIds(): List<String> =
        prefs.all.keys
            .filter { it.startsWith(KEY_PREFIX) }
            .map { it.removePrefix(KEY_PREFIX) }
            .sorted()

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val DEFAULT_KEY_ALIAS = "akari_master_vault_key_v1"
        private const val PREFS_NAME = "akari_encrypted_vault"
        private const val KEY_PREFIX = "sec_"

        private val SECRET_PATTERNS = listOf(
            Regex("""Bearer\s+[A-Za-z0-9\-._~+/]+=*""", RegexOption.IGNORE_CASE),
            Regex("""sk-[A-Za-z0-9_-]{12,}"""),
            Regex("""AIza[0-9A-Za-z_-]{20,}"""),
            Regex("""github_pat_[A-Za-z0-9_]{16,}"""),
            Regex("""ghp_[A-Za-z0-9]{16,}"""),
            Regex("""("apiKey"|"token"|"secret"|"password")\s*:\s*"[^"]+"""", RegexOption.IGNORE_CASE),
        )

        fun redactSensitiveText(input: String): String {
            var sanitized = input
            for (pattern in SECRET_PATTERNS) {
                sanitized = sanitized.replace(pattern) { match ->
                    if (match.value.contains(":")) {
                        match.value.substringBefore(":") + ": \"[REDACTED]\""
                    } else {
                        "[REDACTED]"
                    }
                }
            }
            return sanitized
        }
    }
}
