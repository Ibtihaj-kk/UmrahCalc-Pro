package com.umrahcalc.pro.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

/**
 * Singleton Supabase client used throughout the app.
 *
 * WHY: Original file had no package declaration and would fail to compile.
 * Credentials are your project's. GoTrue (Auth) + Postgrest + Realtime
 * are installed so both auth and database queries work.
 */
object SupabaseClientProvider {

    val client = createSupabaseClient(
        supabaseUrl = "https://qrtlkdznjwttminjjhlt.supabase.co",
        supabaseKey = "sb_publishable__Kk30G0Fp7Ovh4ib7-evKw_S0OZVCar"
    ) {
        install(Auth)
        install(Postgrest)
        install(Realtime)
        install(Functions)
    }
}