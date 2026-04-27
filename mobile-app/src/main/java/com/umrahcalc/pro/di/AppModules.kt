package com.umrahcalc.pro.di

import android.content.Context
import com.umrahcalc.pro.data.local.UmrahCalcDatabase
import com.umrahcalc.pro.data.local.dao.AuditLogsDao
import com.umrahcalc.pro.data.local.dao.CalendarEventsDao
import com.umrahcalc.pro.data.local.dao.QuoteSnapshotsDao
import com.umrahcalc.pro.data.local.dao.QuotesDao
import com.umrahcalc.pro.data.local.dao.TemplatesDao
import com.umrahcalc.pro.data.repository.AuthRepository
import com.umrahcalc.pro.data.repository.AuthRepositoryImpl
import com.umrahcalc.pro.data.repository.CloudSyncManager
import com.umrahcalc.pro.data.repository.CloudSyncManagerImpl
import com.umrahcalc.pro.data.repository.QuoteRepository
import com.umrahcalc.pro.data.repository.QuoteRepositoryImpl
import com.umrahcalc.pro.data.repository.UserRepository
import com.umrahcalc.pro.data.repository.UserRepositoryImpl
import com.umrahcalc.pro.domain.QuoteCalculator
import com.umrahcalc.pro.domain.QuoteFactory
import com.umrahcalc.pro.domain.QuoteValidator
import com.umrahcalc.pro.domain.TemplateValidator
import com.umrahcalc.pro.presentation.viewmodel.CalendarViewModel
import com.umrahcalc.pro.presentation.viewmodel.DashboardViewModel
import com.umrahcalc.pro.presentation.viewmodel.ProfitViewModel
import com.umrahcalc.pro.presentation.viewmodel.QuoteViewModel
import com.umrahcalc.pro.presentation.viewmodel.QuotesListViewModel
import com.umrahcalc.pro.presentation.viewmodel.ShareViewModel
import com.umrahcalc.pro.presentation.viewmodel.TemplateViewModel
import com.umrahcalc.pro.presentation.viewmodel.UserViewModel

/**
 * Manual DI module — provides all app-level dependencies.
 *
 * WHY REWRITTEN:
 * 1. Imported Gson which is NOT a declared dependency → compile error
 * 2. Imported `Templates` — class is named `Template` → compile error
 * 3. Imported `UmrahCalcDatabaseProvider` — wrong name; provider is
 *    `AppDatabaseProvider` → compile error
 * 4. `withTransaction` was imported but never used → warning/error
 * 5. `EncryptedSharedPreferences` import → unused, removed
 * 6. provideTemplateViewModelFactory passed `templateValidator` param that
 *    TemplateViewModel constructor does not accept → compile error
 * 7. All Firebase references replaced with Supabase
 */
object AppModules {

    // ── Database helpers ─────────────────────────────────────────────────────

    fun provideDatabase(context: Context): UmrahCalcDatabase =
        AppDatabaseProvider.getDatabase(context)

    fun provideQuotesDao(context: Context): QuotesDao =
        AppDatabaseProvider.getQuotesDao(context)

    fun provideQuoteSnapshotsDao(context: Context): QuoteSnapshotsDao =
        AppDatabaseProvider.getQuoteSnapshotsDao(context)

    fun provideCalendarEventsDao(context: Context): CalendarEventsDao =
        AppDatabaseProvider.getCalendarEventsDao(context)

    fun provideAuditLogsDao(context: Context): AuditLogsDao =
        AppDatabaseProvider.getAuditLogsDao(context)

    fun provideTemplatesDao(context: Context): TemplatesDao =
        AppDatabaseProvider.getTemplatesDao(context)

    // ── Repositories ─────────────────────────────────────────────────────────

    fun provideQuotesRepository(context: Context): QuoteRepository =
        AppDatabaseProvider.getQuoteRepository(context)

    fun provideAuthRepository(context: Context): AuthRepository =
        AuthRepositoryImpl(context)

    fun provideUserRepository(context: Context): UserRepository =
        UserRepositoryImpl(context)

    fun provideCloudSyncManager(context: Context): CloudSyncManager =
        CloudSyncManagerImpl(
            context = context,
            userRepository = provideUserRepository(context),
            quotesDao = provideQuotesDao(context)
        )

    // ── Domain ────────────────────────────────────────────────────────────────

    fun provideQuoteCalculator(): QuoteCalculator = QuoteCalculator()
    fun provideQuoteValidator(): QuoteValidator = QuoteValidator()
    fun provideQuoteFactory(): QuoteFactory = QuoteFactory()
    fun provideTemplateValidator(): TemplateValidator = TemplateValidator()

    // ── ViewModel factories ───────────────────────────────────────────────────

    fun provideCalendarViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory =
        factory { CalendarViewModel(quoteRepository = provideQuotesRepository(context)) }

    fun provideDashboardViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory =
        factory { DashboardViewModel(quoteRepository = provideQuotesRepository(context)) }

    fun provideProfitViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory =
        factory { ProfitViewModel(quoteRepository = provideQuotesRepository(context)) }

    fun provideQuotesListViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory =
        factory { QuotesListViewModel(quoteRepository = provideQuotesRepository(context)) }

    fun provideQuoteViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory =
        factory {
            QuoteViewModel(
                quoteRepository = provideQuotesRepository(context),
                quoteCalculator = provideQuoteCalculator(),
                quoteValidator = provideQuoteValidator(),
                quoteFactory = provideQuoteFactory(),
                cloudSyncManager = provideCloudSyncManager(context),
                userRepository = provideUserRepository(context)
            )
        }

    // FIX: TemplateViewModel takes (quotesRepository, quoteFactory).
    // It does NOT accept templateValidator — old code passed it and caused compile error.
    fun provideTemplateViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory =
        factory {
            TemplateViewModel(
                quoteRepository = provideQuotesRepository(context),
                quoteFactory = provideQuoteFactory()
                // templateValidator intentionally omitted — TemplateViewModel doesn't use it
            )
        }

    fun provideUserViewModelFactory(context: Context): androidx.lifecycle.ViewModelProvider.Factory =
        factory { UserViewModel(authRepository = provideAuthRepository(context)) }

    fun provideShareViewModelFactory(): androidx.lifecycle.ViewModelProvider.Factory =
        factory { ShareViewModel() }

    // ── Private inline factory builder ───────────────────────────────────────

    private inline fun <reified VM : androidx.lifecycle.ViewModel> factory(
        crossinline creator: () -> VM
    ): androidx.lifecycle.ViewModelProvider.Factory {
        return object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(VM::class.java)) return creator() as T
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}