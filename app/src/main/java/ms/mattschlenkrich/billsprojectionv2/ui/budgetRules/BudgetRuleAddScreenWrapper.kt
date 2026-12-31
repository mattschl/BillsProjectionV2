package ms.mattschlenkrich.billsprojectionv2.ui.budgetRules

import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.ANSWER_OK
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_BUDGET_RULE_ADD
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRuleDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.BudgetRuleViewModel
import ms.mattschlenkrich.billsprojectionv2.ui.budgetRules.compose.BudgetRuleScreen
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen

private const val TAG = SCREEN_BUDGET_RULE_ADD

/**
 * Stateful composable wrapper screen for creating and adding a new [BudgetRule].
 *
 * Connects [BudgetRuleScreen] with [MainActivity]'s ViewModels. Manages reactive form state via [rememberBudgetRuleEditState],
 * restores cached state when returning from account selection or calculator calculations, performs input validation (checking for
 * blank/duplicate names, invalid dates, missing source/destination accounts, and amounts), and persists the new [BudgetRule] to the
 * database using [BudgetRuleViewModel].
 *
 * @param mainActivity The parent [MainActivity] providing access to ViewModels and coroutine scopes.
 * @param navController The [NavController] handling screen navigation and backstack routing.
 */
@Composable
fun BudgetRuleAddScreenWrapper(
    mainActivity: MainActivity,
    navController: NavController
) {
    val mainViewModel = mainActivity.mainViewModel
    val budgetRuleViewModel = mainActivity.budgetRuleViewModel
    val nf = LocalNumberFunctions.current
    val df = LocalDateFunctions.current
    val scope = rememberCoroutineScope()
    val state = rememberBudgetRuleEditState(nf, df)

    var budgetNameList by remember { mutableStateOf<List<String>>(emptyList()) }

    val transferNum = mainViewModel.getTransferNum()
    LaunchedEffect(transferNum) {
        if (transferNum != null && transferNum != 0.0) {
            state.amount = nf.displayDollars(transferNum)
            mainViewModel.setTransferNum(0.0)
        }
    }

    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) {
            budgetNameList = budgetRuleViewModel.getBudgetRuleNameList()
        }

        val cached = mainViewModel.getBudgetRuleDetailed()
        if (cached != null) {
            val rule = cached.budgetRule
            if (rule != null) {
                state.updateFrom(rule, mainViewModel.getTransferNum())
                mainViewModel.setTransferNum(0.0)
            }
        } else {
            state.startDate = df.getCurrentDateAsString()
            state.endDate = df.getCurrentDateAsString()
            state.amount = nf.displayDollars(0.0)
        }
    }

    fun getCurrentBudgetRuleForSave(): BudgetRule {
        val cached = mainViewModel.getBudgetRuleDetailed()
        return state.toBudgetRule(
            cached?.toAccount?.accountId ?: 0L,
            cached?.fromAccount?.accountId ?: 0L
        )
    }

    fun getBudgetRuleDetailed(): BudgetRuleDetailed {
        return state.toBudgetRuleDetailed(mainViewModel.getBudgetRuleDetailed())
    }

    fun validateBudgetRule(): String {
        val name = state.name.trim()
        if (name.isBlank()) return mainActivity.getString(R.string.msg_prompt_enter_name)
        if (budgetNameList.contains(name)) return mainActivity.getString(R.string.msg_error_budget_rule_exists)
        if (!df.isValidDate(
                state.startDate,
                allowZero = true
            )
        ) return mainActivity.getString(R.string.msg_prompt_choose_date)
        if (!df.isValidDate(
                state.endDate,
                allowZero = true
            )
        ) return mainActivity.getString(R.string.msg_prompt_choose_date)

        val cached = mainViewModel.getBudgetRuleDetailed()
        if (cached?.toAccount == null) return mainActivity.getString(R.string.msg_error_no_dest_account)
        if (cached.fromAccount == null) return mainActivity.getString(R.string.msg_error_no_source_account)
        if (state.amount.isEmpty()) return mainActivity.getString(R.string.msg_prompt_enter_amount)
        return ANSWER_OK
    }

    fun saveBudgetRuleIfValid() {
        val message = validateBudgetRule()
        if (message == ANSWER_OK) {
            budgetRuleViewModel.insertBudgetRule(getCurrentBudgetRuleForSave())
            mainViewModel.setBudgetRuleDetailed(null)
            mainViewModel.removeCallingFragment(TAG)
            navController.popBackStack()
        } else {
            Toast.makeText(
                mainActivity,
                mainActivity.getString(R.string.label_error) + message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun chooseAccount(requestedAccount: String) {
        mainViewModel.addCallingFragment(TAG)
        mainViewModel.setRequestedAccount(requestedAccount)
        mainViewModel.setBudgetRuleDetailed(getBudgetRuleDetailed())
        navController.navigate(Screen.AccountChoose.route)
    }

    fun gotoCalculator() {
        mainViewModel.setTransferNum(nf.getDoubleFromDollars(state.amount))
        mainViewModel.setBudgetRuleDetailed(getBudgetRuleDetailed())
        navController.navigate(Screen.Calculator.route)
    }

    val cached = mainViewModel.getBudgetRuleDetailed()

    BudgetRuleScreen(
        name = state.name,
        onNameChange = { state.name = it },
        amount = state.amount,
        onAmountChange = { state.amount = it },
        isFixed = state.isFixed,
        onIsFixedChange = { state.isFixed = it },
        isPayDay = state.isPayDay,
        onIsPayDayChange = { state.isPayDay = it },
        isAuto = state.isAuto,
        onIsAutoChange = { state.isAuto = it },
        startDate = state.startDate,
        onStartDateChange = { state.startDate = it },
        endDate = state.endDate,
        onEndDateChange = { state.endDate = it },
        frequencyType = state.frequencyType,
        onFrequencyTypeChange = { state.frequencyType = it },
        frequencyCount = state.frequencyCount,
        onFrequencyCountChange = { state.frequencyCount = it },
        dayOfWeek = state.dayOfWeek,
        onDayOfWeekChange = { state.dayOfWeek = it },
        leadDays = state.leadDays,
        onLeadDaysChange = { state.leadDays = it },
        toAccount = cached?.toAccount,
        fromAccount = cached?.fromAccount,
        onChooseAccount = { chooseAccount(it) },
        onGotoCalculator = { gotoCalculator() },
        suggestedAmount = null,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { saveBudgetRuleIfValid() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    Icons.Default.Save,
                    contentDescription = "Save"
                )
            }
        }
    )
}