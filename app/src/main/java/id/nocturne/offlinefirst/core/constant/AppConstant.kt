package id.nocturne.offlinefirst.core.constant

/** Simulasi tanpa login (FLOW.md D14). */
object AppConstant {
    const val CURRENT_USER_ID = "operator-01"
    const val SPV_USER_ID = "spv-01"

    /** PIN SPV statis untuk APK demo (FLOW.md D7). Produksi: PIN per SPV diverifikasi server. */
    const val SPV_PIN = "123456"
    const val SPV_PIN_LENGTH = 6

    const val SYNC_BATCH_SIZE = 100
    const val SYNC_WORK_NAME = "sync-outbox"
    const val SYNC_PERIODIC_WORK_NAME = "sync-outbox-periodic"

    const val APP_DB_NAME = "app.db"

    const val GENESIS_HASH = "0000000000000000000000000000000000000000000000000000000000000000"
}

object ExtraKey {
    const val ITEM_ID = "extra_item_id"
}
