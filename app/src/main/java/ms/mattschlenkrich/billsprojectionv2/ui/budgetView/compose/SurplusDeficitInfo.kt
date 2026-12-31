package ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.ui.budgetView.BudgetViewCalculations

/**
 * Composable component that evaluates and displays a surplus or deficit text indicator for budget projections.
 *
 * Computes net projection totals ([budgetTotals]) combined with current account balance or net worth when evaluating the active payday.
 * Renders a formatted string indicating a surplus or deficit with appropriate color highlighting (e.g. error color for deficits).
 *
 * @param asset The active [AccountWithType] entity, or `null` if evaluating all accounts.
 * @param payDayList List of available payday date strings.
 * @param selectedPayDay The currently selected payday filter date string.
 * @param budgetTotals The [BudgetTotals] container holding aggregate credit and debit projection totals.
 * @param allAccounts List of all available [AccountWithType] entities used to compute net worth when [asset] is `null`.
 */
@Composable
fun SurplusDeficitInfo(
    asset: AccountWithType?,
    payDayList: List<String>,
    selectedPayDay: String,
    budgetTotals: BudgetTotals,
    allAccounts: List<AccountWithType> = emptyList(),
) {
    val nf = LocalNumberFunctions.current
    var surplus = budgetTotals.credits - budgetTotals.debits
    if (payDayList.isNotEmpty() && (selectedPayDay == payDayList[0])) {
        if (asset != null) {
            val accountType = asset.accountType
            if (accountType?.keepTotals == true) {
                surplus += asset.account.accountBalance
            } else {
                surplus -= asset.account.accountOwing
            }
        } else if (allAccounts.isNotEmpty()) {
            val netWorth = remember(allAccounts) {
                BudgetViewCalculations.calculateNetWorth(allAccounts).netWorth
            }
            surplus += netWorth
        }
    }

    Text(
        text = if (surplus >= 0.0) "${stringResource(R.string.label_surplus_of)}${
            nf.displayDollars(
                surplus
            )
        }"
        else "${stringResource(R.string.label_deficit_of)}${nf.displayDollars(-surplus)}",
        fontWeight = FontWeight.Bold,
        color = if (surplus >= 0.0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.width(110.dp)
    )
}