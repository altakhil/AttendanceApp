package com.attendanceapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HorizontalCalendar(
    month: YearMonth,
    attendanceByDate: Map<LocalDate, Double>,
    earliestDate: LocalDate?,
    classId: Long,
    navController: NavController
) {
    val today = LocalDate.now()
    val daysInMonth = month.lengthOfMonth()
    val startOfMonth = month.atDay(1)
    val dayOfWeekOffset = startOfMonth.dayOfWeek.value % 7 // Aligns the first day of the month

    val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Row for day names
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            daysOfWeek.forEach { day ->
                Text(text = day, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            // Empty slots before the first day
            items(dayOfWeekOffset) {
                Box(modifier = Modifier.size(50.dp)) // Empty box for alignment
            }

            // Days of the month
            items(daysInMonth) { dayIndex ->
                val date = startOfMonth.plusDays(dayIndex.toLong())

                val isPast = date < (earliestDate ?: today)
                val isFuture = date > today

                DayItem(
                    date = date,
                    attendancePercentage = attendanceByDate[date],
                    classId = classId,
                    isFuture = isFuture,
                    isPast = isPast,
                    navController = navController
                )
            }
        }
    }
}
