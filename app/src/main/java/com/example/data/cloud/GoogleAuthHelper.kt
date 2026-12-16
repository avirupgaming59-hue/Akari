package com.example.data.cloud

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "GoogleAuthHelper"

sealed interface GoogleSignInOutcome {
    data class SignedIn(val user: FirebaseUser) : GoogleSignInOutcome
    data object Cancelled : GoogleSignInOutcome
    data class Failed(val message: String) : GoogleSignInOutcome
}

sealed interface DriveAuthOutcome {
    data class Authorized(val accessToken: String) : DriveAuthOutcome
    data class NeedsResolution(val pendingIntent: PendingIntent) : DriveAuthOutcome
    data class Failed(val message: String) : DriveAuthOutcome
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class GoogleAuthHelper(private val appContext: Context) {

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    fun currentUser(): FirebaseUser? = auth.currentUser

    suspend fun signInWithGoogle(context: Context): GoogleSignInOutcome {
        val activity = context.findActivity()
            ?: return GoogleSignInOutcome.Failed("Open from an active screen to sign in with Google.")

        val serverClientId = runCatching {
            appContext.getString(R.string.default_web_client_id)
        }.getOrDefault("")
        if (serverClientId.isBlank()) {
            return GoogleSignInOutcome.Failed("Missing default_web_client_id in Firebase configuration.")
        }

        val credentialManager = CredentialManager.create(activity)
        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        return try {
            val response = credentialManager.getCredential(activity, request)
            handleCredentialResponse(response.credential)
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInOutcome.Cancelled
        } catch (e: NoCredentialException) {
            // Fall back to GetGoogleIdOption (auto-select / any saved Google account)
            try {
                val idOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(serverClientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackReq = GetCredentialRequest.Builder()
                    .addCredentialOption(idOption)
                    .build()
                val response = credentialManager.getCredential(activity, fallbackReq)
                handleCredentialResponse(response.credential)
            } catch (_: GetCredentialCancellationException) {
                GoogleSignInOutcome.Cancelled
            } catch (c: CancellationException) {
                throw c
            } catch (fallbackErr: Exception) {
                Log.w(TAG, "Google fallback credential failed", fallbackErr)
                GoogleSignInOutcome.Failed(
                    fallbackErr.localizedMessage ?: e.localizedMessage ?: "No Google account available on this device.",
                )
            }
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Log.e(TAG, "Google sign-in failed", e)
            GoogleSignInOutcome.Failed(e.localizedMessage ?: "Google Sign-In failed.")
        }
    }

    private suspend fun handleCredentialResponse(credential: androidx.credentials.Credential): GoogleSignInOutcome {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user
            return if (user != null) {
                GoogleSignInOutcome.SignedIn(user)
            } else {
                GoogleSignInOutcome.Failed("Firebase sign-in returned no user profile.")
            }
        }
        return GoogleSignInOutcome.Failed("Unsupported credential type returned.")
    }

    suspend fun signOut(context: Context) = withContext(NonCancellable) {
        runCatching { auth.signOut() }
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    suspend fun requestDriveAuthorization(activity: Activity): DriveAuthOutcome {
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(
                listOf(
                    Scope(DRIVE_APPDATA_SCOPE),
                    Scope(DRIVE_FILE_SCOPE),
                ),
            )
            .build()
        return try {
            val result = Identity.getAuthorizationClient(activity).authorize(request).await()
            val token = result.accessToken
            val pending = result.pendingIntent
            when {
                result.hasResolution() && pending != null -> DriveAuthOutcome.NeedsResolution(pending)
                !token.isNullOrBlank() -> DriveAuthOutcome.Authorized(token)
                else -> DriveAuthOutcome.Failed("Google Drive did not return an access token.")
            }
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Log.e(TAG, "Drive authorization error", e)
            DriveAuthOutcome.Failed(e.localizedMessage ?: "Could not authorize Google Drive.")
        }
    }

    fun extractTokenFromResolutionIntent(activity: Activity, data: Intent?): Result<String> = runCatching {
        val result = Identity.getAuthorizationClient(activity).getAuthorizationResultFromIntent(data)
        result.accessToken ?: error("Google Drive consent cancelled or no token granted.")
    }

    companion object {
        const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
        const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
    }
}
