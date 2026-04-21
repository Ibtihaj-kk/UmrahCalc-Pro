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

object ViewModelProvider {
    fun provideFactory(context: Context): AndroidxViewModelProvider.Factory {
        val applicationContext = context.applicationContext
        return object : AndroidxViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(QuoteViewModel::class.java)) {
                    return QuoteViewModel(
                        quoteRepository = AppDatabaseProvider.getQuoteRepository(applicationContext),
                        quoteCalculator = AppDatabaseProvider.getQuoteCalculator(),
                        quoteValidator = AppDatabaseProvider.getQuoteValidator(),
                        quoteFactory = AppDatabaseProvider.getQuoteFactory()
                    ) as T
                }
                if (modelClass.isAssignableFrom(QuotesListViewModel::class.java)) {
                    return QuotesListViewModel(
                        quoteRepository = AppDatabaseProvider.getQuoteRepository(applicationContext)
                    ) as T
                }
                if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                    return DashboardViewModel(
                        quoteRepository = AppDatabaseProvider.getQuoteRepository(applicationContext)
                    ) as T
                }
                if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
                    return CalendarViewModel(
                        quoteRepository = AppDatabaseProvider.getQuoteRepository(applicationContext)
                    ) as T
                }
                if (modelClass.isAssignableFrom(TemplateViewModel::class.java)) {
                    return TemplateViewModel(
                        quoteRepository = AppDatabaseProvider.getQuoteRepository(applicationContext),
                        quoteFactory = AppDatabaseProvider.getQuoteFactory()
                    ) as T
                }
                if (modelClass.isAssignableFrom(ShareViewModel::class.java)) {
                    return ShareViewModel() as T
                }
                if (modelClass.isAssignableFrom(ProfitViewModel::class.java)) {
                    return ProfitViewModel(
                        quoteRepository = AppDatabaseProvider.getQuoteRepository(applicationContext)
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }

    fun provideQuoteViewModelFactory(context: Context): AndroidxViewModelProvider.Factory = provideFactory(context)
}
