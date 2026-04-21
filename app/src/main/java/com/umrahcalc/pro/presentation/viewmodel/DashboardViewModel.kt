package com.umrahcalc.pro.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.repository.QuoteRepository
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val quoteRepository: QuoteRepository,
    private val currentDateProvider: () -> LocalDate = { LocalDate.now(ZoneOffset.UTC) },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _totalQuotes = MutableStateFlow(0)
    val totalQuotes: StateFlow<Int> = _totalQuotes.asStateFlow()

    private val _acceptedBookings = MutableStateFlow(0)
    val acceptedBookings: StateFlow<Int> = _acceptedBookings.asStateFlow()

    private val _conversionRate = MutableStateFlow(0f)
    val conversionRate: StateFlow<Float> = _conversionRate.asStateFlow()

    private val _quotesByMonth = MutableStateFlow<Map<String, Int>>(emptyMap())
    val quotesByMonth: StateFlow<Map<String, Int>> = _quotesByMonth.asStateFlow()

    private val _statusDistribution = MutableStateFlow<Map<QuoteStatus, Int>>(emptyMap())
    val statusDistribution: StateFlow<Map<QuoteStatus, Int>> = _statusDistribution.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            runCatching {
                quoteRepository.getAllQuotes().first()
            }.onSuccess { quotes ->
                val total = quotes.size
                val accepted = quotes.count { it.status == QuoteStatus.ACCEPTED || it.status == QuoteStatus.BOOKED }

                _totalQuotes.value = total
                _acceptedBookings.value = accepted
                _conversionRate.value = if (total == 0) 0f else (accepted.toFloat() / total.toFloat()) * 100f
                _quotesByMonth.value = buildQuotesByMonth(quotes)
                _statusDistribution.value = mapOf(
                    QuoteStatus.DRAFT to quotes.count { it.status == QuoteStatus.DRAFT },
                    QuoteStatus.SENT to quotes.count { it.status == QuoteStatus.SENT },
                    QuoteStatus.ACCEPTED to quotes.count { it.status == QuoteStatus.ACCEPTED || it.status == QuoteStatus.BOOKED }
                )
            }.onFailure {
                _totalQuotes.value = 0
                _acceptedBookings.value = 0
                _conversionRate.value = 0f
                _quotesByMonth.value = emptyMap()
                _statusDistribution.value = emptyMap()
            }
            _isLoading.value = false
        }
    }

    private fun buildQuotesByMonth(quotes: List<com.umrahcalc.pro.data.model.Quote>): Map<String, Int> {
        val currentMonth = YearMonth.from(currentDateProvider())
        val months = (5 downTo 0).map { currentMonth.minusMonths(it.toLong()) }
        return months.associate { month ->
            val label = month.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            val count = quotes.count {
                val quoteMonth = Instant.ofEpochMilli(it.createdAt).atZone(ZoneOffset.UTC).toLocalDate().let { date ->
                    YearMonth.of(date.year, date.month)
                }
                quoteMonth == month
            }
            label to count
        }
    }
}
