package com.umrahcalc.pro.domain

import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.serialization.BigDecimalSerializer
import java.math.BigDecimal
import java.util.UUID
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual

class QuoteCopyHelper {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        serializersModule = SerializersModule {
            contextual(BigDecimal::class, BigDecimalSerializer)
        }
    }

    fun deepCopy(quote: Quote): Quote {
        val copiedQuote = json.decodeFromString(
            Quote.serializer(),
            json.encodeToString(Quote.serializer(), quote)
        )
        return copiedQuote.copy(id = UUID.randomUUID().toString())
    }
}
