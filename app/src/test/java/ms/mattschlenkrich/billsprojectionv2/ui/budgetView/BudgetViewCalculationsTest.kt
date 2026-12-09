package ms.mattschlenkrich.billsprojectionv2.ui.budgetView

import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountType
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetViewCalculationsTest {

    private fun accountType(
        id: Long,
        name: String,
        keepTotals: Boolean = false,
        isAsset: Boolean = false,
        tallyOwing: Boolean = false,
        displayAsAsset: Boolean = false,
    ) = AccountType(
        typeId = id,
        accountType = name,
        keepTotals = keepTotals,
        isAsset = isAsset,
        tallyOwing = tallyOwing,
        keepMileage = false,
        displayAsAsset = displayAsAsset,
        allowPending = true,
        acctIsDeleted = false,
        acctUpdateTime = "",
    )

    private fun account(
        id: Long,
        name: String,
        typeId: Long,
        balance: Double = 0.0,
        owing: Double = 0.0,
        isDeleted: Boolean = false,
    ) = Account(
        accountId = id,
        accountName = name,
        accountNumber = "",
        accountTypeId = typeId,
        accBudgetedAmount = 0.0,
        accountBalance = balance,
        accountOwing = owing,
        accountCreditLimit = 0.0,
        accIsDeleted = isDeleted,
        accUpdateTime = "",
    )

    @Test
    fun calculateNetWorth_sumsAssetAccountsAndExcludesKeepTotalsNonAssetsAndOwing() {
        val bankInBudget = accountType(
            1L,
            "Bank Account (in Budget)",
            keepTotals = true,
            isAsset = true,
            displayAsAsset = true
        )
        val cashHidden = accountType(
            2L,
            "Cash Account",
            keepTotals = true,
            isAsset = true,
            displayAsAsset = false
        )
        val creditInBudget =
            accountType(3L, "Credit Card (in Budget)", tallyOwing = true, displayAsAsset = true)
        val loanType = accountType(4L, "Loan Account", tallyOwing = true, displayAsAsset = false)
        val incomeExpenseType = accountType(
            5L,
            "Income/Expense",
            keepTotals = true,
            isAsset = false,
            displayAsAsset = false
        )
        val expenseType = accountType(6L, "Expense")

        val accounts = listOf(
            AccountWithType(account(1L, "Checking", 1L, balance = 10252.09), bankInBudget),
            AccountWithType(account(2L, "Cash", 2L, balance = 50.0), cashHidden),
            // Credit Card in budget has displayAsAsset=true and a stale balance value; must not be counted in assets.
            AccountWithType(
                account(3L, "Visa", 3L, balance = 999.0, owing = 1622.28),
                creditInBudget
            ),
            AccountWithType(account(4L, "Car Loan", 4L, owing = 3546.92), loanType),
            // Income/Expense tracks running total (keepTotals=true) but isAsset=false; must not affect totalAssets.
            AccountWithType(account(5L, "CRA", 5L, balance = -15466.73), incomeExpenseType),
            AccountWithType(account(6L, "Groceries", 6L), expenseType),
        )

        val (totalAssets, totalOwing, netWorth) = BudgetViewCalculations.calculateNetWorth(accounts)

        assertEquals(10302.09, totalAssets, 0.001)
        assertEquals(5169.20, totalOwing, 0.001)
        assertEquals(5132.89, netWorth, 0.001)
    }

    @Test
    fun calculateNetWorth_ignoresDeletedAndNonAssetAccountsUnlessOwing() {
        val nonAssetType = accountType(
            10L,
            "Non-Asset",
            keepTotals = false,
            isAsset = false,
            tallyOwing = false,
            displayAsAsset = false
        )
        val assetType = accountType(11L, "Asset", keepTotals = true, isAsset = true)
        val accounts = listOf(
            AccountWithType(account(1L, "Misc", 10L, balance = 2500.0, owing = 0.0), nonAssetType),
            AccountWithType(account(2L, "Untyped Cash", 99L, balance = 150.0, owing = 0.0), null),
            AccountWithType(account(3L, "Untyped Debt", 99L, balance = 0.0, owing = 400.0), null),
            AccountWithType(
                account(4L, "Deleted Asset", 11L, balance = 1000.0, isDeleted = true),
                assetType
            ),
        )

        val (totalAssets, totalOwing, netWorth) = BudgetViewCalculations.calculateNetWorth(accounts)

        assertEquals(0.0, totalAssets, 0.001)
        assertEquals(400.0, totalOwing, 0.001)
        assertEquals(-400.0, netWorth, 0.001)
    }
}