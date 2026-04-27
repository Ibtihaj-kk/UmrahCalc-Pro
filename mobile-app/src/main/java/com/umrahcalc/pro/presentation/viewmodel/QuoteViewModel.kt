package com.umrahcalc.pro.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.CalculatedCosts
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.TransportLineItem
import com.umrahcalc.pro.data.model.TransportType
import com.umrahcalc.pro.data.model.TravelDates
import com.umrahcalc.pro.data.repository.CloudSyncManager
import com.umrahcalc.pro.data.repository.QuoteRepository
import com.umrahcalc.pro.domain.QuoteCalculator
import com.umrahcalc.pro.domain.QuoteFactory
import com.umrahcalc.pro.domain.QuoteValidator
import com.umrahcalc.pro.domain.ValidationError
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class TransportItemUi(
    val id: String = UUID.randomUUID().toString(),
    val type: TransportType,
    val cost: BigDecimal?,
    val costPerPax: BigDecimal?,
    val paxCount: Int?
)

class QuoteViewModel(
    private val quoteRepository: QuoteRepository,
    private val quoteCalculator: QuoteCalculator,
    private val quoteValidator: QuoteValidator,
    private val quoteFactory: QuoteFactory,
    private val cloudSyncManager: CloudSyncManager,
    private val userRepository: com.umrahcalc.pro.data.repository.UserRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val initialQuote = quoteFactory.createEmptyQuote()

    private val _currentQuote = MutableStateFlow(initialQuote)
    val currentQuote: StateFlow<Quote> = _currentQuote.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _validationErrors = MutableStateFlow<List<ValidationError>>(emptyList())
    val validationErrors: StateFlow<List<ValidationError>> = _validationErrors.asStateFlow()

    private val _calculatedCosts = MutableStateFlow<CalculatedCosts?>(initialQuote.calculatedCosts)
    val calculatedCosts: StateFlow<CalculatedCosts?> = _calculatedCosts.asStateFlow()

    private val _transportItems = MutableStateFlow(initialQuote.transports.map { it.toTransportItemUi(initialQuote.pax) })
    val transportItems: StateFlow<List<TransportItemUi>> = _transportItems.asStateFlow()

    private val _showPaywall = MutableStateFlow(false)
    val showPaywall: StateFlow<Boolean> = _showPaywall.asStateFlow()

    fun dismissPaywall() {
        _showPaywall.value = false
    }

    fun loadQuote(quoteId: String) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            clearMessages()
            try {
                val quote = quoteRepository.getQuote(quoteId).first()
                if (quote == null) {
                    _errorMessage.value = "Quote not found"
                } else {
                    _validationErrors.value = emptyList()
                    val preparedQuote = ensureMinimumSections(quote)
                    recalculate(
                        quote = preparedQuote,
                        transportUiItems = preparedQuote.transports.map { it.toTransportItemUi(preparedQuote.pax) }
                    )
                }
            } catch (exception: Exception) {
                _errorMessage.value = exception.message ?: "Failed to load quote"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createNewQuote() {
        viewModelScope.launch(ioDispatcher) {
            clearMessages()
            _validationErrors.value = emptyList()
            val quote = ensureMinimumSections(quoteFactory.createEmptyQuote())
            recalculate(
                quote = quote,
                transportUiItems = quote.transports.map { it.toTransportItemUi(quote.pax) }
            )
        }
    }

    fun updateCustomerField(field: String, value: String) {
        updateQuote { quote ->
            val customer = when (field) {
                "name" -> quote.customer.copy(name = value)
                "phone" -> quote.customer.copy(phone = value.ifBlank { null })
                "email" -> quote.customer.copy(email = value.ifBlank { null })
                "notes" -> quote.customer.copy(notes = value.ifBlank { null })
                else -> quote.customer
            }
            quote.copy(
                customer = customer,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun updateDates(departure: Long, arrival: Long) {
        updateQuote { quote ->
            quote.copy(
                dates = TravelDates(
                    departureDate = departure,
                    arrivalDate = arrival
                ),
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun updateHotelMakkah(index: Int, field: String, value: String) {
        updateQuote { quote ->
            if (index !in quote.hotelsMakkah.indices) {
                quote
            } else {
                val updatedHotels = quote.hotelsMakkah.toMutableList()
                val hotel = updatedHotels[index]
                val updatedHotel = when (field) {
                    "nights" -> hotel.copy(nights = value.toIntOrNull() ?: 0)
                    "rooms" -> hotel.copy(rooms = value.toIntOrNull() ?: 0)
                    "ratePerNight" -> hotel.copy(ratePerNight = value.toDecimal())
                    else -> hotel
                }
                updatedHotels[index] = updatedHotel
                quote.copy(
                    hotelsMakkah = updatedHotels,
                    updatedAt = System.currentTimeMillis()
                )
            }
        }
    }

    fun addHotelMakkah() {
        updateQuote { quote ->
            quote.copy(
                hotelsMakkah = quote.hotelsMakkah + emptyHotelLineItem(rooms = quote.hotelsMakkah.size + 1),
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun removeHotelMakkah(index: Int) {
        updateQuote { quote ->
            if (index !in quote.hotelsMakkah.indices) {
                quote
            } else if (quote.hotelsMakkah.size <= 1) {
                quote
            } else {
                quote.copy(
                    hotelsMakkah = quote.hotelsMakkah.filterIndexed { currentIndex, _ -> currentIndex != index },
                    updatedAt = System.currentTimeMillis()
                )
            }
        }
    }

    fun updateHotelMadinah(index: Int, field: String, value: String) {
        updateQuote { quote ->
            if (index !in quote.hotelsMadinah.indices) {
                quote
            } else {
                val updatedHotels = quote.hotelsMadinah.toMutableList()
                val hotel = updatedHotels[index]
                val updatedHotel = when (field) {
                    "nights" -> hotel.copy(nights = value.toIntOrNull() ?: 0)
                    "rooms" -> hotel.copy(rooms = value.toIntOrNull() ?: 0)
                    "ratePerNight" -> hotel.copy(ratePerNight = value.toDecimal())
                    else -> hotel
                }
                updatedHotels[index] = updatedHotel
                quote.copy(
                    hotelsMadinah = updatedHotels,
                    updatedAt = System.currentTimeMillis()
                )
            }
        }
    }

    fun addHotelMadinah() {
        updateQuote { quote ->
            quote.copy(
                hotelsMadinah = quote.hotelsMadinah + emptyHotelLineItem(rooms = quote.hotelsMadinah.size + 1),
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun removeHotelMadinah(index: Int) {
        updateQuote { quote ->
            if (index !in quote.hotelsMadinah.indices) {
                quote
            } else if (quote.hotelsMadinah.size <= 1) {
                quote
            } else {
                quote.copy(
                    hotelsMadinah = quote.hotelsMadinah.filterIndexed { currentIndex, _ -> currentIndex != index },
                    updatedAt = System.currentTimeMillis()
                )
            }
        }
    }

    fun addTransport() {
        updateTransportItems { items ->
            items + defaultTransportItemUi()
        }
    }

    fun updateTransportType(index: Int, type: TransportType) {
        updateTransportItems { items ->
            items.replaceItem(index) { transport ->
                when (type) {
                    TransportType.PRIVATE_FIXED -> transport.copy(
                        type = type,
                        cost = transport.cost ?: transport.costPerPax ?: BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE),
                        costPerPax = null,
                        paxCount = null
                    )

                    TransportType.SHARED_PER_PERSON -> transport.copy(
                        type = type,
                        cost = null,
                        costPerPax = transport.costPerPax ?: transport.cost ?: BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE),
                        paxCount = currentQuote.value.pax.coerceAtLeast(1)
                    )
                }
            }
        }
    }

    fun updateTransportCost(index: Int, cost: String) {
        updateTransportItems { items ->
            items.replaceItem(index) { transport ->
                transport.copy(cost = cost.toDecimal())
            }
        }
    }

    fun updateTransportCostPerPax(index: Int, costPerPax: String) {
        updateTransportItems { items ->
            items.replaceItem(index) { transport ->
                transport.copy(costPerPax = costPerPax.toDecimal())
            }
        }
    }

    fun updateTransportPaxCount(index: Int, paxCount: String) {
        updateTransportItems { items ->
            items.replaceItem(index) { transport ->
                transport.copy(paxCount = paxCount.toIntOrNull()?.coerceAtLeast(0) ?: 0)
            }
        }
    }

    fun removeTransport(index: Int) {
        updateTransportItems { items ->
            if (index !in items.indices || items.size <= 1) {
                items
            } else {
                items.filterIndexed { currentIndex, _ -> currentIndex != index }
            }
        }
    }

    fun updateTicket(value: String) {
        updateQuote { quote ->
            quote.copy(
                ticketPkr = value.toDecimal(),
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun updateVisa(value: String) {
        updateQuote { quote ->
            quote.copy(
                visaSar = value.toDecimal(),
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun updateZiyarat(value: String) {
        updateQuote { quote ->
            quote.copy(
                ziyaratSar = value.toDecimal(),
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun updateMargin(type: MarginType, value: String) {
        updateQuote { quote ->
            quote.copy(
                agentMarginType = type,
                agentMarginValue = value.toDecimal(),
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun updatePax(value: String) {
        updateQuote { quote ->
            val pax = value.toIntOrNull() ?: 0
            quote.copy(
                pax = pax,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun updateSarRate(value: String) {
        updateQuote { quote ->
            quote.copy(
                sarRate = value.toDecimal(),
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun saveQuote() {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            clearMessages()
            try {
                val user = userRepository.getCurrentUser().first()
                if (user != null && user.subscriptionStatus != "active" && user.subscriptionStatus != "trial") {
                    _showPaywall.value = true
                    _isLoading.value = false
                    return@launch
                }

                val quoteToSave = buildNormalizedQuote(_currentQuote.value, _transportItems.value)
                val errors = quoteValidator.validate(quoteToSave)
                _validationErrors.value = errors

                if (errors.isNotEmpty()) {
                    _errorMessage.value = "Please fix validation errors"
                    return@launch
                }

                val quoteWithCalculatedCosts = quoteToSave.copy(
                    calculatedCosts = _calculatedCosts.value ?: quoteToSave.calculatedCosts
                )

                when (val result = quoteRepository.saveQuote(quoteWithCalculatedCosts, DEFAULT_AGENT_NAME)) {
                    is Result.Success -> {
                        _validationErrors.value = emptyList()
                        recalculate(result.data)
                        _successMessage.value = "Quote saved successfully"
                    }

                    is Result.Error -> {
                        _errorMessage.value = result.exception.message ?: "Failed to save quote"
                    }
                }
            } catch (exception: Exception) {
                _errorMessage.value = exception.message ?: "Failed to save quote"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    private fun updateQuote(transform: (Quote) -> Quote) {
        viewModelScope.launch(ioDispatcher) {
            clearMessages()
            val updatedQuote = transform(_currentQuote.value)
            recalculate(updatedQuote, _transportItems.value)
        }
    }

    private fun updateTransportItems(transform: (List<TransportItemUi>) -> List<TransportItemUi>) {
        viewModelScope.launch(ioDispatcher) {
            clearMessages()
            val updatedTransportItems = transform(_transportItems.value)
            recalculate(
                quote = _currentQuote.value.copy(updatedAt = System.currentTimeMillis()),
                transportUiItems = updatedTransportItems
            )
        }
    }

    private fun recalculate(
        quote: Quote,
        transportUiItems: List<TransportItemUi> = _transportItems.value
    ) {
        val normalizedQuote = buildNormalizedQuote(quote, transportUiItems)
        try {
            val costs = quoteCalculator.calculateFinalQuote(
                quoteWithoutCosts = normalizedQuote,
                pax = normalizedQuote.pax,
                sarRate = normalizedQuote.sarRate,
                marginType = normalizedQuote.agentMarginType,
                marginValue = normalizedQuote.agentMarginValue
            )
            val quoteWithCosts = normalizedQuote.copy(calculatedCosts = costs)
            _currentQuote.value = quoteWithCosts
            _transportItems.value = normalizedQuote.transports.map { it.toTransportItemUi(normalizedQuote.pax) }
            _calculatedCosts.value = costs
            refreshValidationErrors(quoteWithCosts)
        } catch (exception: Exception) {
            _currentQuote.value = normalizedQuote
            _transportItems.value = normalizedQuote.transports.map { it.toTransportItemUi(normalizedQuote.pax) }
            _calculatedCosts.value = null
            refreshValidationErrors(normalizedQuote)
        }
    }

    private fun buildNormalizedQuote(
        quote: Quote,
        transportUiItems: List<TransportItemUi>
    ): Quote {
        val preparedQuote = ensureMinimumSections(quote)
        val normalizedMakkah = preparedQuote.hotelsMakkah.map(::normalizeHotelLineItem)
        val normalizedMadinah = preparedQuote.hotelsMadinah.map(::normalizeHotelLineItem)
        val normalizedTransports = transportUiItems
            .ifEmpty { listOf(defaultTransportItemUi()) }
            .map(::normalizeTransport)
        return preparedQuote.copy(
            hotelsMakkah = normalizedMakkah,
            hotelsMadinah = normalizedMadinah,
            transports = normalizedTransports
        )
    }

    private fun normalizeHotelLineItem(item: HotelLineItem): HotelLineItem {
        return item.copy(
            totalCost = item.ratePerNight
                .multiply(item.nights.toBigDecimal())
                .multiply(item.rooms.toBigDecimal())
                .setScale(MONEY_SCALE, ROUNDING_MODE)
        )
    }

    private fun refreshValidationErrors(quote: Quote) {
        if (_validationErrors.value.isNotEmpty()) {
            _validationErrors.value = quoteValidator.validate(quote)
        }
    }

    private fun emptyHotelLineItem(rooms: Int): HotelLineItem {
        return HotelLineItem(
            nights = 0,
            rooms = rooms,
            ratePerNight = BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE),
            totalCost = BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE)
        )
    }

    private fun defaultTransportItemUi(): TransportItemUi {
        return TransportItemUi(
            type = TransportType.PRIVATE_FIXED,
            cost = BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE),
            costPerPax = null,
            paxCount = null
        )
    }

    private fun normalizeTransport(item: TransportItemUi): TransportLineItem {
        return when (item.type) {
            TransportType.PRIVATE_FIXED -> {
                val cost = (item.cost ?: BigDecimal.ZERO).setScale(MONEY_SCALE, ROUNDING_MODE)
                TransportLineItem(
                    type = TransportType.PRIVATE_FIXED,
                    cost = cost,
                    costPerPax = null,
                    totalCost = cost
                )
            }

            TransportType.SHARED_PER_PERSON -> {
                val perPax = (item.costPerPax ?: BigDecimal.ZERO).setScale(MONEY_SCALE, ROUNDING_MODE)
                val paxCount = (item.paxCount ?: 0).coerceAtLeast(0)
                TransportLineItem(
                    type = TransportType.SHARED_PER_PERSON,
                    cost = perPax,
                    costPerPax = perPax,
                    totalCost = perPax.multiply(paxCount.toBigDecimal()).setScale(MONEY_SCALE, ROUNDING_MODE)
                )
            }
        }
    }

    private fun TransportLineItem.toTransportItemUi(defaultPax: Int): TransportItemUi {
        return when (type) {
            TransportType.PRIVATE_FIXED -> TransportItemUi(
                type = type,
                cost = cost.setScale(MONEY_SCALE, ROUNDING_MODE),
                costPerPax = null,
                paxCount = null
            )

            TransportType.SHARED_PER_PERSON -> {
                val perPax = (costPerPax ?: cost).setScale(MONEY_SCALE, ROUNDING_MODE)
                val calculatedPax = if (perPax > BigDecimal.ZERO) {
                    totalCost.divide(perPax, 0, ROUNDING_MODE).toInt()
                } else {
                    defaultPax.coerceAtLeast(1)
                }
                TransportItemUi(
                    type = type,
                    cost = null,
                    costPerPax = perPax,
                    paxCount = calculatedPax.coerceAtLeast(1)
                )
            }
        }
    }

    private fun ensureMinimumSections(quote: Quote): Quote {
        return quote.copy(
            hotelsMakkah = quote.hotelsMakkah.ifEmpty { listOf(emptyHotelLineItem(rooms = 1)) },
            hotelsMadinah = quote.hotelsMadinah.ifEmpty { listOf(emptyHotelLineItem(rooms = 1)) },
            transports = quote.transports.ifEmpty {
                listOf(
                    TransportLineItem(
                        type = TransportType.PRIVATE_FIXED,
                        cost = BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE),
                        costPerPax = null,
                        totalCost = BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE)
                    )
                )
            }
        )
    }

    private fun List<TransportItemUi>.replaceItem(
        index: Int,
        transform: (TransportItemUi) -> TransportItemUi
    ): List<TransportItemUi> {
        if (index !in indices) return this
        return mapIndexed { currentIndex, item ->
            if (currentIndex == index) transform(item) else item
        }
    }

    private fun String.toDecimal(): BigDecimal {
        return toBigDecimalOrNull()?.setScale(MONEY_SCALE, ROUNDING_MODE)
            ?: BigDecimal.ZERO.setScale(MONEY_SCALE, ROUNDING_MODE)
    }

    private companion object {
        private const val DEFAULT_AGENT_NAME = "agent"
        private const val MONEY_SCALE = 2
        private val ROUNDING_MODE = RoundingMode.HALF_UP
    }
}
