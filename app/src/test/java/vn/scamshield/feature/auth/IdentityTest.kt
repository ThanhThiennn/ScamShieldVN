package vn.scamshield.feature.auth

import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.domain.*

class IdentityTest {
    private val email = identityProfile("owner", "fixture@example.test", true, null,
        listOf("firebase", "password", "password"), 1, 2)
    private val google = SocialProvider.GOOGLE
    private val facebook = SocialProvider.FACEBOOK
    private val calls = mutableListOf<String>()

    private suspend fun run(provider: SocialProvider, user: Account? = null, remove: Boolean = false,
                            failure: AuthIssue? = null, resultUid: String = "owner", failProof: Boolean = false) =
        socialAction(user, provider, remove, { p ->
            calls += "pick"
            if (failure != null) throw IdentityException(failure)
            p.id
        }, { "password" }, {
            calls += "signin"
            identityProfile(resultUid, null, true, "", listOf(it), 1, 2)
        }, { uid, proof ->
            calls += "reauth"
            assertEquals("owner", uid)
            if (failProof || proof !in requireNotNull(user).methods) throw IdentityException(AuthIssue.INVALID)
        }, { uid, p, credential ->
            calls += "change"
            requireSession("owner", uid)
            val base = requireNotNull(user)
            base.copy(uid = resultUid, methods = if (credential == null) base.methods - p.id else base.methods + p.id)
        })

    @Test fun bothProvidersSignInWithMissingEmailRestricted() = runTest {
        for (p in SocialProvider.entries) {
            val profile = run(p)
            assertFalse(profile.verified)
            assertNull(profile.displayName)
            assertEquals(setOf(p.id), profile.methods)
            assertEquals(profile, run(p))
        }
    }
    @Test fun cancelOfflineAndFailureNeverStartFirebaseSignIn() = runTest {
        for (p in SocialProvider.entries) for (issue in listOf(AuthIssue.CANCELLED, AuthIssue.EMPTY,
            AuthIssue.INVALID, AuthIssue.FAILED, AuthIssue.OFFLINE)) {
            val error = runCatching { run(p, failure = issue) }.exceptionOrNull()
            assertEquals(issue, (error as IdentityException).issue)
        }
        assertTrue(calls.all { it == "pick" })
    }
    @Test fun linkReauthenticatesFirstAndKeepsUid() = runTest {
        for (p in SocialProvider.entries) {
            calls.clear()
            val linked = run(p, email)
            assertEquals(listOf("reauth","pick","change"), calls)
            assertEquals(email.uid, linked.uid)
            assertTrue(linked.canRemove(p))
            assertEquals(email, run(p, linked, true))
        }
    }
    @Test fun staleUidAndFailedProofStopChanges() = runTest {
        assertTrue(runCatching { run(google, email, failProof = true) }.isFailure)
        assertEquals(listOf("reauth"), calls)
        assertThrows(IdentityException::class.java) { requireSession("owner", "other") }
        assertThrows(IdentityException::class.java) { requireSession(null, "other") }
        assertTrue(runCatching { run(facebook, email, resultUid = "other") }.isFailure)
    }
    @Test fun socialOnlyUsesExistingProviderAndNeverRemovesLastMethod() = runTest {
        val single = email.copy(methods = setOf(google.id))
        assertTrue(runCatching { run(google, single, true) }.isFailure)
        assertTrue(calls.isEmpty())
        assertEquals(setOf(google.id,facebook.id), run(facebook, single).methods)
        assertEquals(listOf("pick","reauth","pick","change"), calls)
    }
    @Test fun collisionIsNotAnImplicitMerge() = runTest {
        for (code in listOf("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", "ERROR_CREDENTIAL_ALREADY_IN_USE"))
            assertEquals(AuthIssue.COLLISION, identityIssue(code))
        assertEquals(AuthIssue.RECENT, identityIssue("ERROR_REQUIRES_RECENT_LOGIN"))
        assertEquals(AuthIssue.INVALID, identityIssue("ERROR_USER_DISABLED"))
        assertTrue(runCatching { run(google, email.copy(methods = setOf(google.id))) }.isFailure)
        assertTrue(calls.isEmpty())
    }

    @Test fun authTimeoutDoesNotReportSuccessOrContinueToLink() = runTest {
        var reached = false
        val failure = runCatching {
            authDeadline(20) {
                kotlinx.coroutines.delay(50)
                reached = true
            }
        }.exceptionOrNull()
        assertEquals(AuthIssue.TIMEOUT, (failure as IdentityException).issue)
        assertFalse(reached)
        assertEquals("ok", authDeadline { "ok" })
    }

    @Test fun screenCancellationIsNotAnAuthFailure() = runTest {
        val interrupted = kotlinx.coroutines.withTimeoutOrNull(10) {
            authDeadline(100) { kotlinx.coroutines.delay(50); true }
        }
        assertNull(interrupted)
    }
}
