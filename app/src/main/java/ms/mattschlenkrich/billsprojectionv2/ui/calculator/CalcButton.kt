package ms.mattschlenkrich.billsprojectionv2.ui.calculator

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A reusable calculator button component styled with rounded corners, bold typography,
 * and standard button elevation.
 *
 * @param text The text string displayed on the button face.
 * @param colors The [ButtonColors] used for the button's background and content states.
 * @param modifier The [Modifier] to be applied to the button.
 * @param onClick Callback invoked when the user clicks or taps the button.
 */
@Composable
fun CalcButton(
    text: String,
    colors: ButtonColors,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = colors,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}