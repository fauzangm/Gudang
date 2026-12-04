package id.nocturne.offlinefirst.feature.arsip.domain.usecase

import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.core.data.repository.resourceOf
import id.nocturne.offlinefirst.feature.arsip.domain.repository.ArsipRepository
import javax.inject.Inject

class PurgeItemUseCase @Inject constructor(
    private val repository: ArsipRepository,
) {
    suspend operator fun invoke(
        itemId: String,
        spvPin: String,
        reason: String,
    ): Resource<Unit> = resourceOf { repository.purge(itemId, spvPin, reason) }
}
