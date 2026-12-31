package ms.mattschlenkrich.billsprojectionv2.ui.calculator

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation

/**
 * A custom outlined text field component accepting a [String] value.
 *
 * Automatically selects all text upon gaining focus, uses project styling defaults from [ProjectFieldDefaults],
 * and renders a Material 3 [OutlinedTextFieldDefaults.DecorationBox] container.
 *
 * @param value The input text string to display.
 * @param onValueChange Callback invoked when the user modifies the text value.
 * @param modifier The [Modifier] to be applied to the text field container.
 * @param enabled Controls whether the text field is interactive.
 * @param readOnly Controls whether the text field is readable but non-editable.
 * @param textStyle The [TextStyle] applied to the input text.
 * @param label Optional text string displayed as the field label.
 * @param placeholder Optional composable displayed when the text field is empty.
 * @param leadingIcon Optional leading icon composable shown before the text.
 * @param trailingIcon Optional trailing icon composable shown after the text.
 * @param prefix Optional prefix composable shown before the input text.
 * @param suffix Optional suffix composable shown after the input text.
 * @param supportingText Optional supporting or error text composable displayed below the field.
 * @param isError Indicates if the text field is in an error state.
 * @param visualTransformation Transforms the visual representation of input text.
 * @param keyboardOptions Keyboard options configuring layout, auto-capitalization, and input types.
 * @param keyboardActions Keyboard actions responding to IME action keys.
 * @param singleLine When true, restricts input to a single line.
 * @param maxLines The maximum number of visible text lines.
 * @param minLines The minimum number of visible text lines.
 * @param interactionSource The [MutableInteractionSource] tracking user interaction states.
 * @param shape The border [Shape] of the field container.
 * @param colors The [TextFieldColors] configuring field colors across various states.
 * @param contentPadding The inner [PaddingValues] within the field container.
 */
@Composable
fun ProjectTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = ProjectFieldDefaults.textStyle(),
    label: String? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    @Suppress("DEPRECATION") visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = ProjectFieldDefaults.shape(),
    colors: TextFieldColors = ProjectFieldDefaults.colors(),
    contentPadding: PaddingValues = ProjectFieldDefaults.contentPadding(),
) {
    val isFocused by interactionSource.collectIsFocusedAsState()
    var textFieldValueState by remember {
        mutableStateOf(TextFieldValue(text = value))
    }

    LaunchedEffect(value) {
        if (textFieldValueState.text != value) {
            textFieldValueState = textFieldValueState.copy(
                text = value,
                selection = TextRange(value.length)
            )
        }
    }

    LaunchedEffect(isFocused) {
        if (isFocused && !readOnly) {
            textFieldValueState = textFieldValueState.copy(
                selection = TextRange(0, textFieldValueState.text.length)
            )
        }
    }

    BasicTextField(
        value = textFieldValueState,
        onValueChange = {
            if (!readOnly) {
                textFieldValueState = it
                if (value != it.text) {
                    onValueChange(it.text)
                }
            }
        },
        modifier = modifier
            .fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(
            color = if (textStyle.color != Color.Unspecified) textStyle.color else MaterialTheme.colorScheme.onSurface
        ),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        decorationBox = @Composable { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = textFieldValueState.text,
                innerTextField = innerTextField,
                enabled = enabled,
                singleLine = singleLine,
                visualTransformation = visualTransformation,
                interactionSource = interactionSource,
                label = if (label != null) {
                    {
                        Text(
                            text = label,
                            style = ProjectFieldDefaults.labelStyle()
                        )
                    }
                } else null,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                colors = colors,
                contentPadding = contentPadding,
                container = {
                    OutlinedTextFieldDefaults.Container(
                        enabled = enabled,
                        isError = isError,
                        interactionSource = interactionSource,
                        colors = colors,
                        shape = shape
                    )
                }
            )
        }
    )
}

/**
 * A custom outlined text field component accepting a stateful [TextFieldValue].
 *
 * Automatically selects all text upon gaining focus, uses project styling defaults from [ProjectFieldDefaults],
 * and renders a Material 3 [OutlinedTextFieldDefaults.DecorationBox] container.
 *
 * @param value The current stateful [TextFieldValue] representing text, cursor, and selection.
 * @param onValueChange Callback invoked when the user modifies text or selection state.
 * @param modifier The [Modifier] to be applied to the text field container.
 * @param enabled Controls whether the text field is interactive.
 * @param readOnly Controls whether the text field is readable but non-editable.
 * @param textStyle The [TextStyle] applied to the input text.
 * @param label Optional text string displayed as the field label.
 * @param placeholder Optional composable displayed when the text field is empty.
 * @param leadingIcon Optional leading icon composable shown before the text.
 * @param trailingIcon Optional trailing icon composable shown after the text.
 * @param prefix Optional prefix composable shown before the input text.
 * @param suffix Optional suffix composable shown after the input text.
 * @param supportingText Optional supporting or error text composable displayed below the field.
 * @param isError Indicates if the text field is in an error state.
 * @param visualTransformation Transforms the visual representation of input text.
 * @param keyboardOptions Keyboard options configuring layout, auto-capitalization, and input types.
 * @param keyboardActions Keyboard actions responding to IME action keys.
 * @param singleLine When true, restricts input to a single line.
 * @param maxLines The maximum number of visible text lines.
 * @param minLines The minimum number of visible text lines.
 * @param interactionSource The [MutableInteractionSource] tracking user interaction states.
 * @param shape The border [Shape] of the field container.
 * @param colors The [TextFieldColors] configuring field colors across various states.
 * @param contentPadding The inner [PaddingValues] within the field container.
 */
@Composable
fun ProjectTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = ProjectFieldDefaults.textStyle(),
    label: String? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    @Suppress("DEPRECATION") visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    shape: Shape = ProjectFieldDefaults.shape(),
    colors: TextFieldColors = ProjectFieldDefaults.colors(),
    contentPadding: PaddingValues = ProjectFieldDefaults.contentPadding(),
) {
    val isFocused by interactionSource.collectIsFocusedAsState()

    LaunchedEffect(isFocused) {
        if (isFocused) {
            onValueChange(
                value.copy(
                    selection = TextRange(0, value.text.length)
                )
            )
        }
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(
            color = if (textStyle.color != Color.Unspecified) textStyle.color else MaterialTheme.colorScheme.onSurface
        ),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        decorationBox = @Composable { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = value.text,
                innerTextField = innerTextField,
                enabled = enabled,
                singleLine = singleLine,
                visualTransformation = visualTransformation,
                interactionSource = interactionSource,
                label = if (label != null) {
                    {
                        Text(
                            text = label,
                            style = ProjectFieldDefaults.labelStyle()
                        )
                    }
                } else null,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                prefix = prefix,
                suffix = suffix,
                supportingText = supportingText,
                isError = isError,
                colors = colors,
                contentPadding = contentPadding,
                container = {
                    OutlinedTextFieldDefaults.Container(
                        enabled = enabled,
                        isError = isError,
                        interactionSource = interactionSource,
                        colors = colors,
                        shape = shape
                    )
                }
            )
        }
    )
}