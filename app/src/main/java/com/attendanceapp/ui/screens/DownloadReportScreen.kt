package com.attendanceapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.attendanceapp.ui.components.DateRangePicker
import com.attendanceapp.viewmodels.DownloadReportViewModel
import kotlinx.coroutines.launch

@Composable
fun DownloadReportScreen(
    navController: NavController,
    viewModel: DownloadReportViewModel,
    classId: Long
) {
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DateRangePicker(
            startDate = startDate,
            endDate = endDate,
            onStartDateSelected = { startDate = it },
            onEndDateSelected = { endDate = it }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (startDate.isNotEmpty() && endDate.isNotEmpty()) {
                    coroutineScope.launch {
                        viewModel.generateAndShareReport(classId, startDate, endDate, context)
                    }
                } else {
                    Toast.makeText(context, "Please select both dates", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            Text("Generate & Share Report")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator()
        }
    }
}
