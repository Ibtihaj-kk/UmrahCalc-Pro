package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.presentation.viewmodel.MonthlyProfit
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.floor

@Composable
fun ProfitTrendChart(
    data: List<MonthlyProfit>,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val maxValue = remember(data) {
        val revenueMax = data.maxOfOrNull { it.revenue } ?: BigDecimal.ZERO
        val profitMax = data.maxOfOrNull { it.profit } ?: BigDecimal.ZERO
        if (revenueMax >= profitMax) revenueMax else profitMax
    }
    val revenueColor = Color(0xFF81C784)
    val profitColor = Color(0xFF1B5E20)
    val labels = data.map { it.yearMonth.take(3) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        if (data.isEmpty()) return@detectTapGestures
                        val groupWidth = size.width / data.size
                        val tappedIndex = floor(offset.x / groupWidth).toInt().coerceIn(0, data.lastIndex)
                        selectedIndex = tappedIndex
                    }
                }
        ) {
            val paddingTop = 10.dp.toPx()
            val chartHeight = size.height - 40.dp.toPx()
            val groupWidth = if (data.isEmpty()) 0f else size.width / data.size.toFloat()
            val barWidth = groupWidth * 0.3f
            val maxFloat = maxValue.max(BigDecimal.ONE).toFloat()

            repeat(4) { index ->
                val y = paddingTop + (chartHeight / 3f) * index
                drawLine(
                    color = Color(0xFFE0E0E0),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            data.forEachIndexed { index, point ->
                val xStart = index * groupWidth
                val revenueHeight = chartHeight * (point.revenue.toFloat() / maxFloat)
                val profitHeight = chartHeight * (point.profit.toFloat() / maxFloat)
                val baseY = paddingTop + chartHeight
                val revenueLeft = xStart + groupWidth * 0.18f
                val profitLeft = revenueLeft + barWidth + groupWidth * 0.08f

                drawRoundRect(
                    color = revenueColor,
                    topLeft = Offset(revenueLeft, baseY - revenueHeight),
                    size = Size(barWidth, revenueHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = profitColor,
                    topLeft = Offset(profitLeft, baseY - profitHeight),
                    size = Size(barWidth, profitHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                if (selectedIndex == index) {
                    drawRoundRect(
                        color = Color(0x332E7D32),
                        topLeft = Offset(xStart + 2.dp.toPx(), paddingTop),
                        size = Size(groupWidth - 4.dp.toPx(), chartHeight),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = "Revenue ██",
                style = MaterialTheme.typography.labelMedium,
                color = revenueColor,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Profit ██",
                style = MaterialTheme.typography.labelMedium,
                color = profitColor,
                fontWeight = FontWeight.SemiBold
            )
        }

        selectedIndex?.let { index ->
            val point = data.getOrNull(index) ?: return@let
            Text(
                text = "${point.yearMonth}: Revenue PKR ${point.revenue.formatMoney()} • Profit PKR ${point.profit.formatMoney()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun BigDecimal.formatMoney(): String {
    val normalized = setScale(2, RoundingMode.HALF_UP).toPlainString()
    val integerPart = normalized.substringBefore('.')
    val fractionPart = normalized.substringAfter('.', "00")
    val sign = if (integerPart.startsWith("-")) "-" else ""
    val absInteger = integerPart.removePrefix("-")
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    return "$sign$absInteger.$fractionPart"
}
