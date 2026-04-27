package com.umrahcalc.pro.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UsersTable(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "agency_id")
    val agencyId: String? = null,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "name")
    val name: String?,

    @ColumnInfo(name = "phone")
    val phone: String? = null,

    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String? = null,

    @ColumnInfo(name = "role")
    val role: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "last_login_at")
    val lastLoginAt: Long? = null,

    @ColumnInfo(name = "subscription_tier")
    val subscriptionTier: String = "FREE",

    @ColumnInfo(name = "is_subscription_active")
    val isSubscriptionActive: Boolean = false,

    @ColumnInfo(name = "subscription_expires_at")
    val subscriptionExpiresAt: Long? = null,

    @ColumnInfo(name = "monthly_usage")
    val monthlyUsage: Int = 0,

    @ColumnInfo(name = "monthly_limit")
    val monthlyLimit: Int = 10,

    @ColumnInfo(name = "cloud_sync_enabled")
    val cloudSyncEnabled: Boolean = false,

    @ColumnInfo(name = "last_sync_at")
    val lastSyncAt: Long? = null,

    @ColumnInfo(name = "device_id")
    val deviceId: String? = null
)