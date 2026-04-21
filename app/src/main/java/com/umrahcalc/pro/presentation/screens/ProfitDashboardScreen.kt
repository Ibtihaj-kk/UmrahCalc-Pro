package com.umrahcalc.pro.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.umrahcalc.pro.presentation.components.KpiCard
import com.umrahcalc.pro.presentation.components.PeriodSelector
import com.umrahcalc.pro.presentation.components.ProfitTrendChart
import com.umrahcalc.pro.presentation.components.ProfitablePackagesList
import com.umrahcalc.pro.presentation.components.TopCustomersList
import com.umrahcalc.pro.presentation.viewmodel.MonthlyProfit
import com.umrahcalc.pro.presentation.viewmodel.ProfitViewModel
import java.math.BigDecimal
import java.math.RoundingMode

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ProfitDashboardScreen(
    viewModel: ProfitViewModel,
    modifier: Modifier = Modifier
) {
    val totalRevenue by viewModel.totalRevenue.collectAsStateWithLifecycle()
    val totalProfit by viewModel.totalProfit.collectAsStateWithLifecycle()
    val averageMarginPercent by viewModel.averageMarginPercent.collectAsStateWithLifecycle()
    val topCustomers by viewModel.topCustomers.collectAsStateWithLifecycle()
    val monthlyProfit by viewModel.monthlyProfit.collectAsStateWithLifecycle()
    val profitByPackage by viewModel.profitByPackage.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val selectedPeriod by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    val refreshState = rememberPullRefreshState(
        refreshing = isLoading,
        onRefresh = viewModel::refresh
    )
    val revenueTrend = monthlyProfit.trendPercent { it.revenue }
    val profitTrend = monthlyProfit.trendPercent { it.profit }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7FAF8))
            .pullRefresh(refreshState)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profit Dashboard",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    PeriodSelector(
                        selectedPeriod = selectedPeriod,
                        onPeriodSelected = viewModel::changePeriod
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        title = "Revenue",
                        value = "PKR ${totalRevenue.formatMoneyShort()}",
                        trendPercent = revenueTrend,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Profit",
                        value = "PKR ${totalProfit.formatMoneyShort()}",
                        trendPercent = profitTrend,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Avg Margin",
                        value = "${averageMarginPercent.toDisplayPercent()}%",
                        trendPercent = null,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SectionTitle("Profit Trend (Last 6 months)")
            }
            item {
                ProfitTrendChart(data = monthlyProfit)
            }

            item {
                SectionTitle("Top Customers by Profit")
            }
            item {
                TopCustomersList(topCustomers = topCustomers)
            }

            item {
                SectionTitle("Most Profitable Packages")
            }
            item {
                ProfitablePackagesList(packages = profitByPackage)
            }

            if (!errorMessage.isNullOrBlank()) {
                item {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
        PullRefreshIndicator(
            refreshing = isLoading,
            state = refreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

private fun List<MonthlyProfit>.trendPercent(selector: (MonthlyProfit) -> BigDecimal): Float? {
    if (size < 2) return null
    val prev = selector(this[size - 2])
    val current = selector(last())
    if (prev.compareTo(BigDecimal.ZERO) == 0) return null
    return current.subtract(prev)
        .divide(prev, 4, RoundingMode.HALF_UP)
        .multiply(BigDecimal("100"))
        .toFloat()
}

private fun BigDecimal.formatMoneyShort(): String {
    val absValue = abs()
    val million = BigDecimal("1000000")
    val thousand = BigDecimal("1000")
    return when {
        absValue >= million -> divide(million, 2, RoundingMode.HALF_UP).toPlainString() + "M"
        absValue >= thousand -> divide(thousand, 2, RoundingMode.HALF_UP).toPlainString() + "K"
        else -> setScale(2, RoundingMode.HALF_UP).toPlainString()
    }
}

private fun Float.toDisplayPercent(): String = String.format("%.1f", this)
