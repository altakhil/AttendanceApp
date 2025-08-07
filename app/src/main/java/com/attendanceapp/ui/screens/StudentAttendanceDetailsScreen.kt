package com.attendanceapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.attendanceapp.viewmodels.StudentAttendanceDetailsViewModel
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAttendanceDetailsScreen(
    navController: NavController,
    studentId: Long,
    viewModel: StudentAttendanceDetailsViewModel,
) {
    val attendanceRecords by viewModel.attendanceRecords.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val studentName by viewModel.studentName.collectAsState()
    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    val today = LocalDate.now()

    val attendanceMap = attendanceRecords.associate { LocalDate.parse(it.date) to it.isPresent }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
    )

    LaunchedEffect(Unit) {
        viewModel.fetchStudentAttendance(studentId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1A2E),
                    titleContentColor = Color.White
                ),
                title = { Text("Attendance Details for $studentName") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                MonthNavigationBar(
                    selectedMonth = selectedMonth,
                    onPreviousMonth = { selectedMonth = selectedMonth.minusMonths(1) },
                    onNextMonth = {
                        if (selectedMonth < YearMonth.now()) {
                            selectedMonth = selectedMonth.plusMonths(1)
                        }
                    }
                )
                CalendarView(selectedMonth, attendanceMap, today)
            }

            // **Added Progress Indicator (Centered)**
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f)), // Dim background
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }
    }
}


@Composable
fun MonthNavigationBar(selectedMonth: YearMonth, onPreviousMonth: () -> Unit, onNextMonth: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Month", tint = Color.White)
        }
        Text(
            text = "${selectedMonth.month} ${selectedMonth.year}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        IconButton(onClick = onNextMonth) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Month", tint = Color.White)
        }
    }
}

@Composable
fun CalendarView(month: YearMonth, attendanceMap: Map<LocalDate, Boolean?>, today: LocalDate) {
    val daysInMonth = month.lengthOfMonth()
    val startOfMonth = month.atDay(1)
    val dayOfWeekOffset = startOfMonth.dayOfWeek.value % 7 // Adjust for Monday start (1 = Monday, ..., 7 = Sunday)

    val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Column(modifier = Modifier.padding(16.dp)) {
        // Row for day names
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            daysOfWeek.forEach { day ->
                Text(text = day, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.padding(top = 8.dp)) {
            // Empty slots before the first day of the month
            items(dayOfWeekOffset) {
                Box(modifier = Modifier.size(50.dp))
            }

            // Days of the month
            items(daysInMonth) { dayIndex ->
                val date = startOfMonth.plusDays(dayIndex.toLong())
                val isPast = date <= today
                // Get attendanceStatus which may be null if no attendance was taken
                val attendanceStatus = attendanceMap[date]
                DayItem(date = date, attendanceStatus = attendanceStatus, isPast = isPast)
            }
        }
    }
}

@Composable
fun DayItem(date: LocalDate, attendanceStatus: Boolean?, isPast: Boolean) {
    // Determine background color based on attendance status:
    // • Future dates use a muted color.
    // • Past dates with no attendance record use a neutral color.
    // • True = present (green), false = absent (red).
    val backgroundColor = when {
        !isPast -> Color(0xFF546E7A)
        attendanceStatus == null -> Color(0xFF212121) // Neutral color for no attendance taken
        attendanceStatus == true -> Color(0xFF81C784)
        attendanceStatus == false -> Color(0xFFEF9A9A)
        else -> Color(0xFF212121)
    }

    Card(
        modifier = Modifier
            .padding(4.dp)
            .size(50.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val textColor = if (isPast) Color.White else Color.Black
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            // Show a placeholder if attendance wasn't taken for past dates
            if (isPast && attendanceStatus == null) {
                Text(text = "--", fontSize = 10.sp, color = textColor)
            }
        }
    }
}
