package com.umrahcalc.pro.data.model

data class SubscriptionStatus(
    val isActive: Boolean,
    val tier: SubscriptionTier,
    val expiresAt: Long?,
    val remainingDays: Int?,
    val usageCount: Int,
    val monthlyLimit: Int
)