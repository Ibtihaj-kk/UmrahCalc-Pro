package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.domain.ValidationError

@Composable
fun HotelSection(
    title: String,
    hotels: List<HotelLineItem>,
    validationErrors: List<ValidationError>,
    onRemoveHotel: (Int) -> Unit,
    onHotelFieldChange: (Int, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ValidationErrorText(
            fieldName = "hotels",
            validationErrors = validationErrors,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )

        hotels.forEachIndexed { index, hotel ->
            HotelRow(
                nights = hotel.nights,
                rooms = hotel.rooms,
                rate = hotel.ratePerNight,
                onNightsChange = { onHotelFieldChange(index, "nights", it?.toString().orEmpty()) },
                onRoomsChange = { onHotelFieldChange(index, "rooms", it?.toString().orEmpty()) },
                onRateChange = { onHotelFieldChange(index, "ratePerNight", it?.toPlainString().orEmpty()) },
                onDelete = { onRemoveHotel(index) },
                showDelete = hotels.size > 1,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            if (index < hotels.size - 1) {
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), modifier = Modifier.padding(horizontal = 8.dp))
            }
        }
    }
}
