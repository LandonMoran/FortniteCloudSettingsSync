package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.fortnitecloudsync.data.model.CloudFile

/** The question asked before the app edits one of the account's settings files. */
@Composable
internal fun SettingsFilePickerDialog(
    files: List<CloudFile>,
    onEdit: (String) -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Which settings file do you want to edit?") },
        text = {
            Column {
                Text(
                    "Your Epic account keeps one settings file for each platform you play on. " +
                        "Choose the file to edit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                files.forEach { file ->
                    TextButton(
                        onClick = { onEdit(file.uniqueFilename) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                contentDescription =
                                    "Edit ${file.uniqueFilename} in this app"
                            }
                    ) { Text("Edit ${file.uniqueFilename}") }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onClose,
                modifier = Modifier.semantics {
                    contentDescription = "Close without editing. Nothing changes."
                }
            ) {
                Text("Close without editing")
            }
        }
    )
}

/** The question asked before one file is deleted from the Epic account. */
@Composable
internal fun DeleteFileDialog(
    file: CloudFile,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Delete ${file.uniqueFilename}?") },
        text = {
            Text(
                "The file is removed from your Epic account. " +
                    "Delete completes it. Keep the file stops it. This cannot be undone."
            )
        },
        confirmButton = {
            TextButton(
                onClick = onDelete,
                modifier = Modifier.semantics {
                    contentDescription =
                        "Delete ${file.uniqueFilename} from your Epic account"
                }
            ) {
                Text(
                    "Delete ${file.uniqueFilename}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onClose,
                modifier = Modifier.semantics {
                    contentDescription = "Keep the file. Nothing is deleted."
                }
            ) { Text("Keep the file") }
        }
    )
}
