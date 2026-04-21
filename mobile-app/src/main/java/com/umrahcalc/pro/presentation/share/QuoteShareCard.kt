package com.umrahcalc.pro.presentation.share

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.TransportType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val DarkGreen = Color(0xFF2E7D32)
private val LightGreen = Color(0xFFE8F5E9)
private val MediumGreen = Color(0xFF4CAF50)
private val DividerGray = Color(0xFFE0E0E0)
private val SubtleGray = Color(0xFFF5F5F5)
private val BodyTextColor = Color(0xFF424242)
private val LabelTextColor = Color(0xFF757575)
private val OrangeWarning = Color(0xFFE65100)
private val SectionBg = Color(0xFFFAFAFA)
private val TotalHighlightBg = Color(0xFFE8F5E9)
private val GrandTotalBg = Color(0xFF1B5E20)

@Composable
fun QuoteShareCard(
    quote: Quote,
    modifier: Modifier = Modifier
) {
    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(0.dp)
    ) {
        // ── HEADER ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkGreen)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🕋  UmrahCalc Pro",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Travel Quote",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.85f),
                    letterSpacing = 0.5.sp
                )
            }
        }

        // ── CUSTOMER INFO ──
        SectionContainer {
            InfoRow(label = "CUSTOMER", value = quote.customer.name.ifBlank { "—" })
            InfoRow(label = "PAX", value = quote.pax.toString())

            val depDate = formatTimestamp(quote.dates.departureDate, dateFormatter)
            val arrDate = formatTimestamp(quote.dates.arrivalDate, dateFormatter)
            val totalNights = quote.dates.totalDays
            InfoRow(
                label = "DATE",
                value = "$depDate – $arrDate ($totalNights nights)"
            )
        }

        SectionDivider()

        // ── MAKKAH HOTELS ──
        val makkahNights = quote.hotelsMakkah.sumOf { it.nights }
        if (quote.hotelsMakkah.isNotEmpty()) {
            SectionHeader(title = "MAKKAH ($makkahNights nights)")
            SectionContainer {
                quote.hotelsMakkah.forEachIndexed { index, hotel ->
                    Text(
                        text = "• Hotel ${index + 1}: ${hotel.nights} nights, ${hotel.rooms} room${if (hotel.rooms != 1) "s" else ""} @ SAR ${hotel.ratePerNight.asCurrency()}/night",
                        fontSize = 13.sp,
                        color = BodyTextColor,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                TotalRow(
                    label = "Total",
                    value = "SAR ${quote.hotelsMakkah.sumTotal().asCurrency()}"
                )
            }
            SectionDivider()
        }

        // ── MADINAH HOTELS ──
        val madinahNights = quote.hotelsMadinah.sumOf { it.nights }
        if (quote.hotelsMadinah.isNotEmpty()) {
            SectionHeader(title = "MADINAH ($madinahNights nights)")
            SectionContainer {
                quote.hotelsMadinah.forEachIndexed { index, hotel ->
                    Text(
                        text = "• Hotel ${index + 1}: ${hotel.nights} nights, ${hotel.rooms} room${if (hotel.rooms != 1) "s" else ""} @ SAR ${hotel.ratePerNight.asCurrency()}/night",
                        fontSize = 13.sp,
                        color = BodyTextColor,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                TotalRow(
                    label = "Total",
                    value = "SAR ${quote.hotelsMadinah.sumTotal().asCurrency()}"
                )
            }
            SectionDivider()
        }

        // ── TRANSPORT ──
        if (quote.transports.isNotEmpty()) {
            SectionHeader(title = "TRANSPORT")
            SectionContainer {
                quote.transports.forEachIndexed { index, transport ->
                    val typeLabel = when (transport.type) {
                        TransportType.PRIVATE_FIXED -> "Private (Fixed)"
                        TransportType.SHARED_PER_PERSON -> "Shared (Per Person)"
                    }
                    val costText = when (transport.type) {
                        TransportType.PRIVATE_FIXED -> "SAR ${transport.cost.asCurrency()}"
                        TransportType.SHARED_PER_PERSON -> "SAR ${(transport.costPerPax ?: transport.cost).asCurrency()}/pax"
                    }
                    Text(
                        text = "• $typeLabel: $costText",
                        fontSize = 13.sp,
                        color = BodyTextColor,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                val transportTotal = quote.transports.fold(BigDecimal.ZERO) { acc, t -> acc + t.totalCost }
                TotalRow(
                    label = "Total",
                    value = "SAR ${transportTotal.asCurrency()}"
                )
            }
            SectionDivider()
        }

        // ── ADD-ONS ──
        val hasAddOns = quote.visaSar > BigDecimal.ZERO ||
            quote.ziyaratSar > BigDecimal.ZERO ||
            quote.ticketPkr > BigDecimal.ZERO
        if (hasAddOns) {
            SectionHeader(title = "ADD ONS")
            SectionContainer {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    if (quote.visaSar > BigDecimal.ZERO) {
                        AddOnChip(label = "Visa", value = "SAR ${quote.visaSar.asCurrency()}")
                    }
                    if (quote.ziyaratSar > BigDecimal.ZERO) {
                        AddOnChip(label = "Ziyarat", value = "SAR ${quote.ziyaratSar.asCurrency()}")
                    }
                }
                if (quote.ticketPkr > BigDecimal.ZERO) {
                    Spacer(modifier = Modifier.height(4.dp))
                    AddOnChip(label = "Air Ticket", value = "PKR ${quote.ticketPkr.asCurrency()}")
                }
            }
            SectionDivider()
        }

        // ── COST SUMMARY ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SubtleGray)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CostSummaryRow(
                    label = "TOTAL TRAVEL COST",
                    value = "SAR ${quote.calculatedCosts.totalSar.asCurrency()}",
                    isBold = true
                )
                CostSummaryRow(
                    label = "TOTAL IN PKR (@${quote.sarRate.stripTrailingZeros().toPlainString()})",
                    value = "PKR ${quote.calculatedCosts.totalPkr.asCurrency()}"
                )
                val perPerson = if (quote.pax > 0) {
                    quote.calculatedCosts.totalPkr.divide(
                        quote.pax.toBigDecimal(), 2, RoundingMode.HALF_UP
                    )
                } else BigDecimal.ZERO
                CostSummaryRow(
                    label = "PER PERSON",
                    value = "PKR ${perPerson.asCurrency()}"
                )
            }
        }

        SectionDivider()

        // ── PACKAGE TOTAL ──
        val ticketPerPerson = if (quote.pax > 0) {
            quote.ticketPkr.divide(quote.pax.toBigDecimal(), 2, RoundingMode.HALF_UP)
        } else BigDecimal.ZERO

        val packagePerPerson = if (quote.pax > 0) {
            quote.calculatedCosts.agentFinalPricePkr.divide(
                quote.pax.toBigDecimal(), 2, RoundingMode.HALF_UP
            )
        } else BigDecimal.ZERO

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TotalHighlightBg)
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CostSummaryRow(
                    label = "+ Air Ticket (Per Person)",
                    value = "PKR ${ticketPerPerson.asCurrency()}",
                    valueColor = DarkGreen
                )

                Divider(
                    color = MediumGreen.copy(alpha = 0.3f),
                    thickness = 2.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                CostSummaryRow(
                    label = "PACKAGE PER PERSON",
                    value = "PKR ${packagePerPerson.asCurrency()}",
                    isBold = true,
                    valueColor = DarkGreen,
                    fontSize = 16.sp
                )
            }
        }

        // ── GRAND TOTAL ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(GrandTotalBg)
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GRAND TOTAL QUOTE",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "PKR ${quote.calculatedCosts.agentFinalPricePkr.asCurrency()}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }

        // ── FOOTER ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Quote ID: ${quote.id.take(16)}",
                        fontSize = 11.sp,
                        color = LabelTextColor
                    )
                    if (quote.expiryDate != null) {
                        val expiryText = "Expires: ${formatTimestamp(quote.expiryDate, dateFormatter)}"
                        val daysUntilExpiry = daysUntilExpiry(quote.expiryDate)
                        Text(
                            text = expiryText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (daysUntilExpiry != null && daysUntilExpiry <= 3) {
                                OrangeWarning
                            } else {
                                LabelTextColor
                            }
                        )
                    }
                }
                Text(
                    text = "Generated by UmrahCalc Pro",
                    fontSize = 11.sp,
                    color = LabelTextColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ──────────────────────────────────────────────
//  Reusable private composables
// ──────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightGreen)
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun SectionContainer(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SectionBg)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SectionDivider() {
    Divider(
        color = DividerGray,
        thickness = 1.dp
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "$label:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen,
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            color = BodyTextColor
        )
    }
}

@Composable
private fun TotalRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(TotalHighlightBg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DarkGreen
        )
    }
}

@Composable
private fun AddOnChip(label: String, value: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = BodyTextColor)) {
                append("$label: ")
            }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = DarkGreen)) {
                append(value)
            }
        },
        fontSize = 13.sp
    )
}

@Composable
private fun CostSummaryRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    valueColor: Color = BodyTextColor,
    fontSize: androidx.compose.ui.unit.TextUnit = 13.sp
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = BodyTextColor
        )
        Text(
            text = value,
            fontSize = fontSize,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

// ──────────────────────────────────────────────
//  Utility extensions
// ──────────────────────────────────────────────

private fun BigDecimal.asCurrency(): String {
    val normalized = setScale(2, RoundingMode.HALF_UP).toPlainString()
    val integerPartRaw = normalized.substringBefore('.')
    val fractionPart = normalized.substringAfter('.', "00")
    val isNegative = integerPartRaw.startsWith("-")
    val integerPart = if (isNegative) integerPartRaw.removePrefix("-") else integerPartRaw
    val groupedInteger = integerPart
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    val sign = if (isNegative) "-" else ""
    return "$sign$groupedInteger.$fractionPart"
}

private fun List<com.umrahcalc.pro.data.model.HotelLineItem>.sumTotal(): BigDecimal {
    return fold(BigDecimal.ZERO) { acc, item -> acc + item.totalCost }
        .setScale(2, RoundingMode.HALF_UP)
}

private fun formatTimestamp(millis: Long, formatter: DateTimeFormatter): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .format(formatter)
}

private fun daysUntilExpiry(expiryMillis: Long): Long? {
    val now = Instant.now().atZone(ZoneOffset.UTC).toLocalDate()
    val expiry = Instant.ofEpochMilli(expiryMillis).atZone(ZoneOffset.UTC).toLocalDate()
    val days = ChronoUnit.DAYS.between(now, expiry)
    return if (days >= 0) days else null
}
