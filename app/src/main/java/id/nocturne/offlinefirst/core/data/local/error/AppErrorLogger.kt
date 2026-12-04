package id.nocturne.offlinefirst.core.data.local.error

import id.nocturne.offlinefirst.core.data.local.AppJson
import id.nocturne.offlinefirst.core.device.DeviceInfo
import kotlinx.serialization.encodeToString
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Error disimpan lokal lalu ikut disync, jadi tetap tercatat walau HP offline berhari-hari. */
@Singleton
class AppErrorLogger @Inject constructor(
    private val dao: AppErrorLogDao,
    private val deviceInfo: DeviceInfo,
) {

    suspend fun log(
        type: ErrorType,
        message: String,
        throwable: Throwable? = null,
        context: Map<String, String> = emptyMap(),
    ) {
        runCatching {
            dao.insert(
                AppErrorLogEntity(
                    id = UUID.randomUUID().toString(),
                    deviceId = deviceInfo.deviceId,
                    type = type.name,
                    message = message,
                    stacktrace = throwable?.stackTraceToString()?.take(MAX_STACKTRACE),
                    contextJson = context.takeIf { it.isNotEmpty() }?.let { AppJson.encodeToString(it) },
                    deviceTime = deviceInfo.deviceTime(),
                ),
            )
        }
    }

    private companion object {
        const val MAX_STACKTRACE = 4000
    }
}

enum class ErrorType { SYNC_FAILED, SYNC_REJECTED, APPROVAL_INVALID, UNEXPECTED }
