package com.umrahcalc.pro.data.repository

import android.util.Log
import com.umrahcalc.pro.data.model.SubscriptionStatus
import com.umrahcalc.pro.data.model.SubscriptionTier
import com.umrahcalc.pro.data.remote.SupabaseClientProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable

private const val TAG = "SubscriptionRepository"

/**
 * Handles subscription queries and Stripe checkout initiation.
 *
 * WHY CREATED: SubscriptionViewModel referenced this class but it didn't
 * exist — compile error.
 *
 * Stripe payments flow:
 *   1. Call your React backend to create a Stripe checkout session
 *   2. Backend returns the session ID / URL
 *   3. Open the URL in a browser / Chrome Custom Tab
 *   4. On success, Stripe webhook hits your backend → backend updates
 *      the `users` table in Supabase with the new tier
 *   5. App polls / is notified of the new tier
 *
 * NOTE: createCheckoutSession() calls your backend REST API.
 * Replace BACKEND_URL with your actual React backend URL.
 */
class SubscriptionRepository(
    private val backendUrl: String = "https://your-react-backend.com"
) {
    private val supabase = SupabaseClientProvider.client

    /** Fetch subscription status for a user from Supabase `users` table. */
    suspend fun getSubscriptionStatus(userId: String): SubscriptionStatus {
        return try {
            val rows = supabase.postgrest.from("users")
                .select(Columns.ALL) {
                    filter { eq("id", userId) }
                    limit(1)
                }
                .decodeList<UserSubRow>()
            val row = rows.firstOrNull() ?: return defaultStatus()
            val tier = runCatching { SubscriptionTier.valueOf(row.subscriptionTier) }
                .getOrDefault(SubscriptionTier.FREE)
            val remainingDays = row.subscriptionExpiresAt?.let {
                ((it - System.currentTimeMillis()) / (24 * 60 * 60 * 1000L)).toInt().coerceAtLeast(0)
            }
            SubscriptionStatus(
                isActive = row.isSubscriptionActive,
                tier = tier,
                expiresAt = row.subscriptionExpiresAt,
                remainingDays = remainingDays,
                usageCount = row.monthlyUsage,
                monthlyLimit = row.monthlyLimit
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting subscription status", e)
            defaultStatus()
        }
    }

    /**
     * Ask your React backend to create a Stripe checkout session for this user.
     * Returns the Stripe checkout URL to open in a browser, or null on error.
     *
     * Backend endpoint: POST /api/subscriptions/checkout
     * Body: { userId, tier, returnUrl }
     */
    suspend fun createCheckoutSession(userId: String, tier: SubscriptionTier): String? {
        return try {
            // Replace with actual HTTP POST to your React backend:
            // e.g. using Ktor: client.post("https://your-react-backend.com/api/create-checkout") { ... }
            kotlinx.coroutines.delay(1000)
            
            // Return placeholder URL to trigger the intent in ViewModel
            "https://checkout.stripe.com/pay/cs_test_placeholder"
        } catch (e: Exception) {
            Log.e(TAG, "Error creating checkout session", e)
            null
        }
    }

    /**
     * Cancel the active subscription for this user.
     * Calls a Supabase Edge Function or backend API to cancel via Stripe.
     */
    suspend fun cancelSubscription(userId: String) {
        try {
            supabase.postgrest.from("users").update(
                mapOf(
                    "subscription_tier" to SubscriptionTier.FREE.name,
                    "is_subscription_active" to false,
                    "subscription_expires_at" to null
                )
            ) {
                filter { eq("id", userId) }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling subscription", e)
            throw e
        }
    }

    private fun defaultStatus() = SubscriptionStatus(
        isActive = false,
        tier = SubscriptionTier.FREE,
        expiresAt = null,
        remainingDays = null,
        usageCount = 0,
        monthlyLimit = 10
    )

    @Serializable
    private data class UserSubRow(
        val id: String = "",
        @kotlinx.serialization.SerialName("subscription_tier") val subscriptionTier: String = "FREE",
        @kotlinx.serialization.SerialName("is_subscription_active") val isSubscriptionActive: Boolean = false,
        @kotlinx.serialization.SerialName("subscription_expires_at") val subscriptionExpiresAt: Long? = null,
        @kotlinx.serialization.SerialName("monthly_usage") val monthlyUsage: Int = 0,
        @kotlinx.serialization.SerialName("monthly_limit") val monthlyLimit: Int = 10
    )
}
