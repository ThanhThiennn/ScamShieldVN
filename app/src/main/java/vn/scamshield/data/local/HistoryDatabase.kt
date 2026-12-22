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

    @Query("SELECT * FROM scans WHERE owner = :owner ORDER BY createdAt DESC, id DESC")
    fun observe(owner: String): Flow<List<ScanRow>>

    @Query("SELECT * FROM scans WHERE owner = :owner ORDER BY createdAt DESC, id DESC LIMIT 1")
    fun recent(owner: String): Flow<List<ScanRow>>

    @Query("DELETE FROM scans WHERE owner = :owner AND id = :id")
    suspend fun delete(owner: String, id: String)

    @Query("DELETE FROM scans WHERE owner = :owner")
    suspend fun clear(owner: String)
}

@Database(entities = [ScanRow::class], version = 2, exportSchema = true)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun scans(): ScanDao

    companion object {
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scans ADD COLUMN billExpected INTEGER")
                db.execSQL("ALTER TABLE scans ADD COLUMN billActual INTEGER")
            }
        }

        @Volatile private var instance: HistoryDatabase? = null
        fun get(context: Context): HistoryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, HistoryDatabase::class.java,
                "scan-history.db").addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}
