package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.TransactionHistoryItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed

/**
 * A staggered grid list composable component rendering detailed transaction history items.
 *
 * Dynamically calculates column count using [ColumnSettingsHelper] based on device orientation and column preferences,
 * rendering [TransactionHistoryItem] components with support for click events, long-click haptics, and multi-selection state.
 *
 * @param transactions List of [TransactionDetailed] models to render.
 * @param onTransactionClick Callback invoked when tapping a transaction item.
 * @param onTransactionLongClick Callback invoked when long-pressing a transaction item.
 * @param selectedItems Set of transaction primary key IDs currently selected.
 */
@Composable
fun TransactionViewList(
    transactions: List<TransactionDetailed>,
    onTransactionClick: (TransactionDetailed) -> Unit,
    onTransactionLongClick: (TransactionDetailed) -> Unit = {},
    selectedItems: Set<Long> = emptySet(),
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
    val haptic = LocalHapticFeedback.current
    val spacing = LocalDensitySpacing.current

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(columnCount),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = spacing.extraLarge),
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalItemSpacing = spacing.cardVerticalSpacing
    ) {
        items(
            transactions,
            key = { it.transaction?.transId ?: it.hashCode() }
        ) { transactionDetailed ->
            TransactionHistoryItem(
                transactionDetailed = transactionDetailed,
                onClick = onTransactionClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTransactionLongClick(transactionDetailed)
                },
                isSelected = selectedItems.contains(transactionDetailed.transaction?.transId)
            )
        }
    }
}