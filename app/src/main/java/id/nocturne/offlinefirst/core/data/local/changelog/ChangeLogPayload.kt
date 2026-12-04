package id.nocturne.offlinefirst.core.data.local.changelog

/**
 * Isi event yang ikut di-hash. Dipakai bersama oleh app (saat menulis) dan server (saat memverifikasi),
 * jadi urutan dan format field di [canonical] tidak boleh diubah.
 */
data class ChangeLogPayload(
    val id: String,
    val deviceId: String,
    val seq: Long,
    val entityType: String,
    val entityId: String,
    val action: String,
    val beforeJson: String?,
    val afterJson: String?,
    val userId: String,
    val approvedBy: String?,
    val reason: String?,
    val deviceTime: Long,
    val elapsedRealtime: Long,
    val bootCount: Int,
    val appVersion: String,
    val prevHash: String,
) {
    fun canonical(): String = listOf(
        id, deviceId, seq, entityType, entityId, action,
        beforeJson ?: NULL_MARK, afterJson ?: NULL_MARK,
        userId, approvedBy ?: NULL_MARK, reason ?: NULL_MARK,
        deviceTime, elapsedRealtime, bootCount, appVersion, prevHash,
    ).joinToString(SEPARATOR)

    private companion object {
        const val SEPARATOR = "\u001F"
        const val NULL_MARK = "∅"
    }
}
