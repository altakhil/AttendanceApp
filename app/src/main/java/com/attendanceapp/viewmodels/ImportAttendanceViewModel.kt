package com.attendanceapp.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.model.AttendanceEntity
import com.attendanceapp.data.model.StudentEntity
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.ClassRepository
import com.attendanceapp.data.repository.StudentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.apache.poi.ss.usermodel.DateUtil
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.text.SimpleDateFormat
import java.util.Locale

class ImportAttendanceViewModel(
    private val attendanceRepository: AttendanceRepository,
    private val studentRepository: StudentRepository,
    private val classRepository: ClassRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _importSuccess = MutableStateFlow<Boolean?>(null) // ✅ Use nullable Boolean
    val importSuccess: StateFlow<Boolean?> = _importSuccess


    fun importAttendance(context: Context, fileUri: Uri, classId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {

                //remove all existing data for the class
                classRepository.resetStudentCount(classId)
                studentRepository.deleteStudentsByClass(classId)
                attendanceRepository.deleteAttendanceForClass(classId)



                context.contentResolver.openInputStream(fileUri)?.use { inputStream ->
                    Log.d("ImportAttendance", "File opened successfully")

                    val workbook = WorkbookFactory.create(inputStream)
                    try {
                        val sheet = workbook.getSheetAt(0)

                        // Force clear old data before import
                        _importSuccess.value = null

                        val students = parseStudents(sheet, classId)
                        Log.d("ImportAttendance", "Parsed ${students.size} students")

                        students.forEach { student ->
                            studentRepository.addStudent(student)
                            classRepository.incrementStudentCount(classId)
                        }

                        // 🔥 Force reload students from DB
                        val studentList = studentRepository.getStudentsByClass(classId)
                            .firstOrNull() ?: emptyList()
                        Log.d("ImportAttendance", "Fetched ${studentList.size} students from DB")

                        val attendanceRecords = parseAttendance(sheet, studentList, classId)
                        Log.d("ImportAttendance", "Parsed ${attendanceRecords.size} attendance records")

                        attendanceRecords.forEach { record ->
                            attendanceRepository.insertAttendance(record)
                        }

                        // 🔥 Ensure new success state is updated
                        _importSuccess.value = true
                    } catch (e: Exception) {
                        Log.e("ImportAttendance", "Error: ${e.message}", e)
                        _importSuccess.value = true
                    } finally {
                        workbook.close()  // ✅ Properly closes the workbook
                        Log.d("ImportAttendance", "Workbook closed")
                    }
                } ?: run {
                    Log.e("ImportAttendance", "Failed to open file")
                    _importSuccess.value = true
                }


            } catch (e: Exception) {
                Log.e("ImportAttendance", "Error: ${e.message}", e)
                _importSuccess.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun parseStudents(sheet: org.apache.poi.ss.usermodel.Sheet, classId: Long): List<StudentEntity> {
        val students = mutableListOf<StudentEntity>()

        for (i in 1 until sheet.physicalNumberOfRows) {
            val row = sheet.getRow(i) ?: continue
            val rollNo = row.getCell(0)?.toString()?.trim() ?: continue
            val name = row.getCell(1)?.toString()?.trim() ?: continue

            students.add(StudentEntity(studentName = name, rollNo = rollNo, classId = classId))
        }

        return students
    }

    private fun parseAttendance(
        sheet: org.apache.poi.ss.usermodel.Sheet,
        students: List<StudentEntity>,
        classId: Long
    ): List<AttendanceEntity> {
        val attendanceRecords = mutableListOf<AttendanceEntity>()
        val headerRow = sheet.getRow(0) ?: return emptyList()

        val dateColumns = (2 until headerRow.physicalNumberOfCells).toList()
        val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        for (i in 1 until sheet.physicalNumberOfRows) {
            val row = sheet.getRow(i) ?: continue
            val rollNo = row.getCell(0)?.toString()?.trim() ?: continue

            val student = students.find { it.rollNo == rollNo } ?: continue

            dateColumns.forEach { colIndex ->
                val cell = headerRow.getCell(colIndex)
                val rawDate = cell?.toString()?.trim()

                val formattedDate = try {
                    when {
                        cell?.cellType == org.apache.poi.ss.usermodel.CellType.NUMERIC && DateUtil.isCellDateFormatted(cell) -> {
                            dateFormatter.format(cell.dateCellValue)
                        }
                        rawDate != null -> {
                            dateFormatter.parse(rawDate)
                            rawDate
                        }
                        else -> null
                    }
                } catch (e: Exception) {
                    Log.e("ImportAttendance", "Invalid date format at row $i, column $colIndex")
                    null
                }

                val status = row.getCell(colIndex)?.toString()?.trim() ?: "A" // Default Absent

                if (formattedDate != null) {
                    attendanceRecords.add(
                        AttendanceEntity(
                            studentId = student.studentId,
                            date = formattedDate,
                            status = status == "P",
                            classId = classId
                        )
                    )
                } else {
                    Log.e("ImportAttendance", "Skipping row $i due to date parsing error")
                }
            }
        }
        return attendanceRecords
    }

    fun resetState() {
        _importSuccess.value = null
    }

}
