package ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.FREQ_MONTHLY
import ms.mattschlenkrich.billsprojectionv2.common.FREQ_WEEKLY
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRuleComplete

/**
 * Composable summary card component that evaluates and displays credit, debit, fixed, and net totals for a list of budget rules.
 *
 * Iterates through active [BudgetRuleComplete] entries, calculates monthly/annualized projections based on frequency type
 * and section category ([type]), tabulates credit totals (to-account asset), debit totals (from-account asset), and fixed totals,
 * and renders a summary card showing credits, debits, fixed amounts, and net surplus or deficit.
 *
 * @param rules The list of [BudgetRuleComplete] entries to analyze.
 * @param type The budget summary type category string (`"monthly"`, `"occasional"`, or `"annual"`).
 */
@Composable
fun BudgetSummary(
    rules: List<BudgetRuleComplete>,
    type: String,
) {
    val nf = LocalNumberFunctions.current
    var totalCredits = 0.0
    var totalDebits = 0.0
    var totalFixed = 0.0

    for ((budgetRule, toAccount, fromAccount) in rules) {
        val budgetRule = budgetRule ?: continue
        if (budgetRule.budStartDate.isBlank() || budgetRule.budStartDate.trim() == "0" || budgetRule.budStartDate.trim() == "0000-00-00") continue
        val toAccount = toAccount ?: continue
        val fromAccount = fromAccount ?: continue
        val toAccountType = toAccount.accountType
        val fromAccountType = fromAccount.accountType

        val freqCount = budgetRule.budFrequencyCount.coerceAtLeast(1)
        val amt = when (type) {
            "monthly", "occasional" -> {
                when (budgetRule.budFrequencyTypeId) {
                    FREQ_WEEKLY -> budgetRule.budgetAmount * 4 / freqCount
                    FREQ_MONTHLY -> budgetRule.budgetAmount / freqCount
                    else -> 0.0
                }
            }

            "annual" -> budgetRule.budgetAmount / 12 / freqCount
            else -> 0.0
        }

        if (toAccountType?.displayAsAsset == true) {
            totalCredits += amt
            if (type == "monthly" && budgetRule.budFixedAmount) totalFixed += amt
        }
        if (fromAccountType?.displayAsAsset == true) {
            totalDebits += amt
            if (type == "monthly" && budgetRule.budFixedAmount) totalFixed -= amt
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.label_credits_colon) + nf.displayDollars(
                        totalCredits
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (totalCredits < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.label_debits_colon) + nf.displayDollars(
                        totalDebits
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (totalDebits != 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (type == "monthly") {
                    Text(
                        text = stringResource(R.string.label_fixed_colon) + nf.displayDollars(
                            totalFixed
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (totalFixed < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            val diff = totalCredits - totalDebits
            Text(
                text = if (diff >= 0) stringResource(R.string.label_surplus_of) + nf.displayDollars(
                    diff
                )
                else stringResource(R.string.label_deficit_of) + nf.displayDollars(-diff),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = if (diff >= 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}