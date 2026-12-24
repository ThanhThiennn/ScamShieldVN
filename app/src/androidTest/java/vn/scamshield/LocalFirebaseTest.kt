package vn.scamshield

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import vn.scamshield.data.local.HistoryDatabase
import vn.scamshield.data.local.RoomHistory
import vn.scamshield.feature.ScanViewModel
import vn.scamshield.feature.family.FamilyViewModel
import com.google.firebase.auth.FirebaseAuth
import android.app.NotificationManager
import android.content.Context
import vn.scamshield.feature.family.LocalNotification
import com.google.firebase.firestore.FirebaseFirestoreException
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.channels.Channel
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import vn.scamshield.data.remote.*
import vn.scamshield.domain.*
import vn.scamshield.domain.Target

@RunWith(AndroidJUnit4::class)
class LocalFirebaseTest {
    private val auth get() = FirebaseAuth.getInstance()

    private val credentials = mutableMapOf<String, Pair<String, String>>()
    private suspend fun register(): String {
        val email = "test-" + UUID.randomUUID() + "@example.test"
        val password = UUID.randomUUID().toString()
        val user = auth.createUserWithEmailAndPassword(email, password).await().user!!
        credentials[user.uid] = email to password
        user.sendEmailVerification().await()
        val code = withContext(Dispatchers.IO) {
            val endpoint = URL("http://${BuildConfig.DEMO_HOST}:${BuildConfig.DEMO_AUTH_PORT}/emulator/v1/projects/demo-scamshield-vn/oobCodes")
            val codes = JSONObject(endpoint.readText()).getJSONArray("oobCodes")
            (0 until codes.length()).map { codes.getJSONObject(it) }
                .first { it.getString("email") == email }.getString("oobCode")
        }
        auth.applyActionCode(code).await()
        user.reload().await()
        user.getIdToken(true).await()
        assertTrue(user.isEmailVerified)
        return user.uid
    }

    private suspend fun login(uid: String) {
        val (email, password) = credentials.getValue(uid)
        auth.signInWithEmailAndPassword(email, password).await()
    }

    private suspend fun scanHigh(uid: String, repo: FirestoreFamily, count: Int = 1) = coroutineScope {
        val room = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), HistoryDatabase::class.java).build()
        val scan = ScanViewModel(RoomHistory(room.scans(), uid))
        val family = FamilyViewModel(uid, repo)
        try {
            val event = async(start = CoroutineStart.UNDISPATCHED) { scan.highRiskEvents.first() }
            withContext(Dispatchers.Main) {
                scan.edit(TextFieldValue("Xin chào"), false)
                assertTrue(scan.analyze(false))
                scan.checkBill(100_000, 90_000)
                assertFalse(event.isCompleted)
                scan.edit(TextFieldValue("Bạn trúng thưởng! Gửi OTP ngay"), false)
                assertTrue(scan.analyze(false))
            }
            event.await()
            assertTrue(family.highRisk().orEmpty().contains("$count/$count"))
        } finally {
            scan.viewModelScope.coroutineContext.job.cancelAndJoin()
            family.viewModelScope.coroutineContext.job.cancelAndJoin()
            room.close()
        }
    }

    @Test fun syntheticWebRiskOnFunctionsEmulator() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        assumeTrue(androidx.test.platform.app.InstrumentationRegistry.getArguments()
            .getString("localFunctions") == "synthetic")
        runBlocking {
            // The Functions SDK also initializes Firebase Installations, which needs a real API key.
            // Exercise the callable HTTP protocol strictly against the local demo instead.
            suspend fun fixture(value: String, status: Int): String = withContext(Dispatchers.IO) {
                val host = BuildConfig.DEMO_HOST
                check(host == "10.0.2.2" || host == "127.0.0.1")
                val endpoint = URL("http://$host:5001/demo-scamshield-vn/asia-southeast1/webRiskFixture")
                val connection = endpoint.openConnection() as java.net.HttpURLConnection
                try {
                    connection.instanceFollowRedirects = false
                    connection.connectTimeout = 5_000
                    connection.readTimeout = 20_000
                    connection.requestMethod = "POST"
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json")
                    auth.currentUser?.let { user ->
                        val proof = requireNotNull(user.getIdToken(false).await().token)
                        connection.setRequestProperty("Authorization", "Bearer $proof")
                    }
                    val body = JSONObject().put("data", JSONObject().put("sample", value))
                    connection.outputStream.use { it.write(body.toString().toByteArray()) }
                    assertEquals(status, connection.responseCode)
                    val stream = if (status == 200) connection.inputStream else connection.errorStream
                    val response = JSONObject(stream.bufferedReader().use { it.readText() })
                    if (status != 200) return@withContext response.getJSONObject("error").getString("status")
                    val result = response.getJSONObject("result")
                    check(result.getBoolean("mock"))
                    result.getString("verdict")
                } finally {
                    connection.disconnect()
                }
            }
            try {
                auth.signOut()
                assertEquals("PERMISSION_DENIED", fixture("flag", 403))
                register()
                assertEquals("MATCH", fixture("flag", 200))
                assertEquals("NO_MATCH", fixture("unlisted", 200))
                assertEquals("INVALID_ARGUMENT", fixture("url", 400))
            } finally { auth.signOut() }
        }
    }

    @Test fun accountRepositoryReauthAndSwitch() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        val repo = FirebaseAccounts(auth)
        runBlocking {
            try {
                val address = "qa-" + UUID.randomUUID() + "@example.test"
                val secret = UUID.randomUUID().toString()
                val a = repo.register(address, secret).getOrThrow()
                assertFalse(a.verified)
                assertTrue("password" in a.methods)
                repo.logout().getOrThrow()
                assertNull(repo.session.value)
                assertTrue(repo.login(address, secret.reversed()).isFailure)
                val again = repo.login(address, secret).getOrThrow()
                assertEquals(a.uid, again.uid)
                assertEquals(a.createdAt, again.createdAt)
                val proof = com.google.firebase.auth.EmailAuthProvider.getCredential(address, secret)
                repo.reauthenticate(a.uid, proof)
                repo.logout().getOrThrow()
                val b = register()
                assertTrue(runCatching { repo.reauthenticate(a.uid, proof) }.isFailure)
                assertEquals(b, repo.refreshAccount().getOrThrow().uid)
                assertTrue(repo.session.value!!.verified)
            } finally {
                auth.signOut()
                repo.close()
            }
        }
    }

    @Test fun reviewedPlanRoundTrip() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        assumeTrue(androidx.test.platform.app.InstrumentationRegistry.getArguments()
            .getString("publishedPlan") == "synthetic")
        runBlocking {
            val cache = AndroidPlanCache(ApplicationProvider.getApplicationContext())
            val scan = RuleEngine().analyzeText("Gửi mã OTP ngay").getOrThrow()
            try {
                repeat(2) {
                    val uid = register()
                    val repo = ExplanationRepository({ auth.currentUser?.uid == it },
                        android.os.SystemClock::elapsedRealtime, cache, "demo") { _, _ ->
                        error("No model in Demo")
                    }
                    val start = android.os.SystemClock.elapsedRealtimeNanos()
                    val shared = repo.explain(scan, uid) { true }
                    val afterShared = android.os.SystemClock.elapsedRealtimeNanos()
                    assertEquals(vn.scamshield.feature.scan.ExplanationSource.SHARED,
                        (shared as vn.scamshield.feature.scan.GeminiOutcome.Explained).source)
                    val beforeRoom = android.os.SystemClock.elapsedRealtimeNanos()
                    val offline = repo.explain(scan, uid) { false }
                    val afterRoom = android.os.SystemClock.elapsedRealtimeNanos()
                    assertEquals(vn.scamshield.feature.scan.ExplanationSource.ROOM,
                        (offline as vn.scamshield.feature.scan.GeminiOutcome.Explained).source)
                    // A distinct synthetic payload is absent from the emulator. Never call a network model.
                    val other = RuleEngine().analyzeText("Gửi cho tôi: mã OTP").getOrThrow()
                    var calls = 0
                    val mock = ExplanationRepository({ auth.currentUser?.uid == it },
                        android.os.SystemClock::elapsedRealtime, cache, "demo") { _, input ->
                        calls++
                        input.demoJson()
                    }
                    val beforeMiss = android.os.SystemClock.elapsedRealtimeNanos()
                    val fresh = mock.explain(other, uid) { true }
                    val afterMiss = android.os.SystemClock.elapsedRealtimeNanos()
                    assertEquals(vn.scamshield.feature.scan.ExplanationSource.FRESH,
                        (fresh as vn.scamshield.feature.scan.GeminiOutcome.Explained).source)
                    assertEquals(vn.scamshield.feature.scan.ExplanationSource.ROOM,
                        (mock.explain(other, uid) { false } as vn.scamshield.feature.scan.GeminiOutcome.Explained).source)
                    assertEquals(1, calls)
                    android.util.Log.i("ShieldCacheQA", "sharedUs=${(afterShared - start) / 1000} " +
                        "roomUs=${(afterRoom - beforeRoom) / 1000} mockMissUs=${(afterMiss - beforeMiss) / 1000}")
                    auth.signOut()
                    assertTrue(repo.explain(scan, uid) { false } is vn.scamshield.feature.scan.GeminiOutcome.Failed)
                }
            } finally { auth.signOut() }
        }
    }

    @Test fun repositoryCannotReuseThePreviousSession() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        runBlocking {
            try {
                val owner = register()
                val reports = FirestoreCommunity(owner)
                val family = FirestoreFamily(owner)
                val viewer = register()
                assertTrue(reports.reports(null).isFailure)
                assertTrue(family.invite(viewer).isFailure)
                assertTrue(runCatching { family.links().first() }.isFailure)
                auth.signOut()
                assertTrue(reports.reports(null).isFailure)
                assertTrue(family.markRead("notARealAlert").isFailure)
                assertTrue(runCatching { family.alerts().first() }.isFailure)
            } finally { auth.signOut() }
        }
    }

    @Test fun highQueueRetryHasOneDelivery() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        runBlocking {
            val room = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), HistoryDatabase::class.java).build()
            try {
                withTimeout(60_000) {
                    val a = register()
                    val b = register()
                    val sender = FirestoreFamily(a)
                    val receiver = FirestoreFamily(b)
                    receiver.invite(a).getOrThrow()
                    login(a)
                    sender.respond(sender.links().first { !it.offline }.rows.single(), true).getOrThrow()
                    val scan = ScanViewModel(RoomHistory(room.scans(), "user:$a"))
                    val family = FamilyViewModel(a, sender)
                    val started = CompletableDeferred<Unit>()
                    val release = CompletableDeferred<Unit>()
                    val outcomes = Channel<String?>(Channel.UNLIMITED)
                    val collector = launch(start = CoroutineStart.UNDISPATCHED) {
                        scan.highRiskEvents.collect {
                            started.complete(Unit)
                            release.await()
                            outcomes.send(family.highRisk())
                        }
                    }
                    try {
                        withContext(Dispatchers.Main) {
                            assertTrue(scan.prepareDraft("Bạn trúng thưởng! Gửi OTP ngay", false))
                            assertTrue(scan.analyze(false))
                            started.await()
                            assertTrue(scan.analyze(false))
                            assertTrue(scan.analyze(false))
                            val id = checkNotNull(scan.selected).id
                            assertTrue(scan.familyAlertRetry)
                            assertEquals(id, scan.familyAlertConfirmationId)
                            release.complete(Unit)
                            assertTrue(outcomes.receive().orEmpty().contains("1/1"))
                            assertTrue(outcomes.receive().orEmpty().contains("0/1"))
                            scan.confirmFamilyAlert(id)
                            scan.confirmFamilyAlert(id)
                            assertNull(scan.familyAlertConfirmationId)
                            assertFalse(scan.familyAlertRetry)
                            assertTrue(outcomes.receive().orEmpty().contains("0/1"))
                        }
                        login(b)
                        assertEquals(a, receiver.alerts().first { !it.offline }.rows.single().sender)
                    } finally {
                        collector.cancelAndJoin()
                        scan.viewModelScope.coroutineContext.job.cancelAndJoin()
                        family.viewModelScope.coroutineContext.job.cancelAndJoin()
                    }
                }
            } finally {
                auth.signOut()
                room.close()
            }
        }
    }

    @Test fun bankLookupRejectsPartialKeys() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        runBlocking {
            try {
                val repo = FirestoreCommunity(register())
                val account = "00123456"
                repo.submitReport(ReportInput(Target.BANK_ACCOUNT, account, ReportReason.JOBS.name)).getOrThrow()
                fun targets(s: String) = UrlReportTarget.extract(ScanInput(ScanType.MESSAGE, "STK $s"))
                for (bad in listOf("$account-789", "$account.789", "${account}ABC", "$account/0900000000")) {
                    assertTrue(targets(bad).isEmpty())
                }
                assertEquals(1, repo.lookupTargets(targets("0012 3456")).getOrThrow())
            } finally {
                auth.signOut()
            }
        }
    }

    @Test fun familyRoundTrip() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        runBlocking {
            try {
                withTimeout(45_000) {
                    val a = register()
                    val b = register()
                    val first = FirestoreFamily(a)
                    val second = FirestoreFamily(b)
                    second.invite(a).getOrThrow()
                    login(a)
                    val pending = first.links().first { !it.offline }.rows.single()
                    assertTrue(pending.incoming && !pending.active)
                    first.respond(pending, true).getOrThrow()
                    val active = first.links().first { !it.offline }.rows.single()
                    scanHigh(a, first)
                    login(b)
                    val alert = second.alerts().first { !it.offline }.rows.single()
                    assertFalse(alert.read)
                    assertTrue(second.stillLinked(alert).getOrThrow())
                    assertEquals(a, alert.sender)
                    second.markRead(alert.id).getOrThrow()
                    assertTrue(second.alerts().first { !it.offline }.rows.single().read)
                    second.respond(second.links().first { !it.offline }.rows.single(), false).getOrThrow()
                    assertFalse(second.stillLinked(alert).getOrDefault(false))
                    login(a)
                    assertTrue(first.links().first { !it.offline }.rows.isEmpty())
                    assertTrue(first.notify(active).isFailure)
                }
            } finally {
                auth.signOut()
            }
        }
    }

    @Test fun multipleRelativesAndOffline() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        runBlocking {
            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            try {
                withTimeout(80_000) {
                    val a = register()
                    val b = register()
                    FirestoreFamily(b).invite(a).getOrThrow()
                    val c = register()
                    FirestoreFamily(c).invite(a).getOrThrow()
                    login(a)
                    val repo = FirestoreFamily(a)
                    val pending = repo.links().first { !it.offline }.rows
                    assertEquals(2, pending.size)
                    for (item in pending) repo.respond(item, true).getOrThrow()
                    scanHigh(a, repo, 2)
                    for (other in listOf(b, c)) {
                        login(other)
                        assertEquals(a, FirestoreFamily(other).alerts().first { !it.offline }.rows.single().sender)
                        assertTrue(FirestoreCommunity(a).lookup(Target.URL, "example.org").isFailure)
                    }
                    db.disableNetwork().await()
                    assertTrue(FirestoreCommunity(c).lookup(Target.URL, "example.org").isFailure)
                    db.enableNetwork().await()
                    assertTrue(FirestoreCommunity(c).lookup(Target.URL, "example.org").isSuccess)
                }
            } finally {
                db.enableNetwork().await()
                auth.signOut()
            }
        }
    }

    @Test fun verifiedReportRoundTrip() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        runBlocking {
            try {
                val repo = FirestoreCommunity(register())
                val input = ReportInput(Target.URL, "example.org/" + UUID.randomUUID(), ReportReason.JOBS.name)
                val before = repo.trends().getOrThrow().getValue(ReportReason.JOBS)
                repo.submitReport(input).getOrThrow()
                assertEquals(1, repo.lookup(input.type, input.normalizedValue).getOrThrow())
                val resultTarget = checkNotNull(UrlReportTarget.from("https://${input.normalizedValue}"))
                assertEquals(1, repo.lookupUrl(resultTarget).getOrThrow())
                val room = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), HistoryDatabase::class.java).build()
                val history = RoomHistory(room.scans(), "synthetic")
                val scan = ScanViewModel(history)
                try {
                    withContext(Dispatchers.Main) {
                        scan.prepareDraft("Gửi OTP ngay https://${input.normalizedValue}?ignore=1", false)
                        assertTrue(scan.analyze(false))
                        val original = checkNotNull(scan.selected)
                        assertEquals(60, original.score)
                        checkNotNull(scan.checkCommunity(original.id, repo::lookupTargets)).getOrThrow()
                        assertEquals(1, scan.checkedVotes)
                        assertNull(scan.checkCommunity(original.id, repo::lookupTargets))
                        assertEquals(original.id, scan.familyAlertConfirmationId)
                        assertEquals(70, scan.selected?.score)
                        assertEquals(Level.HIGH, scan.selected?.level)
                        val rows = withTimeout(5000) {
                            history.observeHistory().first { it.getOrThrow().singleOrNull()?.score == 70 }.getOrThrow()
                        }
                        assertEquals(original.id, rows.single().id)
                        assertEquals(1, rows.single().signals.count { it.id == "COMMUNITY" })
                    }
                } finally {
                    scan.viewModelScope.coroutineContext.job.cancelAndJoin()
                    room.close()
                }
                assertEquals(0, repo.lookupUrl(checkNotNull(UrlReportTarget.from("https://no-report.example/"))).getOrThrow())
                assertEquals(before + 1, repo.trends().getOrThrow().getValue(ReportReason.JOBS))
                val page = repo.reports().getOrThrow()
                assertEquals(ReportReason.JOBS, page.rows.single().reason)
                assertEquals(Target.URL, page.rows.single().type)
                assertNull(page.next)
                assertTrue(repo.submitReport(input).exceptionOrNull() is DuplicateReport)
            } finally {
                auth.signOut()
            }
        }
    }

    @Test fun authErrorsSessionAndConsentRevocation() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        runBlocking {
            try {
                withTimeout(55_000) {
                    val a = register()
                    val b = register()
                    auth.signOut()
                    assertNull(auth.currentUser)
                    val badLogin = runCatching {
                        auth.signInWithEmailAndPassword(credentials.getValue(a).first, UUID.randomUUID().toString()).await()
                    }
                    assertTrue(badLogin.isFailure)
                    assertNull(auth.currentUser)
                    login(a)
                    assertEquals(a, auth.currentUser?.uid)
                    val repo = FirestoreFamily(a)
                    repo.invite(b).getOrThrow()
                    val link = repo.links().first { !it.offline }.rows.single()
                    assertTrue(repo.links(link.id).first { !it.offline }.rows.isEmpty())
                    repo.respond(link, false).getOrThrow()
                    repo.invite(b).getOrThrow()
                    login(b)
                    assertTrue(FirestoreCommunity(a).reports().isFailure)
                    val other = FirestoreFamily(b)
                    val pending = other.links().first { !it.offline }.rows.single()
                    other.respond(pending, false).getOrThrow()
                    assertTrue(other.links().first { !it.offline }.rows.isEmpty())
                }
            } finally { auth.signOut() }
        }
    }

    @Test fun quotaAndPermissionMessagesAreDistinct() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE)
        fun message(code: FirebaseFirestoreException.Code) = cloudError(FirebaseFirestoreException("test", code))
        assertTrue(message(FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED).contains("giới hạn dịch vụ"))
        assertTrue(message(FirebaseFirestoreException.Code.PERMISSION_DENIED).contains("bị từ chối"))
    }

    @Test fun localNotificationHonorsSessionAndPermission() {
        assumeTrue(BuildConfig.LOCAL_FIREBASE && BuildConfig.APPLICATION_ID == "vn.scamshield.demo")
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = context.getSystemService(NotificationManager::class.java)
        fun posted() = manager.activeNotifications.any { it.id == LocalNotification.ID }
        runBlocking {
            try {
                withTimeout(35_000) {
                    val uid = register()
                    LocalNotification.show(context, "unrelated")
                    delay(350)
                    assertFalse(posted())
                    val allowed = LocalNotification.allowed(context)
                    LocalNotification.show(context, uid)
                    if (allowed) {
                        while (!posted()) delay(100)
                        LocalNotification.show(context, uid)
                        delay(350)
                        assertEquals(1, manager.activeNotifications.count { it.id == LocalNotification.ID })
                        verifyNotificationLogout(ApplicationProvider.getApplicationContext(), uid)
                    } else {
                        delay(350)
                        assertFalse(posted())
                    }
                }
            } finally {
                manager.cancel(LocalNotification.ID)
                auth.signOut()
            }
        }
    }
}
