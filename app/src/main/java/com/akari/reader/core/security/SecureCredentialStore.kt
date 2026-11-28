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
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            ).also {
                persistentEncryptionAvailable = true
            }
        } catch (e: Exception) {
            // Never fall back to plaintext SharedPreferences on disk for API keys.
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
        val prefs = encryptedPrefs
        if (prefs != null) {
            prefs.edit().putString("$KEY_PREFIX$providerId", trimmed).apply()
            volatileSessionFallback.remove(providerId)
        } else {
            volatileSessionFallback[providerId] = trimmed
        }
    }

    fun getApiKey(providerId: String): String? {
        val prefs = encryptedPrefs
        val stored = if (prefs != null) {
            prefs.getString("$KEY_PREFIX$providerId", null)
        } else {
            volatileSessionFallback[providerId]
        }
        return stored?.takeIf { it.isNotBlank() }
    }

    fun hasApiKey(providerId: String): Boolean {
        return !getApiKey(providerId).isNullOrBlank()
    }

    fun clearApiKey(providerId: String) {
        encryptedPrefs?.edit()?.remove("$KEY_PREFIX$providerId")?.apply()
        volatileSessionFallback.remove(providerId)
    }
}
