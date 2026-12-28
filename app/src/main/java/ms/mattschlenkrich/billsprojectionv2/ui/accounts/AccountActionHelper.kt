package ms.mattschlenkrich.billsprojectionv2.ui.accounts

import android.app.AlertDialog
import android.content.Context
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.ANSWER_OK
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType

/**
 * Helper object providing validation logic and UI dialog utility functions for account operations.
 */
object AccountActionHelper {

    /**
     * Validates account creation or edit fields against naming rules and mandatory properties.
     *
     * @param context The [Context] used to resolve localized string resources.
     * @param name The proposed account name string.
     * @param accountNames List of existing account names to check for duplicates.
     * @param currentAwt The current [AccountWithType] being edited, or `null` if creating a new account.
     * @return [ANSWER_OK] if all validation checks pass, or a localized error message string explaining the validation failure.
     */
    fun validateAccountUpdate(
        context: Context,
        name: String,
        accountNames: List<String>,
        currentAwt: AccountWithType?,
    ): String {
        if (name.isBlank()) {
            return context.getString(R.string.msg_prompt_enter_name)
        }
        if (accountNames.any { accName ->
                (accName == name) && (currentAwt == null || accName != currentAwt.account.accountName)
            }) {
            return context.getString(R.string.msg_error_budget_rule_exists)
        }
        if (currentAwt?.accountType == null) {
            return context.getString(R.string.msg_prompt_choose_account_type)
        }
        return ANSWER_OK
    }

    /**
     * Displays an [AlertDialog] confirming whether the user wants to rename an account.
     *
     * @param context The [Context] used to construct and show the dialog.
     * @param onConfirm Callback executed when the user confirms the rename action.
     */
    fun showRenameAccountDialog(
        context: Context,
        onConfirm: () -> Unit
    ) {
        AlertDialog.Builder(context).apply {
            setTitle(context.getString(R.string.title_rename_account))
            setMessage(
                context.getString(R.string.prompt_rename_account) + "\n\n" +
                        context.getString(R.string.label_note_header) +
                        context.getString(R.string.msg_wont_replace_account_type)
            )
            setPositiveButton(context.getString(R.string.action_confirm)) { _, _ -> onConfirm() }
            setNegativeButton(context.getString(R.string.action_cancel), null)
        }.create().show()
    }
}