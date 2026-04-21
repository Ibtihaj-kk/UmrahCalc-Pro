package com.umrahcalc.pro.presentation.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.umrahcalc.pro.presentation.viewmodel.CalendarCity
import com.umrahcalc.pro.presentation.viewmodel.CalendarEvent
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

@Composable
fun CalendarGrid(
    month: YearMonth,
    events: List<CalendarEvent>,
    selectedDate: Long?,
    onDateSelected: (Long) -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now(ZoneOffset.UTC)
    val selectedLocalDate = selectedDate?.toLocalDate()
    val gridDates = buildCalendarGridDates(month)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(month) {
                var dragAmount = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragDelta ->
                        dragAmount += dragDelta
                    },
                    onDragEnd = {
                        when {
                            dragAmount > 120f -> onSwipeRight()
                            dragAmount < -120f -> onSwipeLeft()
                        }
                        dragAmount = 0f
                    }
                )
            },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { dayName ->
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.Center) {
                    androidx.compose.material3.Text(text = dayName)
                }
            }
        }

        gridDates.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { date ->
                    val occupyingEvents = if (date == null) emptyList() else {
                        events.filter { event ->
                            val checkIn = event.checkInDate.toLocalDate()
                            val checkOut = event.checkOutDate.toLocalDate()
                            !date.isBefore(checkIn) && date.isBefore(checkOut)
                        }
                    }
                    val touchingEvents = if (date == null) emptyList() else {
                        events.filter { event ->
                            val checkIn = event.checkInDate.toLocalDate()
                            val checkOut = event.checkOutDate.toLocalDate()
                            date == checkIn || date == checkOut
                        }
                    }
                    CalendarDayCell(
                        date = date,
                        isCurrentMonth = date?.month == month.month,
                        isSelected = date != null && date == selectedLocalDate,
                        isToday = date != null && date == today,
                        hasTravelEvent = occupyingEvents.any { it.city == CalendarCity.TRAVEL },
                        hasMakkahEvent = occupyingEvents.any { it.city == CalendarCity.MAKKAH },
                        hasMadinahEvent = occupyingEvents.any { it.city == CalendarCity.MADINAH },
                        hasCheckIn = touchingEvents.any { it.checkInDate.toLocalDate() == date },
                        hasCheckOut = touchingEvents.any { it.checkOutDate.toLocalDate() == date },
                        onClick = {
                            onDateSelected(
                                it.atStartOfDay()
                                    .toInstant(ZoneOffset.UTC)
                                    .toEpochMilli()
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun buildCalendarGridDates(month: YearMonth): List<LocalDate?> {
    val firstDay = month.atDay(1)
    val leadingEmptyDays = firstDay.dayOfWeek.value % 7
    val totalDays = month.lengthOfMonth()
    val dates = buildList {
        repeat(leadingEmptyDays) { add(null) }
        for (day in 1..totalDays) {
            add(month.atDay(day))
        }
        while (size % 7 != 0) {
            add(null)
        }
    }
    return dates
}

private fun Long.toLocalDate(): LocalDate {
    return Instant.ofEpochMilli(this)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
}
