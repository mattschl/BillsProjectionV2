package ms.mattschlenkrich.billsprojectionv2.ui.accounts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import ms.mattschlenkrich.billsprojectionv2.common.REQUEST_FROM_ACCOUNT
import ms.mattschlenkrich.billsprojectionv2.common.REQUEST_TO_ACCOUNT
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_ACCOUNT_CHOOSE
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_BUDGET_ITEM_ADD
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_BUDGET_ITEM_UPDATE
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_BUDGET_RULE_ADD
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_BUDGET_RULE_UPDATE
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_TRANSACTION_ADD
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_TRANSACTION_ANALYSIS
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_TRANSACTION_PERFORM
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_TRANSACTION_SPLIT
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_TRANSACTION_UPDATE
import ms.mattschlenkrich.billsprojectionv2.common.viewmodel.MainViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.AccountViewModel
import ms.mattschlenkrich.billsprojectionv2.ui.accounts.compose.AccountChooseScreen
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen

private const val TAG = SCREEN_ACCOUNT_CHOOSE

/**
 * Stateful composable wrapper that manages account selection for caller screens.
 *
 * Observes accounts (ordered budget-first) from [AccountViewModel] matching an active search query,
 * presents them via [AccountChooseScreen], and handles account selection by dispatching the chosen
 * [AccountWithType] to the appropriate calling feature flow (such as transaction creation/editing,
 * budget rules, budget items, split transactions, or transaction analysis) based on calling fragment tags.
 *
 * @param mainActivity The parent [MainActivity] providing access to ViewModels and state management.
 * @param navController The [NavController] used for backstack navigation and routing to account creation.
 */
@Composable
fun AccountChooseScreenWrapper(
    mainActivity: MainActivity,
    navController: NavController,
) {
    val mainViewModel = mainActivity.mainViewModel
    val accountViewModel = mainActivity.accountViewModel

    var searchQuery by remember { mutableStateOf("") }
    val accountsWithType by if (searchQuery.isEmpty()) {
        accountViewModel.getAccountsWithTypeBudgetFirst().observeAsState(emptyList())
    } else {
        accountViewModel.searchAccountsWithTypeBudgetFirst("%$searchQuery%")
            .observeAsState(emptyList())
    }

    AccountChooseScreen(
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        accountsWithType = accountsWithType,
        onAccountClick = { curAccount ->
            val callingFragments = mainViewModel.getCallingFragments() ?: ""
            val callerTags = callingFragments.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() && it != TAG }
            val lastCaller = callerTags.lastOrNull() ?: ""

            when (lastCaller) {
                SCREEN_TRANSACTION_ADD,
                SCREEN_TRANSACTION_PERFORM,
                SCREEN_TRANSACTION_UPDATE -> {
                    populateTransactionDetailed(mainActivity, curAccount)
                }

                SCREEN_BUDGET_RULE_ADD,
                SCREEN_BUDGET_RULE_UPDATE -> {
                    populateBudgetRuleDetailed(mainActivity, curAccount)
                }

                SCREEN_BUDGET_ITEM_ADD,
                SCREEN_BUDGET_ITEM_UPDATE -> {
                    populateBudgetItemDetailed(mainActivity, curAccount)
                }

                SCREEN_TRANSACTION_SPLIT -> {
                    populateSplitTransaction(mainActivity, curAccount)
                }

                SCREEN_TRANSACTION_ANALYSIS -> {
                    mainViewModel.setAccountWithType(curAccount)
                }
            }
            navController.popBackStack()
        },
        onAddAccountClick = {
            mainViewModel.addCallingFragment(TAG)
            mainViewModel.setAccountWithType(null)
            navController.navigate(Screen.AccountAdd.route)
        },
    )
}

/**
 * Updates the split transaction model in [MainViewModel] with the selected account.
 *
 * @param mainActivity The [MainActivity] holding the shared [MainViewModel].
 * @param curAccount The selected [AccountWithType] to assign as either `toAccount` or `fromAccount`.
 */
private fun populateSplitTransaction(mainActivity: MainActivity, curAccount: AccountWithType) {
    val mainViewModel = mainActivity.mainViewModel
    val splitTrans = mainViewModel.getSplitTransactionDetailed() ?: return
    val requestedAccount = mainViewModel.getRequestedAccount()
    val isToAccount = requestedAccount == REQUEST_TO_ACCOUNT
    val isFromAccount = requestedAccount == REQUEST_FROM_ACCOUNT

    val accountType = curAccount.accountType
    val updatedTransaction = splitTrans.transaction?.copy(
        transToAccountPending = if (isToAccount) ((accountType?.allowPending == true) && accountType.tallyOwing)
        else splitTrans.transaction.transToAccountPending,
        transFromAccountPending = if (isFromAccount) ((accountType?.allowPending == true) && accountType.tallyOwing)
        else splitTrans.transaction.transFromAccountPending
    )
    val splitTransactionDetailed = splitTrans.copy(
        transaction = updatedTransaction,
        toAccount = if (isToAccount) curAccount.account else splitTrans.toAccount,
        fromAccount = if (isFromAccount) curAccount.account else splitTrans.fromAccount,
    )
    mainViewModel.setSplitTransactionDetailed(splitTransactionDetailed)
}

/**
 * Updates the detailed transaction model in [MainViewModel] with the selected account.
 *
 * @param mainActivity The [MainActivity] holding the shared [MainViewModel].
 * @param curAccount The selected [AccountWithType] to assign as either `toAccount` or `fromAccount`.
 */
private fun populateTransactionDetailed(mainActivity: MainActivity, curAccount: AccountWithType) {
    val mainViewModel = mainActivity.mainViewModel
    val tempTrans = mainViewModel.getTransactionDetailed() ?: return
    val requestedAccount = mainViewModel.getRequestedAccount()
    val isToAccount = requestedAccount == REQUEST_TO_ACCOUNT
    val isFromAccount = requestedAccount == REQUEST_FROM_ACCOUNT

    val accountType = curAccount.accountType
    val updatedTransaction = tempTrans.transaction?.copy(
        transToAccountPending = if (isToAccount) (accountType?.allowPending == true && accountType.tallyOwing)
        else tempTrans.transaction.transToAccountPending,
        transFromAccountPending = if (isFromAccount) (accountType?.allowPending == true && accountType.tallyOwing)
        else tempTrans.transaction.transFromAccountPending
    )

    val transactionDetailed = tempTrans.copy(
        transaction = updatedTransaction,
        toAccount = if (isToAccount) curAccount.account else tempTrans.toAccount,
        fromAccount = if (isFromAccount) curAccount.account else tempTrans.fromAccount,
    )
    mainViewModel.setTransactionDetailed(transactionDetailed)
}

/**
 * Updates the budget item detailed model in [MainViewModel] with the selected account.
 *
 * @param mainActivity The [MainActivity] holding the shared [MainViewModel].
 * @param curAccount The selected [AccountWithType] to assign as either `toAccount` or `fromAccount`.
 */
private fun populateBudgetItemDetailed(mainActivity: MainActivity, curAccount: AccountWithType) {
    val mainViewModel = mainActivity.mainViewModel
    val tempBudgetItem = mainViewModel.getBudgetItemDetailed() ?: return
    val isToAccount = mainViewModel.getRequestedAccount() == REQUEST_TO_ACCOUNT
    mainViewModel.setBudgetItemDetailed(
        tempBudgetItem.copy(
            toAccount = if (isToAccount) curAccount.account else tempBudgetItem.toAccount,
            fromAccount = if (!isToAccount) curAccount.account else tempBudgetItem.fromAccount,
        )
    )
}

/**
 * Updates the budget rule detailed model in [MainViewModel] with the selected account.
 *
 * @param mainActivity The [MainActivity] holding the shared [MainViewModel].
 * @param curAccount The selected [AccountWithType] to assign as either `toAccount` or `fromAccount`.
 */
private fun populateBudgetRuleDetailed(mainActivity: MainActivity, curAccount: AccountWithType) {
    val mainViewModel = mainActivity.mainViewModel
    val tempBudgetRule = mainViewModel.getBudgetRuleDetailed() ?: return
    val isToAccount = mainViewModel.getRequestedAccount() == REQUEST_TO_ACCOUNT
    mainViewModel.setBudgetRuleDetailed(
        tempBudgetRule.copy(
            toAccount = if (isToAccount) curAccount.account else tempBudgetRule.toAccount,
            fromAccount = if (!isToAccount) curAccount.account else tempBudgetRule.fromAccount,
        )
    )
}