package vn.scamshield.data.local

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import vn.scamshield.domain.*

@Entity(tableName = "scans", primaryKeys = ["owner", "id"], indices = [Index("owner", "createdAt")])
data class ScanRow(
    val owner: String,
    val id: String,
    val type: ScanType,
    val score: Int?,
    val level: Level,
    val signalsJson: String,
    val advice: String,
    val status: Status,
    val createdAt: Long,
    val fromQr: Boolean,
    val billExpected: Long?,
    val billActual: Long?
)

@Dao
interface ScanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(row: ScanRow)

    @Query("""SELECT * FROM scans WHERE owner = :owner
        AND (:type IS NULL OR type = :type) AND (:qr IS NULL OR fromQr = :qr)
        AND (:level IS NULL OR level = :level)
        ORDER BY createdAt DESC, id DESC LIMIT 51 OFFSET :offset""")
    fun observe(owner: String, type: ScanType? = null, qr: Boolean? = null,
                level: Level? = null, offset: Int = 0): Flow<List<ScanRow>>

    @Query("SELECT * FROM scans WHERE owner = :owner ORDER BY createdAt DESC, id DESC LIMIT 1")
    fun recent(owner: String): Flow<List<ScanRow>>

    @Query("DELETE FROM scans WHERE owner = :owner AND id = :id")
    suspend fun delete(owner: String, id: String)

    @Query("DELETE FROM scans WHERE owner = :owner")
    suspend fun clear(owner: String)
}

@Entity(tableName = "ai_cache", primaryKeys = ["scope", "cacheKey"], indices = [Index("expiresAt")])
data class AiCacheRow(
    val scope: String, val cacheKey: String, val canonical: String,
    val plan: String, val createdAt: Long, val expiresAt: Long
)

@Dao
interface AiCacheDao {
    @Query("SELECT * FROM ai_cache WHERE scope=:scope AND cacheKey=:key AND expiresAt>:now LIMIT 1")
    suspend fun find(scope: String, key: String, now: Long): AiCacheRow?

    @Query("DELETE FROM ai_cache WHERE expiresAt <= :now")
    suspend fun prune(now: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(row: AiCacheRow)

    @Query("""DELETE FROM ai_cache WHERE rowid IN
              (SELECT rowid FROM ai_cache ORDER BY expiresAt DESC, rowid DESC LIMIT -1 OFFSET 100)""")
    suspend fun trim()

    @Transaction
    suspend fun store(row: AiCacheRow, now: Long) {
        require(row.plan.length in 1..360 && row.canonical.length in 1..512)
        prune(now)
        insert(row)
        trim()
    }
}

@Database(entities = [ScanRow::class, AiCacheRow::class], version = 3, exportSchema = true)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun scans(): ScanDao

    abstract fun aiCache(): AiCacheDao

    companion object {
        internal val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE ai_cache (scope TEXT NOT NULL, cacheKey TEXT NOT NULL,
                    canonical TEXT NOT NULL, plan TEXT NOT NULL, createdAt INTEGER NOT NULL,
                    expiresAt INTEGER NOT NULL, PRIMARY KEY(scope, cacheKey))""")
                db.execSQL("CREATE INDEX index_ai_cache_expiresAt ON ai_cache(expiresAt)")
            }
        }

        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scans ADD COLUMN billExpected INTEGER")
                db.execSQL("ALTER TABLE scans ADD COLUMN billActual INTEGER")
            }
        }

        @Volatile private var instance: HistoryDatabase? = null
        fun get(context: Context): HistoryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, HistoryDatabase::class.java,
                "scan-history.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
        }
    }
}
