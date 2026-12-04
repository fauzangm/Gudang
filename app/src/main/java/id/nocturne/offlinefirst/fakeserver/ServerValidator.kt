package id.nocturne.offlinefirst.fakeserver

import id.nocturne.offlinefirst.core.data.local.changelog.HashChain
import id.nocturne.offlinefirst.core.data.local.changelog.SignatureVerifier
import id.nocturne.offlinefirst.core.data.remote.dto.ChangeLogDto
import id.nocturne.offlinefirst.core.data.remote.dto.EventVerdict
import kotlin.math.abs

/** Posisi terakhir rantai event milik satu device menurut server. */
data class DeviceChainState(
    val publicKeyHex: String,
    val lastSeq: Long,
    val lastHash: String,
    val lastDeviceTime: Long?,
    val lastElapsed: Long?,
    val lastBootCount: Int?,
)

/**
 * Referensi aturan validasi untuk tim backend (FLOW.md §5.3). Tidak dipanggil oleh app;
 * dijaga lewat unit test supaya kontrak hash chain + signature tetap benar.
 */
object ServerValidator {
    const val TIME_TOLERANCE_MS = 5 * 60 * 1000L

    fun validate(state: DeviceChainState, event: ChangeLogDto): EventVerdict {
        if (event.seq != state.lastSeq + 1) return EventVerdict.SEQ_GAP
        if (event.prevHash != state.lastHash) return EventVerdict.HASH_BROKEN
        if (HashChain.hash(event.toPayload()) != event.hash) return EventVerdict.HASH_BROKEN
        val signatureValid = SignatureVerifier.verify(
            publicKeyHex = state.publicKeyHex,
            data = event.hash.toByteArray(Charsets.UTF_8),
            signatureHex = event.signature,
        )
        if (!signatureValid) return EventVerdict.BAD_SIGNATURE
        if (isTimeTampered(state, event)) return EventVerdict.TIME_TAMPER
        return EventVerdict.VALID
    }

    /** Di boot yang sama, jam dinding harus maju seiring elapsedRealtime. */
    private fun isTimeTampered(state: DeviceChainState, event: ChangeLogDto): Boolean {
        val lastTime = state.lastDeviceTime ?: return false
        val lastElapsed = state.lastElapsed ?: return false
        if (state.lastBootCount != event.bootCount) return false
        val elapsedDelta = event.elapsedRealtime - lastElapsed
        if (elapsedDelta < 0) return false
        val wallDelta = event.deviceTime - lastTime
        return abs(wallDelta - elapsedDelta) > TIME_TOLERANCE_MS
    }

    /** Setelah divalidasi, rantai selalu maju ke event ini (event tidak valid tetap disimpan). */
    fun advance(state: DeviceChainState, event: ChangeLogDto) = state.copy(
        lastSeq = event.seq,
        lastHash = event.hash,
        lastDeviceTime = event.deviceTime,
        lastElapsed = event.elapsedRealtime,
        lastBootCount = event.bootCount,
    )
}
