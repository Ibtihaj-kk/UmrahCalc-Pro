package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthEmailException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.SubscriptionTier
import com.umrahcalc.pro.data.model.SubscriptionStatus
import com.umrahcalc.pro.data.model.User
import java.io.IOException
import kotlinx.coroutines.FlowCollector
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

private const val TAG = "UserRepositoryImpl"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")

class UserRepositoryImpl(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val context: Context
) : UserRepository {

    override fun getCurrentUser(): Flow<User?> {
        return flow {
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser != null) {
                val user = firebaseUserToUser(firebaseUser)
                emit(user)
            } else {
                emit(null)
            }
        }
    }

    override fun getUserById(userId: String): Flow<User?> {
        return flow {
            try {
                val doc = firestore.collection("users").document(userId).get().await()
                if (doc.exists()) {
                    val user = doc.toObject(User::class.java)
                    emit(user)
                } else {
                    emit(null)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error getting user by ID: $userId", e)
                emit(null)
            }
        }
    }

    override suspend fun signup(email: String, password: String, name: String): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: throw Exception("Failed to create user")

            // Update profile with name
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            firebaseUser.updateProfile(profileUpdates).await()

            // Create user document in Firestore
            val userDoc = hashMapOf(
                "id" to firebaseUser.uid,
                "email" to firebaseUser.email,
                "name" to name,
                "createdAt" to System.currentTimeMillis(),
                "lastLoginAt" to System.currentTimeMillis(),
                "subscriptionTier" to SubscriptionTier.FREE.name,
                "isSubscriptionActive" to false,
                "monthlyUsage" to 0,
                "monthlyLimit" to 10,
                "cloudSyncEnabled" to false
            )
            firestore.collection("users").document(firebaseUser.uid).set(userDoc).await()

            Result.Success(firebaseUserToUser(firebaseUser))
        } catch (e: Exception) {
            handleSignupError(e)
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: throw Exception("Failed to sign in")

            // Update last login
            val userRef = firestore.collection("users").document(firebaseUser.uid)
            userRef.update("lastLoginAt", System.currentTimeMillis()).await()

            // Update user document if needed
            val doc = userRef.get().await()
            if (doc.exists()) {
                val currentEmail = doc.getString("email")
                val currentName = doc.getString("name")
                if (currentEmail != email || currentName != firebaseUser.displayName) {
                    userRef.update(
                        hashMapOf(
                            "email" to email,
                            "name" to firebaseUser.displayName
                        )
                    ).await()
                }
            }

            Result.Success(firebaseUserToUser(firebaseUser))
        } catch (e: Exception) {
            handleLoginError(e)
        }
    }

    override suspend fun signout() {
        try {
            firebaseAuth.signOut()
            context.dataStore.edit { preferences ->
                preferences[Preferences.Key.String("user_id")] = null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error signing out", e)
        }
    }

    override suspend fun updateUserProfile(name: String?, email: String?): Result<User> {
        return try {
            val firebaseUser = firebaseAuth.currentUser
                ?: throw Exception("No user logged in")

            val updates = hashMapOf<String, Any>()
            name?.let { updates["displayName"] = it }
            email?.let { updates["email"] = it }

            if (updates.isNotEmpty()) {
                val builder = UserProfileChangeRequest.Builder()
                updates.forEach { (key, value) ->
                    when (key) {
                        "displayName" -> builder.setDisplayName(value as String)
                        "email" -> builder.setEmail(value as String)
                    }
                }
                firebaseUser.updateProfile(builder.build()).await()
            }

            // Update Firestore
            val userDoc = firestore.collection("users").document(firebaseUser.uid)
            userDoc.update(updates).await()

            Result.Success(firebaseUserToUser(firebaseUser))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun isAuthenticated(): Flow<Boolean> {
        return flow {
            emit(firebaseAuth.currentUser != null)
        }
    }

    override suspend fun updateDeviceId(deviceId: String) {
        try {
            val firebaseUser = firebaseAuth.currentUser
                ?: throw Exception("No user logged in")

            firestore.collection("users").document(firebaseUser.uid)
                .update("deviceId", deviceId)
                .await()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating device ID", e)
        }
    }

    override suspend fun getUserByEmail(email: String): Result<User> {
        return try {
            val querySnapshot = firestore.collection("users")
                .whereEqualTo("email", email)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Result.Error(Exception("User not found"))
            } else {
                val document = querySnapshot.documents.firstOrNull()
                val user = document?.toObject(User::class.java)
                Result.Success(user!!)
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun updateSubscriptionTier(tier: SubscriptionTier): Result<User> {
        return try {
            val firebaseUser = firebaseAuth.currentUser
                ?: throw Exception("No user logged in")

            val now = System.currentTimeMillis()
            val isSubscriptionActive = tier != SubscriptionTier.FREE

            firestore.collection("users").document(firebaseUser.uid)
                .update(
                    hashMapOf(
                        "subscriptionTier" to tier.name,
                        "isSubscriptionActive" to isSubscriptionActive,
                        "subscriptionExpiresAt" to if (isSubscriptionActive) {
                            now + (365L * 24 * 60 * 60 * 1000) // 1 year
                        } else {
                            null
                        }
                    )
                ).await()

            Result.Success(firebaseUserToUser(firebaseUser))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun getSubscriptionStatus(): Flow<SubscriptionStatus> {
        return flow {
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser == null) {
                emit(SubscriptionStatus(false, SubscriptionTier.FREE, null, null, 0, 10))
                return@flow
            }

            try {
                val doc = firestore.collection("users").document(firebaseUser.uid).get().await()
                if (doc.exists()) {
                    val tier = SubscriptionTier.valueOf(doc.getString("subscriptionTier") ?: "FREE")
                    val isActive = doc.getBoolean("isSubscriptionActive") ?: false
                    val expiresAt = doc.getLong("subscriptionExpiresAt")
                    val usageCount = doc.getLong("monthlyUsage")?.toInt() ?: 0
                    val monthlyLimit = doc.getLong("monthlyLimit")?.toInt() ?: 10

                    val remainingDays = expiresAt?.let {
                        val days = (it - System.currentTimeMillis()) / (24 * 60 * 60 * 1000)
                        days.toInt().coerceAtLeast(0)
                    }

                    emit(SubscriptionStatus(isActive, tier, expiresAt, remainingDays, usageCount, monthlyLimit))
                } else {
                    emit(SubscriptionStatus(false, SubscriptionTier.FREE, null, null, 0, 10))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error getting subscription status", e)
                emit(SubscriptionStatus(false, SubscriptionTier.FREE, null, null, 0, 10))
            }
        }
    }

    override suspend fun updateLastSyncAt(timestamp: Long) {
        try {
            val firebaseUser = firebaseAuth.currentUser
                ?: throw Exception("No user logged in")

            firestore.collection("users").document(firebaseUser.uid)
                .update("lastSyncAt", timestamp)
                .await()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating last sync timestamp", e)
        }
    }

    private fun firebaseUserToUser(firebaseUser: com.google.firebase.auth.FirebaseUser): User {
        return User(
            id = firebaseUser.uid,
            email = firebaseUser.email ?: "",
            name = firebaseUser.displayName,
            createdAt = firebaseUser.metadata?.creationTimestamp?.let { it / 1000 } ?: System.currentTimeMillis(),
            lastLoginAt = firebaseUser.metadata?.lastLoginTimestamp?.let { it / 1000 },
            subscriptionTier = SubscriptionTier.FREE,
            isSubscriptionActive = false,
            subscriptionExpiresAt = null,
            monthlyUsage = 0,
            monthlyLimit = 10,
            cloudSyncEnabled = false,
            lastSyncAt = null,
            deviceId = null,
            userMetadata = emptyMap()
        )
    }

    private fun handleSignupError(e: Exception): Result<User> {
        return when (e) {
            is IOException -> Result.Error(Exception("Network error. Please check your connection."))
            is FirebaseAuthWeakPasswordException -> Result.Error(Exception("Password is too weak. Use at least 6 characters."))
            is FirebaseAuthEmailException -> Result.Error(Exception("Email already exists. Try logging in."))
            is FirebaseAuthInvalidCredentialsException -> Result.Error(Exception("Invalid email format."))
            else -> Result.Error(Exception("Failed to sign up. Please try again."))
        }
    }

    private fun handleLoginError(e: Exception): Result<User> {
        return when (e) {
            is IOException -> Result.Error(Exception("Network error. Please check your connection."))
            is FirebaseAuthInvalidUserException -> Result.Error(Exception("User not found."))
            is FirebaseAuthInvalidCredentialsException -> Result.Error(Exception("Invalid password."))
            else -> Result.Error(Exception("Failed to sign in. Please try again."))
        }
    }
}