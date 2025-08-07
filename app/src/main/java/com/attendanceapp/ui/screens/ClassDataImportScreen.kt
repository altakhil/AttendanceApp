package com.attendanceapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassDataImportScreen(navController: NavController, classId: Long) {
    var showStudentImportDialog by remember { mutableStateOf(false) }
    var showAttendanceImportDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Import Data") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ImportOption("Import Students") { showStudentImportDialog = true }
            Spacer(modifier = Modifier.height(16.dp))
            ImportOption("Import/Restore Attendance") { showAttendanceImportDialog = true }
        }
    }

    // Confirmation Dialog for Importing Students
    if (showStudentImportDialog) {
        AlertDialog(
            onDismissRequest = { showStudentImportDialog = false },
            title = { Text("Confirm Student Import") },
            text = {
                Text(
                    "Importing new students will permanently erase the existing student data and attendance records. " +
                            "This action cannot be undone. Do you wish to continue?"
                )
            },
            confirmButton = {
                Button(onClick = {
                    showStudentImportDialog = false
                    navController.navigate("${Screen.ImportStudentsScreen.route}/$classId")
                }) {
                    Text("Yes, Proceed")
                }
            },
            dismissButton = {
                Button(onClick = { showStudentImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirmation Dialog for Importing/Restoring Attendance
    if (showAttendanceImportDialog) {
        AlertDialog(
            onDismissRequest = { showAttendanceImportDialog = false },
            title = { Text("Confirm Attendance Import") },
            text = {
                Text(
                    "Uploading new attendance data will replace the existing records. " +
                            "The newly uploaded data will be treated as the primary attendance record. " +
                            "Are you sure you want to proceed?"
                )
            },
            confirmButton = {
                Button(onClick = {
                    showAttendanceImportDialog = false
                    navController.navigate("${Screen.ImportOrRestoreAttendanceScreen.route}/$classId")
                }) {
                    Text("Yes, Continue")
                }
            },
            dismissButton = {
                Button(onClick = { showAttendanceImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ImportOption(text: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = text, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}
