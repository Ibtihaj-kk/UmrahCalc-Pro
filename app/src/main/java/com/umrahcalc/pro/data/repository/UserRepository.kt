package com.umrahcalc.pro.data.repository

import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.SubscriptionTier
import com.umrahcalc.pro.data.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    /**
     * Get current user as Flow
     */
    fun getCurrentUser(): Flow<User?>

    /**
     * Get user by ID
     */
    fun getUserById(userId: String): Flow<User?>

    /**
     * Sign up a new user with email and password
     */
    suspend fun signup(email: String, password: String, name: String): Result<User>

    /**
     * Sign in user with email and password
     */
    suspend fun login(email: String, password: String): Result<User>

    /**
     * Sign out current user
     */
    suspend fun signout()

    /**
     * Update current user profile
     */
    suspend fun updateUserProfile(name: String?, email: String?): Result<User>

    /**
     * Check if user is authenticated
     */
    fun isAuthenticated(): Flow<Boolean>

    /**
     * Update device ID for push notifications
     */
    suspend fun updateDeviceId(deviceId: String)

    /**
     * Get user by email (admin feature)
     */
    suspend fun getUserByEmail(email: String): Result<User>

    /**
     * Update subscription tier
     */
    suspend fun updateSubscriptionTier(tier: SubscriptionTier): Result<User>

    /**
     * Check subscription status
     */
    fun getSubscriptionStatus(): Flow<SubscriptionStatus>

    /**
     * Update last sync timestamp
     */
    suspend fun updateLastSyncAt(timestamp: Long)
}

data class SubscriptionStatus(
    val isActive: Boolean,
    val tier: SubscriptionTier,
    val expiresAt: Long?,
    val remainingDays: Int?,
    val usageCount: Int,
    val monthlyLimit: Int
)