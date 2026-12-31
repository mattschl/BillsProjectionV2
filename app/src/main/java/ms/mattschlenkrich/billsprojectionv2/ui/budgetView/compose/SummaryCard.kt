package ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.ALL_ITEMS
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.ui.budgetView.BudgetViewCalculations
import ms.mattschlenkrich.billsprojectionv2.ui.components.DropdownSelector
import kotlin.math.abs

/**
 * Composable dashboard header card component for budget projections.
 *
 * Provides asset account and payday filter dropdown selectors ([DropdownSelector]), computes net worth when all accounts
 * are selected, displays account balances and available credit for single asset accounts, shows selection calculation overlays
 * when items are selected ([showSelectedSum]), and displays overall credit/debit totals via [TotalsSection].
 *
 * @param assetList List of available asset account name strings.
 * @param selectedAsset Name of the currently selected asset filter, or [ALL_ITEMS].
 * @param onAssetSelected Callback triggered when a new asset filter is chosen.
 * @param payDayList List of available payday date strings.
 * @param selectedPayDay The currently selected payday filter date string.
 * @param onPayDaySelected Callback triggered when a new payday date filter is chosen.
 * @param curAsset The selected [AccountWithType] entity, or `null` if all assets are selected.
 * @param budgetTotals The [BudgetTotals] model containing aggregate credit, debit, fixed, and variable totals.
 * @param pendingAmount Total monetary sum of pending transactions.
 * @param onAccountClick Callback triggered when tapping the account balance text area.
 * @param selectedSum Aggregate monetary sum of selected items. Defaults to `0.0`.
 * @param showSelectedSum Flag indicating whether to display the selected items sum row. Defaults to `false`.
 * @param earliestPayDay Optional date string of the earliest active payday.
 * @param allAccounts List of all available [AccountWithType] entities for net worth calculation.
 */
@Composable
fun SummaryCard(
    assetList: List<String>,
    selectedAsset: String,
    onAssetSelected: (String) -> Unit,
    payDayList: List<String>,
    selectedPayDay: String,
    onPayDaySelected: (String) -> Unit,
    curAsset: AccountWithType?,
    budgetTotals: BudgetTotals,
    pendingAmount: Double,
    onAccountClick: () -> Unit,
    selectedSum: Double = 0.0,
    showSelectedSum: Boolean = false,
    earliestPayDay: String? = null,
    allAccounts: List<AccountWithType> = emptyList(),
) {
    val nf = LocalNumberFunctions.current
    val currentTag = stringResource(R.string.text_current_suffix)
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(2.dp)) {
            DropdownSelector(
                label = stringResource(R.string.label_asset_account),
                options = assetList,
                selectedOption = selectedAsset,
                onOptionSelected = onAssetSelected,
            )

            if (payDayList.isNotEmpty()) {
                DropdownSelector(
                    label = stringResource(R.string.label_pay_day),
                    options = payDayList.map { s ->
                        if ((earliestPayDay != null) && (s == earliestPayDay)) "$s$currentTag" else s
                    },
                    selectedOption = if ((earliestPayDay != null) && (selectedPayDay == earliestPayDay)) "$selectedPayDay$currentTag" else selectedPayDay,
                ) { selected ->
                    onPayDaySelected(selected.replace(currentTag, ""))
                }
            }

            if (selectedAsset == ALL_ITEMS && allAccounts.isNotEmpty()) {
                val (totalAssets, totalOwing, netWorth) = remember(allAccounts) {
                    BudgetViewCalculations.calculateNetWorth(allAccounts)
                }

                val spacing = LocalDensitySpacing.current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.small, vertical = spacing.extraSmall),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.label_total_assets),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = nf.displayDollars(totalAssets),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (totalAssets < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.label_total_owing),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = nf.displayDollars(-totalOwing),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (totalOwing > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.label_net_worth),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = nf.displayDollars(netWorth),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (netWorth < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    SurplusDeficitInfo(
                        asset = null,
                        payDayList = payDayList,
                        selectedPayDay = selectedPayDay,
                        budgetTotals = budgetTotals,
                        allAccounts = allAccounts,
                    )
                }
            } else {
                curAsset?.let { asset ->
                    val accountType = asset.accountType
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val label = if (accountType?.keepTotals == true) {
                            stringResource(R.string.label_balance_in_account)
                        } else if (asset.account.accountOwing >= 0.0) {
                            stringResource(R.string.label_balance_owing)
                        } else {
                            stringResource(R.string.label_credit_of)
                        }

                        val amount = if (accountType?.keepTotals == true) {
                            asset.account.accountBalance
                        } else if (asset.account.accountOwing >= 0.0) {
                            asset.account.accountOwing
                        } else {
                            -asset.account.accountOwing
                        }

                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.clickable { onAccountClick() },
                        )

                        Text(
                            text = nf.displayDollars(amount),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (amount < 0 || ((accountType?.keepTotals != true) && (asset.account.accountOwing >= 0.0))) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable { onAccountClick() },
                        )

                        SurplusDeficitInfo(
                            asset = asset,
                            payDayList = payDayList,
                            selectedPayDay = selectedPayDay,
                            budgetTotals = budgetTotals,
                        )
                    }

                    if (accountType?.tallyOwing == true) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 1.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val creditLimit = asset.account.accountCreditLimit
                            val available =
                                (creditLimit + pendingAmount) - asset.account.accountOwing
                            val availableReal =
                                if (available > creditLimit) creditLimit else available

                            Text(
                                text = stringResource(R.string.label_available_credit),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = nf.displayDollars(availableReal),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (availableReal < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (showSelectedSum) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 1.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${stringResource(R.string.label_selected_colon)} ${
                            nf.displayDollars(
                                abs(selectedSum)
                            )
                        }",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    curAsset?.let { asset ->
                        val isAsset = asset.accountType?.keepTotals == true
                        val label = if (isAsset) stringResource(R.string.label_remainder)
                        else stringResource(R.string.label_owing)
                        val projected = if (isAsset) asset.account.accountBalance + selectedSum
                        else asset.account.accountOwing - selectedSum

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$label: ",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = nf.displayDollars(projected),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (projected < 0 || (!isAsset && (projected > 0))) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 1.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline
            )

            TotalsSection(
                budgetTotals = budgetTotals,
            )
        }
    }
}