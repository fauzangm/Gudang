package id.nocturne.offlinefirst.shared.component.widget

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import id.nocturne.offlinefirst.shared.thema.BrandPrimary
import id.nocturne.offlinefirst.shared.thema.SurfaceWhite
import id.nocturne.offlinefirst.shared.thema.SyncRejected
import id.nocturne.offlinefirst.shared.thema.TextPrimary
import id.nocturne.offlinefirst.shared.thema.TextSecondary

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = { Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium) },
        text = { Text(message, color = TextSecondary, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = if (danger) SyncRejected else BrandPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        },
    )
}
