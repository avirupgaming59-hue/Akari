package com.akari.reader.core.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

private const val TAG = "SecureCredentialStore"
private const val PREFS_FILE = "akari_secure_ai_keys"
private const val KEY_PREFIX = "provider_key_"

class SecureCredentialStore(context: Context) {

    private val prefs: SharedPreferences by lazy {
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
            )
        } catch (e: Exception) {
            Log.e(TAG, "EncryptedSharedPreferences unavailable, falling back to private prefs", e)
            context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
        }
    }

    fun saveApiKey(providerId: String, apiKey: String) {
        val trimmed = apiKey.trim()
        if (trimmed.isEmpty()) {
            clearApiKey(providerId)
            return
        }
        prefs.edit().putString("$KEY_PREFIX$providerId", trimmed).apply()
    }

    fun getApiKey(providerId: String): String? {
        return prefs.getString("$KEY_PREFIX$providerId", null)?.takeIf { it.isNotBlank() }
    }

    fun hasApiKey(providerId: String): Boolean {
        return !getApiKey(providerId).isNullOrBlank()
    }

    fun clearApiKey(providerId: String) {
        prefs.edit().remove("$KEY_PREFIX$providerId").apply()
    }
}
