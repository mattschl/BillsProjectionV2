package ms.mattschlenkrich.billsprojectionv2.ui.budgetView

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.ANSWER_OK
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_BUDGET_ITEM_ADD
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItem
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItemDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.BudgetItemViewModel
import ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose.BudgetItemScreen
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen

private const val TAG = SCREEN_BUDGET_ITEM_ADD

/**
 * Stateful composable wrapper screen for creating and adding a new scheduled [BudgetItem].
 *
 * Connects [BudgetItemScreen] with [MainActivity]'s ViewModels. Manages reactive form states, restores cached
 * state when returning from rule selection ([Screen.BudgetRuleChoose]), account selection ([Screen.AccountChoose]),
 * or calculator transfers ([Screen.Calculator]), observes active payday date options from [BudgetItemViewModel],
 * performs field validation, and persists the new budget item to the database.
 *
 * @param mainActivity The parent [MainActivity] providing access to ViewModels and state management.
 * @param navController The [NavController] handling screen navigation and backstack routing.
 */
@Composable
fun BudgetItemAddScreenWrapper(
    mainActivity: MainActivity,
    navController: NavController,
) {
    val mainViewModel = mainActivity.mainViewModel
    val budgetItemViewModel = mainActivity.budgetItemViewModel
    val nf = LocalNumberFunctions.current
    val df = LocalDateFunctions.current

    val dateState = remember { mutableStateOf("") }
    val nameState = remember { mutableStateOf("") }
    val payDayState = remember { mutableStateOf("") }
    val amountState = remember { mutableStateOf("") }
    val isFixedState = remember { mutableStateOf(value = false) }
    val isPayDayItemState = remember { mutableStateOf(value = false) }
    val isAutoState = remember { mutableStateOf(value = false) }
    val isLockedState = remember { mutableStateOf(value = true) }

    val payDays by budgetItemViewModel.getPayDays().observeAsState(emptyList())
    val budgetItemDetailedCached = mainViewModel.getBudgetItemDetailed()

    LaunchedEffect(budgetItemDetailedCached) {
        if (budgetItemDetailedCached != null) {
            val item = budgetItemDetailedCached.budgetItem
            val rule = budgetItemDetailedCached.budgetRule
            val ruleChanged = (rule != null) && (rule.ruleId != item?.biRuleId)

            dateState.value =
                item?.biProjectedDate?.ifEmpty { df.getCurrentDateAsString() }
                    ?: df.getCurrentDateAsString()

            if (ruleChanged || item?.biBudgetName.isNullOrBlank()) {
                nameState.value = rule?.budgetRuleName ?: ""
                amountState.value = nf.displayDollars(
                    (mainViewModel.getTransferNum() ?: 0.0).let {
                        if (it != 0.0) it else rule?.budgetAmount ?: 0.0
                    }
                )
                isFixedState.value = rule?.budFixedAmount ?: false
                isPayDayItemState.value = rule?.budIsPayDay ?: false
                isAutoState.value = rule?.budIsAutoPay ?: false
            } else {
                nameState.value = item.biBudgetName
                amountState.value = nf.displayDollars(
                    (mainViewModel.getTransferNum() ?: 0.0).let {
                        if (it != 0.0) it else item.biProjectedAmount
                    }
                )
                isFixedState.value = item.biIsFixed
                isPayDayItemState.value = item.biIsPayDayItem
                isAutoState.value = item.biIsAutomatic
            }

            payDayState.value = item?.biPayDay ?: mainViewModel.getReturnToPayDay() ?: ""
            isLockedState.value = item?.biLocked ?: true
            mainViewModel.setTransferNum(0.0)
        } else {
            dateState.value = df.getCurrentDateAsString()
            amountState.value = nf.displayDollars(0.0)
            payDayState.value = mainViewModel.getReturnToPayDay() ?: ""
        }
    }

    fun getCurrentBudgetItemForSaving(): BudgetItem {
        val cached = mainViewModel.getBudgetItemDetailed()
        return BudgetItem(
            cached?.budgetRule?.ruleId ?: nf.generateId(),
            dateState.value,
            dateState.value,
            payDayState.value,
            nameState.value,
            isPayDayItemState.value,
            cached?.toAccount?.accountId ?: 0L,
            cached?.fromAccount?.accountId ?: 0L,
            nf.getDoubleFromDollars(amountState.value),
            biIsPending = false,
            biIsFixed = isFixedState.value,
            biIsAutomatic = isAutoState.value,
            biManuallyEntered = true,
            biIsCompleted = false,
            biIsCancelled = false,
            biIsDeleted = false,
            biUpdateTime = df.getCurrentTimeAsString(),
            biLocked = true,
        )
    }

    fun getCurrentBudgetItemDetailed(): BudgetItemDetailed {
        val cached = mainViewModel.getBudgetItemDetailed()
        return BudgetItemDetailed(
            getCurrentBudgetItemForSaving(),
            cached?.budgetRule,
            cached?.toAccount,
            cached?.fromAccount
        )
    }

    fun validateBudgetItem(): String {
        if (!df.isValidDate(dateState.value)) return mainActivity.getString(R.string.msg_prompt_choose_date)
        if (nameState.value.isBlank()) return mainActivity.getString(R.string.msg_prompt_enter_description)
        val cached = mainViewModel.getBudgetItemDetailed()
        if (cached?.toAccount == null) return mainActivity.getString(R.string.msg_error_no_dest_account)
        if (cached.fromAccount == null) return mainActivity.getString(R.string.msg_error_no_source_account)
        if (amountState.value.isEmpty()) return mainActivity.getString(R.string.msg_prompt_enter_amount)
        return ANSWER_OK
    }

    fun gotoCallingFragment() {
        mainViewModel.setBudgetItemDetailed(null)
        mainViewModel.removeCallingFragment(TAG)
        navController.popBackStack()
    }

    fun saveBudgetItemIfValid() {
        val error = validateBudgetItem()
        if (error == ANSWER_OK) {
            budgetItemViewModel.insertBudgetItem(getCurrentBudgetItemForSaving())
            gotoCallingFragment()
        } else {
            Toast.makeText(
                mainActivity,
                mainActivity.getString(R.string.label_error) + error,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun chooseBudgetRule() {
        mainViewModel.addCallingFragment(TAG)
        mainViewModel.setBudgetItemDetailed(getCurrentBudgetItemDetailed())
        navController.navigate(Screen.BudgetRuleChoose.route)
    }

    fun chooseAccount(requestedAccount: String) {
        mainViewModel.addCallingFragment(TAG)
        mainViewModel.setRequestedAccount(requestedAccount)
        mainViewModel.setBudgetItemDetailed(getCurrentBudgetItemDetailed())
        navController.navigate(Screen.AccountChoose.route)
    }

    fun gotoCalculator() {
        mainViewModel.setTransferNum(nf.getDoubleFromDollars(amountState.value))
        mainViewModel.setBudgetItemDetailed(getCurrentBudgetItemDetailed())
        navController.navigate(Screen.Calculator.route)
    }

    BudgetItemScreen(
        date = dateState.value,
        onDateChange = { dateState.value = it },
        name = nameState.value,
        onNameChange = { nameState.value = it },
        payDay = payDayState.value,
        onPayDayChange = { payDayState.value = it },
        amount = amountState.value,
        onAmountChange = { amountState.value = it },
        isFixed = isFixedState.value,
        onIsFixedChange = { isFixedState.value = it },
        isPayDayItem = isPayDayItemState.value,
        onIsPayDayItemChange = { isPayDayItemState.value = it },
        isAuto = isAutoState.value,
        onIsAutoChange = { isAutoState.value = it },
        isLocked = isLockedState.value,
        onIsLockedChange = { isLockedState.value = it },
        budgetItemDetailed = budgetItemDetailedCached,
        payDays = payDays,
        onSaveClick = { saveBudgetItemIfValid() },
        onChooseBudgetRule = { chooseBudgetRule() },
        onChooseAccount = { chooseAccount(it) },
        onGotoCalculator = { gotoCalculator() }
    )
}