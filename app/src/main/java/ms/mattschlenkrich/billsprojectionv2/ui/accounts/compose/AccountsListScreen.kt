package ms.mattschlenkrich.billsprojectionv2.ui.accounts.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.AccountListItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalVisualsFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption

/**
 * Composable screen that displays a searchable, multi-column list of accounts.
 *
 * Includes a search text field for filtering, dynamic staggered grid layout based on screen orientation
 * and user preferences, an empty state card when no matching accounts exist, a Floating Action Button
 * to add a new account, and an optional modal action bottom sheet.
 *
 * @param searchQuery Current search string entered to filter accounts.
 * @param onSearchQueryChange Callback triggered when the search query text changes.
 * @param accountsWithType List of [AccountWithType] items to display in the grid.
 * @param onAddAccountClick Callback triggered when the Floating Action Button to add an account is clicked.
 * @param onAccountClick Callback triggered when an account item card is clicked.
 * @param getAccountInfoText Lambda providing formatted summary or detail text for each account item.
 * @param showType Controls whether account type labels are displayed on item cards (defaults to `true`).
 * @param sheetTitle Title text displayed in the action bottom sheet.
 * @param sheetOptions List of [ActionOption] items to present in the action bottom sheet.
 * @param onSheetDismiss Callback triggered when the action bottom sheet is dismissed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsListScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    accountsWithType: List<AccountWithType>,
    onAddAccountClick: () -> Unit,
    onAccountClick: (AccountWithType) -> Unit,
    getAccountInfoText: (AccountWithType) -> String,
    showType: Boolean = true,
    sheetTitle: String = "",
    sheetOptions: List<ActionOption> = emptyList(),
    onSheetDismiss: () -> Unit = {},
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val columnPreference = androidx.compose.runtime.remember {
        ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager(context)
            .getSettings().columnPreference
    }
    val columnCount =
        ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper.calculateColumnCount(
            contentSize = AccountListItemDefaults.CONTENT_SIZE,
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )

    val vf = LocalVisualsFunctions.current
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
        modifier = Modifier.imePadding(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddAccountClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.title_add_account),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(ProjectFieldDefaults.iconSize())
                )
            }
        }
    ) { paddingValues ->
        val spacing = LocalDensitySpacing.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(spacing.medium)
        ) {
            ProjectTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = stringResource(R.string.action_search),
                placeholder = { Text(stringResource(R.string.label_enter_criteria)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.height(spacing.medium))

            Box(
                modifier = Modifier.weight(1f)
            ) {
                if (accountsWithType.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(spacing.section),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.msg_no_accounts),
                            modifier = Modifier.padding(spacing.section),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(columnCount),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = spacing.extraLarge),
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                        verticalItemSpacing = spacing.cardVerticalSpacing
                    ) {
                        items(accountsWithType) { account ->
                            AccountListItem(
                                accountWithType = account,
                                onClick = onAccountClick,
                                getAccountInfoText = getAccountInfoText,
                                showType = showType,
                                vf = vf
                            )
                        }
                    }
                }
            }
        }
    }
}