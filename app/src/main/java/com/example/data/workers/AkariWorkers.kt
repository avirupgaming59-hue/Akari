package com.example.data.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.AkariApplication
import com.example.data.local.AppPreferencesState
import com.example.data.security.SecurityManager
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class LivingMasterBackupWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? AkariApplication ?: return Result.failure()
        val prefs = app.preferencesRepository.state.first()
        if (!prefs.livingMasterBackupEnabled) return Result.success()

        return runCatching {
            val payloadJson = app.repository.exportBackupJson(includeSettings = true, includeExtensions = true)
            val rawBytes = payloadJson.toByteArray(Charsets.UTF_8)
            val finalBytes = if (prefs.backupEncrypted) {
                SecurityManager.encryptBytes(applicationContext, rawBytes)
            } else {
                rawBytes
            }
            val ext = if (prefs.backupEncrypted) "akari-enc" else "json"
            app.storageManager.writeFileToSafOrInternal(
                safTreeUri = prefs.safTreeUri,
                subFolder = "backups",
                fileName = "living_master_latest.$ext",
                bytes = finalBytes,
                preferSdCard = prefs.sdCardPreferred,
            )
            val audit = app.repository.recordBackupAudit(
                mode = "INCREMENTAL",
                destination = "Living Master Auto",
                itemCount = app.repository.buildBackupPayload().manga.size,
                rawBytes = rawBytes,
                encrypted = prefs.backupEncrypted,
            )
            if (app.googleAuthHelper.currentUser() != null) {
                app.firestoreSyncRepository.recordLivingBackupMetadata(
                    version = audit.version,
                    backupMode = "INCREMENTAL",
                    checksumSha256 = audit.checksumSha256,
                    encrypted = prefs.backupEncrypted,
                    itemCount = audit.itemCount,
                    payloadSummary = "Living Master v${audit.version} (${audit.itemCount} items)",
                )
            }
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}

class LibraryAutoUpdateWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? AkariApplication ?: return Result.failure()
        val prefs = app.preferencesRepository.state.first()
        if (!prefs.autoUpdateLibrary || prefs.offlineMode) return Result.success()

        return runCatching {
            val added = app.repository.refreshLibraryUpdates().getOrDefault(0)
            if (prefs.autoCleanCache) {
                val overview = app.storageManager.inspectStorage(prefs.sdCardPreferred)
                val cacheUsedMb = overview.categories
                    .filter { it.key.endsWith("cache") || it.key == "temp" }
                    .sumOf { it.sizeBytes } / (1024L * 1024L)
                if (cacheUsedMb > prefs.imageCacheLimitMb) {
                    app.storageManager.clearImageAndTempCache()
                }
            }
            if (added > 0) {
                postUpdateNotification(applicationContext, added)
            }
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }

    private fun postUpdateNotification(context: Context, addedCount: Int) {
        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        if (!canNotify) return

        val channelId = "akari_updates"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            channelId,
            "Library Updates",
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        manager.createNotificationChannel(channel)

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle("AKARI Library Updated")
            .setContentText("Found $addedCount new chapter(s) across your collection.")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(1042, notif)
    }
}

object AkariWorkScheduler {
    private const val LIVING_MASTER_WORK = "akari_living_master_backup"
    private const val LIBRARY_UPDATE_WORK = "akari_library_auto_update"

    fun syncSchedules(context: Context, prefs: AppPreferencesState) {
        val wm = runCatching { WorkManager.getInstance(context) }.getOrElse {
            runCatching {
                WorkManager.initialize(context, Configuration.Builder().build())
                WorkManager.getInstance(context)
            }.getOrNull() ?: return
        }

        if (prefs.livingMasterBackupEnabled) {
            val interval = prefs.livingMasterIntervalHours.coerceIn(1, 24).toLong()
            val req = PeriodicWorkRequestBuilder<LivingMasterBackupWorker>(interval, TimeUnit.HOURS)
                .build()
            wm.enqueueUniquePeriodicWork(
                LIVING_MASTER_WORK,
                ExistingPeriodicWorkPolicy.KEEP,
                req,
            )
        } else {
            wm.cancelUniqueWork(LIVING_MASTER_WORK)
        }

        if (prefs.autoUpdateLibrary) {
            val interval = prefs.autoUpdateFrequencyHours.coerceIn(1, 72).toLong()
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(
                    if (prefs.wifiOnlyDownloads) NetworkType.UNMETERED else NetworkType.CONNECTED,
                )
                .build()
            val req = PeriodicWorkRequestBuilder<LibraryAutoUpdateWorker>(interval, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            wm.enqueueUniquePeriodicWork(
                LIBRARY_UPDATE_WORK,
                ExistingPeriodicWorkPolicy.KEEP,
                req,
            )
        } else {
            wm.cancelUniqueWork(LIBRARY_UPDATE_WORK)
        }
    }
}
