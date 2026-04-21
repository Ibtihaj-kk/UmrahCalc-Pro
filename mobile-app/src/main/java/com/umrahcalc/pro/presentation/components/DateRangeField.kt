package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DateRangeField(
    startLabel: String,
    endLabel: String,
    startDate: Long?,
    endDate: Long?,
    onRangeSelected: (Long?, Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DatePickerField(
            label = startLabel,
            value = startDate,
            onDateSelected = { onRangeSelected(it, endDate) },
            modifier = Modifier.weight(1f)
        )
        DatePickerField(
            label = endLabel,
            value = endDate,
            onDateSelected = { onRangeSelected(startDate, it) },
            modifier = Modifier.weight(1f)
        )
    }
}
