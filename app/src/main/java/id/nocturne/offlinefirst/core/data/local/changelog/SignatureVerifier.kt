package id.nocturne.offlinefirst.core.data.local.changelog

import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

/** Verifikasi tanda tangan event, dipakai server (kode murni JVM). */
object SignatureVerifier {
    const val ALGORITHM = "SHA256withECDSA"

    fun verify(publicKeyHex: String, data: ByteArray, signatureHex: String): Boolean =
        runCatching {
            val publicKey = KeyFactory.getInstance("EC")
                .generatePublic(X509EncodedKeySpec(publicKeyHex.hexToBytes()))
            Signature.getInstance(ALGORITHM).run {
                initVerify(publicKey)
                update(data)
                verify(signatureHex.hexToBytes())
            }
        }.getOrDefault(false)
}
