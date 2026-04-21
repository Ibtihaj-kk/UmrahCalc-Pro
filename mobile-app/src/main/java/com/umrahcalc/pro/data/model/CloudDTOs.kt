package com.umrahcalc.pro.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

private val json = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    coerceInputValues = true
}

@Serializable
data class QuoteDTO(
    val id: String,
    @SerialName("user_id") var userId: String? = null,
    @SerialName("version_number") val versionNumber: Int,
    @SerialName("parent_quote_id") val parentQuoteId: String?,
    val status: String,
    @SerialName("expiry_date") val expiryDate: Long?,
    @SerialName("agent_margin_type") val agentMarginType: String,
    @SerialName("agent_margin_value") val agentMarginValue: String,
    @SerialName("customer_name") val customerName: String?,
    @SerialName("customer_email") val customerEmail: String?,
    @SerialName("customer_phone") val customerPhone: String?,
    @SerialName("customer_notes") val customerNotes: String?,
    val pax: Int,
    @SerialName("sar_rate") val sarRate: String,
    @SerialName("departure_date") val departureDate: Long,
    @SerialName("arrival_date") val arrivalDate: Long,
    @SerialName("hotels_makkah") val hotelsMakkah: String,
    @SerialName("hotels_madinah") val hotelsMadinah: String,
    val transports: String,
    @SerialName("ticket_pkr") val ticketPkr: String,
    @SerialName("visa_sar") val visaSar: String,
    @SerialName("ziyarat_sar") val ziyaratSar: String,
    @SerialName("total_sar") val totalSar: String,
    @SerialName("total_pkr") val totalPkr: String,
    @SerialName("per_person_pkr") val perPersonPkr: String,
    @SerialName("agent_final_price_pkr") val agentFinalPricePkr: String,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long,
    @SerialName("accepted_at") val acceptedAt: Long?
)

fun Quote.toDTO(): QuoteDTO = QuoteDTO(
    id = id,
    versionNumber = versionNumber,
    parentQuoteId = parentQuoteId,
    status = status.name,
    expiryDate = expiryDate,
    agentMarginType = agentMarginType.name,
    agentMarginValue = agentMarginValue.toPlainString(),
    customerName = customer.name,
    customerEmail = customer.email,
    customerPhone = customer.phone,
    customerNotes = customer.notes,
    pax = pax,
    sarRate = sarRate.toPlainString(),
    departureDate = dates.departureDate,
    arrivalDate = dates.arrivalDate,
    hotelsMakkah = json.encodeToString(hotelsMakkah),
    hotelsMadinah = json.encodeToString(hotelsMadinah),
    transports = json.encodeToString(transports),
    ticketPkr = ticketPkr.toPlainString(),
    visaSar = visaSar.toPlainString(),
    ziyaratSar = ziyaratSar.toPlainString(),
    totalSar = calculatedCosts.totalSar.toPlainString(),
    totalPkr = calculatedCosts.totalPkr.toPlainString(),
    perPersonPkr = calculatedCosts.perPersonPkr.toPlainString(),
    agentFinalPricePkr = calculatedCosts.agentFinalPricePkr.toPlainString(),
    createdAt = createdAt,
    updatedAt = updatedAt,
    acceptedAt = acceptedAt
)

@Serializable
data class QuoteSnapshotDTO(
    val id: String,
    @SerialName("user_id") var userId: String? = null,
    @SerialName("quote_id") val quoteId: String,
    @SerialName("version_number") val versionNumber: Int,
    @SerialName("snapshot_data") val snapshotData: String,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("created_by") val createdBy: String
)

fun QuoteSnapshot.toDTO(): QuoteSnapshotDTO = QuoteSnapshotDTO(
    id = id,
    quoteId = quoteId,
    versionNumber = versionNumber,
    snapshotData = snapshotData,
    createdAt = createdAt,
    createdBy = createdBy
)

@Serializable
data class CalendarEventDTO(
    val id: String,
    @SerialName("user_id") var userId: String? = null,
    @SerialName("quote_id") val quoteId: String,
    @SerialName("customer_name") val customerName: String,
    @SerialName("departure_date") val departureDate: Long,
    @SerialName("arrival_date") val arrivalDate: Long,
    @SerialName("duration_makkah") val durationMakkah: Int,
    @SerialName("duration_madinah") val durationMadinah: Int,
    @SerialName("hotel_names") val hotelNames: String
)

fun CalendarEvent.toDTO(): CalendarEventDTO = CalendarEventDTO(
    id = id,
    quoteId = quoteId,
    customerName = customerName,
    departureDate = departureDate,
    arrivalDate = arrivalDate,
    durationMakkah = durationMakkah,
    durationMadinah = durationMadinah,
    hotelNames = hotelNames
)

@Serializable
data class TemplateDTO(
    val id: String,
    @SerialName("user_id") var userId: String? = null,
    val name: String,
    @SerialName("template_data") val templateData: String,
    @SerialName("variable_fields") val variableFields: String,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long
)

fun Template.toDTO(): TemplateDTO = TemplateDTO(
    id = id,
    name = name,
    templateData = templateData,
    variableFields = variableFields,
    createdAt = createdAt,
    updatedAt = updatedAt
)
