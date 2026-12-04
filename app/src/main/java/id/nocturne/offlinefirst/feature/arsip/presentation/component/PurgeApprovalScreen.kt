package id.nocturne.offlinefirst.feature.arsip.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.feature.arsip.data.local.model.PurgeFormState
import id.nocturne.offlinefirst.feature.item.presentation.component.ItemCard
import id.nocturne.offlinefirst.shared.component.widget.AppTextField
import id.nocturne.offlinefirst.shared.component.widget.AppTopBar
import id.nocturne.offlinefirst.shared.component.widget.CodeInput
import id.nocturne.offlinefirst.shared.component.widget.TactileButton
import id.nocturne.offlinefirst.shared.component.widget.TactileCard
import id.nocturne.offlinefirst.shared.component.widget.TactileVariant
import id.nocturne.offlinefirst.shared.thema.BackgroundWarm
import id.nocturne.offlinefirst.shared.thema.BrandGoldSoft
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.shared.thema.SyncRejected
import id.nocturne.offlinefirst.shared.thema.TextPrimary
import id.nocturne.offlinefirst.shared.thema.TextSecondary
import id.nocturne.offlinefirst.utils.Dimens

@Composable
fun PurgeApprovalScreen(
    state: PurgeFormState,
    onBack: () -> Unit,
    onPurge: () -> Unit,
) {
    Scaffold(
        containerColor = BackgroundWarm,
        topBar = { AppTopBar(title = "Hapus Permanen", subtitle = "Butuh PIN SPV", onBack = onBack) },
    ) { padding ->
        // imePadding + verticalScroll: field yang sedang diketik ikut naik di atas keyboard.
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.defaultPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.defaultMargin),
        ) {
            state.item.value?.let { ItemCard(item = it) }

            TactileCard(background = BrandGoldSoft) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = SyncRejected, modifier = Modifier.size(Dimens.iconDefault))
                    Spacer(Modifier.width(Dimens.smallMargin))
                    Text(
                        "Data item akan dihapus dari gudang. Riwayat perubahan tetap tersimpan dan tercatat siapa yang menyetujui.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                    )
                }
            }

            StepTitle("1. Alasan hapus permanen")
            AppTextField(
                value = state.reason.value,
                onValueChange = { state.reason.value = it },
                label = "Alasan",
                singleLine = false,
                minLines = 2,
            )

            StepTitle("2. PIN SPV")
            Text(
                "Minta SPV memasukkan PIN ${AppConstant.SPV_PIN_LENGTH} digit.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            CodeInput(
                value = state.pin.value,
                onValueChange = { state.pin.value = it.filter(Char::isDigit) },
                length = AppConstant.SPV_PIN_LENGTH,
                modifier = Modifier.fillMaxWidth(),
            )

            state.errorMessage.value?.let {
                Text(it, color = SyncRejected, style = MaterialTheme.typography.titleSmall)
            }

            TactileButton(
                text = "Hapus Permanen",
                icon = Icons.Filled.DeleteForever,
                variant = TactileVariant.Danger,
                onClick = onPurge,
                enabled = state.canPurge.value,
                loading = state.loading.value,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StepTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = BrandPrimaryDark)
}
