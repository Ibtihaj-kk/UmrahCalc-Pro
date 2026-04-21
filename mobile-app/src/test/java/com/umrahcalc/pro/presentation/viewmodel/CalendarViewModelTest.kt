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
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeQuoteRepository
    private lateinit var viewModel: CalendarViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeQuoteRepository()
        viewModel = CalendarViewModel(
            quoteRepository = repository,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadEventsGeneratesCorrectNumberOfEventsFromMockQuotes() = runTest(testDispatcher) {
        repository.quotesFlow.value = listOf(
            quote(
                customerName = "Accepted",
                status = QuoteStatus.ACCEPTED,
                arrivalDate = dateMillis(2026, 1, 10),
                makkahNights = 5,
                madinahNights = 4
            ),
            quote(
                customerName = "Booked",
                status = QuoteStatus.BOOKED,
                arrivalDate = dateMillis(2026, 1, 12),
                makkahNights = 3,
                madinahNights = 2
            ),
            quote(
                customerName = "Draft",
                status = QuoteStatus.DRAFT,
                arrivalDate = dateMillis(2026, 1, 15),
                makkahNights = 4,
                madinahNights = 4
            )
        )

        advanceUntilIdle()

        val januaryEvents = viewModel.eventsByMonth.value[YearMonth.of(2026, 1)].orEmpty()
        assertEquals(6, januaryEvents.size)
    }

    @Test
    fun dateCalculationUsesArrivalDateAndHotelNights() = runTest(testDispatcher) {
        val arrivalDate = dateMillis(2026, 2, 5)
        repository.quotesFlow.value = listOf(
            quote(
                customerName = "Mohammed Ali",
                status = QuoteStatus.ACCEPTED,
                arrivalDate = arrivalDate,
                makkahNights = 5,
                madinahNights = 4
            )
        )

        advanceUntilIdle()

        val events = viewModel.eventsByMonth.value[YearMonth.of(2026, 2)].orEmpty()
        val travelEvent = events.first { it.city == CalendarCity.TRAVEL }
        val makkahEvent = events.first { it.city == CalendarCity.MAKKAH }
        val madinahEvent = events.first { it.city == CalendarCity.MADINAH }

        assertEquals(dateMillis(2026, 2, 4), travelEvent.checkInDate)
        assertEquals(arrivalDate, travelEvent.checkOutDate)
        assertEquals(arrivalDate, makkahEvent.checkInDate)
        assertEquals(dateMillis(2026, 2, 10), makkahEvent.checkOutDate)
        assertEquals(makkahEvent.checkOutDate, madinahEvent.checkInDate)
        assertEquals(dateMillis(2026, 2, 14), madinahEvent.checkOutDate)
    }

    @Test
    fun calendarEventDatesAreCorrect() = runTest(testDispatcher) {
        val arrivalDate = LocalDate.of(2026, 4, 25)
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()
        val quote = quote(
            customerName = "Date Check",
            status = QuoteStatus.ACCEPTED,
            arrivalDate = arrivalDate,
            makkahNights = 5,
            madinahNights = 4
        )

        val events = viewModel.generateEvents(quote)
        val travelEvent = events.first { it.city == CalendarCity.TRAVEL }
        val makkahEvent = events.first { it.city == CalendarCity.MAKKAH }
        val madinahEvent = events.first { it.city == CalendarCity.MADINAH }

        assertEquals(24, getDayOfMonth(travelEvent.checkInDate))
        assertEquals(25, getDayOfMonth(travelEvent.checkOutDate))
        assertEquals(25, getDayOfMonth(makkahEvent.checkInDate))
        assertEquals(30, getDayOfMonth(makkahEvent.checkOutDate))
        assertEquals(30, getDayOfMonth(madinahEvent.checkInDate))
        assertEquals(4, getDayOfMonth(madinahEvent.checkOutDate))
        assertEquals(5, getMonth(madinahEvent.checkOutDate))
    }

    @Test
    fun eventsGroupedByMonthCorrectly() = runTest(testDispatcher) {
        repository.quotesFlow.value = listOf(
            quote(
                customerName = "Cross Month",
                status = QuoteStatus.ACCEPTED,
                arrivalDate = dateMillis(2026, 1, 30),
                makkahNights = 5,
                madinahNights = 2
            )
        )

        advanceUntilIdle()

        assertEquals(2, viewModel.eventsByMonth.value[YearMonth.of(2026, 1)]?.size)
        assertEquals(2, viewModel.eventsByMonth.value[YearMonth.of(2026, 2)]?.size)
    }

    @Test
    fun selectDateReturnsEventsForArrivalAndDepartureDay() = runTest(testDispatcher) {
        repository.quotesFlow.value = listOf(
            quote(
                customerName = "Selected",
                status = QuoteStatus.ACCEPTED,
                arrivalDate = dateMillis(2026, 3, 10),
                makkahNights = 5,
                madinahNights = 4
            )
        )

        advanceUntilIdle()

        viewModel.selectDate(dateMillis(2026, 3, 15))
        advanceUntilIdle()

        assertEquals(2, viewModel.eventsForSelectedDate.value.size)
        assertEquals(
            setOf(CalendarCity.MAKKAH, CalendarCity.MADINAH),
            viewModel.eventsForSelectedDate.value.map { it.city }.toSet()
        )
    }

    @Test
    fun selectDateOnDepartureShowsTravelEvent() = runTest(testDispatcher) {
        repository.quotesFlow.value = listOf(
            quote(
                customerName = "Travel Start",
                status = QuoteStatus.ACCEPTED,
                arrivalDate = dateMillis(2026, 4, 15),
                departureDate = dateMillis(2026, 4, 12),
                makkahNights = 5,
                madinahNights = 4
            )
        )

        advanceUntilIdle()

        viewModel.selectDate(dateMillis(2026, 4, 12))
        advanceUntilIdle()

        assertEquals(listOf(CalendarCity.TRAVEL), viewModel.eventsForSelectedDate.value.map { it.city })
    }

    private fun quote(
        customerName: String,
        status: QuoteStatus,
        arrivalDate: Long,
        departureDate: Long = Instant.ofEpochMilli(arrivalDate)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .minusDays(1)
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli(),
        makkahNights: Int,
        madinahNights: Int
    ): Quote {
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = status,
            expiryDate = arrivalDate + DAY,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = decimal("10"),
            customer = CustomerDetails(name = customerName),
            pax = 2,
            sarRate = decimal("77.5"),
            dates = TravelDates(
                departureDate = departureDate,
                arrivalDate = arrivalDate
            ),
            hotelsMakkah = listOf(
                HotelLineItem(
                    nights = makkahNights,
                    rooms = 1,
                    ratePerNight = decimal("450"),
                    totalCost = decimal((450 * makkahNights).toString())
                )
            ),
            hotelsMadinah = listOf(
                HotelLineItem(
                    nights = madinahNights,
                    rooms = 1,
                    ratePerNight = decimal("350"),
                    totalCost = decimal((350 * madinahNights).toString())
                )
            ),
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
            createdAt = arrivalDate,
            updatedAt = arrivalDate,
            acceptedAt = arrivalDate
        )
    }

    private fun decimal(value: String): BigDecimal = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)

    private fun dateMillis(year: Int, month: Int, day: Int): Long {
        return LocalDate.of(year, month, day)
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()
    }

    private fun getDayOfMonth(timestamp: Long): Int {
        return Instant.ofEpochMilli(timestamp)
            .atZone(ZoneOffset.UTC)
            .dayOfMonth
    }

    private fun getMonth(timestamp: Long): Int {
        return Instant.ofEpochMilli(timestamp)
            .atZone(ZoneOffset.UTC)
            .monthValue
    }

    private class FakeQuoteRepository : QuoteRepository {
        val quotesFlow = MutableStateFlow<List<Quote>>(emptyList())

        override fun getQuote(quoteId: String): Flow<Quote?> = flowOf(quotesFlow.value.firstOrNull { it.id == quoteId })

        override fun getAllQuotes(): Flow<List<Quote>> = quotesFlow

        override fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>> =
            quotesFlow.map { quotes -> quotes.filter { it.status == status } }

        override fun getAcceptedQuotes(): Flow<List<Quote>> =
            quotesFlow.map { quotes ->
                quotes.filter { it.status == QuoteStatus.ACCEPTED || it.status == QuoteStatus.BOOKED }
            }

        override suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote> {
            return quotesFlow.value.filter { quote ->
                (quote.status == QuoteStatus.ACCEPTED || quote.status == QuoteStatus.BOOKED) &&
                    (quote.acceptedAt ?: quote.updatedAt) in periodStart..periodEnd
            }
        }

        override suspend fun saveQuote(quote: Quote, agentName: String): Result<Quote> = Result.Success(quote)

        override suspend fun cloneQuote(quoteId: String, markupPercent: BigDecimal): Result<Quote> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun restoreVersion(quoteId: String, versionNumber: Int): Result<Quote> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun acceptQuote(quoteId: String): Result<Unit> = Result.Success(Unit)

        override suspend fun expireQuote(quoteId: String): Result<Unit> {
            return Result.Error(UnsupportedOperationException())
        }

        override suspend fun deleteQuote(quoteId: String): Result<Unit> = Result.Success(Unit)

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
