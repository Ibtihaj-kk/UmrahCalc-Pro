package com.umrahcalc.pro.presentation.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.CustomerDetails
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteSnapshot
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.model.TransportLineItem
import com.umrahcalc.pro.data.model.TransportType
import com.umrahcalc.pro.data.model.TravelDates
import com.umrahcalc.pro.data.repository.QuoteRepository
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeQuoteRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeQuoteRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadDashboardDataCalculatesTilesAndCharts() = runTest(testDispatcher) {
        val now = LocalDate.of(2026, 4, 5)
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()
        repository.quotesFlow.value = listOf(
            quote("A", QuoteStatus.DRAFT, now),
            quote("B", QuoteStatus.SENT, now - MONTH),
            quote("C", QuoteStatus.ACCEPTED, now - (2 * MONTH)),
            quote("D", QuoteStatus.BOOKED, now - (3 * MONTH))
        )

        val viewModel = DashboardViewModel(
            quoteRepository = repository,
            currentDateProvider = { LocalDate.of(2026, 4, 5) },
            ioDispatcher = testDispatcher
        )
        viewModel.loadDashboardData()
        advanceUntilIdle()

        assertEquals(4, viewModel.totalQuotes.value)
        assertEquals(2, viewModel.acceptedBookings.value)
        assertEquals(50f, viewModel.conversionRate.value)
        assertEquals(6, viewModel.quotesByMonth.value.size)
        assertEquals(1, viewModel.statusDistribution.value[QuoteStatus.DRAFT])
        assertEquals(1, viewModel.statusDistribution.value[QuoteStatus.SENT])
        assertEquals(2, viewModel.statusDistribution.value[QuoteStatus.ACCEPTED])
    }

    private fun quote(
        customerName: String,
        status: QuoteStatus,
        createdAt: Long
    ): Quote {
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = status,
            expiryDate = createdAt + DAY,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = decimal("10"),
            customer = CustomerDetails(name = customerName),
            pax = 2,
            sarRate = decimal("77.5"),
            dates = TravelDates(
                departureDate = createdAt + DAY,
                arrivalDate = createdAt + (2 * DAY)
            ),
            hotelsMakkah = listOf(
                HotelLineItem(
                    nights = 3,
                    rooms = 1,
                    ratePerNight = decimal("100"),
                    totalCost = decimal("300")
                )
            ),
            hotelsMadinah = listOf(
                HotelLineItem(
                    nights = 2,
                    rooms = 1,
                    ratePerNight = decimal("100"),
                    totalCost = decimal("200")
                )
            ),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = decimal("100"),
                    costPerPax = null,
                    totalCost = decimal("100")
                )
            ),
            ticketPkr = decimal("0"),
            visaSar = decimal("0"),
            ziyaratSar = decimal("0"),
            calculatedCosts = CalculatedCosts(
                totalSar = decimal("0"),
                totalPkr = decimal("0"),
                perPersonPkr = decimal("0"),
                agentFinalPricePkr = decimal("0")
            ),
            createdAt = createdAt,
            updatedAt = createdAt,
            acceptedAt = null
        )
    }

    private fun decimal(value: String): BigDecimal = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)

    private class FakeQuoteRepository : QuoteRepository {
        val quotesFlow = MutableStateFlow<List<Quote>>(emptyList())

        override fun getQuote(quoteId: String): Flow<Quote?> = flowOf(quotesFlow.value.firstOrNull { it.id == quoteId })

        override fun getAllQuotes(): Flow<List<Quote>> = quotesFlow

        override fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>> = flowOf(quotesFlow.value.filter { it.status == status })

        override fun getAcceptedQuotes(): Flow<List<Quote>> =
            flowOf(quotesFlow.value.filter { it.status == QuoteStatus.ACCEPTED || it.status == QuoteStatus.BOOKED })

        override suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote> {
            return quotesFlow.value.filter { quote ->
                (quote.status == QuoteStatus.ACCEPTED || quote.status == QuoteStatus.BOOKED) &&
                    (quote.acceptedAt ?: quote.updatedAt) in periodStart..periodEnd
            }
        }

        override suspend fun saveQuote(quote: Quote, agentName: String): Result<Quote> = Result.Success(quote)

        override suspend fun cloneQuote(quoteId: String, markupPercent: BigDecimal): Result<Quote> = Result.Error(UnsupportedOperationException())

        override suspend fun restoreVersion(quoteId: String, versionNumber: Int): Result<Quote> = Result.Error(UnsupportedOperationException())

        override suspend fun acceptQuote(quoteId: String): Result<Unit> = Result.Success(Unit)

        override suspend fun expireQuote(quoteId: String): Result<Unit> = Result.Error(UnsupportedOperationException())

        override suspend fun deleteQuote(quoteId: String): Result<Unit> = Result.Success(Unit)

        override fun getQuoteHistory(quoteId: String): Flow<List<QuoteSnapshot>> = flowOf(emptyList())

        override fun getExpiringQuotes(daysThreshold: Int): Flow<List<Quote>> = flowOf(emptyList())

        override fun getAllTemplates(): Flow<List<Template>> = flowOf(emptyList())

        override suspend fun getTemplateById(templateId: String): Result<Template> = Result.Error(UnsupportedOperationException())

        override suspend fun saveTemplate(template: Template): Result<Template> = Result.Error(UnsupportedOperationException())

        override suspend fun deleteTemplate(templateId: String): Result<Unit> = Result.Error(UnsupportedOperationException())
    }

    private companion object {
        private const val DAY = 24L * 60L * 60L * 1000L
        private const val MONTH = 30L * DAY
    }
}
