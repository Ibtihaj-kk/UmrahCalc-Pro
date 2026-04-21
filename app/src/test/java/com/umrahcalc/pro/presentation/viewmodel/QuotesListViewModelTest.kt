package com.umrahcalc.pro.presentation.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.CustomerDetails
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
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule

@OptIn(ExperimentalCoroutinesApi::class)
class QuotesListViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeQuoteRepository
    private lateinit var viewModel: QuotesListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeQuoteRepository()
        viewModel = QuotesListViewModel(
            quoteRepository = repository,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadQuotesUpdatesQuotesList() = runTest(testDispatcher) {
        val quotes = listOf(
            quote(customerName = "Ali", status = QuoteStatus.DRAFT),
            quote(customerName = "Ahmed", status = QuoteStatus.SENT)
        )
        repository.quotesFlow.value = quotes

        viewModel.loadQuotes()
        advanceUntilIdle()

        assertEquals(2, viewModel.quotes.value.size)
    }

    @Test
    fun filterByStatusReturnsOnlySelectedStatus() = runTest(testDispatcher) {
        repository.quotesFlow.value = listOf(
            quote(customerName = "Ali", status = QuoteStatus.DRAFT),
            quote(customerName = "Ahmed", status = QuoteStatus.SENT)
        )
        advanceUntilIdle()

        viewModel.filterByStatus(QuoteStatus.SENT)
        advanceUntilIdle()

        assertEquals(1, viewModel.filteredQuotes.value.size)
        assertEquals(QuoteStatus.SENT, viewModel.filteredQuotes.value.first().status)
    }

    @Test
    fun updateSearchFiltersByCustomerName() = runTest(testDispatcher) {
        repository.quotesFlow.value = listOf(
            quote(customerName = "Mohammed Ali", status = QuoteStatus.DRAFT),
            quote(customerName = "Fatima Noor", status = QuoteStatus.DRAFT)
        )
        advanceUntilIdle()

        viewModel.updateSearch("moh")
        advanceTimeBy(500)
        advanceUntilIdle()

        assertEquals(1, viewModel.filteredQuotes.value.size)
        assertEquals("Mohammed Ali", viewModel.filteredQuotes.value.first().customer.name)
    }

    @Test
    fun deleteQuoteCallsRepositoryDelete() = runTest(testDispatcher) {
        val quote = quote(customerName = "Delete Me", status = QuoteStatus.DRAFT)

        viewModel.deleteQuote(quote)
        advanceUntilIdle()

        assertEquals(quote.id, repository.deletedQuoteId)
    }

    @Test
    fun getExpiringQuotesReturnsOnlySentQuotesWithinThreeDays() = runTest(testDispatcher) {
        val now = System.currentTimeMillis()
        repository.quotesFlow.value = listOf(
            quote(customerName = "Soon", status = QuoteStatus.SENT, expiryDate = now + DAY),
            quote(customerName = "Later", status = QuoteStatus.SENT, expiryDate = now + (5 * DAY)),
            quote(customerName = "Wrong Status", status = QuoteStatus.DRAFT, expiryDate = now + DAY)
        )
        advanceUntilIdle()

        val expiring = viewModel.getExpiringQuotes(3)

        assertEquals(1, expiring.size)
        assertEquals("Soon", expiring.first().customer.name)
    }

    @Test
    fun searchAndStatusFiltersApplyTogether() = runTest(testDispatcher) {
        repository.quotesFlow.value = listOf(
            quote(customerName = "Ali Sent", status = QuoteStatus.SENT),
            quote(customerName = "Ali Draft", status = QuoteStatus.DRAFT),
            quote(customerName = "Noor Sent", status = QuoteStatus.SENT)
        )
        advanceUntilIdle()

        viewModel.filterByStatus(QuoteStatus.SENT)
        viewModel.updateSearch("ali")
        advanceTimeBy(500)
        advanceUntilIdle()

        assertEquals(1, viewModel.filteredQuotes.value.size)
        assertEquals("Ali Sent", viewModel.filteredQuotes.value.first().customer.name)
    }

    private fun quote(
        customerName: String,
        status: QuoteStatus,
        expiryDate: Long? = null,
        createdAt: Long = System.currentTimeMillis()
    ): Quote {
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = status,
            expiryDate = expiryDate,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = decimal("10"),
            customer = CustomerDetails(name = customerName),
            pax = 2,
            sarRate = decimal("77.5"),
            dates = TravelDates(
                departureDate = createdAt + DAY,
                arrivalDate = createdAt + (2 * DAY)
            ),
            hotelsMakkah = emptyList(),
            hotelsMadinah = emptyList(),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = decimal("0"),
                    costPerPax = null,
                    totalCost = decimal("0")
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
        var deletedQuoteId: String? = null

        override fun getQuote(quoteId: String): Flow<Quote?> = flowOf(quotesFlow.value.firstOrNull { it.id == quoteId })

        override fun getAllQuotes(): Flow<List<Quote>> = quotesFlow

        override fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>> {
            return flowOf(quotesFlow.value.filter { it.status == status })
        }

        override fun getAcceptedQuotes(): Flow<List<Quote>> {
            return flowOf(quotesFlow.value.filter { it.status == QuoteStatus.ACCEPTED || it.status == QuoteStatus.BOOKED })
        }

        override suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote> {
            return quotesFlow.value.filter { quote ->
                (quote.status == QuoteStatus.ACCEPTED || quote.status == QuoteStatus.BOOKED) &&
                    (quote.acceptedAt ?: quote.updatedAt) in periodStart..periodEnd
            }
        }

        override suspend fun saveQuote(quote: Quote, agentName: String): Result<Quote> {
            return Result.Success(quote)
        }

        override suspend fun cloneQuote(quoteId: String, markupPercent: BigDecimal): Result<Quote> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun restoreVersion(quoteId: String, versionNumber: Int): Result<Quote> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun acceptQuote(quoteId: String): Result<Unit> {
            return Result.Success(Unit)
        }

        override suspend fun expireQuote(quoteId: String): Result<Unit> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun deleteQuote(quoteId: String): Result<Unit> {
            deletedQuoteId = quoteId
            quotesFlow.value = quotesFlow.value.filterNot { it.id == quoteId }
            return Result.Success(Unit)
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

    private companion object {
        private const val DAY = 24L * 60L * 60L * 1000L
    }
}
