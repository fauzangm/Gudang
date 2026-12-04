package id.nocturne.offlinefirst.fakeserver

import android.util.Log
import id.nocturne.offlinefirst.core.data.local.AppJson
import id.nocturne.offlinefirst.core.data.remote.SyncApi
import id.nocturne.offlinefirst.core.data.remote.dto.ChangeLogDto
import id.nocturne.offlinefirst.core.data.remote.dto.ErrorLogDto
import id.nocturne.offlinefirst.core.data.remote.dto.EventResultDto
import id.nocturne.offlinefirst.core.data.remote.dto.EventVerdict
import id.nocturne.offlinefirst.core.data.remote.dto.PushEventsResponse
import id.nocturne.offlinefirst.core.device.NetworkMonitor
import kotlinx.coroutines.delay
import kotlinx.serialization.encodeToString
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fake request (FLOW.md D1): seolah-olah POST ke backend.
 * Gagal bila HP tidak punya internet; bila ada, menunggu sebentar lalu semua event dianggap diterima.
 * Payload dicetak ke Logcat (tag "FakeSyncApi") supaya isi kiriman bisa dilihat.
 * Ganti dengan implementasi Retrofit saat backend asli siap.
 */
@Singleton
class FakeSyncApi @Inject constructor(
    private val networkMonitor: NetworkMonitor,
) : SyncApi {

    override suspend fun registerDevice(deviceId: String, publicKeyHex: String) {
        post("/devices/register", """{"deviceId":"$deviceId","publicKey":"$publicKeyHex"}""")
    }

    override suspend fun pushEvents(deviceId: String, events: List<ChangeLogDto>): PushEventsResponse {
        post("/sync/events", AppJson.encodeToString(events))
        return PushEventsResponse(events.map { EventResultDto(it.id, EventVerdict.VALID) })
    }

    override suspend fun pushErrors(deviceId: String, errors: List<ErrorLogDto>) {
        post("/sync/errors", AppJson.encodeToString(errors))
    }

    private suspend fun post(path: String, body: String) {
        delay(LATENCY_MS)
        if (!networkMonitor.isOnline()) throw IOException("Tidak ada koneksi internet")
        Log.d(TAG, "POST $path (${body.length} byte) → 200 OK\n$body")
    }

    private companion object {
        const val TAG = "FakeSyncApi"
        const val LATENCY_MS = 800L
    }
}
