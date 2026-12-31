package ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.REQUEST_FROM_ACCOUNT
import ms.mattschlenkrich.billsprojectionv2.common.REQUEST_TO_ACCOUNT
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.BudgetItemScreenDefaults
import ms.mattschlenkrich.billsprojectionv2.common.settings.ContentSize
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItemDetailed
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectDateField
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField
import ms.mattschlenkrich.billsprojectionv2.ui.components.LabeledCheckbox
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectBalanceField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectTextBox

/**
 * Composable screen component for creating or editing a scheduled budget item.
 *
 * Renders an adaptive input form for budget item properties—including budget rule selection, description/name,
 * projected date, projected amount (with calculator integration), source and destination account selections,
 * payday selection dropdown, and checkboxes for fixed amount, payday item classification, automatic payment, and lock status.
 * Automatically adapts between single-column and two-column layouts based on screen width, orientation, and user preferences.
 *
 * @param date The projected date string (`YYYY-MM-DD`).
 * @param onDateChange Callback triggered when the projected date is edited.
 * @param name The budget item description or name string.
 * @param onNameChange Callback triggered when the description is edited.
 * @param payDay The selected payday date string.
 * @param onPayDayChange Callback triggered when a payday is selected from the dropdown.
 * @param amount The formatted projected dollar amount string.
 * @param onAmountChange Callback triggered when the projected amount is edited.
 * @param isFixed State indicating whether the item amount is fixed.
 * @param onIsFixedChange Callback triggered when the fixed option is toggled.
 * @param isPayDayItem State indicating whether the item is classified as a payday item.
 * @param onIsPayDayItemChange Callback triggered when the payday item option is toggled.
 * @param isAuto State indicating whether automatic payment is enabled for this item.
 * @param onIsAutoChange Callback triggered when the automatic payment option is toggled.
 * @param isLocked State indicating whether the item is locked against automatic recalculation.
 * @param onIsLockedChange Callback triggered when the locked option is toggled.
 * @param budgetItemDetailed Baseline [BudgetItemDetailed] model providing associated rule and account entities.
 * @param payDays List of available active payday date strings for the dropdown menu.
 * @param onSaveClick Callback triggered when the save Floating Action Button is clicked.
 * @param onChooseBudgetRule Callback triggered when tapping the budget rule selector text box.
 * @param onChooseAccount Callback triggered when picking an account, receiving `REQUEST_TO_ACCOUNT` or `REQUEST_FROM_ACCOUNT`.
 * @param onGotoCalculator Callback triggered when tapping the amount icon to launch the calculator.
 * @param contentSize [ContentSize] preference used to determine adaptive column layout behavior.
 */
@Composable
fun BudgetItemScreen(
    date: String,
    onDateChange: (String) -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    payDay: String,
    onPayDayChange: (String) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    isFixed: Boolean,
    onIsFixedChange: (Boolean) -> Unit,
    isPayDayItem: Boolean,
    onIsPayDayItemChange: (Boolean) -> Unit,
    isAuto: Boolean,
    onIsAutoChange: (Boolean) -> Unit,
    isLocked: Boolean,
    onIsLockedChange: (Boolean) -> Unit,
    budgetItemDetailed: BudgetItemDetailed?,
    payDays: List<String>,
    onSaveClick: () -> Unit,
    onChooseBudgetRule: () -> Unit,
    onChooseAccount: (String) -> Unit,
    onGotoCalculator: () -> Unit,
    contentSize: ContentSize = BudgetItemScreenDefaults.CONTENT_SIZE,
) {
    val toAccount = budgetItemDetailed?.toAccount
    val fromAccount = budgetItemDetailed?.fromAccount
    val budgetRule = budgetItemDetailed?.budgetRule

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
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    Icons.Default.Done,
                    contentDescription = "Done",
                    modifier = Modifier.size(ProjectFieldDefaults.iconSize())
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

            // Row 1: Budget Rule -> Description
            if (useTwoColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                ) {
                    ProjectTextBox(
                        label = stringResource(R.string.label_rules),
                        value = budgetRule?.budgetRuleName ?: "",
                        onClick = onChooseBudgetRule,
                        modifier = Modifier.weight(1f)
                    )
                    ProjectTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = stringResource(R.string.label_description),
                        modifier = Modifier.weight(1.5f)
                    )
                }
            } else {
                ProjectTextBox(
                    label = stringResource(R.string.label_rules),
                    value = budgetRule?.budgetRuleName ?: "",
                    onClick = onChooseBudgetRule,
                    modifier = Modifier.fillMaxWidth()
                )
                ProjectTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.label_description),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Row 2: Date -> Amount
            if (useTwoColumnsForDateAndAmount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                ) {
                    ProjectDateField(
                        value = date,
                        onValueChange = onDateChange,
                        label = stringResource(R.string.label_projected_date),
                        modifier = Modifier.weight(1f)
                    )
                    ProjectBalanceField(
                        value = amount,
                        onValueChange = onAmountChange,
                        label = stringResource(R.string.label_projected_amount),
                        modifier = Modifier.weight(1.25f),
                        onIconClick = onGotoCalculator,
                        isHighlighted = true,
                        textColor = MaterialTheme.colorScheme.error,
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            } else {
                ProjectDateField(
                    value = date,
                    onValueChange = onDateChange,
                    label = stringResource(R.string.label_projected_date),
                    modifier = Modifier.fillMaxWidth()
                )
                ProjectBalanceField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = stringResource(R.string.label_projected_amount),
                    modifier = Modifier.fillMaxWidth(),
                    onIconClick = onGotoCalculator,
                    isHighlighted = true,
                    textColor = MaterialTheme.colorScheme.error,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Row 3: From Account -> To Account
            if (useTwoColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                ) {
                    ProjectTextBox(
                        label = stringResource(R.string.label_from_this_account),
                        value = fromAccount?.accountName ?: "",
                        onClick = { onChooseAccount(REQUEST_FROM_ACCOUNT) },
                        modifier = Modifier.weight(1f)
                    )
                    ProjectTextBox(
                        label = stringResource(R.string.label_to_this_account),
                        value = toAccount?.accountName ?: "",
                        onClick = { onChooseAccount(REQUEST_TO_ACCOUNT) },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                ProjectTextBox(
                    label = stringResource(R.string.label_from_this_account),
                    value = fromAccount?.accountName ?: "",
                    onClick = { onChooseAccount(REQUEST_FROM_ACCOUNT) },
                    modifier = Modifier.fillMaxWidth()
                )
                ProjectTextBox(
                    label = stringResource(R.string.label_to_this_account),
                    value = toAccount?.accountName ?: "",
                    onClick = { onChooseAccount(REQUEST_TO_ACCOUNT) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Row 4: Pay Day
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                ProjectTextField(
                    value = payDay,
                    onValueChange = {},
                    readOnly = true,
                    label = stringResource(R.string.label_pay_day),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    payDays.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                onPayDayChange(selectionOption)
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Row 5: Checkboxes
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(spacing.small)
            ) {
                LabeledCheckbox(
                    label = stringResource(R.string.label_fixed),
                    checked = isFixed,
                    onCheckedChange = onIsFixedChange
                )
                LabeledCheckbox(
                    label = stringResource(R.string.label_pay_day),
                    checked = isPayDayItem,
                    onCheckedChange = onIsPayDayItemChange
                )
                LabeledCheckbox(
                    label = stringResource(R.string.label_automatic),
                    checked = isAuto,
                    onCheckedChange = onIsAutoChange
                )
                LabeledCheckbox(
                    label = stringResource(R.string.action_lock),
                    checked = isLocked,
                    onCheckedChange = onIsLockedChange
                )
            }
        }
    }
}