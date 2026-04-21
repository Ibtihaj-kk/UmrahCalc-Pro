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
class ProfitViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeQuoteRepository
    private val nowDate = LocalDate.of(2026, 4, 12)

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
    fun loadProfitDataCalculatesTotalRevenueCorrectly() = runTest(testDispatcher) {
        repository.acceptedQuotes.value = listOf(
            quote(customer = "A", sellingPkr = "100000", hotelsSar = "400", transportSar = "100", visaSar = "50", ziyaratSar = "50"),
            quote(customer = "B", sellingPkr = "70000", hotelsSar = "200", transportSar = "100", visaSar = "50", ziyaratSar = "0")
        )

        val viewModel = createViewModel()
        viewModel.loadProfitData(Period.ALL_TIME)
        advanceUntilIdle()

        assertEquals(decimal("170000.00"), viewModel.totalRevenue.value)
    }

    @Test
    fun totalProfitEqualsSellingMinusCostSum() = runTest(testDispatcher) {
        repository.acceptedQuotes.value = listOf(
            quote(customer = "A", sellingPkr = "100000", hotelsSar = "500", transportSar = "100", visaSar = "50", ziyaratSar = "50", sarRate = "80"),
            quote(customer = "B", sellingPkr = "120000", hotelsSar = "600", transportSar = "100", visaSar = "50", ziyaratSar = "50", sarRate = "80")
        )

        val viewModel = createViewModel()
        viewModel.loadProfitData(Period.ALL_TIME)
        advanceUntilIdle()

        val firstCost = decimal("700.00").multiply(decimal("80.00"))
        val secondCost = decimal("800.00").multiply(decimal("80.00"))
        val expected = decimal("100000.00").subtract(firstCost).add(decimal("120000.00").subtract(secondCost)).setScale(2, RoundingMode.HALF_UP)
        assertEquals(expected, viewModel.totalProfit.value)
    }

    @Test
    fun averageMarginPercentIsAverageOfAllMargins() = runTest(testDispatcher) {
        repository.acceptedQuotes.value = listOf(
            quote(customer = "A", sellingPkr = "100000", hotelsSar = "500", transportSar = "100", visaSar = "0", ziyaratSar = "0", sarRate = "50"),
            quote(customer = "B", sellingPkr = "100000", hotelsSar = "300", transportSar = "100", visaSar = "0", ziyaratSar = "0", sarRate = "50")
        )

        val viewModel = createViewModel()
        viewModel.loadProfitData(Period.ALL_TIME)
        advanceUntilIdle()

        val margin1 = ((decimal("100000") - decimal("600").multiply(decimal("50"))) / decimal("100000")).multiply(decimal("100"))
        val margin2 = ((decimal("100000") - decimal("400").multiply(decimal("50"))) / decimal("100000")).multiply(decimal("100"))
        val expected = margin1.add(margin2).divide(decimal("2"), 2, RoundingMode.HALF_UP).toFloat()
        assertEquals(expected, viewModel.averageMarginPercent.value)
    }

    @Test
    fun topCustomersSortedByProfitDescendingAndMaxFive() = runTest(testDispatcher) {
        repository.acceptedQuotes.value = listOf(
            quote(customer = "C1", sellingPkr = "200000", hotelsSar = "100", transportSar = "50"),
            quote(customer = "C2", sellingPkr = "190000", hotelsSar = "100", transportSar = "50"),
            quote(customer = "C3", sellingPkr = "180000", hotelsSar = "100", transportSar = "50"),
            quote(customer = "C4", sellingPkr = "170000", hotelsSar = "100", transportSar = "50"),
            quote(customer = "C5", sellingPkr = "160000", hotelsSar = "100", transportSar = "50"),
            quote(customer = "C6", sellingPkr = "150000", hotelsSar = "100", transportSar = "50")
        )

        val viewModel = createViewModel()
        viewModel.loadProfitData(Period.ALL_TIME)
        advanceUntilIdle()

        assertEquals(5, viewModel.topCustomers.value.size)
        assertEquals("C1", viewModel.topCustomers.value.first().customerName)
        assertEquals("C5", viewModel.topCustomers.value.last().customerName)
    }

    @Test
    fun monthlyProfitGroupsByMonthCorrectly() = runTest(testDispatcher) {
        val janAccepted = dateMillis(2026, 1, 10)
        val febAccepted = dateMillis(2026, 2, 12)
        repository.acceptedQuotes.value = listOf(
            quote(customer = "A", sellingPkr = "100000", hotelsSar = "300", acceptedAt = janAccepted),
            quote(customer = "B", sellingPkr = "120000", hotelsSar = "300", acceptedAt = febAccepted)
        )

        val viewModel = createViewModel()
        viewModel.loadProfitData(Period.ALL_TIME)
        advanceUntilIdle()

        val jan = viewModel.monthlyProfit.value.first { it.yearMonth.startsWith("Jan") }
        val feb = viewModel.monthlyProfit.value.first { it.yearMonth.startsWith("Feb") }
        assertEquals(decimal("100000.00"), jan.revenue)
        assertEquals(decimal("120000.00"), feb.revenue)
    }

    @Test
    fun changePeriodReloadsWithNewRange() = runTest(testDispatcher) {
        val oldDate = dateMillis(2024, 6, 10)
        val recentDate = dateMillis(2026, 4, 10)
        repository.acceptedQuotes.value = listOf(
            quote(customer = "Old", sellingPkr = "400000", hotelsSar = "100", acceptedAt = oldDate),
            quote(customer = "New", sellingPkr = "90000", hotelsSar = "100", acceptedAt = recentDate)
        )

        val viewModel = createViewModel()
        viewModel.changePeriod(Period.LAST_6_MONTHS)
        advanceUntilIdle()
        val recentRevenue = viewModel.totalRevenue.value

        viewModel.changePeriod(Period.ALL_TIME)
        advanceUntilIdle()
        val allTimeRevenue = viewModel.totalRevenue.value

        assertEquals(decimal("90000.00"), recentRevenue)
        assertEquals(decimal("490000.00"), allTimeRevenue)
    }

    @Test
    fun emptyDataShowsZeroValuesWithoutCrash() = runTest(testDispatcher) {
        repository.acceptedQuotes.value = emptyList()
        val viewModel = createViewModel()
        viewModel.loadProfitData(Period.ALL_TIME)
        advanceUntilIdle()

        assertEquals(decimal("0.00"), viewModel.totalRevenue.value)
        assertEquals(decimal("0.00"), viewModel.totalProfit.value)
        assertEquals(0f, viewModel.averageMarginPercent.value)
        assertEquals(emptyList(), viewModel.topCustomers.value)
    }

    @Test
    fun quoteWithoutMarginUsesZeroPercent() = runTest(testDispatcher) {
        repository.acceptedQuotes.value = listOf(
            quote(customer = "A", sellingPkr = "0", hotelsSar = "300", transportSar = "50")
        )

        val viewModel = createViewModel()
        viewModel.loadProfitData(Period.ALL_TIME)
        advanceUntilIdle()

        assertEquals(0f, viewModel.averageMarginPercent.value)
    }

    private fun createViewModel(): ProfitViewModel {
        return ProfitViewModel(
            quoteRepository = repository,
            currentDateProvider = { nowDate },
            ioDispatcher = testDispatcher,
            computeDispatcher = testDispatcher
        )
    }

    private fun quote(
        customer: String,
        sellingPkr: String,
        hotelsSar: String,
        transportSar: String = "0",
        visaSar: String = "0",
        ziyaratSar: String = "0",
        sarRate: String = "80",
        acceptedAt: Long = dateMillis(2026, 4, 10)
    ): Quote {
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = QuoteStatus.ACCEPTED,
            expiryDate = null,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = decimal("10"),
            customer = CustomerDetails(name = customer),
            pax = 2,
            sarRate = decimal(sarRate),
            dates = TravelDates(
                departureDate = acceptedAt + DAY,
                arrivalDate = acceptedAt + (5 * DAY)
            ),
            hotelsMakkah = listOf(
                HotelLineItem(
                    nights = 5,
                    rooms = 1,
                    ratePerNight = decimal("0"),
                    totalCost = decimal(hotelsSar)
                )
            ),
            hotelsMadinah = emptyList(),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = decimal(transportSar),
                    costPerPax = null,
                    totalCost = decimal(transportSar)
                )
            ),
            ticketPkr = decimal("0"),
            visaSar = decimal(visaSar),
            ziyaratSar = decimal(ziyaratSar),
            calculatedCosts = CalculatedCosts(
                totalSar = decimal("0"),
                totalPkr = decimal("0"),
                perPersonPkr = decimal("0"),
                agentFinalPricePkr = decimal(sellingPkr)
            ),
            createdAt = acceptedAt,
            updatedAt = acceptedAt,
            acceptedAt = acceptedAt
        )
    }

    private fun decimal(value: String): BigDecimal = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)

    private fun dateMillis(year: Int, month: Int, day: Int): Long {
        return LocalDate.of(year, month, day).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
    }

    private class FakeQuoteRepository : QuoteRepository {
        val acceptedQuotes = MutableStateFlow<List<Quote>>(emptyList())

        override fun getQuote(quoteId: String): Flow<Quote?> = flowOf(acceptedQuotes.value.firstOrNull { it.id == quoteId })

        override fun getAllQuotes(): Flow<List<Quote>> = acceptedQuotes

        override fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>> = flowOf(acceptedQuotes.value.filter { it.status == status })

        override fun getAcceptedQuotes(): Flow<List<Quote>> = acceptedQuotes

        override suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote> {
            return acceptedQuotes.value.filter { quote ->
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
    }
}
