package com.attendanceapp.viewmodels

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class ClassAttendanceViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _attendanceByDate = MutableStateFlow<Map<LocalDate, Double>>(emptyMap())
    val attendanceByDate: StateFlow<Map<LocalDate, Double>> = _attendanceByDate

    private val _earliestDate = MutableStateFlow<LocalDate?>(null)
    val earliestDate: StateFlow<LocalDate?> = _earliestDate

    fun fetchClassAttendance(classId: Long) {
        viewModelScope.launch {
            _isLoading.value = true

            repository.getAttendanceForClass(classId).collect { attendanceList ->
                if (attendanceList.isNotEmpty()) {
                    val groupedRecords = attendanceList.groupBy { LocalDate.parse(it.date) }

                    val earliest = groupedRecords.keys.minOrNull() ?: LocalDate.now()
                    _earliestDate.value = earliest

                    val dateMap = groupedRecords.mapValues { (_, records) ->
                        if (records.isEmpty()) null // Avoid division by zero (shouldn't happen but for safety)
                        else records.count { it.status }.toDouble() / records.size * 100
                    }.filterValues { it != null } // Remove dates with no attendance records

                    _attendanceByDate.value = dateMap as Map<LocalDate, Double>
                }
                _isLoading.value = false
            }
        }
    }

}


