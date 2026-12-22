package vn.scamshield.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import vn.scamshield.domain.*

@RunWith(AndroidJUnit4::class)
class RoomHistoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = "room-test-${java.util.UUID.randomUUID()}.db"
    private fun open() = Room.databaseBuilder(context, HistoryDatabase::class.java, file)
        .addMigrations(HistoryDatabase.MIGRATION_1_2).build()
    private var db = open()
    private fun repo(owner: String) = RoomHistory(db.scans(), owner)
    private suspend fun RoomHistory.read() = observeHistory().first().getOrThrow()
    private val scan = RuleEngine().analyzeText("Gửi OTP ngay TEST_PRIVATE_94620").getOrThrow()
    @After fun cleanup() {
        db.close()
        context.deleteDatabase(file)
    }

    @Test fun reopenSortAndRestore() = runBlocking {
        val older = scan.copy(createdAt = 12)
        val newer = RuleEngine().analyzeUrl("https://shoppe.vn/private94620").getOrThrow()
            .copy(fromQr = true, createdAt = 99)
        repo("guest").saveScan(newer).getOrThrow()
        repo("guest").saveScan(older).getOrThrow()
        repo("guest").saveScan(older).getOrThrow()
        db.close()
        db = open()
        assertEquals(listOf(newer, older), repo("guest").read())
        assertEquals(listOf(newer), repo("guest").observeRecent().first().getOrThrow())
        assertTrue(repo("user:other").observeRecent().first().getOrThrow().isEmpty())
        val stored = db.scans().observe("guest").first().toString()
        assertFalse(stored.contains("TEST_PRIVATE_94620"))
        assertFalse(stored.contains("private94620"))
    }

    @Test fun isolateOwnersEvenWithSameId() = runBlocking {
        val a = repo("user:a")
        val b = repo("user:b")
        val guest = repo("guest")
        val second = scan.copy(id = "second")
        for (r in listOf(a,b,guest)) r.saveScan(scan).getOrThrow()
        a.saveScan(second).getOrThrow()
        a.deleteScan(scan.id).getOrThrow()
        assertEquals(listOf(second), a.read())
        b.deleteScan(second.id).getOrThrow()
        assertEquals(listOf(second), a.read())
        a.clearHistory().getOrThrow()
        assertTrue(a.read().isEmpty())
        assertEquals(listOf(scan), b.read())
        assertEquals(listOf(scan), guest.read())
    }

    @Test fun restoresBillAmountsAndNullScore() = runBlocking {
        val results = listOf(100_000L, 90_000L, null).mapIndexed { index, actual ->
            scan.copy(id = "bill-$index", createdAt = index.toLong(), type = ScanType.BILL,
                score = null, level = Level.UNKNOWN, signals = emptyList(),
                status = if (actual == null) Status.PARTIAL else Status.COMPLETE,
                bill = BillAmounts.checkBill(BillInput(100_000, actual)).getOrThrow())
        }
        for (result in results) repo("guest").saveScan(result).getOrThrow()
        db.close()
        db = open()
        assertEquals(results.reversed(), repo("guest").read())
        assertTrue(repo("user:a").read().isEmpty())
    }

    @Test fun upgradesV1WithoutLosingScan() = runBlocking {
        db.close()
        val path = context.getDatabasePath(file)
        path.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(path, null).use { legacy ->
            legacy.execSQL("""
                CREATE TABLE scans (owner TEXT NOT NULL, id TEXT NOT NULL, type TEXT NOT NULL,
                score INTEGER, level TEXT NOT NULL, signalsJson TEXT NOT NULL, advice TEXT NOT NULL,
                status TEXT NOT NULL, createdAt INTEGER NOT NULL, fromQr INTEGER NOT NULL,
                PRIMARY KEY(owner, id))
            """.trimIndent())
            legacy.execSQL("CREATE INDEX index_scans_owner_createdAt ON scans(owner, createdAt)")
            legacy.execSQL("INSERT INTO scans VALUES ('guest', 'legacy', 'URL', 45, 'SUSPICIOUS', '[]', '', 'PARTIAL', 42, 1)")
            legacy.version = 1
        }
        db = open()
        val restored = repo("guest").read().single()
        assertEquals("legacy", restored.id)
        assertEquals(45, restored.score)
        assertTrue(restored.fromQr)
        assertNull(restored.bill)
    }
}
