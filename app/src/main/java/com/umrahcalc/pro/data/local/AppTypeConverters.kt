package com.umrahcalc.pro.data.local

import androidx.room.TypeConverter
import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.CustomerDetails
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.model.TransportLineItem
import com.umrahcalc.pro.data.model.TransportType
import com.umrahcalc.pro.data.model.TravelDates
import com.umrahcalc.pro.data.serialization.BigDecimalSerializer
import java.math.BigDecimal
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual

class AppTypeConverters {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        serializersModule = SerializersModule {
            contextual(BigDecimal::class, BigDecimalSerializer)
        }
    }

    @TypeConverter
    fun fromQuoteStatus(value: QuoteStatus?): String? = value?.name

    @TypeConverter
    fun toQuoteStatus(value: String?): QuoteStatus? = value?.let(QuoteStatus::valueOf)

    @TypeConverter
    fun fromMarginType(value: MarginType?): String? = value?.name

    @TypeConverter
    fun toMarginType(value: String?): MarginType? = value?.let(MarginType::valueOf)

    @TypeConverter
    fun fromTransportType(value: TransportType?): String? = value?.name

    @TypeConverter
    fun toTransportType(value: String?): TransportType? = value?.let(TransportType::valueOf)

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? = value?.toBigDecimal()

    @TypeConverter
    fun fromHotels(value: List<HotelLineItem>?): String? {
        return value?.let { json.encodeToString(ListSerializer(HotelLineItem.serializer()), it) }
    }

    @TypeConverter
    fun toHotels(value: String?): List<HotelLineItem>? {
        return value?.let { json.decodeFromString(ListSerializer(HotelLineItem.serializer()), it) }
    }

    @TypeConverter
    fun fromTransports(value: List<TransportLineItem>?): String? {
        return value?.let { json.encodeToString(ListSerializer(TransportLineItem.serializer()), it) }
    }

    @TypeConverter
    fun toTransports(value: String?): List<TransportLineItem>? {
        return value?.let { json.decodeFromString(ListSerializer(TransportLineItem.serializer()), it) }
    }

    @TypeConverter
    fun fromCustomer(value: CustomerDetails?): String? {
        return value?.let { json.encodeToString(CustomerDetails.serializer(), it) }
    }

    @TypeConverter
    fun toCustomer(value: String?): CustomerDetails? {
        return value?.let { json.decodeFromString(CustomerDetails.serializer(), it) }
    }

    @TypeConverter
    fun fromTravelDates(value: TravelDates?): String? {
        return value?.let { json.encodeToString(TravelDates.serializer(), it) }
    }

    @TypeConverter
    fun toTravelDates(value: String?): TravelDates? {
        return value?.let { json.decodeFromString(TravelDates.serializer(), it) }
    }

    @TypeConverter
    fun fromCalculatedCosts(value: CalculatedCosts?): String? {
        return value?.let { json.encodeToString(CalculatedCosts.serializer(), it) }
    }

    @TypeConverter
    fun toCalculatedCosts(value: String?): CalculatedCosts? {
        return value?.let { json.decodeFromString(CalculatedCosts.serializer(), it) }
    }
}
