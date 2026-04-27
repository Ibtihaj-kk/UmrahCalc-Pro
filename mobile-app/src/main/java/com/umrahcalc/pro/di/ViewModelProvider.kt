package com.umrahcalc.pro.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider as AndroidxViewModelProvider
import com.umrahcalc.pro.presentation.viewmodel.CalendarViewModel
import com.umrahcalc.pro.presentation.viewmodel.DashboardViewModel
import com.umrahcalc.pro.presentation.viewmodel.ProfitViewModel
import com.umrahcalc.pro.presentation.viewmodel.QuoteViewModel
import com.umrahcalc.pro.presentation.viewmodel.QuotesListViewModel
import com.umrahcalc.pro.presentation.viewmodel.ShareViewModel
import com.umrahcalc.pro.presentation.viewmodel.TemplateViewModel
import com.umrahcalc.pro.presentation.viewmodel.UserViewModel

/**
 * Single factory that creates all ViewModels from the nav graph.
 *
 * WHY REWRITTEN:
 * 1. QuoteViewModel was created without `cloudSyncManager` — compile
 *    error because the constructor requires it.
 * 2. TemplateViewModel was created with only 2 params (quotesRepository,
 *    quoteFactory) which is correct — no change needed there.
 * 3. UserViewModel was NOT included — added.
 */
object ViewModelProvider {

    fun provideFactory(context: Context): AndroidxViewModelProvider.Factory {
        val appCtx = context.applicationContext
        val quoteRepo = AppDatabaseProvider.getQuoteRepository(appCtx)

        return object : AndroidxViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
                modelClass.isAssignableFrom(QuoteViewModel::class.java) ->
                    QuoteViewModel(
                        quoteRepository  = quoteRepo,
                        quoteCalculator  = AppDatabaseProvider.getQuoteCalculator(),
                        quoteValidator   = AppDatabaseProvider.getQuoteValidator(),
                        quoteFactory     = AppDatabaseProvider.getQuoteFactory(),
                        // FIX: was missing — QuoteViewModel constructor requires cloudSyncManager
                        cloudSyncManager = AppModules.provideCloudSyncManager(appCtx),
                        userRepository = AppModules.provideUserRepository(appCtx)
                    ) as T

                modelClass.isAssignableFrom(QuotesListViewModel::class.java) ->
                    QuotesListViewModel(quoteRepository = quoteRepo) as T

                modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                    DashboardViewModel(quoteRepository = quoteRepo) as T

                modelClass.isAssignableFrom(CalendarViewModel::class.java) ->
                    CalendarViewModel(quoteRepository = quoteRepo) as T

                modelClass.isAssignableFrom(TemplateViewModel::class.java) ->
                    TemplateViewModel(
                        quoteRepository = quoteRepo,
                        quoteFactory    = AppDatabaseProvider.getQuoteFactory()
                        // templateValidator intentionally NOT passed — TemplateViewModel
                        // constructor doesn't have that parameter
                    ) as T

                modelClass.isAssignableFrom(ShareViewModel::class.java) ->
                    ShareViewModel() as T

                modelClass.isAssignableFrom(ProfitViewModel::class.java) ->
                    ProfitViewModel(quoteRepository = quoteRepo) as T

                modelClass.isAssignableFrom(UserViewModel::class.java) ->
                    UserViewModel(
                        authRepository = AppModules.provideAuthRepository(appCtx)
                    ) as T

                else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    /** Convenience alias used by NavGraph for the QuoteEditor screen. */
    fun provideQuoteViewModelFactory(context: Context): AndroidxViewModelProvider.Factory =
        provideFactory(context)
}
