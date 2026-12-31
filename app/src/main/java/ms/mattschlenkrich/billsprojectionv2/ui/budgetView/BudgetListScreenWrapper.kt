package ms.mattschlenkrich.billsprojectionv2.ui.budgetView

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.navigation.NavHostController
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_BUDGET_LIST
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRuleDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.BudgetRuleViewModel
import ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose.BudgetSummaryScreen
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption
import ms.mattschlenkrich.billsprojectionv2.ui.components.ManagedActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.rememberActionSheetState
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen

private const val TAG = SCREEN_BUDGET_LIST

/**
 * Stateful composable wrapper screen for viewing categorized budget rule lists (Monthly, Occasional, Annual) and summary statistics.
 *
 * Observes categorized budget rule records from [BudgetRuleViewModel] for current date projections and presents them via [BudgetSummaryScreen].
 * Provides an interactive action bottom sheet ([ManagedActionBottomSheet]) when a rule is clicked to view/edit the rule, soft delete it,
 * or navigate to its analysis summary.
 *
 * @param mainActivity The parent [MainActivity] providing access to ViewModels and state management.
 * @param navController The [NavHostController] handling screen navigation and routing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetListScreenWrapper(
    mainActivity: MainActivity,
    navController: NavHostController
) {
    val mainViewModel = mainActivity.mainViewModel
    val budgetRuleViewModel = mainActivity.budgetRuleViewModel
    val df = LocalDateFunctions.current
    val actionSheetState = rememberActionSheetState()

    val budgetDate = df.getCurrentDateAsString()
    val monthlyRules by budgetRuleViewModel.getBudgetRulesCompleteMonthly(budgetDate)
        .observeAsState(emptyList())
    val occasionalRules by budgetRuleViewModel.getBudgetRulesCompletedOccasional(budgetDate)
        .observeAsState(emptyList())
    val annualRules by budgetRuleViewModel.getBudgetRulesCompletedAnnually(budgetDate)
        .observeAsState(emptyList())

    BudgetSummaryScreen(
        monthlyRules = monthlyRules,
        occasionalRules = occasionalRules,
        annualRules = annualRules,
        onRuleClick = { curRule ->
            actionSheetState.show(
                "${mainActivity.getString(R.string.title_choose_action_for)} ${(curRule.budgetRule?.budgetRuleName ?: "")}",
                listOf(
                    ActionOption(
                        mainActivity.getString(R.string.action_view_edit_rule),
                        Icons.Default.Edit
                    ) {
                        val budgetRule = BudgetRuleDetailed(
                            curRule.budgetRule,
                            curRule.toAccount?.account,
                            curRule.fromAccount?.account
                        )
                        mainViewModel.setBudgetRuleDetailed(budgetRule)
                        mainViewModel.setCallingFragments(TAG)
                        navController.navigate(Screen.BudgetRuleUpdate.route)
                    },
                    ActionOption(
                        mainActivity.getString(R.string.action_delete_budget_rule),
                        Icons.Default.Delete
                    ) {
                        curRule.budgetRule?.let {
                            budgetRuleViewModel.deleteBudgetRule(
                                it.ruleId, df.getCurrentTimeAsString()
                            )
                        }
                    },
                    ActionOption(
                        mainActivity.getString(R.string.action_view_rule_summary),
                        Icons.Default.History
                    ) {
                        mainViewModel.addCallingFragment(TAG)
                        mainViewModel.setBudgetRuleDetailed(
                            BudgetRuleDetailed(
                                curRule.budgetRule,
                                curRule.toAccount?.account,
                                curRule.fromAccount?.account
                            )
                        )
                        mainViewModel.setAccountWithType(null)
                        navController.navigate(Screen.Analysis.route)
                    }
                )
            )
        },
        sheetTitle = actionSheetState.title,
        sheetOptions = actionSheetState.options,
        onSheetDismiss = {
            actionSheetState.dismiss()
        }
    )
    ManagedActionBottomSheet(actionSheetState)
}