package ms.mattschlenkrich.billsprojectionv2.ui.calculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import ms.mattschlenkrich.billsprojectionv2.common.functions.CalculatorLogic
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity

/**
 * A stateful wrapper composable that manages state and business logic for [CalculatorScreen].
 *
 * Handles calculator entry states, step-by-step math calculation logic via [CalculatorLogic],
 * formula tracking history, initial transfer number retrieval from [MainActivity.mainViewModel],
 * and navigation response upon transferring the calculation result.
 *
 * @param mainActivity The host [MainActivity] providing access to shared view model state.
 * @param navController The [NavController] used to pop the backstack when transferring the result.
 */
@Composable
fun CalculatorScreenWrapper(
    mainActivity: MainActivity,
    navController: NavController,
) {
    val mainViewModel = mainActivity.mainViewModel
    val nf = LocalNumberFunctions.current

    var displayValue by remember { mutableStateOf("0") }
    val formulaList = remember { mutableStateListOf("") }
    val operatorList = remember { mutableStateListOf("") }
    val prevNumberList = remember { mutableStateListOf(0.0) }
    val resultList = remember { mutableStateListOf(0.0) }
    var currentCounter by remember { mutableIntStateOf(0) }
    var transferResult by remember { mutableDoubleStateOf(0.0) }

    fun performMath() {
        val curNumber = if (displayValue == "0" || displayValue == "-0") {
            0.0
        } else {
            nf.getDoubleFromDollars(displayValue)
        }

        if (operatorList.isEmpty() || operatorList[currentCounter] == "") {
            if (formulaList.isEmpty()) {
                formulaList.add(nf.getNumberFromDouble(curNumber))
                resultList.add(curNumber)
                operatorList.add("")
                prevNumberList.add(0.0)
            } else {
                formulaList[currentCounter] = nf.getNumberFromDouble(curNumber)
                resultList[currentCounter] = curNumber
            }
        } else {
            val prev = prevNumberList[currentCounter]
            val op = operatorList[currentCounter]
            val result = CalculatorLogic.calculate(prev, curNumber, op)
            resultList[currentCounter] = result
            formulaList[currentCounter] =
                CalculatorLogic.formatFormula(prev, curNumber, op, result, nf)
        }
        transferResult = resultList[currentCounter]
    }

    LaunchedEffect(Unit) {
        val transferNum = mainViewModel.getTransferNum()
        if (transferNum != null && !transferNum.isNaN()) {
            displayValue = nf.getNumberFromDouble(transferNum)
            performMath()
        }
    }

    fun addDigit(digit: String) {
        displayValue = CalculatorLogic.addDigit(displayValue, digit)
        performMath()
    }

    fun performOperatorAction(operation: String) {
        if (operatorList[currentCounter] == "") {
            prevNumberList[currentCounter] = if (displayValue == "0" || displayValue == "-0") {
                0.0
            } else {
                nf.getDoubleFromDollars(displayValue)
            }
            operatorList[currentCounter] = operation
            displayValue = "0"
        } else {
            if (displayValue == "0" || displayValue == "-0") {
                operatorList[currentCounter] = operation
            } else {
                val result = resultList[currentCounter]
                currentCounter++
                prevNumberList.add(result)
                operatorList.add(operation)
                formulaList.add("")
                resultList.add(result)
                displayValue = "0"
            }
        }
        performMath()
    }

    fun performEqualAction() {
        currentCounter += 1
        displayValue = nf.getNumberFromDouble(resultList[currentCounter - 1])
        prevNumberList.add(0.0)
        operatorList.add("")
        formulaList.add("")
        resultList.add(0.0)
        performMath()
    }

    fun clearAll() {
        if (currentCounter < prevNumberList.size) {
            prevNumberList[currentCounter] = 0.0
            operatorList[currentCounter] = ""
        }
        displayValue = "0"
        performMath()
    }

    fun clear() {
        displayValue = "0"
        performMath()
    }

    fun performBackspace() {
        displayValue = CalculatorLogic.backspace(displayValue)
        performMath()
    }

    CalculatorScreen(
        displayValue = displayValue,
        formulaList = formulaList,
        transferResult = transferResult,
        onDigitClick = { addDigit(it) },
        onOperatorClick = { performOperatorAction(it) },
        onEqualClick = { performEqualAction() },
        onClearClick = { clear() },
        onClearAllClick = { clearAll() },
        onBackspaceClick = { performBackspace() },
        onTransferClick = {
            val curNum = if (displayValue == "0" || displayValue == "-0") {
                0.0
            } else {
                nf.getDoubleFromDollars(displayValue)
            }
            val finalTransfer = if (transferResult != 0.0) transferResult else curNum
            mainViewModel.setTransferNum(finalTransfer)
            navController.popBackStack()
        }
    )
}