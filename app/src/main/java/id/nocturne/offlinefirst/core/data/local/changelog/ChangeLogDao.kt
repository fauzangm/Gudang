package id.nocturne.offlinefirst.core.data.local.changelog

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Append-only (CLAUDE.md §2.2): hanya ada INSERT dan update kolom sync.
 * Tidak ada @Update isi atau @Delete.
 */
@Dao
interface ChangeLogDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: ChangeLogEntity)

    @Query("SELECT * FROM change_log ORDER BY seq DESC LIMIT 1")
    suspend fun last(): ChangeLogEntity?

    @Query("SELECT * FROM change_log ORDER BY seq DESC")
    fun observeAll(): Flow<List<ChangeLogEntity>>

    @Query("SELECT * FROM change_log WHERE entity_id = :entityId ORDER BY seq DESC")
    fun observeByEntity(entityId: String): Flow<List<ChangeLogEntity>>

    @Query("SELECT COUNT(*) FROM change_log WHERE sync_status IN ('PENDING', 'IN_FLIGHT')")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM change_log WHERE sync_status = 'REJECTED'")
    fun observeRejectedCount(): Flow<Int>

    @Query("SELECT * FROM change_log WHERE sync_status = 'PENDING' ORDER BY seq ASC LIMIT :limit")
    suspend fun pendingBatch(limit: Int): List<ChangeLogEntity>

    @Query("SELECT * FROM change_log WHERE sync_status = 'PENDING' ORDER BY seq ASC LIMIT 1")
    suspend fun oldestPending(): ChangeLogEntity?

    @Query("UPDATE change_log SET sync_status = 'PENDING' WHERE sync_status = 'IN_FLIGHT'")
    suspend fun resetInFlight(): Int

    @Query("UPDATE change_log SET sync_status = 'IN_FLIGHT' WHERE id IN (:ids)")
    suspend fun markInFlight(ids: List<String>)

    @Query(
        "UPDATE change_log SET sync_status = 'PENDING', attempt_count = attempt_count + 1, " +
            "last_error = :error WHERE id IN (:ids)",
    )
    suspend fun markFailed(ids: List<String>, error: String)

    @Query(
        "UPDATE change_log SET sync_status = 'SYNCED', synced_at = :time, last_error = NULL, " +
            "attempt_count = attempt_count + 1 WHERE id IN (:ids)",
    )
    suspend fun markSynced(ids: List<String>, time: Long)

    @Query(
        "UPDATE change_log SET sync_status = 'REJECTED', synced_at = :time, last_error = :verdict, " +
            "attempt_count = attempt_count + 1 WHERE id = :id",
    )
    suspend fun markRejected(id: String, verdict: String, time: Long)
}
