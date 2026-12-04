package id.nocturne.offlinefirst.core.data.repository

import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogDao
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.data.sync.SyncScheduler
import id.nocturne.offlinefirst.core.device.NetworkMonitor
import id.nocturne.offlinefirst.core.domain.model.SyncStatusInfo
import id.nocturne.offlinefirst.core.domain.repository.ChangeLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ChangeLogRepositoryImpl @Inject constructor(
    private val dao: ChangeLogDao,
    private val syncScheduler: SyncScheduler,
    private val networkMonitor: NetworkMonitor,
) : ChangeLogRepository {

    override fun observeAll(): Flow<List<ChangeLogEntity>> = dao.observeAll()

    override fun observeByEntity(entityId: String): Flow<List<ChangeLogEntity>> = dao.observeByEntity(entityId)

    /** Status online mengikuti koneksi internet HP yang sebenarnya. */
    override fun observeSyncStatus(): Flow<SyncStatusInfo> = combine(
        dao.observePendingCount(),
        dao.observeRejectedCount(),
        syncScheduler.observeRunning(),
        networkMonitor.online,
    ) { pending, rejected, running, online ->
        SyncStatusInfo(
            serverOnline = online,
            pendingCount = pending,
            rejectedCount = rejected,
            syncing = running,
        )
    }

    override fun syncNow() = syncScheduler.syncNow()
}
