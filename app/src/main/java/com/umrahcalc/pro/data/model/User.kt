package com.umrahcalc.pro.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val email: String,
    val name: String? = null,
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
    val userMetadata: Map<String, String> = emptyMap()
)

enum class SubscriptionTier {
    FREE,
    BASIC,
    PREMIUM,
    ENTERPRISE
}