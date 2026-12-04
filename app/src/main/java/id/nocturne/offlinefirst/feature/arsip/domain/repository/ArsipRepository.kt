package id.nocturne.offlinefirst.feature.arsip.domain.repository

import id.nocturne.offlinefirst.feature.item.domain.model.Item
import kotlinx.coroutines.flow.Flow

interface ArsipRepository {
    fun observeArchived(query: String): Flow<List<Item>>

    /** RESTORE boleh dilakukan operator tanpa approval (FLOW.md D5). */
    suspend fun restore(itemId: String)

    /** PURGE hanya jika PIN SPV benar (FLOW.md §5.4). */
    suspend fun purge(itemId: String, spvPin: String, reason: String)
}
