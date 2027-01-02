package ms.mattschlenkrich.billsprojectionv2.ui.transactions

import android.app.AlertDialog
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.REQUEST_FROM_ACCOUNT
import ms.mattschlenkrich.billsprojectionv2.common.REQUEST_TO_ACCOUNT
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_TRANSACTION_UPDATE
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.TransactionMessageHelper
import ms.mattschlenkrich.billsprojectionv2.common.viewmodel.MainViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.AccountUpdateViewModel
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen
import ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose.TransactionEditScreen

private const val TAG = SCREEN_TRANSACTION_UPDATE

/**
 * Stateful wrapper composable for [TransactionEditScreen] managing transaction updates and edits.
 *
 * Restores original transaction state ([MainViewModel.getOldTransaction]) and cached selections,
 * performs validation checks, prompts confirmation dialogs via [TransactionMessageHelper],
 * and persists updated transaction records via [AccountUpdateViewModel.updateTransaction].
 *
 * @param mainActivity Host [MainActivity] providing ViewModel references and UI context.
 * @param navController [NavHostController] governing screen navigation and backstack pops.
 */
@Composable
fun TransactionUpdateScreenWrapper(
    mainActivity: MainActivity,
    navController: NavHostController
) {
    val mainViewModel = mainActivity.mainViewModel
    val accountViewModel = mainActivity.accountViewModel
    val accountUpdateViewModel = mainActivity.accountUpdateViewModel

    val nf = LocalNumberFunctions.current
    val df = LocalDateFunctions.current
    val state = rememberTransactionEditState(nf, df)
    val coroutineScope = rememberCoroutineScope()

    fun updateTransaction() {
        val oldTrans = mainViewModel.getOldTransaction()?.transaction
        if (oldTrans != null) {
            coroutineScope.launch {
                accountUpdateViewModel.updateTransaction(
                    oldTrans, state.toTransactions()
                )
                mainViewModel.removeCallingFragment(TAG)
                mainViewModel.setOldTransaction(null)
                mainViewModel.setTransactionDetailed(null)
                navController.popBackStack()
            }
        }
    }

    fun confirmUpdateTransaction() {
        val transactionDetailed = state.toTransactionDetailed()
        val display = TransactionMessageHelper.buildConfirmationMessage(
            mainActivity, transactionDetailed, nf
        )

        AlertDialog.Builder(mainActivity)
            .setTitle(mainActivity.getString(R.string.title_confirm_transaction))
            .setMessage(display)
            .setPositiveButton(mainActivity.getString(R.string.action_confirm)) { _, _ ->
                updateTransaction()
            }
            .setNegativeButton(mainActivity.getString(R.string.action_cancel), null)
            .show()
    }

    fun updateWithoutBudget() {
        AlertDialog.Builder(mainActivity).apply {
            setMessage(
                mainActivity.getString(R.string.msg_no_budget_rule) + mainActivity.getString(R.string.msg_budget_rules_purpose)
            )
            setPositiveButton(mainActivity.getString(R.string.action_confirm)) { _, _ ->
                confirmUpdateTransaction()
            }
            setNegativeButton(mainActivity.getString(R.string.action_retry), null)
        }.create().show()
    }

    fun updateTransactionIfValid() {
        val valid = state.validate()

        if (state.dateError) {
            Toast.makeText(
                mainActivity,
                mainActivity.getString(R.string.label_error) + mainActivity.getString(R.string.msg_prompt_choose_date),
                Toast.LENGTH_LONG
            ).show()
            return
        }
        if (state.descriptionError) {
            Toast.makeText(
                mainActivity,
                mainActivity.getString(R.string.label_error) + mainActivity.getString(R.string.msg_prompt_enter_description),
                Toast.LENGTH_LONG
            ).show()
            return
        }
        if (state.toAccountError) {
            Toast.makeText(
                mainActivity,
                mainActivity.getString(R.string.label_error) + mainActivity.getString(R.string.msg_error_no_dest_account),
                Toast.LENGTH_LONG
            ).show()
            return
        }
        if (state.fromAccountError) {
            Toast.makeText(
                mainActivity,
                mainActivity.getString(R.string.label_error) + mainActivity.getString(R.string.msg_error_no_source_account),
                Toast.LENGTH_LONG
            ).show()
            return
        }
        if (state.amountError) {
            Toast.makeText(
                mainActivity,
                mainActivity.getString(R.string.label_error) + mainActivity.getString(R.string.msg_prompt_enter_trans_amount),
                Toast.LENGTH_LONG
            ).show()
            return
        }
        if (state.budgetRule == null) {
            updateWithoutBudget()
        } else if (valid) {
            confirmUpdateTransaction()
        }
    }

    LaunchedEffect(Unit) {
        if (mainViewModel.getOldTransaction() != null && mainViewModel.getTransactionDetailed() == null) {
            val transFull = mainViewModel.getOldTransaction() ?: return@LaunchedEffect
            state.updateFrom(
                TransactionDetailed(
                    transFull.transaction,
                    transFull.budgetRule,
                    transFull.toAccountAndType.account,
                    transFull.fromAccountAndType.account
                )
            )

            state.toAccountWithType =
                accountViewModel.getAccountWithType(transFull.transaction.transToAccountId)
            state.fromAccountWithType =
                accountViewModel.getAccountWithType(transFull.transaction.transFromAccountId)
        } else if (mainViewModel.getTransactionDetailed() != null) {
            val cached = mainViewModel.getTransactionDetailed() ?: return@LaunchedEffect
            state.updateFrom(cached, mainViewModel.getTransferNum())
            val ruleChanged =
                cached.budgetRule?.ruleId != cached.transaction?.transRuleId

            state.toAccount?.let {
                val awt = accountViewModel.getAccountWithType(it.accountId)
                state.toAccountWithType = awt
                if (ruleChanged) {
                    awt?.accountType?.let { type ->
                        state.toPending = type.allowPending && type.tallyOwing
                    }
                }
            }
            state.fromAccount?.let {
                val awt = accountViewModel.getAccountWithType(it.accountId)
                state.fromAccountWithType = awt
                if (ruleChanged) {
                    awt?.accountType?.let { type ->
                        state.fromPending = type.allowPending && type.tallyOwing
                    }
                }
            }
            mainViewModel.setRequestedAccount("")
            mainViewModel.setTransferNum(0.0)
        }

        if (mainViewModel.getUpdatingTransaction()) {
            mainViewModel.setUpdatingTransaction(false)
            updateTransactionIfValid()
        }
    }

    TransactionEditScreen(
        date = state.date,
        onDateChange = { state.date = it },
        description = state.description,
        onDescriptionChange = { state.description = it },
        note = state.note,
        onNoteChange = { state.note = it },
        amount = state.amount,
        onAmountChange = { state.amount = it },
        toAccount = state.toAccount,
        fromAccount = state.fromAccount,
        budgetRule = state.budgetRule,
        toPending = state.toPending,
        onToPendingChange = { state.toPending = it },
        fromPending = state.fromPending,
        onFromPendingChange = { state.fromPending = it },
        allowToPending = state.toAccountWithType?.accountType?.allowPending == true,
        allowFromPending = state.fromAccountWithType?.accountType?.allowPending == true,
        descriptionError = state.descriptionError,
        amountError = state.amountError,
        toAccountError = state.toAccountError,
        fromAccountError = state.fromAccountError,
        onSaveClick = { updateTransactionIfValid() },
        onChooseBudgetRule = {
            mainViewModel.addCallingFragment(TAG)
            mainViewModel.setTransactionDetailed(state.toTransactionDetailed())
            navController.navigate(Screen.BudgetRuleChoose.route)
        },
        onChooseFromAccount = {
            mainViewModel.addCallingFragment(TAG)
            mainViewModel.setRequestedAccount(REQUEST_FROM_ACCOUNT)
            mainViewModel.setTransactionDetailed(state.toTransactionDetailed())
            navController.navigate(Screen.AccountChoose.route)
        },
        onChooseToAccount = {
            mainViewModel.addCallingFragment(TAG)
            mainViewModel.setRequestedAccount(REQUEST_TO_ACCOUNT)
            mainViewModel.setTransactionDetailed(state.toTransactionDetailed())
            navController.navigate(Screen.AccountChoose.route)
        },
        onSplitClick = {
            mainViewModel.setSplitTransactionDetailed(null)
            mainViewModel.setTransferNum(0.0)
            mainViewModel.setUpdatingTransaction(true)
            if (state.fromAccount != null && nf.getDoubleFromDollars(state.amount) > 2.0) {
                mainViewModel.addCallingFragment(TAG)
                mainViewModel.setTransactionDetailed(state.toTransactionDetailed())
                navController.navigate(Screen.TransactionSplit.route)
            }
        },
        onGotoCalculator = {
            mainViewModel.setTransferNum(nf.getDoubleFromDollars(state.amount))
            mainViewModel.setTransactionDetailed(state.toTransactionDetailed())
            navController.navigate(Screen.Calculator.route)
        },
        isSplitEnabled = state.fromAccount != null && nf.getDoubleFromDollars(state.amount) > 2.0,
        splitButtonText = stringResource(R.string.action_split)
    )
}