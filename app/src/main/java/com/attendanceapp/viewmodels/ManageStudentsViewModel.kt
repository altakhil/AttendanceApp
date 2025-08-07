package com.attendanceapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.model.StudentEntity
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.ClassRepository
import com.attendanceapp.data.repository.StudentRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ManageStudentsViewModel(
    private val studentRepository: StudentRepository,
    private val classRepository: ClassRepository,
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _students = MutableStateFlow<List<StudentEntity>>(emptyList())
    val students: StateFlow<List<StudentEntity>> = _students.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _operationSuccess = MutableStateFlow(false)
    val operationSuccess: StateFlow<Boolean> = _operationSuccess.asStateFlow()

    fun fetchStudents(classId: Long) {
        _isLoading.value = true
        viewModelScope.launch {
            studentRepository.getStudentsByClass(classId)
                .collect { studentList ->
                    _students.value = studentList
                    _isLoading.value = false
                }
        }
    }

    fun addStudent(classId: Long, studentName: String, studentRollNo: String) {
        viewModelScope.launch {
            val student = StudentEntity(classId = classId, studentName = studentName, rollNo = studentRollNo)
            studentRepository.addStudent(student)
            classRepository.incrementStudentCount(classId)
            _operationSuccess.value = true
        }
    }

    fun updateStudent(student: StudentEntity) {
        viewModelScope.launch {
            studentRepository.updateStudent(student)
            _operationSuccess.value = true
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            studentRepository.deleteStudent(student.studentId)
            classRepository.decrementStudentCount(student.classId)
            attendanceRepository.deleteAttendanceForStudent(studentId = student.studentId)
            _operationSuccess.value = true
        }
    }
}
