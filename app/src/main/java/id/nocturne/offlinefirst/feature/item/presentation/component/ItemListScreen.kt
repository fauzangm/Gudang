package id.nocturne.offlinefirst.feature.item.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Arrangement
import id.nocturne.offlinefirst.core.constant.AppConstant
import id.nocturne.offlinefirst.core.domain.model.SyncStatusInfo
import id.nocturne.offlinefirst.feature.item.domain.model.Item
import id.nocturne.offlinefirst.shared.component.widget.AppTopBar
import id.nocturne.offlinefirst.shared.component.widget.EmptyState
import id.nocturne.offlinefirst.shared.component.widget.SearchField
import id.nocturne.offlinefirst.shared.component.widget.SyncStatusBanner
import id.nocturne.offlinefirst.shared.component.widget.TactileFab
import id.nocturne.offlinefirst.shared.thema.BackgroundWarm
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.utils.Dimens

enum class ItemListMenu(val label: String) {
    ARSIP("Arsip"),
    HISTORY("Riwayat Perubahan"),
}

@Composable
fun ItemListScreen(
    items: List<Item>?,
    query: String,
    syncStatus: SyncStatusInfo,
    onQueryChange: (String) -> Unit,
    onItemClick: (Item) -> Unit,
    onAddClick: () -> Unit,
    onBannerClick: () -> Unit,
    onMenuClick: (ItemListMenu) -> Unit,
) {
    Scaffold(
        containerColor = BackgroundWarm,
        topBar = {
            Column {
                AppTopBar(
                    title = "Gudang",
                    subtitle = "Operator: ${AppConstant.CURRENT_USER_ID}",
                    actions = { OverflowMenu(onMenuClick) },
                )
                SyncStatusBanner(info = syncStatus, onClick = onBannerClick)
            }
        },
        floatingActionButton = {
            TactileFab(icon = Icons.Filled.Add, contentDescription = "Tambah item", onClick = onAddClick)
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().imePadding()) {
            SearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Cari SKU, nama, atau lokasi",
                modifier = Modifier.padding(Dimens.defaultPadding),
            )
            when {
                items == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimary)
                }
                items.isEmpty() && query.isNotBlank() -> EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "Tidak ditemukan",
                    subtitle = "Tidak ada item yang cocok dengan \"$query\"",
                )
                items.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Inventory2,
                    title = "Gudang masih kosong",
                    subtitle = "Tekan tombol + untuk menambah item. Semua tersimpan di HP walau tanpa internet.",
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(
                        start = Dimens.defaultPadding,
                        end = Dimens.defaultPadding,
                        bottom = Dimens.bottomListPadding,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.mediumMargin),
                ) {
                    items(items, key = { it.id }) { item ->
                        ItemCard(item = item, onClick = { onItemClick(item) })
                    }
                }
            }
        }
    }
}

@Composable
private fun OverflowMenu(onMenuClick: (ItemListMenu) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "Menu", tint = BrandPrimary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ItemListMenu.entries.forEach { menu ->
                DropdownMenuItem(
                    text = { Text(menu.label) },
                    onClick = {
                        expanded = false
                        onMenuClick(menu)
                    },
                )
            }
        }
    }
}
