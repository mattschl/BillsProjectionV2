package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption

/**
 * Main transaction history screen composable displaying a searchable list of financial transactions.
 *
 * Integrates search input filtering ([ProjectTextField]), selected transaction sum display header,
 * empty state fallback ([TransactionViewEmptyState]), staggered grid transaction list ([TransactionViewList]),
 * action bottom sheet context menu ([ActionBottomSheet]), and a FloatingActionButton to create new transactions.
 *
 * @param transactionList Filtered list of [TransactionDetailed] records to display.
 * @param searchQuery Current text string entered into the search input field.
 * @param onSearchQueryChange Callback invoked when search query text changes.
 * @param onAddClick Callback invoked when tapping the FloatingActionButton to record a new transaction.
 * @param onTransactionClick Callback invoked when clicking a transaction item.
 * @param onTransactionLongClick Callback invoked when long-pressing a transaction item.
 * @param selectedItems Set of transaction primary key IDs currently selected for batch operations.
 * @param selectedSum Total sum of amounts across all currently selected transactions.
 * @param sheetTitle Header title string displayed in the action bottom sheet.
 * @param sheetOptions List of [ActionOption] items for the action bottom sheet.
 * @param onSheetDismiss Callback invoked when dismissing the action bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionViewScreen(
    transactionList: List<TransactionDetailed>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onTransactionClick: (TransactionDetailed) -> Unit,
    onTransactionLongClick: (TransactionDetailed) -> Unit = {},
    selectedItems: Set<Long> = emptySet(),
    selectedSum: Double = 0.0,
    sheetTitle: String = "",
    sheetOptions: List<ActionOption> = emptyList(),
    onSheetDismiss: () -> Unit = {},
) {
    val nf = ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions.current
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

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
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.action_add)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ProjectTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = stringResource(R.string.action_search),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                singleLine = true
            )

            if (selectedItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${stringResource(R.string.label_selected_colon)} ${
                            nf.displayDollars(
                                selectedSum
                            )
                        }",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                HorizontalDivider()
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (transactionList.isEmpty()) {
                    TransactionViewEmptyState()
                } else {
                    TransactionViewList(
                        transactions = transactionList,
                        onTransactionClick = onTransactionClick,
                        onTransactionLongClick = onTransactionLongClick,
                        selectedItems = selectedItems
                    )
                }
            }
        }
    }
}