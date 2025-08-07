package com.attendanceapp.ui.screens

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.attendanceapp.viewmodels.ImportStudentsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportStudentsScreen(navController: NavController, classId: Long, viewModel: ImportStudentsViewModel) {
    val context = LocalContext.current
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var isImporting by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Import Students") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Button(onClick = { filePickerLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") }) {
                Text("Select Excel File")
            }

            Spacer(modifier = Modifier.height(8.dp))

            selectedFileUri?.let {
                Text("Selected File: ${it.lastPathSegment}")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    selectedFileUri?.let { uri ->
                        isImporting = true
                        viewModel.importStudentsFromExcel(context, uri, classId,
                            onSuccess = {
                                isImporting = false
                                Toast.makeText(context, "Students Imported Successfully", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            },
                            onError = { errorMsg ->
                                isImporting = false
                                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                },
                enabled = selectedFileUri != null && !isImporting
            ) {
                Text(if (isImporting) "Importing..." else "Import Students")
            }
        }
    }
}
