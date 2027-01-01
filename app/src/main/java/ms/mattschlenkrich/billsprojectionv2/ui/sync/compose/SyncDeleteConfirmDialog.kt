package ms.mattschlenkrich.billsprojectionv2.ui.sync.compose

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.ui.sync.DriveFileMeta

/**
 * A confirmation alert dialog composable presented before deleting a backup file from Google Drive.
 *
 * Warns the user that deleting the backup file and associated cloud metadata is permanent and cannot be undone.
 *
 * @param meta The [DriveFileMeta] metadata representing the Google Drive file to delete.
 * @param onDismiss Callback invoked when the user cancels or dismisses the dialog.
 * @param onConfirm Callback invoked when the user confirms file deletion.
 */
@Composable
fun SyncDeleteConfirmDialog(
    meta: DriveFileMeta,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Delete") },
        text = { Text("Are you sure you want to delete '${meta.name}' from Google Drive? This will also remove associated temporary files and cannot be undone.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    stringResource(R.string.action_delete),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}