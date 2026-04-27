package com.umrahcalc.pro.data.model

/**
 * Represents the current subscription state of a user.
 * Moved here from UserRepository.kt so it can be imported
 * independently without pulling in the repository interface.
 */
data class SubscriptionStatus(
    val isActive: Boolean,
    val tier: SubscriptionTier,
    val expiresAt: Long?,
    val remainingDays: Int?,
    val usageCount: Int,
    val monthlyLimit: Int,
    val subscriptionStatus: String? = null
)