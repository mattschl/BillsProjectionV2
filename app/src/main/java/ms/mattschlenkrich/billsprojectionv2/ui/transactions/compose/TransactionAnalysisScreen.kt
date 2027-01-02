package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import ms.mattschlenkrich.billsprojectionv2.common.AnalysisMode
import ms.mattschlenkrich.billsprojectionv2.common.TimeRange
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.TransactionHistoryItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption

/**
 * A comprehensive financial transaction analysis screen composable.
 *
 * Integrates filtering criteria ([CriteriaCard]), financial summary metrics ([TransactionAnalysisSummaryCard]),
 * interactive spending graph trends ([SpendingGraphCard]), help guidance ([HelpCard]), and a multi-column
 * grid of detailed transaction items ([TransactionHistoryItem]).
 *
 * @param timeRange The active [TimeRange] filter.
 * @param onTimeRangeChange Callback invoked when changing the time range filter.
 * @param monthsBack Number of months to look back.
 * @param onMonthsBackChange Callback invoked when changing months-back value.
 * @param yearsBack Number of years to look back.
 * @param onYearsBackChange Callback invoked when changing years-back value.
 * @param isSearchEnabled True if text query search is enabled.
 * @param onSearchToggle Callback invoked when toggling text query search.
 * @param searchQueryInput Current search query text string.
 * @param onSearchQueryChange Callback invoked when search text changes.
 * @param onSearchGo Callback invoked when triggering text search.
 * @param startDate Custom date range start string.
 * @param onStartDateChange Callback invoked when changing start date.
 * @param endDate Custom date range end string.
 * @param onEndDateChange Callback invoked when changing end date.
 * @param onDateRangeGo Callback invoked when triggering custom date range search.
 * @param budgetRuleName Name of the selected budget rule filter.
 * @param accountName Name of the selected account filter.
 * @param accountId ID of the selected account filter, or -1 if unselected.
 * @param mode Active [AnalysisMode] driving calculation logic.
 * @param transactionList Filtered list of [TransactionDetailed] records.
 * @param sumToAccount Sum of credit amounts deposited to the selected account.
 * @param sumFromAccount Sum of debit amounts withdrawn from the selected account.
 * @param sumCredits Net sum of credits/income.
 * @param maxVal Maximum single transaction amount in the filtered set.
 * @param minVal Minimum single transaction amount in the filtered set.
 * @param effectiveStartDate Calculated start date of the filtered range.
 * @param effectiveEndDate Calculated end date of the filtered range.
 * @param onBudgetRuleClick Callback invoked when tapping the budget rule selector.
 * @param onAccountClick Callback invoked when tapping the account selector.
 * @param onTransactionClick Callback invoked when tapping a transaction item.
 * @param onTransactionLongClick Callback invoked when long-pressing a transaction item.
 * @param selectedItems Set of transaction IDs currently selected.
 * @param selectedSum Total sum of currently selected transactions.
 * @param sheetTitle Title for the action bottom sheet.
 * @param sheetOptions List of [ActionOption] items for the bottom sheet.
 * @param onSheetDismiss Callback invoked when dismissing the action bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionAnalysisScreen(
    // Filter State
    timeRange: TimeRange,
    onTimeRangeChange: (TimeRange) -> Unit,
    monthsBack: String = "1",
    onMonthsBackChange: (String) -> Unit = {},
    yearsBack: String = "1",
    onYearsBackChange: (String) -> Unit = {},
    isSearchEnabled: Boolean,
    onSearchToggle: (Boolean) -> Unit,
    searchQueryInput: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchGo: () -> Unit,
    startDate: String,
    onStartDateChange: (String) -> Unit,
    endDate: String,
    onEndDateChange: (String) -> Unit,
    onDateRangeGo: () -> Unit,

    // Data
    budgetRuleName: String,
    accountName: String,
    accountId: Long = -1L,
    mode: AnalysisMode,
    transactionList: List<TransactionDetailed>,
    sumToAccount: Double?,
    sumFromAccount: Double?,
    sumCredits: Double?,
    maxVal: Double?,
    minVal: Double?,
    effectiveStartDate: String = "",
    effectiveEndDate: String,

    // Actions
    onBudgetRuleClick: () -> Unit,
    onAccountClick: () -> Unit,
    onTransactionClick: (TransactionDetailed) -> Unit,
    onTransactionLongClick: (TransactionDetailed) -> Unit = {},
    selectedItems: Set<Long> = emptySet(),
    selectedSum: Double = 0.0,
    sheetTitle: String = "",
    sheetOptions: List<ActionOption> = emptyList(),
    onSheetDismiss: () -> Unit = {},
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val columnPreference = remember { SettingsManager(context).getSettings().columnPreference }
    val columnCount = ColumnSettingsHelper.calculateColumnCount(
        contentSize = TransactionHistoryItemDefaults.CONTENT_SIZE,
        columnPreference = columnPreference,
        isLandscape = isLandscape
    )
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val spacing = LocalDensitySpacing.current

    if (sheetOptions.isNotEmpty()) {
        ActionBottomSheet(
            title = sheetTitle,
            options = sheetOptions,
            sheetState = sheetState,
            onDismissRequest = onSheetDismiss
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(spacing.medium)
        ) {
            item {
                CriteriaCard(
                    budgetRuleName = budgetRuleName,
                    accountName = accountName,
                    isSearchEnabled = isSearchEnabled,
                    onSearchToggle = onSearchToggle,
                    searchQueryInput = searchQueryInput,
                    onSearchQueryChange = onSearchQueryChange,
                    onSearchGo = onSearchGo,
                    timeRange = timeRange,
                    onTimeRangeChange = onTimeRangeChange,
                    monthsBack = monthsBack,
                    onMonthsBackChange = onMonthsBackChange,
                    yearsBack = yearsBack,
                    onYearsBackChange = onYearsBackChange,
                    startDate = startDate,
                    onStartDateChange = onStartDateChange,
                    endDate = endDate,
                    onEndDateChange = onEndDateChange,
                    onDateRangeGo = onDateRangeGo,
                    onBudgetRuleClick = onBudgetRuleClick,
                    onAccountClick = onAccountClick
                )
            }

            item {
                TransactionAnalysisSummaryCard(
                    transactionList = transactionList,
                    sumToAccount = sumToAccount,
                    sumFromAccount = sumFromAccount,
                    sumCredits = sumCredits,
                    maxVal = maxVal,
                    minVal = minVal,
                    effectiveStartDate = effectiveStartDate,
                    effectiveEndDate = effectiveEndDate,
                    selectedSum = selectedSum,
                    showSelectedSum = selectedItems.isNotEmpty()
                )
            }

            if (mode != AnalysisMode.NONE && transactionList.isNotEmpty()) {
                item {
                    SpendingGraphCard(
                        transactionList = transactionList,
                        mode = mode,
                        accountId = accountId
                    )
                }
            }

            if (mode == AnalysisMode.NONE || transactionList.isEmpty()) {
                item {
                    HelpCard(mode = mode)
                }
            } else if (columnCount > 1) {
                items(
                    transactionList.chunked(columnCount)
                ) { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.small)
                    ) {
                        for (i in 0 until columnCount) {
                            if (i < chunk.size) {
                                val transaction = chunk[i]
                                val haptic =
                                    androidx.compose.ui.platform.LocalHapticFeedback.current
                                Box(modifier = Modifier.weight(1f)) {
                                    TransactionHistoryItem(
                                        transactionDetailed = transaction,
                                        onClick = onTransactionClick,
                                        onLongClick = {
                                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                            onTransactionLongClick(it)
                                        },
                                        isSelected = selectedItems.contains(transaction.transaction?.transId)
                                    )
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                items(
                    transactionList,
                    key = { it.transaction?.transId ?: it.hashCode() }
                ) { transaction ->
                    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
                    TransactionHistoryItem(
                        transactionDetailed = transaction,
                        onClick = onTransactionClick,
                        onLongClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            onTransactionLongClick(it)
                        },
                        isSelected = selectedItems.contains(transaction.transaction?.transId)
                    )
                }
            }
        }
    }
}