package com.attendanceapp.viewmodels

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.attendanceapp.data.model.AttendanceRecord
import com.attendanceapp.data.repository.AttendanceRepository
import com.attendanceapp.data.repository.ClassRepository
import com.attendanceapp.excel.DeleteFileWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class DownloadReportViewModel(
    private val repository: AttendanceRepository,
    private val classRepository: ClassRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun generateAndShareReport(classId: Long, startDate: String, endDate: String, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true

            // 🔥 Get Class Name
            val className = classRepository.getClassById(classId)
                .firstOrNull()?.className ?: "UnknownClass"

            val formattedStartDate = formatDateForRoom(startDate)
            val formattedEndDate = formatDateForRoom(endDate)

            // 🔥 Get Attendance Records
            val attendanceRecords = repository.getAttendanceRecords(classId, formattedStartDate, formattedEndDate)
                .firstOrNull().orEmpty()

            if (attendanceRecords.isEmpty()) {
                _isLoading.value = false
                Toast.makeText(context, "No attendance records found for the selected date range.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            // 🔥 Generate Excel File
            val fileUri = generateExcelReport(attendanceRecords, className, formattedStartDate, formattedEndDate, context)

            // 🔥 Share File
            shareReport(fileUri, context)

            // 🔥 Auto-delete after sharing
            scheduleFileDeletion(fileUri, context)

            _isLoading.value = false
        }
    }

    private fun generateExcelReport(attendanceRecords: List<AttendanceRecord>, className: String, startDate: String, endDate: String, context: Context): Uri {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Attendance Report")

        if (attendanceRecords.isEmpty()) {
            throw IllegalStateException("No attendance data to generate a report.")
        }

        val dates = attendanceRecords.map { it.date }.toSortedSet()
        val students = attendanceRecords.groupBy { it.rollNo to it.name }

        // 🔥 Create Header Row
        val headerRow = sheet.createRow(0)
        headerRow.createCell(0).setCellValue("Roll No")
        headerRow.createCell(1).setCellValue("Name")

        dates.forEachIndexed { index, date ->
            headerRow.createCell(index + 2).setCellValue(date)
        }

        var rowIndex = 1
        for ((student, records) in students) {
            val row = sheet.createRow(rowIndex++)
            row.createCell(0).setCellValue(student.first) // Roll No
            row.createCell(1).setCellValue(student.second) // Name

            val attendanceMap = records.associateBy { it.date }

            dates.forEachIndexed { index, date ->
                val status = attendanceMap[date]?.status ?: false
                row.createCell(index + 2).setCellValue(if (status) "P" else "A")
            }
        }

        // 🔥 Save the File
        val reportsDir = File(context.getExternalFilesDir(null), "attendance_reports")
        if (!reportsDir.exists()) reportsDir.mkdirs()

        val sanitizedClassName = className.replace("\\s+".toRegex(), "_")
        val fileName = "AttendanceReport_${sanitizedClassName}_${startDate}_to_${endDate}.xlsx"
        val file = File(reportsDir, fileName)

        FileOutputStream(file).use { outputStream ->
            workbook.write(outputStream)
            workbook.close()
        }

        return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }

    private fun shareReport(fileUri: Uri, context: Context) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share Attendance Report"))
    }



    private fun scheduleFileDeletion(fileUri: Uri, context: Context) {
        val file = File(fileUri.path ?: return)

        val data = workDataOf("file_path" to file.absolutePath)

        val deleteRequest = OneTimeWorkRequestBuilder<DeleteFileWorker>()
            .setInitialDelay(10, TimeUnit.MINUTES) // ⏳ Wait 10 minutes before deleting
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(deleteRequest)

        Log.d("Report", "Scheduled file deletion after 10 minutes: ${file.absolutePath}")
    }


    private fun formatDateForRoom(inputDate: String): String {
        val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) // Example: 11/03/2025
        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) // Required: 2025-03-11
        val date = inputFormat.parse(inputDate)
        return outputFormat.format(date ?: Date())
    }
}
