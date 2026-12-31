package ms.mattschlenkrich.billsprojectionv2.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * A specialized text field composable for entering positive integer numbers.
 *
 * Filters user input so that only numeric digits are accepted, sets the software keyboard type
 * to [KeyboardType.Number], centers the input text, and restricts entry to a single line.
 *
 * @param value The current string representation of the integer value.
 * @param onValueChange Callback invoked when the user enters or modifies digit characters.
 * @param label The label text displayed for the integer field.
 * @param modifier The [Modifier] to be applied to the field layout container.
 */
@Composable
fun ProjectIntField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    ProjectTextField(
        value = value,
        onValueChange = {
            if (it.all { char -> char.isDigit() }) {
                onValueChange(it)
            }
        },
        label = label,
        modifier = modifier,
        textStyle = ProjectFieldDefaults.titleStyle().copy(
            textAlign = TextAlign.Center,
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}