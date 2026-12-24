package vn.scamshield.feature.scan

import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.data.local.AiCacheRow
import vn.scamshield.data.remote.*
import vn.scamshield.domain.*

class PlanCacheTest {
    private val scan = RuleEngine().analyzeText("Gửi mã OTP ngay").getOrThrow()
    private val data = requireNotNull(ExplanationPayload.from(scan))
    private val id = CacheIdentity(data)
    private var time = 1000000000L
    private var calls = 0
    private val rows = mutableMapOf<Pair<String, String>, AiCacheRow>()
    private var shared: AiCacheRow? = null
    private var reads = 0
    private val cache = object : PlanCache {
        override suspend fun local(scope: String, key: String, now: Long) = rows[scope to key]
        override suspend fun save(row: AiCacheRow, now: Long) { rows[row.scope to row.cacheKey] = row }
        override suspend fun shared(identity: CacheIdentity, scope: String, uid: String): AiCacheRow? {
            reads++
            return shared?.copy(scope = scope)
        }
    }
    private fun repo(mode: String = "cloud", reply: suspend () -> String? = { data.demoJson() }) =
        ExplanationRepository({ true }, { time }, cache, mode, { time }) { _, _ -> calls++; reply() }
    private suspend fun ExplanationRepository.call(uid: String = "testOwner", online: Boolean = true) =
        explain(scan, uid) { online }
    private fun row(plan: String = data.demoJson()) =
        AiCacheRow(sha256("cloud|testOwner"), id.key, id.canonical, plan, time, time + WEEK_MS)

    @Test fun keyIsStableAndMatchesPublisher() {
        val reversed = scan.copy(signals = scan.signals.reversed(), id = "private", advice = "private")
        assertEquals(id.key, CacheIdentity(requireNotNull(ExplanationPayload.from(reversed))).key)
        assertEquals("1|1|2|gemini-3.5-flash-lite|vi-VN|MESSAGE|SUSPICIOUS|OTP_REQUEST,PRESSURE", id.canonical)
        assertEquals(64, id.key.length)
        val v = CacheVersions()
        for (changed in listOf(v.copy(prompt = 2), v.copy(rules = 3), v.copy(model = "next"),
            v.copy(locale = "en"), v.copy(schema = 3))) assertNotEquals(id.key, CacheIdentity(data, changed).key)
        for (changed in listOf(scan.copy(level = Level.HIGH), scan.copy(type = ScanType.URL),
            scan.copy(signals = scan.signals.take(1)))) {
            assertNotEquals(id.key, CacheIdentity(requireNotNull(ExplanationPayload.from(changed))).key)
        }
    }

    @Test fun missThenOfflineHitWithoutSharedRead() = runTest {
        val repo = repo()
        assertEquals(GeminiOutcome.Failed(GeminiFailure.OFFLINE), repo.call(online = false))
        assertEquals(0, reads)
        assertEquals(ExplanationSource.FRESH, (repo.call() as GeminiOutcome.Explained).source)
        assertEquals(ExplanationSource.ROOM, (repo.call(online = false) as GeminiOutcome.Explained).source)
        assertEquals(1, calls)
        assertEquals(1, reads)
        val persisted = rows.values.single().toString()
        assertFalse(persisted.contains("testOwner") || persisted.contains(scan.id) || persisted.contains(scan.advice))
        assertFalse(persisted.contains("Gửi mã"))
    }

    @Test fun sharedHitPromotesWithoutExtendingAge() = runTest {
        shared = row()
        time += 60000
        val repo = repo()
        for (owner in listOf("A", "B")) {
            assertEquals(ExplanationSource.SHARED, (repo.call(owner) as GeminiOutcome.Explained).source)
            assertEquals(ExplanationSource.ROOM, (repo.call(owner) as GeminiOutcome.Explained).source)
        }
        assertEquals(2, reads)
        assertEquals(2, rows.size)
        assertTrue(rows.values.all { it.expiresAt == shared!!.expiresAt })
        assertEquals(0, calls)
    }

    @Test fun malformedExpiredOrUnsupportedIsAMissInBothLayers() = runTest {
        for (bad in listOf(row("BAD"), row("{}"), row(data.demoJson().replace("PRESSURE","APK")),
            row().copy(canonical = id.canonical + "X"), row().copy(cacheKey = "other"),
            row().copy(createdAt = time + 1), row().copy(expiresAt = time + WEEK_MS + 1),
            row().copy(createdAt = time - 1000, expiresAt = time))) {
            shared = bad
            rows[bad.scope to id.key] = bad
            val before = calls
            assertEquals(ExplanationSource.FRESH, (repo().call() as GeminiOutcome.Explained).source)
            assertEquals(before + 1, calls)
        }
    }

    @Test fun expiresAndIsolatesAccountAndEnvironment() = runTest {
        repo().call()
        for (r in listOf(repo("demo").call(online = false), repo().call("B", false)))
            assertEquals(GeminiOutcome.Failed(GeminiFailure.OFFLINE), r)
        time += WEEK_MS
        assertEquals(ExplanationSource.FRESH, (repo().call() as GeminiOutcome.Explained).source)
        assertEquals(2, calls)
    }

    @Test fun errorsNeverPopulateTheCache() = runTest {
        for (value in listOf(null, "", "{}", data.demoJson().replace("PRESSURE","APK"))) {
            assertTrue(repo { value }.call() is GeminiOutcome.Failed)
        }
        assertTrue(repo { throw java.io.IOException() }.call() is GeminiOutcome.Failed)
        assertTrue(repo { awaitCancellation() }.call() is GeminiOutcome.Failed)
        assertTrue(rows.isEmpty())
    }

    @Test fun tenSubscribersOneProviderAndCancellationReleasesLease() = runTest {
        val repo = repo { delay(100); data.demoJson() }
        val results = List(10) { async { repo.call() } }.awaitAll()
        assertEquals(1, calls)
        assertTrue(results.all { it is GeminiOutcome.Explained })
        rows.clear()
        time += 60000
        val owner = launch(start = CoroutineStart.UNDISPATCHED) { repo.call() }
        owner.cancelAndJoin()
        assertTrue(rows.isEmpty())
        time += 60000
        assertTrue(repo.call() is GeminiOutcome.Explained)
    }
}
