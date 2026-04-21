package com.umrahcalc.pro.data.remote

/**
 * Marker interface for REST API definitions (future use with Ktor or similar).
 *
 * WHY: Original file used Retrofit annotations (@POST, @Body) which are
 * not a declared dependency — Retrofit is not in build.gradle.kts.
 * Replaced with a clean placeholder to prevent compile errors.
 * Supabase Postgrest replaces the need for Retrofit here.
 */
interface AgentApi {
    // Reserved for future REST endpoint definitions
}