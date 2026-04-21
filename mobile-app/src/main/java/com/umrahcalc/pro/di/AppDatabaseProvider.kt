package com.umrahcalc.pro.di

import android.content.Context
import androidx.room.Room
import com.umrahcalc.pro.data.local.UmrahCalcDatabase
import com.umrahcalc.pro.data.local.dao.AuditLogsDao
import com.umrahcalc.pro.data.local.dao.CalendarEventsDao
import com.umrahcalc.pro.data.local.dao.QuoteSnapshotsDao
import com.umrahcalc.pro.data.local.dao.QuotesDao
import com.umrahcalc.pro.data.local.dao.TemplatesDao
import com.umrahcalc.pro.data.local.dao.UsersDao
import com.umrahcalc.pro.data.repository.QuoteRepository
import com.umrahcalc.pro.data.repository.QuoteRepositoryImpl
import com.umrahcalc.pro.domain.QuoteCalculator
import com.umrahcalc.pro.domain.QuoteCopyHelper
import com.umrahcalc.pro.domain.QuoteFactory
import com.umrahcalc.pro.domain.QuoteValidator

object AppDatabaseProvider {
    @Volatile
    private var databaseInstance: UmrahCalcDatabase? = null

    @Volatile
    private var repositoryInstance: QuoteRepository? = null

    @Volatile
    private var quoteCalculatorInstance: QuoteCalculator? = null

    @Volatile
    private var quoteValidatorInstance: QuoteValidator? = null

    @Volatile
    private var quoteCopyHelperInstance: QuoteCopyHelper? = null

    @Volatile
    private var quoteFactoryInstance: QuoteFactory? = null

    fun getDatabase(context: Context): UmrahCalcDatabase {
        return databaseInstance ?: synchronized(this) {
            databaseInstance ?: Room.databaseBuilder(
                context.applicationContext,
                UmrahCalcDatabase::class.java,
                "umrah_calc_database"
            ).fallbackToDestructiveMigration().build().also { databaseInstance = it }
        }
    }

    fun getQuotesDao(context: Context): QuotesDao = getDatabase(context).quotesDao()

    fun getQuoteSnapshotsDao(context: Context): QuoteSnapshotsDao = getDatabase(context).quoteSnapshotsDao()

    fun getTemplatesDao(context: Context): TemplatesDao = getDatabase(context).templatesDao()

    fun getCalendarEventsDao(context: Context): CalendarEventsDao = getDatabase(context).calendarEventsDao()

    fun getAuditLogsDao(context: Context): AuditLogsDao = getDatabase(context).auditLogsDao()
    fun getUsersDao(context: Context): UsersDao = getDatabase(context).usersDao()

    fun getQuoteRepository(context: Context): QuoteRepository {
        return repositoryInstance ?: synchronized(this) {
            repositoryInstance ?: QuoteRepositoryImpl(
                database = getDatabase(context),
                quotesDao = getQuotesDao(context),
                quoteSnapshotsDao = getQuoteSnapshotsDao(context),
                calendarEventsDao = getCalendarEventsDao(context),
                auditLogsDao = getAuditLogsDao(context),
                templatesDao = getTemplatesDao(context),
                usersDao = getUsersDao(context)
            ).also { repositoryInstance = it }
        }
    }

    fun getQuoteCalculator(): QuoteCalculator {
        return quoteCalculatorInstance ?: synchronized(this) {
            quoteCalculatorInstance ?: QuoteCalculator().also { quoteCalculatorInstance = it }
        }
    }

    fun getQuoteValidator(): QuoteValidator {
        return quoteValidatorInstance ?: synchronized(this) {
            quoteValidatorInstance ?: QuoteValidator().also { quoteValidatorInstance = it }
        }
    }

    fun getQuoteCopyHelper(): QuoteCopyHelper {
        return quoteCopyHelperInstance ?: synchronized(this) {
            quoteCopyHelperInstance ?: QuoteCopyHelper().also { quoteCopyHelperInstance = it }
        }
    }

    fun getQuoteFactory(): QuoteFactory {
        return quoteFactoryInstance ?: synchronized(this) {
            quoteFactoryInstance ?: QuoteFactory(
                quoteCalculator = getQuoteCalculator(),
                quoteCopyHelper = getQuoteCopyHelper()
            ).also { quoteFactoryInstance = it }
        }
    }
}
