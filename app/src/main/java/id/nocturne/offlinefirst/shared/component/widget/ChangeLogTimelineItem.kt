package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.data.local.changelog.SyncStatus
import id.nocturne.offlinefirst.shared.thema.MonoFamily
import id.nocturne.offlinefirst.shared.thema.OutlineWarm
import id.nocturne.offlinefirst.shared.thema.SurfaceWhite
import id.nocturne.offlinefirst.shared.thema.SyncRejected
import id.nocturne.offlinefirst.shared.thema.TextPrimary
import id.nocturne.offlinefirst.shared.thema.TextSecondary
import id.nocturne.offlinefirst.utils.Dimens
import id.nocturne.offlinefirst.utils.SnapshotDiff
import id.nocturne.offlinefirst.utils.shortHash
import id.nocturne.offlinefirst.utils.toDateTimeText

/** Satu node timeline history: warna per action + diff before → after + status sync. */
@Composable
fun ChangeLogTimelineItem(
    entry: ChangeLogEntity,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    showEntityTitle: Boolean = false,
) {
    val changes = remember(entry.id) { SnapshotDiff.diff(entry.beforeJson, entry.afterJson) }
    val title = remember(entry.id) { SnapshotDiff.title(entry.beforeJson, entry.afterJson) }
    val actionColor = entry.action.color()

    Row(modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(
            modifier = Modifier.width(Dimens.timelineGutter).fillMaxHeight(),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .padding(top = Dimens.timelineNode)
                        .width(Dimens.timelineLine)
                        .fillMaxHeight()
                        .background(OutlineWarm),
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = Dimens.xsPadding)
                    .size(Dimens.timelineNode)
                    .background(actionColor, CircleShape)
                    .border(Dimens.thickStroke, SurfaceWhite, CircleShape),
            )
        }
        Column(modifier = Modifier.weight(1f).padding(bottom = Dimens.defaultPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.smallMargin)) {
                StatusChip(entry.action.label(), actionColor)
                StatusChip(entry.syncStatus.label(), entry.syncStatus.color())
            }
            Spacer(Modifier.height(Dimens.xsMargin))
            if (showEntityTitle && title.isNotBlank()) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            }
            Text(
                text = "${entry.deviceTime.toDateTimeText()} · ${entry.userId}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            changes.forEach { change ->
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("${change.label}: ") }
                        withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough, color = TextSecondary)) {
                            append(change.before ?: "-")
                        }
                        append("  →  ")
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(change.after ?: "-") }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                )
            }
            entry.reason?.let {
                Text("Alasan: $it", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
            entry.approvedBy?.let {
                Text("Disetujui: $it", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Text(
                text = "seq #${entry.seq} · hash ${entry.hash.shortHash()} · prev ${entry.prevHash.shortHash()}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = MonoFamily,
                color = TextSecondary,
            )
            if (entry.syncStatus == SyncStatus.REJECTED || entry.lastError != null) {
                Text(
                    text = "Server: ${entry.lastError ?: "-"} (percobaan ${entry.attemptCount})",
                    style = MaterialTheme.typography.labelSmall,
                    color = SyncRejected,
                )
            }
        }
    }
}
