package com.umrahcalc.pro.domain

import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.TransportLineItem
import com.umrahcalc.pro.data.model.TransportType
import java.math.BigDecimal
import java.math.RoundingMode

class QuoteCalculator {
    fun calculateHotelTotal(hotelItems: List<HotelLineItem>): BigDecimal {
        val total = hotelItems.fold(BigDecimal.ZERO) { acc, item ->
            acc + item.ratePerNight.multiply(item.nights.toBigDecimal()).multiply(item.rooms.toBigDecimal())
        }
        return total.toMoney()
    }

    fun calculateTransportTotal(transportItems: List<TransportLineItem>): BigDecimal {
        val total = transportItems.fold(BigDecimal.ZERO) { acc, transport ->
            acc + when (transport.type) {
                TransportType.PRIVATE_FIXED -> transport.cost
                TransportType.SHARED_PER_PERSON -> transport.totalCost
            }
        }
        return total.toMoney()
    }

    fun calculateSubtotalSar(quote: Quote): BigDecimal {
        val subtotal = calculateHotelTotal(quote.hotelsMakkah) +
            calculateHotelTotal(quote.hotelsMadinah) +
            calculateTransportTotal(quote.transports) +
            quote.visaSar +
            quote.ziyaratSar
        return subtotal.toMoney()
    }

    fun calculateTotalSar(quote: Quote): BigDecimal {
        return calculateSubtotalSar(quote).toMoney()
    }

    fun calculateTotalPkr(quote: Quote): BigDecimal {
        return calculateSubtotalSar(quote)
            .multiply(quote.sarRate)
            .toMoney()
    }

    fun calculatePerPersonPkr(totalPkr: BigDecimal, ticketPkr: BigDecimal, pax: Int): BigDecimal {
        return CalculationUtils.calculatePerPerson(totalPkr, ticketPkr, pax)
    }

    fun applyMargin(
        baseAmountPkr: BigDecimal,
        marginType: MarginType,
        marginValue: BigDecimal
    ): BigDecimal {
        require(marginValue >= BigDecimal.ZERO) { "Margin value cannot be negative" }
        val result = when (marginType) {
            MarginType.PERCENTAGE -> {
                val percentageAmount = baseAmountPkr
                    .multiply(marginValue)
                    .divide(ONE_HUNDRED, INTERNAL_SCALE, ROUNDING_MODE)
                baseAmountPkr + percentageAmount
            }

            MarginType.FIXED -> baseAmountPkr + marginValue
        }
        return result.toMoney()
    }

    fun calculateFinalQuote(
        totalTravelCostPkr: BigDecimal,
        airTicketPkr: BigDecimal,
        pax: Int,
        marginType: MarginType,
        marginValue: BigDecimal
    ): CalculatedCosts {
        require(pax > 0) { "Pax must be greater than zero" }
        val normalizedTravelCost = totalTravelCostPkr.toMoney()
        val normalizedTicket = airTicketPkr.toMoney()
        
        // REQUIREMENT: perPerson = (totalPkr ÷ pax) + (ticketPkr ÷ pax)
        val perPersonWithTicket = CalculationUtils.calculatePerPerson(normalizedTravelCost, normalizedTicket, pax)
        
        val baseTotalWithTicket = perPersonWithTicket.multiply(pax.toBigDecimal()).toMoney()
        val totalWithMargin = applyMargin(
            baseAmountPkr = baseTotalWithTicket,
            marginType = marginType,
            marginValue = marginValue
        )

        return CalculatedCosts(
            totalSar = BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE),
            totalPkr = normalizedTravelCost,
            perPersonPkr = perPersonWithTicket,
            agentFinalPricePkr = totalWithMargin
        )
    }

    fun calculateFinalQuote(
        quoteWithoutCosts: Quote,
        pax: Int,
        sarRate: BigDecimal,
        marginType: MarginType,
        marginValue: BigDecimal
    ): CalculatedCosts {
        require(sarRate > BigDecimal.ZERO) { "SAR rate must be greater than zero" }
        require(pax > 0) { "Pax must be greater than zero" }
        val normalizedQuote = quoteWithoutCosts.copy(
            pax = pax,
            sarRate = sarRate,
            agentMarginType = marginType,
            agentMarginValue = marginValue
        )
        val totalSar = calculateSubtotalSar(normalizedQuote).toMoney()
        val totalTravelCostPkr = totalSar.multiply(sarRate).toMoney()
        
        // REQUIREMENT: perPerson = (totalPkr ÷ pax) + (ticketPkr ÷ pax)
        val perPersonPkr = CalculationUtils.calculatePerPerson(totalTravelCostPkr, normalizedQuote.ticketPkr, pax)
        
        val totalBaseWithTicket = perPersonPkr.multiply(pax.toBigDecimal()).toMoney()
        val agentFinalPricePkr = applyMargin(totalBaseWithTicket, marginType, marginValue)
        return CalculatedCosts(
            totalSar = totalSar,
            totalPkr = totalTravelCostPkr,
            perPersonPkr = perPersonPkr,
            agentFinalPricePkr = agentFinalPricePkr
        )
    }

    private fun BigDecimal.toMoney(): BigDecimal = setScale(MONEY_SCALE, ROUNDING_MODE)

    private companion object {
        private const val MONEY_SCALE = 2
        private const val INTERNAL_SCALE = 10
        private val ROUNDING_MODE = RoundingMode.HALF_UP
        private val ONE_HUNDRED = BigDecimal("100")
    }
}
