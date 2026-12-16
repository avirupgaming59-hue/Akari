package com.example.data.cloud

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

private const val TAG = "FirestoreSyncRepo"

data class CloudLivingBackupRecord(
    val id: String,
    val version: Int,
    val backupMode: String,
    val checksumSha256: String,
    val encrypted: Boolean,
    val itemCount: Int,
    val payloadSummary: String,
    val driveFileId: String?,
    val updatedAtMs: Long,
)

class FirestoreSyncRepository(private val context: Context) {

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    private fun currentUid(): String? = FirebaseAuth.getInstance().currentUser?.uid

    suspend fun syncUserProfile(
        displayName: String,
        email: String?,
        driveConnected: Boolean,
        driveQuotaUsedBytes: Long,
        driveQuotaTotalBytes: Long,
        lastBackupVersion: Int,
    ): Result<Unit> {
        val uid = currentUid() ?: return Result.failure(IllegalStateException("Sign in with Google to sync cloud profile."))
        if (!isValidFirestoreId(uid)) {
            return Result.failure(IllegalArgumentException("Invalid Firebase user ID format."))
        }

        val safeName = displayName.trim().ifBlank { "AKARI Reader" }.take(120)
        val docRef = db.collection("users").document(uid)
        return try {
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val createPayload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (!email.isNullOrBlank()) put("email", email.trim().take(200))
                    put("driveConnected", driveConnected)
                    put("driveQuotaUsedBytes", driveQuotaUsedBytes.coerceAtLeast(0L))
                    put("driveQuotaTotalBytes", driveQuotaTotalBytes.coerceAtLeast(0L))
                    put("lastBackupVersion", lastBackupVersion.coerceAtLeast(0))
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = buildMap<String, Any> {
                    put("displayName", safeName)
                    if (!email.isNullOrBlank()) put("email", email.trim().take(200))
                    put("driveConnected", driveConnected)
                    put("driveQuotaUsedBytes", driveQuotaUsedBytes.coerceAtLeast(0L))
                    put("driveQuotaTotalBytes", driveQuotaTotalBytes.coerceAtLeast(0L))
                    put("lastBackupVersion", lastBackupVersion.coerceAtLeast(0))
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Log.e(TAG, "syncUserProfile failed", e)
            Result.failure(Exception(handleFirestoreError(e)))
        }
    }

    suspend fun recordLivingBackupMetadata(
        version: Int,
        backupMode: String,
        checksumSha256: String,
        encrypted: Boolean,
        itemCount: Int,
        payloadSummary: String,
        driveFileId: String? = null,
    ): Result<String> {
        val uid = currentUid() ?: return Result.failure(IllegalStateException("Not signed in to Google."))
        if (!isValidFirestoreId(uid)) {
            return Result.failure(IllegalArgumentException("Invalid user ID."))
        }
        val safeMode = if (backupMode == "INCREMENTAL") "INCREMENTAL" else "FULL"
        val safeChecksum = checksumSha256.takeIf { it.length == 64 && it.all { c -> c in '0'..'9' || c in 'a'..'f' || c in 'A'..'F' } }
            ?: "0".repeat(64)
        val backupId = "living_v${version.coerceAtLeast(1)}_${System.currentTimeMillis()}"

        val payload = buildMap<String, Any> {
            put("userId", uid)
            put("version", version.coerceAtLeast(1))
            put("backupMode", safeMode)
            put("checksumSha256", safeChecksum)
            put("encrypted", encrypted)
            put("itemCount", itemCount.coerceAtLeast(0))
            put("payloadSummary", payloadSummary.take(3900))
            if (!driveFileId.isNullOrBlank()) put("driveFileId", driveFileId.take(256))
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
        }

        return try {
            db.collection("users")
                .document(uid)
                .collection("living_backups")
                .document(backupId)
                .set(payload)
                .await()
            Result.success(backupId)
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Log.e(TAG, "recordLivingBackupMetadata failed", e)
            Result.failure(Exception(handleFirestoreError(e)))
        }
    }

    suspend fun fetchLivingBackups(): Result<List<CloudLivingBackupRecord>> {
        val uid = currentUid() ?: return Result.success(emptyList())
        return try {
            val snap = db.collection("users")
                .document(uid)
                .collection("living_backups")
                .get()
                .await()
            val list = snap.documents.map { doc ->
                val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                CloudLivingBackupRecord(
                    id = doc.id,
                    version = (doc.getLong("version") ?: 1L).toInt(),
                    backupMode = doc.getString("backupMode") ?: "FULL",
                    checksumSha256 = doc.getString("checksumSha256") ?: "",
                    encrypted = doc.getBoolean("encrypted") ?: false,
                    itemCount = (doc.getLong("itemCount") ?: 0L).toInt(),
                    payloadSummary = doc.getString("payloadSummary") ?: "",
                    driveFileId = doc.getString("driveFileId"),
                    updatedAtMs = ts?.toDate()?.time ?: 0L,
                )
            }.sortedByDescending { it.version }
            Result.success(list)
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Log.e(TAG, "fetchLivingBackups failed", e)
            Result.failure(Exception(handleFirestoreError(e)))
        }
    }

    private fun isValidFirestoreId(id: String): Boolean {
        return id.length in 1..128 && id.all { it.isLetterOrDigit() || it == '_' || it == '-' }
    }

    private fun handleFirestoreError(e: Exception): String {
        if (e is FirebaseFirestoreException) {
            return when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "You don't have permission to access this cloud backup record."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Cloud sync is temporarily unavailable. Check your connection."
                FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                    "Please sign in with Google again."
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                    "Cloud request timed out. Please retry."
                FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
                    "Cloud database precondition failed."
                else -> e.localizedMessage ?: "Cloud sync failed."
            }
        }
        return e.localizedMessage ?: "Cloud sync failed."
    }
}
