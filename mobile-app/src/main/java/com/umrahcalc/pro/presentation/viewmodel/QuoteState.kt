package com.umrahcalc.pro.presentation.viewmodel

import com.umrahcalc.pro.domain.CalculatedCostsResult

/**
 * UI state wrapper for quote calculation results.
 * WHY: Original file had no package declaration and referenced non-existent
 * QuoteResult type. Now uses the real CalculatedCostsResult.
 */
data class QuoteState(
    val isLoading: Boolean = false,
    val result: CalculatedCostsResult? = null,
    val errorMessage: String? = null
)