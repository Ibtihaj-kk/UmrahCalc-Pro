package com.umrahcalc.pro.data.repository

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.local.dao.QuotesDao
import com.umrahcalc.pro.data.local.database.AppDatabaseProvider
import kotlinx.coroutines.tasks.await

class LocalToCloudMigration(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {

    suspend fun migrateAllData(): Result<Unit> {
        return try {
            val db = AppDatabaseProvider.getDatabase(context)
            val quotesDao = db.quotesDao()

            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val quotes = quotesDao.getAllQuotes()

            val batch = firestore.batch()
            val userRef = firestore.collection("users").document(firebaseUser.uid)

            quotes.forEach { quote ->
                val docRef = userRef.collection("quotes").document(quote.id)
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
                batch.set(docRef, quoteData)
            }

            batch.commit().await()

            userRef.update("lastSyncAt", System.currentTimeMillis()).await()
            userRef.update("migrationCompleted", true).await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun migrateQuotes(quotes: List<com.umrahcalc.pro.data.model.Quote>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()
            val userRef = firestore.collection("users").document(firebaseUser.uid)

            quotes.forEach { quote ->
                val docRef = userRef.collection("quotes").document(quote.id)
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
                batch.set(docRef, quoteData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun migrateCalendarEvents(events: List<com.umrahcalc.pro.data.model.CalendarEvent>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()
            val userRef = firestore.collection("users").document(firebaseUser.uid)

            events.forEach { event ->
                val docRef = userRef.collection("calendar_events").document(event.id)
                val eventData = mapOf(
                    "title" to event.title,
                    "description" to event.description,
                    "startDate" to event.startDate,
                    "endDate" to event.endDate,
                    "type" to event.type,
                    "location" to event.location,
                    "isMandatory" to event.isMandatory,
                    "createdAt" to event.createdAt
                )
                batch.set(docRef, eventData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun migrateTemplates(templates: List<com.umrahcalc.pro.data.model.Template>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()
            val userRef = firestore.collection("users").document(firebaseUser.uid)

            templates.forEach { template ->
                val docRef = userRef.collection("templates").document(template.id)
                val templateData = mapOf(
                    "name" to template.name,
                    "content" to template.content,
                    "category" to template.category,
                    "isDefault" to template.isDefault,
                    "usageCount" to template.usageCount,
                    "createdAt" to template.createdAt,
                    "updatedAt" to template.updatedAt
                )
                batch.set(docRef, templateData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun migrateTransports(transports: List<com.umrahcalc.pro.data.model.Transport>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()
            val userRef = firestore.collection("users").document(firebaseUser.uid)

            transports.forEach { transport ->
                val docRef = userRef.collection("transports").document(transport.id)
                val transportData = mapOf(
                    "name" to transport.name,
                    "type" to transport.type,
                    "capacity" to transport.capacity,
                    "description" to transport.description,
                    "pricePerPerson" to transport.pricePerPerson,
                    "isDefault" to transport.isDefault,
                    "createdAt" to transport.createdAt,
                    "updatedAt" to transport.updatedAt
                )
                batch.set(docRef, transportData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun migrateHotels(hotels: List<com.umrahcalc.pro.data.model.Hotel>): Result<Unit> {
        return try {
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                ?: throw Exception("User not authenticated")

            val batch = firestore.batch()
            val userRef = firestore.collection("users").document(firebaseUser.uid)

            hotels.forEach { hotel ->
                val docRef = userRef.collection("hotels").document(hotel.id)
                val hotelData = mapOf(
                    "name" to hotel.name,
                    "location" to hotel.location,
                    "category" to hotel.category,
                    "pricePerPerson" to hotel.pricePerPerson,
                    "description" to hotel.description,
                    "isDefault" to hotel.isDefault,
                    "createdAt" to hotel.createdAt,
                    "updatedAt" to hotel.updatedAt
                )
                batch.set(docRef, hotelData)
            }

            batch.commit().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}