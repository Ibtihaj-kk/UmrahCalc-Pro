package com.umrahcalc.pro.presentation.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.CalendarEvent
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
import com.umrahcalc.pro.data.repository.CloudSyncManager
import com.umrahcalc.pro.data.repository.QuoteRepository
import com.umrahcalc.pro.domain.QuoteCalculator
import com.umrahcalc.pro.domain.QuoteFactory
import com.umrahcalc.pro.domain.QuoteValidator
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule

@OptIn(ExperimentalCoroutinesApi::class)
class QuoteViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeQuoteRepository
    private lateinit var syncManager: FakeCloudSyncManager
    private lateinit var viewModel: QuoteViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeQuoteRepository()
        syncManager = FakeCloudSyncManager()
        viewModel = QuoteViewModel(
            quoteRepository = repository,
            quoteCalculator = QuoteCalculator(),
            quoteValidator = QuoteValidator(),
            quoteFactory = QuoteFactory(),
            cloudSyncManager = syncManager,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadQuoteSuccessUpdatesState() = runTest(testDispatcher) {
        val quote = validQuote()
        repository.loadedQuoteFlow.value = quote

        viewModel.loadQuote(quote.id)
        advanceUntilIdle()

        assertEquals(quote.id, viewModel.currentQuote.value.id)
    }

    @Test
    fun loadQuoteFailureSetsErrorMessage() = runTest(testDispatcher) {
        repository.throwOnLoad = true

        viewModel.loadQuote("missing")
        advanceUntilIdle()

        assertNotNull(viewModel.errorMessage.value)
    }

    @Test
    fun updateFieldTriggersRecalculate() = runTest(testDispatcher) {
        val before = viewModel.calculatedCosts.value?.totalSar ?: BigDecimal.ZERO

        viewModel.updateVisa("500")
        advanceUntilIdle()

        val after = viewModel.calculatedCosts.value?.totalSar ?: BigDecimal.ZERO
        assertEquals(true, after > before)
    }

    @Test
    fun saveQuoteWithValidationErrorsSkipsRepositorySave() = runTest(testDispatcher) {
        viewModel.createNewQuote()
        advanceUntilIdle()

        viewModel.saveQuote()
        advanceUntilIdle()

        assertEquals(0, repository.saveCallCount)
        assertEquals(true, viewModel.validationErrors.value.isNotEmpty())
    }

    @Test
    fun saveQuoteValidCallsRepositorySave() = runTest(testDispatcher) {
        viewModel.createNewQuote()
        advanceUntilIdle()
        viewModel.updateCustomerField("name", "Ahmad")
        viewModel.updateHotelMakkah(0, "nights", "5")
        viewModel.updateHotelMakkah(0, "rooms", "1")
        viewModel.updateHotelMakkah(0, "ratePerNight", "500")
        advanceUntilIdle()

        viewModel.saveQuote()
        advanceUntilIdle()

        assertEquals(1, repository.saveCallCount)
    }

    @Test
    fun addHotelMakkahIncreasesListSize() = runTest(testDispatcher) {
        val before = viewModel.currentQuote.value.hotelsMakkah.size

        viewModel.addHotelMakkah()
        advanceUntilIdle()

        assertEquals(before + 1, viewModel.currentQuote.value.hotelsMakkah.size)
    }

    @Test
    fun removeHotelMakkahDecreasesListSize() = runTest(testDispatcher) {
        viewModel.addHotelMakkah()
        advanceUntilIdle()
        val before = viewModel.currentQuote.value.hotelsMakkah.size

        viewModel.removeHotelMakkah(0)
        advanceUntilIdle()

        assertEquals(before - 1, viewModel.currentQuote.value.hotelsMakkah.size)
    }

    private fun validQuote(): Quote {
        val now = System.currentTimeMillis()
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = QuoteStatus.DRAFT,
            expiryDate = null,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = decimal("10"),
            customer = CustomerDetails(name = "Customer"),
            pax = 2,
            sarRate = decimal("77.5"),
            dates = TravelDates(
                departureDate = now + 10_000,
                arrivalDate = now + 20_000
            ),
            hotelsMakkah = listOf(
                HotelLineItem(
                    nights = 3,
                    rooms = 1,
                    ratePerNight = decimal("400"),
                    totalCost = decimal("1200")
                )
            ),
            hotelsMadinah = emptyList(),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = decimal("500"),
                    costPerPax = null,
                    totalCost = decimal("500")
                )
            ),
            ticketPkr = decimal("100000"),
            visaSar = decimal("300"),
            ziyaratSar = decimal("200"),
            calculatedCosts = CalculatedCosts(
                totalSar = decimal("0"),
                totalPkr = decimal("0"),
                perPersonPkr = decimal("0"),
                agentFinalPricePkr = decimal("0")
            ),
            createdAt = now,
            updatedAt = now,
            acceptedAt = null
        )
    }

    private fun decimal(value: String): BigDecimal = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)

    private class FakeQuoteRepository : QuoteRepository {
        var throwOnLoad: Boolean = false
        var saveCallCount: Int = 0
        var loadedQuoteFlow: MutableStateFlow<Quote?> = MutableStateFlow(null)

        override fun getQuote(quoteId: String): Flow<Quote?> {
            return if (throwOnLoad) {
                flow { throw IllegalStateException("Load failed") }
            } else {
                loadedQuoteFlow
            }
        }

        override fun getAllQuotes(): Flow<List<Quote>> = flowOf(emptyList())

        override fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>> = flowOf(emptyList())

        override fun getAcceptedQuotes(): Flow<List<Quote>> = flowOf(emptyList())

        override suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote> = emptyList()

        override suspend fun saveQuote(quote: Quote, agentName: String): Result<Quote> {
            saveCallCount += 1
            loadedQuoteFlow.value = quote
            return Result.Success(quote)
        }

        override suspend fun cloneQuote(quoteId: String, markupPercent: BigDecimal): Result<Quote> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun restoreVersion(quoteId: String, versionNumber: Int): Result<Quote> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun acceptQuote(quoteId: String): Result<Unit> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun expireQuote(quoteId: String): Result<Unit> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun deleteQuote(quoteId: String): Result<Unit> {
            return Result.Error(UnsupportedOperationException())
        }

        override fun getQuoteHistory(quoteId: String): Flow<List<QuoteSnapshot>> = flowOf(emptyList())

        override fun getExpiringQuotes(daysThreshold: Int): Flow<List<Quote>> = flowOf(emptyList())

        override fun getAllTemplates(): Flow<List<Template>> = flowOf(emptyList())

        override suspend fun getTemplateById(templateId: String): Result<Template> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun saveTemplate(template: Template): Result<Template> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun deleteTemplate(templateId: String): Result<Unit> {
            return Result.Error(UnsupportedOperationException())
        }
    }

    private class FakeCloudSyncManager : CloudSyncManager {
        override suspend fun syncQuotesToCloud(quotes: List<Quote>) = Result.Success(Unit)
        override fun syncQuotesFromCloud(): Flow<List<Quote>> = kotlinx.coroutines.flow.flowOf(emptyList())
        override suspend fun syncQuoteSnapshots(snapshots: List<QuoteSnapshot>) = Result.Success(Unit)
        override suspend fun syncCalendarEvents(events: List<CalendarEvent>) = Result.Success(Unit)
        override suspend fun syncTemplates(templates: List<Template>) = Result.Success(Unit)
        override suspend fun updateLastSyncAt(timestamp: Long) = Result.Success(Unit)
        override suspend fun checkCloudConnection(): Boolean = true
        override fun getAuthStateFlow(): Flow<Boolean> = kotlinx.coroutines.flow.flowOf(true)
        override fun startAutoSync() {}
        override fun stopAutoSync() {}
    }
}
