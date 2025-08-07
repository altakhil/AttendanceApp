package com.attendanceapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendanceapp.data.model.ClassEntity
import com.attendanceapp.data.repository.ClassRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClassesViewModel(
    private val classRepository: ClassRepository,
) : ViewModel() {

    private val _classes = MutableStateFlow<List<ClassEntity>>(emptyList())
    val classes: StateFlow<List<ClassEntity>> = _classes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        fetchClasses()
    }

    private fun fetchClasses() {
        _isLoading.value = true
        viewModelScope.launch {
            classRepository.getAllClasses()
                .collect { classList ->
                    _classes.value = classList
                    _isLoading.value = false
                }
        }
    }
}

