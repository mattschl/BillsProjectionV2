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