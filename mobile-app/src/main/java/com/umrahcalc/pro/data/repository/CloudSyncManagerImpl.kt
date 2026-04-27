package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.CalendarEvent
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteSnapshot
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.model.toDTO
import com.umrahcalc.pro.data.remote.SupabaseClientProvider
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow

private const val TAG = "CloudSyncManager"

class CloudSyncManagerImpl(
    private val context: Context,
    private val userRepository: UserRepository,
    private val quotesDao: com.umrahcalc.pro.data.local.dao.QuotesDao
) : CloudSyncManager {
    private val supabase = SupabaseClientProvider.client

    override suspend fun syncQuotes() {
        val user = userRepository.getCurrentUser().firstOrNull() ?: return
        val agencyId = user.agencyId ?: return

        // 1. Fetch local quotes
        val localQuotes = quotesDao.getAllQuotesOnce()

        // 2. Fetch remote quotes
        val remoteRows = supabase.postgrest.from("quotes")
            .select { filter { eq("agency_id", agencyId) } }
            .decodeList<kotlinx.serialization.json.JsonObject>()
        
        val localJson = kotlinx.serialization.json.Json { 
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
        val remoteQuotes = remoteRows.mapNotNull { row ->
            runCatching { com.umrahcalc.pro.data.model.fromCloudRow(row, localJson) }.getOrNull()
        }

        // 3. Conflict Resolution
        for (local in localQuotes) {
            val remote = remoteQuotes.find { it.id == local.id }
            if (remote == null || local.updatedAt > remote.updatedAt) {
                // Push local
                val dto = local.toDTO().apply {
                    this.agencyId = agencyId
                    this.agentId = user.id
                }
                supabase.postgrest.from("quotes").upsert(dto)
            } else if (remote.updatedAt > local.updatedAt) {
                // Pull remote
                quotesDao.insert(remote)
            }
        }

        // 4. Pull missing remote quotes
        for (remote in remoteQuotes) {
            if (localQuotes.none { it.id == remote.id }) {
                quotesDao.insert(remote)
            }
        }
    }

    override suspend fun syncQuotesToCloud(quotes: List<Quote>): Result<Unit> = runSafely("syncQuotesToCloud") {
        val user = userRepository.getCurrentUser().firstOrNull() 
            ?: throw Exception("User not authenticated — cannot sync to cloud")
            
        val agencyId = user.agencyId ?: throw Exception("User has no associated agency")
        
        for (quote in quotes) {
            val dto = quote.toDTO().apply { 
                this.agencyId = agencyId
                this.agentId = user.id
            }
            
            // Call the versioned sync RPC for each quote
            supabase.postgrest.rpc("sync_quote_versioned", dto)
        }
    }

    override fun syncQuotesFromCloud(): Flow<List<Quote>> = flow {
        try {
            val user = userRepository.getCurrentUser().firstOrNull()
                ?: run { emit(emptyList()); return@flow }
            val agencyId = user.agencyId
                ?: run { emit(emptyList()); return@flow }

            val rows = supabase.postgrest
                .from("quotes")
                .select { filter { eq("agency_id", agencyId) } }
                .decodeList<kotlinx.serialization.json.JsonObject>()

            val localJson = kotlinx.serialization.json.Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }

            val cloudQuotes: List<Quote> = rows.mapNotNull { row ->
                runCatching {
                    com.umrahcalc.pro.data.model.fromCloudRow(row, localJson)
                }.getOrNull()
            }

            emit(cloudQuotes)
        } catch (e: Exception) {
            Log.e(TAG, "syncQuotesFromCloud failed: ${e.message}", e)
            emit(emptyList())
        }
    }

    override suspend fun syncQuoteSnapshots(snapshots: List<QuoteSnapshot>): Result<Unit> = runSafely("syncQuoteSnapshots") {
        val user = userRepository.getCurrentUser().firstOrNull() ?: throw Exception("Not auth")
        val agencyId = user.agencyId ?: throw Exception("No agency")
        
        val dtos = snapshots.map { it.toDTO().apply { this.agencyId = agencyId } }
        supabase.postgrest.from("quote_snapshots").upsert(dtos)
    }

    override suspend fun syncCalendarEvents(events: List<CalendarEvent>): Result<Unit> = runSafely("syncCalendarEvents") {
        val user = userRepository.getCurrentUser().firstOrNull() ?: throw Exception("Not auth")
        val agencyId = user.agencyId ?: throw Exception("No agency")
        
        val dtos = events.map { it.toDTO().apply { this.agencyId = agencyId } }
        supabase.postgrest.from("calendar_events").upsert(dtos)
    }

    override suspend fun syncTemplates(templates: List<Template>): Result<Unit> = runSafely("syncTemplates") {
        val user = userRepository.getCurrentUser().firstOrNull() ?: throw Exception("Not auth")
        val agencyId = user.agencyId ?: throw Exception("No agency")
        
        val dtos = templates.map { it.toDTO().apply { this.agencyId = agencyId } }
        supabase.postgrest.from("templates").upsert(dtos)
    }

    override suspend fun updateLastSyncAt(timestamp: Long): Result<Unit> = runSafely("updateLastSyncAt") {
        userRepository.updateLastSyncAt(timestamp)
    }

    override suspend fun checkCloudConnection(): Boolean = try {
        supabase.auth.currentUserOrNull() != null
    } catch (e: Exception) { false }

    override fun getAuthStateFlow(): Flow<Boolean> = flow {
        emit(supabase.auth.currentUserOrNull() != null)
    }

    override fun startAutoSync() {
        try {
            // Requirements: background sync every 6 hours
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "cloud_sync_periodic",
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<CloudSyncWorker>(6, TimeUnit.HOURS)
                    .build()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start auto sync", e)
        }
    }

    override fun stopAutoSync() {
        try {
            WorkManager.getInstance(context).cancelUniqueWork("cloud_sync_periodic")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop auto sync", e)
        }
    }

    private suspend fun runSafely(tag: String, block: suspend () -> Unit): Result<Unit> {
        return try {
            block()
            Result.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "$tag failed: ${e.message}", e)
            Result.Error(e)
        }
    }
}
