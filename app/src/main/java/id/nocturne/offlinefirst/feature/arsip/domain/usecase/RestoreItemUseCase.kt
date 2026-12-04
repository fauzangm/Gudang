package id.nocturne.offlinefirst.feature.arsip.domain.usecase

import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.core.data.repository.resourceOf
import id.nocturne.offlinefirst.feature.arsip.domain.repository.ArsipRepository
import javax.inject.Inject

class RestoreItemUseCase @Inject constructor(
    private val repository: ArsipRepository,
) {
    suspend operator fun invoke(itemId: String): Resource<Unit> = resourceOf { repository.restore(itemId) }
}
