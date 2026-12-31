package ms.mattschlenkrich.billsprojectionv2.ui.calculator

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Contains default styling configurations, color schemes, typography, shapes, and padding
 * for project text fields and input components.
 */
object ProjectFieldDefaults {
    /**
     * Calculates a scaled icon size based on the current body medium typography font size in [MaterialTheme].
     *
     * @return The calculated icon size in [Dp].
     */
    @Composable
    fun iconSize(): Dp {
        val fontSize = MaterialTheme.typography.bodyMedium.fontSize
        return with(LocalDensity.current) {
            fontSize.toDp() * 1.25f
        }
    }

    /**
     * Returns the default shape used by outlined text fields.
     */
    @Composable
    fun shape(): Shape = OutlinedTextFieldDefaults.shape

    /**
     * Returns the default [OutlinedTextFieldDefaults.colors] mapped to the current [MaterialTheme.colorScheme].
     */
    @Composable
    fun colors() = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        errorTextColor = MaterialTheme.colorScheme.onSurface,
        errorLabelColor = MaterialTheme.colorScheme.error,
        errorBorderColor = MaterialTheme.colorScheme.error,
        cursorColor = MaterialTheme.colorScheme.primary
    )

    /**
     * Returns standard content padding for text fields.
     */
    @Composable
    fun contentPadding(): PaddingValues = OutlinedTextFieldDefaults.contentPaddingWithLabel(
        start = 8.dp,
        top = 4.dp,
        end = 8.dp,
        bottom = 4.dp,
    )

    /**
     * Returns compact content padding with reduced end padding, suitable for fields with trailing icons.
     */
    @Composable
    fun compactContentPadding(): PaddingValues = OutlinedTextFieldDefaults.contentPaddingWithLabel(
        start = 8.dp,
        top = 4.dp,
        end = 2.dp,
        bottom = 4.dp,
    )

    /**
     * Returns the default text style for field input text.
     */
    @Composable
    fun textStyle(): TextStyle = MaterialTheme.typography.bodyMedium.copy(
        color = MaterialTheme.colorScheme.onSurface
    )

    /**
     * Returns the default text style for field labels.
     */
    @Composable
    fun labelStyle(): TextStyle = MaterialTheme.typography.labelMedium.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    /**
     * Returns a bold title text style for field headers or main text.
     */
    @Composable
    fun titleStyle(): TextStyle = MaterialTheme.typography.titleMedium.copy(
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
}