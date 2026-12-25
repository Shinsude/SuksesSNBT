package id.suksessnbt.app

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction

@Entity(
    tableName = "progress_records",
    primaryKeys = ["ownerKey", "clientId"]
)
data class ProgressRecordEntity(
    val ownerKey: String,
    val clientId: String,
    val activityType: String,
    val label: String,
    val score: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val blankCount: Int,
    val totalCount: Int,
    val completedAt: Long
)

@Dao
interface ProgressRecordDao {
    @Query("SELECT * FROM progress_records WHERE ownerKey = :ownerKey ORDER BY completedAt DESC LIMIT 50")
    suspend fun latest(ownerKey: String): List<ProgressRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: ProgressRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<ProgressRecordEntity>)

    @Query("DELETE FROM progress_records WHERE ownerKey = :ownerKey")
    suspend fun clearOwner(ownerKey: String)

    @Transaction
    suspend fun replaceOwner(ownerKey: String, records: List<ProgressRecordEntity>) {
        clearOwner(ownerKey)
        if (records.isNotEmpty()) upsertAll(records)
    }
}

@Database(
    entities = [ProgressRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SnbtDatabase : RoomDatabase() {
    abstract fun progressRecords(): ProgressRecordDao

    companion object {
        @Volatile
        private var instance: SnbtDatabase? = null

        fun get(context: Context): SnbtDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SnbtDatabase::class.java,
                    "snbt-learning.db"
                ).build().also { instance = it }
            }
    }
}

internal fun ProgressEntry.toEntity(ownerKey: String) = ProgressRecordEntity(
    ownerKey = ownerKey,
    clientId = clientId,
    activityType = type,
    label = label,
    score = score,
    correctCount = correct,
    wrongCount = wrong,
    blankCount = blank,
    totalCount = total,
    completedAt = completedAt
)

internal fun ProgressRecordEntity.toProgressEntry() = ProgressEntry(
    clientId = clientId,
    type = activityType,
    label = label,
    score = score,
    correct = correctCount,
    wrong = wrongCount,
    blank = blankCount,
    total = totalCount,
    completedAt = completedAt
)
