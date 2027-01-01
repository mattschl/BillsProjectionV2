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
 * A composable row component pairing a radio button with a text label for selecting app theme mode preferences.
 *
 * @param value The key string representing this theme mode option (e.g., "system", "light", "dark").
 * @param labelRes String resource ID for the theme mode option label.
 * @param selectedThemeMode The currently active theme mode key string.
 * @param onSelect Callback invoked when the user selects this theme mode option.
 */
@Composable
fun ThemeOption(
    value: String,
    @StringRes labelRes: Int,
    selectedThemeMode: String,
    onSelect: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        RadioButton(
            selected = (selectedThemeMode == value),
            onClick = onSelect
        )
        Text(
            text = stringResource(id = labelRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}