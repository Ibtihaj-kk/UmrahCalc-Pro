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

class QuoteCalculatorTest {
    private val calculator = QuoteCalculator()
    private val factory = QuoteFactory()

    @Test
    fun hotelTotalCalculation() {
        val hotels = listOf(
            hotel(nights = 3, rooms = 2, rate = "500.00"),
            hotel(nights = 3, rooms = 2, rate = "500.00")
        )

        val total = calculator.calculateHotelTotal(hotels)

        assertMoney("6000.00", total)
    }

    @Test
    fun hotelTotalWithZeroNightsIsZero() {
        val hotels = listOf(
            hotel(nights = 0, rooms = 2, rate = "500.00")
        )

        val total = calculator.calculateHotelTotal(hotels)

        assertMoney("0.00", total)
    }

    @Test
    fun transportPrivateFixedReturnsCost() {
        val transport = TransportLineItem(
            type = TransportType.PRIVATE_FIXED,
            cost = decimal("1000"),
            costPerPax = null,
            totalCost = decimal("1000")
        )

        val total = calculator.calculateTransportTotal(listOf(transport))

        assertMoney("1000.00", total)
    }

    @Test
    fun transportSharedCalculatesPerPersonTotal() {
        val transport = TransportLineItem(
            type = TransportType.SHARED_PER_PERSON,
            cost = decimal("200"),
            costPerPax = decimal("200"),
            totalCost = decimal("800")
        )

        val total = calculator.calculateTransportTotal(listOf(transport))

        assertMoney("800.00", total)
    }

    @Test
    fun subtotalCalculationMatchesExpectedValue() {
        val quote = sampleQuote(
            pax = 4,
            hotelsMakkah = listOf(hotel(nights = 5, rooms = 1, rate = "1000.00")),
            hotelsMadinah = emptyList(),
            transports = listOf(privateTransport("1000.00")),
            visaSar = decimal("300"),
            ziyaratSar = decimal("200")
        )

        val subtotal = calculator.calculateSubtotalSar(quote)

        assertMoney("6500.00", subtotal)
    }

    @Test
    fun totalSarWithTicketMatchesExpectedRoundedValue() {
        val quote = sampleQuote(
            pax = 4,
            hotelsMakkah = listOf(hotel(nights = 5, rooms = 1, rate = "1000.00")),
            hotelsMadinah = emptyList(),
            transports = listOf(privateTransport("1000.00")),
            visaSar = decimal("300"),
            ziyaratSar = decimal("200"),
            ticketPkr = decimal("150000"),
            sarRate = decimal("77.5")
        )

        val totalSar = calculator.calculateTotalSar(quote)

        assertMoney("6500.00", totalSar)
    }

    @Test
    fun totalPkrMatchesExpectedValue() {
        val quote = sampleQuote(
            pax = 5,
            hotelsMakkah = listOf(hotel(nights = 5, rooms = 1, rate = "1000.00")),
            hotelsMadinah = emptyList(),
            transports = listOf(privateTransport("1000.00")),
            visaSar = decimal("300"),
            ziyaratSar = decimal("200"),
            ticketPkr = decimal("150000"),
            sarRate = decimal("77.5")
        )

        val totalPkr = calculator.calculateTotalPkr(quote)

        assertMoney("503750.00", totalPkr)
    }

    @Test
    fun perPersonCalculationMatchesExpectedValue() {
        val perPerson = calculator.calculatePerPersonPkr(decimal("503750"), 5)

        assertMoney("100750.00", perPerson)
    }

    @Test
    fun perPersonCalculationExcludesAirTicketFromDivision() {
        val result = calculator.calculateFinalQuote(
            totalTravelCostPkr = decimal("100000"),
            airTicketPkr = decimal("30000"),
            pax = 4,
            marginType = MarginType.PERCENTAGE,
            marginValue = decimal("0")
        )

        assertMoney("55000.00", result.perPersonPkr)
    }

    @Test
    fun percentageMarginCalculationMatchesExpectedValue() {
        val total = calculator.applyMargin(
            baseAmountPkr = decimal("100000"),
            marginType = MarginType.PERCENTAGE,
            marginValue = decimal("10")
        )

        assertMoney("110000.00", total)
    }

    @Test
    fun fixedMarginCalculationMatchesExpectedValue() {
        val total = calculator.applyMargin(
            baseAmountPkr = decimal("100000"),
            marginType = MarginType.FIXED,
            marginValue = decimal("5000")
        )

        assertMoney("105000.00", total)
    }

    @Test
    fun fullCalculationEndToEndProducesExpectedCosts() {
        val emptyQuote = factory.createEmptyQuote().copy(
            customer = CustomerDetails(name = "Ahmed"),
            pax = 5,
            sarRate = decimal("77.5"),
            hotelsMakkah = listOf(hotel(nights = 5, rooms = 1, rate = "1000.00")),
            hotelsMadinah = emptyList(),
            transports = listOf(privateTransport("1000.00")),
            ticketPkr = decimal("150000"),
            visaSar = decimal("300"),
            ziyaratSar = decimal("200")
        )

        val calculatedCosts = calculator.calculateFinalQuote(
            quoteWithoutCosts = emptyQuote,
            pax = 5,
            sarRate = decimal("77.5"),
            marginType = MarginType.PERCENTAGE,
            marginValue = decimal("10")
        )

        assertMoney("6500.00", calculatedCosts.totalSar)
        assertMoney("503750.00", calculatedCosts.totalPkr)
        assertMoney("250750.00", calculatedCosts.perPersonPkr)
        assertMoney("1379125.00", calculatedCosts.agentFinalPricePkr)
    }

    private fun sampleQuote(
        pax: Int,
        hotelsMakkah: List<HotelLineItem>,
        hotelsMadinah: List<HotelLineItem>,
        transports: List<TransportLineItem>,
        visaSar: BigDecimal,
        ziyaratSar: BigDecimal,
        ticketPkr: BigDecimal = decimal("0"),
        sarRate: BigDecimal = decimal("77.5")
    ): Quote {
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = QuoteStatus.DRAFT,
            expiryDate = null,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = decimal("0"),
            customer = CustomerDetails(name = "Customer"),
            pax = pax,
            sarRate = sarRate,
            dates = TravelDates(
                departureDate = 1_000L,
                arrivalDate = 2_000L
            ),
            hotelsMakkah = hotelsMakkah,
            hotelsMadinah = hotelsMadinah,
            transports = transports,
            ticketPkr = ticketPkr,
            visaSar = visaSar,
            ziyaratSar = ziyaratSar,
            calculatedCosts = CalculatedCosts(
                totalSar = decimal("0"),
                totalPkr = decimal("0"),
                perPersonPkr = decimal("0"),
                agentFinalPricePkr = decimal("0")
            ),
            createdAt = 1_000L,
            updatedAt = 1_000L,
            acceptedAt = null
        )
    }

    private fun hotel(nights: Int, rooms: Int = 1, rate: String): HotelLineItem {
        val total = decimal(rate)
            .multiply(nights.toBigDecimal())
            .multiply(rooms.toBigDecimal())
            .setScale(2, RoundingMode.HALF_UP)
        return HotelLineItem(
            nights = nights,
            rooms = rooms,
            ratePerNight = decimal(rate),
            totalCost = total
        )
    }

    private fun privateTransport(cost: String): TransportLineItem {
        return TransportLineItem(
            type = TransportType.PRIVATE_FIXED,
            cost = decimal(cost),
            costPerPax = null,
            totalCost = decimal(cost)
        )
    }

    private fun decimal(value: String): BigDecimal = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)

    private fun assertMoney(expected: String, actual: BigDecimal) {
        assertEquals(decimal(expected), actual.setScale(2, RoundingMode.HALF_UP))
    }
}
