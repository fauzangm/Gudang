package id.nocturne.offlinefirst.feature.item.data.local.entity

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus
import kotlinx.coroutines.flow.Flow

/** Hanya dipanggil dari RepositoryImpl di dalam transaksi bersama ChangeLogWriter. */
@Dao
interface ItemDao {

    /** Item + status sync gabungan dari change_log miliknya (REJECTED > PENDING > SYNCED). */
    @Query(
        "SELECT items.*, CASE " +
            "WHEN EXISTS(SELECT 1 FROM change_log c WHERE c.entity_id = items.id AND c.sync_status = 'REJECTED') THEN 'REJECTED' " +
            "WHEN EXISTS(SELECT 1 FROM change_log c WHERE c.entity_id = items.id AND c.sync_status IN ('PENDING', 'IN_FLIGHT')) THEN 'PENDING' " +
            "ELSE 'SYNCED' END AS sync_state " +
            "FROM items WHERE status = :status AND " +
            "(sku LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%') " +
            "ORDER BY updated_at DESC",
    )
    fun observeByStatus(status: ItemStatus, query: String): Flow<List<ItemWithSyncRow>>

    @Query("SELECT * FROM items WHERE id = :id")
    fun observeById(id: String): Flow<ItemEntity?>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getById(id: String): ItemEntity?

    @Query("SELECT COUNT(*) FROM items WHERE sku = :sku AND id != :excludeId")
    suspend fun countSku(sku: String, excludeId: String): Int

    @Insert
    suspend fun insert(item: ItemEntity)

    @Update
    suspend fun update(item: ItemEntity)

    @Delete
    suspend fun delete(item: ItemEntity)
}
