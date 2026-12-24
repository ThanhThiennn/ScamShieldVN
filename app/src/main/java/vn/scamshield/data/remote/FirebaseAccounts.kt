package vn.scamshield.data.remote

import com.google.firebase.auth.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import vn.scamshield.domain.*

private suspend fun <T> authResult(action: suspend () -> T): Result<T> = try {
    Result.success(action())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

internal class FirebaseAccounts(private val auth: FirebaseAuth) : AuthRepository {
    private fun current() = auth.currentUser?.let {
        identityProfile(it.uid, it.email, it.isEmailVerified, it.displayName,
            it.providerData.map { entry -> entry.providerId }, it.metadata?.creationTimestamp,
            it.metadata?.lastSignInTimestamp)
    }
    override val session = MutableStateFlow(current())
    val listener = FirebaseAuth.AuthStateListener { session.value = current() }
    init { auth.addAuthStateListener(listener) }
    fun close() { auth.removeAuthStateListener(listener) }
    private fun publish(uid: String): Account {
        requireSession(uid, auth.currentUser?.uid)
        return requireNotNull(current()).also { session.value = it }
    }
    private fun owner(uid: String): FirebaseUser {
        val user = auth.currentUser
        requireSession(uid, user?.uid)
        return requireNotNull(user)
    }

    suspend fun social(credential: AuthCredential): Account {
        requireSession(null, auth.currentUser?.uid)
        val result = auth.signInWithCredential(credential).await()
        return publish(requireNotNull(result.user).uid)
    }

    suspend fun reauthenticate(uid: String, credential: AuthCredential) {
        owner(uid).reauthenticate(credential).await()
        owner(uid)
    }

    suspend fun change(uid: String, method: SocialProvider, credential: AuthCredential?): Account {
        val user = owner(uid)
        if (credential == null) {
            user.reload().await()
            check(publish(uid).canRemove(method))
            owner(uid).unlink(method.id).await()
        } else {
            require(credential.provider == method.id)
            user.linkWithCredential(credential).await()
        }
        owner(uid).getIdToken(true).await()
        return publish(uid)
    }

    override suspend fun register(email: String, password: String) = authResult {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        publish(requireNotNull(result.user).uid)
    }
    override suspend fun login(email: String, password: String) = authResult {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        publish(requireNotNull(result.user).uid)
    }
    override suspend fun sendVerification() = authResult {
        requireNotNull(auth.currentUser).sendEmailVerification().await()
        Unit
    }
    override suspend fun refreshAccount() = authResult {
        val user = requireNotNull(auth.currentUser)
        user.reload().await()
        user.getIdToken(true).await()
        publish(user.uid)
    }
    override suspend fun resetPassword(email: String) = authResult {
        auth.sendPasswordResetEmail(email).await()
        Unit
    }
    override suspend fun logout() = authResult {
        auth.signOut()
        session.value = null
    }
}
