package ms.mattschlenkrich.billsprojectionv2.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ms.mattschlenkrich.billsprojectionv2.ui.accounts.AccountViewScreenWrapper
import ms.mattschlenkrich.billsprojectionv2.ui.budgetRules.BudgetRuleScreenWrapper
import ms.mattschlenkrich.billsprojectionv2.ui.budgetView.BudgetViewScreenWrapper
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.transactions.TransactionAnalysisScreenWrapper
import ms.mattschlenkrich.billsprojectionv2.ui.transactions.TransactionViewScreenWrapper

/**
 * A horizontal pager composable container enabling swipe navigation between the five primary app screens:
 * 1. Budget View ([BudgetViewScreenWrapper])
 * 2. Transactions ([TransactionViewScreenWrapper])
 * 3. Accounts ([AccountViewScreenWrapper])
 * 4. Transaction Analysis ([TransactionAnalysisScreenWrapper])
 * 5. Budget Rules ([BudgetRuleScreenWrapper])
 *
 * @param activity The host [MainActivity] instance.
 * @param navController The [NavHostControllerWrapper] managing screen navigation.
 * @param pagerState The [PagerState] controlling horizontal swiping and active page state.
 */
@Composable
fun MainPagerScreen(
    activity: MainActivity,
    navController: NavHostControllerWrapper,
    pagerState: PagerState,
) {
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        userScrollEnabled = true // Enable swiping
    ) { page ->
        when (page) {
            0 -> BudgetViewScreenWrapper(activity, navController.controller)
            1 -> TransactionViewScreenWrapper(activity, navController.controller)
            2 -> AccountViewScreenWrapper(activity, navController.controller)
            3 -> TransactionAnalysisScreenWrapper(activity, navController.controller)
            4 -> BudgetRuleScreenWrapper(activity, navController.controller)
        }
    }
}

/**
 * A wrapper data class for [androidx.navigation.NavHostController] used to prevent parameter signature conflicts.
 *
 * @property controller The underlying [androidx.navigation.NavHostController].
 */
data class NavHostControllerWrapper(val controller: androidx.navigation.NavHostController)