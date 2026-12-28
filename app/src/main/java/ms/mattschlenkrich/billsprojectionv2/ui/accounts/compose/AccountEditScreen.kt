package ms.mattschlenkrich.billsprojectionv2.ui.accounts.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.AccountEditScreenDefaults
import ms.mattschlenkrich.billsprojectionv2.common.settings.ContentSize
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountType
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectBalanceField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectTextBox
import ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose.TransactionHistoryItem

/**
 * Composable screen for editing an existing account or creating a new account.
 *
 * Renders a form with input fields for account details (name, handle/number, account type, balance,
 * owing, budgeted, and credit limit), an optional action bottom sheet for selection options,
 * dynamic multi-column adaptation based on orientation and column preferences, a Floating Action
 * Button for saving changes, and a list of transaction history items associated with the account
 * when editing an existing account ([accountId] != 0L).
 *
 * @param name Current account name entered in the form.
 * @param onNameChange Callback triggered when the account name text changes.
 * @param handle Current handle or account number entered in the form.
 * @param onHandleChange Callback triggered when the handle text changes.
 * @param accountType Selected [AccountType] object, or `null` if none is selected.
 * @param onAccountTypeClick Callback triggered when the account type selection field is clicked.
 * @param accountTypeDetails Descriptive text or details for the selected account type.
 * @param balance Current balance amount as a string.
 * @param onBalanceChange Callback triggered when the balance text changes.
 * @param onBalanceIconClick Callback triggered when the balance field action icon is clicked.
 * @param owing Current owing amount as a string.
 * @param onOwingChange Callback triggered when the owing text changes.
 * @param onOwingIconClick Callback triggered when the owing field action icon is clicked.
 * @param budgeted Current budgeted amount as a string.
 * @param onBudgetedChange Callback triggered when the budgeted text changes.
 * @param onBudgetedIconClick Callback triggered when the budgeted field action icon is clicked.
 * @param limit Credit or account limit as a string.
 * @param onLimitChange Callback triggered when the credit limit text changes.
 * @param accountId Unique identifier of the account being edited (0L for new accounts).
 * @param history List of [TransactionDetailed] history items belonging to this account.
 * @param onHistoryItemClick Callback triggered when a transaction history item is clicked.
 * @param onSaveClick Callback triggered when the save FAB is clicked, or `null` to hide the FAB.
 * @param sheetTitle Title text displayed in the action bottom sheet dialog.
 * @param sheetOptions List of [ActionOption] items available in the bottom sheet dialog.
 * @param onSheetDismiss Callback triggered when the bottom sheet dialog is dismissed.
 * @param formContentSize [ContentSize] configuration for layout column calculation of form fields.
 * @param historyContentSize [ContentSize] configuration for layout column calculation of transaction history items.
 * @param widthFactor Numerical width factor calculated from [formContentSize].
 * @param historyWidthFactor Numerical width factor calculated from [historyContentSize].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountEditScreen(
    name: String,
    onNameChange: (String) -> Unit,
    handle: String,
    onHandleChange: (String) -> Unit,
    accountType: AccountType?,
    onAccountTypeClick: () -> Unit,
    accountTypeDetails: String,
    balance: String,
    onBalanceChange: (String) -> Unit,
    onBalanceIconClick: () -> Unit,
    owing: String,
    onOwingChange: (String) -> Unit,
    onOwingIconClick: () -> Unit,
    budgeted: String,
    onBudgetedChange: (String) -> Unit,
    onBudgetedIconClick: () -> Unit,
    limit: String,
    onLimitChange: (String) -> Unit,
    accountId: Long = 0L,
    history: List<TransactionDetailed> = emptyList(),
    onHistoryItemClick: (TransactionDetailed) -> Unit = {},
    onSaveClick: (() -> Unit)? = null,
    sheetTitle: String = "",
    sheetOptions: List<ActionOption> = emptyList(),
    onSheetDismiss: () -> Unit = {},
    formContentSize: ContentSize = AccountEditScreenDefaults.FORM_SIZE,
    historyContentSize: ContentSize = AccountEditScreenDefaults.HISTORY_SIZE,
    widthFactor: Int = formContentSize.toWidthFactor(),
    historyWidthFactor: Int = historyContentSize.toWidthFactor(),
) {
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

    if (sheetOptions.isNotEmpty()) {
        ActionBottomSheet(
            title = sheetTitle,
            options = sheetOptions,
            sheetState = sheetState,
            onDismissRequest = onSheetDismiss
        )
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
            widthFactor = widthFactor,
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )
    val useTwoColumns = columnCount > 1

    val historyColumnCount =
        ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper.calculateColumnCount(
            widthFactor = historyWidthFactor,
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )
    val useTwoColumnsForHistory = historyColumnCount > 1

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.imePadding(),
        floatingActionButton = {
            if (onSaveClick != null) {
                FloatingActionButton(
                    onClick = onSaveClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = stringResource(R.string.action_save)
                    )
                }
            }
        }
    ) { paddingValues ->
        val spacing = LocalDensitySpacing.current
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = spacing.extraLarge, vertical = spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                    if (useTwoColumns) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                        ) {
                            ProjectTextField(
                                value = name,
                                onValueChange = onNameChange,
                                label = stringResource(R.string.label_account_name),
                                modifier = Modifier.weight(1.5f),
                                textStyle = MaterialTheme.typography.bodyMedium,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                singleLine = true
                            )
                            ProjectTextField(
                                value = handle,
                                onValueChange = onHandleChange,
                                label = stringResource(R.string.label_number),
                                modifier = Modifier.weight(1f),
                                textStyle = MaterialTheme.typography.bodyMedium,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                singleLine = true
                            )
                        }
                    } else {
                        ProjectTextField(
                            value = name,
                            onValueChange = onNameChange,
                            label = stringResource(R.string.label_account_name),
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            singleLine = true
                        )
                        ProjectTextField(
                            value = handle,
                            onValueChange = onHandleChange,
                            label = stringResource(R.string.label_number),
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            singleLine = true
                        )
                    }

                    ProjectTextBox(
                        label = stringResource(R.string.label_account_type),
                        value = accountType?.accountType ?: "",
                        onClick = onAccountTypeClick,
                        isError = accountType == null
                    )
                    if (accountType != null && accountTypeDetails.isNotEmpty()) {
                        Text(
                            text = accountTypeDetails,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    if (useTwoColumns) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                        ) {
                            ProjectBalanceField(
                                label = stringResource(R.string.label_balance),
                                value = balance,
                                onValueChange = onBalanceChange,
                                onIconClick = onBalanceIconClick,
                                modifier = Modifier.weight(1f)
                            )
                            ProjectBalanceField(
                                label = stringResource(R.string.label_owing),
                                value = owing,
                                onValueChange = onOwingChange,
                                onIconClick = onOwingIconClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        ProjectBalanceField(
                            label = stringResource(R.string.label_balance),
                            value = balance,
                            onValueChange = onBalanceChange,
                            onIconClick = onBalanceIconClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ProjectBalanceField(
                            label = stringResource(R.string.label_owing),
                            value = owing,
                            onValueChange = onOwingChange,
                            onIconClick = onOwingIconClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (useTwoColumns) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                        ) {
                            ProjectBalanceField(
                                label = stringResource(R.string.label_budgeted),
                                value = budgeted,
                                onValueChange = onBudgetedChange,
                                onIconClick = onBudgetedIconClick,
                                modifier = Modifier.weight(1f)
                            )
                            ProjectBalanceField(
                                label = stringResource(R.string.label_credit_limit),
                                value = limit,
                                onValueChange = onLimitChange,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        ProjectBalanceField(
                            label = stringResource(R.string.label_budgeted),
                            value = budgeted,
                            onValueChange = onBudgetedChange,
                            onIconClick = onBudgetedIconClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ProjectBalanceField(
                            label = stringResource(R.string.label_credit_limit),
                            value = limit,
                            onValueChange = onLimitChange,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (accountId != 0L) {
                item {
                    Text(
                        text = "ID: $accountId",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                if (useTwoColumnsForHistory) {
                    val pairs = history.chunked(2)
                    items(
                        pairs,
                        key = { pair ->
                            pair.firstOrNull()?.transaction?.transId ?: pair.hashCode()
                        }
                    ) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                TransactionHistoryItem(
                                    transactionDetailed = pair[0],
                                    onClick = onHistoryItemClick,
                                )
                            }
                            if (pair.size > 1) {
                                Box(modifier = Modifier.weight(1f)) {
                                    TransactionHistoryItem(
                                        transactionDetailed = pair[1],
                                        onClick = onHistoryItemClick,
                                    )
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(
                        history,
                        key = { it.transaction?.transId ?: it.hashCode() }
                    ) { transaction ->
                        TransactionHistoryItem(
                            transactionDetailed = transaction,
                            onClick = onHistoryItemClick,
                        )
                    }
                }
            }
        }
    }
}