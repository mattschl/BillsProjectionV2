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
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectTextBox

/**
 * A composite layout component pairing a budget rule selector field with a transaction description input field.
 *
 * Renders a [ProjectTextBox] for budget rule selection and a [ProjectTextField] for description entry.
 * Arranges fields side-by-side in a two-column row when [useTwoColumns] is true, or stacked vertically when false.
 *
 * @param modifier The [Modifier] applied to the outer layout.
 * @param budgetRule Selected [BudgetRule] model, or null if unselected.
 * @param onChooseBudgetRule Callback invoked when tapping the budget rule selector to choose a rule.
 * @param description Current transaction description text string.
 * @param onDescriptionChange Callback invoked when description text changes.
 * @param descriptionError Indicates if the description input is in an error state.
 * @param useTwoColumns True for side-by-side layout; false for vertical stack layout.
 */
@Composable
fun TransactionRuleDescriptionRow(
    modifier: Modifier = Modifier,
    budgetRule: BudgetRule?,
    onChooseBudgetRule: () -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    descriptionError: Boolean = false,
    useTwoColumns: Boolean = false,
) {
    val spacing = LocalDensitySpacing.current
    if (useTwoColumns) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            ProjectTextBox(
                label = stringResource(R.string.label_rules),
                value = budgetRule?.budgetRuleName ?: "",
                onClick = onChooseBudgetRule,
                modifier = Modifier.weight(1f)
            )
            ProjectTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = stringResource(R.string.label_description),
                isError = descriptionError,
                modifier = Modifier.weight(1.5f)
            )
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.large)
        ) {
            ProjectTextBox(
                label = stringResource(R.string.label_rules),
                value = budgetRule?.budgetRuleName ?: "",
                onClick = onChooseBudgetRule,
                modifier = Modifier.fillMaxWidth()
            )
            ProjectTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = stringResource(R.string.label_description),
                isError = descriptionError,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}