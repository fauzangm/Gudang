package id.nocturne.offlinefirst.feature.item.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import id.nocturne.offlinefirst.feature.arsip.presentation.ArsipListActivity
import id.nocturne.offlinefirst.feature.history.presentation.ChangeLogActivity
import id.nocturne.offlinefirst.feature.item.presentation.component.ItemListMenu
import id.nocturne.offlinefirst.feature.item.presentation.component.ItemListScreen
import id.nocturne.offlinefirst.shared.thema.GudangTheme

/** Home: listing item aktif + FAB tambah (launcher). */
@AndroidEntryPoint
class ItemListActivity : ComponentActivity() {

    private val viewModel: ItemListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GudangTheme {
                val items by viewModel.items.collectAsStateWithLifecycle()
                val query by viewModel.query.collectAsStateWithLifecycle()
                val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
                ItemListScreen(
                    items = items,
                    query = query,
                    syncStatus = syncStatus,
                    onQueryChange = viewModel::onQueryChange,
                    onItemClick = { ItemDetailActivity.start(this, it.id) },
                    onAddClick = { ItemFormActivity.start(this) },
                    onBannerClick = { ChangeLogActivity.start(this) },
                    onMenuClick = ::openMenu,
                )
            }
        }
    }

    private fun openMenu(menu: ItemListMenu) {
        when (menu) {
            ItemListMenu.ARSIP -> ArsipListActivity.start(this)
            ItemListMenu.HISTORY -> ChangeLogActivity.start(this)
        }
    }
}
