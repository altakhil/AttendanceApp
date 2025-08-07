package com.attendanceapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.attendanceapp.R
import com.attendanceapp.viewmodels.ClassDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassDetailScreen(
    navController: NavController,
    classId: Long,
    viewModel: ClassDetailViewModel
) {
    val classDetails by viewModel.classDetails.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(classId) {
        viewModel.fetchClassDetails(classId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Class Details", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDBDBDB))
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFDBDBDB))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1A2E)
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
                    )
                )
                .padding(padding)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF00E5FF))
            } else {
                classDetails?.let { classEntity ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            classEntity.className,
                            fontSize = 44.sp,
                            fontFamily = FontFamily(Font(R.font.montserrat_semibold)),
                            color = Color(0xFF00F9FF),
                            modifier = Modifier.padding(0.dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(0.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        )
                        {
                            Text("${classEntity.studentCount}", fontSize = 25.sp, fontFamily = FontFamily(Font(R.font.montserrat_bold)), color = Color(0xFF00F9FF))
                            Text("  Students", fontSize = 18.sp, color = Color(0xFF65769B), fontFamily = FontFamily(Font(R.font.montserrat_medium)))
                        }


                        Spacer(modifier = Modifier.height(32.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item {
                                FeatureCard("Take Attendance", R.drawable.take_attendance_icon) {
                                    viewModel.checkIfAttendanceExists(classId) { exists ->
                                        if (exists) showDialog = true
                                        else navController.navigate("${Screen.TakeAttendanceScreen.route}/$classId")
                                    }
                                }
                            }
                            item { FeatureCard("Manage Students", R.drawable.manage_students_icon) { navController.navigate("${Screen.ManageStudentScreen.route}/$classId") } }
                            item { FeatureCard("Class Attendance", R.drawable.class_attendance_icon) { navController.navigate("${Screen.ClassAttendanceScreen.route}/$classId") } }
                            item { FeatureCard("Student Attendance", R.drawable.student_attendance_icon) { navController.navigate("${Screen.StudentReportsScreen.route}/$classId") } }
                            item { FeatureCard("Download Report", R.drawable.download_report_icon) { navController.navigate("${Screen.DownloadReportScreen.route}/$classId") } }
                            item { FeatureCard("Class Data Import", R.drawable.download_report_icon) { navController.navigate("${Screen.ClassDataImportScreen.route}/$classId") } }
                            item {
                                FeatureCard("Delete Class", R.drawable.delete_class_icon, isDanger = true) {
                                    showDeleteDialog = true
                                }
                            }
                        }
                    }
                } ?: Text("Class not found", modifier = Modifier.align(Alignment.Center), color = Color.White)
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Attendance Already Taken") },
            text = { Text("Attendance for today has already been taken. Do you want to retake it?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteAttendanceForToday(classId) {
                        showDialog = false
                        navController.navigate("${Screen.TakeAttendanceScreen.route}/$classId")
                    }
                }) {
                    Text("Retake")
                }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirm Deletion") },
            text = { Text("Are you sure you want to delete this class? This action cannot be undone.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteClass(classId)
                    showDeleteDialog = false
                    navController.navigateUp()
                }, colors = ButtonDefaults.buttonColors(Color.Red)) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    iconRes: Int, // Added icon parameter
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isDanger) Color(0xFF9E0000) else Color(0xFF1A3B63),
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(1.dp)
            .shadow(4.dp, shape = RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = iconRes), // Load the icon
                contentDescription = null,
                modifier = Modifier.padding(1.dp).size(80.dp) // Adjust size as needed
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontFamily = FontFamily(Font(R.font.montserrat)),
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

