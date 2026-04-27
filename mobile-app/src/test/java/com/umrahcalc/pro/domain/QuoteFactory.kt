package com.umrahcalc.pro.domain

import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.CustomerDetails
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.model.TransportLineItem
import com.umrahcalc.pro.data.model.TransportType
import com.umrahcalc.pro.data.model.TravelDates
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.UUID

class QuoteFactory(
    private val quoteCalculator: QuoteCalculator = QuoteCalculator()
) {
    fun createEmptyQuote(): Quote {
        val createdAt = System.currentTimeMillis()
        val departureDate = Instant.ofEpochMilli(createdAt)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()
        val arrivalDate = Instant.ofEpochMilli(departureDate)
            .plus(1, ChronoUnit.DAYS)
            .toEpochMilli()

        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = QuoteStatus.DRAFT,
            expiryDate = createdAt + SEVEN_DAYS_MILLIS,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = BigDecimal.ZERO.setScale(2),
            customer = CustomerDetails(name = ""),
            pax = 1,
            sarRate = BigDecimal("77.50"),
            dates = TravelDates(
                departureDate = departureDate,
                arrivalDate = arrivalDate
            ),
            hotelsMakkah = listOf(defaultHotelLineItem(rooms = 1)),
            hotelsMadinah = listOf(defaultHotelLineItem(rooms = 1)),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = BigDecimal.ZERO.setScale(2),
                    costPerPax = null,
                    totalCost = BigDecimal.ZERO.setScale(2)
                )
            ),
            ticketPkr = BigDecimal.ZERO.setScale(2),
            visaSar = BigDecimal.ZERO.setScale(2),
            ziyaratSar = BigDecimal.ZERO.setScale(2),
            calculatedCosts = zeroCalculatedCosts(),
            createdAt = createdAt,
            updatedAt = createdAt,
            acceptedAt = null
        )
    }

    private fun zeroCalculatedCosts(): CalculatedCosts {
        val zero = BigDecimal.ZERO.setScale(2)
        return CalculatedCosts(
            totalSar = zero,
            totalPkr = zero,
            perPersonPkr = zero,
            agentFinalPricePkr = zero
        )
    }

    private fun defaultHotelLineItem(rooms: Int): HotelLineItem {
        return HotelLineItem(
            nights = 0,
            rooms = rooms,
            ratePerNight = BigDecimal.ZERO.setScale(2),
            totalCost = BigDecimal.ZERO.setScale(2)
        )
    }

    companion object {
        private const val SEVEN_DAYS_MILLIS = 7L * 24L * 60L * 60L * 1000L
    }
}