package vn.scamshield.feature

import java.net.URI
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import vn.scamshield.domain.HistoryRepository
import vn.scamshield.domain.Level
import vn.scamshield.domain.ScanResult

@OptIn(ExperimentalCoroutinesApi::class)
class ScanViewModelSafetyTest {
    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun restoreMain() = Dispatchers.resetMain()

    @Test fun fullAlertBufferOffersRetryOnlyForCurrentScanAndDoesNotDuplicate() = runTest {
        val vm = ScanViewModel(FakeHistory())
        val slowSend = CompletableDeferred<Unit>()
        var received = 0
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.highRiskEvents.collect {
                received++
                if (received == 1) slowSend.await()
            }
        }
        val text = "Bạn đã trúng thưởng! Gửi mã OTP ngay."
        vm.scan(text, false)
        vm.scan(text, false)
        assertEquals(1, received)
        val blocked = vm.scan(text, false)
        assertEquals(blocked.id, vm.familyAlertConfirmationId)
        assertTrue(vm.familyAlertRetry)
        vm.confirmFamilyAlert(blocked.id)
        assertEquals(blocked.id, vm.familyAlertConfirmationId)

        val upgraded = vm.scan("Gửi OTP ngay https://example.org", false)
        assertNull(vm.familyAlertConfirmationId)
        assertFalse(vm.familyAlertRetry)
        checkNotNull(vm.checkCommunity(upgraded.id) { Result.success(3) }).getOrThrow()
        assertTrue(vm.familyAlertRetry)
        slowSend.complete(Unit)
        runCurrent()
        vm.confirmFamilyAlert(blocked.id)
        assertEquals(2, received)
        vm.confirmFamilyAlert(upgraded.id)
        vm.confirmFamilyAlert(upgraded.id)
        assertEquals(3, received)
        assertNull(vm.familyAlertConfirmationId)
        assertFalse(vm.familyAlertRetry)
    }

    @Test fun oneReportRaisesScoreButSendsOneAlertOnlyAfterConfirmation() = runTest {
        val vm = ScanViewModel(FakeHistory())
        val events = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.highRiskEvents.collect { events += it }
        }
        val scan = vm.scan("Gửi OTP ngay https://example.org", isUrl = false)

        assertEquals(60, scan.score)
        checkNotNull(vm.checkCommunity(scan.id) { Result.success(1) }).getOrThrow()
        assertEquals(70, vm.selected?.score)
        assertEquals(Level.HIGH, vm.selected?.level)
        assertEquals(scan.id, vm.familyAlertConfirmationId)
        assertTrue(events.isEmpty())
        assertNull(vm.checkCommunity(scan.id) { error("Đã tra cứu lượt quét này") })
        vm.confirmFamilyAlert("stale")
        assertTrue(events.isEmpty())
        vm.confirmFamilyAlert(scan.id)
        vm.confirmFamilyAlert(scan.id)
        assertEquals(1, events.size)
        assertNull(vm.familyAlertConfirmationId)
    }

    @Test fun threeReportsCanSendOneAlertAndLocalHighDoesNotSendAgain() = runTest {
        val vm = ScanViewModel(FakeHistory())
        val events = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.highRiskEvents.collect { events += it }
        }
        val upgraded = vm.scan("Gửi OTP ngay https://example.org", isUrl = false)
        checkNotNull(vm.checkCommunity(upgraded.id) { Result.success(3) }).getOrThrow()
        assertEquals(80, vm.selected?.score)
        assertEquals(1, events.size)
        assertNull(vm.familyAlertConfirmationId)
        assertNull(vm.checkCommunity(upgraded.id) { error("Đã tra cứu lượt quét này") })
        assertEquals(1, events.size)

        val high = vm.scan("Tôi là nhân viên ngân hàng. Gửi OTP ngay https://example.org", isUrl = false)
        assertEquals(Level.HIGH, high.level)
        assertEquals(2, events.size)
        checkNotNull(vm.checkCommunity(high.id) { Result.success(3) }).getOrThrow()
        assertEquals(2, events.size)
    }

    @Test fun qrCannotOpenDuringLookupOrAfterPositiveReport() = runTest {
        val vm = ScanViewModel(FakeHistory())
        val scan = vm.scan("https://example.org/account", isUrl = true, fromQr = true)
        val previewed = checkNotNull(vm.qrDestination(scan.id))
        val opens = mutableListOf<URI>()
        val response = CompletableDeferred<Result<Int>>()
        val query = async { vm.checkCommunity(scan.id) { response.await() } }
        runCurrent()

        assertTrue(vm.checkingCommunity)
        assertNull(vm.qrDestination(scan.id))
        vm.openQrLink(scan.id, previewed) { opens += it }
        assertTrue(opens.isEmpty())
        response.complete(Result.success(1))
        checkNotNull(query.await()).getOrThrow()

        assertFalse(vm.checkingCommunity)
        assertEquals(10, vm.selected?.score)
        assertNull(vm.qrDestination(scan.id))
        vm.openQrLink(scan.id, previewed) { opens += it }
        assertTrue(opens.isEmpty())
    }

    @Test fun qrOpensOnlyTheAnalyzedUrlAndRejectsStaleConfirmation() = runTest {
        val vm = ScanViewModel(FakeHistory())
        val scan = vm.scan("https://example.org/original", isUrl = true, fromQr = true)
        val previewed = checkNotNull(vm.qrDestination(scan.id))
        val newUrl = URI("https://example.net/other")
        val opens = mutableListOf<URI>()
        assertTrue(vm.prepareDraft(newUrl.toString(), isUrl = true, fromQr = true))
        checkNotNull(vm.checkCommunity(scan.id) { Result.success(0) }).getOrThrow()

        vm.openQrLink(scan.id, newUrl) { opens += it }
        vm.openQrLink(scan.id, previewed) { opens += it }
        assertEquals(listOf(URI("https://example.org/original")), opens)

        assertTrue(vm.analyze(isUrl = true))
        vm.openQrLink(scan.id, previewed) { opens += it }
        assertEquals(1, opens.size)
        vm.openHistory(scan)
        vm.openQrLink(scan.id, previewed) { opens += it }
        assertEquals(1, opens.size)
    }

    @Test fun delayedLookupCannotChangeAReopenedResult() = runTest {
        val vm = ScanViewModel(FakeHistory())
        val scan = vm.scan("https://example.org", isUrl = true, fromQr = true)
        val response = CompletableDeferred<Result<Int>>()
        val query = async { vm.checkCommunity(scan.id) { response.await() } }
        runCurrent()
        vm.openHistory(scan)
        response.complete(Result.success(3))

        assertNull(query.await())
        assertFalse(vm.checkingCommunity)
        assertNull(vm.checkedVotes)
        assertEquals(scan, vm.selected)
    }

    private suspend fun ScanViewModel.scan(text: String, isUrl: Boolean, fromQr: Boolean = false): ScanResult {
        assertTrue(prepareDraft(text, isUrl, fromQr))
        assertTrue(analyze(isUrl))
        return checkNotNull(selected)
    }

    private class FakeHistory : HistoryRepository {
        override fun observeHistory(query: vn.scamshield.domain.HistoryQuery) = flowOf(Result.success(emptyList<ScanResult>()))
        override fun observeRecent() = observeHistory()
        override suspend fun saveScan(result: ScanResult) = Result.success(Unit)
        override suspend fun deleteScan(id: String) = Result.success(Unit)
        override suspend fun clearHistory() = Result.success(Unit)
    }
}
