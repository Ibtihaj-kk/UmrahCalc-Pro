package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.data.model.TransportType
import com.umrahcalc.pro.domain.ValidationError
import com.umrahcalc.pro.presentation.viewmodel.TransportItemUi
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun TransportSection(
    transportItems: List<TransportItemUi>,
    validationErrors: List<ValidationError>,
    onAddTransport: () -> Unit,
    onTransportTypeChange: (Int, TransportType) -> Unit,
    onTransportCostChange: (Int, String) -> Unit,
    onTransportCostPerPaxChange: (Int, String) -> Unit,
    onTransportPaxCountChange: (Int, String) -> Unit,
    onRemoveTransport: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        ValidationErrorText(
            fieldName = "transports",
            validationErrors = validationErrors,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        transportItems.forEachIndexed { index, transport ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = transport.type == TransportType.PRIVATE_FIXED,
                            onClick = { onTransportTypeChange(index, TransportType.PRIVATE_FIXED) },
                            label = { Text("PRIVATE") }
                        )
                        FilterChip(
                            selected = transport.type == TransportType.SHARED_PER_PERSON,
                            onClick = { onTransportTypeChange(index, TransportType.SHARED_PER_PERSON) },
                            label = { Text("SHARED") }
                        )
                    }
                    if (transportItems.size > 1) {
                        IconButton(onClick = { onRemoveTransport(index) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Transport",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                when (transport.type) {
                    TransportType.PRIVATE_FIXED -> {
                        NumberField(
                            label = "Cost (SAR)",
                            value = transport.cost.asText(),
                            onValueChange = { onTransportCostChange(index, it) }
                        )
                    }

                    TransportType.SHARED_PER_PERSON -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NumberField(
                                label = "Cost Per Person (SAR)",
                                value = transport.costPerPax.asText(),
                                onValueChange = { onTransportCostPerPaxChange(index, it) },
                                modifier = Modifier.weight(1f)
                            )
                            NumberField(
                                label = "PAX",
                                value = transport.paxCount?.toString().orEmpty(),
                                onValueChange = { onTransportPaxCountChange(index, it) },
                                modifier = Modifier.weight(1f),
                                allowDecimal = false
                            )
                        }
                    }
                }
            }
            if (index < transportItems.size - 1) {
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onAddTransport,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Transport", modifier = Modifier.padding(end = 4.dp))
                Text("Add Row")
            }
            Text(
                text = "Total: SAR ${transportTotal(transportItems).asDisplay()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun transportTotal(transportItems: List<TransportItemUi>): BigDecimal {
    return transportItems.fold(BigDecimal.ZERO) { acc, transport ->
        acc + when (transport.type) {
            TransportType.PRIVATE_FIXED -> transport.cost.orZero()
            TransportType.SHARED_PER_PERSON -> transport.costPerPax.orZero()
                .multiply((transport.paxCount ?: 0).toBigDecimal())
        }
    }.setScale(2, RoundingMode.HALF_UP)
}

private fun BigDecimal?.asText(): String = this.orZero().setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

private fun BigDecimal.asDisplay(): String = setScale(2, RoundingMode.HALF_UP).toPlainString()

private fun BigDecimal?.orZero(): BigDecimal = this ?: BigDecimal.ZERO
