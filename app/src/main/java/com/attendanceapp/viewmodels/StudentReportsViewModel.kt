package com.attendanceapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class StudentAttendanceData(
    val studentId: Long, // Updated to studentId for querying
    val name: String,
    val attendancePercent: Double,
    val studentRollNo : String
)

class StudentReportsViewModel(
    private val repository: AttendanceRepository,
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _studentAttendance = MutableStateFlow<List<StudentAttendanceData>>(emptyList())
    val studentAttendance: StateFlow<List<StudentAttendanceData>> = _studentAttendance.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun fetchStudentAttendance(classId: Long) {
        viewModelScope.launch {
            println("Fetching attendance for classId: $classId")
            _isLoading.value = true

            repository.getAttendanceForClass(classId).collect { attendanceList ->
                println("Attendance list: $attendanceList") // Debug print

                // 1️⃣ Get unique dates when attendance was recorded
                val attendanceDays = attendanceList.map { it.date }.toSet()
                val totalAttendanceDays = attendanceDays.size // Avoids incorrect denominator

                // 2️⃣ Compute each student's attendance percentage
                val studentAttendanceMap = attendanceList
                    .groupBy { it.studentId }
                    .mapValues { (_, records) ->
                        val presentCount = records.count { it.status } // Count only "present" days
                        if (totalAttendanceDays > 0) (presentCount * 100.0) / totalAttendanceDays else 0.0
                    }

                // 3️⃣ Fetch student data
                val students = studentRepository.getStudentsByClass(classId).first() // Get from Flow
                println("Student list: $students") // Debug print

                // 4️⃣ Map students to their attendance data
                val studentAttendanceData = students.map { student ->
                    StudentAttendanceData(
                        studentId = student.studentId, // Updated
                        name = student.studentName,
                        attendancePercent = studentAttendanceMap[student.studentId] ?: 0.0,
                        studentRollNo = student.rollNo
                    )
                }.sortedBy { it.studentId } // Sorted by studentId now

                println("Final student attendance: $studentAttendanceData") // Debug print

                _studentAttendance.value = studentAttendanceData
                _isLoading.value = false
            }
        }
    }
}
