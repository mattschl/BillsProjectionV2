package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ms.mattschlenkrich.billsprojectionv2.common.AnalysisMode
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max

/**
 * Data model representing aggregated spending statistics for a specific time period (month or week).
 *
 * @property periodKey Unique string identifier for the time period (e.g., "2026-03" or "2026-W10").
 * @property displayLabel Formatted display label for the period (e.g., "Mar '26" or "15 Mar").
 * @property totalAmount Total monetary sum of all transactions in this period.
 * @property toAmount Sum of credit transactions deposited into the account during this period.
 * @property fromAmount Sum of debit transactions withdrawn from the account during this period.
 * @property count Total number of transactions in this period.
 * @property transactions List of [TransactionDetailed] items belonging to this period.
 */
data class SpendingDataPoint(
    val periodKey: String,
    val displayLabel: String,
    val totalAmount: Double,
    val toAmount: Double,
    val fromAmount: Double,
    val count: Int,
    val transactions: List<TransactionDetailed>
)

/**
 * A responsive interactive spending graph card composable.
 *
 * Visualizes transaction data using horizontal scrollable bar charts with support for:
 * - Toggling between Monthly and Weekly aggregation modes.
 * - Overview chart level showing period totals.
 * - Drill-down level showing individual transaction expense bars and a detailed transaction history list.
 *
 * @param transactionList List of [TransactionDetailed] records to visualize.
 * @param mode Active [AnalysisMode] contextualizing the transaction analysis view.
 * @param modifier The [Modifier] applied to the card layout container.
 * @param accountId Optional account ID filter for highlighting transfers to/from a specific account.
 * @param onTransactionClick Callback invoked when tapping a transaction in the drill-down view.
 * @param onTransactionLongClick Callback invoked when long-pressing a transaction in the drill-down view.
 * @param selectedItems Set of transaction IDs currently selected for batch operations.
 */
@Composable
fun SpendingGraphCard(
    transactionList: List<TransactionDetailed>,
    mode: AnalysisMode,
    modifier: Modifier = Modifier,
    accountId: Long = -1L,
    onTransactionClick: (TransactionDetailed) -> Unit = {},
    onTransactionLongClick: (TransactionDetailed) -> Unit = {},
    selectedItems: Set<Long> = emptySet(),
) {
    val nf = LocalNumberFunctions.current
    var isExpanded by remember { mutableStateOf(true) }
    var selectedPointIndex by remember { mutableIntStateOf(-1) }
    var isDrillDown by remember { mutableStateOf(false) }
    var selectedExpenseIndex by remember { mutableIntStateOf(-1) }
    var groupByMonth by remember { mutableStateOf(true) }

    val dataPoints = remember(transactionList, accountId, groupByMonth) {
        if (transactionList.isEmpty()) emptyList()
        else {
            val validTrans = transactionList.filter { it.transaction?.transIsDeleted == false }
            if (groupByMonth) {
                val grouped = validTrans.groupBy {
                    val dateStr = it.transaction?.transDate ?: ""
                    if (dateStr.length >= 7) dateStr.substring(0, 7) else "Unknown"
                }

                grouped.entries
                    .filter { it.key != "Unknown" }
                    .sortedBy { it.key }
                    .map { [key, items] ->
                        val label = try {
                            val parsed = LocalDate.parse("$key-01")
                            parsed.format(DateTimeFormatter.ofPattern("MMM ''yy"))
                        } catch (_: Exception) {
                            key
                        }
                        var total = 0.0
                        var toSum = 0.0
                        var fromSum = 0.0
                        for ((transaction) in items) {
                            val trans = transaction ?: continue
                            val amt = trans.transAmount
                            total += amt
                            if (accountId != -1L) {
                                if (trans.transToAccountId == accountId) toSum += amt
                                if (trans.transFromAccountId == accountId) fromSum += amt
                            }
                        }
                        SpendingDataPoint(
                            periodKey = key,
                            displayLabel = label,
                            totalAmount = total,
                            toAmount = toSum,
                            fromAmount = fromSum,
                            count = items.size,
                            transactions = items.sortedBy { it.transaction?.transDate ?: "" }
                        )
                    }
            } else {
                val grouped = validTrans.groupBy {
                    val dateStr = it.transaction?.transDate ?: ""
                    try {
                        val d = LocalDate.parse(dateStr)
                        val weekNum = d.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear())
                        "${d.year}-W${weekNum.toString().padStart(2, '0')}"
                    } catch (_: Exception) {
                        "Unknown"
                    }
                }

                grouped.entries
                    .filter { it.key != "Unknown" }
                    .sortedBy { it.key }
                    .map { [key, items] ->
                        val firstItemDate =
                            items.minOfOrNull { it.transaction?.transDate ?: "" } ?: ""
                        val label = try {
                            val parsed = LocalDate.parse(firstItemDate)
                            parsed.format(DateTimeFormatter.ofPattern("dd MMM"))
                        } catch (_: Exception) {
                            key
                        }
                        var total = 0.0
                        var toSum = 0.0
                        var fromSum = 0.0
                        for ((transaction) in items) {
                            val trans = transaction ?: continue
                            val amt = trans.transAmount
                            total += amt
                            if (accountId != -1L) {
                                if (trans.transToAccountId == accountId) toSum += amt
                                if (trans.transFromAccountId == accountId) fromSum += amt
                            }
                        }
                        SpendingDataPoint(
                            periodKey = key,
                            displayLabel = label,
                            totalAmount = total,
                            toAmount = toSum,
                            fromAmount = fromSum,
                            count = items.size,
                            transactions = items.sortedBy { it.transaction?.transDate ?: "" }
                        )
                    }
            }
        }
    }

    if (dataPoints.isEmpty()) return

    val isAccountMode = mode == AnalysisMode.ACCOUNT && (accountId != -1L)
    val selectedPoint = dataPoints.getOrNull(selectedPointIndex)

    val spacing = LocalDensitySpacing.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.cardVerticalSpacing),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(spacing.large)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isDrillDown && selectedPoint != null) {
                    TextButton(
                        onClick = {
                            isDrillDown = false
                            selectedExpenseIndex = -1
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Overview",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Overview",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                        modifier = Modifier.clickable { isExpanded = !isExpanded }
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (groupByMonth) "Monthly Spending Graph" else "Weekly Spending Graph",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isDrillDown) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clickable {
                                    groupByMonth = !groupByMonth
                                    selectedPointIndex = -1
                                    isDrillDown = false
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (groupByMonth) "Monthly" else "Weekly",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    IconButton(onClick = { isExpanded = !isExpanded }) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse Graph" else "Expand Graph"
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = spacing.medium)) {
                    AnimatedContent(
                        targetState = isDrillDown && selectedPoint != null,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "GraphViewTransition"
                    ) { showDrillDown ->
                        if (showDrillDown && selectedPoint != null) {
                            // Level 2: Individual Expenses Graph for Selected Period
                            Column {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${selectedPoint.displayLabel} Individual Expenses" + (if (isAccountMode) " (Account)" else ""),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "${nf.displayDollars(selectedPoint.totalAmount)} (${selectedPoint.count} trans)",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                IndividualExpensesCanvas(
                                    transactions = selectedPoint.transactions,
                                    selectedIndex = selectedExpenseIndex,
                                    onSelectIndex = { index ->
                                        selectedExpenseIndex =
                                            if (selectedExpenseIndex == index) -1 else index
                                    }
                                )

                                HorizontalDivider(modifier = Modifier.padding(vertical = spacing.medium))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = spacing.small),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Transactions in ${selectedPoint.displayLabel} (${selectedPoint.count})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(spacing.small)
                                ) {
                                    val haptic = LocalHapticFeedback.current
                                    selectedPoint.transactions.forEachIndexed { idx, transaction ->
                                        val isItemHighlight =
                                            (selectedExpenseIndex == idx) || selectedItems.contains(
                                                transaction.transaction?.transId
                                            )
                                        TransactionHistoryItem(
                                            transactionDetailed = transaction,
                                            onClick = {
                                                selectedExpenseIndex = idx
                                                onTransactionClick(transaction)
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onTransactionLongClick(transaction)
                                            },
                                            isSelected = isItemHighlight
                                        )
                                    }
                                }
                            }
                        } else {
                            // Level 1: Monthly / Weekly Overview Graph
                            Column {
                                OverviewChartCanvas(
                                    dataPoints = dataPoints,
                                    selectedIndex = selectedPointIndex,
                                    onSelectIndex = { index ->
                                        selectedPointIndex = index
                                        selectedExpenseIndex = -1
                                        isDrillDown = true
                                    }
                                )
                                Text(
                                    text = "Tap any period bar above to view individual expenses graph",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * A horizontally scrollable bar chart rendering aggregated period spending totals.
 *
 * @param dataPoints List of aggregated [SpendingDataPoint] period items.
 * @param selectedIndex Index of the currently selected period bar.
 * @param onSelectIndex Callback invoked when tapping a period bar to trigger drill-down.
 */
@Composable
private fun OverviewChartCanvas(
    dataPoints: List<SpendingDataPoint>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val barColor = MaterialTheme.colorScheme.primary
    val barSelectedColor = MaterialTheme.colorScheme.secondary

    val maxVal = remember(dataPoints) {
        val maxTotal = dataPoints.maxOfOrNull { it.totalAmount } ?: 1.0
        max(maxTotal, 1.0)
    }

    val scrollState = rememberScrollState()
    val barWidthDp = 48.dp
    val minGraphWidthDp = (dataPoints.size * 54).dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .horizontalScroll(scrollState)
    ) {
        Row(
            modifier = Modifier
                .width(maxOf(minGraphWidthDp, 320.dp))
                .height(180.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            dataPoints.forEachIndexed { index, point ->
                val isSelected = selectedIndex == index
                val heightPercent = (point.totalAmount / maxVal).coerceIn(0.06, 1.0).toFloat()

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(barWidthDp)
                        .clickable { onSelectIndex(index) }
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = formatShortCurrency(point.totalAmount),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 24.dp else 20.dp)
                            .height((110 * heightPercent).dp)
                            .background(
                                color = if (isSelected) barSelectedColor else barColor,
                                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                            )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = point.displayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * A horizontally scrollable bar chart rendering individual transaction expense bars for a selected period.
 *
 * @param transactions List of [TransactionDetailed] items within the selected period.
 * @param selectedIndex Index of the currently selected transaction bar.
 * @param onSelectIndex Callback invoked when tapping a transaction bar.
 */
@Composable
private fun IndividualExpensesCanvas(
    transactions: List<TransactionDetailed>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val barColor = MaterialTheme.colorScheme.tertiary
    val barSelectedColor = MaterialTheme.colorScheme.secondary

    val maxVal = remember(transactions) {
        val maxTotal = transactions.maxOfOrNull { it.transaction?.transAmount ?: 0.0 } ?: 1.0
        max(maxTotal, 1.0)
    }

    val scrollState = rememberScrollState()
    val barWidthDp = 56.dp
    val minGraphWidthDp = (transactions.size * 60).dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .horizontalScroll(scrollState)
    ) {
        Row(
            modifier = Modifier
                .width(maxOf(minGraphWidthDp, 320.dp))
                .height(180.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            transactions.forEachIndexed { index, item ->
                val trans = item.transaction ?: return@forEachIndexed
                val isSelected = selectedIndex == index
                val heightPercent = (trans.transAmount / maxVal).coerceIn(0.06, 1.0).toFloat()

                val dayLabel = try {
                    val d = LocalDate.parse(trans.transDate)
                    d.format(DateTimeFormatter.ofPattern("dd MMM"))
                } catch (_: Exception) {
                    trans.transDate
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(barWidthDp)
                        .clickable { onSelectIndex(index) }
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = formatShortCurrency(trans.transAmount),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 22.dp else 18.dp)
                            .height((100 * heightPercent).dp)
                            .background(
                                color = if (isSelected) barSelectedColor else barColor,
                                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                            )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = trans.transName.ifBlank { dayLabel },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Formats monetary amounts into concise abbreviated currency strings (e.g., "$1.5k", "$2M").
 *
 * @param amount The double monetary value to format.
 * @return Formatted short currency string.
 */
private fun formatShortCurrency(amount: Double): String {
    return when {
        amount >= 1_000_000 -> "$${"%.1f".format(amount / 1_000_000)}M"
        amount >= 1_000 -> "$${"%.1f".format(amount / 1_000)}k"
        else -> "$${amount.toInt()}"
    }
}