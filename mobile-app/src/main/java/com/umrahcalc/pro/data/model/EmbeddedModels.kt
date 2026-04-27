package com.umrahcalc.pro.data.model

import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

// Models for Cloud Sync (Firestore)
@Serializable
data class CustomerDetails(
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val notes: String? = null
)

@Serializable
data class TravelDates(
    val departureDate: Long,
    val arrivalDate: Long
) {
    val totalDays: Int
        get() = ChronoUnit.DAYS.between(
            Instant.ofEpochMilli(departureDate).atZone(ZoneOffset.UTC).toLocalDate(),
            Instant.ofEpochMilli(arrivalDate).atZone(ZoneOffset.UTC).toLocalDate()
        ).toInt().coerceAtLeast(0)
}

@Serializable
data class HotelLineItem(
    val nights: Int,
    val rooms: Int,
    @Contextual val ratePerNight: BigDecimal,
    @Contextual val totalCost: BigDecimal
)

@Serializable
data class TransportLineItem(
    val type: TransportType,
    @Contextual val cost: BigDecimal,
    @Contextual val costPerPax: BigDecimal? = null,
    @Contextual val totalCost: BigDecimal
)

@Serializable
data class CalculatedCosts(
    @Contextual val totalSar: BigDecimal,
    @Contextual val totalPkr: BigDecimal,
    @Contextual val perPersonPkr: BigDecimal,
    @Contextual val agentFinalPricePkr: BigDecimal
)
