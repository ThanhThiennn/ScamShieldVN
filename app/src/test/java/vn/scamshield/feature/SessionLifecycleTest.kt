package vn.scamshield.feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.data.remote.cloudResult
import vn.scamshield.feature.auth.ProfileModels

class SessionLifecycleTest {
    class Marker : ViewModel() {
        var closed = false
        override fun onCleared() { closed = true }
    }

    @Test fun profileClearReleasesOldViewModelsEvenWhenUidReturns() {
        val profile = ProfileModels()
        fun marker() = ViewModelProvider(profile)["same-owner", Marker::class.java]
        val first = marker()
        assertSame(first, marker())
        profile.clear()
        assertTrue(first.closed)
        assertNotSame(first, marker())
        profile.clear()
    }

    @Test fun callerDeadlineIsNotTurnedIntoRepositoryFailure() = runTest {
        val result = withTimeoutOrNull(500) {
            cloudResult<Unit> { awaitCancellation() }
        }
        assertNull(result)
        val ownTimeout = cloudResult<Unit> { awaitCancellation() }
        assertTrue(ownTimeout.isFailure)
    }
}
