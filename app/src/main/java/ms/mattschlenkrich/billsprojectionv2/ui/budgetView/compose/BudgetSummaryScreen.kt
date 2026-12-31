package ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.BudgetListItemDefaults
import ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRuleComplete
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption

/**
 * Composable screen that displays categorized, expandable sections for monthly, occasional, and annual budget rules.
 *
 * Renders expandable section headers ([BudgetSectionHeader]), section financial summary cards ([BudgetSummary]), and adaptive
 * single-column or multi-column grids of rule items ([BudgetListItem]). Supports displaying an interactive [ActionBottomSheet]
 * when action options are provided.
 *
 * @param monthlyRules List of [BudgetRuleComplete] entries for regular monthly budget rules.
 * @param occasionalRules List of [BudgetRuleComplete] entries for occasional budget rules.
 * @param annualRules List of [BudgetRuleComplete] entries for annual budget rules.
 * @param onRuleClick Callback triggered when a budget rule item is clicked.
 * @param sheetTitle Title text displayed in the optional action bottom sheet.
 * @param sheetOptions List of [ActionOption] items for the action bottom sheet.
 * @param onSheetDismiss Callback triggered when the action bottom sheet is dismissed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetSummaryScreen(
    monthlyRules: List<BudgetRuleComplete>,
    occasionalRules: List<BudgetRuleComplete>,
    annualRules: List<BudgetRuleComplete>,
    onRuleClick: (BudgetRuleComplete) -> Unit,
    sheetTitle: String = "",
    sheetOptions: List<ActionOption> = emptyList(),
    onSheetDismiss: () -> Unit = {}
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val columnPreference = remember { SettingsManager(context).getSettings().columnPreference }

    val monthlyColumnCount = ColumnSettingsHelper.calculateColumnCount(
        contentSize = BudgetListItemDefaults.CONTENT_SIZE,
        columnPreference = columnPreference,
        isLandscape = isLandscape
    )
    val occasionalColumnCount = ColumnSettingsHelper.calculateColumnCount(
        contentSize = BudgetListItemDefaults.CONTENT_SIZE,
        columnPreference = columnPreference,
        isLandscape = isLandscape
    )
    val annualColumnCount = ColumnSettingsHelper.calculateColumnCount(
        contentSize = BudgetListItemDefaults.CONTENT_SIZE,
        columnPreference = columnPreference,
        isLandscape = isLandscape
    )

    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

    if (sheetOptions.isNotEmpty()) {
        ActionBottomSheet(
            title = sheetTitle,
            options = sheetOptions,
            sheetState = sheetState,
            onDismissRequest = onSheetDismiss
        )
    }

    var monthlyExpanded by remember { mutableStateOf(false) }
    var occasionalExpanded by remember { mutableStateOf(false) }
    var annualExpanded by remember { mutableStateOf(false) }

    val spacing = LocalDensitySpacing.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(spacing.medium)
    ) {
        item {
            BudgetSectionHeader(
                title = stringResource(R.string.label_regular_monthly_budget),
                isExpanded = monthlyExpanded,
                onToggle = { monthlyExpanded = !monthlyExpanded }
            )
        }
        if (monthlyExpanded) {
            item {
                BudgetSummary(monthlyRules, type = "monthly")
            }
            if (monthlyColumnCount > 1) {
                items(monthlyRules.chunked(monthlyColumnCount)) { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        for (i in 0 until monthlyColumnCount) {
                            if (i < chunk.size) {
                                Box(modifier = Modifier.weight(1f)) {
                                    BudgetListItem(curRule = chunk[i], onRuleClick = onRuleClick)
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                items(monthlyRules) { rule ->
                    BudgetListItem(
                        curRule = rule,
                        onRuleClick = onRuleClick,
                    )
                }
            }
        }

        item {
            BudgetSectionHeader(
                title = stringResource(R.string.label_occasional_budget),
                isExpanded = occasionalExpanded,
                onToggle = { occasionalExpanded = !occasionalExpanded }
            )
        }
        if (occasionalExpanded) {
            item {
                BudgetSummary(occasionalRules, type = "occasional")
            }
            if (occasionalColumnCount > 1) {
                items(occasionalRules.chunked(occasionalColumnCount)) { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        for (i in 0 until occasionalColumnCount) {
                            if (i < chunk.size) {
                                Box(modifier = Modifier.weight(1f)) {
                                    BudgetListItem(curRule = chunk[i], onRuleClick = onRuleClick)
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                items(occasionalRules) { rule ->
                    BudgetListItem(
                        curRule = rule,
                        onRuleClick = onRuleClick,
                    )
                }
            }
        }

        item {
            BudgetSectionHeader(
                title = stringResource(R.string.label_annual_budget),
                isExpanded = annualExpanded,
                onToggle = { annualExpanded = !annualExpanded }
            )
        }
        if (annualExpanded) {
            item {
                BudgetSummary(annualRules, type = "annual")
            }
            if (annualColumnCount > 1) {
                items(annualRules.chunked(annualColumnCount)) { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        for (i in 0 until annualColumnCount) {
                            if (i < chunk.size) {
                                Box(modifier = Modifier.weight(1f)) {
                                    BudgetListItem(
                                        curRule = chunk[i],
                                        showFullDetails = true,
                                        onRuleClick = onRuleClick,
                                    )
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                items(annualRules) { rule ->
                    BudgetListItem(
                        curRule = rule,
                        showFullDetails = true,
                        onRuleClick = onRuleClick,
                    )
                }
            }
        }
    }
}