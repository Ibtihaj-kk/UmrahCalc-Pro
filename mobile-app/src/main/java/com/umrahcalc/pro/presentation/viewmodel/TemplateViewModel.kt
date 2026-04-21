package com.umrahcalc.pro.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.umrahcalc.pro.data.common.Result
import com.umrahcalc.pro.data.model.HotelLineItem
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.repository.QuoteRepository
import com.umrahcalc.pro.data.serialization.BigDecimalSerializer
import com.umrahcalc.pro.domain.QuoteFactory
import java.math.BigDecimal
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual

class TemplateViewModel(
    private val quoteRepository: QuoteRepository,
    private val quoteFactory: QuoteFactory,
    private val ioDispatcher: kotlinx.coroutines.CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        serializersModule = SerializersModule {
            contextual(BigDecimal::class, BigDecimalSerializer)
        }
    }

    private val _templates = MutableStateFlow<List<Template>>(emptyList())
    val templates: StateFlow<List<Template>> = _templates.asStateFlow()

    private val _showSaveDialog = MutableStateFlow(false)
    val showSaveDialog: StateFlow<Boolean> = _showSaveDialog.asStateFlow()

    private val _showApplyDialog = MutableStateFlow(false)
    val showApplyDialog: StateFlow<Boolean> = _showApplyDialog.asStateFlow()

    private val _selectedTemplate = MutableStateFlow<Template?>(null)
    val selectedTemplate: StateFlow<Template?> = _selectedTemplate.asStateFlow()

    private val _templateName = MutableStateFlow("")
    val templateName: StateFlow<String> = _templateName.asStateFlow()

    private val _variableFieldsState = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val variableFieldsState: StateFlow<Map<String, Boolean>> = _variableFieldsState.asStateFlow()

    private val _variableValues = MutableStateFlow<Map<String, String>>(emptyMap())
    val variableValues: StateFlow<Map<String, String>> = _variableValues.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _appliedQuoteId = MutableStateFlow<String?>(null)
    val appliedQuoteId: StateFlow<String?> = _appliedQuoteId.asStateFlow()

    private val _pendingQuote = MutableStateFlow<Quote?>(null)
    val pendingQuote: StateFlow<Quote?> = _pendingQuote.asStateFlow()

    private var loadTemplatesJob: Job? = null

    init {
        loadTemplates()
    }

    fun loadTemplates() {
        loadTemplatesJob?.cancel()
        loadTemplatesJob = viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                quoteRepository.getAllTemplates().collect { allTemplates ->
                    _templates.value = allTemplates
                    _isLoading.value = false
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _errorMessage.value = exception.message ?: "Failed to load templates"
                _isLoading.value = false
            }
        }
    }

    fun openSaveDialog(quote: Quote) {
        _pendingQuote.value = quote
        _templateName.value = quote.customer.name.ifBlank { "Standard Umrah Template" }
        _variableFieldsState.value = detectVariableFields(quote)
        _showSaveDialog.value = true
    }

    fun showSaveDialog(quote: Quote) = openSaveDialog(quote)

    fun closeSaveDialog() {
        _showSaveDialog.value = false
        _pendingQuote.value = null
        _templateName.value = ""
        _variableFieldsState.value = emptyMap()
    }

    fun dismissSaveDialog() = closeSaveDialog()

    fun updateTemplateName(name: String) {
        _templateName.value = name
    }

    fun toggleVariableField(field: String) {
        _variableFieldsState.value = _variableFieldsState.value.toMutableMap().apply {
            put(field, !(get(field) ?: false))
        }
    }

    fun saveCurrentQuoteAsTemplate(
        quote: Quote,
        name: String,
        variableFields: List<String>
    ) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            val timestamp = System.currentTimeMillis()
            val template = Template(
                id = UUID.randomUUID().toString(),
                name = name.ifBlank { "Untitled Template" },
                templateData = json.encodeToString(Quote.serializer(), quote),
                variableFields = json.encodeToString(ListSerializer(String.serializer()), variableFields),
                createdAt = timestamp,
                updatedAt = timestamp
            )
            when (val result = quoteRepository.saveTemplate(template)) {
                is Result.Success -> {
                    _successMessage.value = "Template saved successfully"
                    closeSaveDialog()
                }

                is Result.Error -> {
                    _errorMessage.value = result.exception.message ?: "Failed to save template"
                }
            }
            _isLoading.value = false
        }
    }

    fun saveCurrentQuoteAsTemplate() {
        val quote = _pendingQuote.value ?: return
        saveCurrentQuoteAsTemplate(
            quote = quote,
            name = _templateName.value,
            variableFields = selectedVariableFields()
        )
    }

    fun prepareApplyTemplate(templateId: String) {
        viewModelScope.launch(ioDispatcher) {
            when (val result = quoteRepository.getTemplateById(templateId)) {
                is Result.Success -> openApplyDialog(result.data)
                is Result.Error -> _errorMessage.value = result.exception.message ?: "Failed to load template"
            }
        }
    }

    fun openApplyDialog(template: Template) {
        _selectedTemplate.value = template
        _showApplyDialog.value = true
        _variableValues.value = buildDefaultVariableValues(template)
    }

    fun closeApplyDialog() {
        _showApplyDialog.value = false
        _selectedTemplate.value = null
        _variableValues.value = emptyMap()
    }

    fun dismissApplyDialog() = closeApplyDialog()

    fun updateVariableValue(fieldPath: String, value: String) {
        _variableValues.value = _variableValues.value.toMutableMap().apply {
            put(fieldPath, value)
        }
    }

    fun applyTemplate(templateId: String, variables: Map<String, Any?>) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            when (val templateResult = quoteRepository.getTemplateById(templateId)) {
                is Result.Success -> {
                    val quote = quoteFactory.createFromTemplate(templateResult.data, variables)
                    when (val savedQuoteResult = quoteRepository.saveQuote(quote, "template")) {
                        is Result.Success -> {
                            _appliedQuoteId.value = savedQuoteResult.data.id
                            _successMessage.value = "Template applied successfully"
                            closeApplyDialog()
                        }

                        is Result.Error -> {
                            _errorMessage.value = savedQuoteResult.exception.message ?: "Failed to create quote from template"
                        }
                    }
                }

                is Result.Error -> {
                    _errorMessage.value = templateResult.exception.message ?: "Failed to load template"
                }
            }
            _isLoading.value = false
        }
    }

    fun applySelectedTemplate() {
        val template = _selectedTemplate.value ?: return
        applyTemplate(
            templateId = template.id,
            variables = _variableValues.value
                .filterKeys { it in parseVariableFields(template.variableFields) }
        )
    }

    fun deleteTemplate(templateId: String) {
        viewModelScope.launch(ioDispatcher) {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null
            when (val result = quoteRepository.deleteTemplate(templateId)) {
                is Result.Success -> _successMessage.value = "Template deleted successfully"
                is Result.Error -> _errorMessage.value = result.exception.message ?: "Failed to delete template"
            }
            _isLoading.value = false
        }
    }

    fun clearAppliedQuoteId() {
        _appliedQuoteId.value = null
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun clearPendingQuote() {
        _pendingQuote.value = null
    }

    fun clearAppliedQuote() {
        _appliedQuoteId.value = null
    }

    fun clearAllMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    private fun selectedVariableFields(): List<String> {
        return _variableFieldsState.value.filterValues { it }.keys.toList()
    }

    private fun detectVariableFields(quote: Quote): Map<String, Boolean> {
        return buildMap {
            put("customer.name", true)
            put("pax", true)
            put("dates.departureDate", true)
            put("dates.arrivalDate", true)
            quote.hotelsMakkah.forEachIndexed { index, _ ->
                put("hotelsMakkah[$index].nights", false)
                put("hotelsMakkah[$index].rooms", false)
                put("hotelsMakkah[$index].ratePerNight", false)
            }
            quote.hotelsMadinah.forEachIndexed { index, _ ->
                put("hotelsMadinah[$index].nights", false)
                put("hotelsMadinah[$index].rooms", false)
                put("hotelsMadinah[$index].ratePerNight", false)
            }
        }
    }

    private fun buildDefaultVariableValues(template: Template): Map<String, String> {
        val quote = json.decodeFromString(Quote.serializer(), template.templateData)
        return parseVariableFields(template.variableFields).associateWith { path ->
            defaultValueForPath(quote, path)
        }
    }

    private fun defaultValueForPath(quote: Quote, path: String): String {
        return when {
            path == "customer.name" -> quote.customer.name
            path == "pax" -> quote.pax.toString()
            path == "dates.departureDate" -> quote.dates.departureDate.toString()
            path == "dates.arrivalDate" -> quote.dates.arrivalDate.toString()
            path.startsWith("hotelsMakkah[") -> hotelValueForPath(quote.hotelsMakkah, path)
            path.startsWith("hotelsMadinah[") -> hotelValueForPath(quote.hotelsMadinah, path)
            else -> ""
        }
    }

    private fun hotelValueForPath(hotels: List<HotelLineItem>, path: String): String {
        val index = path.substringAfter("[").substringBefore("]").toIntOrNull() ?: return ""
        val hotel = hotels.getOrNull(index) ?: return ""
        return when (path.substringAfter("].")) {
            "nights" -> hotel.nights.toString()
            "rooms" -> hotel.rooms.toString()
            "ratePerNight" -> hotel.ratePerNight.toPlainString()
            else -> ""
        }
    }

    private fun parseVariableFields(variableFieldsJson: String): List<String> {
        return runCatching {
            json.decodeFromString(ListSerializer(String.serializer()), variableFieldsJson)
        }.getOrDefault(emptyList())
    }
}