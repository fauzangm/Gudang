package id.nocturne.offlinefirst.core.data.local.changelog

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** History + outbox sekaligus (FLOW.md D2). Append-only: isi tidak boleh diubah. */
@Entity(
    tableName = "change_log",
    indices = [
        Index(value = ["seq"], unique = true),
        Index(value = ["entity_id"]),
        Index(value = ["sync_status"]),
    ],
)
data class ChangeLogEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val seq: Long,
    @ColumnInfo(name = "entity_type") val entityType: EntityType,
    @ColumnInfo(name = "entity_id") val entityId: String,
    val action: ChangeAction,
    @ColumnInfo(name = "before_json") val beforeJson: String?,
    @ColumnInfo(name = "after_json") val afterJson: String?,
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "approved_by") val approvedBy: String?,
    val reason: String?,
    @ColumnInfo(name = "device_time") val deviceTime: Long,
    @ColumnInfo(name = "elapsed_realtime") val elapsedRealtime: Long,
    @ColumnInfo(name = "boot_count") val bootCount: Int,
    @ColumnInfo(name = "app_version") val appVersion: String,
    @ColumnInfo(name = "prev_hash") val prevHash: String,
    val hash: String,
    val signature: String,
    @ColumnInfo(name = "sync_status") val syncStatus: SyncStatus = SyncStatus.PENDING,
    @ColumnInfo(name = "attempt_count") val attemptCount: Int = 0,
    @ColumnInfo(name = "last_error") val lastError: String? = null,
    @ColumnInfo(name = "synced_at") val syncedAt: Long? = null,
)

fun ChangeLogEntity.toPayload() = ChangeLogPayload(
    id = id,
    deviceId = deviceId,
    seq = seq,
    entityType = entityType.name,
    entityId = entityId,
    action = action.name,
    beforeJson = beforeJson,
    afterJson = afterJson,
    userId = userId,
    approvedBy = approvedBy,
    reason = reason,
    deviceTime = deviceTime,
    elapsedRealtime = elapsedRealtime,
    bootCount = bootCount,
    appVersion = appVersion,
    prevHash = prevHash,
)
