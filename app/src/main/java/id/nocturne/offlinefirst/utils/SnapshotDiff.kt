package id.nocturne.offlinefirst.utils

import id.nocturne.offlinefirst.core.data.local.AppJson
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

data class FieldChange(val label: String, val before: String?, val after: String?)

/** Membandingkan before_json dan after_json untuk ditampilkan di history ("qty 100 → 90"). */
object SnapshotDiff {

    private val labels = linkedMapOf(
        "sku" to "SKU",
        "name" to "Nama",
        "qty" to "Qty",
        "unit" to "Satuan",
        "location" to "Lokasi",
        "note" to "Catatan",
        "status" to "Status",
    )

    fun diff(beforeJson: String?, afterJson: String?): List<FieldChange> {
        val before = parse(beforeJson)
        val after = parse(afterJson)
        val keys = (labels.keys + before.keys + after.keys).distinct()
        return keys.mapNotNull { key ->
            val old = before[key]?.asText()
            val new = after[key]?.asText()
            if (old == new) return@mapNotNull null
            FieldChange(labels[key] ?: key, old, new)
        }
    }

    /** Judul singkat entitas dari snapshot terbaru: "SKU-001 · Kardus". */
    fun title(beforeJson: String?, afterJson: String?): String {
        val snapshot = parse(afterJson).ifEmpty { parse(beforeJson) }
        val sku = snapshot["sku"]?.asText().orEmpty()
        val name = snapshot["name"]?.asText().orEmpty()
        return listOf(sku, name).filter { it.isNotBlank() }.joinToString(" · ")
    }

    private fun JsonObject.ifEmpty(fallback: () -> JsonObject): JsonObject = if (isEmpty()) fallback() else this

    private fun parse(json: String?): JsonObject =
        json?.let { runCatching { AppJson.parseToJsonElement(it).jsonObject }.getOrNull() } ?: JsonObject(emptyMap())

    private fun kotlinx.serialization.json.JsonElement.asText(): String? = when (this) {
        is JsonNull -> null
        is JsonPrimitive -> content
        else -> toString()
    }
}
