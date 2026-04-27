package com.umrahcalc.pro.data.repository

import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteSnapshot
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.model.Template
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow

interface QuoteRepository {
    fun getQuote(quoteId: String): Flow<Quote?>

    fun getAllQuotes(): Flow<List<Quote>>

    fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>>

    fun getAcceptedQuotes(): Flow<List<Quote>>

    suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote>

    suspend fun saveQuote(quote: Quote, agentName: String): Result<Quote>

    suspend fun cloneQuote(quoteId: String, markupPercent: BigDecimal): Result<Quote>

    suspend fun restoreVersion(quoteId: String, versionNumber: Int): Result<Quote>

    suspend fun acceptQuote(quoteId: String): Result<Unit>

    suspend fun expireQuote(quoteId: String): Result<Unit>

    suspend fun deleteQuote(quoteId: String): Result<Unit>

    fun getQuoteHistory(quoteId: String): Flow<List<QuoteSnapshot>>

    fun getExpiringQuotes(daysThreshold: Int): Flow<List<Quote>>

    fun getAllTemplates(): Flow<List<Template>>

    suspend fun getTemplateById(templateId: String): Result<Template>

    suspend fun saveTemplate(template: Template): Result<Template>

    suspend fun deleteTemplate(templateId: String): Result<Unit>

    // ── Cloud Sync Integration ─────────────────────────────────────────────────
    /**
     * Download quotes from cloud and merge with local database.
     * Uses conflict resolution based on updated_at timestamps.
     */
    fun syncQuotesFromCloud(): Flow<List<Quote>>

    /**
     * Upload a single quote to cloud immediately (on-demand sync).
     */
    suspend fun syncQuoteToCloud(quote: Quote): Result<Unit>

    /**
     * Get the last time quotes were synced from cloud.
     */
    suspend fun getLastSyncAt(): Long?
}
