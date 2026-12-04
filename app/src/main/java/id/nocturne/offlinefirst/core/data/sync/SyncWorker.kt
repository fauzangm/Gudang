package id.nocturne.offlinefirst.core.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogDao
import id.nocturne.offlinefirst.core.data.local.changelog.EventSigner
import id.nocturne.offlinefirst.core.data.local.error.AppErrorLogDao
import id.nocturne.offlinefirst.core.data.local.error.AppErrorLogger
import id.nocturne.offlinefirst.core.data.local.error.ErrorType
import id.nocturne.offlinefirst.core.data.remote.SyncApi
import id.nocturne.offlinefirst.core.data.remote.dto.toDto
import id.nocturne.offlinefirst.core.device.DeviceInfo

/**
 * Mengirim outbox (change_log PENDING) lalu app_error_log ke server (FLOW.md §5.2).
 * Baris hanya ditandai SYNCED setelah server membalas.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val changeLogDao: ChangeLogDao,
    private val errorLogDao: AppErrorLogDao,
    private val syncApi: SyncApi,
    private val signer: EventSigner,
    private val deviceInfo: DeviceInfo,
    private val errorLogger: AppErrorLogger,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Work bersifat unique, jadi IN_FLIGHT di sini pasti sisa worker sebelumnya yang terhenti.
        changeLogDao.resetInFlight()
        val deviceId = deviceInfo.deviceId

        return try {
            syncApi.registerDevice(deviceId, signer.publicKeyHex())
            pushEvents(deviceId)
            pushErrors(deviceId)
            Result.success()
        } catch (e: Exception) {
            errorLogger.log(
                type = ErrorType.SYNC_FAILED,
                message = e.message ?: "Sync gagal",
                throwable = e,
                context = mapOf("attempt" to runAttemptCount.toString()),
            )
            Result.retry()
        }
    }

    private suspend fun pushEvents(deviceId: String) {
        while (true) {
            val batch = changeLogDao.pendingBatch(AppConstant.SYNC_BATCH_SIZE)
            if (batch.isEmpty()) return
            val ids = batch.map { it.id }
            changeLogDao.markInFlight(ids)

            val response = try {
                syncApi.pushEvents(deviceId, batch.map { it.toDto() })
            } catch (e: Exception) {
                changeLogDao.markFailed(ids, e.message ?: "Sync gagal")
                throw e
            }

            val now = System.currentTimeMillis()
            val resultById = response.results.associateBy { it.id }
            val accepted = resultById.values.filter { it.verdict.isAccepted }.map { it.id }
            if (accepted.isNotEmpty()) changeLogDao.markSynced(accepted, now)

            resultById.values.filterNot { it.verdict.isAccepted }.forEach { result ->
                changeLogDao.markRejected(result.id, result.verdict.name, now)
                val event = batch.first { it.id == result.id }
                errorLogger.log(
                    type = ErrorType.SYNC_REJECTED,
                    message = "Server menandai event seq ${event.seq} sebagai ${result.verdict.name}",
                    context = mapOf("event_id" to event.id, "seq" to event.seq.toString()),
                )
            }

            val missing = ids.filterNot { it in resultById }
            if (missing.isNotEmpty()) changeLogDao.markFailed(missing, "Tidak ada respons dari server")
        }
    }

    private suspend fun pushErrors(deviceId: String) {
        while (true) {
            val batch = errorLogDao.pendingBatch(AppConstant.SYNC_BATCH_SIZE)
            if (batch.isEmpty()) return
            syncApi.pushErrors(deviceId, batch.map { it.toDto() })
            errorLogDao.markSynced(batch.map { it.id })
        }
    }
}
