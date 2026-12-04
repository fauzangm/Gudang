package id.nocturne.offlinefirst.core.data.local.error

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AppErrorLogDao {

    @Insert
    suspend fun insert(entry: AppErrorLogEntity)

    @Query("SELECT * FROM app_error_log WHERE sync_status = 'PENDING' ORDER BY device_time ASC LIMIT :limit")
    suspend fun pendingBatch(limit: Int): List<AppErrorLogEntity>

    @Query("UPDATE app_error_log SET sync_status = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)
}
