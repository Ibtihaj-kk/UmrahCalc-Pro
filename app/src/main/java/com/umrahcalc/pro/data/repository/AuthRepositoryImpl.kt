package com.umrahcalc.pro.data.repository

import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.local.dao.UsersDao
import com.umrahcalc.pro.data.model.User
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.providers.Email

class AuthRepositoryImpl(
    private val usersDao: UsersDao,
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User?> {
        return try {
            val session = supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val user = session.user
            val localUser = usersDao.getOrCreateUser(
                id = user.id,
                email = email,
                name = user.userMetadata?.get("name") as? String ?: user.email,
                avatarUrl = user.userMetadata?.get("avatar_url") as? String,
                role = user.role
            )
            Result.Success(localUser)
        } catch (e: Exception) {
            Result.Error(Exception("Login failed: ${e.message}"))
        }
    }

    override suspend fun signup(email: String, password: String, name: String?): Result<User?> {
        return try {
            val session = supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.options = io.github.jan.supabase.gotrue.SignUpOptions(
                    data = mapOf("name" to name ?: email.split("@").first()),
                    emailRedirectTo = "umrahcalc://login"
                )
            }
            val user = session.user
            val localUser = usersDao.getOrCreateUser(
                id = user.id,
                email = email,
                name = name ?: email.split("@").first(),
                avatarUrl = null,
                role = user.role
            )
            Result.Success(localUser)
        } catch (e: Exception) {
            Result.Error(Exception("Signup failed: ${e.message}"))
        }
    }

    override suspend fun getCurrentUser(): Result<User?> {
        return try {
            val currentUser = supabaseClient.auth.currentSession?.user
            if (currentUser != null) {
                val user = usersDao.getUserById(currentUser.id)
                if (user == null) {
                    val newUser = usersDao.getOrCreateUser(
                        id = currentUser.id,
                        email = currentUser.email ?: "",
                        name = currentUser.email?.split("@")?.first() ?: currentUser.id,
                        avatarUrl = currentUser.userMetadata?.get("avatar_url") as? String,
                        role = currentUser.role
                    )
                    Result.Success(newUser)
                } else {
                    Result.Success(user)
                }
            } else {
                Result.Success(null)
            }
        } catch (e: Exception) {
            Result.Error(Exception("Failed to get current user: ${e.message}"))
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            supabaseClient.auth.signOut()
            usersDao.clearAllUsers()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Logout failed: ${e.message}"))
        }
    }

    override fun isUserAuthenticated(): Boolean {
        return try {
            supabaseClient.auth.currentSession != null
        } catch (e: Exception) {
            false
        }
    }
}