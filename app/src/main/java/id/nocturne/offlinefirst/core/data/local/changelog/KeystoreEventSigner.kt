package id.nocturne.offlinefirst.core.data.local.changelog

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Private key EC P-256 disimpan di Android Keystore dan tidak bisa diekspor,
 * jadi event tidak bisa dipalsukan dari luar app (FLOW.md D9).
 */
@Singleton
class KeystoreEventSigner @Inject constructor() : EventSigner {

    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

    @Synchronized
    private fun ensureKey() {
        if (keyStore.containsAlias(ALIAS)) return
        val spec = KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY)
            .setAlgorithmParameterSpec(ECGenParameterSpec(CURVE))
            .setDigests(KeyProperties.DIGEST_SHA256)
            .build()
        KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, ANDROID_KEYSTORE).run {
            initialize(spec)
            generateKeyPair()
        }
    }

    override fun publicKeyHex(): String {
        ensureKey()
        return keyStore.getCertificate(ALIAS).publicKey.encoded.toHex()
    }

    override fun sign(data: ByteArray): String {
        ensureKey()
        val privateKey = keyStore.getKey(ALIAS, null) as PrivateKey
        return Signature.getInstance(SignatureVerifier.ALGORITHM).run {
            initSign(privateKey)
            update(data)
            sign().toHex()
        }
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "change_log_signing_key"
        const val CURVE = "secp256r1"
    }
}
