package com.example.ui.viewmodel

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.CloudLivingBackupRecord
import com.example.data.cloud.DriveAuthOutcome
import com.example.data.cloud.DriveBackupFileEntry
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.cloud.GoogleAuthHelper
import com.example.data.cloud.GoogleDriveRestClient
import com.example.data.cloud.GoogleSignInOutcome
import com.example.data.local.AppPreferencesState
import com.example.data.repository.AkariRepository
import com.example.data.security.SecurityManager
import com.example.data.storage.StorageAndSafManager
import com.example.model.BackupHistoryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CloudAndBackupUiState(
    val signedInUid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val driveAccessToken: String? = null,
    val cloudBackups: List<CloudLivingBackupRecord> = emptyList(),
    val driveFiles: List<DriveBackupFileEntry> = emptyList(),
    val pendingDriveConsent: PendingIntent? = null,
    val busy: Boolean = false,
    val statusMessage: String? = null,
)

class CloudAndBackupViewModel(
    private val appContext: Context,
    private val repository: AkariRepository,
    private val storageManager: StorageAndSafManager,
    private val authHelper: GoogleAuthHelper,
    private val firestoreRepo: FirestoreSyncRepository,
    private val driveClient: GoogleDriveRestClient,
) : ViewModel() {

    val preferences: StateFlow<AppPreferencesState> = repository.preferences.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppPreferencesState())

    val backupHistory: StateFlow<List<BackupHistoryEntry>> = repository.backupHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(
        CloudAndBackupUiState(
            signedInUid = authHelper.currentUser()?.uid,
            displayName = authHelper.currentUser()?.displayName,
            email = authHelper.currentUser()?.email,
        ),
    )
    val uiState: StateFlow<CloudAndBackupUiState> = _uiState.asStateFlow()

    init {
        if (authHelper.currentUser() != null) {
            refreshCloudBackups()
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(statusMessage = null)
    }

    fun clearPendingDriveConsent() {
        _uiState.value = _uiState.value.copy(pendingDriveConsent = null)
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(busy = true, statusMessage = null)
            when (val outcome = authHelper.signInWithGoogle(context)) {
                is GoogleSignInOutcome.SignedIn -> {
                    val u = outcome.user
                    val prefs = repository.preferences.state.first()
                    repository.preferences.updatePreferences {
                        it.copy(
                            googleAccountUid = u.uid,
                            googleAccountEmail = u.email,
                            googleAccountDisplayName = u.displayName ?: "AKARI User",
                        )
                    }
                    firestoreRepo.syncUserProfile(
                        displayName = u.displayName ?: "AKARI User",
                        email = u.email,
                        driveConnected = prefs.driveConnected,
                        driveQuotaUsedBytes = prefs.driveQuotaUsedBytes,
                        driveQuotaTotalBytes = prefs.driveQuotaTotalBytes,
                        lastBackupVersion = prefs.lastBackupVersion,
                    )
                    _uiState.value = _uiState.value.copy(
                        signedInUid = u.uid,
                        displayName = u.displayName ?: "AKARI User",
                        email = u.email,
                        busy = false,
                        statusMessage = "Signed in as ${u.displayName ?: u.email ?: "Google User"}",
                    )
                    refreshCloudBackups()
                }
                GoogleSignInOutcome.Cancelled -> {
                    _uiState.value = _uiState.value.copy(busy = false, statusMessage = "Google Sign-In cancelled")
                }
                is GoogleSignInOutcome.Failed -> {
                    _uiState.value = _uiState.value.copy(busy = false, statusMessage = outcome.message)
                }
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            authHelper.signOut(context)
            repository.preferences.updatePreferences {
                it.copy(
                    googleAccountUid = null,
                    googleAccountEmail = null,
                    googleAccountDisplayName = null,
                    driveConnected = false,
                )
            }
            _uiState.value = CloudAndBackupUiState(statusMessage = "Signed out from Google")
        }
    }

    fun authorizeGoogleDrive(activity: Activity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(busy = true, statusMessage = null)
            when (val res = authHelper.requestDriveAuthorization(activity)) {
                is DriveAuthOutcome.Authorized -> onDriveTokenObtained(res.accessToken)
                is DriveAuthOutcome.NeedsResolution -> {
                    _uiState.value = _uiState.value.copy(busy = false, pendingDriveConsent = res.pendingIntent)
                }
                is DriveAuthOutcome.Failed -> {
                    _uiState.value = _uiState.value.copy(busy = false, statusMessage = res.message)
                }
            }
        }
    }

    fun handleDriveResolutionResult(activity: Activity, data: Intent?) {
        viewModelScope.launch {
            authHelper.extractTokenFromResolutionIntent(activity, data).fold(
                onSuccess = { token -> onDriveTokenObtained(token) },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(busy = false, statusMessage = err.message ?: "Drive consent failed")
                },
            )
        }
    }

    private suspend fun onDriveTokenObtained(token: String) {
        _uiState.value = _uiState.value.copy(driveAccessToken = token, pendingDriveConsent = null, busy = true)
        val quotaRes = driveClient.fetchStorageQuota(token)
        val files = driveClient.listAppDataBackups(token).getOrDefault(emptyList())
        val prefs = repository.preferences.state.first()
        quotaRes.fold(
            onSuccess = { q ->
                repository.preferences.updatePreferences {
                    it.copy(
                        driveConnected = true,
                        driveQuotaUsedBytes = q.usedBytes,
                        driveQuotaTotalBytes = q.totalBytes,
                    )
                }
                if (authHelper.currentUser() != null) {
                    firestoreRepo.syncUserProfile(
                        displayName = prefs.googleAccountDisplayName ?: "AKARI User",
                        email = q.accountEmail ?: prefs.googleAccountEmail,
                        driveConnected = true,
                        driveQuotaUsedBytes = q.usedBytes,
                        driveQuotaTotalBytes = q.totalBytes,
                        lastBackupVersion = prefs.lastBackupVersion,
                    )
                }
                _uiState.value = _uiState.value.copy(
                    driveFiles = files,
                    busy = false,
                    statusMessage = "Google Drive connected (${StorageAndSafManager.formatBytes(q.usedBytes)} / ${StorageAndSafManager.formatBytes(q.totalBytes)})",
                )
            },
            onFailure = { err ->
                _uiState.value = _uiState.value.copy(
                    busy = false,
                    statusMessage = "Drive token ready, quota check failed: ${err.message}",
                )
            },
        )
    }

    fun refreshCloudBackups() {
        viewModelScope.launch {
            val records = firestoreRepo.fetchLivingBackups().getOrDefault(emptyList())
            val token = _uiState.value.driveAccessToken
            val driveFiles = if (!token.isNullOrBlank()) {
                driveClient.listAppDataBackups(token).getOrDefault(emptyList())
            } else {
                emptyList()
            }
            _uiState.value = _uiState.value.copy(cloudBackups = records, driveFiles = driveFiles)
        }
    }

    fun runLivingMasterBackupNow(
        mode: String = "INCREMENTAL",
        includeSettings: Boolean = true,
        includeExtensions: Boolean = true,
        passphrase: String = "",
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(busy = true, statusMessage = null)
            val prefs = repository.preferences.state.first()
            val payload = repository.buildBackupPayload(includeSettings, includeExtensions)
            val jsonStr = kotlinx.serialization.json.Json { prettyPrint = true }.encodeToString(payload)
            val rawBytes = jsonStr.toByteArray(Charsets.UTF_8)
            val finalBytes = when {
                passphrase.isNotBlank() -> SecurityManager.encryptWithPassphrase(rawBytes, passphrase)
                prefs.backupEncrypted -> SecurityManager.encryptBytes(appContext, rawBytes)
                else -> rawBytes
            }
            val encrypted = passphrase.isNotBlank() || prefs.backupEncrypted
            val ext = if (encrypted) "akari-enc" else "json"
            val fileName = "akari_living_master_v${prefs.lastBackupVersion + 1}.$ext"

            val localRes = storageManager.writeFileToSafOrInternal(
                safTreeUri = prefs.safTreeUri,
                subFolder = "backups",
                fileName = fileName,
                bytes = finalBytes,
                preferSdCard = prefs.sdCardPreferred,
            )

            var driveId: String? = null
            val token = _uiState.value.driveAccessToken
            if (!token.isNullOrBlank()) {
                driveId = driveClient.uploadBackupToAppData(token, fileName, finalBytes).getOrNull()
            }

            val audit = repository.recordBackupAudit(
                mode = mode,
                destination = if (driveId != null) "Google Drive + Vault" else "Local Vault / SAF",
                itemCount = payload.manga.size + payload.chapters.size,
                rawBytes = rawBytes,
                encrypted = encrypted,
            )

            if (authHelper.currentUser() != null) {
                firestoreRepo.recordLivingBackupMetadata(
                    version = audit.version,
                    backupMode = mode,
                    checksumSha256 = audit.checksumSha256,
                    encrypted = encrypted,
                    itemCount = audit.itemCount,
                    payloadSummary = "${payload.manga.size} titles, ${payload.chapters.size} chapters, ${payload.categories.size} categories",
                    driveFileId = driveId,
                )
            }

            refreshCloudBackups()
            _uiState.value = _uiState.value.copy(
                busy = false,
                statusMessage = if (localRes.isSuccess) {
                    "Living Master v${audit.version} saved" + if (driveId != null) " & uploaded to Drive!" else " locally."
                } else {
                    "Backup audit recorded locally."
                },
            )
        }
    }

    fun restoreFromDriveFile(
        fileId: String,
        passphrase: String = "",
        restoreLibrary: Boolean = true,
        restoreSettings: Boolean = true,
        restoreExtensions: Boolean = true,
    ) {
        val token = _uiState.value.driveAccessToken ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(busy = true)
            driveClient.downloadBackupFile(token, fileId).fold(
                onSuccess = { bytes ->
                    val plain = decodeBackupBytes(bytes, passphrase)
                    if (plain == null) {
                        _uiState.value = _uiState.value.copy(
                            busy = false,
                            statusMessage = "Could not decrypt backup. Check passphrase or key.",
                        )
                    } else {
                        val prefs = repository.preferences.state.first()
                        repository.importBackupJson(
                            rawJson = plain,
                            restoreLibrary = restoreLibrary,
                            restoreSettings = restoreSettings,
                            restoreExtensions = restoreExtensions,
                            conflictPolicy = prefs.backupConflictPolicy,
                        ).fold(
                            onSuccess = { count ->
                                _uiState.value = _uiState.value.copy(
                                    busy = false,
                                    statusMessage = "Restored $count title(s) from Google Drive!",
                                )
                            },
                            onFailure = { err ->
                                _uiState.value = _uiState.value.copy(
                                    busy = false,
                                    statusMessage = "Restore failed: ${err.message}",
                                )
                            },
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(busy = false, statusMessage = "Drive download failed: ${err.message}")
                },
            )
        }
    }

    fun decodeBackupBytes(bytes: ByteArray, passphrase: String): String? {
        val asText = runCatching { bytes.toString(Charsets.UTF_8) }.getOrNull()
        if (!asText.isNullOrBlank() && asText.trimStart().startsWith("{")) {
            return asText
        }
        if (passphrase.isNotBlank()) {
            SecurityManager.decryptWithPassphrase(bytes, passphrase)?.let {
                return it.toString(Charsets.UTF_8)
            }
        }
        return SecurityManager.decryptBytes(appContext, bytes)?.toString(Charsets.UTF_8)
    }

    fun updateBackupPreferences(transform: (AppPreferencesState) -> AppPreferencesState) {
        viewModelScope.launch {
            repository.preferences.updatePreferences(transform)
        }
    }

    companion object {
        fun factory(
            appContext: Context,
            repository: AkariRepository,
            storageManager: StorageAndSafManager,
            authHelper: GoogleAuthHelper,
            firestoreRepo: FirestoreSyncRepository,
            driveClient: GoogleDriveRestClient,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CloudAndBackupViewModel(
                    appContext,
                    repository,
                    storageManager,
                    authHelper,
                    firestoreRepo,
                    driveClient,
                ) as T
            }
        }
    }
}
