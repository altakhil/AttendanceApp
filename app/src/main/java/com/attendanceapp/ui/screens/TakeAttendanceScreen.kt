package com.attendanceapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.attendanceapp.R
import com.attendanceapp.viewmodels.TakeAttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TakeAttendanceScreen(
    navController: NavController,
    classId: Long,
    viewModel: TakeAttendanceViewModel
) {
    val students by viewModel.students.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isCompleted by viewModel.isCompleted.collectAsState()

    LaunchedEffect(classId) {
        viewModel.fetchStudents(classId)
    }

    LaunchedEffect(isCompleted) {
        if (isCompleted) {
            navController.navigate("${Screen.ConfirmAttendanceScreen.route}/$classId")
        }
    }

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
    )
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Take Attendance", fontSize = 24.sp, color = Color(0xFFDBDBDB), fontWeight = FontWeight.Bold, fontFamily = FontFamily(
                    Font(R.font.montserrat_medium)
                )
                )},
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1A2E),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> CircularProgressIndicator(color = Color(0xFF1B9C85))
                students.isEmpty() -> Text(
                    "No students found!",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                currentIndex < students.size -> {
                    val student = students[currentIndex]
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(32.dp),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Text(
                            "Student ${currentIndex + 1} of ${students.size}",
                            color = Color(0xFFB9FCC7),
                            fontSize = 24.sp,
                            fontFamily = FontFamily(
                                Font(R.font.montserrat_semibold))

                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically


                        ) {
                            Text(
                                "Roll No  ",
                                fontSize = 20.sp,
                                color = Color(0xFFDBDBDB),
                                fontFamily = FontFamily(
                                    Font(R.font.montserrat_medium))
                            )

                            Text(
                                text = student.rollNo,
                                fontSize = 40.sp,
                                color = Color(0xFF00F9FF),
                                fontFamily = FontFamily(
                                    Font(R.font.montserrat_bold))
                            )
                        }


                        // ✅ Neon glow effect for long names
                        Text(
                            student.studentName,
                            fontSize = 50.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00F9FF),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            fontFamily = FontFamily(
                                Font(R.font.montserrat_bold))
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(32.dp),
                            modifier = Modifier.padding(top = 24.dp)
                        ) {
                            Button(
                                onClick = { viewModel.markAttendance(student.studentId, 0) },
                                shape = RoundedCornerShape(64.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFD33C3C),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(160.dp)
                            ) {
                                Text("ABSENT", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF4B0B0))
                            }

                            Button(
                                onClick = { viewModel.markAttendance(student.studentId, 1) },
                                shape = RoundedCornerShape(64.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF46BC5F),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(160.dp)
                            ) {
                                Text("PRESENT", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB9FCC7))
                            }


                        }
                    }
                }
            }
        }
    }
}
