package com.umrahcalc.pro.domain

import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.CustomerDetails
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.model.TransportLineItem
import com.umrahcalc.pro.data.model.TransportType
import com.umrahcalc.pro.data.model.TravelDates
import com.umrahcalc.pro.data.serialization.BigDecimalSerializer
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual

class QuoteFactory(
    private val quoteCalculator: QuoteCalculator = QuoteCalculator(),
    private val quoteCopyHelper: QuoteCopyHelper = QuoteCopyHelper()
) {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        serializersModule = SerializersModule {
            contextual(BigDecimal::class, BigDecimalSerializer)
        }
    }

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
            agentMarginValue = BigDecimal.ZERO.setScale(MONEY_SCALE),
            customer = CustomerDetails(name = ""),
            pax = 1,
            sarRate = DEFAULT_SAR_RATE,
            dates = TravelDates(
                departureDate = departureDate,
                arrivalDate = arrivalDate
            ),
            hotelsMakkah = listOf(defaultHotelLineItem(rooms = 1)),
            hotelsMadinah = listOf(defaultHotelLineItem(rooms = 1)),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = BigDecimal.ZERO.setScale(MONEY_SCALE),
                    costPerPax = null,
                    totalCost = BigDecimal.ZERO.setScale(MONEY_SCALE)
                )
            ),
            ticketPkr = BigDecimal.ZERO.setScale(MONEY_SCALE),
            visaSar = BigDecimal.ZERO.setScale(MONEY_SCALE),
            ziyaratSar = BigDecimal.ZERO.setScale(MONEY_SCALE),
            calculatedCosts = zeroCalculatedCosts(),
            createdAt = createdAt,
            updatedAt = createdAt,
            acceptedAt = null
        )
    }

    fun createFromTemplate(
        template: Template,
        variables: Map<String, Any?>
    ): Quote {
        val now = System.currentTimeMillis()
        val templatedQuote = applyVariables(
            quote = json.decodeFromString(Quote.serializer(), template.templateData),
            variables = variables
        )
        return templatedQuote.copy(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = QuoteStatus.DRAFT,
            expiryDate = now + SEVEN_DAYS_MILLIS,
            createdAt = now,
            updatedAt = now,
            acceptedAt = null
        )
    }

    fun createClone(originalQuote: Quote, markupPercent: BigDecimal): Quote {
        val now = System.currentTimeMillis()
        val copiedQuote = quoteCopyHelper.deepCopy(originalQuote)
        val updatedCalculatedCosts = copiedQuote.calculatedCosts.copy(
            agentFinalPricePkr = quoteCalculator.applyMargin(
                baseAmountPkr = copiedQuote.calculatedCosts.totalPkr,
                marginType = MarginType.PERCENTAGE,
                marginValue = markupPercent
            )
        )
        return copiedQuote.copy(
            parentQuoteId = originalQuote.id,
            versionNumber = 1,
            status = QuoteStatus.DRAFT,
            expiryDate = now + SEVEN_DAYS_MILLIS,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = markupPercent.setScale(MONEY_SCALE),
            calculatedCosts = updatedCalculatedCosts,
            createdAt = now,
            updatedAt = now,
            acceptedAt = null
        )
    }

    private fun zeroCalculatedCosts(): CalculatedCosts {
        val zero = BigDecimal.ZERO.setScale(MONEY_SCALE)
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
            ratePerNight = BigDecimal.ZERO.setScale(MONEY_SCALE),
            totalCost = BigDecimal.ZERO.setScale(MONEY_SCALE)
        )
    }

    private fun applyVariables(
        quote: Quote,
        variables: Map<String, Any?>
    ): Quote {
        var resolvedQuote = quote
        variables.forEach { (rawPath, value) ->
            val normalizedPath = normalizePath(rawPath)
            resolvedQuote = when {
                normalizedPath == "customer.name" -> resolvedQuote.copy(
                    customer = resolvedQuote.customer.copy(name = value.toString())
                )

                normalizedPath == "pax" -> resolvedQuote.copy(
                    pax = value.toString().toIntOrNull() ?: resolvedQuote.pax
                )

                normalizedPath == "dates.departureDate" -> resolvedQuote.copy(
                    dates = resolvedQuote.dates.copy(
                        departureDate = value.toString().toLongOrNull() ?: resolvedQuote.dates.departureDate
                    )
                )

                normalizedPath == "dates.arrivalDate" -> resolvedQuote.copy(
                    dates = resolvedQuote.dates.copy(
                        arrivalDate = value.toString().toLongOrNull() ?: resolvedQuote.dates.arrivalDate
                    )
                )

                normalizedPath.startsWith("hotelsMakkah[") -> resolvedQuote.copy(
                    hotelsMakkah = applyHotelVariable(resolvedQuote.hotelsMakkah, normalizedPath, value)
                )

                normalizedPath.startsWith("hotelsMadinah[") -> resolvedQuote.copy(
                    hotelsMadinah = applyHotelVariable(resolvedQuote.hotelsMadinah, normalizedPath, value)
                )

                else -> resolvedQuote
            }
        }
        return resolvedQuote.copy(
            hotelsMakkah = resolvedQuote.hotelsMakkah.map(::recalculateHotelLineItem),
            hotelsMadinah = resolvedQuote.hotelsMadinah.map(::recalculateHotelLineItem),
            calculatedCosts = zeroCalculatedCosts()
        )
    }

    private fun normalizePath(path: String): String {
        return when (path) {
            "departureDate" -> "dates.departureDate"
            "arrivalDate" -> "dates.arrivalDate"
            else -> path
        }
    }

    private fun applyHotelVariable(
        hotels: List<HotelLineItem>,
        path: String,
        value: Any?
    ): List<HotelLineItem> {
        val index = path.substringAfter("[").substringBefore("]").toIntOrNull() ?: return hotels
        val field = path.substringAfter("].")
        return hotels.mapIndexed { currentIndex, hotel ->
            if (currentIndex != index) {
                hotel
            } else {
                when (field) {
                    "nights" -> hotel.copy(nights = value.toString().toIntOrNull() ?: hotel.nights)
                    "rooms" -> hotel.copy(rooms = value.toString().toIntOrNull() ?: hotel.rooms)
                    "ratePerNight" -> hotel.copy(ratePerNight = value.toString().toBigDecimalOrNull() ?: hotel.ratePerNight)
                    else -> hotel
                }
            }
        }
    }

    private fun recalculateHotelLineItem(hotel: HotelLineItem): HotelLineItem {
        return hotel.copy(
            totalCost = hotel.ratePerNight
                .multiply(hotel.nights.toBigDecimal())
                .multiply(hotel.rooms.toBigDecimal())
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP)
        )
    }

    private companion object {
        private const val MONEY_SCALE = 2
        private const val SEVEN_DAYS_MILLIS = 7L * 24L * 60L * 60L * 1000L
        private val DEFAULT_SAR_RATE = BigDecimal("77.50")
    }
}
