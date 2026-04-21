package com.umrahcalc.pro.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.QuoteStatus
import com.umrahcalc.pro.data.repository.QuoteRepository
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class QuotesListViewModel(
    private val quoteRepository: QuoteRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _quotes = MutableStateFlow<List<Quote>>(emptyList())
    val quotes: StateFlow<List<Quote>> = _quotes.asStateFlow()

    private val _filteredQuotes = MutableStateFlow<List<Quote>>(emptyList())
    val filteredQuotes: StateFlow<List<Quote>> = _filteredQuotes.asStateFlow()

    private val _selectedStatus = MutableStateFlow<QuoteStatus?>(null)
    val selectedStatus: StateFlow<QuoteStatus?> = _selectedStatus.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _showDeleteConfirmation = MutableStateFlow(false)
    val showDeleteConfirmation: StateFlow<Boolean> = _showDeleteConfirmation.asStateFlow()

    private val _quoteToDelete = MutableStateFlow<Quote?>(null)
    val quoteToDelete: StateFlow<Quote?> = _quoteToDelete.asStateFlow()

    private val debouncedSearchQuery = MutableStateFlow("")
    private var loadQuotesJob: Job? = null

    init {
        observeSearch()
        loadQuotes()
    }

    fun loadQuotes() {
        loadQuotesJob?.cancel()
        loadQuotesJob = viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                quoteRepository.getAllQuotes().collect { allQuotes ->
                    _quotes.value = allQuotes.sortedByDescending { it.createdAt }
                    applyFilters()
                    _isLoading.value = false
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _errorMessage.value = exception.message ?: "Failed to load quotes"
                _isLoading.value = false
            }
        }
    }

    fun filterByStatus(status: QuoteStatus?) {
        _selectedStatus.value = status
        applyFilters()
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun requestDelete(quote: Quote) {
        _quoteToDelete.value = quote
        _showDeleteConfirmation.value = true
    }

    fun deleteQuote(quote: Quote) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = quoteRepository.deleteQuote(quote.id)) {
                is Result.Success -> {
                    _successMessage.value = "Quote deleted successfully"
                    _quoteToDelete.value = null
                    _showDeleteConfirmation.value = false
                    loadQuotes()
                }

                is Result.Error -> {
                    _errorMessage.value = result.exception.message ?: "Failed to delete quote"
                }
            }
            _isLoading.value = false
        }
    }

    fun confirmDelete() {
        _quoteToDelete.value?.let(::deleteQuote)
    }

    fun cancelDelete() {
        _quoteToDelete.value = null
        _showDeleteConfirmation.value = false
    }

    fun acceptQuote(quote: Quote) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = quoteRepository.acceptQuote(quote.id)) {
                is Result.Success -> {
                    _successMessage.value = "Quote accepted successfully"
                    loadQuotes()
                }

                is Result.Error -> {
                    _errorMessage.value = result.exception.message ?: "Failed to accept quote"
                }
            }
            _isLoading.value = false
        }
    }

    fun getExpiringQuotes(days: Int = 3): List<Quote> {
        val now = System.currentTimeMillis()
        val cutoff = now + (days.coerceAtLeast(0) * MILLIS_PER_DAY)
        return _quotes.value.filter { quote ->
            quote.status == QuoteStatus.SENT &&
                quote.expiryDate != null &&
                quote.expiryDate in now..cutoff
        }.sortedByDescending { it.createdAt }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun daysUntilExpiry(quote: Quote): Int? {
        val expiryDate = quote.expiryDate ?: return null
        if (quote.status != QuoteStatus.SENT) return null
        val nowDate = Instant.ofEpochMilli(System.currentTimeMillis()).atZone(ZoneOffset.UTC).toLocalDate()
        val expiryLocalDate = Instant.ofEpochMilli(expiryDate).atZone(ZoneOffset.UTC).toLocalDate()
        val days = ChronoUnit.DAYS.between(nowDate, expiryLocalDate).toInt()
        return if (days in 0..3) days else null
    }

    private fun observeSearch() {
        viewModelScope.launch(ioDispatcher) {
            _searchQuery
                .debounce(500)
                .collect { query ->
                    debouncedSearchQuery.value = query
                    applyFilters()
                }
        }
    }

    private fun applyFilters() {
        val status = _selectedStatus.value
        val query = debouncedSearchQuery.value.trim()

        _filteredQuotes.value = _quotes.value
            .asSequence()
            .filter { quote -> status == null || quote.status == status }
            .filter { quote ->
                query.isBlank() || quote.customer.name.contains(query, ignoreCase = true)
            }
            .sortedByDescending { it.createdAt }
            .toList()
    }

    private companion object {
        private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
    }
}
