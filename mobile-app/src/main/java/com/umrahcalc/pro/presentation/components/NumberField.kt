package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun CompactTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    backgroundColor: Color = Color.Transparent
) {
    var hasFocus by remember { mutableStateOf(false) }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        readOnly = readOnly,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        textStyle = TextStyle(fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .onFocusChanged { hasFocus = it.isFocused }
            .background(backgroundColor, RoundedCornerShape(6.dp))
            .border(
                width = if (hasFocus) 1.5.dp else 1.dp,
                color = if (hasFocus) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(6.dp)
            ),
        decorationBox = { innerTextField ->
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = if (hasFocus) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                innerTextField()
            }
        }
    )
}

@Composable
fun NumberField(
    value: BigDecimal?,
    onValueChange: (BigDecimal?) -> Unit,
    label: String,
    isDecimalAllowed: Boolean = true,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = "",
    backgroundColor: Color = Color.Transparent
) {
    var text by remember { mutableStateOf(value?.toInputText().orEmpty()) }
    var hasFocus by remember { mutableStateOf(false) }

    LaunchedEffect(value, hasFocus) {
        if (!hasFocus) {
            text = value?.toInputText().orEmpty()
        }
    }

    CompactTextField(
        value = text,
        onValueChange = { newText ->
            val sanitized = sanitizeNumberInput(newText, isDecimalAllowed)
            text = sanitized
            onValueChange(parseBigDecimal(sanitized, isDecimalAllowed))
        },
        label = label,
        modifier = modifier.onFocusChanged { hasFocus = it.isFocused },
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isDecimalAllowed) KeyboardType.Decimal else KeyboardType.Number
        ),
        backgroundColor = backgroundColor
    )
}

@Composable
fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    allowDecimal: Boolean = true,
    backgroundColor: Color = Color.Transparent
) {
    var text by remember { mutableStateOf(value) }
    var hasFocus by remember { mutableStateOf(false) }

    LaunchedEffect(value, hasFocus) {
        if (!hasFocus) {
            text = value
        }
    }

    CompactTextField(
        value = text,
        onValueChange = { newText ->
            val sanitized = sanitizeNumberInput(newText, allowDecimal)
            text = sanitized
            onValueChange(sanitized)
        },
        label = label,
        modifier = modifier.onFocusChanged { hasFocus = it.isFocused },
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        backgroundColor = backgroundColor
    )
}

internal fun parseBigDecimal(input: String, allowDecimal: Boolean): BigDecimal? {
    if (input.isBlank()) return null
    return try {
        val cleaned = sanitizeNumberInput(input, allowDecimal)
        if (cleaned.isBlank() || cleaned == ".") null
        else BigDecimal(cleaned).setScale(2, RoundingMode.HALF_UP)
    } catch (exception: Exception) {
        null
    }
}

private fun sanitizeNumberInput(input: String, allowDecimal: Boolean): String {
    val filtered = input.filterIndexed { index, char ->
        when {
            char.isDigit() -> true
            allowDecimal && char == '.' && input.indexOf('.') == index -> true
            else -> false
        }
    }
    if (!allowDecimal) return filtered
    val parts = filtered.split('.', limit = 2)
    if (parts.size == 1) return filtered
    val decimalPart = parts[1].take(2)
    return "${parts[0]}.$decimalPart"
}

private fun BigDecimal.toInputText(): String {
    return setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
}
