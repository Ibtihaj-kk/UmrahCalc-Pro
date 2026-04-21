package com.umrahcalc.pro.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface QuotesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quote: Quote)

    @Update
    suspend fun update(quote: Quote)

    @Delete
    suspend fun delete(quote: Quote)

    @Query("SELECT * FROM quotes ORDER BY createdAt DESC")
    fun getAllQuotes(): Flow<List<Quote>>

    @Query("SELECT * FROM quotes WHERE status = :status ORDER BY createdAt DESC")
    fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>>

    @Query("SELECT * FROM quotes WHERE id = :quoteId LIMIT 1")
    fun getQuoteById(quoteId: String): Flow<Quote?>

    @Query("SELECT * FROM quotes WHERE id = :quoteId LIMIT 1")
    suspend fun getQuoteByIdOnce(quoteId: String): Quote?

    @Query("SELECT * FROM quotes WHERE id = :quoteId AND versionNumber = :versionNumber LIMIT 1")
    suspend fun getQuoteByIdAndVersion(quoteId: String, versionNumber: Int): Quote?

    @Query(
        "SELECT * FROM quotes " +
            "WHERE expiryDate IS NOT NULL AND expiryDate < :now AND status = 'SENT' " +
            "ORDER BY expiryDate ASC"
    )
    suspend fun getExpiredQuotes(now: Long): List<Quote>

    @Query(
        "UPDATE quotes SET status = :status, updatedAt = :updatedAt, acceptedAt = :acceptedAt " +
            "WHERE id = :quoteId"
    )
    suspend fun updateStatus(
        quoteId: String,
        status: QuoteStatus,
        updatedAt: Long,
        acceptedAt: Long?
    )

    @Query("SELECT * FROM quotes ORDER BY createdAt DESC")
    suspend fun getAllQuotesOnce(): List<Quote>

    @Transaction
    @Query("DELETE FROM quotes WHERE id = :quoteId")
    suspend fun deleteQuoteAndSnapshots(quoteId: String)

    @Query(
        "SELECT * FROM quotes " +
            "WHERE (status = 'ACCEPTED' OR status = 'BOOKED') " +
            "AND acceptedAt IS NOT NULL " +
            "AND acceptedAt BETWEEN :periodStart AND :periodEnd " +
            "ORDER BY acceptedAt DESC"
    )
    suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote>
}
