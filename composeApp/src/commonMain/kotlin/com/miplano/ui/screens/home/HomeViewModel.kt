package com.miplano.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miplano.data.model.Task
import com.miplano.data.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*

class HomeViewModel(private val repo: TaskRepository) : ViewModel() {

    private val _selectedDate = MutableStateFlow(
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    )
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val todayTasks: StateFlow<List<Task>> = _selectedDate
        .flatMapLatest { date -> repo.getTasksByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val completedCount: StateFlow<Long> = repo.getCompletedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val totalCount: StateFlow<Long> = repo.getTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun toggleCompleted(taskId: Long) {
        viewModelScope.launch {
            repo.toggleTaskCompleted(taskId)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repo.deleteTask(taskId)
        }
    }
}
