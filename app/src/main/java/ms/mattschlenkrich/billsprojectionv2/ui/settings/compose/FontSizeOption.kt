package ms.mattschlenkrich.billsprojectionv2.ui.settings.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/**
 * A composable row component pairing a radio button with a text label for selecting font size preferences.
 *
 * @param value The key string representing this font size option (e.g., "small", "normal").
 * @param labelRes String resource ID for the font size option label.
 * @param selectedFontSize The currently active font size preference key string.
 * @param onSelect Callback invoked when the user selects this font size option.
 */
@Composable
fun FontSizeOption(
    value: String,
    @StringRes labelRes: Int,
    selectedFontSize: String,
    onSelect: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        RadioButton(
            selected = (selectedFontSize == value),
            onClick = onSelect
        )
        Text(
            text = stringResource(id = labelRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}