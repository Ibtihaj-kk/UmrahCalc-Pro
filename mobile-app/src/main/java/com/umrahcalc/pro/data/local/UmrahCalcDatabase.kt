package com.umrahcalc.pro.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.umrahcalc.pro.data.local.dao.AuditLogsDao
import com.umrahcalc.pro.data.local.dao.CalendarEventsDao
import com.umrahcalc.pro.data.local.dao.QuoteSnapshotsDao
import com.umrahcalc.pro.data.local.dao.QuotesDao
import com.umrahcalc.pro.data.local.dao.TemplatesDao
import com.umrahcalc.pro.data.local.dao.UsersDao
import com.umrahcalc.pro.data.model.AuditLog
import com.umrahcalc.pro.data.model.CalendarEvent
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteSnapshot
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.model.UsersTable

@Database(
    entities = [
        Quote::class,
        QuoteSnapshot::class,
        Template::class,
        CalendarEvent::class,
        AuditLog::class,
        UsersTable::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(AppTypeConverters::class)
abstract class UmrahCalcDatabase : RoomDatabase() {
    abstract fun quotesDao(): QuotesDao
    abstract fun quoteSnapshotsDao(): QuoteSnapshotsDao
    abstract fun templatesDao(): TemplatesDao
    abstract fun calendarEventsDao(): CalendarEventsDao
    abstract fun auditLogsDao(): AuditLogsDao
    abstract fun usersDao(): UsersDao
}
