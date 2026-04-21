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
import kotlin.test.assertTrue

class QuoteValidatorTest {
    private val validator = QuoteValidator()

    @Test
    fun validQuoteReturnsNoErrors() {
        val errors = validator.validate(validQuote())

        assertTrue(errors.isEmpty())
    }

    @Test
    fun blankCustomerNameReturnsValidationError() {
        val errors = validator.validate(validQuote().copy(customer = CustomerDetails(name = "")))

        assertEquals("customer.name", errors.single().fieldName)
    }

    @Test
    fun zeroPaxReturnsValidationError() {
        val errors = validator.validate(validQuote().copy(pax = 0))

        assertEquals("pax", errors.single().fieldName)
    }

    @Test
    fun departureAfterArrivalReturnsValidationError() {
        val errors = validator.validate(
            validQuote().copy(
                dates = TravelDates(
                    departureDate = 3_000L,
                    arrivalDate = 2_000L
                )
            )
        )

        assertEquals("dates", errors.single().fieldName)
    }

    @Test
    fun noHotelsReturnsValidationError() {
        val errors = validator.validate(
            validQuote().copy(
                hotelsMakkah = emptyList(),
                hotelsMadinah = emptyList()
            )
        )

        assertEquals("hotels", errors.single().fieldName)
    }

    @Test
    fun negativeMarginReturnsValidationError() {
        val errors = validator.validate(validQuote().copy(agentMarginValue = decimal("-1.00")))

        assertEquals("agentMarginValue", errors.single().fieldName)
    }

    private fun validQuote(): Quote {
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
                    cost = decimal("500.00"),
                    costPerPax = null,
                    totalCost = decimal("500.00")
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
