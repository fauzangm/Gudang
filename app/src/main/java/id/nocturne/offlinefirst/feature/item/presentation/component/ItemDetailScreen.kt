package id.nocturne.offlinefirst.feature.item.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.feature.item.domain.model.ItemStatus
import id.nocturne.offlinefirst.feature.item.presentation.DetailState
import id.nocturne.offlinefirst.shared.component.widget.AppTopBar
import id.nocturne.offlinefirst.shared.component.widget.ChangeLogTimelineItem
import id.nocturne.offlinefirst.shared.component.widget.ConfirmDialog
import id.nocturne.offlinefirst.shared.component.widget.EmptyState
import id.nocturne.offlinefirst.shared.component.widget.SecondaryButton
import id.nocturne.offlinefirst.shared.thema.BackgroundWarm
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.shared.thema.StatusOffline
import id.nocturne.offlinefirst.shared.thema.TextPrimary
import id.nocturne.offlinefirst.utils.Dimens

@Composable
fun ItemDetailScreen(
    state: DetailState?,
    history: List<ChangeLogEntity>,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
) {
    var confirmArchive by remember { mutableStateOf(false) }
    if (confirmArchive) {
        ConfirmDialog(
            title = "Arsipkan item?",
            message = "Item dipindahkan ke halaman Arsip dan bisa dipulihkan kapan saja. Perubahan ini tercatat di riwayat.",
            confirmText = "Arsipkan",
            onConfirm = {
                confirmArchive = false
                onArchive()
            },
            onDismiss = { confirmArchive = false },
        )
    }

    Scaffold(
        containerColor = BackgroundWarm,
        topBar = { AppTopBar(title = "Detail Item", onBack = onBack) },
    ) { padding ->
        when (state) {
            null -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandPrimary)
            }
            DetailState.Gone -> Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Filled.DeleteForever,
                    title = "Item sudah dihapus permanen",
                    subtitle = "Riwayatnya tetap tersimpan di menu Riwayat Perubahan.",
                )
            }
            is DetailState.Found -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(Dimens.defaultPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.mediumMargin),
            ) {
                item { ItemInfoCard(state.item) }
                if (state.item.status == ItemStatus.ACTIVE) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.mediumMargin)) {
                            SecondaryButton(
                                text = "Ubah",
                                icon = Icons.Filled.Edit,
                                onClick = onEdit,
                                modifier = Modifier.weight(1f),
                            )
                            SecondaryButton(
                                text = "Arsipkan",
                                icon = Icons.Filled.Archive,
                                onClick = { confirmArchive = true },
                                contentColor = StatusOffline,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                item {
                    Text(
                        "Riwayat Perubahan (${history.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = Dimens.smallPadding),
                    )
                }
                itemsIndexed(history, key = { _, entry -> entry.id }) { index, entry ->
                    ChangeLogTimelineItem(entry = entry, isLast = index == history.lastIndex)
                }
            }
        }
    }
}
