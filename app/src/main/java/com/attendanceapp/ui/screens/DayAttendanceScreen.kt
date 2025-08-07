package com.attendanceapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.attendanceapp.viewmodels.DayAttendanceViewModel

@Composable
fun DayAttendanceScreen(
    navController: NavController,
    classId: Long,
    date: String,
    viewModel: DayAttendanceViewModel
) {
    val studentAttendance by viewModel.studentAttendance.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
    )

    LaunchedEffect(Unit) {
        viewModel.fetchAttendanceForDay(classId, date)
    }

    // **Background color & padding**
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column {
            // **Custom Top Bar (No Scaffold)**
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Attendance on $date",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    val totalStudents = studentAttendance.size
                    val presentStudents = studentAttendance.count { it.second } // Counting students marked as present

                    // **Attendance Summary Row**
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .background(Color(0xFF0F3460), shape = MaterialTheme.shapes.medium)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Present: $presentStudents / $totalStudents",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }




                    items(studentAttendance) { (studentName, isPresent) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF0F3460)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = studentName,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isPresent) "✅ Present" else "❌ Absent",
                                    color = if (isPresent) Color(0xFF00E676) else Color(0xFFFF1744), // Neon Green / Red
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
