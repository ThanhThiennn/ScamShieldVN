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
    // Cancelling await() cannot cancel a Firebase mutation already accepted by the SDK.
    // Keep its completion gate until the Task settles, without retaining credentials in UI state.
    private val pending = java.util.concurrent.atomic.AtomicBoolean(false)

    private suspend fun <T> mutate(start: () -> com.google.android.gms.tasks.Task<T>): T {
        if (!pending.compareAndSet(false, true)) throw IdentityException(AuthIssue.PENDING)
        val task = try { start() } catch (error: Exception) {
            pending.set(false)
            throw error
        }
        task.addOnCompleteListener(java.util.concurrent.Executor { it.run() }) { pending.set(false) }
        return task.await()
    }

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
        val result = mutate { auth.signInWithCredential(credential) }
        return publish(requireNotNull(result.user).uid)
    }

    suspend fun reauthenticate(uid: String, credential: AuthCredential) {
        mutate { owner(uid).reauthenticate(credential) }
        owner(uid)
    }

    suspend fun change(uid: String, method: SocialProvider, credential: AuthCredential?): Account {
        val user = owner(uid)
        if (credential == null) {
            user.reload().await()
            check(publish(uid).canRemove(method))
            mutate { owner(uid).unlink(method.id) }
        } else {
            require(credential.provider == method.id)
            mutate { user.linkWithCredential(credential) }
        }
        owner(uid).getIdToken(true).await()
        return publish(uid)
    }

    override suspend fun register(email: String, password: String) = authResult {
        val result = mutate { auth.createUserWithEmailAndPassword(email, password) }
        publish(requireNotNull(result.user).uid)
    }
    override suspend fun login(email: String, password: String) = authResult {
        val result = mutate { auth.signInWithEmailAndPassword(email, password) }
        publish(requireNotNull(result.user).uid)
    }
    override suspend fun sendVerification() = authResult {
        mutate { requireNotNull(auth.currentUser).sendEmailVerification() }
        Unit
    }
    override suspend fun refreshAccount() = authResult {
        val user = requireNotNull(auth.currentUser)
        user.reload().await()
        user.getIdToken(true).await()
        publish(user.uid)
    }
    override suspend fun resetPassword(email: String) = authResult {
        mutate { auth.sendPasswordResetEmail(email) }
        Unit
    }
    override suspend fun logout() = authResult {
        auth.signOut()
        session.value = null
    }
}
