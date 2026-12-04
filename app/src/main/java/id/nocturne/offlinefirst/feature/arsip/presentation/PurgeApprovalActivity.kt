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
import dagger.hilt.android.AndroidEntryPoint
import id.nocturne.offlinefirst.core.constant.ExtraKey
import id.nocturne.offlinefirst.feature.arsip.presentation.component.PurgeApprovalScreen
import id.nocturne.offlinefirst.shared.thema.GudangTheme

/** Alur PURGE dengan PIN SPV (FLOW.md §5.4). */
@AndroidEntryPoint
class PurgeApprovalActivity : ComponentActivity() {

    private val viewModel: PurgeApprovalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GudangTheme {
                LaunchedEffect(Unit) {
                    viewModel.done.collect {
                        Toast.makeText(this@PurgeApprovalActivity, it, Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
                PurgeApprovalScreen(
                    state = viewModel.state,
                    onBack = ::finish,
                    onPurge = viewModel::purge,
                )
            }
        }
    }

    companion object {
        fun start(context: Context, itemId: String) {
            context.startActivity(Intent(context, PurgeApprovalActivity::class.java).putExtra(ExtraKey.ITEM_ID, itemId))
        }
    }
}
