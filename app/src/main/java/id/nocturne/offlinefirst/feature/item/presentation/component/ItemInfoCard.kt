package id.nocturne.offlinefirst.feature.item.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus
import id.nocturne.offlinefirst.shared.component.widget.StatusChip
import id.nocturne.offlinefirst.shared.component.widget.TactileCard
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.shared.thema.MonoFamily
import id.nocturne.offlinefirst.shared.thema.OutlineWarm
import id.nocturne.offlinefirst.shared.thema.StatusArchived
import id.nocturne.offlinefirst.shared.thema.SyncSynced
import id.nocturne.offlinefirst.shared.thema.TextPrimary
import id.nocturne.offlinefirst.shared.thema.TextSecondary
import id.nocturne.offlinefirst.utils.Dimens
import id.nocturne.offlinefirst.utils.toDateTimeText

@Composable
fun ItemInfoCard(item: Item, modifier: Modifier = Modifier) {
    TactileCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.sku, fontFamily = MonoFamily, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Spacer(Modifier.weight(1f))
            if (item.status == ItemStatus.ACTIVE) StatusChip("Aktif", SyncSynced) else StatusChip("Arsip", StatusArchived)
        }
        Text(item.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Spacer(Modifier.height(Dimens.smallMargin))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(item.qty.toString(), fontSize = Dimens.codeText, fontWeight = FontWeight.Bold, color = BrandPrimaryDark)
            Spacer(Modifier.height(Dimens.xsMargin))
            Text(" ${item.unit}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        Spacer(Modifier.height(Dimens.mediumMargin))
        HorizontalDivider(color = OutlineWarm)
        Spacer(Modifier.height(Dimens.mediumMargin))
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.xsMargin)) {
            InfoRow("Lokasi", item.location)
            InfoRow("Catatan", item.note ?: "-")
            InfoRow("Dibuat", item.createdAt.toDateTimeText())
            InfoRow("Diperbarui", item.updatedAt.toDateTimeText())
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.weight(0.35f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(0.65f))
    }
}
