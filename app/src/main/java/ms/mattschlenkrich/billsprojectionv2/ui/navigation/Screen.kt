package ms.mattschlenkrich.billsprojectionv2.ui.navigation

/**
 * Sealed class defining type-safe navigation routes across the application.
 *
 * @property route The unique string identifier for the navigation destination.
 */
sealed class Screen(val route: String) {
    /** Root main horizontal pager screen container. */
    object MainPager : Screen("main_pager")

    /** Primary budget view projection screen. */
    object BudgetView : Screen("budget_view")

    /** Transaction history list screen. */
    object Transactions : Screen("transactions")

    /** Account overview and balance screen. */
    object Accounts : Screen("accounts")

    /** Financial analysis and category breakdown screen. */
    object Analysis : Screen("analysis")

    /** Budget rules configuration screen. */
    object BudgetRules : Screen("budget_rules")

    /** User instructions and app help screen. */
    object Help : Screen("help")

    /** Application preferences and settings screen. */
    object Settings : Screen("settings")

    /** Current budget summary list screen. */
    object BudgetList : Screen("budget_list")

    /** Screen for adding a new financial account. */
    object AccountAdd : Screen("account_add")

    /** Screen for updating an existing financial account. */
    object AccountUpdate : Screen("account_update")

    /** Screen for recording a new transaction. */
    object TransactionAdd : Screen("transaction_add")

    /** Screen for modifying an existing transaction. */
    object TransactionUpdate : Screen("transaction_update")

    /** Screen for executing/performing a scheduled transaction. */
    object TransactionPerform : Screen("transaction_perform")

    /** Screen for splitting a single transaction into multiple budget items. */
    object TransactionSplit : Screen("transaction_split")

    /** Screen for adding a new projected budget item. */
    object BudgetItemAdd : Screen("budget_item_add")

    /** Screen for updating an existing projected budget item. */
    object BudgetItemUpdate : Screen("budget_item_update")

    /** Screen for adding a new recurring budget rule. */
    object BudgetRuleAdd : Screen("budget_rule_add")

    /** Screen for updating an existing recurring budget rule. */
    object BudgetRuleUpdate : Screen("budget_rule_update")

    /** Screen listing configured account types. */
    object AccountTypes : Screen("account_types")

    /** Screen for adding a new account type. */
    object AccountTypeAdd : Screen("account_type_add")

    /** Screen for updating an existing account type. */
    object AccountTypeUpdate : Screen("account_type_update")

    /** Selection screen for choosing an account. */
    object AccountChoose : Screen("account_choose")

    /** Selection screen for choosing a budget rule. */
    object BudgetRuleChoose : Screen("budget_rule_choose")

    /** Embedded calculation tool screen. */
    object Calculator : Screen("calculator")
}