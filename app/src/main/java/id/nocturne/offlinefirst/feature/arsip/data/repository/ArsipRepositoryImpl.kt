package id.nocturne.offlinefirst.feature.arsip.data.repository

import androidx.room.withTransaction
import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeAction
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogWriter
import id.nocturne.offlinefirst.core.data.local.changelog.EntityType
import id.nocturne.offlinefirst.core.data.local.db.AppDatabase
import id.nocturne.offlinefirst.core.data.local.error.AppErrorLogger
import id.nocturne.offlinefirst.core.data.local.error.ErrorType
import id.nocturne.offlinefirst.core.data.sync.SyncScheduler
import id.nocturne.offlinefirst.feature.arsip.domain.repository.ArsipRepository
import id.nocturne.offlinefirst.feature.item.data.local.entity.toSnapshotJson
import id.nocturne.offlinefirst.feature.item.data.repository.toDomain
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ArsipRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val changeLogWriter: ChangeLogWriter,
    private val syncScheduler: SyncScheduler,
    private val errorLogger: AppErrorLogger,
) : ArsipRepository {

    private val itemDao get() = db.itemDao()

    override fun observeArchived(query: String): Flow<List<Item>> =
        itemDao.observeByStatus(ItemStatus.ARCHIVED, query.trim()).map { list -> list.map { it.toDomain() } }

    override suspend fun restore(itemId: String) {
        db.withTransaction {
            val before = itemDao.getById(itemId) ?: error("Item tidak ditemukan")
            check(before.status == ItemStatus.ARCHIVED) { "Item tidak berada di arsip" }
            val after = before.copy(status = ItemStatus.ACTIVE, updatedAt = System.currentTimeMillis())
            itemDao.update(after)
            changeLogWriter.append(
                EntityType.ITEM, itemId, ChangeAction.RESTORE, before.toSnapshotJson(), after.toSnapshotJson(),
            )
        }
        syncScheduler.enqueue()
    }

    override suspend fun purge(itemId: String, spvPin: String, reason: String) {
        try {
            require(reason.isNotBlank()) { "Alasan wajib diisi" }
            require(spvPin == AppConstant.SPV_PIN) { "PIN SPV salah" }
            db.withTransaction {
                val before = itemDao.getById(itemId) ?: error("Item tidak ditemukan")
                check(before.status == ItemStatus.ARCHIVED) { "Hanya item di arsip yang bisa dihapus permanen" }
                itemDao.delete(before)
                changeLogWriter.append(
                    entityType = EntityType.ITEM,
                    entityId = itemId,
                    action = ChangeAction.PURGE,
                    beforeJson = before.toSnapshotJson(),
                    afterJson = null,
                    approvedBy = AppConstant.SPV_USER_ID,
                    reason = reason.trim(),
                )
            }
        } catch (e: Exception) {
            // Dicatat di luar transaksi supaya tidak ikut ter-rollback. PIN salah berulang = sinyal kecurangan.
            errorLogger.log(
                type = ErrorType.APPROVAL_INVALID,
                message = e.message ?: "Purge gagal",
                context = mapOf("item_id" to itemId),
            )
            syncScheduler.enqueue()
            throw e
        }
        syncScheduler.enqueue()
    }
}
