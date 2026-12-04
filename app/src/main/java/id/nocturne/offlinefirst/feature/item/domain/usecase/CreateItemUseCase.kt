package id.nocturne.offlinefirst.feature.item.domain.usecase

import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.core.data.repository.resourceOf
import id.nocturne.offlinefirst.feature.item.domain.model.ItemInput
import id.nocturne.offlinefirst.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class CreateItemUseCase @Inject constructor(
    private val repository: ItemRepository,
) {
    suspend operator fun invoke(input: ItemInput): Resource<String> = resourceOf { repository.create(input) }
}
