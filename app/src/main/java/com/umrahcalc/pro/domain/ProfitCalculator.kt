package com.umrahcalc.pro.domain

import com.umrahcalc.pro.data.model.Quote
import java.math.BigDecimal
import java.math.RoundingMode

data class ProfitBreakdown(
    val costSar: BigDecimal,
    val costPkr: BigDecimal,
    val sellingPricePkr: BigDecimal,
    val profitPkr: BigDecimal,
    val marginPercent: Float
)

object ProfitCalculator {
    fun calculateProfit(quote: Quote): ProfitBreakdown {
        val costSar = calculateTotalCostSar(quote)
        val costPkr = costSar.multiply(quote.sarRate).setScale(SCALE, RoundingMode.HALF_UP)
        val sellingPrice = quote.calculatedCosts.agentFinalPricePkr.setScale(SCALE, RoundingMode.HALF_UP)
        val profit = sellingPrice.subtract(costPkr).setScale(SCALE, RoundingMode.HALF_UP)
        val marginPercent = if (sellingPrice.compareTo(BigDecimal.ZERO) == 0) {
            0f
        } else {
            profit.divide(sellingPrice, SCALE, RoundingMode.HALF_UP)
                .multiply(HUNDRED)
                .toFloat()
        }

        return ProfitBreakdown(
            costSar = costSar,
            costPkr = costPkr,
            sellingPricePkr = sellingPrice,
            profitPkr = profit,
            marginPercent = marginPercent
        )
    }

    private fun calculateTotalCostSar(quote: Quote): BigDecimal {
        val hotelSar = quote.hotelsMakkah.fold(BigDecimal.ZERO) { acc, item -> acc + item.totalCost } +
            quote.hotelsMadinah.fold(BigDecimal.ZERO) { acc, item -> acc + item.totalCost }
        val transportSar = quote.transports.fold(BigDecimal.ZERO) { acc, item -> acc + item.totalCost }
        return hotelSar
            .add(transportSar)
            .add(quote.visaSar)
            .add(quote.ziyaratSar)
            .setScale(SCALE, RoundingMode.HALF_UP)
    }

    private const val SCALE = 2
    private val HUNDRED = BigDecimal("100")
}
