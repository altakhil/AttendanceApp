package com.attendanceapp.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Changed isPresent to be nullable so we can represent days when attendance wasn't taken.
data class AttendanceRecord(
    val date: String, // Format: yyyy-MM-dd
    val isPresent: Boolean? // null indicates attendance not taken
)

class StudentAttendanceDetailsViewModel(
    private val repository: AttendanceRepository,
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _attendanceRecords = MutableStateFlow<List<AttendanceRecord>>(emptyList())
    val attendanceRecords: StateFlow<List<AttendanceRecord>> = _attendanceRecords.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _studentName = MutableStateFlow("Student")
    val studentName: StateFlow<String> = _studentName.asStateFlow()

    fun fetchStudentAttendance(studentId: Long) {
        viewModelScope.launch {
            _isLoading.value = true

            // Retrieve student name
            _studentName.value = studentRepository.getStudentById(studentId)?.studentName ?: "Student"

            repository.getAttendanceForStudent(studentId).collect { allEntities ->

                // Convert AttendanceEntity to AttendanceRecord (No month filtering)
                val allRecords = allEntities.map { entity ->
                    AttendanceRecord(
                        date = entity.date,  // Assuming entity.date is "yyyy-MM-dd"
                        isPresent = entity.status
                    )
                }

                _attendanceRecords.value = allRecords
                Log.d("records", _attendanceRecords.value.toString())

                _isLoading.value = false
            }
        }
    }
}
