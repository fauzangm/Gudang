package id.nocturne.offlinefirst.feature.arsip.domain.usecase

import id.nocturne.offlinefirst.feature.item.domain.model.Item
import kotlinx.coroutines.flow.Flow
import id.nocturne.offlinefirst.feature.arsip.domain.repository.ArsipRepository
import javax.inject.Inject

class ObserveArsipListUseCase @Inject constructor(
    private val repository: ArsipRepository,
) {
    operator fun invoke(query: String): Flow<List<Item>> = repository.observeArchived(query)
}
