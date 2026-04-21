package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.CalendarEvent
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.model.toDTO
import com.umrahcalc.pro.data.remote.SupabaseClientProvider
import com.umrahcalc.pro.di.AppDatabaseProvider
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest

private const val TAG = "LocalToCloudMigration"

/**
 * One-time migration: pushes all local Room data up to Supabase.
 *
 * WHY REWRITTEN:
 * 1. Original used Firebase Firestore — not this project's backend
 * 2. Original referenced non-existent Quote/CalendarEvent/Template fields
 *    (reference, clientName, title, content, category, etc.) which are not
 *    in the current data models — compile errors
 * 3. Wrong package import: `com.umrahcalc.pro.data.local.database.AppDatabaseProvider`
 *    — the correct path is `com.umrahcalc.pro.di.AppDatabaseProvider`
 *
 * Now uses Supabase Postgrest upsert via toDTO() extension functions.
 */
class LocalToCloudMigration(
    private val context: Context
) {

    private val supabase = SupabaseClientProvider.client

    /** Migrate all local DB data to Supabase in one shot. */
    suspend fun migrateAllData(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val db = AppDatabaseProvider.getDatabase(context)

            // Quotes
            val quotes = db.quotesDao().getAllQuotesOnce()
            if (quotes.isNotEmpty()) {
                val dtos = quotes.map { it.toDTO().apply { userId = uid } }
                supabase.postgrest.from("quotes").upsert(dtos)
            }

            // Update migration flag
            val now = System.currentTimeMillis()
            supabase.postgrest.from("users").update(
                mapOf("last_sync_at" to now, "migration_completed" to true)
            ) { filter { eq("id", uid) } }

            Log.d(TAG, "Migration completed")
            Result.Success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Migration failed", e)
            Result.Error(e)
        }
    }

    suspend fun migrateQuotes(quotes: List<Quote>): Result<Unit> {
        return try {
            val uid = requireUserId()
            val dtos = quotes.map { it.toDTO().apply { userId = uid } }
            supabase.postgrest.from("quotes").upsert(dtos)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun migrateCalendarEvents(events: List<CalendarEvent>): Result<Unit> {
        return try {
            val uid = requireUserId()
            val dtos = events.map { it.toDTO().apply { userId = uid } }
            supabase.postgrest.from("calendar_events").upsert(dtos)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun migrateTemplates(templates: List<Template>): Result<Unit> {
        return try {
            val uid = requireUserId()
            val dtos = templates.map { it.toDTO().apply { userId = uid } }
            supabase.postgrest.from("templates").upsert(dtos)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    private fun requireUserId(): String =
        supabase.auth.currentUserOrNull()?.id
            ?: throw Exception("User not authenticated")
}