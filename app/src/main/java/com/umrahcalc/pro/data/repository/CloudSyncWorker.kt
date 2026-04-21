package com.umrahcalc.pro.data.repository

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.FirebaseFirestore
import com.umrahcalc.pro.data.local.dao.QuotesDao
import com.umrahcalc.pro.data.local.database.AppDatabaseProvider

private const val TAG = "CloudSyncWorker"

class CloudSyncWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            val applicationContext = applicationContext
            val db = AppDatabaseProvider.getDatabase(applicationContext)
            val quotesDao = db.quotesDao()
            val firestore = FirebaseFirestore.getInstance()

            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            if (firebaseUser == null) {
                Log.w(TAG, "No user logged in, skipping sync")
                return Result.success()
            }

            val remoteUserRef = firestore.collection("users").document(firebaseUser.uid)
            val remoteUserDoc = remoteUserRef.get().await()

            val localLastSync = remoteUserDoc.getLong("lastSyncAt") ?: 0L

            val localQuotes = quotesDao.getAllQuotes()
            val quotesToSync = localQuotes.filter { it.updatedAt > localLastSync }

            if (quotesToSync.isNotEmpty()) {
                Log.d(TAG, "Syncing ${quotesToSync.size} quotes to cloud")

                val batch = firestore.batch()
                quotesToSync.forEach { quote ->
                    val quoteData = mapOf(
                        "reference" to quote.reference,
                        "clientName" to quote.clientName,
                        "quoteDate" to quote.quoteDate,
                        "expiryDate" to quote.expiryDate,
                        "items" to quote.items.map { it.toMap() },
                        "totalAmount" to quote.totalAmount,
                        "status" to quote.status.name,
                        "createdAt" to quote.createdAt,
                        "updatedAt" to quote.updatedAt
                    )
                    val docRef = remoteUserRef.collection("quotes").document(quote.id)
                    batch.set(docRef, quoteData)
                }
                batch.commit().await()
            }

            remoteUserRef.update("lastSyncAt", System.currentTimeMillis()).await()

            Log.d(TAG, "Sync completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed", e)
            Result.failure()
        }
    }
}