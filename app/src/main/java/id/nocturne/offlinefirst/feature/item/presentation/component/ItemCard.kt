package id.nocturne.offlinefirst.feature.item.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.shared.component.widget.StatusChip
import id.nocturne.offlinefirst.shared.component.widget.StatusDot
import id.nocturne.offlinefirst.shared.component.widget.TactileCard
import id.nocturne.offlinefirst.shared.component.widget.color
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.shared.thema.StatusArchived
import id.nocturne.offlinefirst.shared.thema.MonoFamily
import id.nocturne.offlinefirst.shared.thema.TextPrimary
import id.nocturne.offlinefirst.shared.thema.TextSecondary
import id.nocturne.offlinefirst.utils.Dimens

/** Kartu item: SKU (mono) · Nama · chip lokasi · qty besar · titik status sync (FLOW.md §11). */
@Composable
fun ItemCard(
    item: Item,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    TactileCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.sku, style = MaterialTheme.typography.labelMedium, fontFamily = MonoFamily, color = TextSecondary)
                    Spacer(Modifier.width(Dimens.smallMargin))
                    StatusDot(item.syncStatus.color())
                    if (item.status == ItemStatus.ARCHIVED) {
                        Spacer(Modifier.width(Dimens.smallMargin))
                        StatusChip("Arsip", StatusArchived)
                    }
                }
                Spacer(Modifier.height(Dimens.xxsMargin))
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(Dimens.smallMargin))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Place, contentDescription = null, tint = BrandPrimaryDark, modifier = Modifier.size(Dimens.iconSmall))
                    Spacer(Modifier.width(Dimens.xsMargin))
                    StatusChip(item.location, BrandPrimaryDark)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
                Text(
                    item.qty.toString(),
                    fontSize = Dimens.qtyText,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimaryDark,
                )
                Text(item.unit, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            }
        }
        if (footer != null) {
            Spacer(Modifier.height(Dimens.mediumMargin))
            footer()
        }
    }
}
