package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectDateField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectBalanceField

/**
 * A composite layout component pairing a transaction date field with an amount input field.
 *
 * Renders a [ProjectDateField] and a highlighted [ProjectBalanceField] (with trailing calculator launcher)
 * side-by-side in a two-column row format when [useTwoColumnsForDateAndAmount] is true, or stacked vertically when false.
 *
 * @param date Current transaction date string formatted as "YYYY-MM-DD".
 * @param onDateChange Callback invoked when the transaction date value changes.
 * @param amount Current transaction amount text string.
 * @param onAmountChange Callback invoked when the transaction amount text value changes.
 * @param onGotoCalculator Callback invoked when tapping the calculator icon button to launch the calculator.
 * @param modifier The [Modifier] applied to the outer layout.
 * @param amountError Indicates if the amount field is in an error state.
 * @param useTwoColumnsForDateAndAmount True for side-by-side layout; false for vertical stack layout.
 * @param dateLabel Custom label text string for the date field.
 * @param amountLabel Custom label text string for the amount field.
 */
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
    val spacing = LocalDensitySpacing.current
    if (useTwoColumnsForDateAndAmount) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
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
            verticalArrangement = Arrangement.spacedBy(spacing.large)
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