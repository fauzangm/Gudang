package id.nocturne.offlinefirst.fakeserver

import id.nocturne.offlinefirst.TestChain
import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.core.data.remote.dto.ChangeLogDto
import id.nocturne.offlinefirst.core.data.remote.dto.EventVerdict
import org.junit.Assert.assertEquals
import org.junit.Test

class ServerValidatorTest {

    private val chain = TestChain()

    private fun freshState() = DeviceChainState(
        publicKeyHex = chain.publicKeyHex,
        lastSeq = 0,
        lastHash = AppConstant.GENESIS_HASH,
        lastDeviceTime = null,
        lastElapsed = null,
        lastBootCount = null,
    )

    /** Validasi berurutan seperti FakeSyncApi: state selalu maju ke event terakhir. */
    private fun validateAll(events: List<ChangeLogDto>): List<EventVerdict> {
        var state = freshState()
        return events.map { event ->
            ServerValidator.validate(state, event).also { state = ServerValidator.advance(state, event) }
        }
    }

    @Test
    fun `rantai event yang jujur semuanya VALID`() {
        val events = List(3) { chain.next() }
        assertEquals(List(3) { EventVerdict.VALID }, validateAll(events))
    }

    @Test
    fun `isi log diedit tanpa memperbarui hash terdeteksi HASH_BROKEN`() {
        val first = chain.next()
        val second = chain.next(afterJson = """{"sku":"SKU-1","qty":100}""")
        val tampered = second.copy(afterJson = """{"sku":"SKU-1","qty":90}""")
        assertEquals(listOf(EventVerdict.VALID, EventVerdict.HASH_BROKEN), validateAll(listOf(first, tampered)))
    }

    @Test
    fun `log yang dihapus terdeteksi SEQ_GAP`() {
        val first = chain.next()
        chain.next() // seq 2 dihapus dari device
        val third = chain.next()
        assertEquals(listOf(EventVerdict.VALID, EventVerdict.SEQ_GAP), validateAll(listOf(first, third)))
    }

    @Test
    fun `event ditandatangani key lain terdeteksi BAD_SIGNATURE`() {
        val forged = chain.next(signWith = TestChain.newKeyPair())
        assertEquals(listOf(EventVerdict.BAD_SIGNATURE), validateAll(listOf(forged)))
    }

    @Test
    fun `jam HP dimajukan di boot yang sama terdeteksi TIME_TAMPER`() {
        val first = chain.next(deviceTime = 1_000_000L, elapsed = 10_000L)
        val oneHour = 60 * 60 * 1000L
        val second = chain.next(deviceTime = 1_000_000L + oneHour, elapsed = 11_000L)
        assertEquals(listOf(EventVerdict.VALID, EventVerdict.TIME_TAMPER), validateAll(listOf(first, second)))
    }

    @Test
    fun `setelah reboot jam tidak dibandingkan`() {
        val first = chain.next(deviceTime = 1_000_000L, elapsed = 10_000L, bootCount = 1)
        val second = chain.next(deviceTime = 9_000_000L, elapsed = 500L, bootCount = 2)
        assertEquals(listOf(EventVerdict.VALID, EventVerdict.VALID), validateAll(listOf(first, second)))
    }
}
