package id.nocturne.offlinefirst.feature.item.data.local.entity

import id.nocturne.offlinefirst.core.data.local.AppJson
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString

/** Isi before_json / after_json di change_log. */
@Serializable
data class ItemSnapshot(
    val sku: String,
    val name: String,
    val qty: Int,
    val unit: String,
    val location: String,
    val note: String?,
    val status: String,
)

fun ItemEntity.toSnapshotJson(): String = AppJson.encodeToString(
    ItemSnapshot(
        sku = sku,
        name = name,
        qty = qty,
        unit = unit,
        location = location,
        note = note,
        status = status.name,
    ),
)
