package ms.mattschlenkrich.billsprojectionv2.ui.accounts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ms.mattschlenkrich.billsprojectionv2.common.BALANCE
import ms.mattschlenkrich.billsprojectionv2.common.BUDGETED
import ms.mattschlenkrich.billsprojectionv2.common.OWING
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType

/**
 * State holder class managing form field state and data transformations for account addition and editing.
 *
 * Holds reactive states for account name, handle/number, balance, owing amount, budgeted amount, and credit limit.
 * Provides functions to update form fields from an existing [AccountWithType] model and convert current inputs into an [Account] entity.
 *
 * @property nf Formatting and utility helper for converting numeric and currency values.
 * @property df Date and timestamp formatting helper.
 */
class AccountEditState(
    val nf: NumberFunctions,
    val df: DateFunctions
) {
    /** The account name text. */
    var name by mutableStateOf("")

    /** The account number or handle text. */
    var handle by mutableStateOf("")

    /** The formatted account balance string. */
    var balance by mutableStateOf("")

    /** The formatted amount owing string. */
    var owing by mutableStateOf("")

    /** The formatted budgeted amount string. */
    var budgeted by mutableStateOf("")

    /** The formatted credit limit string. */
    var limit by mutableStateOf("")

    /**
     * Populates form fields from an existing [AccountWithType] model, optionally applying updated amounts from calculator transfers.
     *
     * @param accountWithType The existing account data to populate fields from, or `null` for a new account.
     * @param transferNum Optional transfer value returned from the calculator.
     * @param returnTo Tag indicating which field requested a calculation (e.g., [BALANCE], [OWING], or [BUDGETED]).
     */
    fun updateFrom(
        accountWithType: AccountWithType?,
        transferNum: Double? = null,
        returnTo: String? = null
    ) {
        val account = accountWithType?.account
        name = account?.accountName ?: ""
        handle = account?.accountNumber ?: ""
        balance = nf.displayDollars(
            if (transferNum != null && transferNum != 0.0 && returnTo?.contains(BALANCE) == true) transferNum
            else account?.accountBalance ?: 0.0
        )
        owing = nf.displayDollars(
            if (transferNum != null && transferNum != 0.0 && returnTo?.contains(OWING) == true) transferNum
            else account?.accountOwing ?: 0.0
        )
        budgeted = nf.displayDollars(
            if (transferNum != null && transferNum != 0.0 && returnTo?.contains(BUDGETED) == true) transferNum
            else account?.accBudgetedAmount ?: 0.0
        )
        limit = nf.displayDollars(account?.accountCreditLimit ?: 0.0)
    }

    /**
     * Constructs an [Account] model object from the current state values.
     *
     * @param accountId The ID to assign to the account entity.
     * @param typeId The account type ID to assign.
     * @return A populated [Account] instance with trimmed strings, parsed dollar amounts, and the current update timestamp.
     */
    fun toAccount(accountId: Long, typeId: Long): Account {
        return Account(
            accountId = accountId,
            accountName = name.trim(),
            accountNumber = handle.trim(),
            accountTypeId = typeId,
            accBudgetedAmount = nf.getDoubleFromDollars(budgeted),
            accountBalance = nf.getDoubleFromDollars(balance),
            accountOwing = nf.getDoubleFromDollars(owing),
            accountCreditLimit = nf.getDoubleFromDollars(limit),
            accIsDeleted = false,
            accUpdateTime = df.getCurrentTimeAsString()
        )
    }
}

/**
 * Remembers an instance of [AccountEditState] across recompositions.
 *
 * @param nf The [NumberFunctions] instance used for dollar formatting and parsing.
 * @param df The [DateFunctions] instance used for timestamp creation.
 * @return A remembered [AccountEditState] instance.
 */
@Composable
fun rememberAccountEditState(
    nf: NumberFunctions,
    df: DateFunctions
): AccountEditState {
    return remember { AccountEditState(nf, df) }
}