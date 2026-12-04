package id.nocturne.offlinefirst.feature.history.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import id.nocturne.offlinefirst.feature.history.presentation.component.ChangeLogScreen
import id.nocturne.offlinefirst.shared.thema.GudangTheme

@AndroidEntryPoint
class ChangeLogActivity : ComponentActivity() {

    private val viewModel: ChangeLogViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GudangTheme {
                val logs by viewModel.logs.collectAsStateWithLifecycle()
                val filter by viewModel.filter.collectAsStateWithLifecycle()
                val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
                ChangeLogScreen(
                    logs = logs,
                    filter = filter,
                    syncStatus = syncStatus,
                    onFilterChange = viewModel::onFilterChange,
                    onSyncNow = viewModel::syncNow,
                    onBack = ::finish,
                )
            }
        }
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, ChangeLogActivity::class.java))
        }
    }
}
