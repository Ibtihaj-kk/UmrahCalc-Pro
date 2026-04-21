package com.umrahcalc.pro.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable



@Serializable
@Entity(
    tableName = "quotes",
    foreignKeys = [
        ForeignKey(
            entity = Quote::class,
            parentColumns = ["id"],
            childColumns = ["parentQuoteId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["createdAt"]),
        Index(value = ["status"]),
        Index(value = ["status", "acceptedAt"]),
        Index(value = ["parentQuoteId"])
    ]
)
data class Quote(
    @PrimaryKey
    val id: String,
    val versionNumber: Int = 1,
    val parentQuoteId: String? = null,
    val status: QuoteStatus = QuoteStatus.DRAFT,
    val expiryDate: Long? = null,
    val agentMarginType: MarginType = MarginType.PERCENTAGE,
    @Contextual val agentMarginValue: BigDecimal,
    @Embedded(prefix = "customer_")
    val customer: CustomerDetails,
    val pax: Int,
    @Contextual val sarRate: BigDecimal,
    @Embedded(prefix = "dates_")
    val dates: TravelDates,
    val hotelsMakkah: List<HotelLineItem>,
    val hotelsMadinah: List<HotelLineItem>,
    val transports: List<TransportLineItem>,
    @Contextual val ticketPkr: BigDecimal,
    @Contextual val visaSar: BigDecimal,
    @Contextual val ziyaratSar: BigDecimal,
    @Embedded(prefix = "calculated_")
    val calculatedCosts: CalculatedCosts,
    val createdAt: Long,
    val updatedAt: Long,
    val acceptedAt: Long? = null
)

@Entity(
    tableName = "quote_snapshots",
    foreignKeys = [
        ForeignKey(
            entity = Quote::class,
            parentColumns = ["id"],
            childColumns = ["quoteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["quoteId"]),
        Index(value = ["quoteId", "versionNumber"], unique = true)
    ]
)
data class QuoteSnapshot(
    @PrimaryKey
    val id: String,
    val quoteId: String,
    val versionNumber: Int,
    val snapshotData: String,
    val createdAt: Long,
    val createdBy: String
)

@Entity(
    tableName = "templates",
    indices = [Index(value = ["name"], unique = true)]
)
data class Template(
    @PrimaryKey
    val id: String,
    val name: String,
    val templateData: String,
    val variableFields: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "calendar_events",
    foreignKeys = [
        ForeignKey(
            entity = Quote::class,
            parentColumns = ["id"],
            childColumns = ["quoteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["quoteId"], unique = true),
        Index(value = ["departureDate"])
    ]
)
data class CalendarEvent(
    @PrimaryKey
    val id: String,
    val quoteId: String,
    val customerName: String,
    val departureDate: Long,
    val arrivalDate: Long,
    val durationMakkah: Int,
    val durationMadinah: Int,
    val hotelNames: String
)

@Entity(
    tableName = "audit_logs",
    foreignKeys = [
        ForeignKey(
            entity = Quote::class,
            parentColumns = ["id"],
            childColumns = ["quoteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["quoteId"]),
        Index(value = ["timestamp"])
    ]
)
data class AuditLog(
    @PrimaryKey
    val id: String,
    val quoteId: String,
    val action: String,
    val agentName: String,
    val timestamp: Long,
    val details: String? = null
)
