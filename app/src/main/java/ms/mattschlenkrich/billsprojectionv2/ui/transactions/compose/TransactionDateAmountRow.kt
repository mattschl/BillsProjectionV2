package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectDateField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectBalanceField

@Composable
fun TransactionDateAmountRow(
    date: String,
    onDateChange: (String) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    onGotoCalculator: () -> Unit,
    modifier: Modifier = Modifier,
    amountError: Boolean = false,
    useTwoColumnsForDateAndAmount: Boolean = false,
    dateLabel: String = stringResource(R.string.label_date),
    amountLabel: String = stringResource(R.string.label_amount),
) {
    if (useTwoColumnsForDateAndAmount) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProjectDateField(
                value = date,
                onValueChange = onDateChange,
                label = dateLabel,
                modifier = Modifier.weight(1f)
            )
            ProjectBalanceField(
                label = amountLabel,
                value = amount,
                onValueChange = onAmountChange,
                onIconClick = onGotoCalculator,
                modifier = Modifier.weight(1.25f),
                isError = amountError,
                isHighlighted = true,
                textColor = MaterialTheme.colorScheme.primary
            )
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProjectDateField(
                value = date,
                onValueChange = onDateChange,
                label = dateLabel,
                modifier = Modifier.fillMaxWidth()
            )
            ProjectBalanceField(
                label = amountLabel,
                value = amount,
                onValueChange = onAmountChange,
                onIconClick = onGotoCalculator,
                modifier = Modifier.fillMaxWidth(),
                isError = amountError,
                isHighlighted = true,
                textColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}