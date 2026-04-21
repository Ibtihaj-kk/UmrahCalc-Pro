package com.umrahcalc.pro.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.umrahcalc.pro.data.model.AuditLog
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditLogsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLog)

    @Update
    suspend fun update(log: AuditLog)

    @Delete
    suspend fun delete(log: AuditLog)

    @Query("SELECT * FROM audit_logs WHERE quoteId = :quoteId ORDER BY timestamp DESC")
    fun getLogsByQuoteId(quoteId: String): Flow<List<AuditLog>>
}
