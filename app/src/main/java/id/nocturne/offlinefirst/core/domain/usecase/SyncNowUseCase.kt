package id.nocturne.offlinefirst.core.domain.usecase

import id.nocturne.offlinefirst.core.domain.repository.ChangeLogRepository
import javax.inject.Inject

class SyncNowUseCase @Inject constructor(
    private val repository: ChangeLogRepository,
) {
    operator fun invoke() = repository.syncNow()
}
