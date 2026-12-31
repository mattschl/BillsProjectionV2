package ms.mattschlenkrich.billsprojectionv2.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing

/**
 * A composable screen that presents a calculator UI including a display area, calculation history,
 * a keypad grid of standard calculator buttons, and a transfer button to send the result back.
 *
 * @param displayValue The current text/numerical entry displayed on the primary calculator output.
 * @param formulaList A list of historical calculation formulas/steps displayed in a scrollable view.
 * @param transferResult The calculated result value formatted for transfer.
 * @param onDigitClick Callback invoked when a number, decimal point, or sign toggle button is clicked.
 * @param onOperatorClick Callback invoked when an arithmetic operator button (+, -, X, /) is clicked.
 * @param onEqualClick Callback invoked when the equals (=) button is clicked.
 * @param onClearClick Callback invoked when the clear (C) button is clicked.
 * @param onClearAllClick Callback invoked when the clear all (CA) button is clicked.
 * @param onBackspaceClick Callback invoked when the backspace (&lt;-) button is clicked.
 * @param onTransferClick Callback invoked when the transfer button is clicked to send the result back.
 */
@Composable
fun CalculatorScreen(
    displayValue: String,
    formulaList: List<String>,
    transferResult: Double,
    onDigitClick: (String) -> Unit,
    onOperatorClick: (String) -> Unit,
    onEqualClick: () -> Unit,
    onClearClick: () -> Unit,
    onClearAllClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onTransferClick: () -> Unit,
) {
    val nf = LocalNumberFunctions.current
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        val spacing = LocalDensitySpacing.current
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(spacing.extraLarge)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = displayValue,
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.medium),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(spacing.medium))

            val listState = rememberLazyListState()
            LaunchedEffect(formulaList.size) {
                if (formulaList.isNotEmpty()) {
                    listState.animateScrollToItem(formulaList.size - 1)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(spacing.medium),
                state = listState
            ) {
                items(formulaList) { formula ->
                    Text(
                        text = formula,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.extraLarge))

            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val buttonModifier = Modifier
                    .size(64.dp)
                val primaryButtonColors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
                val secondaryButtonColors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                    CalcButton("7", secondaryButtonColors, buttonModifier) { onDigitClick("7") }
                    CalcButton("8", secondaryButtonColors, buttonModifier) { onDigitClick("8") }
                    CalcButton("9", secondaryButtonColors, buttonModifier) { onDigitClick("9") }
                    CalcButton(
                        "/",
                        primaryButtonColors,
                        buttonModifier
                    ) { onOperatorClick("/") }
                    CalcButton("<-", primaryButtonColors, buttonModifier) { onBackspaceClick() }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                    CalcButton("4", secondaryButtonColors, buttonModifier) { onDigitClick("4") }
                    CalcButton("5", secondaryButtonColors, buttonModifier) { onDigitClick("5") }
                    CalcButton("6", secondaryButtonColors, buttonModifier) { onDigitClick("6") }
                    CalcButton(
                        "X",
                        primaryButtonColors,
                        buttonModifier
                    ) { onOperatorClick("X") }
                    CalcButton("C", primaryButtonColors, buttonModifier) { onClearClick() }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                    CalcButton("1", secondaryButtonColors, buttonModifier) { onDigitClick("1") }
                    CalcButton("2", secondaryButtonColors, buttonModifier) { onDigitClick("2") }
                    CalcButton("3", secondaryButtonColors, buttonModifier) { onDigitClick("3") }
                    CalcButton(
                        "-",
                        primaryButtonColors,
                        buttonModifier
                    ) { onOperatorClick("-") }
                    CalcButton("CA", primaryButtonColors, buttonModifier) { onClearAllClick() }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                    CalcButton(".", secondaryButtonColors, buttonModifier) { onDigitClick(".") }
                    CalcButton("0", secondaryButtonColors, buttonModifier) { onDigitClick("0") }
                    CalcButton("+/-", secondaryButtonColors, buttonModifier) { onDigitClick("-") }
                    CalcButton(
                        "+",
                        primaryButtonColors,
                        buttonModifier
                    ) { onOperatorClick("+") }
                    CalcButton("=", primaryButtonColors, buttonModifier) { onEqualClick() }
                }
            }

            Spacer(modifier = Modifier.height(spacing.section))

            Button(
                onClick = onTransferClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Text(
                    text = "TRANSFER ${nf.getDollarsFromDouble(transferResult)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}