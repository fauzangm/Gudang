package id.nocturne.offlinefirst.core.data.remote

import id.nocturne.offlinefirst.core.data.remote.dto.ChangeLogDto
import id.nocturne.offlinefirst.core.data.remote.dto.ErrorLogDto
import id.nocturne.offlinefirst.core.data.remote.dto.PushEventsResponse

/**
 * Kontrak "server". Implementasi sekarang FakeSyncApi (FLOW.md D1), nanti Retrofit.
 * Semua fungsi melempar exception bila server tidak terjangkau / gagal.
 */
interface SyncApi {
    suspend fun registerDevice(deviceId: String, publicKeyHex: String)

    suspend fun pushEvents(deviceId: String, events: List<ChangeLogDto>): PushEventsResponse

    suspend fun pushErrors(deviceId: String, errors: List<ErrorLogDto>)
}
