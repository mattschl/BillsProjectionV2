package ms.mattschlenkrich.billsprojectionv2.ui.budgetRules

import android.app.AlertDialog
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.ANSWER_OK
import ms.mattschlenkrich.billsprojectionv2.common.SCREEN_BUDGET_RULE_UPDATE
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItem
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItemDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRuleDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.BudgetItemViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.BudgetRuleViewModel
import ms.mattschlenkrich.billsprojectionv2.ui.budgetRules.compose.BudgetRuleScreen
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption
import ms.mattschlenkrich.billsprojectionv2.ui.components.BudgetItemDisplay
import ms.mattschlenkrich.billsprojectionv2.ui.components.ManagedActionBottomSheet
import ms.mattschlenkrich.billsprojectionv2.ui.components.rememberActionSheetState
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen

private const val TAG = SCREEN_BUDGET_RULE_UPDATE

/**
 * Stateful composable wrapper screen for editing an existing [BudgetRule] and viewing its projected budget items.
 *
 * Connects [BudgetRuleScreen] with [MainActivity]'s ViewModels ([BudgetRuleViewModel], [BudgetItemViewModel]).
 * Manages reactive state initialization via [rememberBudgetRuleEditState], calculates average suggested amounts,
 * observes associated [BudgetItem] projections, renders FABs for saving changes and opening rule action options
 * (adding transactions, creating scheduled items, and viewing analysis), validates fields (blank/duplicate name,
 * dates, source/target accounts, amounts), warns about unsaved changes via [BudgetRuleActionHelper], displays pending
 * budget item summaries, and handles rule deletion.
 *
 * @param mainActivity The parent [MainActivity] providing access to ViewModels and coroutine scopes.
 * @param navController The [NavController] handling screen navigation and backstack routing.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetRuleUpdateScreenWrapper(
    mainActivity: MainActivity,
    navController: NavController,
) {
    val mainViewModel = mainActivity.mainViewModel
    val budgetRuleViewModel = mainActivity.budgetRuleViewModel
    val budgetItemViewModel = mainActivity.budgetItemViewModel
    val nf = LocalNumberFunctions.current
    val df = LocalDateFunctions.current
    val scope = rememberCoroutineScope()
    val actionSheetState = rememberActionSheetState()
    val state = rememberBudgetRuleEditState(nf, df)

    var suggestedAmountState by remember { mutableStateOf<Double?>(null) }

    var budgetNameList by remember { mutableStateOf<List<String>?>(null) }

    val detailedCached = mainViewModel.getBudgetRuleDetailed()

    val budgetItems by remember(state.ruleId) {
        budgetItemViewModel.getBudgetItems(state.ruleId)
    }.observeAsState(emptyList())

    val transferNum = mainViewModel.getTransferNum()
    LaunchedEffect(transferNum) {
        if (transferNum != null && transferNum != 0.0) {
            state.amount = nf.displayDollars(transferNum)
            mainViewModel.setTransferNum(0.0)
        }
    }

    LaunchedEffect(detailedCached) {
        if (budgetNameList == null) {
            scope.launch(Dispatchers.IO) {
                budgetNameList = budgetRuleViewModel.getBudgetRuleNameList()
            }
        }

        if (detailedCached != null) {
            val rule = detailedCached.budgetRule
            if (rule != null && (!state.isInitialized || state.ruleId != rule.ruleId)) {
                state.updateFrom(rule, mainViewModel.getTransferNum())
                mainViewModel.setTransferNum(0.0)

                // Calculate suggested amount
                scope.launch(Dispatchers.IO) {
                    suggestedAmountState = budgetRuleViewModel.calculateSuggestedAmount(
                        rule,
                        mainActivity.transactionViewModel,
                    )
                }
            }
        }
    }

    fun getCurrentBudgetRuleForSaving(): BudgetRule {
        val detailed = mainViewModel.getBudgetRuleDetailed()
        return state.toBudgetRule(
            detailed?.toAccount?.accountId ?: 0L,
            detailed?.fromAccount?.accountId ?: 0L
        )
    }

    fun getBudgetRuleDetailed(): BudgetRuleDetailed {
        return state.toBudgetRuleDetailed(mainViewModel.getBudgetRuleDetailed())
    }

    fun updateBudgetRule() {
        val newRule = getCurrentBudgetRuleForSaving()
        val updateTime = df.getCurrentTimeAsString()
        budgetRuleViewModel.updateBudgetRule(newRule)
        budgetItemViewModel.updateBudgetItemsForRule(
            newRule.ruleId,
            newRule.budgetRuleName,
            newRule.budToAccountId,
            newRule.budFromAccountId,
            newRule.budgetAmount,
            newRule.budFixedAmount,
            newRule.budIsAutoPay,
            updateTime
        )
        scope.launch(Dispatchers.IO) {
            val stopDate = java.time.LocalDate.now().plusMonths(3).toString()
            ms.mattschlenkrich.billsprojectionv2.common.projections.UpdateBudgetPredictions(
                mainActivity
            ).updatePredictions(stopDate)
        }
        mainViewModel.setBudgetRuleDetailed(getBudgetRuleDetailed())
    }

    fun validateBudgetRule(): String {
        val newName = state.name.trim()
        if (newName.isBlank()) {
            return mainActivity.getString(R.string.msg_prompt_enter_name)
        }
        val detailed = mainViewModel.getBudgetRuleDetailed()
        val originalName = detailed?.budgetRule?.budgetRuleName?.trim() ?: ""
        budgetNameList?.let { list ->
            for (existingName in list) {
                val trimmedExisting = existingName.trim()
                if (trimmedExisting.equals(newName, ignoreCase = true) &&
                    !trimmedExisting.equals(originalName, ignoreCase = true)
                ) {
                    return mainActivity.getString(R.string.msg_error_budget_rule_exists)
                }
            }
        }
        if (detailed?.toAccount == null) {
            return mainActivity.getString(R.string.msg_error_no_dest_account)
        }
        if (detailed.fromAccount == null) {
            return mainActivity.getString(R.string.msg_error_no_source_account)
        }
        if (state.amount.isEmpty()) {
            return mainActivity.getString(R.string.msg_prompt_enter_amount)
        }
        if (!df.isValidDate(state.startDate, allowZero = true)) {
            return mainActivity.getString(R.string.msg_prompt_choose_date)
        }
        if (!df.isValidDate(state.endDate, allowZero = true)) {
            return mainActivity.getString(R.string.msg_prompt_choose_date)
        }
        return ANSWER_OK
    }

    fun gotoCallingFragment() {
        mainViewModel.removeCallingFragment(TAG)
        mainViewModel.setBudgetRuleDetailed(null)
        navController.popBackStack()
    }

    fun updateBudgetRuleIfValid() {
        val message = validateBudgetRule()
        if (message == ANSWER_OK) {
            updateBudgetRule()
            gotoCallingFragment()
        } else {
            Toast.makeText(
                mainActivity,
                mainActivity.getString(R.string.label_error) + message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun deleteBudgeRule() {
        val detailed = mainViewModel.getBudgetRuleDetailed()
        val rId = detailed?.budgetRule?.ruleId ?: state.ruleId
        if (rId != 0L) {
            budgetRuleViewModel.deleteBudgetRule(rId, df.getCurrentTimeAsString())
        }
    }

    fun confirmDeleteBudgetRule() {
        AlertDialog.Builder(mainActivity).apply {
            setTitle(mainActivity.getString(R.string.title_delete_budget_rule))
            setMessage(mainActivity.getString(R.string.prompt_delete_budget_rule))
            setPositiveButton(mainActivity.getString(R.string.action_delete)) { _, _ ->
                deleteBudgeRule()
                gotoCallingFragment()
            }
            setNegativeButton(mainActivity.getString(R.string.action_cancel), null)
        }.create().show()
    }

    fun createTransactionDetailed(detailed: BudgetRuleDetailed): TransactionDetailed? {
        val rule = detailed.budgetRule ?: return null
        return TransactionDetailed(
            null,
            rule,
            toAccount = detailed.toAccount,
            fromAccount = detailed.fromAccount,
        )
    }

    fun addNewTransaction() {
        val detailed = mainViewModel.getBudgetRuleDetailed() ?: return
        val transDetailed = createTransactionDetailed(detailed) ?: return
        mainViewModel.setTransactionDetailed(transDetailed)
        mainViewModel.addCallingFragment(TAG)
        navController.navigate(Screen.TransactionAdd.route)
    }

    suspend fun createBudgetItemDetailed(detailed: BudgetRuleDetailed): BudgetItemDetailed? {
        val rule = detailed.budgetRule ?: return null
        val toAcc = detailed.toAccount ?: return null
        val fromAcc = detailed.fromAccount ?: return null

        var curPayday: String
        withContext(Dispatchers.IO) {
            val payDays = budgetItemViewModel.getPayDaysActive()
            curPayday = payDays.firstOrNull() ?: df.getCurrentDateAsString()
        }
        val tempBudgetItem = BudgetItem(
            rule.ruleId,
            biProjectedDate = df.getCurrentDateAsString(),
            biActualDate = df.getCurrentDateAsString(),
            biPayDay = curPayday,
            biBudgetName = state.name,
            biIsPayDayItem = false,
            biToAccountId = toAcc.accountId,
            biFromAccountId = fromAcc.accountId,
            biProjectedAmount = rule.budgetAmount,
            biIsPending = true,
            biIsFixed = state.isFixed,
            biIsAutomatic = state.isAuto,
            biManuallyEntered = true,
            biIsCompleted = false,
            biIsCancelled = false,
            biIsDeleted = false,
            biUpdateTime = df.getCurrentTimeAsString(),
            biLocked = true,
        )
        return BudgetItemDetailed(
            tempBudgetItem,
            rule,
            toAcc,
            fromAcc
        )
    }

    fun createNewBudgetItem() {
        scope.launch {
            val detailed = mainViewModel.getBudgetRuleDetailed() ?: return@launch
            val budgetDetailed = createBudgetItemDetailed(detailed) ?: return@launch
            mainViewModel.setBudgetItemDetailed(budgetDetailed)
            mainViewModel.addCallingFragment(TAG)
            navController.navigate(Screen.BudgetItemAdd.route)
        }
    }

    fun gotoAnalysis() {
        mainViewModel.setBudgetRuleDetailed(getBudgetRuleDetailed())
        mainViewModel.addCallingFragment(TAG)
        navController.navigate(Screen.Analysis.route)
    }

    fun chooseOptions() {
        val detailed = mainViewModel.getBudgetRuleDetailed() ?: return
        val rule = detailed.budgetRule ?: return
        val [title, options] = BudgetRuleActionHelper.getRuleOptions(
            mainActivity,
            rule.budgetRuleName,
            onAddTransaction = { addNewTransaction() },
            onCreateBudgetItem = { createNewBudgetItem() },
            onGotoAnalysis = { gotoAnalysis() }
        )
        actionSheetState.show(title, options)
    }

    fun chooseAddOptionsOrUpdateBudgetRuleToContinue() {
        val curBudgetRule = getCurrentBudgetRuleForSaving()
        val detailed = mainViewModel.getBudgetRuleDetailed()
        val cachedBudgetRule = detailed?.budgetRule

        if (BudgetRuleActionHelper.isRuleUnchanged(curBudgetRule, cachedBudgetRule)) {
            chooseOptions()
        } else {
            BudgetRuleActionHelper.showUnsavedWarningDialog(mainActivity) {
                val message = validateBudgetRule()
                if (message == ANSWER_OK) {
                    updateBudgetRule()
                    chooseOptions()
                } else {
                    Toast.makeText(
                        mainActivity,
                        mainActivity.getString(R.string.label_error) + message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    fun chooseAccount(requestedAccount: String) {
        mainViewModel.addCallingFragment(TAG)
        mainViewModel.setBudgetRuleDetailed(getBudgetRuleDetailed())
        mainViewModel.setRequestedAccount(requestedAccount)
        navController.navigate(Screen.AccountChoose.route)
    }

    fun gotoBudgetItem(item: BudgetItemDetailed) {
        mainViewModel.addCallingFragment(TAG)
        mainViewModel.setBudgetItemDetailed(item)
        navController.navigate(Screen.BudgetItemUpdate.route)
    }

    fun gotoCalculator() {
        mainViewModel.setTransferNum(
            nf.getDoubleFromDollars(
                state.amount.ifBlank {
                    mainActivity.getString(R.string.val_zero_double)
                },
            )
        )
        mainViewModel.setBudgetRuleDetailed(getBudgetRuleDetailed())
        navController.navigate(Screen.Calculator.route)
    }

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
        toAccount = detailedCached?.toAccount,
        fromAccount = detailedCached?.fromAccount,
        onChooseAccount = { chooseAccount(it) },
        onGotoCalculator = { gotoCalculator() },
        suggestedAmount = suggestedAmountState,
        floatingActionButton = {
            val spacing = LocalDensitySpacing.current
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.extraLarge)
            ) {
                FloatingActionButton(
                    onClick = { chooseAddOptionsOrUpdateBudgetRuleToContinue() },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Options",
                        modifier = Modifier.size(ProjectFieldDefaults.iconSize())
                    )
                }

                FloatingActionButton(
                    onClick = { updateBudgetRuleIfValid() },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        Icons.Default.Done,
                        contentDescription = "Update",
                        modifier = Modifier.size(ProjectFieldDefaults.iconSize())
                    )
                }
            }
        },
        bottomContent = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { confirmDeleteBudgetRule() }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        modifier = Modifier.size(ProjectFieldDefaults.iconSize())
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            val pendingItems =
                budgetItems.filter { it.budgetItem?.biIsPending == true }
            if (pendingItems.isNotEmpty()) {
                val pendingTotal =
                    pendingItems.sumOf { it.budgetItem?.biProjectedAmount ?: 0.0 }
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.3f
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.label_pending),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = nf.displayDollars(pendingTotal) + " (${pendingItems.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            Text(
                text = stringResource(R.string.label_projected_date),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            budgetItems.forEach { item ->
                val budgetItem = item.budgetItem
                if (budgetItem != null) {
                    BudgetItemDisplay(
                        budgetItemDetailed = item,
                        isCredit = item.toAccount?.accountId == detailedCached?.toAccount?.accountId,
                        onClick = {
                            actionSheetState.show(
                                mainActivity.getString(R.string.prompt_goto_budget_item) + " ${
                                    df.getDisplayDate(budgetItem.biActualDate)
                                }?",
                                listOf(
                                    ActionOption(
                                        mainActivity.getString(R.string.action_yes),
                                        Icons.Default.PlayArrow
                                    ) {
                                        gotoBudgetItem(item)
                                    }
                                )
                            )
                        },
                        onLongClick = {}
                    )
                }
            }
        },
        sheetTitle = actionSheetState.title,
        sheetOptions = actionSheetState.options,
        onSheetDismiss = {
            actionSheetState.dismiss()
        },
    )
    ManagedActionBottomSheet(actionSheetState)
}