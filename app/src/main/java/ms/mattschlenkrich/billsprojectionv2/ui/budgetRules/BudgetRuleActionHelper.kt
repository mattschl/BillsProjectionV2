package ms.mattschlenkrich.billsprojectionv2.ui.budgetRules

import android.app.AlertDialog
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption

/**
 * Helper object providing action options generation, state comparison, and UI dialog utilities for budget rules.
 */
object BudgetRuleActionHelper {

    /**
     * Constructs a pair containing a sheet title and a list of [ActionOption] items for a given budget rule.
     *
     * @param context The [Context] used to resolve localized string resources.
     * @param ruleName The name of the target budget rule.
     * @param onAddTransaction Callback executed when selecting the action to create a transaction from the rule.
     * @param onCreateBudgetItem Callback executed when selecting the action to create a scheduled budget item.
     * @param onGotoAnalysis Callback executed when selecting the action to view the rule summary/analysis.
     * @return A [Pair] containing the formatted title string and the list of available [ActionOption] items.
     */
    fun getRuleOptions(
        context: Context,
        ruleName: String,
        onAddTransaction: () -> Unit,
        onCreateBudgetItem: () -> Unit,
        onGotoAnalysis: () -> Unit,
    ): Pair<String, List<ActionOption>> {
        val title = "${context.getString(R.string.title_choose_action_for)} $ruleName"
        val options = listOf(
            ActionOption(
                context.getString(R.string.action_add_transaction_from_rule),
                Icons.Default.Add,
            ) { onAddTransaction() },
            ActionOption(
                context.getString(R.string.action_create_scheduled_item),
                Icons.Default.Add,
            ) { onCreateBudgetItem() },
            ActionOption(
                context.getString(R.string.action_view_rule_summary),
                Icons.Default.History,
            ) { onGotoAnalysis() },
        )
        return title to options
    }

    /**
     * Determines whether a budget rule's field values are unchanged compared to a cached reference rule.
     *
     * @param currentRule The current [BudgetRule] instance to evaluate.
     * @param cachedRule The baseline cached [BudgetRule] instance, or `null`.
     * @return `true` if `cachedRule` is non-null and all scheduling, account, and property fields match `currentRule`; `false` otherwise.
     */
    fun isRuleUnchanged(
        currentRule: BudgetRule,
        cachedRule: BudgetRule?,
    ): Boolean {
        return cachedRule != null && (currentRule.budgetRuleName == cachedRule.budgetRuleName) &&
                (currentRule.budToAccountId == cachedRule.budToAccountId) &&
                (currentRule.budFromAccountId == cachedRule.budFromAccountId) &&
                (currentRule.budgetAmount == cachedRule.budgetAmount) &&
                (currentRule.budFixedAmount == cachedRule.budFixedAmount) &&
                (currentRule.budIsPayDay == cachedRule.budIsPayDay) &&
                (currentRule.budIsAutoPay == cachedRule.budIsAutoPay) &&
                (currentRule.budStartDate == cachedRule.budStartDate) &&
                (currentRule.budEndDate == cachedRule.budEndDate) &&
                (currentRule.budDayOfWeekId == cachedRule.budDayOfWeekId) &&
                (currentRule.budFrequencyTypeId == cachedRule.budFrequencyTypeId) &&
                (currentRule.budFrequencyCount == cachedRule.budFrequencyCount) &&
                (currentRule.budLeadDays == cachedRule.budLeadDays)
    }

    /**
     * Displays an [AlertDialog] warning the user that budget rule changes are unsaved before continuing.
     *
     * @param context The [Context] used to construct and present the dialog.
     * @param onSaveAndProceed Callback executed when the user confirms saving changes and proceeding.
     */
    fun showUnsavedWarningDialog(
        context: Context,
        onSaveAndProceed: () -> Unit,
    ) {
        AlertDialog.Builder(context)
            .setTitle(context.getString(R.string.msg_warning_rule_not_saved))
            .setMessage(context.getString(R.string.prompt_save_and_continue))
            .setPositiveButton(context.getString(R.string.action_yes)) { _, _ -> onSaveAndProceed() }
            .setNegativeButton(context.getString(R.string.action_cancel), null)
            .show()
    }
}