package id.nocturne.offlinefirst.feature.item.domain.usecase

import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus
import kotlinx.coroutines.flow.Flow
import id.nocturne.offlinefirst.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class ObserveItemListUseCase @Inject constructor(
    private val repository: ItemRepository,
) {
    operator fun invoke(query: String): Flow<List<Item>> =
        repository.observeItems(ItemStatus.ACTIVE, query)
}
