package com.attendanceapp.data.repository

import com.attendanceapp.data.dao.AttendanceDao
import com.attendanceapp.data.model.AttendanceEntity
import com.attendanceapp.data.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow

class AttendanceRepository(private val attendanceDao: AttendanceDao) {

    fun getAttendanceForClassByDate(classId: Long, date: String): Flow<List<AttendanceEntity>> =
        attendanceDao.getAttendanceForClassByDate(classId, date)

    suspend fun insertAttendance(attendanceEntity: AttendanceEntity) {
        attendanceDao.insertAttendance(attendanceEntity)
    }

    suspend fun updateAttendance(attendanceEntity: AttendanceEntity) {
        attendanceDao.updateAttendance(attendanceEntity)
    }

    suspend fun getTotalPresentCountByClassAndDate(classId: Long, date: String): Flow<Int> {
        return attendanceDao.getTotalPresentCount(classId, date)
    }

    suspend fun getTotalAbsentCountByClassAndDate(classId: Long, date: String): Flow<Int> {
        return attendanceDao.getTotalAbsentCount(classId, date)
    }

    suspend fun deleteAttendanceForClass(classId: Long) {
        attendanceDao.deleteAttendanceForClass(classId)
    }

    fun getAttendanceForStudent(studentId : Long): Flow<List<AttendanceEntity>> {
        return attendanceDao.getAttendanceForStudent(studentId)
    }

    suspend fun deleteAttendanceForStudent(studentId: Long)
    {
        attendanceDao.deleteAttendanceForStudent(studentId)
    }

    fun getAttendanceForClass(classId: Long):  Flow<List<AttendanceEntity>>{
        return attendanceDao.getAttendanceForClass(classId = classId)
    }

    suspend fun doesAttendanceExist(classId: Long, today: String): Boolean {
        return attendanceDao.doesAttendanceExist(classId, today)
    }

    suspend fun deleteAttendanceByDate(classId: Long, today: String) {
        attendanceDao.deleteAttendanceByDate(classId,today)
    }

    suspend fun getAttendanceRecords(classId: Long, startDate : String, endDate : String): Flow<List<AttendanceRecord>> {
        return attendanceDao.getAttendanceRecords(classId = classId, startDate = startDate, endDate = endDate)
    }

}
