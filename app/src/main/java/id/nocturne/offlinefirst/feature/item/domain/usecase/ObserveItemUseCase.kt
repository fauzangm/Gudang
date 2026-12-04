package id.nocturne.offlinefirst.feature.item.domain.usecase

import id.nocturne.offlinefirst.feature.item.domain.model.Item
import kotlinx.coroutines.flow.Flow
import id.nocturne.offlinefirst.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class ObserveItemUseCase @Inject constructor(
    private val repository: ItemRepository,
) {
    operator fun invoke(id: String): Flow<Item?> = repository.observeItem(id)
}
