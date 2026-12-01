package com.akari.reader.data.cloud

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.akari.reader.core.model.StoragePreferences
import com.akari.reader.core.security.SecureCredentialStore
import com.akari.reader.data.storage.AkariStorageManager
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class DriveFileItem(
    val id: String,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val modifiedTime: String,
    val isFolder: Boolean,
)

data class DriveListingPage(
    val files: List<DriveFileItem>,
    val nextPageToken: String? = null,
)

sealed interface DriveAuthOutcome {
    data class Authorized(val accessToken: String) : DriveAuthOutcome
    data class NeedsConsentIntent(val intentSender: IntentSender) : DriveAuthOutcome
    data class Failed(val message: String) : DriveAuthOutcome
}

data class AuthenticatedDriveStream(
    val streamUrl: String,
    val headers: Map<String, String>,
)

class GoogleDriveManager(
    private val context: Context,
    private val credentialStore: SecureCredentialStore,
    private val storageManager: AkariStorageManager,
    private val driveApiBaseUrl: String = "https://www.googleapis.com/drive/v3",
    private val driveUploadBaseUrl: String = "https://www.googleapis.com/upload/drive/v3",
    injectedClient: OkHttpClient? = null,
) {
    private val httpClient = injectedClient ?: OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    companion object {
        const val SCOPE_DRIVE_FILE = "https://www.googleapis.com/auth/drive.file"
        const val SCOPE_DRIVE_READONLY = "https://www.googleapis.com/auth/drive.readonly"
        const val FOLDER_MIME = "application/vnd.google-apps.folder"
        const val REVOCATION_SETTINGS_URL = "https://myaccount.google.com/permissions"
    }

    fun hasValidSession(): Boolean = credentialStore.getDriveAccessToken() != null

    fun getGrantedScopesSummary(): String = credentialStore.getDriveGrantedScopes()

    fun disconnect() {
        credentialStore.clearDriveSession()
    }

    suspend fun requestDriveAuthorization(
        includeReadonlyBrowse: Boolean = true,
    ): DriveAuthOutcome = withContext(Dispatchers.Main) {
        runCatching {
            val scopes = buildList {
                add(Scope(SCOPE_DRIVE_FILE))
                if (includeReadonlyBrowse) add(Scope(SCOPE_DRIVE_READONLY))
            }
            val request = AuthorizationRequest.Builder()
                .setRequestedScopes(scopes)
                .build()
            val result = awaitPlayServicesTask(
                Identity.getAuthorizationClient(context).authorize(request),
            )
            if (result.hasResolution()) {
                val sender = result.pendingIntent?.intentSender
                    ?: return@runCatching DriveAuthOutcome.Failed("Google Play Services returned a resolution without an IntentSender.")
                DriveAuthOutcome.NeedsConsentIntent(sender)
            } else {
                val token = result.accessToken
                if (token.isNullOrBlank()) {
                    DriveAuthOutcome.Failed("No Drive access token was returned. Ensure an Android OAuth 2.0 Client ID is configured in Google Cloud Console.")
                } else {
                    val grantedCsv = result.grantedScopes.joinToString(",")
                    credentialStore.saveDriveSession(
                        accessToken = token,
                        expiresAtEpochMs = System.currentTimeMillis() + (55 * 60 * 1000L),
                        scopesCsv = grantedCsv,
                    )
                    DriveAuthOutcome.Authorized(token)
                }
            }
        }.getOrElse { err ->
            val msg = err.localizedMessage ?: "Drive authorization failed."
            DriveAuthOutcome.Failed(
                if (msg.contains("10:") || msg.contains("DEVELOPER_ERROR", ignoreCase = true)) {
                    "Google Drive OAuth requires registering this app's package (com.akari.reader) and SHA-1 in Google Cloud Console (see docs/GOOGLE_DRIVE_SETUP.md)."
                } else {
                    msg
                },
            )
        }
    }

    fun handleAuthorizationActivityResult(data: Intent?): DriveAuthOutcome {
        if (data == null) {
            return DriveAuthOutcome.Failed("Google Drive sign-in was cancelled.")
        }
        return runCatching {
            val result = Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data)
            val token = result.accessToken
            if (token.isNullOrBlank()) {
                DriveAuthOutcome.Failed("Google Drive did not issue an access token.")
            } else {
                val grantedCsv = result.grantedScopes.joinToString(",")
                credentialStore.saveDriveSession(
                    accessToken = token,
                    expiresAtEpochMs = System.currentTimeMillis() + (55 * 60 * 1000L),
                    scopesCsv = grantedCsv,
                )
                DriveAuthOutcome.Authorized(token)
            }
        }.getOrElse { err ->
            DriveAuthOutcome.Failed(err.localizedMessage ?: "Failed to read Google Drive authorization result.")
        }
    }

    suspend fun listFiles(
        folderId: String = "root",
        searchQuery: String = "",
        pageToken: String? = null,
    ): Result<DriveListingPage> = withContext(Dispatchers.IO) {
        runCatching {
            val token = requireAccessToken()
            val qBuilder = mutableListOf("trashed = false")
            if (searchQuery.isBlank()) {
                qBuilder += "'$folderId' in parents"
            } else {
                val escaped = searchQuery.replace("'", "\\'")
                qBuilder += "name contains '$escaped'"
            }
            val encodedQ = URLEncoder.encode(qBuilder.joinToString(" and "), "UTF-8")
            val encodedFields = URLEncoder.encode(
                "nextPageToken,files(id,name,mimeType,size,modifiedTime)",
                "UTF-8",
            )
            val urlBuilder = StringBuilder("$driveApiBaseUrl/files?q=$encodedQ&fields=$encodedFields&pageSize=50&orderBy=folder,name")
            if (!pageToken.isNullOrBlank()) {
                urlBuilder.append("&pageToken=").append(URLEncoder.encode(pageToken, "UTF-8"))
            }

            val req = Request.Builder()
                .url(urlBuilder.toString())
                .header("Authorization", "Bearer $token")
                .build()

            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                checkAuthOrThrow(resp.code, body)
                val obj = JSONObject(body)
                val arr = obj.optJSONArray("files") ?: JSONArray()
                val files = buildList {
                    for (i in 0 until arr.length()) {
                        val f = arr.getJSONObject(i)
                        val mime = f.optString("mimeType", "")
                        add(
                            DriveFileItem(
                                id = f.getString("id"),
                                name = f.optString("name", "Untitled"),
                                mimeType = mime,
                                sizeBytes = f.optString("size", "0").toLongOrNull() ?: 0L,
                                modifiedTime = f.optString("modifiedTime", ""),
                                isFolder = mime == FOLDER_MIME,
                            ),
                        )
                    }
                }
                DriveListingPage(
                    files = files,
                    nextPageToken = obj.optString("nextPageToken", "").takeIf { it.isNotBlank() },
                )
            }
        }
    }

    suspend fun downloadFile(
        file: DriveFileItem,
        prefs: StoragePreferences,
        destSubFolder: String = "Imports",
        onProgress: (Int) -> Unit = {},
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val token = requireAccessToken()
            val req = Request.Builder()
                .url("$driveApiBaseUrl/files/${file.id}?alt=media")
                .header("Authorization", "Bearer $token")
                .build()

            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val err = resp.body?.string().orEmpty()
                    checkAuthOrThrow(resp.code, err)
                }
                val total = resp.body?.contentLength()?.takeIf { it > 0L } ?: file.sizeBytes
                val sourceStream = resp.body?.byteStream() ?: error("Empty Drive download stream.")
                val savedUri = storageManager.openOutputFileOrStreamTarget(
                    prefs = prefs,
                    subFolder = destSubFolder,
                    relativeSegments = listOf("GoogleDrive"),
                    fileName = file.name,
                    mimeType = file.mimeType.ifBlank { "application/octet-stream" },
                ) { out ->
                    val buffer = ByteArray(16 * 1024)
                    var copied = 0L
                    while (true) {
                        val read = sourceStream.read(buffer)
                        if (read <= 0) break
                        out.write(buffer, 0, read)
                        copied += read
                        if (total > 0) {
                            onProgress(((copied * 100L) / total).toInt().coerceIn(0, 100))
                        }
                    }
                }
                onProgress(100)
                savedUri
            }
        }
    }

    suspend fun uploadEncryptedBackup(localBackupFile: File, displayName: String = localBackupFile.name): Result<DriveFileItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val token = requireAccessToken()
                if (!localBackupFile.exists()) error("Local backup file not found.")
                val metadataJson = JSONObject()
                    .put("name", displayName)
                    .put("mimeType", "application/octet-stream")
                    .toString()
                val fileBytes = localBackupFile.readBytes()

                val multipartBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "metadata",
                        null,
                        metadataJson.toRequestBody("application/json; charset=UTF-8".toMediaType()),
                    )
                    .addFormDataPart(
                        "file",
                        displayName,
                        fileBytes.toRequestBody("application/octet-stream".toMediaType()),
                    )
                    .build()

                val req = Request.Builder()
                    .url("$driveUploadBaseUrl/files?uploadType=multipart&fields=id,name,mimeType,size,modifiedTime")
                    .header("Authorization", "Bearer $token")
                    .post(multipartBody)
                    .build()

                httpClient.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    checkAuthOrThrow(resp.code, body)
                    val obj = JSONObject(body)
                    DriveFileItem(
                        id = obj.getString("id"),
                        name = obj.optString("name", displayName),
                        mimeType = obj.optString("mimeType", "application/octet-stream"),
                        sizeBytes = obj.optString("size", fileBytes.size.toString()).toLongOrNull() ?: fileBytes.size.toLong(),
                        modifiedTime = obj.optString("modifiedTime", ""),
                        isFolder = false,
                    )
                }
            }
        }

    fun buildAuthenticatedVideoStream(fileId: String): Result<AuthenticatedDriveStream> {
        val token = credentialStore.getDriveAccessToken()
            ?: return Result.failure(IllegalStateException("Google Drive session expired or disconnected. Please re-authorize."))
        return Result.success(
            AuthenticatedDriveStream(
                streamUrl = "$driveApiBaseUrl/files/$fileId?alt=media",
                headers = mapOf("Authorization" to "Bearer $token"),
            ),
        )
    }

    private fun requireAccessToken(): String {
        return credentialStore.getDriveAccessToken()
            ?: throw IllegalStateException("Google Drive is not authorized or session expired. Sign in again to continue.")
    }

    private fun checkAuthOrThrow(code: Int, body: String) {
        if (code == 401 || code == 403) {
            credentialStore.clearDriveSession()
            throw IllegalStateException("Google Drive authorization expired or revoked (HTTP $code). Please re-authorize.")
        }
        if (code !in 200..299) {
            val safe = body.take(180)
            throw IllegalStateException("Google Drive API error (HTTP $code): $safe")
        }
    }

    private suspend fun <T> awaitPlayServicesTask(task: com.google.android.gms.tasks.Task<T>): T {
        currentCoroutineContext().ensureActive()
        return suspendCancellableCoroutine { cont ->
            task.addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result)
            }
            task.addOnFailureListener { exc ->
                if (cont.isActive) cont.resumeWithException(exc)
            }
        }
    }
}
