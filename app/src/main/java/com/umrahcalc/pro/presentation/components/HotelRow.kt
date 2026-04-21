package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.presentation.theme.ErrorRed
import com.umrahcalc.pro.presentation.theme.TextSecondary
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
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
            modifier = Modifier.weight(1f)
        )
        NumberField(
            value = rate,
            onValueChange = onRateChange,
            label = "Rate (SAR)",
            isDecimalAllowed = true,
            modifier = Modifier.weight(1.5f)
        )
        if (showDelete) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = ErrorRed
                )
            }
        }
    }
}

@Composable
fun HotelSectionHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Nights", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = TextSecondary)
        Text("Rooms", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = TextSecondary)
        Text("Rate (SAR)", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, color = TextSecondary)
        Spacer(modifier = Modifier.width(48.dp))
    }
}
