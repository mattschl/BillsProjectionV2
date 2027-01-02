package ms.mattschlenkrich.billsprojectionv2.ui.transactions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.TransactionDetailed
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.Transactions

/**
 * State holder class managing form inputs, validation error flags, and model conversion for transaction entry.
 *
 * Encapsulates form fields (date, description, amount, to/from accounts, budget rule, pending toggles, notes)
 * and provides helper methods to validate input data and convert between form state and database models.
 *
 * @param nf [NumberFunctions] utility instance for currency formatting and ID generation.
 * @param df [DateFunctions] utility instance for date validation and formatting.
 */
class TransactionEditState(
    val nf: NumberFunctions,
    val df: DateFunctions,
) {
    /** Transaction date string formatted as "YYYY-MM-DD". */
    var date by mutableStateOf(df.getCurrentDateAsString())

    /** Transaction description or name string. */
    var description by mutableStateOf("")

    /** Optional transaction notes string. */
    var note by mutableStateOf("")

    /** Formatted currency string for transaction amount. */
    var amount by mutableStateOf(nf.displayDollars(0.0))

    /** Currently selected destination ("To") account. */
    var toAccount by mutableStateOf<Account?>(null)

    /** Currently selected source ("From") account. */
    var fromAccount by mutableStateOf<Account?>(null)

    /** Currently selected associated [BudgetRule]. */
    var budgetRule by mutableStateOf<BudgetRule?>(null)

    /** Indicates whether the transaction is pending on the destination account. */
    var toPending by mutableStateOf(false)

    /** Indicates whether the transaction is pending on the source account. */
    var fromPending by mutableStateOf(false)

    /** Destination account with type information for checking pending allowed rules. */
    var toAccountWithType by mutableStateOf<AccountWithType?>(null)

    /** Source account with type information for checking pending allowed rules. */
    var fromAccountWithType by mutableStateOf<AccountWithType?>(null)

    /** Transaction primary key ID (0L for new transactions). */
    var transactionId by mutableLongStateOf(0L)

    /** Error state flag for invalid date format. */
    var dateError by mutableStateOf(false)

    /** Error state flag for blank description. */
    var descriptionError by mutableStateOf(false)

    /** Error state flag for invalid or zero amount. */
    var amountError by mutableStateOf(false)

    /** Error state flag for unselected destination account. */
    var toAccountError by mutableStateOf(false)

    /** Error state flag for unselected source account. */
    var fromAccountError by mutableStateOf(false)

    /**
     * Populates form fields from a [TransactionDetailed] model and optional [transferNum] override.
     *
     * @param detailed The [TransactionDetailed] model to populate state from.
     * @param transferNum Optional double amount override (e.g. from calculator transfer).
     */
    fun updateFrom(detailed: TransactionDetailed, transferNum: Double? = null) {
        val trans = detailed.transaction
        val rule = detailed.budgetRule
        val ruleChanged = rule != null && rule.ruleId != trans?.transRuleId

        if (trans != null) {
            transactionId = trans.transId
            date = trans.transDate
            if (ruleChanged || trans.transName.isBlank()) {
                description = rule?.budgetRuleName ?: ""
                amount = nf.displayDollars(rule?.budgetAmount ?: 0.0)
            } else {
                description = trans.transName
                amount = nf.displayDollars(
                    if (transferNum != null && transferNum != 0.0) transferNum else trans.transAmount
                )
            }
            note = trans.transNote
            toPending = trans.transToAccountPending
            fromPending = trans.transFromAccountPending
        } else {
            date = df.getCurrentDateAsString()
            if (rule != null) {
                description = rule.budgetRuleName
                amount = nf.displayDollars(rule.budgetAmount)
            } else {
                amount = nf.displayDollars(0.0)
            }
        }
        budgetRule = rule
        toAccount = detailed.toAccount
        fromAccount = detailed.fromAccount
    }

    /**
     * Constructs a Room [Transactions] database entity from current form input fields.
     *
     * @return A new or updated [Transactions] entity.
     */
    fun toTransactions(): Transactions {
        return Transactions(
            transId = if (transactionId == 0L) nf.generateId() else transactionId,
            transDate = date,
            transName = description.trim(),
            transNote = note.trim(),
            transRuleId = budgetRule?.ruleId ?: 0L,
            transToAccountId = toAccount?.accountId ?: 0L,
            transToAccountPending = toPending,
            transFromAccountId = fromAccount?.accountId ?: 0L,
            transFromAccountPending = fromPending,
            transAmount = nf.getDoubleFromDollars(amount),
            transIsDeleted = false,
            transUpdateTime = df.getCurrentTimeAsString()
        )
    }

    /**
     * Constructs a [TransactionDetailed] model from current form fields and selected account/rule objects.
     *
     * @return A populated [TransactionDetailed] instance.
     */
    fun toTransactionDetailed(): TransactionDetailed {
        return TransactionDetailed(
            toTransactions(),
            budgetRule,
            toAccount,
            fromAccount
        )
    }

    /**
     * Validates form fields (date, description, destination account, source account, amount),
     * updating error state flags accordingly.
     *
     * @return True if all fields are valid; false if any validation checks fail.
     */
    fun validate(): Boolean {
        dateError = !df.isValidDate(date)
        descriptionError = description.isBlank()
        toAccountError = toAccount == null
        fromAccountError = fromAccount == null
        amountError = amount.isBlank() || nf.getDoubleFromDollars(amount) == 0.0

        return !dateError && !descriptionError && !toAccountError && !fromAccountError && !amountError
    }
}

/**
 * Creates and remembers an instance of [TransactionEditState] preserved across recompositions.
 *
 * @param nf [NumberFunctions] utility instance.
 * @param df [DateFunctions] utility instance.
 * @return A remembered [TransactionEditState] instance.
 */
@Composable
fun rememberTransactionEditState(
    nf: NumberFunctions,
    df: DateFunctions,
): TransactionEditState {
    return remember { TransactionEditState(nf, df) }
}