package vn.scamshield

import android.app.Application
import android.os.Bundle
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import java.io.File
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import vn.scamshield.data.local.HistoryDatabase
import vn.scamshield.data.local.RoomHistory
import vn.scamshield.data.remote.FirestoreCommunity
import vn.scamshield.data.remote.FirestoreFamily
import vn.scamshield.domain.*
import vn.scamshield.domain.Target
import vn.scamshield.feature.ScanViewModel
import vn.scamshield.feature.family.FamilyViewModel

// Opt-in only, on a clean disposable emulator. No community writes or real addresses.
@RunWith(AndroidJUnit4::class)
class CloudPairTest {
    private val runner = InstrumentationRegistry.getInstrumentation()

    private fun step(label: String) {
        runner.sendStatus(0, Bundle().apply { putString("stream", "QA_STEP_$label\n") })
    }

    private suspend fun denied(request: suspend () -> Any?) {
        val error = runCatching { request() }.exceptionOrNull()
        check((error as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
    }

    @Test fun isolatedPair() {
        val nonce = InstrumentationRegistry.getArguments().getString("pairRun").orEmpty()
        assumeTrue(nonce.matches(Regex("[a-f0-9]{32}")))
        check(BuildConfig.DEBUG && BuildConfig.FIRESTORE_ENABLED && !BuildConfig.LOCAL_FIREBASE &&
            !BuildConfig.PUSH_ENABLED && BuildConfig.APPLICATION_ID == "vn.scamshield")
        check(FirebaseApp.getInstance().options.projectId == "scamshieldvn-mmb")
        val auth = FirebaseAuth.getInstance()
        check(auth.currentUser == null)
        val db = FirebaseFirestore.getInstance()
        check(db.firestoreSettings.host == "firestore.googleapis.com")
        val app = runner.targetContext.applicationContext as Application
        val addresses = listOf("a", "b").map { "ssqa-$nonce-$it@example.test" }
        val passwords = addresses.map { UUID.randomUUID().toString() + "Qa1!" }
        val ids = mutableListOf<String>()
        val target = "$nonce.invalid/"
        val ref = db.collection("targets").document(CommunityTarget.key(Target.URL, target))
        val permission = File(app.filesDir, "verified-$nonce")
        check(!permission.exists())

        suspend fun login(index: Int) {
            auth.signOut()
            check(auth.currentUser == null)
            val user = requireNotNull(auth.signInWithEmailAndPassword(addresses[index], passwords[index]).await().user)
            check(user.isEmailVerified && user.uid == ids[index])
        }

        runBlocking {
            try {
                withTimeout(210_000) {
                    denied { ref.get(Source.SERVER).await() }
                    step("GUEST_DENIED")
                    for (i in addresses.indices) {
                        val created = auth.createUserWithEmailAndPassword(addresses[i], passwords[i]).await()
                        check(created.additionalUserInfo?.isNewUser == true)
                        ids += requireNotNull(created.user).uid
                        denied { ref.get(Source.SERVER).await() }
                        auth.signOut()
                    }
                    check(ids.distinct().size == 2)
                    step("REGISTERED")
                    // The operator provisions only this pair via the Admin API on the host.
                    withTimeout(90_000) { while (!permission.exists()) delay(500) }
                    val (a, b) = ids
                    login(0)
                    val community = FirestoreCommunity(a)
                    check(community.lookup(Target.URL, target).getOrThrow() == 0)
                    check(community.reports().getOrThrow().rows.isEmpty())
                    denied { db.document("reportLimits/$b").get(Source.SERVER).await() }
                    db.disableNetwork().await()
                    check(community.lookup(Target.URL, target).isFailure)
                    db.enableNetwork().await()
                    check(community.lookup(Target.URL, target).getOrThrow() == 0)
                    step("LOOKUP_RECONNECT")
                    val first = FirestoreFamily(a)
                    val second = FirestoreFamily(b)
                    check(first.links().first { !it.offline }.rows.isEmpty())
                    first.invite(b).getOrThrow()
                    val outgoing = first.links().first { !it.offline }.rows.single()
                    check(!outgoing.incoming && !outgoing.active)
                    denied { db.document("links/$a~$b").update("state", "active").await() }
                    login(1)
                    check(community.lookup(Target.URL, target).isFailure)
                    val incoming = second.links().first { !it.offline }.rows.single()
                    check(incoming.incoming && !incoming.active)
                    second.respond(incoming, true).getOrThrow()
                    val activeB = second.links().first { !it.offline }.rows.single()
                    check(activeB.active)
                    login(0)
                    val activeA = first.links().first { !it.offline }.rows.single()
                    check(activeA.active && activeA.peer == b && activeB.peer == a)
                    step("CONSENT")
                    val room = Room.inMemoryDatabaseBuilder(app, HistoryDatabase::class.java).build()
                    val scan = ScanViewModel(RoomHistory(room.scans(), a))
                    val family = FamilyViewModel(a, first)
                    try {
                        val event = async(start = CoroutineStart.UNDISPATCHED) { scan.highRiskEvents.first() }
                        withContext(Dispatchers.Main) {
                            check(scan.prepareDraft("Bạn trúng thưởng! Gửi OTP ngay", false))
                            check(scan.analyze(false) && scan.selected?.level == Level.HIGH)
                        }
                        event.await()
                        check(family.highRisk().orEmpty().contains("1/1"))
                        denied { first.notify(activeA).getOrThrow() }
                    } finally {
                        scan.viewModelScope.coroutineContext.job.cancelAndJoin()
                        family.viewModelScope.coroutineContext.job.cancelAndJoin()
                        room.close()
                    }
                    step("HIGH_AND_DUPLICATE")
                    login(1)
                    val alert = second.alerts().first { !it.offline }.rows.single()
                    check(!alert.read && alert.sender == a && second.stillLinked(alert).getOrThrow())
                    step("LINK_AND_ALERT_VERIFIED")
                    verifyNotificationLogout(app, b, ::step)
                    login(1)
                    second.markRead(alert.id).getOrThrow()
                    check(second.alerts().first { !it.offline }.rows.single().read)
                    second.respond(activeB, false).getOrThrow()
                    check(!second.stillLinked(alert).getOrDefault(false))
                    login(0)
                    denied { db.document("inbox/$b/alerts/${alert.id}").get(Source.SERVER).await() }
                    check(first.links().first { !it.offline }.rows.isEmpty())
                    check(first.notify(activeA).isFailure)
                    step("READ_UNLINK_DENIED")
                    auth.signOut()
                    check(auth.currentUser == null)
                }
            } catch (error: Exception) {
                val category = (error as? FirebaseFirestoreException)?.code?.name ?: error.javaClass.simpleName
                throw AssertionError("Cloud QA failed ($category) at " +
                    error.stackTrace.firstOrNull { it.fileName == "CloudPairTest.kt" }?.lineNumber)
            } finally {
                try {
                    db.enableNetwork().await()
                } finally {
                    auth.signOut()
                    // Instrumentation may kill the process immediately after the last assertion.
                    // Let Android finish pending preferences writes through a real Activity stop.
                    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                        scenario.onActivity { check(auth.currentUser == null) }
                    }
                    runner.waitForIdleSync()
                }
            }
        }
    }
}

// Run separately, in a fresh process after isolatedPair. Never sign out an unknown user.
@RunWith(AndroidJUnit4::class)
class CloudLogoutTest {
    @Test fun signedOutAfterRestart() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("verifyPairLogout") == "true")
        check(BuildConfig.DEBUG && !BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield")
        check(FirebaseApp.getInstance().options.projectId == "scamshieldvn-mmb")
        check(FirebaseAuth.getInstance().currentUser == null)
    }
}
