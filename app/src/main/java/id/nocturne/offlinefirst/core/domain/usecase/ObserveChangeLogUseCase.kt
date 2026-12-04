package id.nocturne.offlinefirst.core.domain.usecase

import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.domain.repository.ChangeLogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** [entityId] null = semua log, isi = history satu item. */
class ObserveChangeLogUseCase @Inject constructor(
    private val repository: ChangeLogRepository,
) {
    operator fun invoke(entityId: String? = null): Flow<List<ChangeLogEntity>> =
        if (entityId == null) repository.observeAll() else repository.observeByEntity(entityId)
}
