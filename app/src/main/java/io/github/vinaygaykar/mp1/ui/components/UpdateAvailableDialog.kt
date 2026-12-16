package io.github.vinaygaykar.mp1.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun UpdateAvailableDialog(
    tagName: String,
    downloadUrl: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "New Version Available", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Text(text = "A new version ($tagName) of the app is available. Would you like to download it?")
        },
        confirmButton = {
            TextButton(
                onClick = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }
                    onDismiss()
                }
            ) {
                Text(text = "Download")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Later")
            }
        }
    )
}
