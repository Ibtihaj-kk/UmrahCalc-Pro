package com.umrahcalc.pro.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.umrahcalc.pro.domain.ValidationError

@Composable
fun ValidationErrorText(
    fieldName: String,
    validationErrors: List<ValidationError>,
    modifier: Modifier = Modifier
) {
    val error = validationErrors.firstOrNull {
        it.fieldName == fieldName || it.fieldName.startsWith("$fieldName.")
    } ?: return

    Text(
        text = error.message,
        modifier = modifier,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall
    )
}
