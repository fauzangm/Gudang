package id.nocturne.offlinefirst.core.data.local.error

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import id.nocturne.offlinefirst.core.data.local.changelog.SyncStatus

@Entity(tableName = "app_error_log")
data class AppErrorLogEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val type: String,
    val message: String,
    val stacktrace: String?,
    @ColumnInfo(name = "context_json") val contextJson: String?,
    @ColumnInfo(name = "device_time") val deviceTime: Long,
    @ColumnInfo(name = "sync_status") val syncStatus: SyncStatus = SyncStatus.PENDING,
)
