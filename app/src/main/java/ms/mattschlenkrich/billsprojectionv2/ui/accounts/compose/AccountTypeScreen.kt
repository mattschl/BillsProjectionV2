package ms.mattschlenkrich.billsprojectionv2.ui.accounts.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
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
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.AccountTypeItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountType

/**
 * Composable screen that displays a list of account types in a staggered grid.
 *
 * Dynamically calculates the number of grid columns based on device orientation and user column preferences.
 * Displays an empty state card when no account types are present, and provides a Floating Action Button to add a new account type.
 * Each item is rendered using [AccountTypeItem] with support for click, long-click, and custom info text retrieval.
 *
 * @param accountTypes The list of [AccountType] entries to display in the grid.
 * @param onAddClick Callback triggered when the add Floating Action Button is clicked.
 * @param onAccountTypeClick Callback triggered when an [AccountType] item is clicked.
 * @param onAccountTypeLongClick Callback triggered when an [AccountType] item is long-pressed.
 * @param getAccountTypeInfo Function providing formatted descriptive info text for a specific [AccountType].
 */
@Composable
fun AccountTypeListScreen(
    accountTypes: List<AccountType>,
    onAddClick: () -> Unit,
    onAccountTypeClick: (AccountType) -> Unit,
    onAccountTypeLongClick: (AccountType) -> Unit,
    getAccountTypeInfo: (AccountType) -> String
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
            contentSize = AccountTypeItemDefaults.CONTENT_SIZE,
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )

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
                    contentDescription = stringResource(R.string.title_add_account_type)
                )
            }
        }
    ) { paddingValues ->
        val spacing = LocalDensitySpacing.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (accountTypes.isEmpty()) {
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
                        text = stringResource(R.string.msg_no_account_types),
                        modifier = Modifier.padding(spacing.section),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(spacing.medium),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    verticalItemSpacing = spacing.cardVerticalSpacing
                ) {
                    items(accountTypes) { type ->
                        AccountTypeItem(
                            accountType = type,
                            onClick = { onAccountTypeClick(type) },
                            onLongClick = { onAccountTypeLongClick(type) },
                            infoText = getAccountTypeInfo(type)
                        )
                    }
                }
            }
        }
    }
}