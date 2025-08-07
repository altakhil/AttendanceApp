package com.attendanceapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.attendanceapp.data.model.ClassEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ClassDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertClass(classEntity: ClassEntity)

    @Query("SELECT * FROM `class_table`")
    abstract fun getAllClasses(): Flow<List<ClassEntity>>

    @Query("SELECT * FROM `class_table` WHERE classId = :classId")
    abstract fun getClassById(classId: Long): Flow<ClassEntity>

    @Query("DELETE FROM `class_table` WHERE classId = :classId")
    abstract suspend fun deleteClass(classId: Long)

    @Update
    abstract suspend fun updateClass(classEntity: ClassEntity)

    @Query("UPDATE `class_table` SET student_count = student_count + 1 WHERE classId = :classId")
    abstract suspend fun incrementStudentCount(classId: Long)

    @Query("UPDATE `class_table` SET student_count = student_count - 1 WHERE classId = :classId")
    abstract suspend fun decrementStudentCount(classId: Long)

    @Query("UPDATE `class_table` SET student_count = 0 WHERE classId = :classId")
    abstract suspend fun resetStudentCount(classId: Long)

}