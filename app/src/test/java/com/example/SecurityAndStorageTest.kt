package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.security.SecurityManager
import com.example.data.storage.StorageAndSafManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SecurityAndStorageTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun pinHashingAndVerificationIsSaltedAndConstantTime() {
        val salt = SecurityManager.generateSaltHex()
        assertEquals(32, salt.length)
        val hash = SecurityManager.hashPin("4829", salt)
        assertTrue(SecurityManager.verifyPin("4829", hash, salt))
        assertFalse(SecurityManager.verifyPin("0000", hash, salt))
        assertNotEquals(hash, SecurityManager.hashPin("4829", SecurityManager.generateSaltHex()))
    }

    @Test
    fun aesEncryptionRoundTripsStringsAndPassphrasePayloads() {
        val secret = "sk-akari-test-api-key-9911"
        val encrypted = SecurityManager.encryptString(context, secret)
        assertNotEquals(secret, encrypted)
        assertEquals(secret, SecurityManager.decryptString(context, encrypted))

        val payload = "AKARI Living Master Snapshot".toByteArray(Charsets.UTF_8)
        val encryptedBytes = SecurityManager.encryptWithPassphrase(payload, "correct-horse-battery")
        assertArrayEquals(payload, SecurityManager.decryptWithPassphrase(encryptedBytes, "correct-horse-battery"))
        assertNull(SecurityManager.decryptWithPassphrase(encryptedBytes, "wrong-passphrase"))
    }

    @Test
    fun autoLockAndSecureWipeBehaveAsConfigured() {
        val now = 1_000_000L
        assertFalse(SecurityManager.shouldAutoLock(appLockEnabled = false, lastBackgroundAtMs = now - 90_000L, nowMs = now, timeoutSec = 30))
        assertFalse(SecurityManager.shouldAutoLock(appLockEnabled = true, lastBackgroundAtMs = now - 10_000L, nowMs = now, timeoutSec = 30))
        assertTrue(SecurityManager.shouldAutoLock(appLockEnabled = true, lastBackgroundAtMs = now - 35_000L, nowMs = now, timeoutSec = 30))

        val temp = File(context.cacheDir, "wipe_target.bin").apply { writeBytes(ByteArray(256) { 0x55 }) }
        assertTrue(temp.exists())
        assertTrue(SecurityManager.secureWipeFile(temp))
        assertFalse(temp.exists())
    }

    @Test
    fun storageManagerWritesVerifiesChecksumAndMeasuresCategories() = runBlocking {
        val manager = StorageAndSafManager(context)
        val content = "AKARI chapter backup verification payload".toByteArray(Charsets.UTF_8)
        val writeRes = manager.writeFileToSafOrInternal(
            safTreeUri = null,
            subFolder = "backups",
            fileName = "verify_test.json",
            bytes = content,
            preferSdCard = false,
        )
        assertTrue(writeRes.isSuccess)
        val (path, checksum) = writeRes.getOrThrow()
        assertTrue(manager.verifyFileChecksum(path, checksum))
        assertFalse(manager.verifyFileChecksum(path, "0".repeat(64)))

        val overview = manager.inspectStorage(preferSdCard = false)
        assertTrue(overview.akariUsedBytes >= content.size)
        assertEquals(10, overview.categories.size)
    }
}
