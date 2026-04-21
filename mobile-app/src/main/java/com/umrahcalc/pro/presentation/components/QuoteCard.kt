package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteStatus
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun QuoteCard(
    quote: Quote,
    expiryDays: Int?,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onAccept: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                StatusBadge(status = quote.status)
                if (quote.status == QuoteStatus.SENT && expiryDays != null) {
                    ExpiryBadge(days = expiryDays)
                }
            }

            Text(
                text = quote.customer.name.ifBlank { "Unnamed Customer" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "PAX: ${quote.pax}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Departure: ${formatDate(quote.dates.departureDate)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Makkah: ${quote.hotelsMakkah.sumOf { it.nights }}N | Madinah: ${quote.hotelsMadinah.sumOf { it.nights }}N",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "PKR ${quote.calculatedCosts.agentFinalPricePkr.asCurrency()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            androidx.compose.material3.Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text("Edit")
                }
                if (quote.status == QuoteStatus.DRAFT || quote.status == QuoteStatus.SENT) {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981) // Emerald Green
                        )
                    ) {
                        Text("Accept")
                    }
                }
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier.weight(1f),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text("Share")
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: QuoteStatus) {
    AssistChip(
        onClick = {},
        label = { Text(status.name) },
        colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
            containerColor = when (status) {
                QuoteStatus.DRAFT -> Color(0xFFE0E0E0)
                QuoteStatus.SENT -> Color(0xFFBBDEFB)
                QuoteStatus.ACCEPTED -> Color(0xFFC8E6C9)
                QuoteStatus.EXPIRED -> Color(0xFFFFCDD2)
                QuoteStatus.BOOKED -> Color(0xFFE1BEE7)
            }
        )
    )
}

@Composable
private fun ExpiryBadge(days: Int) {
    AssistChip(
        onClick = {},
        label = {
            Text(
                if (days == 0) "Expires today" else "Expires in $days days"
            )
        },
        colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
            containerColor = Color(0xFFFFF59D)
        )
    )
}

private fun formatDate(timestamp: Long): String {
    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
}

private fun BigDecimal.asCurrency(): String {
    return setScale(2, RoundingMode.HALF_UP).toPlainString()
}
