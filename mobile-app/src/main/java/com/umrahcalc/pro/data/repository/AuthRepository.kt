package com.umrahcalc.pro.data.repository

import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.User

/**
 * Auth operations: login, signup, logout, current session.
 * Backed by Supabase GoTrue.
 */
interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User?>
    suspend fun signup(email: String, password: String, name: String? = null): Result<User?>
    suspend fun getCurrentUser(): Result<User?>
    suspend fun logout(): Result<Unit>
    fun isUserAuthenticated(): Boolean
}
