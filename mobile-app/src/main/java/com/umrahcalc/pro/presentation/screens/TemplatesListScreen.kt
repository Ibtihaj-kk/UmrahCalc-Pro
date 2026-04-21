package com.umrahcalc.pro.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.umrahcalc.pro.data.model.Quote
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.serialization.BigDecimalSerializer
import com.umrahcalc.pro.presentation.viewmodel.TemplateViewModel
import java.math.BigDecimal
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesListScreen(
    viewModel: TemplateViewModel,
    onEditQuote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()
    val appliedQuoteId by viewModel.appliedQuoteId.collectAsStateWithLifecycle()
    val showApplyDialog by viewModel.showApplyDialog.collectAsStateWithLifecycle()
    val selectedTemplate by viewModel.selectedTemplate.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(appliedQuoteId) {
        appliedQuoteId?.let {
            viewModel.clearAppliedQuoteId()
            onEditQuote(it)
        }
    }

    if (showApplyDialog && selectedTemplate != null) {
        TemplateApplyDialog(
            template = selectedTemplate!!,
            viewModel = viewModel,
            onDismiss = viewModel::closeApplyDialog
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Templates") },
                actions = {
                    IconButton(onClick = viewModel::loadTemplates) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Templates"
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
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.82f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Reusable Packages",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Save your best itineraries in the editor, then apply them here in seconds.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                    )
                }
            }

            when {
                isLoading && templates.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                templates.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No templates saved yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Open any quote and tap Save as Template to build your reusable packages.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(templates, key = { it.id }) { template ->
                            TemplateCard(
                                template = template,
                                onApply = { viewModel.openApplyDialog(template) },
                                onDelete = { viewModel.deleteTemplate(template.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: Template,
    onApply: () -> Unit,
    onDelete: () -> Unit
) {
    val quote = remember(template.templateData) { template.toQuote() }
    val variableLabels = remember(template.variableFields) {
        template.variableFieldList().map(::friendlyVariableLabel)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⭐ ${template.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Template",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = "Makkah: ${quote.hotelsMakkah.sumOf { it.nights }}N, Madinah: ${quote.hotelsMadinah.sumOf { it.nights }}N",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Variables: ${variableLabels.ifEmpty { listOf("None") }.joinToString()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onApply,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Apply")
                }
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Delete")
                }
            }
        }
    }
}

private fun friendlyVariableLabel(fieldPath: String): String {
    return when {
        fieldPath == "customer.name" -> "Customer"
        fieldPath == "pax" -> "PAX"
        fieldPath == "dates.departureDate" -> "Departure Date"
        fieldPath == "dates.arrivalDate" -> "Arrival Date"
        fieldPath.startsWith("hotelsMakkah[") && fieldPath.endsWith(".nights") ->
            "Makkah Nights (Row ${fieldPath.rowNumber()})"
        fieldPath.startsWith("hotelsMakkah[") && fieldPath.endsWith(".rooms") ->
            "Makkah Rooms (Row ${fieldPath.rowNumber()})"
        fieldPath.startsWith("hotelsMakkah[") && fieldPath.endsWith(".ratePerNight") ->
            "Makkah Rate (Row ${fieldPath.rowNumber()})"
        fieldPath.startsWith("hotelsMadinah[") && fieldPath.endsWith(".nights") ->
            "Madinah Nights (Row ${fieldPath.rowNumber()})"
        fieldPath.startsWith("hotelsMadinah[") && fieldPath.endsWith(".rooms") ->
            "Madinah Rooms (Row ${fieldPath.rowNumber()})"
        fieldPath.startsWith("hotelsMadinah[") && fieldPath.endsWith(".ratePerNight") ->
            "Madinah Rate (Row ${fieldPath.rowNumber()})"
        else -> fieldPath
    }
}

private fun String.rowNumber(): Int {
    return substringAfter("[").substringBefore("]").toIntOrNull()?.plus(1) ?: 1
}

private fun Template.variableFieldList(): List<String> {
    return templateJson.decodeFromString(ListSerializer(String.serializer()), variableFields)
}

private fun Template.toQuote(): Quote {
    return templateJson.decodeFromString(Quote.serializer(), templateData)
}

private val templateJson = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    serializersModule = SerializersModule {
        contextual(BigDecimal::class, BigDecimalSerializer)
    }
}
