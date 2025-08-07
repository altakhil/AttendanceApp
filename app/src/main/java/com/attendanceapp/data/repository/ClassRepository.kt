package com.attendanceapp.data.repository

import com.attendanceapp.data.dao.ClassDao
import com.attendanceapp.data.model.ClassEntity
import kotlinx.coroutines.flow.Flow

class ClassRepository(private val classDao: ClassDao) {

    fun getAllClasses(): Flow<List<ClassEntity>> = classDao.getAllClasses()

    suspend fun incrementStudentCount(classId: Long)
    {
        classDao.incrementStudentCount(classId)
    }

    suspend fun decrementStudentCount(classId: Long)
    {
        classDao.decrementStudentCount(classId)
    }



    suspend fun insertClass(classEntity: ClassEntity) {
        classDao.insertClass(classEntity)
    }

    suspend fun updateClass(classEntity: ClassEntity) {
        classDao.updateClass(classEntity)
    }

    suspend fun deleteClass(classId: Long) {
        classDao.deleteClass(classId)
    }

    fun getClassById(classId: Long): Flow<ClassEntity> {
        return classDao.getClassById(classId)
    }

    suspend fun resetStudentCount(classId: Long){
        classDao.resetStudentCount(classId)

    }

}
