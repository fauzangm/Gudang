package id.nocturne.offlinefirst.core.data.local.changelog

/** Penanda tangan event. Implementasi produksi: [KeystoreEventSigner]. */
interface EventSigner {
    /** Public key (X.509, hex) untuk didaftarkan ke server. */
    fun publicKeyHex(): String

    /** Tanda tangan ECDSA-SHA256 atas [data], hasil dalam hex. */
    fun sign(data: ByteArray): String
}
