package com.attendanceapp.data.repository

import com.attendanceapp.data.dao.StudentDao
import com.attendanceapp.data.model.StudentEntity
import kotlinx.coroutines.flow.Flow

class StudentRepository(private val studentDao: StudentDao) {

    fun getStudentsByClass(classId: Long): Flow<List<StudentEntity>> =
        studentDao.getStudentsByClass(classId)

    suspend fun addStudent(studentEntity: StudentEntity) {
        studentDao.insertStudent(studentEntity)
    }

    suspend fun updateStudent(studentEntity: StudentEntity) {
        studentDao.updateStudent(studentEntity)
    }

    suspend fun deleteStudent(studentId: Long) {
        studentDao.deleteStudent(studentId = studentId)
    }

    suspend fun deleteStudentsByClass(classId: Long)
    {
        studentDao.deleteStudentsByClass(classId)
    }

    suspend fun getStudentById(studentId: Long): StudentEntity? {
        return studentDao.getStudentById(studentId)
    }
}
