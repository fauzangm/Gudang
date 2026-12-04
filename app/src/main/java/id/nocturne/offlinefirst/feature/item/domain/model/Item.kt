package id.nocturne.offlinefirst.feature.item.domain.model

import id.nocturne.offlinefirst.core.data.local.changelog.SyncStatus

data class Item(
    val id: String,
    val sku: String,
    val name: String,
    val qty: Int,
    val unit: String,
    val location: String,
    val note: String?,
    val status: ItemStatus,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
)
