package id.nocturne.offlinefirst.feature.item.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus

@Entity(tableName = "items", indices = [Index(value = ["sku"], unique = true)])
data class ItemEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val qty: Int,
    val unit: String,
    val location: String,
    val note: String?,
    val status: ItemStatus,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
