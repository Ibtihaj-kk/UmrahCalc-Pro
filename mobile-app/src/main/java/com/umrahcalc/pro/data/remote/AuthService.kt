package com.umrahcalc.pro.data.remote

import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email

/**
 * Service wrapper for Supabase Auth operations.
 * WHY: Original had no package declaration and used the old
 * `SupabaseClient` name.  Now uses `SupabaseClientProvider`.
 */
class AuthService {

    val client = SupabaseClientProvider.client

    suspend fun login(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signup(email: String, password: String) {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun logout() {
        client.auth.signOut()
    }

    fun currentUserId(): String? = client.auth.currentUserOrNull()?.id
}