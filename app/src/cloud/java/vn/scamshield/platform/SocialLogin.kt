package vn.scamshield.platform

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.credentials.*
import androidx.credentials.exceptions.*
import com.facebook.*
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.*
import vn.scamshield.BuildConfig
import vn.scamshield.domain.*
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal object SocialLogin {
    fun icon(provider: SocialProvider): Int = when (provider) {
        SocialProvider.GOOGLE -> com.google.android.gms.base.R.drawable.googleg_standard_color_18
        SocialProvider.FACEBOOK -> com.facebook.common.R.drawable.com_facebook_sso_logo
    }

    suspend fun choose(activity: ComponentActivity, provider: SocialProvider): AuthCredential =
        when (provider) {
            SocialProvider.GOOGLE -> google(activity)
            SocialProvider.FACEBOOK -> facebook(activity)
        }

    private suspend fun google(activity: ComponentActivity): AuthCredential {
        if (!BuildConfig.GOOGLE_READY) throw IdentityException(AuthIssue.FORBIDDEN)
        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_CLIENT).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        try {
            val item = CredentialManager.create(activity).getCredential(activity, request).credential
            if (item !is CustomCredential || item.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
                throw IdentityException(AuthIssue.INVALID)
            val response = GoogleIdTokenCredential.createFrom(item.data)
            return GoogleAuthProvider.getCredential(response.idToken, null)
        } catch (_: GetCredentialCancellationException) {
            throw IdentityException(AuthIssue.CANCELLED)
        } catch (_: NoCredentialException) {
            throw IdentityException(AuthIssue.EMPTY)
        } catch (_: GoogleIdTokenParsingException) {
            throw IdentityException(AuthIssue.INVALID)
        } catch (_: GetCredentialException) {
            throw IdentityException(AuthIssue.FAILED)
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun facebook(activity: ComponentActivity): AuthCredential {
        if (!BuildConfig.FACEBOOK_READY) throw IdentityException(AuthIssue.FORBIDDEN)
        // FacebookInitProvider is removed. No SDK work until an explicit choice.
        if (!FacebookSdk.isInitialized()) {
            FacebookSdk.sdkInitialize(activity.applicationContext)
            FacebookSdk.fullyInitialize()
        }
        val manager = LoginManager.getInstance()
        val callback = CallbackManager.Factory.create()
        try {
            return suspendCancellableCoroutine { task ->
                manager.registerCallback(callback, object : FacebookCallback<LoginResult> {
                    override fun onCancel() = fail(AuthIssue.CANCELLED)
                    override fun onError(error: FacebookException) = fail(AuthIssue.FAILED)
                    private fun fail(issue: AuthIssue) {
                        if (task.isActive) task.resumeWithException(IdentityException(issue))
                    }
                    override fun onSuccess(result: LoginResult) {
                        val access = result.accessToken
                        if (access.isExpired || access.token.isBlank()) return fail(AuthIssue.INVALID)
                        if (task.isActive) task.resume(FacebookAuthProvider.getCredential(access.token))
                    }
                })
                manager.logIn(activity, callback, listOf("public_profile", "email"))
            }
        } finally {
            manager.unregisterCallback(callback)
            // Only Firebase owns the app session. Do not keep a second active account.
            manager.logOut()
        }
    }

    suspend fun clear(context: Context) {
        if (BuildConfig.FACEBOOK_READY && FacebookSdk.isInitialized()) LoginManager.getInstance().logOut()
        if (BuildConfig.GOOGLE_READY) {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }
}
