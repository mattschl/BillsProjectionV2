package ms.mattschlenkrich.billsprojectionv2.ui.settings.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.BuildConfig
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.functions.SecurityUtils
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * An alert dialog composable that prompts the user to verify their current password
 * before executing sensitive security or settings actions.
 *
 * Validates the entered password against [passwordHash] or [BuildConfig.FAILSAFE_PASSWORD]
 * using [SecurityUtils.hashPassword].
 *
 * @param passwordHash The expected hashed password string to validate against.
 * @param onDismiss Callback invoked when the user cancels or dismisses the dialog.
 * @param onConfirmed Callback invoked when the password is successfully verified.
 */
@Composable
fun ConfirmPasswordDialog(
    passwordHash: String,
    onDismiss: () -> Unit,
    onConfirmed: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val incorrectPasswordMsg = stringResource(id = R.string.msg_error_incorrect_password)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.label_enter_password)) },
        text = {
            Column {
                ProjectTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = null
                    },
                    label = stringResource(R.string.label_enter_password),
                    singleLine = true,
                    visualTransformation = @Suppress("DEPRECATION") PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val inputHash = SecurityUtils().hashPassword(password)
                    val failsafeHash = SecurityUtils().hashPassword(BuildConfig.FAILSAFE_PASSWORD)
                    if (inputHash == passwordHash || inputHash == failsafeHash) {
                        onConfirmed()
                    } else {
                        error = incorrectPasswordMsg
                    }
                }
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}