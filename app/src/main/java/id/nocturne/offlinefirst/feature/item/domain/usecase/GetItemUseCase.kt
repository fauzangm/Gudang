package id.nocturne.offlinefirst.feature.item.domain.usecase

import id.nocturne.offlinefirst.core.data.repository.Resource
import id.nocturne.offlinefirst.core.data.repository.resourceOf
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class GetItemUseCase @Inject constructor(
    private val repository: ItemRepository,
) {
    suspend operator fun invoke(id: String): Resource<Item> = resourceOf {
        repository.getItem(id) ?: error("Item tidak ditemukan")
    }
}
