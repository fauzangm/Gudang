package id.nocturne.offlinefirst.feature.item.domain.model

/** Data dari form tambah/ubah item. */
data class ItemInput(
    val sku: String,
    val name: String,
    val qty: Int,
    val unit: String,
    val location: String,
    val note: String?,
)
