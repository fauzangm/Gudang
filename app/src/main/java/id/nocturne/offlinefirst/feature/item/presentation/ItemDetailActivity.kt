package id.nocturne.offlinefirst.feature.item.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import id.nocturne.offlinefirst.core.constant.ExtraKey
import id.nocturne.offlinefirst.feature.item.presentation.component.ItemDetailScreen
import id.nocturne.offlinefirst.shared.thema.GudangTheme

@AndroidEntryPoint
class ItemDetailActivity : ComponentActivity() {

    private val viewModel: ItemDetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GudangTheme {
                val state by viewModel.item.collectAsStateWithLifecycle()
                val history by viewModel.history.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    viewModel.message.collect {
                        Toast.makeText(this@ItemDetailActivity, it, Toast.LENGTH_SHORT).show()
                    }
                }
                ItemDetailScreen(
                    state = state,
                    history = history,
                    onBack = ::finish,
                    onEdit = { ItemFormActivity.start(this, viewModel.itemId) },
                    onArchive = viewModel::archive,
                )
            }
        }
    }

    companion object {
        fun start(context: Context, itemId: String) {
            context.startActivity(Intent(context, ItemDetailActivity::class.java).putExtra(ExtraKey.ITEM_ID, itemId))
        }
    }
}
