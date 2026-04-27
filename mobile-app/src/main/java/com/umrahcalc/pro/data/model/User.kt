package com.umrahcalc.pro.data.model

import kotlinx.serialization.Serializable

/**
 * The canonical User model used throughout the app.
 *
 * WHY: AuthRepositoryImpl was building User with phone/avatarUrl/role
 * fields, but those had been removed in a previous refactor, causing
 * compile errors.  We add them back as optional fields since UsersTable
 * also stores them, and removing them would lose data.
 */
@Serializable
data class User(
    val id: String,
    val agencyId: String? = null,
    val email: String,
    val name: String? = null,
    val phone: String? = null,
    val avatarUrl: String? = null,
    val role: String? = null,
    val createdAt: Long,
    val lastLoginAt: Long? = null,
    val subscriptionTier: SubscriptionTier = SubscriptionTier.FREE,
    val isSubscriptionActive: Boolean = false,
    val subscriptionExpiresAt: Long? = null,
    val monthlyUsage: Int = 0,
    val monthlyLimit: Int = 10,
    val cloudSyncEnabled: Boolean = false,
    val lastSyncAt: Long? = null,
    val deviceId: String? = null,
    val subscriptionStatus: String? = null,
    val userMetadata: Map<String, String> = emptyMap()
)

enum class SubscriptionTier(
    val description: String,
    val price: Double,
    val features: List<String>
) {
    FREE("Basic tools for individuals", 0.0, listOf("Up to 10 quotes/month", "Basic templates")),
    BASIC("For growing agents", 9.99, listOf("Unlimited quotes", "Custom templates", "Basic cloud sync")),
    PREMIUM("Advanced tools for pros", 24.99, listOf("Everything in Basic", "Advanced analytics", "Priority support")),
    ENTERPRISE("Custom solutions", 99.99, listOf("Everything in Premium", "White-label reports", "API access"))
}