package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account

/**
 * A responsive layout component containing "From Account" and "To Account" selection fields.
 *
 * Renders two [TransactionAccountField] components side-by-side in a two-column row format
 * when [useTwoColumns] is true, or stacked vertically in a single-column layout when false.
 *
 * @param fromAccount Selected "From Account" model, or null if unselected.
 * @param fromPending Pending transaction status for "From Account".
 * @param onFromPendingChange Callback invoked when toggling "From Account" pending status.
 * @param allowFromPending Controls whether pending checkbox is shown for "From Account".
 * @param onChooseFromAccount Callback invoked when tapping "From Account" to open selection dialog.
 * @param toAccount Selected "To Account" model, or null if unselected.
 * @param toPending Pending transaction status for "To Account".
 * @param onToPendingChange Callback invoked when toggling "To Account" pending status.
 * @param allowToPending Controls whether pending checkbox is shown for "To Account".
 * @param onChooseToAccount Callback invoked when tapping "To Account" to open selection dialog.
 * @param modifier The [Modifier] applied to the outer layout.
 * @param fromAccountError Indicates if "From Account" is in an error state.
 * @param toAccountError Indicates if "To Account" is in an error state.
 * @param useTwoColumns True for side-by-side layout; false for vertical stack layout.
 * @param fromAccountLabel Label text string for "From Account".
 * @param toAccountLabel Label text string for "To Account".
 */
@Composable
fun TransactionAccountsRow(
    fromAccount: Account?,
    fromPending: Boolean,
    onFromPendingChange: (Boolean) -> Unit,
    allowFromPending: Boolean,
    onChooseFromAccount: () -> Unit,
    toAccount: Account?,
    toPending: Boolean,
    onToPendingChange: (Boolean) -> Unit,
    allowToPending: Boolean,
    onChooseToAccount: () -> Unit,
    modifier: Modifier = Modifier,
    fromAccountError: Boolean = false,
    toAccountError: Boolean = false,
    useTwoColumns: Boolean = false,
    fromAccountLabel: String = stringResource(R.string.label_from_account_name),
    toAccountLabel: String = stringResource(R.string.label_to_account_name),
) {
    val spacing = LocalDensitySpacing.current
    if (useTwoColumns) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            TransactionAccountField(
                label = fromAccountLabel,
                account = fromAccount,
                isPending = fromPending,
                onPendingChange = onFromPendingChange,
                allowPending = allowFromPending,
                onClick = onChooseFromAccount,
                isError = fromAccountError,
                modifier = Modifier.weight(1f)
            )
            TransactionAccountField(
                label = toAccountLabel,
                account = toAccount,
                isPending = toPending,
                onPendingChange = onToPendingChange,
                allowPending = allowToPending,
                onClick = onChooseToAccount,
                isError = toAccountError,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.large)
        ) {
            TransactionAccountField(
                label = fromAccountLabel,
                account = fromAccount,
                isPending = fromPending,
                onPendingChange = onFromPendingChange,
                allowPending = allowFromPending,
                onClick = onChooseFromAccount,
                isError = fromAccountError,
                modifier = Modifier.fillMaxWidth()
            )
            TransactionAccountField(
                label = toAccountLabel,
                account = toAccount,
                isPending = toPending,
                onPendingChange = onToPendingChange,
                allowPending = allowToPending,
                onClick = onChooseToAccount,
                isError = toAccountError,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}