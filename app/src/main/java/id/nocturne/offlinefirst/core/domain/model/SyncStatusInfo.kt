package id.nocturne.offlinefirst.core.domain.model

data class SyncStatusInfo(
    val serverOnline: Boolean = true,
    val pendingCount: Int = 0,
    val rejectedCount: Int = 0,
    val syncing: Boolean = false,
)
