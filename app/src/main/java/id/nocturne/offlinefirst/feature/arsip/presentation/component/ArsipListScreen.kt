package id.nocturne.offlinefirst.feature.arsip.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.feature.item.presentation.component.ItemCard
import id.nocturne.offlinefirst.shared.component.widget.AppTopBar
import id.nocturne.offlinefirst.shared.component.widget.EmptyState
import id.nocturne.offlinefirst.shared.component.widget.SearchField
import id.nocturne.offlinefirst.shared.component.widget.SecondaryButton
import id.nocturne.offlinefirst.shared.thema.BackgroundWarm
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.shared.thema.SyncRejected
import id.nocturne.offlinefirst.utils.Dimens

@Composable
fun ArsipListScreen(
    items: List<Item>?,
    query: String,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onRestore: (Item) -> Unit,
    onPurge: (Item) -> Unit,
) {
    Scaffold(
        containerColor = BackgroundWarm,
        topBar = { AppTopBar(title = "Arsip", subtitle = "Pulihkan bebas · hapus permanen butuh SPV", onBack = onBack) },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().imePadding()) {
            SearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Cari di arsip",
                modifier = Modifier.padding(Dimens.defaultPadding),
            )
            when {
                items == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimary)
                }
                items.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Inventory,
                    title = "Arsip kosong",
                    subtitle = "Item yang diarsipkan akan muncul di sini.",
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(
                        start = Dimens.defaultPadding,
                        end = Dimens.defaultPadding,
                        bottom = Dimens.bigPadding,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.mediumMargin),
                ) {
                    items(items, key = { it.id }) { item ->
                        ItemCard(
                            item = item,
                            footer = {
                                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.smallMargin)) {
                                    SecondaryButton(
                                        text = "Pulihkan",
                                        icon = Icons.Filled.Restore,
                                        onClick = { onRestore(item) },
                                        modifier = Modifier.weight(1f),
                                    )
                                    SecondaryButton(
                                        text = "Hapus permanen",
                                        icon = Icons.Filled.DeleteForever,
                                        contentColor = SyncRejected,
                                        onClick = { onPurge(item) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
