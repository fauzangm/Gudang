package id.nocturne.offlinefirst.core.domain.usecase

import id.nocturne.offlinefirst.core.domain.model.SyncStatusInfo
import id.nocturne.offlinefirst.core.domain.repository.ChangeLogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSyncStatusUseCase @Inject constructor(
    private val repository: ChangeLogRepository,
) {
    operator fun invoke(): Flow<SyncStatusInfo> = repository.observeSyncStatus()
}
