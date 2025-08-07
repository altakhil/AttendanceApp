package com.attendanceapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.attendanceapp.viewmodels.AddClassViewModel
import com.attendanceapp.R // Replace with your actual resource

@Composable
fun AddClassScreen(
    navController: NavController,
    addClassViewModel: AddClassViewModel
) {
    var className by remember { mutableStateOf(TextFieldValue("")) }
    val isLoading by addClassViewModel.isLoading.collectAsState()

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .wrapContentHeight()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF545ee3), Color(0xFF59f0ed))
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))


            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                "Create a New Class",
                fontSize = 22.sp,
                color = Color.White
            )

            Text(
                "Organize your students efficiently.",
                fontSize = 14.sp,
                color = Color(0xFF51ed5e)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Input field
            OutlinedTextField(
                value = className,
                onValueChange = { className = it },
                label = { Text("Class Name", color = Color(0xFF00FFFF)) },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Button
            Button(
                onClick = {
                    addClassViewModel.addClass(className.text) {
                        navController.popBackStack()
                    }
                },
                enabled = className.text.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF39FF14)),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.Black)
                } else {
                    Text("Create Class", color = Color.Black, fontSize = 18.sp)
                }
            }
        }
    }
}
