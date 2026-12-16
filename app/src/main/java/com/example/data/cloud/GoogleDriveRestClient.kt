package com.example.data.cloud

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class DriveStorageQuota(
    val usedBytes: Long,
    val totalBytes: Long,
    val accountEmail: String?,
)

data class DriveBackupFileEntry(
    val id: String,
    val name: String,
    val sizeBytes: Long,
    val modifiedTime: String,
)

class GoogleDriveRestClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchStorageQuota(accessToken: String): Result<DriveStorageQuota> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://www.googleapis.com/drive/v3/about?fields=storageQuota,user")
                .header("Authorization", "Bearer $accessToken")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                check(resp.isSuccessful) { "Drive quota HTTP ${resp.code}" }
                val root = json.parseToJsonElement(resp.body?.string().orEmpty()).jsonObject
                val quotaObj = root["storageQuota"]?.jsonObject
                val used = quotaObj?.get("usage")?.jsonPrimitive?.content?.toLongOrNull() ?: 0L
                val total = quotaObj?.get("limit")?.jsonPrimitive?.content?.toLongOrNull() ?: 16_106_127_360L
                val email = root["user"]?.jsonObject?.get("emailAddress")?.jsonPrimitive?.content
                DriveStorageQuota(
                    usedBytes = used.coerceAtLeast(0L),
                    totalBytes = total.coerceAtLeast(1L),
                    accountEmail = email,
                )
            }
        }
    }

    suspend fun uploadBackupToAppData(
        accessToken: String,
        fileName: String,
        payloadBytes: ByteArray,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = fileName.replace("\"", "_")
            val metadataJson = """{"name":"$safeName","parents":["appDataFolder"]}"""
            val body = MultipartBody.Builder()
                .setType("multipart/related".toMediaType())
                .addPart(metadataJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .addPart(payloadBytes.toRequestBody("application/octet-stream".toMediaType()))
                .build()
            val req = Request.Builder()
                .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,name,size")
                .header("Authorization", "Bearer $accessToken")
                .post(body)
                .build()
            client.newCall(req).execute().use { resp ->
                check(resp.isSuccessful) { "Drive upload HTTP ${resp.code}" }
                val root = json.parseToJsonElement(resp.body?.string().orEmpty()).jsonObject
                root["id"]?.jsonPrimitive?.content ?: error("Drive upload missing file ID")
            }
        }
    }

    suspend fun listAppDataBackups(accessToken: String): Result<List<DriveBackupFileEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&fields=files(id,name,size,modifiedTime)&orderBy=modifiedTime%20desc&pageSize=25")
                .header("Authorization", "Bearer $accessToken")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                check(resp.isSuccessful) { "Drive list HTTP ${resp.code}" }
                val root = json.parseToJsonElement(resp.body?.string().orEmpty()).jsonObject
                val arr = root["files"]?.jsonArray ?: return@runCatching emptyList()
                arr.mapNotNull { elem ->
                    val obj = elem.jsonObject
                    val id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val name = obj["name"]?.jsonPrimitive?.content ?: "akari-backup"
                    val size = obj["size"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0L
                    val modified = obj["modifiedTime"]?.jsonPrimitive?.content ?: ""
                    DriveBackupFileEntry(id = id, name = name, sizeBytes = size, modifiedTime = modified)
                }
            }
        }
    }

    suspend fun downloadBackupFile(accessToken: String, fileId: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://www.googleapis.com/drive/v3/files/$fileId?alt=media")
                .header("Authorization", "Bearer $accessToken")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                check(resp.isSuccessful) { "Drive download HTTP ${resp.code}" }
                resp.body?.bytes() ?: error("Empty Drive file body")
            }
        }
    }
}
