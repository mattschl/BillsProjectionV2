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