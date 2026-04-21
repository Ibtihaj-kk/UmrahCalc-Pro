package com.umrahcalc.pro.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.presentation.navigation.AppRoutes

@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onDashboardClick: () -> Unit,
    onQuotesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onTemplatesClick: () -> Unit,
    onProfitClick: () -> Unit
) {
    val items = listOf(
        BottomNavigationItem(
            route = AppRoutes.Dashboard,
            label = "Dashboard",
            iconContent = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Dashboard"
                )
            },
            onClick = onDashboardClick
        ),
        BottomNavigationItem(
            route = AppRoutes.QuotesList,
            label = "Quotes",
            iconContent = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = "Quotes"
                )
            },
            onClick = onQuotesClick
        ),
        BottomNavigationItem(
            route = AppRoutes.Calendar,
            label = "Calendar",
            iconContent = {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Calendar"
                )
            },
            onClick = onCalendarClick
        ),
        BottomNavigationItem(
            route = AppRoutes.Templates,
            label = "Templates",
            iconContent = {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Templates"
                )
            },
            onClick = onTemplatesClick
        ),
        BottomNavigationItem(
            route = AppRoutes.Profit,
            label = "Profit",
            iconContent = {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = "Profit"
                )
            },
            onClick = onProfitClick
        )
    )

    NavigationBar(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = item.onClick,
                icon = item.iconContent,
                label = { Text(item.label, fontSize = 11.sp) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors()
            )
        }
    }
}

private data class BottomNavigationItem(
    val route: String,
    val label: String,
    val iconContent: @Composable () -> Unit,
    val onClick: () -> Unit
)
