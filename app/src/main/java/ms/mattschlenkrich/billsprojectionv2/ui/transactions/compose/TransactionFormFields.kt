package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

@Composable
fun TransactionFormFields(
    budgetRule: BudgetRule?,
    onChooseBudgetRule: () -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    date: String,
    onDateChange: (String) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    onGotoCalculator: () -> Unit,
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
    note: String,
    onNoteChange: (String) -> Unit,
    useTwoColumns: Boolean,
    useTwoColumnsForDateAndAmount: Boolean,
    descriptionError: Boolean = false,
    amountError: Boolean = false,
    fromAccountError: Boolean = false,
    toAccountError: Boolean = false,
    fromAccountLabel: String = stringResource(R.string.label_from_account_name),
    toAccountLabel: String = stringResource(R.string.label_to_account_name),
    dateLabel: String = stringResource(R.string.label_date),
    amountLabel: String = stringResource(R.string.label_amount),
) {
    TransactionRuleDescriptionRow(
        budgetRule = budgetRule,
        onChooseBudgetRule = onChooseBudgetRule,
        description = description,
        onDescriptionChange = onDescriptionChange,
        descriptionError = descriptionError,
        useTwoColumns = useTwoColumns
    )

    TransactionDateAmountRow(
        date = date,
        onDateChange = onDateChange,
        amount = amount,
        onAmountChange = onAmountChange,
        onGotoCalculator = onGotoCalculator,
        amountError = amountError,
        useTwoColumnsForDateAndAmount = useTwoColumnsForDateAndAmount,
        dateLabel = dateLabel,
        amountLabel = amountLabel
    )

    TransactionAccountsRow(
        fromAccount = fromAccount,
        fromPending = fromPending,
        onFromPendingChange = onFromPendingChange,
        allowFromPending = allowFromPending,
        onChooseFromAccount = onChooseFromAccount,
        fromAccountError = fromAccountError,
        toAccount = toAccount,
        toPending = toPending,
        onToPendingChange = onToPendingChange,
        allowToPending = allowToPending,
        onChooseToAccount = onChooseToAccount,
        toAccountError = toAccountError,
        useTwoColumns = useTwoColumns,
        fromAccountLabel = fromAccountLabel,
        toAccountLabel = toAccountLabel
    )

    ProjectTextField(
        value = note,
        onValueChange = onNoteChange,
        label = stringResource(R.string.label_notes),
        modifier = Modifier.fillMaxWidth()
    )
}