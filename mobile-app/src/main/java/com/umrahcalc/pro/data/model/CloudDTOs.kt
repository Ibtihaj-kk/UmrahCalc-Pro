package com.umrahcalc.pro.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import java.math.BigDecimal
import java.time.Instant
import java.time.format.DateTimeFormatter

private val json = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    coerceInputValues = true
}

// Helper for ISO-8601 formatting
private fun Long.toIsoString(): String = 
    DateTimeFormatter.ISO_INSTANT.format(Instant.ofEpochMilli(this))

private fun String.fromIsoToLong(): Long = 
    Instant.parse(this).toEpochMilli()

@Serializable
data class QuoteDTO(
    val id: String,
    @SerialName("agency_id") var agencyId: String? = null,
    @SerialName("agent_id") var agentId: String? = null,
    @SerialName("version_number") val versionNumber: Int,
    @SerialName("parent_quote_id") val parentQuoteId: String?,
    val status: String,
    @SerialName("expiry_date") val expiryDate: String?,
    @SerialName("agent_margin_type") val agentMarginType: String,
    @SerialName("agent_margin_value") val agentMarginValue: String,
    @SerialName("customer_name") val customerName: String?,
    @SerialName("customer_email") val customerEmail: String?,
    @SerialName("customer_phone") val customerPhone: String?,
    @SerialName("customer_notes") val customerNotes: String?,
    val pax: Int,
    @SerialName("sar_rate") val sarRate: String,
    @SerialName("departure_date") val departureDate: String,
    @SerialName("return_date") val returnDate: String,
    
    // Items (JSONB in DB, encoded strings in DTO for simplicity in transport)
    @SerialName("makkah_hotels") val makkahHotels: String,
    @SerialName("madinah_hotels") val madinahHotels: String,
    val transports: String,
    
    // Calculations
    @SerialName("ticket_pkr") val ticketPkr: String,
    @SerialName("visa_sar") val visaSar: String,
    @SerialName("ziyarat_sar") val ziyaratSar: String,
    @SerialName("total_sar") val totalSar: String,
    @SerialName("total_pkr") val totalPkr: String,
    @SerialName("per_person_pkr") val perPersonPkr: String,
    @SerialName("grand_total_pkr") val grandTotalPkr: String,
    
    // Metadata
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("accepted_at") val acceptedAt: String?
)

fun Quote.toDTO(): QuoteDTO = QuoteDTO(
    id = id,
    versionNumber = versionNumber,
    parentQuoteId = parentQuoteId,
    status = status.name,
    expiryDate = expiryDate?.toIsoString(),
    agentMarginType = agentMarginType.name,
    agentMarginValue = agentMarginValue.toPlainString(),
    customerName = customer.name,
    customerEmail = customer.email,
    customerPhone = customer.phone,
    customerNotes = customer.notes,
    pax = pax,
    sarRate = sarRate.toPlainString(),
    departureDate = dates.departureDate.toIsoString(),
    returnDate = dates.arrivalDate.toIsoString(), // Mapping arrivalDate to return_date
    makkahHotels = json.encodeToString(hotelsMakkah),
    madinahHotels = json.encodeToString(hotelsMadinah),
    transports = json.encodeToString(transports),
    ticketPkr = ticketPkr.toPlainString(),
    visaSar = visaSar.toPlainString(),
    ziyaratSar = ziyaratSar.toPlainString(),
    totalSar = calculatedCosts.totalSar.toPlainString(),
    totalPkr = calculatedCosts.totalPkr.toPlainString(),
    perPersonPkr = calculatedCosts.perPersonPkr.toPlainString(),
    grandTotalPkr = calculatedCosts.agentFinalPricePkr.toPlainString(), // Mapping agentFinalPricePkr to grand_total_pkr
    createdAt = createdAt.toIsoString(),
    updatedAt = updatedAt.toIsoString(),
    acceptedAt = acceptedAt?.toIsoString()
)

@Serializable
data class QuoteSnapshotDTO(
    val id: String,
    @SerialName("agency_id") var agencyId: String? = null,
    @SerialName("quote_id") val quoteId: String,
    @SerialName("version_number") val versionNumber: Int,
    @SerialName("snapshot_data") val snapshotData: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("created_by") val createdBy: String
)

fun QuoteSnapshot.toDTO(): QuoteSnapshotDTO = QuoteSnapshotDTO(
    id = id,
    quoteId = quoteId,
    versionNumber = versionNumber,
    snapshotData = snapshotData,
    createdAt = createdAt.toIsoString(),
    createdBy = createdBy
)

@Serializable
data class CalendarEventDTO(
    val id: String,
    @SerialName("agency_id") var agencyId: String? = null,
    @SerialName("quote_id") val quoteId: String,
    @SerialName("customer_name") val customerName: String,
    @SerialName("departure_date") val departureDate: String,
    @SerialName("return_date") val returnDate: String,
    @SerialName("duration_makkah") val durationMakkah: Int,
    @SerialName("duration_madinah") val durationMadinah: Int,
    @SerialName("hotel_names") val hotelNames: String
)

fun CalendarEvent.toDTO(): CalendarEventDTO = CalendarEventDTO(
    id = id,
    quoteId = quoteId,
    customerName = customerName,
    departureDate = departureDate.toIsoString(),
    returnDate = arrivalDate.toIsoString(),
    durationMakkah = durationMakkah,
    durationMadinah = durationMadinah,
    hotelNames = hotelNames
)

@Serializable
data class TemplateDTO(
    val id: String,
    @SerialName("agency_id") var agencyId: String? = null,
    val name: String,
    @SerialName("template_data") val templateData: String,
    @SerialName("variable_fields") val variableFields: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String
)

fun Template.toDTO(): TemplateDTO = TemplateDTO(
    id = id,
    name = name,
    templateData = templateData,
    variableFields = variableFields,
    createdAt = createdAt.toIsoString(),
    updatedAt = updatedAt.toIsoString()
)

// ---------------------------------------------------------------------------
// Cloud → Local mapper (for syncQuotesFromCloud)
// ---------------------------------------------------------------------------
fun fromCloudRow(row: kotlinx.serialization.json.JsonObject, json: kotlinx.serialization.json.Json): Quote {
    fun str(key: String) = row[key]?.let {
        if (it is kotlinx.serialization.json.JsonPrimitive && it.isString) it.content else it.toString().trim('"')
    } ?: ""
    fun strOrNull(key: String) = row[key]?.let {
        if (it == kotlinx.serialization.json.JsonNull) null
        else if (it is kotlinx.serialization.json.JsonPrimitive && it.isString) it.content.ifBlank { null }
        else it.toString().trim('"').ifBlank { null }
    }
    fun longFromIso(key: String): Long = runCatching {
        Instant.parse(str(key)).toEpochMilli()
    }.getOrDefault(0L)
    fun longOrNullFromIso(key: String): Long? = strOrNull(key)?.let {
        runCatching { Instant.parse(it).toEpochMilli() }.getOrNull()
    }
    fun decimal(key: String): BigDecimal = str(key).toBigDecimalOrNull() ?: BigDecimal.ZERO
    fun int(key: String): Int = str(key).toIntOrNull() ?: 0

    val hotelsMakkahStr = strOrNull("makkah_hotels") ?: "[]"
    val hotelsMadinahStr = strOrNull("madinah_hotels") ?: "[]"
    val transportsStr = strOrNull("transports") ?: "[]"

    val hotelsMakkah: List<HotelLineItem> = runCatching {
        json.decodeFromString<List<HotelLineItem>>(
            kotlinx.serialization.builtins.ListSerializer(HotelLineItem.serializer()), hotelsMakkahStr
        )
    }.getOrDefault(emptyList())

    val hotelsMadinah: List<HotelLineItem> = runCatching {
        json.decodeFromString<List<HotelLineItem>>(
            kotlinx.serialization.builtins.ListSerializer(HotelLineItem.serializer()), hotelsMadinahStr
        )
    }.getOrDefault(emptyList())

    val transports: List<TransportLineItem> = runCatching {
        json.decodeFromString<List<TransportLineItem>>(
            kotlinx.serialization.builtins.ListSerializer(TransportLineItem.serializer()), transportsStr
        )
    }.getOrDefault(emptyList())

    val totalSar = decimal("total_sar")
    val totalPkr = decimal("total_pkr")
    val perPersonPkr = decimal("per_person_pkr")
    val grandTotalPkr = decimal("grand_total_pkr")

    return Quote(
        id = str("id"),
        versionNumber = int("version_number").coerceAtLeast(1),
        parentQuoteId = strOrNull("parent_quote_id"),
        status = runCatching { QuoteStatus.valueOf(str("status").uppercase()) }.getOrDefault(QuoteStatus.DRAFT),
        expiryDate = longOrNullFromIso("expiry_date"),
        agentMarginType = runCatching { MarginType.valueOf(str("agent_margin_type").uppercase()) }.getOrDefault(MarginType.PERCENTAGE),
        agentMarginValue = decimal("agent_margin_value"),
        customer = CustomerDetails(
            name = strOrNull("customer_name") ?: "",
            phone = strOrNull("customer_phone"),
            email = strOrNull("customer_email"),
            notes = strOrNull("customer_notes")
        ),
        pax = int("pax").coerceAtLeast(1),
        sarRate = decimal("sar_rate").let { if (it <= BigDecimal.ZERO) BigDecimal("75") else it },
        dates = TravelDates(
            departureDate = longFromIso("departure_date"),
            arrivalDate = longFromIso("return_date")
        ),
        hotelsMakkah = hotelsMakkah,
        hotelsMadinah = hotelsMadinah,
        transports = transports,
        ticketPkr = decimal("ticket_pkr"),
        visaSar = decimal("visa_sar"),
        ziyaratSar = decimal("ziyarat_sar"),
        calculatedCosts = CalculatedCosts(
            totalSar = totalSar,
            totalPkr = totalPkr,
            perPersonPkr = perPersonPkr,
            agentFinalPricePkr = grandTotalPkr
        ),
        createdAt = longFromIso("created_at"),
        updatedAt = longFromIso("updated_at"),
        acceptedAt = longOrNullFromIso("accepted_at")
    )
}

