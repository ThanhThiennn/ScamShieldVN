package vn.scamshield.domain

import kotlinx.coroutines.flow.Flow

enum class ScanType { MESSAGE, URL, BILL }
enum class Level { LOW, SUSPICIOUS, HIGH, UNKNOWN }
enum class Status { COMPLETE, PARTIAL, ERROR }
data class ScanInput(val type: ScanType, val text: String) {
    companion object {
        const val MAX_TEXT_LENGTH = 5000
    }
}
data class Signal(val id: String, val description: String, val points: Int)
data class ScanResult(val id: String, val type: ScanType, val score: Int?, val level: Level,
    val signals: List<Signal>, val advice: String, val status: Status, val createdAt: Long,
    val fromQr: Boolean = false, val bill: BillResult? = null)
data class BillInput(val expectedAmount: Long, val confirmedAmount: Long?)
enum class BillStatus { MATCH, MISMATCH, INSUFFICIENT_DATA }
data class BillResult(val status: BillStatus, val expectedAmount: Long, val actualAmount: Long?)
enum class Target { URL, PHONE, BANK_ACCOUNT }
data class ReportInput(val type: Target, val normalizedValue: String, val reasonCode: String)
interface Analyzer {
    fun analyzeText(text: String): Result<ScanResult>
    fun analyzeUrl(url: String): Result<ScanResult>
}
interface BillChecker { fun checkBill(input: BillInput): Result<BillResult> }
// Repository scopes all operations to the active owner. Never persist ScanInput.
const val HISTORY_PAGE = 50
data class HistoryQuery(val type: ScanType? = null, val qr: Boolean? = null,
                        val level: Level? = null, val page: Int = 0) {
    init { require(page in 0..Int.MAX_VALUE / HISTORY_PAGE) }
}
interface HistoryRepository {
    suspend fun saveScan(result: ScanResult): Result<Unit>
    fun observeRecent(): Flow<Result<List<ScanResult>>>
    fun observeHistory(query: HistoryQuery = HistoryQuery()): Flow<Result<List<ScanResult>>>
    suspend fun deleteScan(id: String): Result<Unit>
    suspend fun clearHistory(): Result<Unit>
}
interface CommunityRepository {
    suspend fun reports(after: ReportCursor? = null): Result<ReportPage>
    suspend fun trends(): Result<Map<ReportReason, Long>>
    suspend fun submitReport(input: ReportInput): Result<Unit>
    suspend fun lookup(type: Target, value: String): Result<Int>
}
data class Account(
    val uid: String, val email: String, val verified: Boolean,
    val displayName: String? = null, val methods: Set<String> = emptySet(),
    val createdAt: Long? = null, val lastLoginAt: Long? = null
)
interface AuthRepository {
    val session: Flow<Account?>
    suspend fun register(email: String, password: String): Result<Account>
    suspend fun sendVerification(): Result<Unit>
    suspend fun refreshAccount(): Result<Account>
    suspend fun login(email: String, password: String): Result<Account>
    suspend fun resetPassword(email: String): Result<Unit>
    suspend fun logout(): Result<Unit>
}

// Only local rule IDs and the final decision may be passed to an explanation provider.
data class ExplanationInput(val level: Level, val score: Int, val ruleIds: List<String>)

fun ScanResult.explanationInput(): ExplanationInput? {
    if (type == ScanType.BILL || score == null || level == Level.UNKNOWN) return null
    return ExplanationInput(level, score, signals.map { it.id }.distinct())
}

fun interface ExplanationProvider {
    suspend fun explain(input: ExplanationInput): Result<String>
}
