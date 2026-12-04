package id.nocturne.offlinefirst.core.data.remote.dto

import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogPayload
import id.nocturne.offlinefirst.core.data.local.error.AppErrorLogEntity
import kotlinx.serialization.Serializable

@Serializable
data class ChangeLogDto(
    val id: String,
    val deviceId: String,
    val seq: Long,
    val entityType: String,
    val entityId: String,
    val action: String,
    val beforeJson: String?,
    val afterJson: String?,
    val userId: String,
    val approvedBy: String?,
    val reason: String?,
    val deviceTime: Long,
    val elapsedRealtime: Long,
    val bootCount: Int,
    val appVersion: String,
    val prevHash: String,
    val hash: String,
    val signature: String,
) {
    fun toPayload() = ChangeLogPayload(
        id = id,
        deviceId = deviceId,
        seq = seq,
        entityType = entityType,
        entityId = entityId,
        action = action,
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
}

fun ChangeLogEntity.toDto() = ChangeLogDto(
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
    hash = hash,
    signature = signature,
)

@Serializable
data class ErrorLogDto(
    val id: String,
    val deviceId: String,
    val type: String,
    val message: String,
    val stacktrace: String?,
    val contextJson: String?,
    val deviceTime: Long,
)

fun AppErrorLogEntity.toDto() = ErrorLogDto(
    id = id,
    deviceId = deviceId,
    type = type,
    message = message,
    stacktrace = stacktrace,
    contextJson = contextJson,
    deviceTime = deviceTime,
)

@Serializable
data class PushEventsResponse(val results: List<EventResultDto>)

@Serializable
data class EventResultDto(val id: String, val verdict: EventVerdict)

/** VALID & DUPLICATE = diterima. Sisanya tetap disimpan server sebagai bukti (FLOW.md D13). */
@Serializable
enum class EventVerdict {
    VALID, DUPLICATE, SEQ_GAP, HASH_BROKEN, BAD_SIGNATURE, TIME_TAMPER;

    val isAccepted: Boolean get() = this == VALID || this == DUPLICATE
}
