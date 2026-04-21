package com.umrahcalc.pro.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.umrahcalc.pro.data.model.CalendarEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarEventsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(event: CalendarEvent)

    @Update
    suspend fun update(event: CalendarEvent)

    @Delete
    suspend fun delete(event: CalendarEvent)

    @Query(
        "SELECT * FROM calendar_events " +
            "WHERE departureDate BETWEEN :start AND :end " +
            "ORDER BY departureDate ASC"
    )
    fun getEventsByDateRange(start: Long, end: Long): Flow<List<CalendarEvent>>

    @Query(
        "SELECT * FROM calendar_events " +
            "WHERE CAST(strftime('%Y', departureDate / 1000, 'unixepoch') AS INTEGER) = :year " +
            "AND CAST(strftime('%m', departureDate / 1000, 'unixepoch') AS INTEGER) = :month " +
            "ORDER BY departureDate ASC"
    )
    fun getEventsByMonth(year: Int, month: Int): Flow<List<CalendarEvent>>

    @Query("DELETE FROM calendar_events WHERE quoteId = :quoteId")
    suspend fun deleteByQuoteId(quoteId: String)
}
