package com.umrahcalc.pro.domain

import java.math.BigDecimal
import java.math.RoundingMode

object CalculationUtils {
    private const val MONEY_SCALE = 2
    private val ROUNDING_MODE = RoundingMode.HALF_UP

    /**
     * Requirement: perPerson = (totalPKR / pax) + (ticketPKR / pax)
     * This avoids floating point inaccuracies by dividing separately.
     */
    fun calculatePerPerson(totalPkr: BigDecimal, ticketPkr: BigDecimal, pax: Int): BigDecimal {
        if (pax <= 0) return BigDecimal.ZERO
        
        val pPersonTravel = totalPkr.divide(pax.toBigDecimal(), MONEY_SCALE, ROUNDING_MODE)
        val pPersonTicket = ticketPkr.divide(pax.toBigDecimal(), MONEY_SCALE, ROUNDING_MODE)
        
        return pPersonTravel.add(pPersonTicket).setScale(MONEY_SCALE, ROUNDING_MODE)
    }
}
