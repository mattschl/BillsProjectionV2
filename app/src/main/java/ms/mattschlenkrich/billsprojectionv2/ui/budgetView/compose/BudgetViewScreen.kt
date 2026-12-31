package ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.ALL_ITEMS
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.BudgetListItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.PendingItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItemDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption
import ms.mattschlenkrich.billsprojectionv2.ui.components.BudgetItemDisplay
import kotlin.math.abs

/**
 * Composable screen component that displays the main interactive budget projection dashboard.
 *
 * Renders an account summary dashboard card ([SummaryCard]), an expandable pending transactions grid ([PendingItem]),
 * a scheduled projections grid ([BudgetItemDisplay]), and selection state overlays. Supports asset account filtering,
 * payday date filtering, item selection/multi-select calculations, locking/unlocking items, long-press actions,
 * and presenting an interactive [ActionBottomSheet].
 *
 * @param assetList List of available asset account name strings.
 * @param selectedAsset Name of the currently selected asset filter, or [ALL_ITEMS].
 * @param onAssetSelected Callback triggered when a new asset filter is chosen.
 * @param payDayList List of available payday date strings.
 * @param selectedPayDay The currently selected payday filter date string.
 * @param onPayDaySelected Callback triggered when a new payday filter date is chosen.
 * @param curAsset The selected [AccountWithType] entity, or `null` if all assets are selected.
 * @param pendingList List of pending [TransactionDetailed] entries.
 * @param pendingAmount Total monetary sum of pending transactions.
 * @param budgetList List of scheduled [BudgetItemDetailed] entries.
 * @param hasAnyBudgetItems State indicating whether any scheduled budget items exist for the current view.
 * @param onAccountClick Callback triggered when the account summary area is tapped.
 * @param onAddClick Callback triggered when the add scheduled item Floating Action Button is clicked.
 * @param onTransactionClick Callback triggered when a pending transaction item is clicked.
 * @param onBudgetItemClick Callback triggered when a scheduled budget item is clicked.
 * @param onBudgetItemLockClick Callback triggered when toggling the lock status of a budget item.
 * @param onPendingHeaderLongClick Callback triggered when long-pressing the pending items header.
 * @param onScheduledExpensesLongClick Callback triggered when long-pressing the scheduled expenses header.
 * @param onPendingItemLongClick Callback triggered when long-pressing a pending transaction item.
 * @param onBudgetItemLongClick Callback triggered when long-pressing a scheduled budget item.
 * @param selectedItems Set of composite key strings (`"${ruleId}_${projectedDate}"`) representing selected budget items.
 * @param selectedSum Aggregate monetary sum of selected budget items.
 * @param selectedPendingItems Set of transaction IDs representing selected pending transactions.
 * @param selectedPendingSum Aggregate monetary sum of selected pending transactions.
 * @param earliestPayDay Optional date string for the earliest active payday.
 * @param isShowingAll State indicating whether all scheduled items are expanded/visible.
 * @param isShowingAllPending State indicating whether all pending items are expanded/visible.
 * @param sheetTitle Title text string for the optional action bottom sheet.
 * @param sheetOptions List of [ActionOption] items for the action bottom sheet.
 * @param allAccounts List of all available [AccountWithType] entities.
 * @param onSheetDismiss Callback triggered when the action bottom sheet is dismissed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetViewScreen(
    assetList: List<String>,
    selectedAsset: String,
    onAssetSelected: (String) -> Unit,
    payDayList: List<String>,
    selectedPayDay: String,
    onPayDaySelected: (String) -> Unit,
    curAsset: AccountWithType?,
    pendingList: List<TransactionDetailed>,
    pendingAmount: Double,
    budgetList: List<BudgetItemDetailed>,
    hasAnyBudgetItems: Boolean,
    onAccountClick: () -> Unit,
    onAddClick: () -> Unit,
    onTransactionClick: (TransactionDetailed) -> Unit,
    onBudgetItemClick: (BudgetItemDetailed) -> Unit,
    onBudgetItemLockClick: (BudgetItemDetailed) -> Unit,
    onPendingHeaderLongClick: () -> Unit = {},
    onScheduledExpensesLongClick: () -> Unit = {},
    onPendingItemLongClick: (TransactionDetailed) -> Unit = {},
    onBudgetItemLongClick: (BudgetItemDetailed) -> Unit = {},
    selectedItems: Set<String> = emptySet(),
    selectedSum: Double = 0.0,
    selectedPendingItems: Set<Long> = emptySet(),
    selectedPendingSum: Double = 0.0,
    earliestPayDay: String? = null,
    isShowingAll: Boolean = false,
    isShowingAllPending: Boolean = false,
    sheetTitle: String = "",
    sheetOptions: List<ActionOption> = emptyList(),
    allAccounts: List<AccountWithType> = emptyList(),
    onSheetDismiss: () -> Unit = {},
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val columnPreference = remember { SettingsManager(context).getSettings().columnPreference }
    val pendingColumnCount = ColumnSettingsHelper.calculateColumnCount(
        contentSize = PendingItemDefaults.CONTENT_SIZE,
        columnPreference = columnPreference,
        isLandscape = isLandscape
    )
    val budgetColumnCount = ColumnSettingsHelper.calculateColumnCount(
        contentSize = BudgetListItemDefaults.CONTENT_SIZE,
        columnPreference = columnPreference,
        isLandscape = isLandscape
    )

    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val fontScale = density.fontScale.coerceAtLeast(0.8f)
    val effectiveWidthDp = with(density) { windowInfo.containerSize.width.toDp() } / fontScale
    val isTablet = effectiveWidthDp >= 600.dp
    val nf = LocalNumberFunctions.current
    val haptic = LocalHapticFeedback.current

    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val lazyListState = rememberLazyListState()

    LaunchedEffect(sheetOptions) {
        if (sheetOptions.isNotEmpty()) {
            sheetState.show()
        } else {
            sheetState.hide()
        }
    }

    if (sheetOptions.isNotEmpty()) {
        ActionBottomSheet(
            title = sheetTitle,
            options = sheetOptions,
            sheetState = sheetState,
            onDismissRequest = onSheetDismiss,
        )
    }

    LaunchedEffect(isShowingAll) {
        if (isShowingAll) {
            lazyListState.animateScrollToItem(0)
        }
    }

    val budgetTotals = remember(budgetList, selectedAsset, assetList) {
        var credits = 0.0
        var debits = 0.0
        var fixedExpenses = 0.0
        var otherExpenses = 0.0

        budgetList.forEach { details ->
            val budgetItem = details.budgetItem ?: return@forEach
            val isCredit = if (selectedAsset == ALL_ITEMS) {
                assetList.contains(details.toAccount?.accountName)
            } else {
                details.toAccount?.accountName == selectedAsset
            }
            if (isCredit) {
                credits += budgetItem.biProjectedAmount
            } else {
                debits += budgetItem.biProjectedAmount
            }
            if (budgetItem.biIsFixed) {
                fixedExpenses += budgetItem.biProjectedAmount
            } else {
                otherExpenses += budgetItem.biProjectedAmount
            }
        }
        BudgetTotals(credits, debits, fixedExpenses, otherExpenses)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.imePadding(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddClick() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.action_schedule_budget_item),
                    modifier = Modifier.size(ProjectFieldDefaults.iconSize() * 2f)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            SummaryCard(
                assetList = assetList,
                selectedAsset = selectedAsset,
                onAssetSelected = onAssetSelected,
                payDayList = payDayList,
                selectedPayDay = selectedPayDay,
                onPayDaySelected = onPayDaySelected,
                curAsset = curAsset,
                budgetTotals = budgetTotals,
                pendingAmount = pendingAmount,
                onAccountClick = onAccountClick,
                selectedSum = selectedSum,
                showSelectedSum = selectedItems.isNotEmpty(),
                earliestPayDay = earliestPayDay,
                allAccounts = allAccounts,
            )

            if (pendingList.isNotEmpty()) {
                val pendingHeaderText = buildAnnotatedString {
                    append(stringResource(R.string.title_pending_items))
                    withStyle(
                        style = SpanStyle(
                            fontSize = MaterialTheme.typography.bodySmall.fontSize,
                            fontWeight = FontWeight.Normal
                        )
                    ) {
                        append(" (")
                        append(nf.displayDollars(pendingAmount))
                        append(")")
                        if (selectedPendingSum != 0.0) {
                            append(" (")
                            append(stringResource(R.string.label_selected_colon))
                            append(nf.displayDollars(selectedPendingSum))
                            append(")")
                        }
                    }
                }
                val spacing = LocalDensitySpacing.current
                Spacer(modifier = Modifier.height(spacing.extraSmall))
                Text(
                    text = pendingHeaderText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPendingHeaderLongClick()
                            }
                        )
                        .padding(vertical = spacing.small),
                    textAlign = TextAlign.Center,
                    color = if (pendingAmount < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(pendingColumnCount),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = if (isShowingAllPending) 1000.dp else if (isTablet) 150.dp else 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                    verticalItemSpacing = spacing.cardVerticalSpacing
                ) {
                    items(
                        pendingList,
                        key = { it.transaction?.transId ?: it.hashCode() }
                    ) { pending ->
                        PendingItem(
                            pending = pending,
                            selectedAsset = selectedAsset,
                            assetList = assetList,
                            onTransactionClick = onTransactionClick,
                            onLongClick = { onPendingItemLongClick(pending) },
                            isSelected = selectedPendingItems.contains(pending.transaction?.transId)
                        )
                    }
                }
            }

            if (hasAnyBudgetItems) {
                val scheduledNet = budgetTotals.credits - budgetTotals.debits
                val scheduledHeaderText = buildAnnotatedString {
                    append(stringResource(R.string.title_scheduled_expenses))
                    withStyle(
                        style = SpanStyle(
                            fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                            fontWeight = FontWeight.Normal
                        )
                    ) {
                        append(" (")
                        append(nf.displayDollars(scheduledNet))
                        append(")")
                        if (selectedSum != 0.0) {
                            append(" (")
                            append(stringResource(R.string.label_selected_colon))
                            append(nf.displayDollars(abs(selectedSum)))
                            append(")")
                        }
                    }
                }
                val spacing = LocalDensitySpacing.current
                Spacer(modifier = Modifier.height(spacing.small))
                Text(
                    text = scheduledHeaderText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onScheduledExpensesLongClick()
                            }
                        )
                        .padding(vertical = spacing.extraSmall),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                if (budgetList.isNotEmpty()) {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(budgetColumnCount),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(spacing.small),
                        verticalItemSpacing = spacing.cardVerticalSpacing
                    ) {
                        items(
                            budgetList,
                            key = { details ->
                                val item = details.budgetItem
                                if (item != null) "${item.biRuleId}_${item.biProjectedDate}"
                                else details.hashCode().toString()
                            }
                        ) { budgetItem ->
                            BudgetItemDisplay(
                                budgetItemDetailed = budgetItem,
                                isCredit = if (selectedAsset == ALL_ITEMS) {
                                    assetList.contains(budgetItem.toAccount?.accountName)
                                } else {
                                    budgetItem.toAccount?.accountName == selectedAsset
                                },
                                onClick = { onBudgetItemClick(budgetItem) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onBudgetItemLongClick(budgetItem)
                                },
                                onLockClick = { onBudgetItemLockClick(budgetItem) },
                                isSelected = selectedItems.contains(
                                    "${budgetItem.budgetItem?.biRuleId}_${budgetItem.budgetItem?.biProjectedDate}"
                                )
                            )
                        }
                    }
                }
            } else {
                NoBudgetItemsCard()
            }
        }
    }
}

/**
 * Data class holding calculated aggregate totals for budget projections.
 *
 * @property credits Total credit amount (incoming asset transfers).
 * @property debits Total debit amount (outgoing asset transfers).
 * @property fixedExpenses Total amount for fixed budget expenses.
 * @property otherExpenses Total amount for variable or non-fixed budget expenses.
 */
data class BudgetTotals(
    val credits: Double,
    val debits: Double,
    val fixedExpenses: Double,
    val otherExpenses: Double
)