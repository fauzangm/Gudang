package id.nocturne.offlinefirst.feature.item.data.repository

import androidx.room.withTransaction
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeAction
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogWriter
import id.nocturne.offlinefirst.core.data.local.changelog.EntityType
import id.nocturne.offlinefirst.core.data.local.db.AppDatabase
import id.nocturne.offlinefirst.core.data.sync.SyncScheduler
import id.nocturne.offlinefirst.feature.item.data.local.entity.ItemEntity
import id.nocturne.offlinefirst.feature.item.data.local.entity.toSnapshotJson
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.model.ItemInput
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus
import id.nocturne.offlinefirst.feature.item.domain.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

/**
 * Setiap perubahan item + baris change_log ditulis dalam satu transaksi (FLOW.md D3),
 * lalu outbox dijadwalkan untuk sync.
 */
class ItemRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val changeLogWriter: ChangeLogWriter,
    private val syncScheduler: SyncScheduler,
) : ItemRepository {

    private val dao get() = db.itemDao()

    override fun observeItems(status: ItemStatus, query: String): Flow<List<Item>> =
        dao.observeByStatus(status, query.trim()).map { list -> list.map { it.toDomain() } }

    override fun observeItem(id: String): Flow<Item?> = dao.observeById(id).map { it?.toDomain() }

    override suspend fun getItem(id: String): Item? = dao.getById(id)?.toDomain()

    override suspend fun create(input: ItemInput): String {
        val now = System.currentTimeMillis()
        val item = ItemEntity(
            id = UUID.randomUUID().toString(),
            sku = input.sku.trim(),
            name = input.name.trim(),
            qty = input.qty,
            unit = input.unit.trim(),
            location = input.location.trim(),
            note = input.note?.trim()?.ifBlank { null },
            status = ItemStatus.ACTIVE,
            createdAt = now,
            updatedAt = now,
        )
        db.withTransaction {
            ensureSkuAvailable(item.sku, item.id)
            dao.insert(item)
            changeLogWriter.append(EntityType.ITEM, item.id, ChangeAction.CREATE, null, item.toSnapshotJson())
        }
        syncScheduler.enqueue()
        return item.id
    }

    override suspend fun update(id: String, input: ItemInput) {
        val changed = db.withTransaction {
            val before = dao.getById(id) ?: error("Item tidak ditemukan")
            check(before.status == ItemStatus.ACTIVE) { "Item di arsip tidak bisa diubah" }
            val after = before.copy(
                sku = input.sku.trim(),
                name = input.name.trim(),
                qty = input.qty,
                unit = input.unit.trim(),
                location = input.location.trim(),
                note = input.note?.trim()?.ifBlank { null },
            )
            if (after == before) return@withTransaction false
            ensureSkuAvailable(after.sku, id)
            val updated = after.copy(updatedAt = System.currentTimeMillis())
            dao.update(updated)
            changeLogWriter.append(
                EntityType.ITEM, id, ChangeAction.UPDATE, before.toSnapshotJson(), updated.toSnapshotJson(),
            )
            true
        }
        if (changed) syncScheduler.enqueue()
    }

    override suspend fun archive(id: String) {
        db.withTransaction {
            val before = dao.getById(id) ?: error("Item tidak ditemukan")
            check(before.status == ItemStatus.ACTIVE) { "Item sudah di arsip" }
            val after = before.copy(status = ItemStatus.ARCHIVED, updatedAt = System.currentTimeMillis())
            dao.update(after)
            changeLogWriter.append(
                EntityType.ITEM, id, ChangeAction.ARCHIVE, before.toSnapshotJson(), after.toSnapshotJson(),
            )
        }
        syncScheduler.enqueue()
    }

    private suspend fun ensureSkuAvailable(sku: String, excludeId: String) {
        require(dao.countSku(sku, excludeId) == 0) { "SKU $sku sudah dipakai (termasuk item di arsip)" }
    }
}
