package id.nocturne.offlinefirst.feature.item.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import id.nocturne.offlinefirst.core.data.local.changelog.SyncStatus

data class ItemWithSyncRow(
    @Embedded val item: ItemEntity,
    @ColumnInfo(name = "sync_state") val syncState: SyncStatus,
)
