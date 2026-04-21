package com.umrahcalc.pro.data.model

import com.umrahcalc.pro.data.model.SubscriptionTier

data class SubscriptionUiState(
    val isLoading: Boolean = false,
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val status: SubscriptionStatus? = null,
    val error: String? = null,
    val isProcessingPayment: Boolean = false,
    val availableTiers: List<SubscriptionTier> = listOf(
        SubscriptionTier.BASIC,
        SubscriptionTier.PREMIUM,
        SubscriptionTier.ENTERPRISE
    )
)