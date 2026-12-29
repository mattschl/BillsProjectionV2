package ms.mattschlenkrich.billsprojectionv2.ui.budgetRules.compose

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
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.BudgetRuleChooseItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRuleDetailed
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * Composable screen that displays a searchable grid of budget rules for user selection.
 *
 * Provides a search text field to filter budget rules, dynamically calculates staggered vertical grid column counts
 * based on screen orientation and user column display preferences, renders an empty state card when no matching budget
 * rules are found, and includes a Floating Action Button to create a new budget rule.
 *
 * @param searchQuery The current text filter string applied to the budget rules search.
 * @param onSearchQueryChange Callback triggered when the search text is edited.
 * @param budgetRulesDetailed The list of [BudgetRuleDetailed] entries to display in the grid.
 * @param onBudgetRuleClick Callback triggered when a budget rule item is clicked.
 * @param onAddBudgetRule Callback triggered when the add budget rule Floating Action Button is clicked.
 */
@Composable
fun BudgetRuleChooseScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    budgetRulesDetailed: List<BudgetRuleDetailed>,
    onBudgetRuleClick: (BudgetRuleDetailed) -> Unit,
    onAddBudgetRule: () -> Unit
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
            contentSize = BudgetRuleChooseItemDefaults.CONTENT_SIZE,
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.imePadding(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddBudgetRule,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.action_add_budget_rule),
                    tint = MaterialTheme.colorScheme.onPrimary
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
                if (budgetRulesDetailed.isEmpty()) {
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
                            text = stringResource(R.string.msg_no_budget_rules),
                            modifier = Modifier.padding(spacing.section),
                            style = MaterialTheme.typography.titleLarge,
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
                        items(budgetRulesDetailed) { budgetRuleDetailed ->
                            BudgetRuleChooseItem(
                                budgetRuleDetailed = budgetRuleDetailed,
                                onClick = { onBudgetRuleClick(budgetRuleDetailed) }
                            )
                        }
                    }
                }
            }
        }
    }
}