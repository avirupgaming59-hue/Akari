package com.example.data.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Security & Privacy Engine:
 * - Android Keystore AES-256-GCM encryption for API keys & encrypted backups
 * - Salted SHA-256 PIN hashing
 * - BiometricPrompt authentication helper
 * - Auto-lock timeout calculator & secure file wipe
 */
object SecurityManager {
    private const val KEYSTORE_ALIAS = "akari_master_aes_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128

    private val random = SecureRandom()

    fun generateSaltHex(bytesCount: Int = 16): String {
        val bytes = ByteArray(bytesCount)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPin(pin: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$saltHex:$pin:akari_pin_v1".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(pin: String, expectedHash: String?, saltHex: String?): Boolean {
        if (expectedHash.isNullOrBlank() || saltHex.isNullOrBlank()) return false
        return MessageDigest.isEqual(
            hashPin(pin, saltHex).toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8),
        )
    }

    fun shouldAutoLock(
        appLockEnabled: Boolean,
        lastBackgroundAtMs: Long,
        nowMs: Long,
        timeoutSec: Int,
    ): Boolean {
        if (!appLockEnabled) return false
        if (lastBackgroundAtMs <= 0L) return false
        val elapsedMs = nowMs - lastBackgroundAtMs
        return elapsedMs >= timeoutSec.coerceAtLeast(0) * 1000L
    }

    fun encryptString(context: Context, plaintext: String): String {
        val bytes = encryptBytes(context, plaintext.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun decryptString(context: Context, encoded: String): String? {
        return runCatching {
            val bytes = Base64.decode(encoded, Base64.NO_WRAP)
            decryptBytes(context, bytes)?.toString(Charsets.UTF_8)
        }.getOrNull()
    }

    fun encryptBytes(context: Context, plainBytes: ByteArray): ByteArray {
        val key = getOrCreateAesKey(context)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainBytes)
        return ByteArray(1 + iv.size + cipherBytes.size).apply {
            this[0] = iv.size.toByte()
            System.arraycopy(iv, 0, this, 1, iv.size)
            System.arraycopy(cipherBytes, 0, this, 1 + iv.size, cipherBytes.size)
        }
    }

    fun decryptBytes(context: Context, payload: ByteArray): ByteArray? {
        return runCatching {
            if (payload.size < 14) return null
            val ivLen = payload[0].toInt() and 0xFF
            if (ivLen !in 12..16 || payload.size <= 1 + ivLen) return null
            val iv = payload.copyOfRange(1, 1 + ivLen)
            val cipherText = payload.copyOfRange(1 + ivLen, payload.size)
            val key = getOrCreateAesKey(context)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.doFinal(cipherText)
        }.getOrNull()
    }

    fun encryptWithPassphrase(plainBytes: ByteArray, passphrase: String): ByteArray {
        val keyBytes = MessageDigest.getInstance("SHA-256")
            .digest("akari_backup_kdf:$passphrase".toByteArray(Charsets.UTF_8))
        val key = SecretKeySpec(keyBytes, "AES")
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainBytes)
        return ByteArray(1 + iv.size + cipherBytes.size).apply {
            this[0] = iv.size.toByte()
            System.arraycopy(iv, 0, this, 1, iv.size)
            System.arraycopy(cipherBytes, 0, this, 1 + iv.size, cipherBytes.size)
        }
    }

    fun decryptWithPassphrase(payload: ByteArray, passphrase: String): ByteArray? {
        return runCatching {
            if (payload.size < 14) return null
            val ivLen = payload[0].toInt() and 0xFF
            if (ivLen !in 12..16 || payload.size <= 1 + ivLen) return null
            val iv = payload.copyOfRange(1, 1 + ivLen)
            val cipherText = payload.copyOfRange(1 + ivLen, payload.size)
            val keyBytes = MessageDigest.getInstance("SHA-256")
                .digest("akari_backup_kdf:$passphrase".toByteArray(Charsets.UTF_8))
            val key = SecretKeySpec(keyBytes, "AES")
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.doFinal(cipherText)
        }.getOrNull()
    }

    fun isBiometricAvailable(context: Context): Boolean {
        val status = BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL,
        )
        return status == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun promptBiometricUnlock(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError(errString.toString())
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock AKARI")
            .setSubtitle("Verify identity to access your library")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            .build()
        prompt.authenticate(info)
    }

    fun secureWipeFile(file: File): Boolean {
        if (!file.exists()) return false
        return runCatching {
            if (file.isFile) {
                val len = file.length().coerceAtMost(4 * 1024 * 1024L).toInt()
                if (len > 0) {
                    file.writeBytes(ByteArray(len))
                }
            }
            file.deleteRecursively()
        }.getOrDefault(false)
    }

    private fun getOrCreateAesKey(context: Context): SecretKey {
        // Real device uses AndroidKeyStore; unit tests (Robolectric) fall back to deterministic app-scoped secret file.
        val ksResult = runCatching {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = (ks.getEntry(KEYSTORE_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey
            if (existing != null) return@runCatching existing
            val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            gen.init(
                KeyGenParameterSpec.Builder(
                    KEYSTORE_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build(),
            )
            gen.generateKey()
        }
        if (ksResult.isSuccess) return ksResult.getOrThrow()

        val prefs = context.getSharedPreferences("akari_fallback_vault", Context.MODE_PRIVATE)
        val stored = prefs.getString("aes_raw_b64", null)
        val raw = if (stored != null) {
            Base64.decode(stored, Base64.NO_WRAP)
        } else {
            ByteArray(32).also {
                random.nextBytes(it)
                prefs.edit().putString("aes_raw_b64", Base64.encodeToString(it, Base64.NO_WRAP)).commit()
            }
        }
        return SecretKeySpec(raw, "AES")
    }
}
