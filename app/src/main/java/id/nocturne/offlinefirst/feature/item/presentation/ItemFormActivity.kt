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
import dagger.hilt.android.AndroidEntryPoint
import id.nocturne.offlinefirst.core.constant.ExtraKey
import id.nocturne.offlinefirst.feature.item.presentation.component.ItemFormScreen
import id.nocturne.offlinefirst.shared.thema.GudangTheme

/** Form tambah item, atau ubah item bila extra [ExtraKey.ITEM_ID] diisi. */
@AndroidEntryPoint
class ItemFormActivity : ComponentActivity() {

    private val viewModel: ItemFormViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GudangTheme {
                LaunchedEffect(Unit) {
                    viewModel.saved.collect { message ->
                        Toast.makeText(this@ItemFormActivity, message, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                ItemFormScreen(
                    state = viewModel.state,
                    onBack = ::finish,
                    onSave = viewModel::save,
                )
            }
        }
    }

    companion object {
        fun start(context: Context, itemId: String? = null) {
            context.startActivity(
                Intent(context, ItemFormActivity::class.java).putExtra(ExtraKey.ITEM_ID, itemId),
            )
        }
    }
}
