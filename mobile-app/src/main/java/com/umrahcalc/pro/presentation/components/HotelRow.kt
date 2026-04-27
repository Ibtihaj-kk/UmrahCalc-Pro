package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.math.BigDecimal

@Composable
fun HotelRow(
    nights: Int?,
    rooms: Int?,
    rate: BigDecimal?,
    onNightsChange: (Int?) -> Unit,
    onRoomsChange: (Int?) -> Unit,
    onRateChange: (BigDecimal?) -> Unit,
    onDelete: () -> Unit,
    showDelete: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NumberField(
            value = nights?.toBigDecimal(),
            onValueChange = { onNightsChange(it?.toInt()) },
            label = "Nights",
            isDecimalAllowed = false,
            modifier = Modifier.weight(1f)
        )
        NumberField(
            value = rooms?.toBigDecimal(),
            onValueChange = { onRoomsChange(it?.toInt()) },
            label = "Rooms",
            isDecimalAllowed = false,
            modifier = Modifier.weight(1f),
            backgroundColor = androidx.compose.ui.graphics.Color(0xFFFFF9C4)
        )
        NumberField(
            value = rate,
            onValueChange = onRateChange,
            label = "Rate (SAR)",
            isDecimalAllowed = true,
            modifier = Modifier.weight(1.5f)
        )
        if (showDelete) {
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
