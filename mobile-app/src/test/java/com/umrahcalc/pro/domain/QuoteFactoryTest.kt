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
import java.math.RoundingMode
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class QuoteFactoryTest {
    private val factory = QuoteFactory()

    @Test
    fun emptyQuoteHasCorrectDefaults() {
        val quote = factory.createEmptyQuote()

        assertEquals(1, quote.pax)
        assertEquals(decimal("77.50"), quote.sarRate)
        assertEquals(QuoteStatus.DRAFT, quote.status)
        assertEquals(decimal("0.00"), quote.calculatedCosts.totalPkr)
        assertEquals(1, quote.hotelsMakkah.size)
        assertEquals(1, quote.hotelsMadinah.size)
        assertEquals(1, quote.transports.size)
    }

    @Test
    fun expiryDateIsExactlySevenDaysFromCreatedAt() {
        val quote = factory.createEmptyQuote()

        assertEquals(7L * 24L * 60L * 60L * 1000L, quote.expiryDate!! - quote.createdAt)
    }

    @Test
    fun cloneHasNewUuidParentQuoteIdAndDraftStatus() {
        val original = sampleQuote()

        val clone = factory.createClone(original, decimal("12.50"))

        assertNotEquals(original.id, clone.id)
        assertEquals(original.id, clone.parentQuoteId)
        assertEquals(1, clone.versionNumber)
        assertEquals(QuoteStatus.DRAFT, clone.status)
    }

    @Test
    fun cloneAppliesMarkupCorrectly() {
        val original = sampleQuote()

        val clone = factory.createClone(original, decimal("10.00"))

        assertEquals(decimal("110000.00"), clone.calculatedCosts.agentFinalPricePkr)
        assertEquals(decimal("10.00"), clone.agentMarginValue)
        assertEquals(MarginType.PERCENTAGE, clone.agentMarginType)
    }

    private fun sampleQuote(): Quote {
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 2,
            parentQuoteId = null,
            status = QuoteStatus.SENT,
            expiryDate = 123_000L,
            agentMarginType = MarginType.FIXED,
            agentMarginValue = decimal("5000.00"),
            customer = CustomerDetails(name = "Customer"),
            pax = 2,
            sarRate = decimal("77.50"),
            dates = TravelDates(
                departureDate = 10_000L,
                arrivalDate = 20_000L
            ),
            hotelsMakkah = listOf(
                HotelLineItem(
                    nights = 3,
                    rooms = 1,
                    ratePerNight = decimal("500.00"),
                    totalCost = decimal("1500.00")
                )
            ),
            hotelsMadinah = emptyList(),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = decimal("1000.00"),
                    costPerPax = null,
                    totalCost = decimal("1000.00")
                )
            ),
            ticketPkr = decimal("0.00"),
            visaSar = decimal("300.00"),
            ziyaratSar = decimal("200.00"),
            calculatedCosts = CalculatedCosts(
                totalSar = decimal("1000.00"),
                totalPkr = decimal("100000.00"),
                perPersonPkr = decimal("50000.00"),
                agentFinalPricePkr = decimal("105000.00")
            ),
            createdAt = 1_000L,
            updatedAt = 2_000L,
            acceptedAt = null
        )
    }

    private fun decimal(value: String): BigDecimal = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)
}
