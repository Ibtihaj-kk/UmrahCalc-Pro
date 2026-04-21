package com.umrahcalc.pro.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.umrahcalc.pro.data.model.MarginType
import com.umrahcalc.pro.domain.ValidationError
import com.umrahcalc.pro.presentation.components.DateRangeField
import com.umrahcalc.pro.presentation.components.HotelSection
import com.umrahcalc.pro.presentation.components.CollapsibleSection
import com.umrahcalc.pro.presentation.components.NumberField
import com.umrahcalc.pro.presentation.components.ShareLoadingDialog
import com.umrahcalc.pro.presentation.components.TransportSection
import com.umrahcalc.pro.presentation.components.ValidationErrorText
import com.umrahcalc.pro.presentation.viewmodel.QuoteViewModel
import com.umrahcalc.pro.presentation.viewmodel.ShareViewModel
import com.umrahcalc.pro.presentation.viewmodel.TemplateViewModel
import com.umrahcalc.pro.presentation.theme.BackgroundGray
import com.umrahcalc.pro.presentation.theme.SurfaceWhite
import com.umrahcalc.pro.presentation.theme.TextPrimary
import java.math.BigDecimal
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoteEditorScreen(
    viewModel: QuoteViewModel,
    templateViewModel: TemplateViewModel,
    shareViewModel: ShareViewModel,
    quoteId: String?,
    onNavigateBack: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenQuotesList: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentQuote by viewModel.currentQuote.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()
    val validationErrors by viewModel.validationErrors.collectAsStateWithLifecycle()
    val calculatedCosts by viewModel.calculatedCosts.collectAsStateWithLifecycle()
    val transportItems by viewModel.transportItems.collectAsStateWithLifecycle()
    val showTemplateDialog by templateViewModel.showSaveDialog.collectAsStateWithLifecycle()
    val templateName by templateViewModel.templateName.collectAsStateWithLifecycle()
    val variableFieldsState by templateViewModel.variableFieldsState.collectAsStateWithLifecycle()
    val templateErrorMessage by templateViewModel.errorMessage.collectAsStateWithLifecycle()
    val templateSuccessMessage by templateViewModel.successMessage.collectAsStateWithLifecycle()
    val pendingTemplateQuote by templateViewModel.pendingQuote.collectAsStateWithLifecycle()
    val isShareGenerating by shareViewModel.isGenerating.collectAsStateWithLifecycle()
    val shareError by shareViewModel.errorMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    var saveRequested by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(quoteId) {
        if (quoteId.isNullOrBlank()) {
            viewModel.createNewQuote()
        } else {
            viewModel.loadQuote(quoteId)
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            if (saveRequested) {
                saveRequested = false
                viewModel.clearMessages()
                onNavigateBack()
                return@let
            }
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(templateErrorMessage) {
        templateErrorMessage?.let {
            snackbarHostState.showSnackbar(it)
            templateViewModel.clearMessages()
        }
    }

    LaunchedEffect(templateSuccessMessage) {
        templateSuccessMessage?.let {
            snackbarHostState.showSnackbar(it)
            templateViewModel.clearMessages()
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Quote") },
            text = { Text("Reset the form and start a new quote?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        viewModel.createNewQuote()
                    }
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LaunchedEffect(shareError) {
        shareError?.let {
            snackbarHostState.showSnackbar(it)
            shareViewModel.clearError()
        }
    }

    if (isShareGenerating) {
        ShareLoadingDialog(onDismiss = shareViewModel::cancelShare)
    }

    if (showTemplateDialog && pendingTemplateQuote != null) {
        AlertDialog(
            onDismissRequest = templateViewModel::closeSaveDialog,
            title = { Text("Save as Template") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = templateName,
                        onValueChange = templateViewModel::updateTemplateName,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Template Name") },
                        singleLine = true
                    )
                    Text(
                        text = "Variable fields",
                        style = MaterialTheme.typography.titleSmall
                    )
                    variableFieldsState.forEach { (fieldPath, isSelected) ->
                        FilterChip(
                            selected = isSelected,
                            onClick = { templateViewModel.toggleVariableField(fieldPath) },
                            label = { Text(templateVariableLabel(fieldPath)) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = templateViewModel::saveCurrentQuoteAsTemplate) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = templateViewModel::closeSaveDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (quoteId.isNullOrBlank()) "Create Quote" else "Edit Quote",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (quoteId.isNullOrBlank()) "Modern package builder" else "Update pricing and itinerary",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenDashboard) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Dashboard"
                        )
                    }
                    IconButton(onClick = onOpenQuotesList) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = "Quotes List"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundGray)
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "UmrahCalc Pro",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (quoteId.isNullOrBlank()) "Build a fresh quotation with a cleaner premium layout." else "Refine this quotation and keep pricing updated instantly.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                            )
                        }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (quoteId.isNullOrBlank()) "New" else "Draft",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeaderShortcutButton(
                            label = "Dashboard",
                            icon = Icons.Default.Home,
                            onClick = onOpenDashboard,
                            modifier = Modifier.weight(1f)
                        )
                        HeaderShortcutButton(
                            label = "Quotes",
                            icon = Icons.AutoMirrored.Filled.List,
                            onClick = onOpenQuotesList,
                            modifier = Modifier.weight(1f)
                        )
                        HeaderShortcutButton(
                            label = "Back",
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = onNavigateBack,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            CollapsibleSection(
                title = "Customer Details",
                icon = Icons.Default.Person,
                initiallyExpanded = true
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        NumberField(
                            label = "PAX",
                            value = currentQuote.pax.toString(),
                            onValueChange = viewModel::updatePax,
                            allowDecimal = false
                        )
                        ValidationErrorText("pax", validationErrors)
                    }
                    Column(modifier = Modifier.weight(1.5f)) {
                        OutlinedTextField(
                            value = currentQuote.customer.name,
                            onValueChange = { viewModel.updateCustomerField("name", it) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Customer Name") }
                        )
                        ValidationErrorText("customer.name", validationErrors)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        NumberField(
                            label = "SAR Rate",
                            value = currentQuote.sarRate.asInputText(),
                            onValueChange = viewModel::updateSarRate
                        )
                        ValidationErrorText("sarRate", validationErrors)
                    }
                }
            }

            CollapsibleSection(
                title = "Travel Dates",
                icon = Icons.Default.CalendarMonth,
                initiallyExpanded = true
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DateRangeField(
                        startLabel = "Departure Date",
                        endLabel = "Arrival Date",
                        startDate = currentQuote.dates.departureDate,
                        endDate = currentQuote.dates.arrivalDate,
                        onRangeSelected = { departure, arrival ->
                            viewModel.updateDates(
                                departure = departure ?: currentQuote.dates.departureDate,
                                arrival = arrival ?: currentQuote.dates.arrivalDate
                            )
                        }
                    )
                    OutlinedTextField(
                        value = currentQuote.dates.totalDays.toString(),
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        label = { Text("Total Days") }
                    )
                }
                ValidationErrorText("dates", validationErrors)
            }

            CollapsibleSection(
                title = "Makkah Hotels (SAR)",
                icon = Icons.Default.Hotel,
                initiallyExpanded = true
            ) {
                HotelSection(
                    title = "Makkah Hotels (SAR)",
                    hotels = currentQuote.hotelsMakkah,
                    validationErrors = validationErrors,
                    onAddHotel = viewModel::addHotelMakkah,
                    onRemoveHotel = viewModel::removeHotelMakkah,
                    onHotelFieldChange = viewModel::updateHotelMakkah
                )
            }

            CollapsibleSection(
                title = "Madinah Hotels (SAR)",
                icon = Icons.Default.Hotel,
                initiallyExpanded = true
            ) {
                HotelSection(
                    title = "Madinah Hotels (SAR)",
                    hotels = currentQuote.hotelsMadinah,
                    validationErrors = validationErrors,
                    onAddHotel = viewModel::addHotelMadinah,
                    onRemoveHotel = viewModel::removeHotelMadinah,
                    onHotelFieldChange = viewModel::updateHotelMadinah
                )
            }

            CollapsibleSection(
                title = "Transport (SAR)",
                icon = Icons.Default.DirectionsCar,
                initiallyExpanded = true
            ) {
                TransportSection(
                    transportItems = transportItems,
                    validationErrors = validationErrors,
                    onAddTransport = viewModel::addTransport,
                    onTransportTypeChange = viewModel::updateTransportType,
                    onTransportCostChange = viewModel::updateTransportCost,
                    onTransportCostPerPaxChange = viewModel::updateTransportCostPerPax,
                    onTransportPaxCountChange = viewModel::updateTransportPaxCount,
                    onRemoveTransport = viewModel::removeTransport
                )
            }

            CollapsibleSection(
                title = "Additional Costs",
                icon = Icons.Default.AttachMoney,
                initiallyExpanded = false
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NumberField(
                        label = "Ticket (PKR)",
                        value = currentQuote.ticketPkr.asInputText(),
                        onValueChange = viewModel::updateTicket,
                        modifier = Modifier.weight(1f)
                    )
                    NumberField(
                        label = "Visa (SAR)",
                        value = currentQuote.visaSar.asInputText(),
                        onValueChange = viewModel::updateVisa,
                        modifier = Modifier.weight(1f)
                    )
                    NumberField(
                        label = "Ziyarat (SAR)",
                        value = currentQuote.ziyaratSar.asInputText(),
                        onValueChange = viewModel::updateZiyarat,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            CollapsibleSection(
                title = "Agent Margin",
                icon = Icons.Default.MonetizationOn,
                initiallyExpanded = false
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = currentQuote.agentMarginType == MarginType.PERCENTAGE,
                            onClick = {
                                viewModel.updateMargin(MarginType.PERCENTAGE, currentQuote.agentMarginValue.asInputText())
                            },
                            label = { Text("PERCENTAGE") }
                        )
                        FilterChip(
                            selected = currentQuote.agentMarginType == MarginType.FIXED,
                            onClick = {
                                viewModel.updateMargin(MarginType.FIXED, currentQuote.agentMarginValue.asInputText())
                            },
                            label = { Text("FIXED") }
                        )
                    }
                    NumberField(
                        label = "Margin Value",
                        value = currentQuote.agentMarginValue.asInputText(),
                        onValueChange = { viewModel.updateMargin(currentQuote.agentMarginType, it) }
                    )
                    ValidationErrorText("agentMarginValue", validationErrors)
                }
            }

            SummarySection(
                makkahTotal = hotelTotal(currentQuote.hotelsMakkah),
                madinahTotal = hotelTotal(currentQuote.hotelsMadinah),
                transportTotal = transportTotal(currentQuote.transports),
                visa = currentQuote.visaSar,
                ziyarat = currentQuote.ziyaratSar,
                sarRate = currentQuote.sarRate,
                totalTravelCostPkr = calculatedCosts?.totalPkr ?: BigDecimal.ZERO,
                travelCostPerPerson = travelCostPerPerson(calculatedCosts?.totalPkr, currentQuote.pax),
                airTicketPerPerson = airTicketPerPerson(currentQuote.ticketPkr),
                packagePerPerson = packagePerPerson(calculatedCosts?.agentFinalPricePkr, currentQuote.pax),
                grandTotal = calculatedCosts?.agentFinalPricePkr ?: BigDecimal.ZERO
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        saveRequested = true
                        viewModel.saveQuote()
                    },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Save", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { templateViewModel.openSaveDialog(currentQuote) },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Save as Template", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { showClearDialog = true },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear")
                }
                OutlinedButton(
                    onClick = {
                        shareViewModel.shareQuote(currentQuote, context)
                    },
                    enabled = !isLoading && !isShareGenerating,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Share")
                }
            }

            if (validationErrors.isNotEmpty()) {
                ValidationSummary(validationErrors = validationErrors)
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    contentPadding: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Box(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    }
}

@Composable
private fun HeaderShortcutButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SummarySection(
    makkahTotal: BigDecimal,
    madinahTotal: BigDecimal,
    transportTotal: BigDecimal,
    visa: BigDecimal,
    ziyarat: BigDecimal,
    sarRate: BigDecimal,
    totalTravelCostPkr: BigDecimal,
    travelCostPerPerson: BigDecimal,
    airTicketPerPerson: BigDecimal,
    packagePerPerson: BigDecimal,
    grandTotal: BigDecimal
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryRow("Makkah Hotel", "SAR", makkahTotal.asDisplayText())
            SummaryRow("Madinah Hotel", "SAR", madinahTotal.asDisplayText())
            SummaryRow("Transportation", "SAR", transportTotal.asDisplayText())
            SummaryRow("Visa", "SAR", visa.asDisplayText())
            SummaryRow("Ziyarat", "SAR", ziyarat.asDisplayText())
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            SummaryRow("Total Travel Cost (SAR)", "SAR", (makkahTotal + madinahTotal + transportTotal + visa + ziyarat).asDisplayText(), isBold = true)
            SummaryRow("Travel Cost in PKR (@${sarRate.asDisplayText()})", "PKR", totalTravelCostPkr.asDisplayText(), highlight = Color(0xFF10B981))
            SummaryRow("Travel Cost Per Person", "PKR", travelCostPerPerson.asDisplayText(), highlight = Color(0xFF10B981))
            SummaryRow("+ Air Ticket (Per Person)", "PKR", airTicketPerPerson.asDisplayText(), highlight = Color(0xFF10B981))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PACKAGE PER PERSON",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "PKR ${packagePerPerson.asDisplayText()}",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = "Grand Total Quote: PKR ${grandTotal.asDisplayText()}",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    currency: String,
    value: String,
    isBold: Boolean = false,
    highlight: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.9f),
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "$currency $value",
            color = highlight ?: Color.White.copy(alpha = 0.7f),
            fontWeight = if (isBold || highlight != null) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ValidationSummary(validationErrors: List<ValidationError>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Validation Errors",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.error
        )
        validationErrors.forEach { error ->
            Text(
                text = "• ${error.message}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

private fun hotelTotal(hotels: List<com.umrahcalc.pro.data.model.HotelLineItem>): BigDecimal {
    return hotels.fold(BigDecimal.ZERO) { acc, item -> acc + item.totalCost }
        .setScale(2, RoundingMode.HALF_UP)
}

private fun transportTotal(transports: List<com.umrahcalc.pro.data.model.TransportLineItem>): BigDecimal {
    return transports.fold(BigDecimal.ZERO) { acc, item -> acc + item.totalCost }
        .setScale(2, RoundingMode.HALF_UP)
}

private fun travelCostPerPerson(totalTravelCostPkr: BigDecimal?, pax: Int): BigDecimal {
    if (totalTravelCostPkr == null || pax <= 0) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
    return totalTravelCostPkr.divide(pax.toBigDecimal(), 2, RoundingMode.HALF_UP)
}

private fun airTicketPerPerson(ticketPkr: BigDecimal): BigDecimal {
    return ticketPkr.setScale(2, RoundingMode.HALF_UP)
}

private fun packagePerPerson(totalQuote: BigDecimal?, pax: Int): BigDecimal {
    if (totalQuote == null || pax <= 0) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
    return totalQuote.divide(pax.toBigDecimal(), 2, RoundingMode.HALF_UP)
}

private fun BigDecimal.asInputText(): String = setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

private fun BigDecimal.asDisplayText(): String = setScale(2, RoundingMode.HALF_UP).toPlainString()

private fun templateVariableLabel(fieldPath: String): String {
    return when {
        fieldPath == "customer.name" -> "Customer Name"
        fieldPath == "pax" -> "PAX"
        fieldPath == "dates.departureDate" -> "Departure Date"
        fieldPath == "dates.arrivalDate" -> "Arrival Date"
        fieldPath.startsWith("hotelsMakkah[") && fieldPath.endsWith(".nights") ->
            "Makkah Nights (Row ${fieldPath.templateRowNumber()})"
        fieldPath.startsWith("hotelsMakkah[") && fieldPath.endsWith(".rooms") ->
            "Makkah Rooms (Row ${fieldPath.templateRowNumber()})"
        fieldPath.startsWith("hotelsMakkah[") && fieldPath.endsWith(".ratePerNight") ->
            "Makkah Rate (Row ${fieldPath.templateRowNumber()})"
        fieldPath.startsWith("hotelsMadinah[") && fieldPath.endsWith(".nights") ->
            "Madinah Nights (Row ${fieldPath.templateRowNumber()})"
        fieldPath.startsWith("hotelsMadinah[") && fieldPath.endsWith(".rooms") ->
            "Madinah Rooms (Row ${fieldPath.templateRowNumber()})"
        fieldPath.startsWith("hotelsMadinah[") && fieldPath.endsWith(".ratePerNight") ->
            "Madinah Rate (Row ${fieldPath.templateRowNumber()})"
        else -> fieldPath
    }
}

private fun String.templateRowNumber(): Int {
    return substringAfter("[").substringBefore("]").toIntOrNull()?.plus(1) ?: 1
}
