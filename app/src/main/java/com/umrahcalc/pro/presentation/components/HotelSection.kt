package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.domain.ValidationError
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun HotelSection(
    title: String,
    hotels: List<HotelLineItem>,
    validationErrors: List<ValidationError>,
    onAddHotel: () -> Unit,
    onRemoveHotel: (Int) -> Unit,
    onHotelFieldChange: (Int, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ValidationErrorText(
            fieldName = "hotels",
            validationErrors = validationErrors,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        HotelSectionHeader()
        hotels.forEachIndexed { index, hotel ->
            HotelRow(
                nights = hotel.nights,
                rooms = hotel.rooms,
                rate = hotel.ratePerNight,
                onNightsChange = { onHotelFieldChange(index, "nights", it?.toString().orEmpty()) },
                onRoomsChange = { onHotelFieldChange(index, "rooms", it?.toString().orEmpty()) },
                onRateChange = { onHotelFieldChange(index, "ratePerNight", it?.toPlainString().orEmpty()) },
                onDelete = { onRemoveHotel(index) },
                showDelete = hotels.size > 1
            )
            if (index < hotels.size - 1) {
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onAddHotel,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.padding(end = 4.dp))
                Text("Add Row")
            }

            Text(
                text = "Total: SAR ${hotelTotal(hotels).asDisplay()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun hotelTotal(hotels: List<HotelLineItem>): BigDecimal {
    return hotels.fold(BigDecimal.ZERO) { acc, hotel ->
        acc + hotel.totalCost
    }.setScale(2, RoundingMode.HALF_UP)
}

private fun BigDecimal.asDisplay(): String = setScale(2, RoundingMode.HALF_UP).toPlainString()
