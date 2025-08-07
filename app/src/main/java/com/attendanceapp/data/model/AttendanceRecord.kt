package com.attendanceapp.data.model

import androidx.room.ColumnInfo

data class AttendanceRecord(

    @ColumnInfo(name = "student_rollno")
    val rollNo: String,

    @ColumnInfo(name = "student_name")
    val name: String,

    @ColumnInfo(name = "date")
    val date: String,

    @ColumnInfo(name = "status")
    val status: Boolean
)
