package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.ContentSize
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed

/**
 * A card composable component presenting aggregated financial statistics for transaction analysis.
 *
 * Displays total transaction counts, start and end date boundaries, net totals, monthly averages,
 * account-specific credit/debit totals, highest and lowest values, and a selected transactions sum header.
 *
 * @param transactionList List of [TransactionDetailed] items included in the current analysis.
 * @param sumToAccount Sum of credit amounts deposited into the targeted account.
 * @param sumFromAccount Sum of debit amounts withdrawn from the targeted account.
 * @param sumCredits Net credit total across transactions.
 * @param maxVal Highest individual transaction amount in the set.
 * @param minVal Lowest individual transaction amount in the set.
 * @param effectiveStartDate Formatted start date string of the analysis period.
 * @param effectiveEndDate Formatted end date string of the analysis period.
 * @param selectedSum Total monetary sum of currently selected transactions.
 * @param showSelectedSum True to display the selected items sum row when multi-selection is active.
 * @param contentSize The [ContentSize] configuration used to calculate multi-column layout adaptivity.
 */
@Composable
fun TransactionAnalysisSummaryCard(
    transactionList: List<TransactionDetailed>,
    sumToAccount: Double?,
    sumFromAccount: Double?,
    sumCredits: Double?,
    maxVal: Double?,
    minVal: Double?,
    effectiveStartDate: String = "",
    effectiveEndDate: String,
    selectedSum: Double = 0.0,
    showSelectedSum: Boolean = false,
    contentSize: ContentSize = ContentSize.DETAILED,
) {
    val nf = LocalNumberFunctions.current
    val df = LocalDateFunctions.current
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
    val spacing = LocalDensitySpacing.current

    val actualStartDate = effectiveStartDate.ifBlank {
        transactionList.lastOrNull()?.transaction?.transDate ?: ""
    }

    val monthsCount = remember(transactionList, actualStartDate, effectiveEndDate) {
        if (transactionList.isNotEmpty()) {
            val earliestDate =
                actualStartDate.ifBlank { effectiveEndDate }
            val latestDate =
                transactionList.firstOrNull()?.transaction?.transDate ?: effectiveEndDate
            (df.getMonthsBetween(earliestDate, latestDate) + 1).coerceAtLeast(1)
        } else 1
    }

    val totalSum = sumCredits ?: ((sumToAccount ?: 0.0) + (sumFromAccount ?: 0.0)).let {
        if (it != 0.0) it else transactionList.sumOf { item ->
            item.transaction?.transAmount ?: 0.0
        }
    }
    val monthlyAvg = totalSum / monthsCount
    val toMonthlyAvg = (sumToAccount ?: 0.0) / monthsCount
    val fromMonthlyAvg = (sumFromAccount ?: 0.0) / monthsCount

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.cardVerticalSpacing),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(spacing.large)) {
            if (useTwoColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${stringResource(R.string.action_add)} ${transactionList.size}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = if (actualStartDate.isNotBlank()) {
                            "${stringResource(R.string.label_start_date)} ${
                                df.getDisplayDate(
                                    actualStartDate
                                )
                            }   ${stringResource(R.string.label_end_date)} ${
                                df.getDisplayDate(
                                    effectiveEndDate
                                )
                            }"
                        } else {
                            "${stringResource(R.string.label_end_date)} ${
                                df.getDisplayDate(
                                    effectiveEndDate
                                )
                            }"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (actualStartDate.isNotBlank()) {
                        Text(
                            text = "${stringResource(R.string.label_start_date)} ${
                                df.getDisplayDate(
                                    actualStartDate
                                )
                            }",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        text = "${stringResource(R.string.label_end_date)} ${
                            df.getDisplayDate(
                                effectiveEndDate
                            )
                        }",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = "${stringResource(R.string.action_add)} ${transactionList.size}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (sumCredits != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${stringResource(R.string.label_total_credits)} ${
                            nf.displayDollars(
                                sumCredits
                            )
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (sumCredits < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${stringResource(R.string.label_average_per_month)} ${
                            nf.displayDollars(
                                monthlyAvg
                            )
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (monthlyAvg < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (sumToAccount != null || sumFromAccount != null) {
                if (useTwoColumns || (sumToAccount != null && sumFromAccount != null)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (sumToAccount != null) {
                            Text(
                                text = "${stringResource(R.string.label_to_colon)} ${
                                    nf.displayDollars(
                                        sumToAccount
                                    )
                                } (${stringResource(R.string.label_credit_average)} ${
                                    nf.displayDollars(
                                        toMonthlyAvg
                                    )
                                })",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (sumFromAccount != null) {
                            Text(
                                text = "${stringResource(R.string.label_from_colon)} ${
                                    nf.displayDollars(
                                        sumFromAccount
                                    )
                                } (${stringResource(R.string.label_debit_average)} ${
                                    nf.displayDollars(
                                        fromMonthlyAvg
                                    )
                                })",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)
                    ) {
                        if (sumToAccount != null) {
                            Text(
                                text = "${stringResource(R.string.label_to_colon)} ${
                                    nf.displayDollars(
                                        sumToAccount
                                    )
                                } (${stringResource(R.string.label_credit_average)} ${
                                    nf.displayDollars(
                                        toMonthlyAvg
                                    )
                                })",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (sumFromAccount != null) {
                            Text(
                                text = "${stringResource(R.string.label_from_colon)} ${
                                    nf.displayDollars(
                                        sumFromAccount
                                    )
                                } (${stringResource(R.string.label_debit_average)} ${
                                    nf.displayDollars(
                                        fromMonthlyAvg
                                    )
                                })",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            if (sumCredits == null && sumToAccount == null && sumFromAccount == null && transactionList.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total: ${nf.displayDollars(totalSum)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (totalSum < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${stringResource(R.string.label_average_per_month)} ${
                            nf.displayDollars(
                                monthlyAvg
                            )
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (monthlyAvg < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (maxVal != null || minVal != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (maxVal != null) {
                        Text(
                            text = "${stringResource(R.string.label_highest)} ${
                                nf.displayDollars(
                                    maxVal
                                )
                            }",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (maxVal < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (minVal != null) {
                        Text(
                            text = "${stringResource(R.string.label_lowest)} ${
                                nf.displayDollars(
                                    minVal
                                )
                            }",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (minVal < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (showSelectedSum) {
                HorizontalDivider(modifier = Modifier.padding(vertical = spacing.small))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${stringResource(R.string.label_selected_colon)} ${
                            nf.displayDollars(
                                selectedSum
                            )
                        }",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selectedSum < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}