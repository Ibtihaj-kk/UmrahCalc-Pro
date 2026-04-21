package com.umrahcalc.pro.domain.usecase

import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.domain.ValidationError
import com.umrahcalc.pro.domain.QuoteValidator

/**
 * Use case wrapper around QuoteValidator.
 * WHY: Original had no package and referenced QuoteInput/ValidationResult
 * which don't exist. Now delegates to the real QuoteValidator.
 */
class ValidateQuoteUseCase(
    private val validator: QuoteValidator = QuoteValidator()
) {
    operator fun invoke(quote: Quote): List<ValidationError> {
        return validator.validate(quote)
    }
}