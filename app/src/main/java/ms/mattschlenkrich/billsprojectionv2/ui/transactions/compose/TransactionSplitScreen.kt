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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.TransactionEntryDefaults
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.ContentSize
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectTextBox

/**
 * A form screen composable component for splitting a transaction into sub-transactions.
 *
 * Configures input fields via [TransactionFormFields], displays the original transaction amount alongside
 * the automatically calculated remainder ([originalAmount] minus [amount]), and provides a FloatingActionButton save button.
 *
 * @param date Current split transaction date string formatted as "YYYY-MM-DD".
 * @param onDateChange Callback invoked when date value changes.
 * @param budgetRule Selected [BudgetRule] model, or null if unselected.
 * @param onChooseBudgetRule Callback invoked when tapping the budget rule selector.
 * @param amount Split transaction amount text string.
 * @param onAmountChange Callback invoked when split amount text value changes.
 * @param onGotoCalculator Callback invoked when tapping the calculator icon button.
 * @param originalAmount The original monetary amount of the transaction prior to splitting.
 * @param toAccount Selected "To Account" model, or null if unselected.
 * @param onChooseToAccount Callback invoked when tapping the "To Account" selector.
 * @param toPending Pending transaction status for "To Account".
 * @param onToPendingChange Callback invoked when toggling "To Account" pending status.
 * @param allowToPending Controls whether pending status is allowed for "To Account".
 * @param fromAccount Selected "From Account" model, or null if unselected.
 * @param fromPending Pending transaction status for "From Account".
 * @param onFromPendingChange Callback invoked when toggling "From Account" pending status.
 * @param allowFromPending Controls whether pending status is allowed for "From Account".
 * @param onFromAccountClick Callback invoked when tapping the "From Account" selector.
 * @param description Split transaction description text string.
 * @param onDescriptionChange Callback invoked when description text changes.
 * @param note Split transaction notes text string.
 * @param onNoteChange Callback invoked when notes text changes.
 * @param onSaveClick Callback invoked when tapping the FloatingActionButton save button.
 * @param descriptionError Indicates if description input is in an error state.
 * @param amountError Indicates if split amount input is in an error state.
 * @param toAccountError Indicates if "To Account" selection is in an error state.
 * @param fromAccountError Indicates if "From Account" selection is in an error state.
 * @param contentSize The [ContentSize] configuration used to calculate multi-column layout adaptivity.
 */
@Composable
fun TransactionSplitScreen(
    date: String,
    onDateChange: (String) -> Unit,
    budgetRule: BudgetRule?,
    onChooseBudgetRule: () -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    onGotoCalculator: () -> Unit,
    originalAmount: Double,
    toAccount: Account?,
    onChooseToAccount: () -> Unit,
    toPending: Boolean,
    onToPendingChange: (Boolean) -> Unit,
    allowToPending: Boolean,
    fromAccount: Account?,
    fromPending: Boolean,
    onFromPendingChange: (Boolean) -> Unit,
    allowFromPending: Boolean,
    onFromAccountClick: () -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    descriptionError: Boolean = false,
    amountError: Boolean = false,
    toAccountError: Boolean = false,
    fromAccountError: Boolean = false,
    contentSize: ContentSize = TransactionEntryDefaults.CONTENT_SIZE,
) {
    val nf = LocalNumberFunctions.current

    val remainder by remember(amount, originalAmount) {
        derivedStateOf {
            originalAmount - nf.getDoubleFromDollars(amount)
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
                onChooseToAccount = onChooseToAccount,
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

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                if (useTwoColumns) {
                    Row(
                        modifier = Modifier.padding(spacing.medium),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        ProjectTextBox(
                            value = nf.displayDollars(originalAmount),
                            label = stringResource(R.string.label_original_amount),
                            modifier = Modifier.weight(1f),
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
                        ProjectTextBox(
                            value = nf.displayDollars(originalAmount),
                            label = stringResource(R.string.label_original_amount),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ProjectTextBox(
                            value = nf.displayDollars(remainder),
                            label = stringResource(R.string.label_remainder),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }


        }
    }
}