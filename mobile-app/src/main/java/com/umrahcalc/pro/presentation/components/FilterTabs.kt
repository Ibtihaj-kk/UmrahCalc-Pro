package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.data.model.QuoteStatus

@Composable
fun FilterTabs(
    selectedStatus: QuoteStatus?,
    onStatusSelected: (QuoteStatus?) -> Unit
) {
    val tabs = listOf<QuoteStatus?>(null) + QuoteStatus.entries
    val selectedIndex = tabs.indexOf(selectedStatus).coerceAtLeast(0)

    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        edgePadding = 0.dp,
        modifier = androidx.compose.ui.Modifier.fillMaxWidth()
    ) {
        tabs.forEachIndexed { index, status ->
            Tab(
                selected = index == selectedIndex,
                onClick = { onStatusSelected(status) },
                text = {
                    Text(
                        text = status?.name ?: "ALL"
                    )
                }
            )
        }
    }
}
