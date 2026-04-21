package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun CalendarDayCell(
    date: LocalDate?,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    isToday: Boolean,
    hasTravelEvent: Boolean,
    hasMakkahEvent: Boolean,
    hasMadinahEvent: Boolean,
    hasCheckIn: Boolean,
    hasCheckOut: Boolean,
    onClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        !isCurrentMonth -> Color.Transparent
        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        hasTravelEvent -> Color(0xFFFFF3E0)
        hasMakkahEvent -> Color(0xFFE8F5E9)
        hasMadinahEvent -> Color(0xFFE3F2FD)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .height(64.dp)
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .border(
                width = if (isToday) 2.dp else 0.dp,
                color = if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (date != null) {
                    Modifier.clickable { onClick(date) }
                } else {
                    Modifier
                }
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (date != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .then(
                            if (isSelected) {
                                Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .then(
                            if (isToday) {
                                Modifier.background(Color.Transparent, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        color = when {
                            !isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                    )
                }

                if (hasTravelEvent || hasMakkahEvent || hasMadinahEvent) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = when {
                                    hasTravelEvent -> Color(0xFFEF6C00)
                                    hasMakkahEvent -> Color(0xFF2E7D32)
                                    else -> Color(0xFF1565C0)
                                },
                                shape = CircleShape
                            )
                            .height(8.dp)
                            .fillMaxWidth(0.18f)
                    )
                }

                if (hasCheckIn || hasCheckOut) {
                    Text(
                        text = when {
                            hasCheckIn && hasCheckOut -> "IN/OUT"
                            hasCheckIn -> "IN"
                            else -> "OUT"
                        },
                        color = if (hasCheckIn) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

    }
}
