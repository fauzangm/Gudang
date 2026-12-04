package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeAction
import id.nocturne.offlinefirst.core.data.local.changelog.SyncStatus
import id.nocturne.offlinefirst.shared.thema.ActionArchive
import id.nocturne.offlinefirst.shared.thema.ActionCreate
import id.nocturne.offlinefirst.shared.thema.ActionPurge
import id.nocturne.offlinefirst.shared.thema.ActionRestore
import id.nocturne.offlinefirst.shared.thema.ActionUpdate
import id.nocturne.offlinefirst.shared.thema.SyncPending
import id.nocturne.offlinefirst.shared.thema.SyncRejected
import id.nocturne.offlinefirst.shared.thema.SyncSynced
import id.nocturne.offlinefirst.utils.Dimens

@Composable
fun StatusChip(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(Dimens.pillRadius))
            .padding(horizontal = Dimens.smallPadding, vertical = Dimens.xsPadding),
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(Dimens.dotSize).background(color, CircleShape))
}

fun SyncStatus.color(): Color = when (this) {
    SyncStatus.PENDING, SyncStatus.IN_FLIGHT -> SyncPending
    SyncStatus.SYNCED -> SyncSynced
    SyncStatus.REJECTED -> SyncRejected
}

fun SyncStatus.label(): String = when (this) {
    SyncStatus.PENDING -> "Menunggu"
    SyncStatus.IN_FLIGHT -> "Mengirim"
    SyncStatus.SYNCED -> "Tersinkron"
    SyncStatus.REJECTED -> "Ditolak"
}

fun ChangeAction.color(): Color = when (this) {
    ChangeAction.CREATE -> ActionCreate
    ChangeAction.UPDATE -> ActionUpdate
    ChangeAction.ARCHIVE -> ActionArchive
    ChangeAction.RESTORE -> ActionRestore
    ChangeAction.PURGE -> ActionPurge
}

fun ChangeAction.label(): String = when (this) {
    ChangeAction.CREATE -> "Dibuat"
    ChangeAction.UPDATE -> "Diubah"
    ChangeAction.ARCHIVE -> "Diarsipkan"
    ChangeAction.RESTORE -> "Dipulihkan"
    ChangeAction.PURGE -> "Dihapus permanen"
}
