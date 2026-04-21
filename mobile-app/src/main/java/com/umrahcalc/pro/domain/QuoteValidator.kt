package com.umrahcalc.pro.domain

import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.TransportType
import java.math.BigDecimal

class QuoteValidator {
    fun validate(quote: Quote): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (quote.customer.name.isBlank()) {
            errors += ValidationError(
                fieldName = "customer.name",
                message = "Customer name is required",
                errorType = ValidationErrorType.ERROR
            )
        }

        if (quote.pax <= 0) {
            errors += ValidationError(
                fieldName = "pax",
                message = "Pax must be greater than zero",
                errorType = ValidationErrorType.ERROR
            )
        }

        if (quote.sarRate <= BigDecimal.ZERO) {
            errors += ValidationError(
                fieldName = "sarRate",
                message = "SAR rate must be greater than zero",
                errorType = ValidationErrorType.ERROR
            )
        }

        if (quote.dates.departureDate >= quote.dates.arrivalDate) {
            errors += ValidationError(
                fieldName = "dates",
                message = "Departure date must be before arrival date",
                errorType = ValidationErrorType.ERROR
            )
        }

        if (quote.hotelsMakkah.isEmpty() && quote.hotelsMadinah.isEmpty()) {
            errors += ValidationError(
                fieldName = "hotels",
                message = "At least one hotel is required in Makkah or Madinah",
                errorType = ValidationErrorType.ERROR
            )
        }

        if (quote.transports.isEmpty()) {
            errors += ValidationError(
                fieldName = "transports",
                message = "At least one transport item is required",
                errorType = ValidationErrorType.ERROR
            )
        }

        quote.transports.forEachIndexed { index, transport ->
            if (transport.type !in TransportType.entries) {
                errors += ValidationError(
                    fieldName = "transports[$index].type",
                    message = "Transport type must be selected",
                    errorType = ValidationErrorType.ERROR
                )
            }
        }

        if (quote.agentMarginValue < BigDecimal.ZERO) {
            errors += ValidationError(
                fieldName = "agentMarginValue",
                message = "Margin value cannot be negative",
                errorType = ValidationErrorType.ERROR
            )
        }

        return errors
    }
}
