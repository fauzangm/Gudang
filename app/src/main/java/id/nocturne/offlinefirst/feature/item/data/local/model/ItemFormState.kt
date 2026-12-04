package id.nocturne.offlinefirst.feature.item.data.local.model

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.model.ItemInput

/** State form tambah/ubah item (pola state holder ewarga). */
@Stable
class ItemFormState {
    val sku = mutableStateOf("")
    val name = mutableStateOf("")
    val qty = mutableStateOf("")
    val unit = mutableStateOf("pcs")
    val location = mutableStateOf("")
    val note = mutableStateOf("")

    val isEdit = mutableStateOf(false)
    val loading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)
    val showErrors = mutableStateOf(false)

    val skuError = derivedStateOf { if (sku.value.isBlank()) "SKU wajib diisi" else null }
    val nameError = derivedStateOf { if (name.value.isBlank()) "Nama wajib diisi" else null }
    val qtyError = derivedStateOf {
        val value = qty.value.toIntOrNull()
        when {
            qty.value.isBlank() -> "Qty wajib diisi"
            value == null -> "Qty harus angka"
            value < 0 -> "Qty tidak boleh minus"
            else -> null
        }
    }
    val unitError = derivedStateOf { if (unit.value.isBlank()) "Satuan wajib diisi" else null }
    val locationError = derivedStateOf { if (location.value.isBlank()) "Lokasi wajib diisi" else null }

    val isValid = derivedStateOf {
        listOf(skuError, nameError, qtyError, unitError, locationError).all { it.value == null }
    }

    fun fill(item: Item) {
        sku.value = item.sku
        name.value = item.name
        qty.value = item.qty.toString()
        unit.value = item.unit
        location.value = item.location
        note.value = item.note.orEmpty()
        isEdit.value = true
    }

    fun toInput() = ItemInput(
        sku = sku.value,
        name = name.value,
        qty = qty.value.toInt(),
        unit = unit.value,
        location = location.value,
        note = note.value,
    )
}
