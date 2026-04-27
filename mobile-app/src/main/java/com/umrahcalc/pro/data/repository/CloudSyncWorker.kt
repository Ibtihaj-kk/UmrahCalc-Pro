package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.umrahcalc.pro.data.remote.SupabaseClientProvider
import com.umrahcalc.pro.di.AppDatabaseProvider
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import com.umrahcalc.pro.data.model.toDTO

private const val TAG = "CloudSyncWorker"

/**
 * Background WorkManager worker that syncs local quotes to Supabase.
 *
 * WHY REWRITTEN:
 * 1. Old code used Firebase Auth/Firestore — replaced with Supabase
 * 2. Old code referenced non-existent Quote fields (reference, clientName,
 *    items, totalAmount) — compile errors
 * 3. Changed from Worker (blocking) to CoroutineWorker (suspend-friendly)
 *    so we don't need Tasks.await() workarounds
 */
class CloudSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val supabase = SupabaseClientProvider.client
            val currentUser = supabase.auth.currentUserOrNull()
            if (currentUser == null) {
                Log.w(TAG, "No user logged in — skipping sync")
                return Result.success()
            }

            val db = AppDatabaseProvider.getDatabase(applicationContext)
            val quotesDao = db.quotesDao()

            // Fetch all local quotes and sync to Supabase `quotes` table
            val localQuotes = quotesDao.getAllQuotesOnce()
            if (localQuotes.isNotEmpty()) {
                Log.d(TAG, "Syncing ${localQuotes.size} quotes to Supabase")
                val dtos = localQuotes.map { it.toDTO().apply { agentId = currentUser.id } }
                supabase.postgrest.from("quotes").upsert(dtos)
            }

            // Update lastSyncAt in Supabase users table
            val now = System.currentTimeMillis()
            supabase.postgrest.from("users")
                .update(mapOf("last_sync_at" to now)) {
                    filter { eq("id", currentUser.id) }
                }

            Log.d(TAG, "Cloud sync completed")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Cloud sync failed", e)
            Result.failure()
        }
    }
}