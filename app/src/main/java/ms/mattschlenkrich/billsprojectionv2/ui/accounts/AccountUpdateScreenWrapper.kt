package ms.mattschlenkrich.billsprojectionv2.ui.accounts

import android.app.AlertDialog
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.ANSWER_OK
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_ACCOUNT_UPDATE
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.TransactionMessageHelper
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.Transactions
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.AccountUpdateViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.AccountViewModel
import ms.mattschlenkrich.billsprojectionv2.ui.accounts.compose.AccountEditScreen
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption
import ms.mattschlenkrich.billsprojectionv2.ui.components.ManagedActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.rememberActionSheetState
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen

private const val TAG = SCREEN_ACCOUNT_UPDATE

/**
 * Stateful composable wrapper screen for editing an existing [Account] and managing its transaction history.
 *
 * Connects [AccountEditScreen] with [MainActivity]'s ViewModels ([AccountViewModel], [AccountUpdateViewModel], etc.).
 * Manages state initialization, live balance updates, account type picker and calculator navigation transfers, input
 * validation via [AccountActionHelper], rename confirmation dialogs, and database updates. Also provides an interactive
 * action bottom sheet ([ManagedActionBottomSheet]) for transaction history items to edit, complete, view rules, or delete transactions.
 *
 * @param mainActivity The parent [MainActivity] providing access to ViewModels, coroutine scopes, and context/resource helpers.
 * @param navController The [NavHostController] handling screen navigation and backstack routing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountUpdateScreenWrapper(
    mainActivity: MainActivity,
    navController: NavHostController,
) {
    val mainViewModel = mainActivity.mainViewModel
    val accountViewModel = mainActivity.accountViewModel
    val transactionViewModel = mainActivity.transactionViewModel
    val budgetRuleViewModel = mainActivity.budgetRuleViewModel
    val nf = LocalNumberFunctions.current
    val df = LocalDateFunctions.current
    val actionSheetState = rememberActionSheetState()
    val state = rememberAccountEditState(nf, df)

    val currentAwt = mainViewModel.getAccountWithType()
    val accountNames by accountViewModel.getAccountNameList().observeAsState(emptyList())

    val accountId = currentAwt?.account?.accountId ?: 0L

    val history by transactionViewModel.getActiveTransactionByAccount(accountId)
        .observeAsState(emptyList())

    val liveAccountWithType by accountViewModel.getAccountWithTypeLive(accountId)
        .observeAsState()

    LaunchedEffect(liveAccountWithType) {
        liveAccountWithType?.let { awt ->
            if (awt.accountType?.keepTotals == true) {
                state.balance = nf.displayDollars(awt.account.accountBalance)
            } else if (awt.accountType?.tallyOwing == true) {
                state.owing = nf.displayDollars(awt.account.accountOwing)
            }
        }
    }

    LaunchedEffect(currentAwt) {
        mainViewModel.setTransferNum(0.0)
        state.updateFrom(
            currentAwt,
            mainViewModel.getTransferNum(),
            mainViewModel.getReturnTo()
        )
    }

    fun getUpdatedAccount(): Account? {
        val currentAwt = mainViewModel.getAccountWithType() ?: return null
        return state.toAccount(
            currentAwt.account.accountId,
            currentAwt.accountType?.typeId ?: 0L
        )
    }

    fun completePendingTransactions(transactionDetailed: TransactionDetailed) {
        val transaction = transactionDetailed.transaction ?: return
        mainActivity.lifecycleScope.launch(Dispatchers.Main) {
            val newTransaction = Transactions(
                transaction.transId,
                transaction.transDate,
                transaction.transName,
                transaction.transNote,
                transaction.transRuleId,
                transaction.transToAccountId,
                transToAccountPending = false,
                transaction.transFromAccountId,
                transFromAccountPending = false,
                transaction.transAmount,
                transaction.transIsDeleted,
                df.getCurrentTimeAsString()
            )
            mainActivity.lifecycleScope.launch {
                mainActivity.accountUpdateViewModel.updateTransaction(
                    transaction, newTransaction
                )
            }
        }
    }

    fun confirmCompletePendingTransactions(transactionDetailed: TransactionDetailed) {
        val display = TransactionMessageHelper.buildPendingCompletionMessage(
            mainActivity, transactionDetailed, nf
        )

        AlertDialog.Builder(mainActivity)
            .setTitle(mainActivity.getString(R.string.title_confirm_complete_transaction))
            .setMessage(display)
            .setPositiveButton(mainActivity.getString(R.string.action_confirm)) { _, _ ->
                completePendingTransactions(transactionDetailed)
            }
            .setNegativeButton(mainActivity.getString(R.string.action_cancel), null).show()
    }

    fun deleteTransaction(transaction: Transactions) {
        mainActivity.lifecycleScope.launch {
            mainActivity.accountUpdateViewModel.deleteTransaction(transaction)
        }
    }

    fun confirmDeleteTransaction(transactionDetailed: TransactionDetailed) {
        val transaction = transactionDetailed.transaction ?: return
        AlertDialog.Builder(mainActivity).setTitle(
            "${mainActivity.getString(R.string.prompt_delete_confirm)}${transaction.transName}"
        ).setPositiveButton(mainActivity.getString(R.string.action_delete)) { _, _ ->
            deleteTransaction(transaction)
        }.setNegativeButton(mainActivity.getString(R.string.action_cancel), null).show()
    }

    fun showTransactionOptions(transactionDetailed: TransactionDetailed) {
        val transaction = transactionDetailed.transaction ?: return
        val display = TransactionMessageHelper.buildPendingCompletionMessage(
            mainActivity, transactionDetailed, nf
        )

        val options = mutableListOf(
            ActionOption(
                mainActivity.getString(R.string.action_edit_transaction),
                Icons.Default.Edit
            ) {
                mainViewModel.setCallingFragments(TAG)
                mainViewModel.setTransactionDetailed(transactionDetailed)
                mainActivity.lifecycleScope.launch(Dispatchers.IO) {
                    val oldTransactionFull = transactionViewModel.getTransactionFull(
                        transaction.transId,
                        transaction.transToAccountId,
                        transaction.transFromAccountId
                    )
                    mainViewModel.setOldTransaction(oldTransactionFull)
                    withContext(Dispatchers.Main) {
                        navController.navigate(Screen.TransactionUpdate.route)
                    }
                }
            },
            ActionOption(display, Icons.Default.Check) {
                confirmCompletePendingTransactions(transactionDetailed)
            },
            ActionOption(
                mainActivity.getString(R.string.action_go_to_rules),
                Icons.AutoMirrored.Filled.Rule
            ) {
                mainViewModel.setCallingFragments(TAG)
                budgetRuleViewModel.getBudgetRuleFullLive(
                    transaction.transRuleId
                ).observe(mainActivity) { bRuleDetailed ->
                    mainViewModel.setBudgetRuleDetailed(bRuleDetailed)
                    mainViewModel.addCallingFragment(TAG)
                    navController.navigate(Screen.BudgetRuleUpdate.route)
                }
            },
            ActionOption(
                mainActivity.getString(R.string.action_delete_transaction),
                Icons.Default.Delete
            ) {
                confirmDeleteTransaction(transactionDetailed)
            }
        )

        actionSheetState.show(
            "${mainActivity.getString(R.string.title_choose_action_for)}${transaction.transName}",
            options
        )
    }

    AccountEditScreen(
        name = state.name,
        onNameChange = { state.name = it },
        handle = state.handle,
        onHandleChange = { state.handle = it },
        accountType = currentAwt?.accountType,
        onAccountTypeClick = {
            mainViewModel.addCallingFragment(TAG)
            val updatedAccount = getUpdatedAccount()
            val currentAwt = mainViewModel.getAccountWithType()
            if ((updatedAccount != null) && (currentAwt != null)) {
                mainViewModel.setAccountWithType(
                    AccountWithType(
                        updatedAccount,
                        currentAwt.accountType
                    )
                )
            }
            navController.navigate(Screen.AccountTypes.route)
        },
        accountTypeDetails = "",
        balance = state.balance,
        onBalanceChange = { state.balance = it },
        onBalanceIconClick = {
            mainViewModel.setTransferNum(nf.getDoubleFromDollars(state.balance.ifBlank {
                mainActivity.getString(
                    R.string.val_zero_double
                )
            }))
            val updatedAccount = getUpdatedAccount()
            val currentAwt = mainViewModel.getAccountWithType()
            if (updatedAccount != null && currentAwt != null) {
                mainViewModel.setAccountWithType(
                    AccountWithType(
                        updatedAccount,
                        currentAwt.accountType
                    )
                )
            }
            navController.navigate(Screen.Calculator.route)
        },
        owing = state.owing,
        onOwingChange = { state.owing = it },
        onOwingIconClick = {
            mainViewModel.setTransferNum(nf.getDoubleFromDollars(state.owing.ifBlank {
                mainActivity.getString(
                    R.string.val_zero_double
                )
            }))
            val updatedAccount = getUpdatedAccount()
            val currentAwt = mainViewModel.getAccountWithType()
            if (updatedAccount != null && currentAwt != null) {
                mainViewModel.setAccountWithType(
                    AccountWithType(
                        updatedAccount,
                        currentAwt.accountType
                    )
                )
            }
            navController.navigate(Screen.Calculator.route)
        },
        budgeted = state.budgeted,
        onBudgetedChange = { state.budgeted = it },
        onBudgetedIconClick = {
            mainViewModel.setTransferNum(nf.getDoubleFromDollars(state.budgeted.ifBlank {
                mainActivity.getString(
                    R.string.val_zero_double
                )
            }))
            val updatedAccount = getUpdatedAccount()
            val currentAwt = mainViewModel.getAccountWithType()
            if (updatedAccount != null && currentAwt != null) {
                mainViewModel.setAccountWithType(
                    AccountWithType(
                        updatedAccount,
                        currentAwt.accountType
                    )
                )
            }
            navController.navigate(Screen.Calculator.route)
        },
        limit = state.limit,
        onLimitChange = { state.limit = it },
        accountId = accountId,
        history = history,
        onHistoryItemClick = { showTransactionOptions(it) },
        onSaveClick = {
            val answer = AccountActionHelper.validateAccountUpdate(
                mainActivity,
                state.name,
                accountNames,
                mainViewModel.getAccountWithType()
            )

            if (answer == ANSWER_OK) {
                val accountWithType = mainViewModel.getAccountWithType() ?: return@AccountEditScreen
                val updatedAccount = getUpdatedAccount() ?: return@AccountEditScreen
                if (state.name.trim() == accountWithType.account.accountName.trim()) {
                    accountViewModel.updateAccount(updatedAccount)
                    mainViewModel.removeCallingFragment(TAG)
                    mainViewModel.setAccountWithType(null)
                    navController.popBackStack()
                } else {
                    AccountActionHelper.showRenameAccountDialog(mainActivity) {
                        accountViewModel.updateAccount(updatedAccount)
                        mainViewModel.removeCallingFragment(TAG)
                        mainViewModel.setAccountWithType(null)
                        navController.popBackStack()
                    }
                }
            } else {
                Toast.makeText(
                    mainActivity,
                    mainActivity.getString(R.string.label_error) + answer,
                    Toast.LENGTH_LONG
                ).show()
            }
        },
        sheetTitle = actionSheetState.title,
        sheetOptions = actionSheetState.options,
        onSheetDismiss = {
            actionSheetState.dismiss()
        }
    )
    ManagedActionBottomSheet(actionSheetState)
}