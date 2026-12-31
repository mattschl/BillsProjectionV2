package ms.mattschlenkrich.billsprojectionv2.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults

/**
 * A reusable row component pairing a [Checkbox] with a descriptive text label.
 *
 * @param label The text string displayed alongside the checkbox.
 * @param checked Whether the checkbox is currently checked.
 * @param onCheckedChange Callback invoked when the user toggles the checkbox state.
 * @param modifier The [Modifier] to be applied to the row layout.
 */
@Composable
fun LabeledCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(
            text = label,
            style = ProjectFieldDefaults.labelStyle(),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}