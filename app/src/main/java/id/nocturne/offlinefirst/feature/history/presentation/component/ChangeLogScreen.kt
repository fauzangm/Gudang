package id.nocturne.offlinefirst.feature.history.presentation.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import id.nocturne.offlinefirst.core.data.local.changelog.ChangeLogEntity
import id.nocturne.offlinefirst.core.domain.model.SyncStatusInfo
import id.nocturne.offlinefirst.feature.history.presentation.LogFilter
import id.nocturne.offlinefirst.shared.component.widget.AppTopBar
import id.nocturne.offlinefirst.shared.component.widget.ChangeLogTimelineItem
import id.nocturne.offlinefirst.shared.component.widget.EmptyState
import id.nocturne.offlinefirst.shared.component.widget.SyncStatusBanner
import id.nocturne.offlinefirst.shared.thema.BackgroundWarm
import id.nocturne.offlinefirst.shared.thema.BrandGoldSoft
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.shared.thema.BrandPrimaryDark
import id.nocturne.offlinefirst.utils.Dimens

@Composable
fun ChangeLogScreen(
    logs: List<ChangeLogEntity>,
    filter: LogFilter,
    syncStatus: SyncStatusInfo,
    onFilterChange: (LogFilter) -> Unit,
    onSyncNow: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = BackgroundWarm,
        topBar = {
            Column {
                AppTopBar(
                    title = "Riwayat Perubahan",
                    subtitle = "Outbox + audit log (append-only)",
                    onBack = onBack,
                    actions = {
                        IconButton(onClick = onSyncNow) {
                            Icon(Icons.Filled.Sync, contentDescription = "Sync sekarang", tint = BrandPrimary)
                        }
                    },
                )
                SyncStatusBanner(info = syncStatus)
            }
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.defaultPadding, vertical = Dimens.smallPadding),
                horizontalArrangement = Arrangement.spacedBy(Dimens.smallMargin),
            ) {
                LogFilter.entries.forEach { option ->
                    FilterChip(
                        selected = filter == option,
                        onClick = { onFilterChange(option) },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandGoldSoft,
                            selectedLabelColor = BrandPrimaryDark,
                        ),
                    )
                }
            }
            if (logs.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.History,
                    title = "Belum ada catatan",
                    subtitle = "Setiap tambah, ubah, arsip, pulihkan, dan hapus permanen tercatat di sini.",
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(Dimens.defaultPadding)) {
                    itemsIndexed(logs, key = { _, entry -> entry.id }) { index, entry ->
                        ChangeLogTimelineItem(entry = entry, isLast = index == logs.lastIndex, showEntityTitle = true)
                    }
                }
            }
        }
    }
}
