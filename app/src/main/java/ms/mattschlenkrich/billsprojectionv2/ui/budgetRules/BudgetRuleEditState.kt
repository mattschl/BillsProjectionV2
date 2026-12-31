package ms.mattschlenkrich.billsprojectionv2.ui.budgetRules

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRuleDetailed

/**
 * State holder class managing form field state and data transformations for budget rule creation and editing.
 *
 * Manages reactive state variables for budget rule attributes (name, amount, fixed amount flag, pay day alignment,
 * automatic payment flag, start/end dates, frequency type, interval count, day of week, lead days, and rule ID).
 * Provides helper functions to populate state from existing models and convert form inputs into [BudgetRule] and
 * [BudgetRuleDetailed] entities.
 *
 * @property nf Formatting and numeric utility helper.
 * @property df Date formatting and validation helper.
 */
class BudgetRuleEditState(
    val nf: NumberFunctions,
    val df: DateFunctions
) {
    /** The budget rule name text. */
    var name by mutableStateOf("")

    /** The formatted default budget amount string. */
    var amount by mutableStateOf("")

    /** State indicating whether the budget rule amount is fixed. */
    var isFixed by mutableStateOf(false)

    /** State indicating whether the budget rule aligns with pay days. */
    var isPayDay by mutableStateOf(false)

    /** State indicating whether transactions are automatically created for this rule. */
    var isAuto by mutableStateOf(false)

    /** The start date string (`YYYY-MM-DD` or `"0"`). */
    var startDate by mutableStateOf("")

    /** The end date string (`YYYY-MM-DD` or `"0"`). */
    var endDate by mutableStateOf("")

    /** Selected index for frequency type. */
    var frequencyType by mutableIntStateOf(0)

    /** String multiplier for frequency interval count. */
    var frequencyCount by mutableStateOf("1")

    /** Selected index for day of week. */
    var dayOfWeek by mutableIntStateOf(0)

    /** String value for lead days prior to scheduled execution. */
    var leadDays by mutableStateOf("0")

    /** Unique identifier for the budget rule entity. */
    var ruleId by mutableLongStateOf(0L)

    /** Indicates whether the state has been populated from an existing rule. */
    var isInitialized by mutableStateOf(false)

    /**
     * Populates form fields from an existing [BudgetRule] model, optionally applying an amount returned from the calculator.
     *
     * @param rule The existing [BudgetRule] data to populate fields from.
     * @param transferNum Optional transfer amount returned from the calculator to override `rule.budgetAmount`.
     */
    fun updateFrom(rule: BudgetRule, transferNum: Double? = null) {
        ruleId = rule.ruleId
        isInitialized = true
        name = rule.budgetRuleName
        amount = nf.displayDollars(
            if (transferNum != null && transferNum != 0.0) transferNum else rule.budgetAmount
        )
        isFixed = rule.budFixedAmount
        isPayDay = rule.budIsPayDay
        isAuto = rule.budIsAutoPay
        startDate = rule.budStartDate
        endDate = rule.budEndDate ?: ""
        frequencyType = rule.budFrequencyTypeId
        frequencyCount = rule.budFrequencyCount.toString()
        dayOfWeek = rule.budDayOfWeekId
        leadDays = rule.budLeadDays.toString()
    }

    /**
     * Constructs a [BudgetRule] model object from current form state values.
     *
     * @param toAccountId The target account ID.
     * @param fromAccountId The source account ID.
     * @return A populated [BudgetRule] instance with normalized dates, parsed dollar amounts, and current timestamp.
     */
    fun toBudgetRule(toAccountId: Long, fromAccountId: Long): BudgetRule {
        val trimmedStart = startDate.trim()
        val isStartZero =
            trimmedStart == "0" || trimmedStart == "0000-00-00" || trimmedStart.isBlank()
        val finalStart = if (isStartZero) "0" else trimmedStart
        val trimmedEnd = endDate.trim()
        val finalEnd = if (trimmedEnd.isEmpty() || trimmedEnd == "0000-00-00") "0" else trimmedEnd
        val finalRuleId = if (!isInitialized && ruleId == 0L) nf.generateId() else ruleId
        return BudgetRule(
            finalRuleId,
            name.trim(),
            toAccountId,
            fromAccountId,
            nf.getDoubleFromDollars(amount),
            isFixed,
            isPayDay,
            isAuto,
            finalStart,
            finalEnd,
            dayOfWeek,
            frequencyType,
            (frequencyCount.toIntOrNull() ?: 1).coerceAtLeast(1),
            (leadDays.toIntOrNull() ?: 0).coerceAtLeast(0),
            false,
            df.getCurrentTimeAsString()
        )
    }

    /**
     * Constructs a [BudgetRuleDetailed] container combining the updated [BudgetRule] with target/source account entities.
     *
     * @param detailed Optional baseline [BudgetRuleDetailed] entity providing account references.
     * @return A populated [BudgetRuleDetailed] instance.
     */
    fun toBudgetRuleDetailed(detailed: BudgetRuleDetailed?): BudgetRuleDetailed {
        return BudgetRuleDetailed(
            toBudgetRule(
                detailed?.toAccount?.accountId ?: 0L,
                detailed?.fromAccount?.accountId ?: 0L
            ),
            detailed?.toAccount,
            detailed?.fromAccount
        )
    }
}

/**
 * Remembers an instance of [BudgetRuleEditState] across recompositions.
 *
 * @param nf The [NumberFunctions] helper instance.
 * @param df The [DateFunctions] helper instance.
 * @return A remembered [BudgetRuleEditState] instance.
 */
@Composable
fun rememberBudgetRuleEditState(
    nf: NumberFunctions,
    df: DateFunctions
): BudgetRuleEditState {
    return remember { BudgetRuleEditState(nf, df) }
}