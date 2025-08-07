package com.attendanceapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.model.AttendanceEntity
import com.attendanceapp.data.model.StudentEntity
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TakeAttendanceViewModel(
    private val studentRepository: StudentRepository,
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _students = MutableStateFlow<List<StudentEntity>>(emptyList())
    val students: StateFlow<List<StudentEntity>> = _students

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex

    private val _attendanceMap = MutableStateFlow(mutableMapOf<Long, Int>()) // studentId -> status (1 = present, 0 = absent)
    val attendanceMap: StateFlow<Map<Long, Int>> = _attendanceMap

    private val _isAttendanceComplete = MutableStateFlow(false)
    val isAttendanceComplete: StateFlow<Boolean> = _isAttendanceComplete

    private val _isLoading = MutableStateFlow(true) // NEW: Loading state
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isSaving = MutableStateFlow(false) // NEW: Saving state
    val isSaving: StateFlow<Boolean> = _isSaving

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted

    fun markAttendance(studentId: Long, status: Int) {
        _attendanceMap.value = _attendanceMap.value.toMutableMap().apply {
            put(studentId, status)
        }

        if (_currentIndex.value < _students.value.size - 1) {
            _currentIndex.value++  // ✅ Move to the next student
        } else {
            _isCompleted.value = true  // ✅ Mark attendance as completed
        }
    }

    fun fetchStudents(classId: Long) {
        _isLoading.value = true
        viewModelScope.launch {
            studentRepository.getStudentsByClass(classId).collect { studentList ->
                _students.value = studentList
                _currentIndex.value = 0
                _attendanceMap.value = mutableMapOf() // Reset attendance map
                _isAttendanceComplete.value = false
                _isLoading.value = false
            }
        }
    }

    fun goBack() {
        if (_currentIndex.value > 0) {
            _currentIndex.value -= 1
        }
    }

    fun saveAttendance(classId: Long) {
        _isSaving.value = true
        viewModelScope.launch {
            val date = dateFormat.format(Date())
            val attendanceList = _attendanceMap.value.map { (studentId, status) ->
                AttendanceEntity(
                    classId = classId,
                    studentId = studentId,
                    date = date,
                    status = status == 1
                )
            }
            attendanceList.forEach { attendance ->
                attendanceRepository.insertAttendance(attendance) // Insert one by one
            }
            _isCompleted.value = false
            _isSaving.value = false
        }
    }

    fun toggleAttendance(studentId: Long) {
        _attendanceMap.value = _attendanceMap.value.mapValues { (id, status) ->
            if (id == studentId) 1 - status else status
        } as MutableMap<Long, Int>
    }

}
