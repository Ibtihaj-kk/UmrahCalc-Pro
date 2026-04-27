package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.SubscriptionStatus
import com.umrahcalc.pro.data.model.SubscriptionTier
import com.umrahcalc.pro.data.model.User
import com.umrahcalc.pro.data.remote.SupabaseClientProvider
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable

private const val TAG = "UserRepositoryImpl"

// DataStore extension on Context  (one per process — singleton)
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")

private val KEY_USER_ID = stringPreferencesKey("user_id")  // FIX: was Preferences.Key.String() — that constructor doesn't exist

/**
 * UserRepository backed by Supabase Auth (GoTrue) + Supabase Postgrest.
 *
 * WHY REWRITTEN:
 * 1. Original used Firebase Auth/Firestore — not this project's backend
 * 2. DataStore null-assignment bug: `preferences[Key] = null` is not
 *    valid. The fix is `preferences.remove(key)`.
 * 3. `Preferences.Key.String("user_id")` constructor doesn't exist —
 *    the correct API is `stringPreferencesKey("user_id")`.
 * 4. `User.toObject()` doesn't work with Supabase — we do manual mapping.
 */
class UserRepositoryImpl(
    private val context: Context
) : UserRepository {

    private val supabase = SupabaseClientProvider.client

    // ── Auth state ───────────────────────────────────────────────────────────

    override fun getCurrentUser(): Flow<User?> = flow {
        val supabaseUser = supabase.auth.currentUserOrNull()
        if (supabaseUser != null) {
            emit(fetchUserFromDb(supabaseUser.id) ?: supabaseUserToUser(supabaseUser))
        } else {
            emit(null)
        }
    }

    override fun getUserById(userId: String): Flow<User?> = flow {
        try {
            emit(fetchUserFromDb(userId))
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user by ID: $userId", e)
            emit(null)
        }
    }

    override fun isAuthenticated(): Flow<Boolean> = flow {
        emit(supabase.auth.currentUserOrNull() != null)
    }

    // ── Write operations ─────────────────────────────────────────────────────

    override suspend fun signup(email: String, password: String, name: String): Result<User> {
        return try {
            val authRepo = AuthRepositoryImpl(context)
            when (val result = authRepo.signup(email, password, name)) {
                is Result.Success -> {
                    val user = result.data ?: return Result.Error(Exception("Signup succeeded but no user returned"))
                    Result.Success(user)
                }
                is Result.Error -> Result.Error(result.exception)
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authRepo = AuthRepositoryImpl(context)
            when (val result = authRepo.login(email, password)) {
                is Result.Success -> {
                    val user = result.data ?: return Result.Error(Exception("Login succeeded but no user returned"))
                    // Persist user ID in DataStore
                    context.dataStore.edit { prefs -> prefs[KEY_USER_ID] = user.id }
                    Result.Success(user)
                }
                is Result.Error -> Result.Error(result.exception)
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun signout() {
        try {
            supabase.auth.signOut()
            // FIX: Original did `preferences[key] = null` which is a compile error.
            // Correct API is preferences.remove(key).
            context.dataStore.edit { prefs -> prefs.remove(KEY_USER_ID) }
        } catch (e: Exception) {
            Log.e(TAG, "Error signing out", e)
        }
    }

    override suspend fun updateUserProfile(name: String?, email: String?): Result<User> {
        return try {
            val supabaseUser = supabase.auth.currentUserOrNull()
                ?: throw Exception("No user logged in")

            val updates = mutableMapOf<String, Any?>()
            name?.let { updates["name"] = it }
            email?.let { updates["email"] = it }

            if (updates.isNotEmpty()) {
                supabase.postgrest.from("users")
                    .update(updates) {
                        filter { eq("id", supabaseUser.id) }
                    }
            }

            val updated = fetchUserFromDb(supabaseUser.id) ?: supabaseUserToUser(supabaseUser)
            Result.Success(updated)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun updateDeviceId(deviceId: String) {
        try {
            val uid = supabase.auth.currentUserOrNull()?.id
                ?: throw Exception("No user logged in")
            supabase.postgrest.from("users")
                .update(mapOf("device_id" to deviceId)) {
                    filter { eq("id", uid) }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating device ID", e)
        }
    }

    override suspend fun getUserByEmail(email: String): Result<User> {
        return try {
            val rows = supabase.postgrest.from("users")
                .select(Columns.ALL) {
                    filter { eq("email", email) }
                    limit(1)
                }
                .decodeList<UserRow>()
            val row = rows.firstOrNull()
                ?: return Result.Error(Exception("User not found"))
            Result.Success(userRowToUser(row))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun updateSubscriptionTier(tier: SubscriptionTier): Result<User> {
        return try {
            val uid = supabase.auth.currentUserOrNull()?.id
                ?: throw Exception("No user logged in")
            val now = System.currentTimeMillis()
            val isActive = tier != SubscriptionTier.FREE
            val expiresAt = if (isActive) now + (365L * 24 * 60 * 60 * 1000) else null

            supabase.postgrest.from("users").update(
                mapOf(
                    "subscription_tier" to tier.name,
                    "is_subscription_active" to isActive,
                    "subscription_expires_at" to expiresAt
                )
            ) {
                filter { eq("id", uid) }
            }

            val updated = fetchUserFromDb(uid) ?: throw Exception("Could not reload user")
            Result.Success(updated)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun getSubscriptionStatus(): Flow<SubscriptionStatus> = flow {
        val uid = supabase.auth.currentUserOrNull()?.id
        if (uid == null) {
            emit(SubscriptionStatus(false, SubscriptionTier.FREE, null, null, 0, 10))
            return@flow
        }
        try {
            val rows = supabase.postgrest.from("users")
                .select(Columns.ALL) {
                    filter { eq("id", uid) }
                    limit(1)
                }
                .decodeList<UserRow>()
            val row = rows.firstOrNull()
            if (row != null) {
                val tier = runCatching { SubscriptionTier.valueOf(row.subscriptionTier) }
                    .getOrDefault(SubscriptionTier.FREE)
                val remainingDays = row.subscriptionExpiresAt?.let {
                    ((it - System.currentTimeMillis()) / (24 * 60 * 60 * 1000)).toInt().coerceAtLeast(0)
                }
                emit(
                    SubscriptionStatus(
                        isActive = row.isSubscriptionActive,
                        tier = tier,
                        expiresAt = row.subscriptionExpiresAt,
                        remainingDays = remainingDays,
                        usageCount = row.monthlyUsage,
                        monthlyLimit = row.monthlyLimit,
                        subscriptionStatus = row.subscriptionStatus
                    )
                )
            } else {
                emit(SubscriptionStatus(false, SubscriptionTier.FREE, null, null, 0, 10))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting subscription status", e)
            emit(SubscriptionStatus(false, SubscriptionTier.FREE, null, null, 0, 10))
        }
    }

    override suspend fun updateLastSyncAt(timestamp: Long) {
        try {
            val uid = supabase.auth.currentUserOrNull()?.id
                ?: throw Exception("No user logged in")
            supabase.postgrest.from("users")
                .update(mapOf("last_sync_at" to timestamp)) {
                    filter { eq("id", uid) }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating last sync timestamp", e)
        }
    }

    override suspend fun getLastSyncAt(): Long? {
        return try {
            val uid = supabase.auth.currentUserOrNull()?.id
                ?: return null
            val rows = supabase.postgrest.from("users")
                .select(Columns.ALL) {
                    filter { eq("id", uid) }
                    limit(1)
                }
                .decodeList<UserRow>()
            rows.firstOrNull()?.lastSyncAt
        } catch (e: Exception) {
            Log.e(TAG, "Error getting last sync timestamp", e)
            null
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private suspend fun fetchUserFromDb(userId: String): User? {
        return try {
            val rows = supabase.postgrest.from("users")
                .select(Columns.ALL) {
                    filter { eq("id", userId) }
                    limit(1)
                }
                .decodeList<UserRow>()
            rows.firstOrNull()?.let(::userRowToUser)
        } catch (e: Exception) {
            Log.w(TAG, "fetchUserFromDb failed: ${e.message}")
            null
        }
    }

    private fun userRowToUser(row: UserRow): User {
        return User(
            id = row.id,
            email = row.email,
            name = row.name,
            phone = row.phone,
            avatarUrl = row.avatarUrl,
            role = row.role,
            createdAt = row.createdAt,
            lastLoginAt = row.lastLoginAt,
            subscriptionTier = runCatching { SubscriptionTier.valueOf(row.subscriptionTier) }
                .getOrDefault(SubscriptionTier.FREE),
            isSubscriptionActive = row.isSubscriptionActive,
            subscriptionExpiresAt = row.subscriptionExpiresAt,
            monthlyUsage = row.monthlyUsage,
            monthlyLimit = row.monthlyLimit,
            cloudSyncEnabled = row.cloudSyncEnabled,
            lastSyncAt = row.lastSyncAt,
            deviceId = row.deviceId,
            subscriptionStatus = row.subscriptionStatus
        )
    }

    private fun supabaseUserToUser(user: io.github.jan.supabase.gotrue.user.UserInfo): User {
        return User(
            id = user.id,
            email = user.email ?: "",
            name = user.userMetadata?.get("display_name")?.toString()?.trim('"'),
            createdAt = System.currentTimeMillis()
        )
    }

    // ── Supabase row DTO ─────────────────────────────────────────────────────

    @Serializable
    private data class UserRow(
        val id: String,
        val email: String,
        val name: String? = null,
        val phone: String? = null,
        @kotlinx.serialization.SerialName("avatar_url") val avatarUrl: String? = null,
        val role: String? = null,
        @kotlinx.serialization.SerialName("created_at") val createdAt: Long = 0L,
        @kotlinx.serialization.SerialName("last_login_at") val lastLoginAt: Long? = null,
        @kotlinx.serialization.SerialName("subscription_tier") val subscriptionTier: String = "FREE",
        @kotlinx.serialization.SerialName("is_subscription_active") val isSubscriptionActive: Boolean = false,
        @kotlinx.serialization.SerialName("subscription_expires_at") val subscriptionExpiresAt: Long? = null,
        @kotlinx.serialization.SerialName("monthly_usage") val monthlyUsage: Int = 0,
        @kotlinx.serialization.SerialName("monthly_limit") val monthlyLimit: Int = 10,
        @kotlinx.serialization.SerialName("cloud_sync_enabled") val cloudSyncEnabled: Boolean = false,
        @kotlinx.serialization.SerialName("last_sync_at") val lastSyncAt: Long? = null,
        @kotlinx.serialization.SerialName("device_id") val deviceId: String? = null,
        @kotlinx.serialization.SerialName("subscription_status") val subscriptionStatus: String? = null
    )
}