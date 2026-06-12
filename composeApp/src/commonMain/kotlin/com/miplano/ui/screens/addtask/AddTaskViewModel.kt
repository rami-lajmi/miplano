package com.miplano.ui.screens.addtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miplano.data.model.Priority
import com.miplano.data.model.Task
import com.miplano.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.*

data class AddTaskUiState(
    val title: String = "",
    val description: String = "",
    val date: LocalDate = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()).date,
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val endHour: Int = 10,
    val endMinute: Int = 0,
    val hasTime: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false,
)

class AddTaskViewModel(private val repo: TaskRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

    fun initWithDate(dateString: String?) {
        dateString?.let {
            runCatching {
                _uiState.value = _uiState.value.copy(date = LocalDate.parse(it))
            }
        }
    }

    fun updateTitle(value: String) {
        _uiState.value = _uiState.value.copy(title = value)
    }

    fun updateDescription(value: String) {
        _uiState.value = _uiState.value.copy(description = value)
    }

    fun updateDate(date: LocalDate) {
        _uiState.value = _uiState.value.copy(date = date)
    }

    fun updateStartTime(hour: Int, minute: Int) {
        _uiState.value = _uiState.value.copy(
            startHour = hour, startMinute = minute, hasTime = true,
        )
    }

    fun updateEndTime(hour: Int, minute: Int) {
        _uiState.value = _uiState.value.copy(
            endHour = hour, endMinute = minute, hasTime = true,
        )
    }

    fun toggleHasTime() {
        _uiState.value = _uiState.value.copy(hasTime = !_uiState.value.hasTime)
    }

    fun updatePriority(priority: Priority) {
        _uiState.value = _uiState.value.copy(priority = priority)
    }

    fun save() {
        val state = _uiState.value
        if (state.title.isBlank()) return

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            val task = Task(
                title = state.title.trim(),
                description = state.description.trim(),
                date = state.date,
                startTime = if (state.hasTime) LocalTime(state.startHour, state.startMinute) else null,
                endTime = if (state.hasTime) LocalTime(state.endHour, state.endMinute) else null,
                priority = state.priority,
            )
            repo.insertTask(task)
            _uiState.value = _uiState.value.copy(
                isSaving = false,
                savedSuccessfully = true,
            )
        }
    }
}
