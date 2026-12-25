package vn.scamshield.data.local

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.json.JSONArray
import org.json.JSONObject
import vn.scamshield.domain.*

/** An instance is permanently bound to one profile, including in-flight writes. */
class RoomHistory(private val dao: ScanDao, private val owner: String) : HistoryRepository {
    private fun ScanResult.toRow(): ScanRow {
        val json = JSONArray()
        signals.forEach { signal ->
            json.put(JSONObject().put("id", signal.id).put("description", signal.description)
                .put("points", signal.points))
        }
        return ScanRow(owner, id, type, score, level, json.toString(), advice, status, createdAt, fromQr,
            bill?.expectedAmount, bill?.actualAmount)
    }

    private fun ScanRow.decode(): ScanResult {
        val json = JSONArray(signalsJson)
        val signals = List(json.length()) { i ->
            val item = json.getJSONObject(i)
            Signal(item.getString("id"), item.getString("description"), item.getInt("points"))
        }
        val bill = billExpected?.let { BillAmounts.checkBill(BillInput(it, billActual)).getOrThrow() }
        return ScanResult(id, type, score, level, signals, advice, status, createdAt, fromQr, bill)
    }

    override fun observeRecent() = dao.recent(owner).results()
    override fun observeHistory(query: HistoryQuery) =
        dao.observe(owner, query.type, query.qr, query.level, query.page * HISTORY_PAGE).results()

    private fun Flow<List<ScanRow>>.results(): Flow<Result<List<ScanResult>>> = distinctUntilChanged()
        .map { rows -> Result.success(rows.map { it.decode() }) }
        .catch { emit(Result.failure(it)) }
        .flowOn(Dispatchers.IO)

    private suspend fun write(action: suspend () -> Unit): Result<Unit> = try {
        withContext(Dispatchers.IO) { action() }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun saveScan(result: ScanResult) = write { dao.save(result.toRow()) }
    override suspend fun deleteScan(id: String) = write { dao.delete(owner, id) }
    override suspend fun clearHistory() = write { dao.clear(owner) }
}
