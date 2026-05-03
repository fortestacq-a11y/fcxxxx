package com.agon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agon.app.ui.theme.AccentOrange
import com.agon.app.ui.theme.AgonAppTheme
import com.agon.app.ui.theme.DarkBackground
import com.agon.app.ui.theme.FunctionButtonBg
import com.agon.app.ui.theme.NumberButtonBg
import com.agon.app.ui.theme.OperatorButtonBg
import com.agon.app.ui.theme.TextPrimary
import com.agon.app.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AgonAppTheme {
                Surface(Modifier.fillMaxSize(), color = DarkBackground) {
                    CalculatorScreen()
                }
            }
        }
    }
}

data class CalcState(
    val display: String = "0",
    val expression: String = "",
    val firstOperand: Double? = null,
    val operator: String? = null,
    val waitingForSecondOperand: Boolean = false,
    val lastResult: Boolean = false,
)

@Composable
fun CalculatorScreen() {
    var state by remember { mutableStateOf(CalcState()) }

    fun onNumber(num: String) {
        state = when {
            state.lastResult -> CalcState(display = num, expression = num)
            state.waitingForSecondOperand -> state.copy(
                display = num,
                expression = state.expression + num,
                waitingForSecondOperand = false,
                lastResult = false,
            )
            state.display == "0" && num != "." -> state.copy(
                display = num,
                expression = if (state.expression.isEmpty() || state.expression == "0") num
                else state.expression.dropLast(1) + num,
                lastResult = false,
            )
            state.display.contains(".") && num == "." -> state
            state.display.length >= 12 -> state
            else -> state.copy(
                display = state.display + num,
                expression = state.expression + num,
                lastResult = false,
            )
        }
    }

    fun onOperator(op: String) {
        val opSymbol = when (op) {
            "+" -> " + "
            "-" -> " − "
            "×" -> " × "
            "÷" -> " ÷ "
            else -> " $op "
        }

        if (state.firstOperand != null && !state.waitingForSecondOperand && state.operator != null) {
            val second = state.display.toDoubleOrNull() ?: return
            val result = calculate(state.firstOperand!!, second, state.operator!!)
            val resultText = formatResult(result)
            state = CalcState(
                display = resultText,
                expression = "$resultText$opSymbol",
                firstOperand = result,
                operator = op,
                waitingForSecondOperand = true,
            )
        } else {
            val current = state.display.toDoubleOrNull() ?: return
            state = state.copy(
                expression = if (state.lastResult) "${formatResult(current)}$opSymbol"
                else state.expression + opSymbol,
                firstOperand = current,
                operator = op,
                waitingForSecondOperand = true,
                lastResult = false,
            )
        }
    }

    fun onEquals() {
        if (state.firstOperand == null || state.operator == null) return
        val second = state.display.toDoubleOrNull() ?: return
        val result = calculate(state.firstOperand!!, second, state.operator!!)
        val resultText = formatResult(result)
        state = CalcState(
            display = resultText,
            expression = "",
            lastResult = true,
        )
    }

    fun onClear() {
        state = CalcState()
    }

    fun onToggleSign() {
        if (state.display == "0") return
        val current = state.display.toDoubleOrNull() ?: return
        val toggled = -current
        val toggledText = formatResult(toggled)
        state = state.copy(display = toggledText, lastResult = false)
    }

    fun onPercent() {
        val current = state.display.toDoubleOrNull() ?: return
        val result = current / 100.0
        val resultText = formatResult(result)
        state = state.copy(display = resultText, lastResult = false)
    }

    fun onBackspace() {
        if (state.lastResult || state.display.length <= 1) {
            state = state.copy(display = "0")
            return
        }
        val newDisplay = state.display.dropLast(1).ifEmpty { "0" }
        state = state.copy(
            display = newDisplay,
            expression = if (state.expression.isNotEmpty()) state.expression.dropLast(1) else "",
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Display area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End,
        ) {
            // Expression
            Text(
                text = state.expression,
                fontSize = 20.sp,
                color = TextSecondary,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            )

            // Main display
            AnimatedContent(
                targetState = state.display,
                transitionSpec = {
                    (slideInVertically { it / 4 } + fadeIn()) togetherWith
                            (slideOutVertically { -it / 4 } + fadeOut())
                },
                label = "display",
            ) { displayText ->
                val fontSize = when {
                    displayText.length > 10 -> 40.sp
                    displayText.length > 7 -> 52.sp
                    else -> 64.sp
                }
                Text(
                    text = displayText,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Light,
                    color = TextPrimary,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }

        // Buttons grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Row 1: AC, +/-, %, ÷
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalcButton("AC", FunctionButtonBg, Color.Black, 1f, Modifier.weight(1f)) { onClear() }
                CalcButton("⌫", FunctionButtonBg, Color.Black, 1f, Modifier.weight(1f)) { onBackspace() }
                CalcButton("%", FunctionButtonBg, Color.Black, 1f, Modifier.weight(1f)) { onPercent() }
                CalcButton("÷", OperatorButtonBg, Color.White, 1f, Modifier.weight(1f),
                    isActive = state.operator == "÷" && state.waitingForSecondOperand) { onOperator("÷") }
            }

            // Row 2: 7, 8, 9, ×
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalcButton("7", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("7") }
                CalcButton("8", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("8") }
                CalcButton("9", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("9") }
                CalcButton("×", OperatorButtonBg, Color.White, 1f, Modifier.weight(1f),
                    isActive = state.operator == "×" && state.waitingForSecondOperand) { onOperator("×") }
            }

            // Row 3: 4, 5, 6, -
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalcButton("4", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("4") }
                CalcButton("5", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("5") }
                CalcButton("6", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("6") }
                CalcButton("-", OperatorButtonBg, Color.White, 1f, Modifier.weight(1f),
                    isActive = state.operator == "-" && state.waitingForSecondOperand) { onOperator("-") }
            }

            // Row 4: 1, 2, 3, +
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalcButton("1", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("1") }
                CalcButton("2", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("2") }
                CalcButton("3", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("3") }
                CalcButton("+", OperatorButtonBg, Color.White, 1f, Modifier.weight(1f),
                    isActive = state.operator == "+" && state.waitingForSecondOperand) { onOperator("+") }
            }

            // Row 5: +/-, 0, ., =
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalcButton("±", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onToggleSign() }
                CalcButton("0", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber("0") }
                CalcButton(".", NumberButtonBg, TextPrimary, 1f, Modifier.weight(1f)) { onNumber(".") }
                CalcButton("=", AccentOrange, Color.White, 1f, Modifier.weight(1f)) { onEquals() }
            }
        }
    }
}

@Composable
fun CalcButton(
    text: String,
    bgColor: Color,
    textColor: Color,
    aspectRatio: Float,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    onClick: () -> Unit,
) {
    val actualBg = if (isActive) Color.White else bgColor
    val actualText = if (isActive) AccentOrange else textColor

    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(CircleShape)
            .background(actualBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = if (text.length == 1) 28.sp else 22.sp,
            fontWeight = FontWeight.Medium,
            color = actualText,
        )
    }
}

private fun calculate(first: Double, second: Double, operator: String): Double {
    return when (operator) {
        "+" -> first + second
        "-" -> first - second
        "×" -> first * second
        "÷" -> if (second != 0.0) first / second else Double.NaN
        else -> second
    }
}

private fun formatResult(value: Double): String {
    if (value.isNaN()) return "Error"
    if (value.isInfinite()) return "Error"

    return if (value == value.toLong().toDouble() && value in -1e15..1e15) {
        value.toLong().toString()
    } else {
        val formatted = "%.10g".format(value)
        // Remove trailing zeros after decimal
        if (formatted.contains('.')) {
            formatted.trimEnd('0').trimEnd('.')
        } else {
            formatted
        }
    }
}
