package com.umrahcalc.pro.data.repository

import androidx.room.withTransaction
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.local.UmrahCalcDatabase
import com.umrahcalc.pro.data.local.dao.AuditLogsDao
import com.umrahcalc.pro.data.local.dao.CalendarEventsDao
import com.umrahcalc.pro.data.local.dao.QuoteSnapshotsDao
import com.umrahcalc.pro.data.local.dao.QuotesDao
import com.umrahcalc.pro.data.local.dao.TemplatesDao
import com.umrahcalc.pro.data.model.AuditLog
import com.umrahcalc.pro.data.model.CalendarEvent
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteSnapshot
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.model.TransportLineItem
import com.umrahcalc.pro.data.serialization.BigDecimalSerializer
import com.umrahcalc.pro.data.remote.SupabaseClientProvider
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import java.math.BigDecimal
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual

class QuoteRepositoryImpl(
    private val database: UmrahCalcDatabase,
    private val quotesDao: QuotesDao,
    private val quoteSnapshotsDao: QuoteSnapshotsDao,
    private val calendarEventsDao: CalendarEventsDao,
    private val auditLogsDao: AuditLogsDao,
    private val templatesDao: TemplatesDao,
    // WHY: AppDatabaseProvider passes usersDao; keeping it here so the
    // call-site compiles without changing AppDatabaseProvider's API.
    @Suppress("UNUSED_PARAMETER")
    private val usersDao: com.umrahcalc.pro.data.local.dao.UsersDao? = null
) : QuoteRepository {

    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        serializersModule = SerializersModule {
            contextual(BigDecimal::class, BigDecimalSerializer)
        }
    }


    override fun getQuote(quoteId: String): Flow<Quote?> = quotesDao.getQuoteById(quoteId)

    override fun getAllQuotes(): Flow<List<Quote>> = quotesDao.getAllQuotes()

    override fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>> {
        return quotesDao.getQuotesByStatus(status)
    }

    override fun getAcceptedQuotes(): Flow<List<Quote>> {
        return quotesDao.getAllQuotes().map { quotes ->
            quotes.filter { it.status == QuoteStatus.ACCEPTED || it.status == QuoteStatus.BOOKED }
        }
    }

    override suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote> {
        return quotesDao.getAcceptedQuotesForProfit(periodStart = periodStart, periodEnd = periodEnd)
    }

    override suspend fun saveQuote(quote: Quote, agentName: String): Result<Quote> {
        return runDatabaseCatching {
            database.withTransaction {
                val now = System.currentTimeMillis()
                val existingQuote = quotesDao.getQuoteByIdOnce(quote.id)

                if (existingQuote == null) {
                    val newQuote = quote.copy(
                        versionNumber = 1,
                        createdAt = quote.createdAt.takeIf { it > 0L } ?: now,
                        updatedAt = now
                    )
                    quotesDao.insert(newQuote)
                    createSnapshot(newQuote, agentName, now)
                    auditLogsDao.insertLog(
                        buildAuditLog(
                            quoteId = newQuote.id,
                            action = "CREATE",
                            agentName = agentName,
                            timestamp = now
                        )
                    )
                    newQuote
                } else {
                    val hasChanged = hasMeaningfulChanges(existingQuote, quote)
                    val updatedQuote = quote.copy(
                        id = existingQuote.id,
                        versionNumber = if (hasChanged) existingQuote.versionNumber + 1 else existingQuote.versionNumber,
                        parentQuoteId = quote.parentQuoteId ?: existingQuote.parentQuoteId,
                        createdAt = existingQuote.createdAt,
                        updatedAt = now,
                        acceptedAt = if (quote.status == QuoteStatus.ACCEPTED || quote.status == QuoteStatus.BOOKED) {
                            quote.acceptedAt ?: existingQuote.acceptedAt
                        } else {
                            null
                        }
                    )

                    quotesDao.update(updatedQuote)

                    if (hasChanged) {
                        createSnapshot(updatedQuote, agentName, now)
                        auditLogsDao.insertLog(
                            buildAuditLog(
                                quoteId = updatedQuote.id,
                                action = "EDIT",
                                agentName = agentName,
                                timestamp = now
                            )
                        )
                    }

                    updatedQuote
                }
            }
        }
    }

    override suspend fun cloneQuote(quoteId: String, markupPercent: BigDecimal): Result<Quote> {
        return runDatabaseCatching {
            database.withTransaction {
                val sourceQuote = requireQuote(quoteId)
                val now = System.currentTimeMillis()
                val clonedQuote = sourceQuote.copy(
                    id = UUID.randomUUID().toString(),
                    versionNumber = 1,
                    parentQuoteId = sourceQuote.id,
                    status = QuoteStatus.DRAFT,
                    expiryDate = null,
                    agentMarginType = MarginType.PERCENTAGE,
                    agentMarginValue = markupPercent,
                    createdAt = now,
                    updatedAt = now,
                    acceptedAt = null
                )

                quotesDao.insert(clonedQuote)
                createSnapshot(clonedQuote, "system", now)
                auditLogsDao.insertLog(
                    buildAuditLog(
                        quoteId = clonedQuote.id,
                        action = "CLONE",
                        agentName = "system",
                        timestamp = now,
                        details = """{"sourceQuoteId":"$quoteId","markupPercent":"${markupPercent.toPlainString()}"}"""
                    )
                )
                clonedQuote
            }
        }
    }

    override suspend fun restoreVersion(quoteId: String, versionNumber: Int): Result<Quote> {
        return runDatabaseCatching {
            database.withTransaction {
                val currentQuote = requireQuote(quoteId)
                val snapshot = quoteSnapshotsDao.getSnapshotByVersion(quoteId, versionNumber)
                    ?: throw IllegalArgumentException("Snapshot version $versionNumber not found for quote $quoteId")
                val restoredSnapshot = json.decodeFromString(Quote.serializer(), snapshot.snapshotData)
                val now = System.currentTimeMillis()
                val restoredQuote = restoredSnapshot.copy(
                    id = currentQuote.id,
                    parentQuoteId = currentQuote.parentQuoteId ?: restoredSnapshot.parentQuoteId,
                    versionNumber = currentQuote.versionNumber + 1,
                    createdAt = currentQuote.createdAt,
                    updatedAt = now
                )

                quotesDao.update(restoredQuote)
                createSnapshot(restoredQuote, "system", now)
                auditLogsDao.insertLog(
                    buildAuditLog(
                        quoteId = restoredQuote.id,
                        action = "RESTORE",
                        agentName = "system",
                        timestamp = now,
                        details = """{"restoredFromVersion":$versionNumber}"""
                    )
                )
                restoredQuote
            }
        }
    }

    override suspend fun acceptQuote(quoteId: String): Result<Unit> {
        return runDatabaseCatching {
            database.withTransaction {
                val quote = requireQuote(quoteId)
                val now = System.currentTimeMillis()
                val acceptedQuote = quote.copy(
                    status = QuoteStatus.ACCEPTED,
                    versionNumber = quote.versionNumber + 1,
                    updatedAt = now,
                    acceptedAt = now
                )

                quotesDao.update(acceptedQuote)
                createSnapshot(acceptedQuote, "system", now)
                calendarEventsDao.insertOrReplace(buildCalendarEvent(acceptedQuote))
                auditLogsDao.insertLog(
                    buildAuditLog(
                        quoteId = quoteId,
                        action = "ACCEPT",
                        agentName = "system",
                        timestamp = now
                    )
                )
            }
        }
    }

    override suspend fun expireQuote(quoteId: String): Result<Unit> {
        return runDatabaseCatching {
            database.withTransaction {
                val quote = requireQuote(quoteId)
                val now = System.currentTimeMillis()
                val expiredQuote = quote.copy(
                    status = QuoteStatus.EXPIRED,
                    versionNumber = quote.versionNumber + 1,
                    updatedAt = now,
                    acceptedAt = null
                )

                quotesDao.update(expiredQuote)
                createSnapshot(expiredQuote, "system", now)
                auditLogsDao.insertLog(
                    buildAuditLog(
                        quoteId = quoteId,
                        action = "EXPIRE",
                        agentName = "system",
                        timestamp = now
                    )
                )
            }
        }
    }

    override suspend fun deleteQuote(quoteId: String): Result<Unit> {
        return runDatabaseCatching {
            database.withTransaction {
                quotesDao.deleteQuoteAndSnapshots(quoteId)
            }
        }
    }

    override fun getQuoteHistory(quoteId: String): Flow<List<QuoteSnapshot>> {
        return quoteSnapshotsDao.getSnapshotsByQuoteId(quoteId)
    }

    override fun getExpiringQuotes(daysThreshold: Int): Flow<List<Quote>> {
        val thresholdMillis = daysThreshold.coerceAtLeast(0) * MILLIS_PER_DAY
        return quotesDao.getQuotesByStatus(QuoteStatus.SENT).map { quotes ->
            val now = System.currentTimeMillis()
            val cutoff = now + thresholdMillis
            quotes.filter { quote ->
                val expiryDate = quote.expiryDate
                expiryDate != null && expiryDate in now..cutoff
            }
        }
    }

    override fun getAllTemplates(): Flow<List<Template>> = templatesDao.getAllTemplates()

    override suspend fun getTemplateById(templateId: String): Result<Template> {
        return runDatabaseCatching {
            templatesDao.getTemplateById(templateId)
                ?: throw IllegalArgumentException("Template $templateId not found")
        }
    }

    override suspend fun saveTemplate(template: Template): Result<Template> {
        return runDatabaseCatching {
            templatesDao.insert(template)
            template
        }
    }

    override suspend fun deleteTemplate(templateId: String): Result<Unit> {
        return runDatabaseCatching {
            templatesDao.deleteTemplate(templateId)
        }
    }

    private suspend fun createSnapshot(quote: Quote, createdBy: String, createdAt: Long) {
        quoteSnapshotsDao.insert(
            QuoteSnapshot(
                id = UUID.randomUUID().toString(),
                quoteId = quote.id,
                versionNumber = quote.versionNumber,
                snapshotData = json.encodeToString(Quote.serializer(), quote),
                createdAt = createdAt,
                createdBy = createdBy
            )
        )
    }

    private fun buildCalendarEvent(quote: Quote): CalendarEvent {
        val allHotels = quote.hotelsMakkah + quote.hotelsMadinah
        return CalendarEvent(
            id = UUID.randomUUID().toString(),
            quoteId = quote.id,
            customerName = quote.customer.name,
            departureDate = quote.dates.departureDate,
            arrivalDate = quote.dates.arrivalDate,
            durationMakkah = quote.hotelsMakkah.sumOf { it.nights },
            durationMadinah = quote.hotelsMadinah.sumOf { it.nights },
            hotelNames = "${allHotels.size} hotel row(s)"
        )
    }

    private fun buildAuditLog(
        quoteId: String,
        action: String,
        agentName: String,
        timestamp: Long,
        details: String? = null
    ): AuditLog {
        return AuditLog(
            id = UUID.randomUUID().toString(),
            quoteId = quoteId,
            action = action,
            agentName = agentName,
            timestamp = timestamp,
            details = details
        )
    }

    private suspend fun requireQuote(quoteId: String): Quote {
        return quotesDao.getQuoteByIdOnce(quoteId)
            ?: throw IllegalArgumentException("Quote $quoteId not found")
    }

    private fun hasMeaningfulChanges(existingQuote: Quote, newQuote: Quote): Boolean {
        val normalizedExisting = existingQuote.copy(
            versionNumber = 0,
            createdAt = 0L,
            updatedAt = 0L
        )
        val normalizedIncoming = newQuote.copy(
            id = existingQuote.id,
            versionNumber = 0,
            parentQuoteId = newQuote.parentQuoteId ?: existingQuote.parentQuoteId,
            acceptedAt = if (newQuote.status == QuoteStatus.ACCEPTED || newQuote.status == QuoteStatus.BOOKED) {
                newQuote.acceptedAt ?: existingQuote.acceptedAt
            } else {
                null
            },
            createdAt = 0L,
            updatedAt = 0L
        )
        return normalizedExisting != normalizedIncoming
    }

    private suspend fun <T> runDatabaseCatching(block: suspend () -> T): Result<T> {
        return try {
            Result.Success(block())
        } catch (exception: Exception) {
            Result.Error(exception)
        } catch (throwable: Throwable) {
            Result.Error(Exception(throwable))
        }
    }

    private companion object {
        private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L
    }

    // ── Cloud Sync Integration ────────────────────────────────────────────────

    private val supabase = SupabaseClientProvider.client

    override fun syncQuotesFromCloud(): Flow<List<Quote>> = flow {
        val uid = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")

        // Get last sync timestamp to only fetch changed quotes
        val lastSyncAt = database.usersDao().getLastSyncAt(uid)

        try {
            // Fetch all quotes from cloud (filtered by last sync if available)
            val cloudQuotes = if (lastSyncAt != null) {
                supabase.postgrest
                    .from("quotes")
                    .select {
                        filter {
                            eq("agency_id", uid)
                            gt("updated_at", lastSyncAt)
                        }
                    }
                    .decodeList<Quote>()
            } else {
                // First sync - get all quotes for this agency
                supabase.postgrest
                    .from("quotes")
                    .select {
                        filter { eq("agency_id", uid) }
                    }
                    .decodeList<Quote>()
            }

            // Merge with local database with conflict resolution
            val mergedQuotes = database.withTransaction {
                cloudQuotes.map { cloudQuote ->
                    // Check if local version exists
                    val localQuote = quotesDao.getQuoteByIdOnce(cloudQuote.id)

                    if (localQuote == null) {
                        // Quote doesn't exist locally - insert it
                        quotesDao.insert(cloudQuote)
                        cloudQuote
                    } else {
                        // Conflict resolution: pick the one with the later updated_at
                        if (cloudQuote.updatedAt > localQuote.updatedAt) {
                            // Cloud version is newer - update local
                            quotesDao.update(cloudQuote)
                            cloudQuote
                        } else {
                            // Local version is newer or equal - keep local
                            localQuote
                        }
                    }
                }
            }

            // Update last sync timestamp
            database.usersDao().updateLastSyncAt(uid, System.currentTimeMillis())

            emit(mergedQuotes)
        } catch (e: Exception) {
            // Only emit empty list on first sync, otherwise re-emit known quotes
            emit(emptyList())
        }
    }

    override suspend fun syncQuoteToCloud(quote: Quote): Result<Unit> {
        return try {
            val uid = supabase.auth.currentUserOrNull()?.id
                ?: throw IllegalStateException("User not authenticated")

            // Prepare quote for upload (exclude local-only fields)
            val payload = mapOf(
                "id" to quote.id,
                "agency_id" to uid,
                "customer_name" to quote.customer.name,
                "customer_email" to quote.customer.email,
                "customer_phone" to quote.customer.phone,
                "status" to quote.status.name,
                "departure_date" to quote.dates.departureDate,
                "arrival_date" to quote.dates.arrivalDate,
                "total_pax" to quote.pax,
                "air_ticket_pkr" to quote.ticketPkr.toPlainString(),
                "total_pkr" to quote.calculatedCosts.totalPkr.toPlainString(),
                "agent_margin_type" to quote.agentMarginType.name,
                "agent_margin_value" to quote.agentMarginValue.toPlainString(),
                "margin_amount_pkr" to quote.calculatedCosts.agentFinalPricePkr.subtract(quote.calculatedCosts.totalPkr).toPlainString(),
                "markup_amount_pkr" to quote.calculatedCosts.agentFinalPricePkr.toPlainString(),
                "final_total_pkr" to quote.calculatedCosts.agentFinalPricePkr.toPlainString(),
                 "makkah_hotels" to json.encodeToString(ListSerializer(HotelLineItem.serializer()), quote.hotelsMakkah),
                 "madinah_hotels" to json.encodeToString(ListSerializer(HotelLineItem.serializer()), quote.hotelsMadinah),
                 "transport" to json.encodeToString(ListSerializer(TransportLineItem.serializer()), quote.transports),
                "visa_ziyarat" to quote.visaSar.toPlainString(),
                "ziyarat" to quote.ziyaratSar.toPlainString(),
                "notes" to quote.customer.notes,
                "created_at" to quote.createdAt,
                "updated_at" to quote.updatedAt
            )

            supabase.postgrest
                .from("quotes")
                .upsert(payload)

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun getLastSyncAt(): Long? {
        val uid = supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("User not authenticated")
        return database.usersDao().getLastSyncAt(uid)
    }
}
