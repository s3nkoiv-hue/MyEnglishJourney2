package com.myenglishjourney.app.core.designsystem.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/** Themed confirmation dialog. */
@Composable
fun MEJAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmText, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = dismissText?.let { text ->
            {
                TextButton(onClick = onDismiss) { Text(text, style = MaterialTheme.typography.labelLarge) }
            }
        }
    )
}
