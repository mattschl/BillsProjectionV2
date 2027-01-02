package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectTextBox

/**
 * A composite field component pairing an account selector text box with an optional "Pending" checkbox.
 *
 * Renders a [ProjectTextBox] for account selection and, when [allowPending] is true for the account type,
 * provides a checkbox to toggle pending transaction status.
 *
 * @param label The label text displayed for the account field (e.g. "From Account").
 * @param account The currently selected [Account] model, or null if unselected.
 * @param isPending Indicates whether the transaction is in a pending state for this account.
 * @param onPendingChange Callback invoked when the user toggles the pending checkbox.
 * @param allowPending Controls whether the pending checkbox option is rendered based on account type rules.
 * @param modifier The [Modifier] applied to the column container layout.
 * @param onClick Optional callback invoked when tapping the account box to open an account selector dialog.
 * @param isError Indicates if the account selection is in an error state.
 */
@Composable
fun TransactionAccountField(
    label: String,
    account: Account?,
    isPending: Boolean,
    onPendingChange: (Boolean) -> Unit,
    allowPending: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    isError: Boolean = false,
) {
    Column(modifier = modifier) {
        ProjectTextBox(
            label = label,
            value = account?.accountName ?: "",
            onClick = onClick ?: {},
            isError = isError
        )
        if (allowPending) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onPendingChange(!isPending) }
            ) {
                Checkbox(
                    checked = isPending,
                    onCheckedChange = onPendingChange,
                )
                Text(
                    text = stringResource(R.string.label_pending),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}