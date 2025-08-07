package com.attendanceapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.attendanceapp.R
import com.attendanceapp.data.model.ClassEntity

@Composable
fun ClassCard(classEntity: ClassEntity, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp)
    ) {
        // Image acting as a Button
        Image(
            painter = painterResource(id = R.drawable.blue_banner_v3),
            contentDescription = "Class Background",
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onClick() }, // Image itself acts as a button
            contentScale = ContentScale.Crop
        )

        // Text content over the image
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = classEntity.className,
                fontSize = 25.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${classEntity.studentCount}",
                    fontSize = 20.sp,
                    color = Color.White
                )
                Text(
                    text = "  Students",
                    fontSize = 14.sp,
                    color = Color.LightGray
                )
            }
        }
    }
}

