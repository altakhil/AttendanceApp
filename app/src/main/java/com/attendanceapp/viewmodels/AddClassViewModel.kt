package com.attendanceapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.model.ClassEntity
import com.attendanceapp.data.repository.ClassRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddClassViewModel(
    private val classRepository: ClassRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun addClass(className: String, onSuccess: () -> Unit) {
        if (className.isBlank()) return

        _isLoading.value = true
        viewModelScope.launch {
            val newClass = ClassEntity(
                className = className,
                studentCount = 0
            )
            classRepository.insertClass(newClass)
            _isLoading.value = false
            onSuccess()
        }
    }
}
