package com.umrahcalc.pro.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.umrahcalc.pro.data.model.QuoteSnapshot
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteSnapshotsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: QuoteSnapshot)

    @Update
    suspend fun update(snapshot: QuoteSnapshot)

    @Delete
    suspend fun delete(snapshot: QuoteSnapshot)

    @Query("SELECT * FROM quote_snapshots WHERE quoteId = :quoteId ORDER BY versionNumber DESC")
    fun getSnapshotsByQuoteId(quoteId: String): Flow<List<QuoteSnapshot>>

    @Query("SELECT * FROM quote_snapshots WHERE quoteId = :quoteId AND versionNumber = :versionNumber LIMIT 1")
    suspend fun getSnapshotByVersion(quoteId: String, versionNumber: Int): QuoteSnapshot?

    @Query("DELETE FROM quote_snapshots WHERE quoteId = :quoteId")
    suspend fun deleteSnapshotsForQuote(quoteId: String)

    @Query("SELECT MAX(versionNumber) FROM quote_snapshots WHERE quoteId = :quoteId")
    suspend fun getLatestSnapshotVersionNumber(quoteId: String): Int?
}
