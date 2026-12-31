package ms.mattschlenkrich.billsprojectionv2.ui.budgetView

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItemDetailed
import ms.mattschlenkrich.billsprojectionv2.ui.components.ActionOption
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity

/**
 * Helper object providing action sheet option list generators for Budget View dashboard operations.
 */
object BudgetViewActionHelper {

    /**
     * Generates action options for the primary add creation menu.
     *
     * @param activity The host [MainActivity] used to resolve string resources.
     * @param onNewBudgetItem Callback executed when selecting to schedule a new budget item.
     * @param onUnscheduledTransaction Callback executed when selecting to add an unscheduled transaction.
     * @return List of [ActionOption] items for the add menu.
     */
    fun getAddOptions(
        activity: MainActivity,
        onNewBudgetItem: () -> Unit,
        onUnscheduledTransaction: () -> Unit
    ): List<ActionOption> {
        return listOf(
            ActionOption(
                activity.getString(R.string.action_schedule_budget_item),
                Icons.Default.Add
            ) { onNewBudgetItem() },
            ActionOption(
                activity.getString(R.string.action_add_unscheduled_transaction),
                Icons.Default.Receipt
            ) { onUnscheduledTransaction() }
        )
    }

    /**
     * Generates action options for interacting with a selected budget item.
     *
     * @param activity The host [MainActivity] used to resolve string resources.
     * @param curBudgetDetailed The [BudgetItemDetailed] item being acted upon.
     * @param nf The [NumberFunctions] instance used for dollar formatting.
     * @param onPerformCustom Callback executed when selecting to perform a custom transaction.
     * @param onPerformFull Callback executed when selecting to perform the full projected amount.
     * @param onAdjustProjection Callback executed when selecting to adjust the projected item date/amount.
     * @param onGoToRule Callback executed when selecting to view or edit the item's associated budget rule.
     * @param onCancelItem Callback executed when selecting to cancel the budget item.
     * @return List of [ActionOption] items for the budget item menu.
     */
    fun getBudgetItemOptions(
        activity: MainActivity,
        curBudgetDetailed: BudgetItemDetailed,
        nf: NumberFunctions,
        onPerformCustom: () -> Unit,
        onPerformFull: () -> Unit,
        onAdjustProjection: () -> Unit,
        onGoToRule: () -> Unit,
        onCancelItem: () -> Unit
    ): List<ActionOption> {
        val curBudget = curBudgetDetailed.budgetItem ?: return emptyList()
        return listOf(
            ActionOption(
                "${activity.getString(R.string.msg_perform_transaction_on)} \"${curBudget.biBudgetName}\" ",
                Icons.Default.Edit
            ) { onPerformCustom() },
            ActionOption(
                if (curBudget.biProjectedAmount == 0.0) ""
                else "${activity.getString(R.string.action_perform)}\"${curBudget.biBudgetName}\" ${
                    activity.getString(
                        R.string.msg_for_full_amount
                    )
                }${nf.displayDollars(curBudget.biProjectedAmount)}",
                Icons.Default.Check
            ) { onPerformFull() },
            ActionOption(
                activity.getString(R.string.action_adjust_projection),
                Icons.Default.PlayArrow
            ) { onAdjustProjection() },
            ActionOption(
                activity.getString(R.string.action_go_to_rules),
                Icons.AutoMirrored.Filled.Rule
            ) { onGoToRule() },
            ActionOption(
                "${activity.getString(R.string.msg_will_cancel)}${curBudget.biBudgetName}${
                    activity.getString(
                        R.string.msg_with_amount
                    )
                }${nf.displayDollars(curBudget.biProjectedAmount)}${activity.getString(R.string.text_remaining_suffix)}",
                Icons.Default.Cancel
            ) { onCancelItem() }
        )
    }

    /**
     * Generates action options for locking or unlocking budget items and payday groups.
     *
     * @param activity The host [MainActivity] used to resolve string resources.
     * @param budgetItemName The name string of the target budget item.
     * @param onLockItem Callback executed when locking the specific budget item.
     * @param onUnlockItem Callback executed when unlocking the specific budget item.
     * @param onLockPayDay Callback executed when locking all budget items for the current payday.
     * @param onUnlockPayDay Callback executed when unlocking all budget items for the current payday.
     * @return List of [ActionOption] items for lock operations.
     */
    fun getLockOptions(
        activity: MainActivity,
        budgetItemName: String,
        onLockItem: () -> Unit,
        onUnlockItem: () -> Unit,
        onLockPayDay: () -> Unit,
        onUnlockPayDay: () -> Unit
    ): List<ActionOption> {
        return listOf(
            ActionOption(
                "${activity.getString(R.string.action_lock)}$budgetItemName",
                Icons.Default.Lock
            ) { onLockItem() },
            ActionOption(
                "${activity.getString(R.string.action_unlock)}$budgetItemName",
                Icons.Default.LockOpen
            ) { onUnlockItem() },
            ActionOption(
                activity.getString(R.string.action_lock_payday_items),
                Icons.Default.Lock
            ) { onLockPayDay() },
            ActionOption(
                activity.getString(R.string.action_unlock_payday_items),
                Icons.Default.LockOpen
            ) { onUnlockPayDay() }
        )
    }

    /**
     * Generates action options for interacting with a pending transaction.
     *
     * @param activity The host [MainActivity] used to resolve string resources.
     * @param onComplete Callback executed when completing the pending transaction.
     * @param onEdit Callback executed when opening the pending transaction for editing.
     * @param onDelete Callback executed when deleting the pending transaction.
     * @return List of [ActionOption] items for pending transactions.
     */
    fun getPendingTransactionOptions(
        activity: MainActivity,
        onComplete: () -> Unit,
        onEdit: () -> Unit,
        onDelete: () -> Unit
    ): List<ActionOption> {
        return listOf(
            ActionOption(
                activity.getString(R.string.action_complete_pending_transaction),
                Icons.Default.Check
            ) { onComplete() },
            ActionOption(
                activity.getString(R.string.action_open_transaction_to_edit),
                Icons.Default.Edit
            ) { onEdit() },
            ActionOption(
                activity.getString(R.string.action_delete_pending_transaction),
                Icons.Default.Delete
            ) { onDelete() }
        )
    }

    /**
     * Generates action options for the scheduled expenses header long-press menu.
     *
     * @param activity The host [MainActivity] used to resolve string resources.
     * @param isShowingAll State indicating whether completed/cancelled items are currently visible.
     * @param onToggleShowAll Callback executed to toggle visibility of completed/cancelled items.
     * @param onCancelAllRegular Callback executed to cancel all regular (non-payday) items for the payday.
     * @return List of [ActionOption] items for the scheduled header menu.
     */
    fun getScheduledHeaderOptions(
        activity: MainActivity,
        isShowingAll: Boolean,
        onToggleShowAll: () -> Unit,
        onCancelAllRegular: () -> Unit
    ): List<ActionOption> {
        return listOf(
            ActionOption(
                if (isShowingAll) activity.getString(R.string.action_hide_completed_cancelled)
                else activity.getString(R.string.action_show_all_items),
                if (isShowingAll) Icons.Default.VisibilityOff else Icons.Default.Visibility
            ) { onToggleShowAll() },
            ActionOption(
                activity.getString(R.string.action_cancel_all_regular_items),
                Icons.Default.Block
            ) { onCancelAllRegular() }
        )
    }
}