package ms.mattschlenkrich.billsprojectionv2.ui.sync.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.ui.sync.ConflictChoice
import ms.mattschlenkrich.billsprojectionv2.ui.sync.ConflictInfo

/**
 * An alert dialog composable presented during cloud database sync when a data conflict occurs
 * between local device data and Google Drive cloud data.
 *
 * Displays details comparing local and cloud timestamps and device IDs, and provides controls
 * to keep local data, overwrite with Drive data, or apply the selected decision to all remaining conflicts.
 *
 * @param info The [ConflictInfo] object containing conflict metadata (table, name, local/drive IDs and times).
 * @param onChoice Callback invoked with the chosen [ConflictChoice] and a boolean indicating if `applyToAll` is checked.
 */
@Composable
fun ConflictDialog(
    info: ConflictInfo,
    onChoice: (ConflictChoice, Boolean) -> Unit,
) {
    var applyToAll by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { /* Not dismissible */ },
        title = { Text("Sync Conflict") },
        text = {
            val spacing = LocalDensitySpacing.current
            Column {
                Text(
                    stringResource(
                        info.messageResId ?: R.string.msg_sync_conflict,
                        info.tableName,
                        info.name,
                        info.localId,
                        info.localTime,
                        info.driveId,
                        info.driveTime
                    )
                )
                Spacer(modifier = Modifier.height(spacing.extraLarge))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { applyToAll = !applyToAll }
                        .padding(vertical = spacing.small)
                ) {
                    Checkbox(
                        checked = applyToAll,
                        onCheckedChange = { applyToAll = it }
                    )
                    Text(
                        text = stringResource(R.string.action_apply_to_all_conflicts),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = spacing.medium)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onChoice(
                    ConflictChoice.KEEP_LOCAL,
                    applyToAll
                )
            }) {
                Text("Keep Local")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onChoice(
                    ConflictChoice.KEEP_DRIVE,
                    applyToAll
                )
            }) {
                Text("Keep Drive")
            }
        }
    )
}