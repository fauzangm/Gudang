package id.nocturne.offlinefirst.feature.item.domain.repository

import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.model.ItemInput
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus
import kotlinx.coroutines.flow.Flow

interface ItemRepository {
    fun observeItems(status: ItemStatus, query: String): Flow<List<Item>>
    fun observeItem(id: String): Flow<Item?>
    suspend fun getItem(id: String): Item?

    /** @return id item baru */
    suspend fun create(input: ItemInput): String
    suspend fun update(id: String, input: ItemInput)
    suspend fun archive(id: String)
}
