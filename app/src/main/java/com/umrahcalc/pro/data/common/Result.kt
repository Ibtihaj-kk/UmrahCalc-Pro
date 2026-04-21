package com.umrahcalc.pro.data.common

sealed class Result {
    data class Success(val data: Any?) : Result()
    data class Error(val exception: Exception) : Result()
}
