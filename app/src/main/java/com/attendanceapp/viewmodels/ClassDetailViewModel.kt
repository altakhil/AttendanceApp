package com.attendanceapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.model.ClassEntity
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.ClassRepository
import com.attendanceapp.data.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClassDetailViewModel(
    private val classRepository: ClassRepository,
    private val attendanceRepository: AttendanceRepository,
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _classDetails = MutableStateFlow<ClassEntity?>(null)
    val classDetails: StateFlow<ClassEntity?> = _classDetails.asStateFlow()

    fun fetchClassDetails(classId: Long) {
        viewModelScope.launch {
            classRepository.getClassById(classId)
                .collect { classEntity ->
                    _classDetails.value = classEntity
                    _isLoading.value = false
                }
        }
    }

    fun deleteClass(classId: Long) {
        viewModelScope.launch {

            attendanceRepository.deleteAttendanceForClass(classId)
            studentRepository.getStudentsByClass(classId)
            classRepository.deleteClass(classId)
        }
    }

    fun checkIfAttendanceExists(classId: Long, callback: (Boolean) -> Unit) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val exists = attendanceRepository.doesAttendanceExist(classId, today)
            fetchClassDetails(classId)
            callback(exists)
        }
    }

    fun deleteAttendanceForToday(classId: Long, onComplete: () -> Unit) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            attendanceRepository.deleteAttendanceByDate(classId, today)
            fetchClassDetails(classId)
            onComplete()
        }
    }

}
