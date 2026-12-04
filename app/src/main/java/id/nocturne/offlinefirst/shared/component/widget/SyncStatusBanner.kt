package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import id.nocturne.offlinefirst.core.domain.model.SyncStatusInfo
import id.nocturne.offlinefirst.shared.thema.BrandGoldSoft
import id.nocturne.offlinefirst.shared.thema.StatusOffline
import id.nocturne.offlinefirst.shared.thema.SyncPending
import id.nocturne.offlinefirst.shared.thema.SyncRejected
import id.nocturne.offlinefirst.shared.thema.SyncSynced
import id.nocturne.offlinefirst.shared.thema.TextPrimary
import id.nocturne.offlinefirst.utils.Dimens

/** Banner status global: selalu terlihat agar operator tahu data aman / menunggu sync. */
@Composable
fun SyncStatusBanner(
    info: SyncStatusInfo,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val (icon, color, text) = when {
        info.rejectedCount > 0 -> Triple(
            Icons.Filled.Report, SyncRejected,
            "${info.rejectedCount} event ditandai tidak valid oleh server",
        )
        !info.serverOnline -> Triple(
            Icons.Filled.CloudOff, StatusOffline,
            "Offline · ${info.pendingCount} perubahan aman tersimpan lokal",
        )
        info.syncing -> Triple(Icons.Filled.CloudSync, SyncPending, "Menyinkronkan ${info.pendingCount} perubahan…")
        info.pendingCount > 0 -> Triple(Icons.Filled.CloudSync, SyncPending, "Online · ${info.pendingCount} menunggu sync")
        else -> Triple(Icons.Filled.CloudDone, SyncSynced, "Online · semua data tersinkron")
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BrandGoldSoft)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = Dimens.defaultPadding, vertical = Dimens.smallPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(Dimens.iconSmall))
        Spacer(Modifier.width(Dimens.smallMargin))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}
