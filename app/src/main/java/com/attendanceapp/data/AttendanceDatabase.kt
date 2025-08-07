package com.attendanceapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.attendanceapp.data.dao.AttendanceDao
import com.attendanceapp.data.dao.ClassDao
import com.attendanceapp.data.dao.StudentDao
import com.attendanceapp.data.model.AttendanceEntity
import com.attendanceapp.data.model.ClassEntity
import com.attendanceapp.data.model.StudentEntity

@Database(
    entities = [ClassEntity::class, StudentEntity::class, AttendanceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AttendanceDatabase : RoomDatabase() {

    abstract fun classDao(): ClassDao
    abstract fun studentDao(): StudentDao
    abstract fun attendanceDao(): AttendanceDao
}
