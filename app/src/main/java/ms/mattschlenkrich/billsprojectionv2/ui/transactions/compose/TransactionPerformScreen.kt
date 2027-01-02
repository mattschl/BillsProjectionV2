package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.TransactionEntryDefaults
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.ContentSize
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectBalanceField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectTextBox

/**
 * A form screen composable component for performing/executing a scheduled budget item into a recorded transaction.
 *
 * Configures input fields via [TransactionFormFields], displays the projected budgeted amount alongside
 * an automatically calculated remainder difference ([budgetedAmount] minus [amount]), supports transaction splitting,
 * and provides a FloatingActionButton save button.
 *
 * @param date Current transaction date string formatted as "YYYY-MM-DD".
 * @param onDateChange Callback invoked when date value changes.
 * @param budgetRule Selected [BudgetRule] model, or null if unselected.
 * @param amount Actual transaction amount text string.
 * @param onAmountChange Callback invoked when actual amount text value changes.
 * @param onSplitClick Callback invoked when tapping the split transaction button.
 * @param budgetedAmount Projected budgeted amount text string.
 * @param onBudgetedAmountChange Callback invoked when projected budgeted amount changes.
 * @param toAccount Selected "To Account" model, or null if unselected.
 * @param toPending Pending transaction status for "To Account".
 * @param onToPendingChange Callback invoked when toggling "To Account" pending status.
 * @param allowToPending Controls whether pending status is allowed for "To Account".
 * @param onToAccountClick Callback invoked when tapping the "To Account" selector.
 * @param fromAccount Selected "From Account" model, or null if unselected.
 * @param fromPending Pending transaction status for "From Account".
 * @param onFromPendingChange Callback invoked when toggling "From Account" pending status.
 * @param allowFromPending Controls whether pending status is allowed for "From Account".
 * @param onFromAccountClick Callback invoked when tapping the "From Account" selector.
 * @param onChooseBudgetRule Callback invoked when tapping the budget rule selector.
 * @param description Current transaction description text string.
 * @param onDescriptionChange Callback invoked when description text changes.
 * @param note Current transaction notes text string.
 * @param onNoteChange Callback invoked when notes text changes.
 * @param onSaveClick Callback invoked when tapping the FloatingActionButton save button.
 * @param onGotoCalculator Callback invoked when tapping the calculator icon button.
 * @param isSplitEnabled Controls whether the split transaction button is enabled.
 * @param descriptionError Indicates if description input is in an error state.
 * @param amountError Indicates if actual amount input is in an error state.
 * @param toAccountError Indicates if "To Account" selection is in an error state.
 * @param fromAccountError Indicates if "From Account" selection is in an error state.
 * @param contentSize The [ContentSize] configuration used to calculate multi-column layout adaptivity.
 */
@Composable
fun TransactionPerformScreen(
    date: String,
    onDateChange: (String) -> Unit,
    budgetRule: BudgetRule?,
    amount: String,
    onAmountChange: (String) -> Unit,
    onSplitClick: () -> Unit,
    budgetedAmount: String,
    onBudgetedAmountChange: (String) -> Unit,
    toAccount: Account?,
    toPending: Boolean,
    onToPendingChange: (Boolean) -> Unit,
    allowToPending: Boolean,
    onToAccountClick: () -> Unit,
    fromAccount: Account?,
    fromPending: Boolean,
    onFromPendingChange: (Boolean) -> Unit,
    allowFromPending: Boolean,
    onFromAccountClick: () -> Unit,
    onChooseBudgetRule: () -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onGotoCalculator: () -> Unit,
    isSplitEnabled: Boolean,
    descriptionError: Boolean = false,
    amountError: Boolean = false,
    toAccountError: Boolean = false,
    fromAccountError: Boolean = false,
    contentSize: ContentSize = TransactionEntryDefaults.CONTENT_SIZE,
) {
    val nf = LocalNumberFunctions.current
    val remainder by remember(amount, budgetedAmount) {
        derivedStateOf {
            nf.getDoubleFromDollars(budgetedAmount) - nf.getDoubleFromDollars(amount)
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val columnPreference = remember {
        ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager(context)
            .getSettings().columnPreference
    }
    val columnCount =
        ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper.calculateColumnCount(
            contentSize = contentSize,
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )
    val useTwoColumns = columnCount > 1

    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val fontScale = density.fontScale.coerceAtLeast(0.8f)
    val effectiveWidthDp = with(density) { windowInfo.containerSize.width.toDp() } / fontScale
    val isVeryWideScreen = effectiveWidthDp >= 600.dp
    val useTwoColumnsForDateAndAmount = isLandscape || isVeryWideScreen

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.imePadding(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onSaveClick,
                modifier = Modifier.padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    Icons.Default.Done,
                    contentDescription = stringResource(R.string.action_save)
                )
            }
        }
    ) { paddingValues ->
        val spacing = LocalDensitySpacing.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = spacing.extraLarge, vertical = spacing.medium)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.large)
        ) {
            Spacer(modifier = Modifier.height(spacing.small))

            TransactionFormFields(
                budgetRule = budgetRule,
                onChooseBudgetRule = onChooseBudgetRule,
                description = description,
                onDescriptionChange = onDescriptionChange,
                date = date,
                onDateChange = onDateChange,
                amount = amount,
                onAmountChange = onAmountChange,
                onGotoCalculator = onGotoCalculator,
                fromAccount = fromAccount,
                fromPending = fromPending,
                onFromPendingChange = onFromPendingChange,
                allowFromPending = allowFromPending,
                onChooseFromAccount = onFromAccountClick,
                toAccount = toAccount,
                toPending = toPending,
                onToPendingChange = onToPendingChange,
                allowToPending = allowToPending,
                onChooseToAccount = onToAccountClick,
                note = note,
                onNoteChange = onNoteChange,
                useTwoColumns = useTwoColumns,
                useTwoColumnsForDateAndAmount = useTwoColumnsForDateAndAmount,
                descriptionError = descriptionError,
                amountError = amountError,
                fromAccountError = fromAccountError,
                toAccountError = toAccountError,
                fromAccountLabel = stringResource(R.string.label_from_this_account),
                toAccountLabel = stringResource(R.string.label_to_this_account)
            )

            // Row 5: Projected amount -> Remainder
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                if (useTwoColumns) {
                    Row(
                        modifier = Modifier.padding(spacing.medium),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        ProjectBalanceField(
                            value = budgetedAmount,
                            label = stringResource(R.string.label_projected_amount),
                            modifier = Modifier.weight(1f),
                            onValueChange = onBudgetedAmountChange,
                            isHighlighted = true,
                            textColor = MaterialTheme.colorScheme.error,
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        ProjectTextBox(
                            value = nf.displayDollars(remainder),
                            label = stringResource(R.string.label_remainder),
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        ProjectBalanceField(
                            value = budgetedAmount,
                            label = stringResource(R.string.label_projected_amount),
                            modifier = Modifier.fillMaxWidth(),
                            onValueChange = onBudgetedAmountChange,
                            isHighlighted = true,
                            textColor = MaterialTheme.colorScheme.error,
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        ProjectTextBox(
                            value = nf.displayDollars(remainder),
                            label = stringResource(R.string.label_remainder),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Row 6: Split Button
            Button(
                onClick = onSplitClick,
                enabled = isSplitEnabled
            ) {
                Text(stringResource(R.string.action_split))
            }
        }
    }
}