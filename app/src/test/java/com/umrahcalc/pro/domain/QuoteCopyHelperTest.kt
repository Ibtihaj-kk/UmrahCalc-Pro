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
import kotlin.test.assertFalse

class QuoteCopyHelperTest {
    private val quoteCopyHelper = QuoteCopyHelper()

    @Test
    fun deepCopyHasDifferentUuidFromOriginal() {
        val original = sampleQuote()

        val copied = quoteCopyHelper.deepCopy(original)

        assertNotEquals(original.id, copied.id)
    }

    @Test
    fun modifyingCopiedNestedHotelDoesNotAffectOriginal() {
        val original = sampleQuote()

        val copied = quoteCopyHelper.deepCopy(original)
        assertFalse(original.hotelsMakkah[0] === copied.hotelsMakkah[0])

        val modifiedCopy = copied.copy(
            hotelsMakkah = copied.hotelsMakkah.mapIndexed { index, hotel ->
                if (index == 0) {
                    hotel.copy(nights = 5)
                } else {
                    hotel
                }
            }
        )

        assertEquals(2, original.hotelsMakkah[0].nights)
        assertEquals(5, modifiedCopy.hotelsMakkah[0].nights)
    }

    private fun sampleQuote(): Quote {
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = QuoteStatus.DRAFT,
            expiryDate = null,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = decimal("10.00"),
            customer = CustomerDetails(name = "Customer"),
            pax = 2,
            sarRate = decimal("77.50"),
            dates = TravelDates(
                departureDate = 1_000L,
                arrivalDate = 2_000L
            ),
            hotelsMakkah = listOf(
                HotelLineItem(
                    nights = 2,
                    rooms = 1,
                    ratePerNight = decimal("500.00"),
                    totalCost = decimal("1000.00")
                )
            ),
            hotelsMadinah = emptyList(),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = decimal("800.00"),
                    costPerPax = null,
                    totalCost = decimal("800.00")
                )
            ),
            ticketPkr = decimal("100000.00"),
            visaSar = decimal("300.00"),
            ziyaratSar = decimal("200.00"),
            calculatedCosts = CalculatedCosts(
                totalSar = decimal("0.00"),
                totalPkr = decimal("0.00"),
                perPersonPkr = decimal("0.00"),
                agentFinalPricePkr = decimal("0.00")
            ),
            createdAt = 1_000L,
            updatedAt = 1_000L,
            acceptedAt = null
        )
    }

    private fun decimal(value: String): BigDecimal = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)
}
