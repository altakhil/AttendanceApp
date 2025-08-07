package com.attendanceapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DayAttendanceViewModel(
    private val repository: AttendanceRepository,
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _studentAttendance = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList())
    val studentAttendance: StateFlow<List<Pair<String, Boolean>>> = _studentAttendance

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun fetchAttendanceForDay(classId: Long, date: String) {
        viewModelScope.launch {
            _isLoading.value = true

            val attendanceList = repository.getAttendanceForClassByDate(classId, date).first()

            val studentMap = attendanceList.mapNotNull { attendance ->
                val student = studentRepository.getStudentById(attendance.studentId)
                student?.studentName?.let { it to attendance.status }
            }

            _studentAttendance.value = studentMap
            _isLoading.value = false
        }
    }


}
