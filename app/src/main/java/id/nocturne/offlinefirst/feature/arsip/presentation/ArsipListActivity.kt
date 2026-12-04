package id.nocturne.offlinefirst.feature.arsip.presentation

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
import id.nocturne.offlinefirst.feature.arsip.presentation.component.ArsipListScreen
import id.nocturne.offlinefirst.shared.thema.GudangTheme

@AndroidEntryPoint
class ArsipListActivity : ComponentActivity() {

    private val viewModel: ArsipListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GudangTheme {
                val items by viewModel.items.collectAsStateWithLifecycle()
                val query by viewModel.query.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    viewModel.message.collect {
                        Toast.makeText(this@ArsipListActivity, it, Toast.LENGTH_SHORT).show()
                    }
                }
                ArsipListScreen(
                    items = items,
                    query = query,
                    onQueryChange = viewModel::onQueryChange,
                    onBack = ::finish,
                    onRestore = viewModel::restore,
                    onPurge = { PurgeApprovalActivity.start(this, it.id) },
                )
            }
        }
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, ArsipListActivity::class.java))
        }
    }
}
