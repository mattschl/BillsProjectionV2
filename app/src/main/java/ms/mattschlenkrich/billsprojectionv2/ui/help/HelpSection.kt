package ms.mattschlenkrich.billsprojectionv2.ui.help

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * A reusable composable section component for displaying a help topic title and body content.
 *
 * @param titleRes String resource ID for the section header title.
 * @param contentRes String resource ID for the section instruction body text.
 */
@Composable
fun HelpSection(
    @StringRes titleRes: Int,
    @StringRes contentRes: Int,
) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(
            text = stringResource(id = titleRes),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp)
        )
        Text(
            text = stringResource(id = contentRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(8.dp),
            textAlign = TextAlign.Start
        )
    }
}