package com.umrahcalc.pro.data.repository

import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.CalendarEvent
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteSnapshot
import com.umrahcalc.pro.data.model.Template
import kotlinx.coroutines.flow.Flow

/**
 * Interface for bidirectional sync between local Room DB and Supabase Postgrest.
 */
interface CloudSyncManager {
    suspend fun syncQuotes()
    suspend fun syncQuotesToCloud(quotes: List<Quote>): Result<Unit>
    fun syncQuotesFromCloud(): Flow<List<Quote>>
    suspend fun syncQuoteSnapshots(snapshots: List<QuoteSnapshot>): Result<Unit>
    suspend fun syncCalendarEvents(events: List<CalendarEvent>): Result<Unit>
    suspend fun syncTemplates(templates: List<Template>): Result<Unit>
    suspend fun updateLastSyncAt(timestamp: Long): Result<Unit>
    suspend fun checkCloudConnection(): Boolean
    fun getAuthStateFlow(): Flow<Boolean>
    fun startAutoSync()
    fun stopAutoSync()
}