package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.TextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun NumberField(
    value: BigDecimal?,
    onValueChange: (BigDecimal?) -> Unit,
    label: String,
    isDecimalAllowed: Boolean = true,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String = ""
) {
    var text by remember { mutableStateOf(value?.toInputText().orEmpty()) }
    var hasFocus by remember { mutableStateOf(false) }

    LaunchedEffect(value, hasFocus) {
        if (!hasFocus) {
            text = value?.toInputText().orEmpty()
        }
    }

    TextField(
        value = text,
        onValueChange = { newText ->
            val sanitized = sanitizeNumberInput(newText, isDecimalAllowed)
            text = sanitized
            onValueChange(parseBigDecimal(sanitized, isDecimalAllowed))
        },
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { hasFocus = it.isFocused },
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        placeholder = {
            if (placeholder.isNotBlank()) {
                Text(placeholder)
            }
        },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isDecimalAllowed) KeyboardType.Decimal else KeyboardType.Number
        ),
        keyboardActions = KeyboardActions.Default
    )
}

@Composable
fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    allowDecimal: Boolean = true
) {
    var text by remember { mutableStateOf(value) }
    var hasFocus by remember { mutableStateOf(false) }

    LaunchedEffect(value, hasFocus) {
        if (!hasFocus) {
            text = value
        }
    }

    TextField(
        value = text,
        onValueChange = { newText ->
            val sanitized = sanitizeNumberInput(newText, allowDecimal)
            text = sanitized
            onValueChange(sanitized)
        },
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { hasFocus = it.isFocused },
        enabled = enabled,
        singleLine = true,
        label = { Text(label, style = androidx.compose.material3.MaterialTheme.typography.bodySmall) },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        keyboardActions = KeyboardActions.Default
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
