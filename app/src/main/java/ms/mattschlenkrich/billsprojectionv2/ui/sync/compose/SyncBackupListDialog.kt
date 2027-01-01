package ms.mattschlenkrich.billsprojectionv2.ui.sync.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.ui.sync.DriveFileMeta
import java.io.File

/**
 * An alert dialog composable that lists available local and Google Drive cloud database backup files.
 *
 * Supports multi-selection for batch downloading cloud backups (`isDownloadMode = true`)
 * or single-selection for restoring local/cloud database backups (`isDownloadMode = false`),
 * along with cloud backup deletion capabilities.
 *
 * @param isDownloadMode True if configuring batch backup downloads; false if selecting a backup to restore.
 * @param localBackups List of local backup [File] instances stored on the device.
 * @param availableBackups List of cloud backup [DriveFileMeta] metadata items from Google Drive.
 * @param selectedBackups Set of selected backup file names when in download mode.
 * @param onSelectedBackupsChange Callback invoked when selection set changes in download mode.
 * @param onSelectLocalBackup Callback invoked when selecting a local backup file to restore.
 * @param onSelectCloudBackup Callback invoked when selecting a cloud backup file name to restore.
 * @param onDeleteBackup Callback invoked when tapping the delete button for a cloud backup.
 * @param onDownloadConfirm Callback invoked to start downloading selected cloud backups.
 * @param onDismiss Callback invoked when dismissing or cancelling the dialog.
 */
@Composable
fun SyncBackupListDialog(
    isDownloadMode: Boolean,
    localBackups: List<File>,
    availableBackups: List<DriveFileMeta>,
    selectedBackups: Set<String>,
    onSelectedBackupsChange: (Set<String>) -> Unit,
    onSelectLocalBackup: (File) -> Unit,
    onSelectCloudBackup: (String) -> Unit,
    onDeleteBackup: (DriveFileMeta) -> Unit,
    onDownloadConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isDownloadMode) "Select Backups to Download" else "Select Backup to Restore") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (localBackups.isNotEmpty() && !isDownloadMode) {
                    Text(
                        "Local Backups:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    localBackups.forEach { file ->
                        TextButton(
                            onClick = { onSelectLocalBackup(file) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "[Local] ${file.name}",
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(LocalDensitySpacing.current.medium))
                    Text(
                        "Cloud Backups:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                availableBackups.forEach { meta ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (isDownloadMode) {
                            Checkbox(
                                checked = selectedBackups.contains(meta.name),
                                onCheckedChange = { checked ->
                                    val newSet = if (checked) {
                                        selectedBackups + meta.name
                                    } else {
                                        selectedBackups - meta.name
                                    }
                                    onSelectedBackupsChange(newSet)
                                }
                            )
                            Text(
                                meta.name,
                                textAlign = TextAlign.Start,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp)
                            )
                        } else {
                            TextButton(
                                onClick = { onSelectCloudBackup(meta.name) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    meta.name,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteBackup(meta) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete backup",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isDownloadMode) {
                TextButton(
                    onClick = onDownloadConfirm,
                    enabled = selectedBackups.isNotEmpty()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.size(4.dp))
                    Text("Download")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}