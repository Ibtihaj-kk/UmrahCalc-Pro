package com.umrahcalc.pro.presentation.viewmodel

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.repository.QuoteRepository
import com.umrahcalc.pro.domain.ProfitBreakdown
import com.umrahcalc.pro.domain.ProfitCalculator
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CustomerProfit(
    val customerName: String,
    val totalQuotes: Int,
    val totalRevenue: BigDecimal,
    val totalProfit: BigDecimal,
    val avgMargin: Float
)

data class MonthlyProfit(
    val yearMonth: String,
    val revenue: BigDecimal,
    val profit: BigDecimal,
    val marginPercent: Float
)

data class PackageProfit(
    val packageIdentifier: String,
    val quoteCount: Int,
    val totalProfit: BigDecimal,
    val avgMargin: Float
)

enum class Period {
    LAST_6_MONTHS,
    THIS_YEAR,
    ALL_TIME
}

class ProfitViewModel(
    private val quoteRepository: QuoteRepository,
    private val currentDateProvider: () -> LocalDate = { LocalDate.now(ZoneOffset.UTC) },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _totalRevenue = MutableStateFlow(BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP))
    val totalRevenue: StateFlow<BigDecimal> = _totalRevenue.asStateFlow()

    private val _totalProfit = MutableStateFlow(BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP))
    val totalProfit: StateFlow<BigDecimal> = _totalProfit.asStateFlow()

    private val _averageMarginPercent = MutableStateFlow(0f)
    val averageMarginPercent: StateFlow<Float> = _averageMarginPercent.asStateFlow()

    private val _topCustomers = MutableStateFlow<List<CustomerProfit>>(emptyList())
    val topCustomers: StateFlow<List<CustomerProfit>> = _topCustomers.asStateFlow()

    private val _monthlyProfit = MutableStateFlow<List<MonthlyProfit>>(emptyList())
    val monthlyProfit: StateFlow<List<MonthlyProfit>> = _monthlyProfit.asStateFlow()

    private val _profitByPackage = MutableStateFlow<List<PackageProfit>>(emptyList())
    val profitByPackage: StateFlow<List<PackageProfit>> = _profitByPackage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(Period.LAST_6_MONTHS)
    val selectedPeriod: StateFlow<Period> = _selectedPeriod.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val cacheByPeriod = mutableStateMapOf<Period, ProfitSnapshot>()
    private var acceptedSignature: String? = null

    init {
        observeAcceptedQuoteChanges()
        loadProfitData(_selectedPeriod.value)
    }

    fun loadProfitData(period: Period = _selectedPeriod.value) {
        val cached = cacheByPeriod[period]
        if (cached != null) {
            applySnapshot(cached)
            return
        }
        _selectedPeriod.value = period
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            runCatching {
                val range = period.toRange(currentDateProvider())
                val quotes = quoteRepository.getAcceptedQuotesForProfit(range.first, range.second)
                withContext(computeDispatcher) {
                    buildSnapshot(quotes = quotes, chartEndDate = currentDateProvider())
                }
            }.onSuccess { snapshot ->
                cacheByPeriod[period] = snapshot
                applySnapshot(snapshot)
            }.onFailure { exception ->
                resetState()
                _errorMessage.value = exception.message ?: "Failed to load profit data"
            }
            _isLoading.value = false
        }
    }

    fun changePeriod(period: Period) {
        if (_selectedPeriod.value == period && cacheByPeriod[period] != null) {
            return
        }
        _selectedPeriod.value = period
        loadProfitData(period)
    }

    fun refresh() {
        cacheByPeriod.remove(_selectedPeriod.value)
        loadProfitData(_selectedPeriod.value)
    }

    private fun observeAcceptedQuoteChanges() {
        viewModelScope.launch(ioDispatcher) {
            quoteRepository.getAcceptedQuotes().collectLatest { acceptedQuotes ->
                val newSignature = acceptedQuotes
                    .sortedBy { it.id }
                    .joinToString(separator = "|") { quote ->
                        "${quote.id}:${quote.status}:${quote.updatedAt}:${quote.acceptedAt}"
                    }
                if (acceptedSignature != null && acceptedSignature != newSignature) {
                    cacheByPeriod.clear()
                    loadProfitData(_selectedPeriod.value)
                }
                acceptedSignature = newSignature
            }
        }
    }

    private fun applySnapshot(snapshot: ProfitSnapshot) {
        _totalRevenue.value = snapshot.totalRevenue
        _totalProfit.value = snapshot.totalProfit
        _averageMarginPercent.value = snapshot.averageMarginPercent
        _topCustomers.value = snapshot.topCustomers
        _monthlyProfit.value = snapshot.monthlyProfit
        _profitByPackage.value = snapshot.profitByPackage
    }

    private fun buildSnapshot(quotes: List<Quote>, chartEndDate: LocalDate): ProfitSnapshot {
        if (quotes.isEmpty()) {
            return ProfitSnapshot(
                totalRevenue = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP),
                totalProfit = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP),
                averageMarginPercent = 0f,
                topCustomers = emptyList(),
                monthlyProfit = buildMonthlyProfit(emptyList(), chartEndDate),
                profitByPackage = emptyList()
            )
        }

        val quoteWithProfit = quotes.map { quote ->
            quote to ProfitCalculator.calculateProfit(quote)
        }

        val totalRevenue = quoteWithProfit.fold(BigDecimal.ZERO) { acc, item ->
            acc + item.second.sellingPricePkr
        }.setScale(SCALE, RoundingMode.HALF_UP)

        val totalProfit = quoteWithProfit.fold(BigDecimal.ZERO) { acc, item ->
            acc + item.second.profitPkr
        }.setScale(SCALE, RoundingMode.HALF_UP)

        val averageMargin = quoteWithProfit.map { it.second.marginPercent }.average().toFloatOrZero()

        return ProfitSnapshot(
            totalRevenue = totalRevenue,
            totalProfit = totalProfit,
            averageMarginPercent = averageMargin,
            topCustomers = buildTopCustomers(quoteWithProfit),
            monthlyProfit = buildMonthlyProfit(quoteWithProfit, chartEndDate),
            profitByPackage = buildProfitByPackage(quoteWithProfit)
        )
    }

    private fun buildTopCustomers(quoteWithProfit: List<Pair<Quote, ProfitBreakdown>>): List<CustomerProfit> {
        return quoteWithProfit
            .groupBy { quote ->
                quote.first.customer.name.trim().ifBlank { UNKNOWN_CUSTOMER }
            }
            .map { (customerName, items) ->
                val revenue = items.fold(BigDecimal.ZERO) { acc, item -> acc + item.second.sellingPricePkr }
                    .setScale(SCALE, RoundingMode.HALF_UP)
                val profit = items.fold(BigDecimal.ZERO) { acc, item -> acc + item.second.profitPkr }
                    .setScale(SCALE, RoundingMode.HALF_UP)
                val avgMargin = items.map { it.second.marginPercent }.average().toFloatOrZero()
                CustomerProfit(
                    customerName = customerName,
                    totalQuotes = items.size,
                    totalRevenue = revenue,
                    totalProfit = profit,
                    avgMargin = avgMargin
                )
            }
            .sortedByDescending { it.totalProfit }
            .take(MAX_TOP_CUSTOMERS)
    }

    private fun buildMonthlyProfit(
        quoteWithProfit: List<Pair<Quote, ProfitBreakdown>>,
        chartEndDate: LocalDate
    ): List<MonthlyProfit> {
        val formatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)
        val current = YearMonth.from(chartEndDate)
        val months = (5 downTo 0).map { current.minusMonths(it.toLong()) }
        val grouped = quoteWithProfit.groupBy { pair ->
            val timestamp = pair.first.acceptedAt ?: pair.first.updatedAt
            val date = Instant.ofEpochMilli(timestamp).atZone(ZoneOffset.UTC).toLocalDate()
            YearMonth.of(date.year, date.month)
        }

        return months.map { yearMonth ->
            val items = grouped[yearMonth].orEmpty()
            val revenue = items.fold(BigDecimal.ZERO) { acc, item -> acc + item.second.sellingPricePkr }
                .setScale(SCALE, RoundingMode.HALF_UP)
            val profit = items.fold(BigDecimal.ZERO) { acc, item -> acc + item.second.profitPkr }
                .setScale(SCALE, RoundingMode.HALF_UP)
            val margin = if (revenue.compareTo(BigDecimal.ZERO) == 0) {
                0f
            } else {
                profit.divide(revenue, SCALE, RoundingMode.HALF_UP)
                    .multiply(HUNDRED)
                    .toFloat()
            }
            MonthlyProfit(
                yearMonth = yearMonth.atDay(1).format(formatter),
                revenue = revenue,
                profit = profit,
                marginPercent = margin
            )
        }
    }

    private fun buildProfitByPackage(quoteWithProfit: List<Pair<Quote, ProfitBreakdown>>): List<PackageProfit> {
        return quoteWithProfit
            .groupBy { pair ->
                pair.first.customer.notes
                    ?.trim()
                    ?.takeIf { it.startsWith("Template:", ignoreCase = true) }
                    ?.substringAfter(":", "")
                    ?.trim()
                    ?.ifBlank { null }
                    ?: packageSignature(pair.first)
            }
            .map { (packageIdentifier, items) ->
                val totalProfit = items.fold(BigDecimal.ZERO) { acc, item -> acc + item.second.profitPkr }
                    .setScale(SCALE, RoundingMode.HALF_UP)
                val avgMargin = items.map { it.second.marginPercent }.average().toFloatOrZero()
                PackageProfit(
                    packageIdentifier = packageIdentifier,
                    quoteCount = items.size,
                    totalProfit = totalProfit,
                    avgMargin = avgMargin
                )
            }
            .sortedByDescending { it.totalProfit }
    }

    private fun packageSignature(quote: Quote): String {
        val makkahNights = quote.hotelsMakkah.sumOf { it.nights }
        val madinahNights = quote.hotelsMadinah.sumOf { it.nights }
        return "Makkah ${makkahNights}N + Madinah ${madinahNights}N"
    }

    private fun Period.toRange(currentDate: LocalDate): Pair<Long, Long> {
        val start = when (this) {
            Period.LAST_6_MONTHS -> currentDate.minusMonths(5).withDayOfMonth(1)
            Period.THIS_YEAR -> currentDate.withDayOfYear(1)
            Period.ALL_TIME -> LocalDate.ofEpochDay(0)
        }
        val startMillis = start.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val endMillis = if (this == Period.ALL_TIME) {
            Long.MAX_VALUE
        } else {
            currentDate.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() - 1
        }
        return startMillis to endMillis
    }

    private fun resetState() {
        _totalRevenue.value = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP)
        _totalProfit.value = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP)
        _averageMarginPercent.value = 0f
        _topCustomers.value = emptyList()
        _monthlyProfit.value = buildMonthlyProfit(emptyList(), currentDateProvider())
        _profitByPackage.value = emptyList()
    }

    private fun Double.toFloatOrZero(): Float = if (isNaN() || isInfinite()) 0f else toFloat()

    private data class ProfitSnapshot(
        val totalRevenue: BigDecimal,
        val totalProfit: BigDecimal,
        val averageMarginPercent: Float,
        val topCustomers: List<CustomerProfit>,
        val monthlyProfit: List<MonthlyProfit>,
        val profitByPackage: List<PackageProfit>
    )

    private companion object {
        private const val SCALE = 2
        private const val MAX_TOP_CUSTOMERS = 5
        private const val UNKNOWN_CUSTOMER = "Unknown Customer"
        private val HUNDRED = BigDecimal("100")
    }
}
