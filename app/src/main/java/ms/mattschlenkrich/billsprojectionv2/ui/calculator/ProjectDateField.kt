package ms.mattschlenkrich.billsprojectionv2.ui.calculator

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions

/**
 * A custom composable date field component with auto-formatting "YYYY-MM-DD" input
 * and a calendar icon button that triggers a native Android [DatePickerDialog].
 *
 * @param value The current date string value (expected in "YYYY-MM-DD" format).
 * @param label The label text displayed above or inside the date field.
 * @param onValueChange Callback invoked when the date value changes via direct typing or picker selection.
 * @param modifier The [Modifier] to be applied to the field layout.
 */
@Composable
fun ProjectDateField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val df = remember { DateFunctions() }

    fun showDatePicker() {
        val curDate = if (value.contains("-") && value.split("-").size == 3) {
            value
        } else {
            df.getCurrentDateAsString()
        }
        val curDateAll = curDate.split("-")
        val year = curDateAll.getOrNull(0)?.toIntOrNull() ?: 2026
        val month = (curDateAll.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val day = curDateAll.getOrNull(2)?.toIntOrNull() ?: 1

        DatePickerDialog(
            context,
            { _, pickedYear, monthOfYear, dayOfMonth ->
                val pickedMonth = monthOfYear + 1
                onValueChange(
                    "$pickedYear-${pickedMonth.toString().padStart(2, '0')}-${
                        dayOfMonth.toString().padStart(2, '0')
                    }"
                )
            },
            year,
            month,
            day
        ).apply {
            setTitle(label)
            show()
        }
    }

    ProjectTextField(
        value = value,
        onValueChange = { input ->
            val formatted = formatDateInput(input)
            onValueChange(formatted)
        },
        modifier = modifier,
        label = label,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        contentPadding = ProjectFieldDefaults.compactContentPadding(),
        trailingIcon = {
            IconButton(
                onClick = { showDatePicker() },
                modifier = Modifier.size(ProjectFieldDefaults.iconSize() + 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = label,
                    modifier = Modifier.size(ProjectFieldDefaults.iconSize())
                )
            }
        }
    )
}

/**
 * Formats a raw user input string into a standard "YYYY-MM-DD" date pattern as digits are entered.
 *
 * @param input The raw input string typed by the user.
 * @return A formatted date string with hyphens separating year, month, and day components.
 */
private fun formatDateInput(input: String): String {
    val trimmed = input.trim()
    if (trimmed == "0" || trimmed == "0000-00-00") return "0"

    val digits = input.filter { it.isDigit() }.take(8)
    return when {
        digits.length <= 4 -> digits
        digits.length <= 6 -> "${digits.substring(0, 4)}-${digits.substring(4)}"
        else -> "${digits.substring(0, 4)}-${digits.substring(4, 6)}-${digits.substring(6)}"
    }
}