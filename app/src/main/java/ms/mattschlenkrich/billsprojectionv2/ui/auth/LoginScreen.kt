package ms.mattschlenkrich.billsprojectionv2.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.BuildConfig
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.functions.SecurityUtils
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * Composable screen that presents the application authentication and login interface.
 *
 * Displays a centered card with app branding, a secure password input text field, error feedback,
 * and a login submit button. Verifies user input using [SecurityUtils] against [passwordHash].
 * After three failed login attempts, a password recovery hint is displayed. If the emergency failsafe
 * password is entered, the screen toggles to password recovery mode ([ResetPasswordContent]) to allow
 * setting a new password.
 *
 * @param passwordHash The current hashed password string to validate user input against.
 * @param onAuthenticated Callback triggered when authentication succeeds or password reset finishes.
 * @param onPasswordChanged Callback triggered with the new password hash when a reset occurs.
 */
@Composable
fun LoginScreen(
    passwordHash: String,
    onAuthenticated: () -> Unit,
    onPasswordChanged: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    val incorrectPasswordMsg = stringResource(id = R.string.msg_error_incorrect_password)
    val emptyPasswordMsg = stringResource(id = R.string.msg_error_password_empty)
    var error by remember { mutableStateOf<String?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var showResetMode by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(max = 400.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                if (!showResetMode) {
                    val spacing = LocalDensitySpacing.current
                    Column(
                        modifier = Modifier
                            .padding(spacing.section)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_bills_projection_foreground),
                            contentDescription = null,
                            modifier = Modifier.size(80.dp)
                        )

                        Spacer(modifier = Modifier.height(spacing.section))

                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(spacing.section))

                        ProjectTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                error = null
                            },
                            label = stringResource(id = R.string.label_enter_password),
                            singleLine = true,
                            isError = error != null,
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

                        if (failedAttempts >= 3) {
                            Text(
                                text = stringResource(id = R.string.msg_password_recovery),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = spacing.extraLarge),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(spacing.section))

                        Button(
                            onClick = {
                                if (password.isEmpty()) {
                                    error = emptyPasswordMsg
                                } else {
                                    val inputHash = SecurityUtils().hashPassword(password)
                                    val failsafeHash =
                                        SecurityUtils().hashPassword(BuildConfig.FAILSAFE_PASSWORD)
                                    when (inputHash) {
                                        passwordHash -> {
                                            failedAttempts = 0
                                            onAuthenticated()
                                        }

                                        failsafeHash -> {
                                            failedAttempts = 0
                                            showResetMode = true
                                        }

                                        else -> {
                                            failedAttempts++
                                            error = incorrectPasswordMsg
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(id = R.string.action_login))
                        }
                    }
                } else {
                    ResetPasswordContent(
                        onPasswordSet = { newPassword ->
                            val newHash = SecurityUtils().hashPassword(newPassword)
                            onPasswordChanged(newHash)
                            onAuthenticated()
                        }
                    )
                }
            }
        }
    }
}