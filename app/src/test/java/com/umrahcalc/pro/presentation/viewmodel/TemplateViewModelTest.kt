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
import com.umrahcalc.pro.domain.QuoteFactory
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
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
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual
import org.junit.After
import org.junit.Before
import org.junit.Rule

@OptIn(ExperimentalCoroutinesApi::class)
class TemplateViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeQuoteRepository
    private lateinit var quoteFactory: QuoteFactory

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeQuoteRepository()
        quoteFactory = QuoteFactory()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun saveTemplateCallsRepositorySaveTemplate() = runTest(testDispatcher) {
        val viewModel = TemplateViewModel(
            quoteRepository = repository,
            quoteFactory = quoteFactory,
            ioDispatcher = testDispatcher
        )

        viewModel.saveCurrentQuoteAsTemplate(
            quote = sampleQuote(),
            name = "Standard Umrah 5N",
            variableFields = listOf("customer.name", "pax")
        )
        advanceUntilIdle()

        assertNotNull(repository.savedTemplate)
        assertEquals("Standard Umrah 5N", repository.savedTemplate?.name)
    }

    @Test
    fun loadTemplatesReturnsListFromRepository() = runTest(testDispatcher) {
        val template = sampleTemplate()
        repository.templatesFlow.value = listOf(template)

        val viewModel = TemplateViewModel(
            quoteRepository = repository,
            quoteFactory = quoteFactory,
            ioDispatcher = testDispatcher
        )

        viewModel.loadTemplates()
        advanceUntilIdle()

        assertEquals(1, viewModel.templates.value.size)
        assertEquals(template.id, viewModel.templates.value.first().id)
    }

    @Test
    fun applyTemplateUsesQuoteFactoryCreationAndSavesGeneratedQuote() = runTest(testDispatcher) {
        val template = sampleTemplate()
        repository.templateById = template

        var createFromTemplateCallCount = 0
        val expectedQuote = sampleQuote().copy(id = "created-from-template")
        val viewModel = TemplateViewModel(
            quoteRepository = repository,
            quoteFactory = quoteFactory,
            createQuoteFromTemplate = { _, variables ->
                createFromTemplateCallCount += 1
                assertEquals("Updated Name", variables["customer.name"])
                expectedQuote
            },
            ioDispatcher = testDispatcher
        )

        viewModel.applyTemplate(
            templateId = template.id,
            variables = mapOf("customer.name" to "Updated Name")
        )
        advanceUntilIdle()

        assertEquals(1, createFromTemplateCallCount)
        assertEquals("created-from-template", repository.savedQuote?.id)
        assertEquals("created-from-template", viewModel.appliedQuoteId.value)
    }

    @Test
    fun deleteTemplateCallsRepositoryDeleteTemplate() = runTest(testDispatcher) {
        val viewModel = TemplateViewModel(
            quoteRepository = repository,
            quoteFactory = quoteFactory,
            ioDispatcher = testDispatcher
        )

        viewModel.deleteTemplate("template-123")
        advanceUntilIdle()

        assertEquals("template-123", repository.deletedTemplateId)
    }

    @Test
    fun openSaveDialogAutoDetectsCoreVariableFields() = runTest(testDispatcher) {
        val viewModel = TemplateViewModel(
            quoteRepository = repository,
            quoteFactory = quoteFactory,
            ioDispatcher = testDispatcher
        )

        viewModel.openSaveDialog(sampleQuote())

        assertEquals(true, viewModel.variableFieldsState.value["customer.name"])
        assertEquals(true, viewModel.variableFieldsState.value["pax"])
        assertEquals(true, viewModel.variableFieldsState.value["dates.departureDate"])
        assertEquals(true, viewModel.variableFieldsState.value["dates.arrivalDate"])
        assertEquals(false, viewModel.variableFieldsState.value["hotelsMakkah[0].nights"])
    }

    private fun sampleTemplate(): Template {
        val quote = sampleQuote()
        val variableFields = json.encodeToString(
            ListSerializer(String.serializer()),
            listOf("customer.name", "pax")
        )
        return Template(
            id = "template-123",
            name = "Standard Template",
            templateData = json.encodeToString(Quote.serializer(), quote),
            variableFields = variableFields,
            createdAt = quote.createdAt,
            updatedAt = quote.updatedAt
        )
    }

    private fun sampleQuote(): Quote {
        val createdAt = dateMillis(2026, 1, 5)
        return Quote(
            id = UUID.randomUUID().toString(),
            versionNumber = 1,
            parentQuoteId = null,
            status = QuoteStatus.DRAFT,
            expiryDate = createdAt + DAY,
            agentMarginType = MarginType.PERCENTAGE,
            agentMarginValue = decimal("10"),
            customer = CustomerDetails(name = "Mohammed Ali"),
            pax = 4,
            sarRate = decimal("77.5"),
            dates = TravelDates(
                departureDate = createdAt,
                arrivalDate = createdAt + DAY
            ),
            hotelsMakkah = listOf(
                com.umrahcalc.pro.data.model.HotelLineItem(
                    nights = 5,
                    rooms = 1,
                    ratePerNight = decimal("100"),
                    totalCost = decimal("500")
                )
            ),
            hotelsMadinah = listOf(
                com.umrahcalc.pro.data.model.HotelLineItem(
                    nights = 4,
                    rooms = 1,
                    ratePerNight = decimal("120"),
                    totalCost = decimal("480")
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
            createdAt = createdAt,
            updatedAt = createdAt,
            acceptedAt = null
        )
    }

    private fun decimal(value: String): BigDecimal = BigDecimal(value).setScale(2, RoundingMode.HALF_UP)

    private fun dateMillis(year: Int, month: Int, day: Int): Long {
        return LocalDate.of(year, month, day)
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()
    }

    private class FakeQuoteRepository : QuoteRepository {
        val templatesFlow = MutableStateFlow<List<Template>>(emptyList())
        var templateById: Template? = null
        var savedTemplate: Template? = null
        var deletedTemplateId: String? = null
        var savedQuote: Quote? = null

        override fun getQuote(quoteId: String): Flow<Quote?> = flowOf(savedQuote?.takeIf { it.id == quoteId })

        override fun getAllQuotes(): Flow<List<Quote>> = flowOf(emptyList())

        override fun getQuotesByStatus(status: QuoteStatus): Flow<List<Quote>> = flowOf(emptyList())

        override fun getAcceptedQuotes(): Flow<List<Quote>> = flowOf(emptyList())

        override suspend fun getAcceptedQuotesForProfit(periodStart: Long, periodEnd: Long): List<Quote> = emptyList()

        override suspend fun saveQuote(quote: Quote, agentName: String): Result<Quote> {
            savedQuote = quote
            return Result.Success(quote)
        }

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

        override fun getAllTemplates(): Flow<List<Template>> = templatesFlow

        override suspend fun getTemplateById(templateId: String): Result<Template> {
            val template = templateById ?: return Result.Error(IllegalArgumentException("Missing template"))
            return Result.Success(template)
        }

        override suspend fun saveTemplate(template: Template): Result<Template> {
            savedTemplate = template
            templatesFlow.value = templatesFlow.value + template
            return Result.Success(template)
        }

        override suspend fun deleteTemplate(templateId: String): Result<Unit> {
            deletedTemplateId = templateId
            templatesFlow.value = templatesFlow.value.filterNot { it.id == templateId }
            return Result.Success(Unit)
        }
    }

    private companion object {
        private const val DAY = 24L * 60L * 60L * 1000L
        private val json = Json {
            encodeDefaults = true
            ignoreUnknownKeys = true
            serializersModule = SerializersModule {
                contextual(BigDecimal::class, com.umrahcalc.pro.data.serialization.BigDecimalSerializer)
            }
        }
    }
}
