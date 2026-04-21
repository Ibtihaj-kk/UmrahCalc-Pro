package com.umrahcalc.pro.data.repository

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.local.UmrahCalcDatabase
import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.CustomerDetails
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.model.TransportLineItem
import com.umrahcalc.pro.data.model.TransportType
import com.umrahcalc.pro.data.model.TravelDates
import java.math.BigDecimal
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class QuoteRepositoryImplTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var database: UmrahCalcDatabase
    private lateinit var repository: QuoteRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, UmrahCalcDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = QuoteRepositoryImpl(
            database = database,
            quotesDao = database.quotesDao(),
            quoteSnapshotsDao = database.quoteSnapshotsDao(),
            calendarEventsDao = database.calendarEventsDao(),
            auditLogsDao = database.auditLogsDao(),
            templatesDao = database.templatesDao()
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        database.close()
    }

    @Test
    fun saveQuoteCreatesSnapshotWhenDataChanges() = runTest(testDispatcher) {
        val original = buildQuote()
        val savedQuote = repository.saveQuote(original, "agent").successData()

        repository.saveQuote(savedQuote.copy(pax = 4), "agent").successData()

        val history = repository.getQuoteHistory(savedQuote.id).first()
        assertEquals(2, history.size)
        assertEquals(2, history.first().versionNumber)
    }

    @Test
    fun saveQuoteDoesNotCreateSnapshotWhenIdentical() = runTest(testDispatcher) {
        val original = buildQuote()
        val savedQuote = repository.saveQuote(original, "agent").successData()

        repository.saveQuote(savedQuote.copy(), "agent").successData()

        val history = repository.getQuoteHistory(savedQuote.id).first()
        assertEquals(1, history.size)
        assertEquals(1, history.first().versionNumber)
    }

    @Test
    fun cloneQuoteCreatesNewQuoteWithParentQuoteId() = runTest(testDispatcher) {
        val original = repository.saveQuote(buildQuote(), "agent").successData()

        val clonedQuote = repository.cloneQuote(original.id, BigDecimal("12.5")).successData()

        assertNotEquals(original.id, clonedQuote.id)
        assertEquals(original.id, clonedQuote.parentQuoteId)
        assertEquals(QuoteStatus.DRAFT, clonedQuote.status)
        assertEquals(MarginType.PERCENTAGE, clonedQuote.agentMarginType)
        assertEquals(BigDecimal("12.5"), clonedQuote.agentMarginValue)
    }

    @Test
    fun acceptQuoteCreatesCalendarEvent() = runTest(testDispatcher) {
        val savedQuote = repository.saveQuote(buildQuote(), "agent").successData()

        repository.acceptQuote(savedQuote.id).successUnit()

        val events = database.calendarEventsDao().getEventsByDateRange(0L, Long.MAX_VALUE).first()
        assertEquals(1, events.size)
        assertEquals(savedQuote.id, events.first().quoteId)
        assertEquals(savedQuote.customer.name, events.first().customerName)
    }

    @Test
    fun restoreVersionLoadsCorrectSnapshotData() = runTest(testDispatcher) {
        val original = repository.saveQuote(buildQuote(), "agent").successData()
        val edited = repository.saveQuote(
            original.copy(
                pax = 6,
                customer = original.customer.copy(name = "Edited Customer")
            ),
            "agent"
        ).successData()

        assertEquals(2, edited.versionNumber)

        repository.restoreVersion(original.id, 1).successData()

        val restored = repository.getQuote(original.id).first()
        assertNotNull(restored)
        assertEquals(original.pax, restored.pax)
        assertEquals(original.customer.name, restored.customer.name)
    }

    private fun buildQuote(): Quote {
        val now = System.currentTimeMillis()
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = QuoteStatus.DRAFT,
            expiryDate = now + 3 * 24 * 60 * 60 * 1000L,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = BigDecimal("15.0"),
            customer = CustomerDetails(
                name = "Ahmed Khan",
                phone = "03001234567",
                email = "ahmed@example.com",
                notes = "VIP"
            ),
            pax = 2,
            sarRate = BigDecimal("75.25"),
            dates = TravelDates(
                departureDate = now + 10 * 24 * 60 * 60 * 1000L,
                arrivalDate = now + 20 * 24 * 60 * 60 * 1000L
            ),
            hotelsMakkah = listOf(
                HotelLineItem(
                    nights = 5,
                    rooms = 1,
                    ratePerNight = BigDecimal("220"),
                    totalCost = BigDecimal("1100")
                )
            ),
            hotelsMadinah = listOf(
                HotelLineItem(
                    nights = 4,
                    rooms = 1,
                    ratePerNight = BigDecimal("180"),
                    totalCost = BigDecimal("720")
                )
            ),
            transports = listOf(
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = BigDecimal("500"),
                    costPerPax = null,
                    totalCost = BigDecimal("500")
                )
            ),
            ticketPkr = BigDecimal("180000"),
            visaSar = BigDecimal("450"),
            ziyaratSar = BigDecimal("300"),
            calculatedCosts = CalculatedCosts(
                totalSar = BigDecimal("3070"),
                totalPkr = BigDecimal("410000"),
                perPersonPkr = BigDecimal("205000"),
                agentFinalPricePkr = BigDecimal("471500")
            ),
            createdAt = now,
            updatedAt = now,
            acceptedAt = null
        )
    }

    private fun <T> Result<T>.successData(): T {
        return when (this) {
            is Result.Success -> this.data
            is Result.Error -> throw this.exception
        }
    }

    private fun Result<Unit>.successUnit() {
        when (this) {
            is Result.Success -> Unit
            is Result.Error -> throw this.exception
        }
    }
}
