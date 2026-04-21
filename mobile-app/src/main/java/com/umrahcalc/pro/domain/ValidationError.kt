package com.umrahcalc.pro.domain

data class ValidationError(
    val fieldName: String,
    val message: String,
    val errorType: ValidationErrorType
)

enum class ValidationErrorType {
    WARNING,
    ERROR
}
