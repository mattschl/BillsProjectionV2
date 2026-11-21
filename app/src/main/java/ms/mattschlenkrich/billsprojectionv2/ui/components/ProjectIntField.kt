package ms.mattschlenkrich.billsprojectionv2.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

@Composable
fun ProjectIntField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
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