package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * A composite form field group component assembling transaction entry controls.
 *
 * Integrates [TransactionRuleDescriptionRow], [TransactionDateAmountRow], [TransactionAccountsRow],
 * and a notes input field ([ProjectTextField]), supporting dynamic column layout adaptivity and custom field labels.
 *
 * @param budgetRule Selected [BudgetRule] model, or null if unselected.
 * @param onChooseBudgetRule Callback invoked when tapping the budget rule selector.
 * @param description Current description text string.
 * @param onDescriptionChange Callback invoked when description text changes.
 * @param date Current date string formatted as "YYYY-MM-DD".
 * @param onDateChange Callback invoked when date value changes.
 * @param amount Current amount text string.
 * @param onAmountChange Callback invoked when amount text value changes.
 * @param onGotoCalculator Callback invoked when tapping the calculator icon launcher.
 * @param fromAccount Selected "From Account" model, or null if unselected.
 * @param fromPending Pending transaction status for "From Account".
 * @param onFromPendingChange Callback invoked when toggling "From Account" pending status.
 * @param allowFromPending Controls whether pending status checkbox is displayed for "From Account".
 * @param onChooseFromAccount Callback invoked when tapping the "From Account" selector.
 * @param toAccount Selected "To Account" model, or null if unselected.
 * @param toPending Pending transaction status for "To Account".
 * @param onToPendingChange Callback invoked when toggling "To Account" pending status.
 * @param allowToPending Controls whether pending status checkbox is displayed for "To Account".
 * @param onChooseToAccount Callback invoked when tapping the "To Account" selector.
 * @param note Current notes text string.
 * @param onNoteChange Callback invoked when notes text changes.
 * @param useTwoColumns True to lay out rule/description and account fields side-by-side.
 * @param useTwoColumnsForDateAndAmount True to lay out date and amount fields side-by-side.
 * @param descriptionError Indicates if description input is in an error state.
 * @param amountError Indicates if amount input is in an error state.
 * @param fromAccountError Indicates if "From Account" selection is in an error state.
 * @param toAccountError Indicates if "To Account" selection is in an error state.
 * @param fromAccountLabel Custom label text string for "From Account".
 * @param toAccountLabel Custom label text string for "To Account".
 * @param dateLabel Custom label text string for the date field.
 * @param amountLabel Custom label text string for the amount field.
 */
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