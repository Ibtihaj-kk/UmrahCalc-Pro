package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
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
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

private const val TAG = "CloudSyncManager"

class CloudSyncManagerImpl(
    private val context: Context,
    private val userRepository: UserRepository
) : CloudSyncManager {
    private val supabase = SupabaseClientProvider.client

    override suspend fun syncQuotesToCloud(quotes: List<Quote>): Result<Unit> = runSafely("syncQuotesToCloud") {
        val uid = requireUserId()
        val dtos = quotes.map { it.toDTO().apply { userId = uid } }
        supabase.postgrest.from("quotes").upsert(dtos)
    }

    override fun syncQuotesFromCloud(): Flow<List<Quote>> = flow { emit(emptyList()) }

    override suspend fun syncQuoteSnapshots(snapshots: List<QuoteSnapshot>): Result<Unit> = runSafely("syncQuoteSnapshots") {
        val uid = requireUserId()
        val dtos = snapshots.map { it.toDTO().apply { userId = uid } }
        supabase.postgrest.from("quote_snapshots").upsert(dtos)
    }

    override suspend fun syncCalendarEvents(events: List<CalendarEvent>): Result<Unit> = runSafely("syncCalendarEvents") {
        val uid = requireUserId()
        val dtos = events.map { it.toDTO().apply { userId = uid } }
        supabase.postgrest.from("calendar_events").upsert(dtos)
    }

    override suspend fun syncTemplates(templates: List<Template>): Result<Unit> = runSafely("syncTemplates") {
        val uid = requireUserId()
        val dtos = templates.map { it.toDTO().apply { userId = uid } }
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
            WorkManager.getInstance(context).enqueueUniqueWork(
                "cloud_sync",
                ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<CloudSyncWorker>()
                    .setInitialDelay(15, TimeUnit.MINUTES)
                    .build()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start auto sync", e)
        }
    }

    override fun stopAutoSync() {
        try {
            WorkManager.getInstance(context).cancelUniqueWork("cloud_sync")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop auto sync", e)
        }
    }

    private fun requireUserId(): String =
        supabase.auth.currentUserOrNull()?.id
            ?: throw Exception("User not authenticated — cannot sync to cloud")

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
