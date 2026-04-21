package com.umrahcalc.pro.data.common

/**
 * A generic sealed class representing the result of an operation.
 *
 * WHY: The original `Result` used `data: Any?` making every caller do
 * unchecked casts. Now `Result<T>` is properly typed so the compiler
 * enforces correctness everywhere.
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
}
