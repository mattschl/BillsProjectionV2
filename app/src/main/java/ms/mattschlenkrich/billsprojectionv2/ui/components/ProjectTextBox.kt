package ms.mattschlenkrich.billsprojectionv2.ui.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectFieldDefaults
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField

/**
 * A read-only click-sensitive text box component styled like a [ProjectTextField].
 *
 * Overlays a transparent touch container over a [ProjectTextField] to capture click and optional
 * long-click gestures. Useful for fields that trigger pickers, dialogs, or dropdown menus upon selection.
 *
 * @param value The text string displayed inside the box.
 * @param modifier The [Modifier] to be applied to the outer layout container.
 * @param onValueChange Callback invoked if the text value changes.
 * @param onLongClick Optional callback invoked when the user performs a long press on the box.
 * @param onClick Callback invoked when the user clicks or taps the box.
 * @param label Optional text string displayed as the field label.
 * @param leadingIcon Optional leading icon composable shown before the text.
 * @param trailingIcon Optional trailing icon composable shown after the text.
 * @param textStyle The [TextStyle] applied to the displayed text.
 * @param isError Indicates if the field is in an error state.
 * @param shape The border [Shape] of the field container.
 * @param readOnly Controls whether the underlying text field is read-only (defaults to true).
 */
@Composable
fun ProjectTextBox(
    value: String,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit = {},
    label: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    textStyle: TextStyle = ProjectFieldDefaults.textStyle(),
    isError: Boolean = false,
    shape: Shape = ProjectFieldDefaults.shape(),
    readOnly: Boolean = true,
) {
    Box(
        modifier = modifier
    ) {
        ProjectTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier,
            label = label,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            textStyle = textStyle,
            isError = isError,
            shape = shape,
            readOnly = readOnly
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
        )
    }
}