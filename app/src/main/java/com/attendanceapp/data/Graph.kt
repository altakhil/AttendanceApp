package com.attendanceapp.data

import android.content.Context
import androidx.room.Room
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.ClassRepository
import com.attendanceapp.data.repository.StudentRepository

object Graph {

    lateinit var database: AttendanceDatabase

    val classRepository by lazy {
        ClassRepository(database.classDao())
    }

    val studentRepository by lazy {
        StudentRepository(database.studentDao())
    }

    val attendanceRepository by lazy {
        AttendanceRepository(database.attendanceDao())
    }

    fun provide(context: Context) {
        database = Room.databaseBuilder(
            context,
            AttendanceDatabase::class.java,
            "attendance.db"
        ).build()
    }
}
