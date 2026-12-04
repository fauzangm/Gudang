package id.nocturne.offlinefirst.core.domain.repository

import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.domain.model.SyncStatusInfo
import kotlinx.coroutines.flow.Flow

/** Akses baca change_log. Penulisan hanya lewat ChangeLogWriter di dalam transaksi repository feature. */
interface ChangeLogRepository {
    fun observeAll(): Flow<List<ChangeLogEntity>>
    fun observeByEntity(entityId: String): Flow<List<ChangeLogEntity>>
    fun observeSyncStatus(): Flow<SyncStatusInfo>
    fun syncNow()
}
