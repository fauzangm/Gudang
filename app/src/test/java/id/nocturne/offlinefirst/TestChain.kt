package id.nocturne.offlinefirst

import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogPayload
import id.nocturne.offlinefirst.core.data.local.changelog.HashChain
import id.nocturne.offlinefirst.core.data.local.changelog.SignatureVerifier
import id.nocturne.offlinefirst.core.data.local.changelog.toHex
import id.nocturne.offlinefirst.core.data.remote.dto.ChangeLogDto
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec

/** Pembuat rantai event untuk test: meniru ChangeLogWriter tapi dengan key EC di memori (tanpa Keystore). */
class TestChain(
    val deviceId: String = "device-test",
    val keyPair: KeyPair = newKeyPair(),
) {
    val publicKeyHex: String get() = keyPair.public.encoded.toHex()

    private var lastSeq = 0L
    private var lastHash = AppConstant.GENESIS_HASH

    fun next(
        afterJson: String? = """{"sku":"SKU-1","qty":10}""",
        deviceTime: Long = 1_000_000L + lastSeq * 1_000L,
        elapsed: Long = 50_000L + lastSeq * 1_000L,
        bootCount: Int = 1,
        signWith: KeyPair = keyPair,
    ): ChangeLogDto {
        val payload = ChangeLogPayload(
            id = "event-${lastSeq + 1}",
            deviceId = deviceId,
            seq = lastSeq + 1,
            entityType = "ITEM",
            entityId = "item-1",
            action = if (lastSeq == 0L) "CREATE" else "UPDATE",
            beforeJson = null,
            afterJson = afterJson,
            userId = "operator-01",
            approvedBy = null,
            reason = null,
            deviceTime = deviceTime,
            elapsedRealtime = elapsed,
            bootCount = bootCount,
            appVersion = "1.0",
            prevHash = lastHash,
        )
        val hash = HashChain.hash(payload)
        val signature = Signature.getInstance(SignatureVerifier.ALGORITHM).run {
            initSign(signWith.private)
            update(hash.toByteArray(Charsets.UTF_8))
            sign().toHex()
        }
        lastSeq = payload.seq
        lastHash = hash
        return ChangeLogDto(
            id = payload.id,
            deviceId = payload.deviceId,
            seq = payload.seq,
            entityType = payload.entityType,
            entityId = payload.entityId,
            action = payload.action,
            beforeJson = payload.beforeJson,
            afterJson = payload.afterJson,
            userId = payload.userId,
            approvedBy = payload.approvedBy,
            reason = payload.reason,
            deviceTime = payload.deviceTime,
            elapsedRealtime = payload.elapsedRealtime,
            bootCount = payload.bootCount,
            appVersion = payload.appVersion,
            prevHash = payload.prevHash,
            hash = hash,
            signature = signature,
        )
    }

    companion object {
        fun newKeyPair(): KeyPair = KeyPairGenerator.getInstance("EC").run {
            initialize(ECGenParameterSpec("secp256r1"))
            generateKeyPair()
        }
    }
}
