package id.nocturne.offlinefirst.core.data.local.changelog

import java.security.MessageDigest

/** hash = SHA-256(canonical payload, termasuk prev_hash). Kode murni agar bisa di-unit test. */
object HashChain {

    fun hash(payload: ChangeLogPayload): String = sha256Hex(payload.canonical())

    fun sha256Hex(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .toHex()
}

fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

fun String.hexToBytes(): ByteArray {
    require(length % 2 == 0) { "Hex tidak valid" }
    return ByteArray(length / 2) { i -> substring(i * 2, i * 2 + 2).toInt(16).toByte() }
}
