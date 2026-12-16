package com.example

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import com.example.data.ai.AiOcrService
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.cloud.GoogleAuthHelper
import com.example.data.cloud.GoogleDriveRestClient
import com.example.data.local.AkariDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.repository.AkariRepository
import com.example.data.storage.StorageAndSafManager
import com.example.data.workers.AkariWorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AkariApplication : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(Log.INFO)
            .build()
    val database: AkariDatabase by lazy { AkariDatabase.build(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val storageManager: StorageAndSafManager by lazy { StorageAndSafManager(this) }
    val aiOcrService: AiOcrService by lazy { AiOcrService(this, database.akariDao()) }
    val googleAuthHelper: GoogleAuthHelper by lazy { GoogleAuthHelper(this) }
    val firestoreSyncRepository: FirestoreSyncRepository by lazy { FirestoreSyncRepository(this) }
    val googleDriveClient: GoogleDriveRestClient by lazy { GoogleDriveRestClient() }

    val repository: AkariRepository by lazy {
        AkariRepository(
            dao = database.akariDao(),
            preferences = preferencesRepository,
            storageManager = storageManager,
        )
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.seedIfNeeded()
            val prefs = preferencesRepository.state.first()
            AkariWorkScheduler.syncSchedules(this@AkariApplication, prefs)
        }
    }
}
