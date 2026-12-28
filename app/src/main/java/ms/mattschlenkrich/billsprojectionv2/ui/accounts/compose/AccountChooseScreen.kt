package ms.mattschlenkrich.billsprojectionv2.ui.accounts.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.AccountChooseItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalVisualsFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * Composable screen that displays a searchable grid of accounts.
 *
 * Provides a search text field to filter accounts, a staggered vertical grid layout
 * calculated dynamically based on screen orientation and user display preferences,
 * an empty state card when no matching accounts are found, and a floating action button
 * to create a new account.
 *
 * @param searchQuery The current search string used to filter the accounts list.
 * @param onSearchQueryChange Callback triggered when the search query text changes.
 * @param accountsWithType List of [AccountWithType] items to be displayed in the grid.
 * @param onAccountClick Callback triggered when an account card item is clicked.
 * @param onAddAccountClick Callback triggered when the floating action button to add a new account is clicked.
 */
@Composable
fun AccountChooseScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    accountsWithType: List<AccountWithType>,
    onAccountClick: (AccountWithType) -> Unit,
    onAddAccountClick: () -> Unit,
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
            contentSize = AccountChooseItemDefaults.CONTENT_SIZE,
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )

    val vf = LocalVisualsFunctions.current
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                        horizontalArrangement = Arrangement.spacedBy(spacing.small),
                        verticalItemSpacing = spacing.cardVerticalSpacing
                    ) {
                        items(accountsWithType) { account ->
                            AccountChooseItem(
                                accountWithType = account,
                                onClick = onAccountClick,
                                vf = vf
                            )
                        }
                    }
                }
            }
        }
    }
}