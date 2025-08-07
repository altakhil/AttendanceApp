package com.attendanceapp.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("class_table")
data class ClassEntity(

    @PrimaryKey(autoGenerate = true)
    val classId : Long = 0L,

    @ColumnInfo(name = "class_name")
    val className : String,

    @ColumnInfo(name = "student_count")
    var studentCount : Int = 0,

)