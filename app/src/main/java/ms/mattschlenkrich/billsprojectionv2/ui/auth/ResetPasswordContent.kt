package ms.mattschlenkrich.billsprojectionv2.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * Composable component that renders the password reset interface.
 *
 * Provides text fields for setting a new password and confirming it. Validates that the input is not blank
 * and that both password fields match, displaying inline error feedback if validation fails. Invokes [onPasswordSet]
 * upon successful submission.
 *
 * @param onPasswordSet Callback triggered with the validated new unhashed password string when submitted.
 */
@Composable
fun ResetPasswordContent(
    onPasswordSet: (String) -> Unit
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val emptyError = stringResource(id = R.string.msg_error_password_empty)
    val mismatchError = stringResource(id = R.string.msg_error_passwords_mismatch)

    val spacing = LocalDensitySpacing.current
    Column(
        modifier = Modifier
            .padding(spacing.section)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(id = R.string.title_change_password),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(spacing.section))

        ProjectTextField(
            value = newPassword,
            onValueChange = {
                newPassword = it
                error = null
            },
            label = stringResource(id = R.string.label_enter_new_password),
            singleLine = true,
            visualTransformation = @Suppress("DEPRECATION") PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(spacing.extraLarge))

        ProjectTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                error = null
            },
            label = stringResource(id = R.string.label_confirm_new_password),
            singleLine = true,
            visualTransformation = @Suppress("DEPRECATION") PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        if (error != null) {
            Text(
                text = error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = spacing.small)
            )
        }

        Spacer(modifier = Modifier.height(spacing.section))

        Button(
            onClick = {
                if (newPassword.isEmpty()) {
                    error = emptyError
                } else if (newPassword != confirmPassword) {
                    error = mismatchError
                } else {
                    onPasswordSet(newPassword)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(id = R.string.action_save))
        }
    }
}