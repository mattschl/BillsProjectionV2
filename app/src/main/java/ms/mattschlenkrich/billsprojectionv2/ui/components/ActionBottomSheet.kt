package ms.mattschlenkrich.billsprojectionv2.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Represents a single actionable option displayed in an action bottom sheet.
 *
 * @property text The display label for the action item.
 * @property icon Optional [ImageVector] icon displayed alongside the label text.
 * @property onClick Callback invoked when the user selects this action item.
 */
data class ActionOption(
    val text: String,
    val icon: ImageVector? = null,
    val onClick: () -> Unit,
)

/**
 * Holds state for driving the visibility, title, and options list of a managed action bottom sheet.
 */
class ActionSheetState {
    /** The title displayed at the top of the current action sheet. */
    var title by mutableStateOf("")

    /** The list of [ActionOption] items currently available in the sheet. */
    var options by mutableStateOf(emptyList<ActionOption>())

    /**
     * Displays the action bottom sheet with the specified title and list of options.
     *
     * @param title Header title for the action sheet.
     * @param options List of [ActionOption] items to present.
     */
    fun show(title: String, options: List<ActionOption>) {
        this.title = title
        this.options = options
    }

    /**
     * Dismisses the action sheet and clears its current title and options.
     */
    fun dismiss() {
        this.options = emptyList()
        this.title = ""
    }

    /**
     * Returns true if the action sheet currently has options and should be visible.
     */
    fun isVisible(): Boolean = options.isNotEmpty()
}

/**
 * Creates and remembers an instance of [ActionSheetState] preserved across recompositions.
 */
@Composable
fun rememberActionSheetState(): ActionSheetState {
    return remember { ActionSheetState() }
}

/**
 * A state-managed composable wrapper that displays an [ActionBottomSheet] whenever [state] is visible.
 *
 * @param state The [ActionSheetState] controlling visibility, title, and available options.
 * @param sheetState The Material 3 [SheetState] governing bottom sheet animations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagedActionBottomSheet(
    state: ActionSheetState,
    sheetState: SheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
) {
    if (state.isVisible()) {
        ActionBottomSheet(
            title = state.title,
            options = state.options,
            sheetState = sheetState,
            onDismissRequest = { state.dismiss() }
        )
    }
}

/**
 * A stateless composable that displays a Material 3 [ModalBottomSheet] containing a header title
 * and a list of clickable [ActionOption] rows.
 *
 * @param title Header text displayed at the top of the bottom sheet.
 * @param options List of [ActionOption] items rendered as clickable rows.
 * @param sheetState The Material 3 [SheetState] controlling sheet display state.
 * @param onDismissRequest Callback invoked when the user dismisses the bottom sheet or selects an option.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionBottomSheet(
    title: String,
    options: List<ActionOption>,
    sheetState: SheetState,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp) // Extra padding for navigation bar
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )
            HorizontalDivider()
            options.filter { it.text.isNotEmpty() }.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            option.onClick()
                            onDismissRequest()
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (option.icon != null) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .padding(end = 16.dp)
                        )
                    }
                    Text(
                        text = option.text,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}