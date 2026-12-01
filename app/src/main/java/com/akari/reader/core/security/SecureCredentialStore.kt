package com.akari.reader.core.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "SecureCredentialStore"
private const val PREFS_FILE = "akari_secure_ai_keys"
private const val KEY_PREFIX = "provider_key_"
private const val DRIVE_TOKEN_KEY = "google_drive_access_token"
private const val DRIVE_EXPIRY_KEY = "google_drive_token_expiry_ms"
private const val DRIVE_SCOPES_KEY = "google_drive_granted_scopes"

class SecureCredentialStore(context: Context) {

    private val volatileSessionFallback = ConcurrentHashMap<String, String>()
    private var persistentEncryptionAvailable = false

    private val encryptedPrefs: SharedPreferences? by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            ).also {
                persistentEncryptionAvailable = true
            }
        } catch (e: Exception) {
            // Never fall back to plaintext SharedPreferences on disk for credentials.
            Log.e(TAG, "EncryptedSharedPreferences unavailable; using session-only memory store", e)
            persistentEncryptionAvailable = false
            null
        }
    }

    fun isPersistentEncryptionReady(): Boolean {
        encryptedPrefs
        return persistentEncryptionAvailable
    }

    fun saveApiKey(providerId: String, apiKey: String) {
        val trimmed = apiKey.trim()
        if (trimmed.isEmpty()) {
            clearApiKey(providerId)
            return
        }
        putSecret("$KEY_PREFIX$providerId", trimmed)
    }

    fun getApiKey(providerId: String): String? = getSecret("$KEY_PREFIX$providerId")

    fun hasApiKey(providerId: String): Boolean = !getApiKey(providerId).isNullOrBlank()

    fun clearApiKey(providerId: String) = removeSecret("$KEY_PREFIX$providerId")

    fun saveDriveSession(accessToken: String, expiresAtEpochMs: Long, scopesCsv: String) {
        val cleanToken = accessToken.trim()
        if (cleanToken.isEmpty()) {
            clearDriveSession()
            return
        }
        putSecret(DRIVE_TOKEN_KEY, cleanToken)
        putSecret(DRIVE_EXPIRY_KEY, expiresAtEpochMs.toString())
        putSecret(DRIVE_SCOPES_KEY, scopesCsv)
    }

    fun getDriveAccessToken(nowMs: Long = System.currentTimeMillis()): String? {
        val token = getSecret(DRIVE_TOKEN_KEY) ?: return null
        val expiry = getSecret(DRIVE_EXPIRY_KEY)?.toLongOrNull() ?: 0L
        if (expiry > 0L && nowMs >= expiry) {
            return null
        }
        return token
    }

    fun getDriveTokenExpiryMs(): Long = getSecret(DRIVE_EXPIRY_KEY)?.toLongOrNull() ?: 0L

    fun getDriveGrantedScopes(): String = getSecret(DRIVE_SCOPES_KEY).orEmpty()

    fun clearDriveSession() {
        removeSecret(DRIVE_TOKEN_KEY)
        removeSecret(DRIVE_EXPIRY_KEY)
        removeSecret(DRIVE_SCOPES_KEY)
    }

    private fun putSecret(key: String, value: String) {
        val prefs = encryptedPrefs
        if (prefs != null) {
            prefs.edit().putString(key, value).apply()
            volatileSessionFallback.remove(key)
        } else {
            volatileSessionFallback[key] = value
        }
    }

    private fun getSecret(key: String): String? {
        val prefs = encryptedPrefs
        val stored = if (prefs != null) {
            prefs.getString(key, null)
        } else {
            volatileSessionFallback[key]
        }
        return stored?.takeIf { it.isNotBlank() }
    }

    private fun removeSecret(key: String) {
        encryptedPrefs?.edit()?.remove(key)?.apply()
        volatileSessionFallback.remove(key)
    }
}
