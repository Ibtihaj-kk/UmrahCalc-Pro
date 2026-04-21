package com.umrahcalc.pro.data.remote

import com.umrahcalc.pro.data.model.Quote
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns

/**
 * Remote data source for Quotes using Supabase Postgrest.
 *
 * WHY: Original file referenced `QuoteEntity` (the stale deleted class)
 * and had no package declaration. Rewritten to work with the real
 * `Quote` model via Supabase.
 *
 * NOTE: Cloud sync of quotes is handled by CloudSyncManager.
 * This class is for direct Supabase table operations if needed.
 */
class QuoteRemoteDataSource {

    private val db = SupabaseClientProvider.client.postgrest

    /** Upsert a single quote row in Supabase `quotes` table */
    suspend fun upsertQuote(quoteMap: Map<String, Any?>) {
        db.from("quotes").upsert(quoteMap)
    }

    /** Delete a quote row by ID */
    suspend fun deleteQuote(quoteId: String) {
        db.from("quotes").delete {
            filter { eq("id", quoteId) }
        }
    }
}