package com.attendanceapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.attendanceapp.data.model.StudentEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class StudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertStudent(student: StudentEntity)

    @Query("SELECT * FROM `student_table` WHERE class_id = :classId")
    abstract fun getStudentsByClass(classId: Long): Flow<List<StudentEntity>>

    @Query("SELECT * FROM `student_table` WHERE studentId = :studentId")
    abstract suspend fun getStudentById(studentId: Long): StudentEntity?

    @Update
    abstract suspend fun updateStudent(student: StudentEntity)

    @Query("DELETE FROM `student_table` WHERE studentId = :studentId")
    abstract suspend fun deleteStudent(studentId : Long)

    @Query("DELETE FROM `student_table` WHERE class_id = :classId")
    abstract suspend fun deleteStudentsByClass(classId: Long)


}
