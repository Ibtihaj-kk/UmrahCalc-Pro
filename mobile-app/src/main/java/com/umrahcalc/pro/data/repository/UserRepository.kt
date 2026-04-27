package com.umrahcalc.pro.data.repository

import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.SubscriptionStatus
import com.umrahcalc.pro.data.model.SubscriptionTier
import com.umrahcalc.pro.data.model.User
import kotlinx.coroutines.flow.Flow

/**
 * User profile and subscription management.
 * Backed by Supabase Postgrest + GoTrue.
 *
 * WHY: The old interface had `SubscriptionStatus` defined inline at the
 * bottom of this file.  It's now in its own model file so any class
 * can import it without importing the whole repository interface.
 */
interface UserRepository {
    /** Observe current user as a Flow (null = logged out). */
    fun getCurrentUser(): Flow<User?>

    /** Observe user by ID from Supabase `users` table. */
    fun getUserById(userId: String): Flow<User?>

    /** Create account + Supabase user record. */
    suspend fun signup(email: String, password: String, name: String): Result<User>

    /** Sign in with email/password. */
    suspend fun login(email: String, password: String): Result<User>

    /** Sign out the current user. */
    suspend fun signout()

    /** Update display name / email in Supabase Auth + users table. */
    suspend fun updateUserProfile(name: String?, email: String?): Result<User>

    /** Hot flow that emits `true` when a Supabase session exists. */
    fun isAuthenticated(): Flow<Boolean>

    /** Write the device push-token to `users` table. */
    suspend fun updateDeviceId(deviceId: String)

    /** Look up user by email address in `users` table. */
    suspend fun getUserByEmail(email: String): Result<User>

    /** Update subscription tier in `users` table. */
    suspend fun updateSubscriptionTier(tier: SubscriptionTier): Result<User>

    /** Observe live subscription status. */
    fun getSubscriptionStatus(): Flow<SubscriptionStatus>

    /** Persist the last cloud-sync timestamp. */
    suspend fun updateLastSyncAt(timestamp: Long)

    /** Get the last cloud-sync timestamp. */
    suspend fun getLastSyncAt(): Long?
}
