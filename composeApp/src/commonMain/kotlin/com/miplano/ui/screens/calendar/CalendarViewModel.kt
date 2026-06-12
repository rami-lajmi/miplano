package com.miplano.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miplano.data.model.Task
import com.miplano.data.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*

class CalendarViewModel(private val repo: TaskRepository) : ViewModel() {

    private val _currentMonth = MutableStateFlow(
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.let {
            LocalDate(it.year, it.monthNumber, 1)
        }
    )
    val currentMonth: StateFlow<LocalDate> = _currentMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    )
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    // All tasks for the current month
    val monthTasks: StateFlow<List<Task>> = _currentMonth
        .flatMapLatest { firstDay ->
            val lastDay = LocalDate(
                firstDay.year,
                firstDay.monthNumber,
                daysInMonth(firstDay.year, firstDay.monthNumber)
            )
            repo.getTasksByDateRange(firstDay, lastDay)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Tasks for selected day
    val selectedDayTasks: StateFlow<List<Task>> = _selectedDate
        .flatMapLatest { repo.getTasksByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plus(DatePeriod(months = 1))
    }

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minus(DatePeriod(months = 1))
    }

    fun toggleCompleted(taskId: Long) {
        viewModelScope.launch { repo.toggleTaskCompleted(taskId) }
    }
}

private fun daysInMonth(year: Int, month: Int): Int {
    val lengths = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    if (month == 2 && (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0))) return 29
    return lengths[month - 1]
}
