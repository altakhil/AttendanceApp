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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.attendanceapp.data.model.StudentEntity
import com.attendanceapp.ui.components.EditStudentDialog
import com.attendanceapp.ui.components.StudentItem
import com.attendanceapp.viewmodels.ManageStudentsViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageStudentsScreen(
    navController: NavController,
    classId: Long,
    viewModel: ManageStudentsViewModel
) {
    val students by viewModel.students.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val operationSuccess by viewModel.operationSuccess.collectAsState()

    var studentName by remember { mutableStateOf("") }
    var studentRollNo by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }

    LaunchedEffect(classId) {
        viewModel.fetchStudents(classId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Manage Students",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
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
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color.Cyan)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Roll No", fontSize = 18.sp, modifier = Modifier.weight(1f), color = Color.White)
                        Text("Name", fontSize = 18.sp, modifier = Modifier.weight(2f), color = Color.White)
                    }

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(students) { student ->
                            StudentItem(
                                student = student,
                                onEdit = { selectedStudent = student },
                                onDelete = { viewModel.deleteStudent(student) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = studentRollNo,
                        onValueChange = { studentRollNo = it },
                        label = { Text("Student Roll No", color = Color.White) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White)
                    )

                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text("Student Name", color = Color.White) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White)
                    )

                    Button(
                        onClick = {
                            if (studentName.isNotBlank() && studentRollNo.isNotBlank()) {
                                if (selectedStudent == null) {
                                    viewModel.addStudent(classId, studentName, studentRollNo)
                                }
                                studentName = ""
                                studentRollNo = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Cyan)
                    ) {
                        Text(if (selectedStudent == null) "Add Student" else "Update Student", color = Color.Black)
                    }
                }
            }
        }
    }

    selectedStudent?.let {
        EditStudentDialog(
            student = it,
            onDismiss = { selectedStudent = null },
            onConfirm = { updatedStudent ->
                viewModel.updateStudent(updatedStudent)
                selectedStudent = null
            }
        )
    }
}
