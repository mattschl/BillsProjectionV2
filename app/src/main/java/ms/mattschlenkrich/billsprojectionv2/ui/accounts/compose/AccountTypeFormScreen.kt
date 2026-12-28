package ms.mattschlenkrich.billsprojectionv2.ui.accounts.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper
import ms.mattschlenkrich.billsprojectionv2.common.settings.ContentSize
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField
import ms.mattschlenkrich.billsprojectionv2.ui.components.LabeledCheckbox

/**
 * Composable screen that renders a form for creating or editing an account type.
 *
 * Displays input fields for account type attributes—including the account type name and options
 * for keeping totals, asset designation, balance owing calculations, budget display, and pending
 * transactions. Automatically adapts between single-column and multi-column layouts based on screen
 * orientation and display settings, and includes a Floating Action Button for saving changes.
 *
 * @param name The current text value for the account type name.
 * @param onNameChange Callback triggered when the account type name is edited.
 * @param keepTotals State indicating whether running totals are maintained for this account type.
 * @param onKeepTotalsChange Callback triggered when the keep totals option is toggled.
 * @param isAsset State indicating whether this account type is classified as an asset.
 * @param onIsAssetChange Callback triggered when the asset classification option is toggled.
 * @param keepOwing State indicating whether balance owing calculations apply to this account type.
 * @param onKeepOwingChange Callback triggered when the balance owing option is toggled.
 * @param displayAsAsset State indicating whether this account type is displayed as an asset in budget calculations.
 * @param onDisplayAsAssetChange Callback triggered when the budget display option is toggled.
 * @param allowPending State indicating whether pending or postponed transactions are allowed for this account type.
 * @param onAllowPendingChange Callback triggered when the allow pending option is toggled.
 * @param onSaveClick Callback triggered when the save Floating Action Button is clicked.
 * @param fabContentDescription Accessibility content description for the save Floating Action Button.
 * @param contentSize The [ContentSize] mode used to determine multi-column form layout behavior. Defaults to [ContentSize.FORM].
 */
@Composable
fun AccountTypeFormScreen(
    name: String,
    onNameChange: (String) -> Unit,
    keepTotals: Boolean,
    onKeepTotalsChange: (Boolean) -> Unit,
    isAsset: Boolean,
    onIsAssetChange: (Boolean) -> Unit,
    keepOwing: Boolean,
    onKeepOwingChange: (Boolean) -> Unit,
    displayAsAsset: Boolean,
    onDisplayAsAssetChange: (Boolean) -> Unit,
    allowPending: Boolean,
    onAllowPendingChange: (Boolean) -> Unit,
    onSaveClick: () -> Unit,
    fabContentDescription: String,
    contentSize: ContentSize = ContentSize.FORM,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val columnPreference = remember { SettingsManager(context).getSettings().columnPreference }
    val columnCount = ColumnSettingsHelper.calculateColumnCount(
        contentSize = contentSize,
        columnPreference = columnPreference,
        isLandscape = isLandscape
    )
    val useTwoColumns = columnCount > 1

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onSaveClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    Icons.Default.Save,
                    contentDescription = fabContentDescription
                )
            }
        }
    ) { paddingValues ->
        val spacing = LocalDensitySpacing.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = spacing.extraLarge, vertical = spacing.medium)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            Spacer(modifier = Modifier.height(spacing.small))
            ProjectTextField(
                value = name,
                onValueChange = onNameChange,
                label = stringResource(R.string.label_account_type),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                singleLine = true
            )

            if (useTwoColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        LabeledCheckbox(
                            label = stringResource(R.string.msg_account_no_balance),
                            checked = keepTotals,
                            onCheckedChange = onKeepTotalsChange
                        )
                        LabeledCheckbox(
                            label = stringResource(R.string.msg_is_asset),
                            checked = isAsset,
                            onCheckedChange = onIsAssetChange
                        )
                        LabeledCheckbox(
                            label = stringResource(R.string.msg_balance_owing_calc),
                            checked = keepOwing,
                            onCheckedChange = onKeepOwingChange
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        LabeledCheckbox(
                            label = stringResource(R.string.msg_used_for_budget),
                            checked = displayAsAsset,
                            onCheckedChange = onDisplayAsAssetChange
                        )
                        LabeledCheckbox(
                            label = stringResource(R.string.msg_transactions_postponed),
                            checked = allowPending,
                            onCheckedChange = onAllowPendingChange
                        )
                    }
                }
            } else {
                LabeledCheckbox(
                    label = stringResource(R.string.msg_account_no_balance),
                    checked = keepTotals,
                    onCheckedChange = onKeepTotalsChange
                )
                LabeledCheckbox(
                    label = stringResource(R.string.msg_is_asset),
                    checked = isAsset,
                    onCheckedChange = onIsAssetChange
                )
                LabeledCheckbox(
                    label = stringResource(R.string.msg_balance_owing_calc),
                    checked = keepOwing,
                    onCheckedChange = onKeepOwingChange
                )
                LabeledCheckbox(
                    label = stringResource(R.string.msg_used_for_budget),
                    checked = displayAsAsset,
                    onCheckedChange = onDisplayAsAssetChange
                )
                LabeledCheckbox(
                    label = stringResource(R.string.msg_transactions_postponed),
                    checked = allowPending,
                    onCheckedChange = onAllowPendingChange
                )
            }
        }
    }
}