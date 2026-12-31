package ms.mattschlenkrich.billsprojectionv2.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * A customized text input field composable designed for entering financial balances or currency values.
 *
 * Configures centered text typography, a decimal keyboard type, an optional trailing calculator icon button,
 * error state styling, and an optional highlighted visual mode with container background tinting.
 *
 * @param value The current text value of the balance field.
 * @param onValueChange Callback invoked when the input text changes.
 * @param label The label text displayed for the balance field.
 * @param modifier The [Modifier] to be applied to the text field container layout.
 * @param onIconClick Optional callback invoked when the user taps the trailing calculator icon.
 * @param isError Indicates if the text field is in an error state.
 * @param isHighlighted When true, applies prominent typography and a tinted primary container background.
 * @param textColor Custom text color override for the input text.
 * @param textStyle Custom [TextStyle] override for the input text.
 */
@Composable
fun ProjectBalanceField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    onIconClick: (() -> Unit)? = null,
    isError: Boolean = false,
    isHighlighted: Boolean = false,
    textColor: Color = Color.Unspecified,
    textStyle: TextStyle? = null,
) {
    val baseStyle = textStyle ?: if (isHighlighted) {
        MaterialTheme.typography.titleLarge.copy(
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
    } else {
        ProjectFieldDefaults.titleStyle().copy(
            textAlign = TextAlign.Center,
        )
    }
    val effectiveTextStyle = if (textColor != Color.Unspecified) {
        baseStyle.copy(color = textColor)
    } else {
        baseStyle
    }

    ProjectTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        textStyle = effectiveTextStyle,
        colors = if (isHighlighted) {
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                unfocusedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
            )
        } else {
            ProjectFieldDefaults.colors()
        },
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        contentPadding = ProjectFieldDefaults.compactContentPadding(),
        trailingIcon = if (onIconClick != null) {
            {
                IconButton(
                    onClick = onIconClick,
                    modifier = Modifier.size(ProjectFieldDefaults.iconSize() + 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = stringResource(R.string.title_calculator),
                        modifier = Modifier.size(ProjectFieldDefaults.iconSize())
                    )
                }
            }
        } else null
    )
}