package com.umrahcalc.pro.domain

import com.umrahcalc.pro.data.model.CalculatedCosts

/** Thin wrapper returned by CalculateQuoteUseCase. */
data class CalculatedCostsResult(
    val costs: CalculatedCosts,
    val isValid: Boolean,
    val errorMessage: String? = null
)
