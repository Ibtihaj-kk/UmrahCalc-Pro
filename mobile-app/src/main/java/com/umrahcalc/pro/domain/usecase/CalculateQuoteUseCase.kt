package com.umrahcalc.pro.domain.usecase

import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.domain.CalculatedCostsResult
import com.umrahcalc.pro.domain.QuoteCalculator

/**
 * Use case wrapper around QuoteCalculator.
 * WHY: Original had no package, referenced QuoteInput/QuoteResult which don't
 * exist. Now delegates to the real QuoteCalculator.calculateFinalQuote().
 */
class CalculateQuoteUseCase(
    private val calculator: QuoteCalculator = QuoteCalculator()
) {
    operator fun invoke(quote: Quote): CalculatedCostsResult {
        val costs = calculator.calculateFinalQuote(
            quoteWithoutCosts = quote,
            pax = quote.pax,
            sarRate = quote.sarRate,
            marginType = quote.agentMarginType,
            marginValue = quote.agentMarginValue
        )
        return CalculatedCostsResult(costs = costs, isValid = true)
    }
}