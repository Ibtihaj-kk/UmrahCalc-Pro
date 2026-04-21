package com.umrahcalc.pro.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.repository.QuoteRepository
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class CalendarCity {
    TRAVEL,
    MAKKAH,
    MADINAH
}

data class CalendarEvent(
    val id: String,
    val customerName: String,
    val city: CalendarCity,
    val checkInDate: Long,
    val checkOutDate: Long,
    val hotelName: String,
    val nights: Int
)

class CalendarViewModel(
    private val quoteRepository: QuoteRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _allEvents = MutableStateFlow<List<CalendarEvent>>(emptyList())

    private val _eventsByMonth = MutableStateFlow<Map<YearMonth, List<CalendarEvent>>>(emptyMap())
    val eventsByMonth: StateFlow<Map<YearMonth, List<CalendarEvent>>> = _eventsByMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow<Long?>(null)
    val selectedDate: StateFlow<Long?> = _selectedDate.asStateFlow()

    private val _eventsForSelectedDate = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val eventsForSelectedDate: StateFlow<List<CalendarEvent>> = _eventsForSelectedDate.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentMonth = MutableStateFlow(YearMonth.now(ZoneOffset.UTC))
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var loadEventsJob: Job? = null

    init {
        loadEvents()
    }

    fun loadEvents() {
        loadEventsJob?.cancel()
        loadEventsJob = viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                quoteRepository.getAcceptedQuotes().collect { quotes ->
                    val generatedEvents = quotes.flatMap(::generateEvents)
                    _allEvents.value = generatedEvents
                    _eventsByMonth.value = generatedEvents.flatMap { event ->
                        event.monthsCovered().map { month -> month to event }
                    }.groupBy(
                        keySelector = { it.first },
                        valueTransform = { it.second }
                    )
                    refreshSelectedDateEvents()
                    _isLoading.value = false
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _errorMessage.value = exception.message ?: "Failed to load calendar events"
                _isLoading.value = false
            }
        }
    }

    fun selectDate(timestamp: Long) {
        _selectedDate.value = timestamp.takeIf { it >= 0L }
        refreshSelectedDateEvents()
    }

    fun clearSelectedDate() {
        _selectedDate.value = null
        _eventsForSelectedDate.value = emptyList()
    }

    fun goToPreviousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun goToNextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun goToToday() {
        val today = LocalDate.now(ZoneOffset.UTC)
        _currentMonth.value = YearMonth.from(today)
        selectDate(
            today.atStartOfDay()
                .toInstant(ZoneOffset.UTC)
                .toEpochMilli()
        )
    }

    fun eventsForMonth(month: YearMonth): List<CalendarEvent> {
        return _eventsByMonth.value[month].orEmpty()
    }

    private fun refreshSelectedDateEvents() {
        val selected = _selectedDate.value ?: run {
            _eventsForSelectedDate.value = emptyList()
            return
        }
        _eventsForSelectedDate.value = _allEvents.value
            .filter { event -> selected in event.checkInDate..event.checkOutDate }
            .sortedBy { it.checkInDate }
    }

    fun generateEvents(quote: Quote): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        val departureDate = Instant.ofEpochMilli(quote.dates.departureDate)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
        val arrivalDate = Instant.ofEpochMilli(quote.dates.arrivalDate)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
        val totalMakkahNights = quote.hotelsMakkah.sumOf { it.nights }
        val totalMadinahNights = quote.hotelsMadinah.sumOf { it.nights }

        if (departureDate.isBefore(arrivalDate)) {
            events += CalendarEvent(
                id = quote.id,
                customerName = quote.customer.name,
                city = CalendarCity.TRAVEL,
                checkInDate = departureDate.toUtcMillis(),
                checkOutDate = arrivalDate.toUtcMillis(),
                hotelName = "Journey",
                nights = java.time.temporal.ChronoUnit.DAYS.between(departureDate, arrivalDate).toInt()
            )
        }

        val makkahCheckIn = arrivalDate
        val makkahCheckOut = makkahCheckIn.plusDays(totalMakkahNights.toLong())

        if (totalMakkahNights > 0) {
            events += CalendarEvent(
                id = quote.id,
                customerName = quote.customer.name,
                city = CalendarCity.MAKKAH,
                checkInDate = makkahCheckIn.toUtcMillis(),
                checkOutDate = makkahCheckOut.toUtcMillis(),
                hotelName = if (quote.hotelsMakkah.size == 1) "Makkah Hotel" else "Multiple Hotels",
                nights = totalMakkahNights
            )
        }

        val madinahCheckIn = makkahCheckOut
        val madinahCheckOut = madinahCheckIn.plusDays(totalMadinahNights.toLong())
        if (totalMadinahNights > 0) {
            events += CalendarEvent(
                id = quote.id,
                customerName = quote.customer.name,
                city = CalendarCity.MADINAH,
                checkInDate = madinahCheckIn.toUtcMillis(),
                checkOutDate = madinahCheckOut.toUtcMillis(),
                hotelName = if (quote.hotelsMadinah.size == 1) "Madinah Hotel" else "Multiple Hotels",
                nights = totalMadinahNights
            )
        }

        return events
    }

    private fun LocalDate.toUtcMillis(): Long = atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()

    private fun CalendarEvent.monthsCovered(): List<YearMonth> {
        val months = mutableListOf<YearMonth>()
        var monthCursor = YearMonth.from(Instant.ofEpochMilli(checkInDate).atZone(ZoneOffset.UTC))
        val endMonth = YearMonth.from(Instant.ofEpochMilli(checkOutDate).atZone(ZoneOffset.UTC))
        while (!monthCursor.isAfter(endMonth)) {
            months += monthCursor
            monthCursor = monthCursor.plusMonths(1)
        }
        return months
    }
}
