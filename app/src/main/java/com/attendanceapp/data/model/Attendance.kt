package com.attendanceapp.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("attendance_table")
data class AttendanceEntity(

    @PrimaryKey(autoGenerate = true)
    val attendanceId : Long = 0L,

    @ColumnInfo(name = "student_id")
    val studentId : Long,

    @ColumnInfo(name = "class_id")
    val classId: Long,

    @ColumnInfo(name = "date")
    val date: String, //"YYYY-MM-DD"

    @ColumnInfo(name = "status")
    val status: Boolean

)