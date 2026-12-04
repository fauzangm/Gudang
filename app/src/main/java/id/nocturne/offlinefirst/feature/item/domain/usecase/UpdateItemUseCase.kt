package id.nocturne.offlinefirst.feature.item.domain.usecase

import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.core.data.repository.resourceOf
import id.nocturne.offlinefirst.feature.item.domain.model.ItemInput
import id.nocturne.offlinefirst.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class UpdateItemUseCase @Inject constructor(
    private val repository: ItemRepository,
) {
    suspend operator fun invoke(id: String, input: ItemInput): Resource<Unit> =
        resourceOf { repository.update(id, input) }
}
