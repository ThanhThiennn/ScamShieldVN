package vn.scamshield.platform

import android.content.Context
import androidx.activity.ComponentActivity
import com.google.firebase.auth.AuthCredential
import vn.scamshield.domain.*

internal object SocialLogin {
    fun icon(provider: SocialProvider): Int? = null
    suspend fun choose(activity: ComponentActivity, provider: SocialProvider): AuthCredential =
        throw IdentityException(AuthIssue.FORBIDDEN)
    suspend fun clear(context: Context) = Unit
}
