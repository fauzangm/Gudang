package id.nocturne.offlinefirst.feature.item.presentation.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import id.nocturne.offlinefirst.feature.item.data.local.model.ItemFormState
import id.nocturne.offlinefirst.shared.component.widget.AppTextField
import id.nocturne.offlinefirst.shared.component.widget.AppTopBar
import id.nocturne.offlinefirst.shared.component.widget.TactileButton
import id.nocturne.offlinefirst.shared.component.widget.TactileCard
import id.nocturne.offlinefirst.shared.thema.BackgroundWarm
import id.nocturne.offlinefirst.shared.thema.BrandGoldSoft
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.shared.thema.SyncRejected
import id.nocturne.offlinefirst.shared.thema.TextSecondary
import id.nocturne.offlinefirst.utils.Dimens

private val unitOptions = listOf("pcs", "box", "kg", "roll", "pack")

@Composable
fun ItemFormScreen(
    state: ItemFormState,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val showErrors = state.showErrors.value
    Scaffold(
        containerColor = BackgroundWarm,
        topBar = {
            AppTopBar(title = if (state.isEdit.value) "Ubah Item" else "Tambah Item", onBack = onBack)
        },
        bottomBar = {
            TactileButton(
                text = "Simpan",
                icon = Icons.Filled.Save,
                onClick = onSave,
                loading = state.loading.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(Dimens.defaultPadding),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.defaultPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.defaultMargin),
        ) {
            TactileCard {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.smallMargin)) {
                    AppTextField(
                        value = state.sku.value,
                        onValueChange = { state.sku.value = it.uppercase() },
                        label = "SKU",
                        capitalization = KeyboardCapitalization.Characters,
                        errorText = state.skuError.value.takeIf { showErrors },
                    )
                    AppTextField(
                        value = state.name.value,
                        onValueChange = { state.name.value = it },
                        label = "Nama barang",
                        errorText = state.nameError.value.takeIf { showErrors },
                    )
                    AppTextField(
                        value = state.qty.value,
                        onValueChange = { state.qty.value = it.filter(Char::isDigit) },
                        label = "Qty",
                        keyboardType = KeyboardType.Number,
                        errorText = state.qtyError.value.takeIf { showErrors },
                    )
                    AppTextField(
                        value = state.unit.value,
                        onValueChange = { state.unit.value = it },
                        label = "Satuan",
                        errorText = state.unitError.value.takeIf { showErrors },
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.smallMargin),
                    ) {
                        unitOptions.forEach { option ->
                            FilterChip(
                                selected = state.unit.value == option,
                                onClick = { state.unit.value = option },
                                label = { Text(option) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandGoldSoft,
                                    selectedLabelColor = BrandPrimaryDark,
                                ),
                            )
                        }
                    }
                    AppTextField(
                        value = state.location.value,
                        onValueChange = { state.location.value = it.uppercase() },
                        label = "Lokasi rak (mis. A-03)",
                        capitalization = KeyboardCapitalization.Characters,
                        errorText = state.locationError.value.takeIf { showErrors },
                    )
                    AppTextField(
                        value = state.note.value,
                        onValueChange = { state.note.value = it },
                        label = "Catatan (opsional)",
                        singleLine = false,
                        minLines = 2,
                    )
                }
            }
            state.errorMessage.value?.let {
                Text(it, color = SyncRejected, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "Setiap simpan tercatat di riwayat dan dikirim ke server saat online.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}
