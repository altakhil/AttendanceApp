package com.attendanceapp.data.model


import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("student_table")
data class StudentEntity(

    @PrimaryKey(autoGenerate = true)
    val studentId : Long = 0L,

    @ColumnInfo(name = "student_name")
    val studentName : String,

    @ColumnInfo(name = "student_rollno")
    val rollNo: String,

    @ColumnInfo(name = "class_id")
    val classId: Long

)