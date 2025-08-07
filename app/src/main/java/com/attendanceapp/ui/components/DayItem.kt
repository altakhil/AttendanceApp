package com.attendanceapp.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.attendanceapp.ui.screens.Screen
import java.time.LocalDate

@Composable
fun DayItem(
    date: LocalDate,
    attendancePercentage: Double?,
    classId: Long,
    isFuture: Boolean,
    isPast: Boolean,
    navController: NavController
) {
    val backgroundColor = when {
        isPast -> Color(0xFF424242) // Dark gray for past dates
        isFuture -> Color(0xFF37474F) // Muted blue-gray for future dates
        attendancePercentage != null && attendancePercentage >= 75 -> Color(0xFF00C853) // Neon green for high attendance
        attendancePercentage != null && attendancePercentage >= 50 -> Color(0xFFFFD600) // Bright yellow for medium attendance
        attendancePercentage != null -> Color(0xFFD50000) // Vibrant red for low attendance
        else -> Color(0xFF212121) // Almost black for neutral
    }


    Card(
        modifier = Modifier
            .padding(4.dp)
            .size(50.dp)
            .clickable {
                if (!isFuture) {
                    navController.navigate("${Screen.DayAttendanceScreen.route}/$classId/$date")
                }
            },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isFuture) Color.Gray else Color.Black
            )

            if (!isFuture) {
                Text(
                    text = attendancePercentage?.toInt()?.toString() ?: "--",
                    fontSize = 12.sp,
                    color = Color.Black
                )
            }
        }
    }
}