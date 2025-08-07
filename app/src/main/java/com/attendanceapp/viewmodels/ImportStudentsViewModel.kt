package com.attendanceapp.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.model.StudentEntity
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.ClassRepository
import com.attendanceapp.data.repository.StudentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream

class ImportStudentsViewModel(
    private val studentRepository: StudentRepository,
    private val classRepository: ClassRepository,
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    fun importStudentsFromExcel(
        context: Context,
        fileUri: Uri,
        classId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) { // 🔹 Move work to IO thread
            try {

                //remove previous data for this class
                studentRepository.deleteStudentsByClass(classId)
                attendanceRepository.deleteAttendanceForClass(classId)
                classRepository.resetStudentCount(classId)


                context.contentResolver.openInputStream(fileUri)?.use { inputStream ->
                    val students = parseExcel(inputStream, classId)

                    for (student in students) {
                        studentRepository.addStudent(student) // 🔹 Runs in background now
                        classRepository.incrementStudentCount(classId)
                    }

                    withContext(Dispatchers.Main) {
                        onSuccess() // 🔹 Switch back to UI thread
                    }
                } ?: withContext(Dispatchers.Main) { onError("Failed to read the file") }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { onError("Error importing students: ${e.message}") }
            }
        }
    }

    private fun parseExcel(inputStream: InputStream, classId: Long): List<StudentEntity> {
        val workbook = WorkbookFactory.create(inputStream)
        val sheet = workbook.getSheetAt(0)
        val students = mutableListOf<StudentEntity>()

        for (row in sheet.drop(1)) { // Skipping header row
            val rollNoCell = row.getCell(0)
            val nameCell = row.getCell(1)

            val rollNo = when (rollNoCell.cellType) {
                CellType.NUMERIC -> rollNoCell.numericCellValue.toLong().toString() // 🔹 Convert number to string
                CellType.STRING -> rollNoCell.stringCellValue.trim()
                else -> continue // Skip invalid rows
            }

            val name = nameCell?.stringCellValue?.trim() ?: continue

            students.add(StudentEntity(studentName = name, rollNo = rollNo, classId = classId))
        }

        return students
    }

}
