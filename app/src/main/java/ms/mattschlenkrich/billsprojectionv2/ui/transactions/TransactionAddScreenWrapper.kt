package ms.mattschlenkrich.billsprojectionv2.ui.transactions

import android.app.AlertDialog
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.REQUEST_FROM_ACCOUNT
import ms.mattschlenkrich.billsprojectionv2.common.REQUEST_TO_ACCOUNT
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_TRANSACTION_ADD
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.TransactionMessageHelper
import ms.mattschlenkrich.billsprojectionv2.common.viewmodel.MainViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.AccountUpdateViewModel
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen
import ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose.TransactionEditScreen

private const val TAG = SCREEN_TRANSACTION_ADD

/**
 * Stateful wrapper composable for [TransactionEditScreen] managing new transaction creation.
 *
 * Handles state restoration from cached [MainViewModel] selections (account picker, budget rule picker,
 * split transaction, and embedded calculator), field validations, confirmation dialogs via [TransactionMessageHelper],
 * and database execution via [AccountUpdateViewModel].
 *
 * @param mainActivity Host [MainActivity] providing ViewModel references and UI context.
 * @param navController [NavHostController] governing screen navigation and backstack pops.
 */
@Composable
fun TransactionAddScreenWrapper(
    mainActivity: MainActivity,
    navController: NavHostController,
) {
    val mainViewModel = mainActivity.mainViewModel
    val accountViewModel = mainActivity.accountViewModel
    val nf = LocalNumberFunctions.current
    val df = LocalDateFunctions.current
    val state = rememberTransactionEditState(nf, df)

    LaunchedEffect(Unit) {
        val cached = mainViewModel.getTransactionDetailed()
        if (cached != null) {
            state.updateFrom(cached, mainViewModel.getTransferNum())
            val ruleChanged =
                cached.budgetRule?.ruleId != cached.transaction?.transRuleId

            cached.toAccount?.let {
                val awt = accountViewModel.getAccountWithType(it.accountId)
                state.toAccountWithType = awt
                if (ruleChanged) {
                    awt?.accountType?.let { type ->
                        state.toPending = type.allowPending && type.tallyOwing
                    }
                }
            }
            cached.fromAccount?.let {
                val awt = accountViewModel.getAccountWithType(it.accountId)
                state.fromAccountWithType = awt
                if (ruleChanged) {
                    awt?.accountType?.let { type ->
                        state.fromPending = type.allowPending && type.tallyOwing
                    }
                }
            }

            val rule = cached.budgetRule
            if (state.toAccount == null && rule?.budToAccountId != 0L && rule != null) {
                val acc = accountViewModel.getAccount(rule.budToAccountId)
                state.toAccount = acc
                val awt = accountViewModel.getAccountWithType(acc.accountId)
                state.toAccountWithType = awt
                awt?.accountType?.let { type ->
                    state.toPending = type.allowPending && type.tallyOwing
                }
            }
            if (state.fromAccount == null && rule?.budFromAccountId != 0L && rule != null) {
                val acc = accountViewModel.getAccount(rule.budFromAccountId)
                state.fromAccount = acc
                val awt = accountViewModel.getAccountWithType(acc.accountId)
                state.fromAccountWithType = awt
                awt?.accountType?.let { type ->
                    state.fromPending = type.allowPending && type.tallyOwing
                }
            }
            mainViewModel.setRequestedAccount("")
            mainViewModel.setTransferNum(0.0)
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
        onSaveClick = {
            val valid = state.validate()
            val trans = state.toTransactions()

            if (state.dateError) {
                Toast.makeText(
                    mainActivity,
                    mainActivity.getString(R.string.msg_prompt_choose_date),
                    Toast.LENGTH_LONG
                ).show()
            } else if (state.descriptionError) {
                Toast.makeText(
                    mainActivity,
                    mainActivity.getString(R.string.msg_error_no_dest_account),
                    Toast.LENGTH_LONG
                ).show()
            } else if (state.fromAccountError) {
                Toast.makeText(
                    mainActivity,
                    mainActivity.getString(R.string.msg_error_no_source_account),
                    Toast.LENGTH_LONG
                ).show()
            } else if (state.amountError) {
                Toast.makeText(
                    mainActivity,
                    mainActivity.getString(R.string.msg_prompt_enter_trans_amount),
                    Toast.LENGTH_LONG
                ).show()
            } else if (valid) {
                val transactionDetailed = state.toTransactionDetailed()
                val display = TransactionMessageHelper.buildConfirmationMessage(
                    mainActivity, transactionDetailed, nf
                )

                AlertDialog.Builder(mainActivity)
                    .setTitle(mainActivity.getString(R.string.title_confirm_transaction))
                    .setMessage(display)
                    .setPositiveButton(mainActivity.getString(R.string.action_confirm)) { _, _ ->
                        mainActivity.lifecycleScope.launch {
                            mainActivity.accountUpdateViewModel.performTransaction(trans)
                            mainViewModel.removeCallingFragment(TAG)
                            mainViewModel.setTransactionDetailed(null)
                            mainViewModel.setBudgetRuleDetailed(null)
                            navController.popBackStack()
                        }
                    }
                    .setNegativeButton(mainActivity.getString(R.string.action_cancel), null)
                    .show()
            }
        },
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
            mainViewModel.addCallingFragment(TAG)
            mainViewModel.setTransactionDetailed(state.toTransactionDetailed())
            navController.navigate(Screen.TransactionSplit.route)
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