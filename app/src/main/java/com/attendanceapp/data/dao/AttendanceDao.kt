package com.attendanceapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.attendanceapp.data.model.AttendanceEntity
import com.attendanceapp.data.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAttendance(attendance: AttendanceEntity)

    @Query("SELECT * FROM `attendance_table` WHERE class_id = :classId AND date = :date")
    abstract fun getAttendanceForClassByDate(classId: Long, date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT COUNT(*) FROM `attendance_table` WHERE class_id = :classId AND date = :date AND status = 1")
    abstract fun getTotalPresentCount(classId: Long, date: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM `attendance_table` WHERE class_id = :classId AND date = :date AND status = 0")
    abstract fun getTotalAbsentCount(classId: Long, date: String): Flow<Int>

    @Query("DELETE FROM `attendance_table` WHERE class_id = :classId")
    abstract suspend fun deleteAttendanceForClass(classId: Long)

    @Update
    abstract suspend fun updateAttendance(attendance: AttendanceEntity)

    @Query("SELECT * FROM `attendance_table` WHERE student_id = :studentId")
    abstract fun getAttendanceForStudent(studentId: Long): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM `attendance_table` WHERE class_id = :classId")
    abstract fun getAttendanceForClass(classId: Long): Flow<List<AttendanceEntity>>

    @Query("SELECT COUNT(*) > 0 FROM `attendance_table` WHERE class_id = :classId AND date = :today")
    abstract suspend fun doesAttendanceExist(classId: Long, today: String): Boolean

    @Query("DELETE FROM `attendance_table` WHERE class_id = :classId AND date = :today")
    abstract suspend fun deleteAttendanceByDate(classId: Long, today: String)

    @Query("SELECT s.student_rollno, s.student_name, a.date, a.status FROM `attendance_table` a JOIN `student_table` s ON a.student_id = s.studentId WHERE a.class_id = :classId AND a.date BETWEEN :startDate AND :endDate ORDER BY a.date ASC")
    abstract fun getAttendanceRecords(classId: Long, startDate: String, endDate: String): Flow<List<AttendanceRecord>>

    @Query("DELETE FROM `attendance_table` WHERE student_id = :studentId")
    abstract suspend fun deleteAttendanceForStudent(studentId: Long)
}


