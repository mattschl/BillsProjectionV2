package ms.mattschlenkrich.billsprojectionv2.ui.budgetView

import ms.mattschlenkrich.billsprojectionv2.common.ALL_ITEMS
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItemDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed

/**
 * Data class holding aggregate net worth calculations across accounts.
 *
 * @property totalAssets Total monetary sum of asset account balances.
 * @property totalOwing Total monetary sum of balances owing.
 * @property netWorth Calculated net worth (`totalAssets - totalOwing`).
 */
data class NetWorthTotals(
    val totalAssets: Double,
    val totalOwing: Double,
    val netWorth: Double,
)

/**
 * Utility object providing financial calculation functions for the Budget View dashboard.
 */
object BudgetViewCalculations {

    /**
     * Calculates total assets, total owing, and net worth for a list of accounts.
     *
     * @param allAccounts List of active [AccountWithType] entities.
     * @return A populated [NetWorthTotals] instance.
     */
    fun calculateNetWorth(allAccounts: List<AccountWithType>): NetWorthTotals {
        var assets = 0.0
        var owing = 0.0
        allAccounts.forEach { (account, accountType) ->
            if (account.accIsDeleted) return@forEach
            val isAssetAccount = (accountType?.isAsset == true) && !accountType.tallyOwing
            val isOwingAccount = (accountType?.tallyOwing == true) ||
                    (!isAssetAccount && (account.accountOwing != 0.0))

            if (isAssetAccount) {
                assets += account.accountBalance
            }
            if (isOwingAccount) {
                owing += account.accountOwing
            }
        }
        return NetWorthTotals(
            totalAssets = assets,
            totalOwing = owing,
            netWorth = assets - owing,
        )
    }

    /**
     * Calculates the net monetary amount for pending transactions based on asset filter selection.
     *
     * @param pendingList List of pending [TransactionDetailed] entries.
     * @param selectedAsset Name of the currently selected asset filter, or [ALL_ITEMS].
     * @param assetList List of available asset account names.
     * @return The net pending monetary amount.
     */
    fun calculatePendingAmount(
        pendingList: List<TransactionDetailed>,
        selectedAsset: String,
        assetList: List<String>,
    ): Double {
        var amount = 0.0
        pendingList.forEach { details ->
            if (details.toAccount?.accountName == selectedAsset) {
                amount += details.transaction?.transAmount ?: 0.0
            } else if (details.fromAccount?.accountName == selectedAsset) {
                amount -= details.transaction?.transAmount ?: 0.0
            } else if (selectedAsset == ALL_ITEMS) {
                if (assetList.contains(details.toAccount?.accountName)) {
                    amount += details.transaction?.transAmount ?: 0.0
                } else if (assetList.contains(details.fromAccount?.accountName)) {
                    amount -= details.transaction?.transAmount ?: 0.0
                }
            }
        }
        return amount
    }

    /**
     * Calculates the net monetary sum for a set of selected budget items.
     *
     * @param selectedItems Set of composite key strings (`"${ruleId}_${projectedDate}"`) representing selected items.
     * @param allBudgetList List of [BudgetItemDetailed] entries to evaluate.
     * @param selectedAsset Name of the currently selected asset filter, or [ALL_ITEMS].
     * @param assetList List of available asset account names.
     * @return The net sum of selected budget items.
     */
    fun calculateSelectedSum(
        selectedItems: Set<String>,
        allBudgetList: List<BudgetItemDetailed>,
        selectedAsset: String,
        assetList: List<String>,
    ): Double {
        if (selectedItems.isEmpty()) return 0.0
        var netChange = 0.0
        allBudgetList.forEach { details ->
            val item = details.budgetItem ?: return@forEach
            val key = "${item.biRuleId}_${item.biProjectedDate}"
            if (selectedItems.contains(key)) {
                val isCredit = if (selectedAsset == ALL_ITEMS) {
                    assetList.contains(details.toAccount?.accountName)
                } else {
                    details.toAccount?.accountName == selectedAsset
                }

                if (isCredit) {
                    netChange += item.biProjectedAmount
                } else {
                    val isDebit = if (selectedAsset == ALL_ITEMS) {
                        assetList.contains(details.fromAccount?.accountName)
                    } else {
                        details.fromAccount?.accountName == selectedAsset
                    }
                    if (isDebit) {
                        netChange -= item.biProjectedAmount
                    }
                }
            }
        }
        return netChange
    }

    /**
     * Calculates the net monetary sum for a set of selected pending transaction items.
     *
     * @param selectedPendingItems Set of transaction IDs representing selected pending transactions.
     * @param pendingList List of pending [TransactionDetailed] entries.
     * @param selectedAsset Name of the currently selected asset filter, or [ALL_ITEMS].
     * @param assetList List of available asset account names.
     * @return The net sum of selected pending transactions.
     */
    fun calculateSelectedPendingSum(
        selectedPendingItems: Set<Long>,
        pendingList: List<TransactionDetailed>,
        selectedAsset: String,
        assetList: List<String>,
    ): Double {
        if (selectedPendingItems.isEmpty()) return 0.0
        var netChange = 0.0
        pendingList.forEach { details ->
            val trans = details.transaction ?: return@forEach
            if (selectedPendingItems.contains(trans.transId)) {
                val isCredit = if (selectedAsset == ALL_ITEMS) {
                    assetList.contains(details.toAccount?.accountName)
                } else {
                    details.toAccount?.accountName == selectedAsset
                }

                if (isCredit) {
                    netChange += trans.transAmount
                } else {
                    val isDebit = if (selectedAsset == ALL_ITEMS) {
                        assetList.contains(details.fromAccount?.accountName)
                    } else {
                        details.fromAccount?.accountName == selectedAsset
                    }
                    if (isDebit) {
                        netChange -= trans.transAmount
                    }
                }
            }
        }
        return netChange
    }
}