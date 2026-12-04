package id.nocturne.offlinefirst.core.data.local.changelog

import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.core.device.DeviceInfo
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Satu-satunya jalan menulis ke change_log.
 * WAJIB dipanggil di dalam `db.withTransaction {}` bersama perubahan data bisnis (FLOW.md D3),
 * sehingga seq dan prev_hash selalu konsisten.
 */
@Singleton
class ChangeLogWriter @Inject constructor(
    private val dao: ChangeLogDao,
    private val deviceInfo: DeviceInfo,
    private val signer: EventSigner,
) {

    suspend fun append(
        entityType: EntityType,
        entityId: String,
        action: ChangeAction,
        beforeJson: String?,
        afterJson: String?,
        userId: String = AppConstant.CURRENT_USER_ID,
        approvedBy: String? = null,
        reason: String? = null,
    ): ChangeLogEntity {
        val last = dao.last()
        val payload = ChangeLogPayload(
            id = UUID.randomUUID().toString(),
            deviceId = deviceInfo.deviceId,
            seq = (last?.seq ?: 0L) + 1,
            entityType = entityType.name,
            entityId = entityId,
            action = action.name,
            beforeJson = beforeJson,
            afterJson = afterJson,
            userId = userId,
            approvedBy = approvedBy,
            reason = reason,
            deviceTime = deviceInfo.deviceTime(),
            elapsedRealtime = deviceInfo.elapsedRealtime(),
            bootCount = deviceInfo.bootCount(),
            appVersion = deviceInfo.appVersion,
            prevHash = last?.hash ?: AppConstant.GENESIS_HASH,
        )
        val hash = HashChain.hash(payload)
        val entry = ChangeLogEntity(
            id = payload.id,
            deviceId = payload.deviceId,
            seq = payload.seq,
            entityType = entityType,
            entityId = entityId,
            action = action,
            beforeJson = beforeJson,
            afterJson = afterJson,
            userId = userId,
            approvedBy = approvedBy,
            reason = reason,
            deviceTime = payload.deviceTime,
            elapsedRealtime = payload.elapsedRealtime,
            bootCount = payload.bootCount,
            appVersion = payload.appVersion,
            prevHash = payload.prevHash,
            hash = hash,
            signature = signer.sign(hash.toByteArray(Charsets.UTF_8)),
        )
        dao.insert(entry)
        return entry
    }
}
