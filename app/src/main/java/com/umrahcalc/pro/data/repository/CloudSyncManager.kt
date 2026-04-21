package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import androidx.work.WorkManager
import com.google.firebase.firestore.FirebaseFirestore
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.QuoteSnapshot
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.model.Quote
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.tasks.await

private const val TAG = "CloudSyncManager"

class CloudSyncManager(
    private val context: Context,
    private val firestore: FirebaseFirestore,
    private val userRepository: UserRepository
) {

    suspend fun syncQuotesToCloud(quotes: List<Quote>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()

            quotes.forEach { quote ->
                val quoteData = quote.toMap()
                val docRef = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .collection("quotes")
                    .document(quote.id)

                batch.set(docRef, quoteData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    fun syncQuotesFromCloud(): Flow<List<Quote>> {
        return callbackFlow {
            try {
                val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                if (firebaseUser == null) {
                    channel.close(Exception("User not authenticated"))
                    return@callbackFlow
                }

                val subscription = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .collection("quotes")
                    .addSnapshotListener { snapshots, e ->
                        if (e != null) {
                            Log.e(TAG, "Listen failed", e)
                            channel.close(e)
                            return@addSnapshotListener
                        }

                        if (snapshots != null) {
                            val quotes = snapshots.map { doc ->
                                val data = doc.data
                                Quote(
                                    id = doc.id,
                                    reference = data["reference"] as? String ?: "",
                                    clientName = data["clientName"] as? String ?: "",
                                    quoteDate = (data["quoteDate"] as? Long) ?: System.currentTimeMillis(),
                                    expiryDate = (data["expiryDate"] as? Long) ?: System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000),
                                    items = emptyList(),
                                    totalAmount = 0.0,
                                    status = QuoteStatus.DRAFT,
                                    createdAt = (data["createdAt"] as? Long) ?: System.currentTimeMillis(),
                                    updatedAt = (data["updatedAt"] as? Long) ?: System.currentTimeMillis()
                                )
                            }
                            trySend(quotes)
                        }
                    }

                awaitClose { subscription.remove() }
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing quotes", e)
                channel.close(e)
            }
        }.flowOn(kotlinx.coroutines.Dispatchers.IO)
            .shareIn(
                scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main),
                started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
                replay = 1
            )
    }

    suspend fun syncQuoteSnapshots(quotes: List<QuoteSnapshot>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()

            quotes.forEach { snapshot ->
                val snapshotData = snapshot.toMap()
                val docRef = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .collection("quote_snapshots")
                    .document(snapshot.id)

                batch.set(docRef, snapshotData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun syncCalendarEvents(events: List<com.umrahcalc.pro.data.model.CalendarEvent>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()

            events.forEach { event ->
                val eventData = event.toMap()
                val docRef = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .collection("calendar_events")
                    .document(event.id)

                batch.set(docRef, eventData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun syncHotels(hotels: List<com.umrahcalc.pro.data.model.Hotel>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()

            hotels.forEach { hotel ->
                val hotelData = hotel.toMap()
                val docRef = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .collection("hotels")
                    .document(hotel.id)

                batch.set(docRef, hotelData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun syncTemplates(templates: List<com.umrahcalc.pro.data.model.Template>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()

            templates.forEach { template ->
                val templateData = template.toMap()
                val docRef = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .collection("templates")
                    .document(template.id)

                batch.set(docRef, templateData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun syncTransports(transports: List<com.umrahcalc.pro.data.model.Transport>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()

            transports.forEach { transport ->
                val transportData = transport.toMap()
                val docRef = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .collection("transports")
                    .document(transport.id)

                batch.set(docRef, transportData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun updateLastSyncAt(timestamp: Long): Result<Unit> {
        return try {
            userRepository.updateLastSyncAt(timestamp)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getCloudLastSyncAt(): Result<Long> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val doc = firestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()

            val lastSyncAt = doc.getLong("lastSyncAt") ?: 0L
            Result.Success(lastSyncAt)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun checkCloudConnection(): Boolean {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            firebaseUser != null
        } catch (e: Exception) {
            false
        }
    }

    fun getAuthStateFlow(): Flow<Boolean> {
        return callbackFlow {
            val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
            val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener {
                trySend(it.currentUser != null)
            }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) }
        }.flowOn(kotlinx.coroutines.Dispatchers.IO)
            .shareIn(
                scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main),
                started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
                replay = 1
            )
    }

    fun startAutoSync() {
        WorkManager.getInstance(context).enqueueUniqueWork(
            "cloud_sync",
            androidx.work.ExistingWorkPolicy.KEEP,
            androidx.work.OneTimeWorkRequestBuilder<CloudSyncWorker>()
                .setInitialDelay(15, TimeUnit.MINUTES)
                .build()
        )
    }

    fun stopAutoSync() {
        WorkManager.getInstance(context).cancelUniqueWork("cloud_sync")
    }
}