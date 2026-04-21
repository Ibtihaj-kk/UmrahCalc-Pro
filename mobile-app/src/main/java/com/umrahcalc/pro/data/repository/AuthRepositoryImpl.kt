package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.SubscriptionTier
import com.umrahcalc.pro.data.model.User
import com.umrahcalc.pro.data.remote.SupabaseClientProvider
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private const val TAG = "AuthRepositoryImpl"

/**
 * AuthRepository backed by Supabase GoTrue + Postgrest.
 *
 * WHY REWRITTEN:
 * - Original used Firebase Auth which is not the user's backend
 * - firebaseUserToUser() referenced fields (phone, avatarUrl, role) that
 *   didn't exist on User — compile error
 * - Now uses Supabase GoTrue which the project already has as a dependency
 */
class AuthRepositoryImpl(
    private val context: Context
) : AuthRepository {

    private val supabase = SupabaseClientProvider.client

    override suspend fun login(email: String, password: String): Result<User?> {
        return try {
            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val supabaseUser = supabase.auth.currentUserOrNull()
                ?: return Result.Error(Exception("Authentication failed"))
            Result.Success(supabaseUserToUser(supabaseUser))
        } catch (e: Exception) {
            Log.e(TAG, "Login failed", e)
            Result.Error(mapAuthError(e))
        }
    }

    override suspend fun signup(email: String, password: String, name: String?): Result<User?> {
        return try {
            supabase.auth.signUpWith(Email) {
                this.email = email
                this.password = password
                data = buildJsonObject {
                    put("display_name", name ?: email.substringBefore("@"))
                }
            }
            val supabaseUser = supabase.auth.currentUserOrNull()
                ?: return Result.Error(Exception("Signup failed — no session returned"))

            // Create user record in Supabase `users` table
            val now = System.currentTimeMillis()
            val userRecord = mapOf(
                "id" to supabaseUser.id,
                "email" to email,
                "name" to (name ?: email.substringBefore("@")),
                "created_at" to now,
                "last_login_at" to now,
                "subscription_tier" to SubscriptionTier.FREE.name,
                "is_subscription_active" to false,
                "monthly_usage" to 0,
                "monthly_limit" to 10,
                "cloud_sync_enabled" to false
            )
            try {
                supabase.postgrest.from("users").upsert(userRecord)
            } catch (e: Exception) {
                Log.w(TAG, "Could not create user profile in DB: ${e.message}")
            }

            Result.Success(supabaseUserToUser(supabaseUser))
        } catch (e: Exception) {
            Log.e(TAG, "Signup failed", e)
            Result.Error(mapAuthError(e))
        }
    }

    override suspend fun getCurrentUser(): Result<User?> {
        return try {
            val supabaseUser = supabase.auth.currentUserOrNull()
            if (supabaseUser != null) {
                Result.Success(supabaseUserToUser(supabaseUser))
            } else {
                Result.Success(null)
            }
        } catch (e: Exception) {
            Result.Error(Exception("Failed to get current user: ${e.message}"))
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            supabase.auth.signOut()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Logout failed: ${e.message}"))
        }
    }

    override fun isUserAuthenticated(): Boolean {
        return supabase.auth.currentUserOrNull() != null
    }

    // ── Private helpers ─────────────────────────────────────────────────────

    private fun supabaseUserToUser(user: io.github.jan.supabase.gotrue.user.UserInfo): User {
        val meta = user.userMetadata
        return User(
            id = user.id,
            email = user.email ?: "",
            name = meta?.get("display_name")?.toString()?.trim('"'),
            phone = null,
            avatarUrl = null,
            role = null,
            createdAt = System.currentTimeMillis(),
            lastLoginAt = System.currentTimeMillis(),
            subscriptionTier = SubscriptionTier.FREE,
            isSubscriptionActive = false,
            subscriptionExpiresAt = null,
            monthlyUsage = 0,
            monthlyLimit = 10,
            cloudSyncEnabled = false,
            lastSyncAt = null,
            deviceId = null,
            userMetadata = emptyMap()
        )
    }

    private fun mapAuthError(e: Exception): Exception {
        val msg = e.message?.lowercase() ?: ""
        return when {
            "network" in msg || "timeout" in msg ->
                Exception("Network error. Please check your connection.")
            "invalid login credentials" in msg || "wrong password" in msg ->
                Exception("Invalid email or password.")
            "email already" in msg || "already registered" in msg ->
                Exception("Email already registered. Try logging in.")
            "weak password" in msg ->
                Exception("Password is too weak. Use at least 6 characters.")
            "invalid email" in msg ->
                Exception("Invalid email format.")
            else -> Exception("Authentication failed. Please try again.")
        }
    }
}