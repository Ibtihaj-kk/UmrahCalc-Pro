package com.umrahcalc.pro.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.umrahcalc.pro.data.model.Template
import com.umrahcalc.pro.data.serialization.BigDecimalSerializer
import com.umrahcalc.pro.presentation.components.DatePickerField
import com.umrahcalc.pro.presentation.components.NumberField
import com.umrahcalc.pro.presentation.viewmodel.TemplateViewModel
import java.math.BigDecimal
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual

@Composable
fun TemplateApplyDialog(
    template: Template,
    viewModel: TemplateViewModel,
    onDismiss: () -> Unit
) {
    val variableValues by viewModel.variableValues.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val variableFields = rememberVariableFields(template)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Apply Template: ${template.name}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                variableFields.forEach { field ->
                    when {
                        field == "customer.name" -> {
                            OutlinedTextField(
                                value = variableValues[field].orEmpty(),
                                onValueChange = { viewModel.updateVariableValue(field, it) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Customer Name") },
                                singleLine = true
                            )
                        }

                        field == "pax" -> {
                            NumberField(
                                label = "PAX",
                                value = variableValues[field].orEmpty(),
                                onValueChange = { viewModel.updateVariableValue(field, it) },
                                allowDecimal = false
                            )
                        }

                        field == "dates.departureDate" || field == "dates.arrivalDate" -> {
                            DatePickerField(
                                label = if (field.endsWith("departureDate")) "Departure Date" else "Arrival Date",
                                value = variableValues[field]?.toLongOrNull(),
                                onDateSelected = { viewModel.updateVariableValue(field, it.toString()) }
                            )
                        }

                        field.endsWith(".nights") -> {
                            NumberField(
                                label = friendlyVariableLabel(field),
                                value = variableValues[field].orEmpty(),
                                onValueChange = { viewModel.updateVariableValue(field, it) },
                                allowDecimal = false
                            )
                        }

                        field.endsWith(".rooms") -> {
                            NumberField(
                                label = friendlyVariableLabel(field),
                                value = variableValues[field].orEmpty(),
                                onValueChange = { viewModel.updateVariableValue(field, it) },
                                allowDecimal = false
                            )
                        }

                        field.endsWith(".ratePerNight") -> {
                            NumberField(
                                label = friendlyVariableLabel(field),
                                value = variableValues[field].orEmpty(),
                                onValueChange = { viewModel.updateVariableValue(field, it) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = viewModel::applySelectedTemplate,
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Creating..." else "Create Quote")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun rememberVariableFields(template: Template): List<String> {
    return remember(template.variableFields) {
        templateJson.decodeFromString(ListSerializer(String.serializer()), template.variableFields)
    }
}

private fun friendlyVariableLabel(fieldPath: String): String {
    return when {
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

private val templateJson = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    serializersModule = SerializersModule {
        contextual(BigDecimal::class, BigDecimalSerializer)
    }
}
