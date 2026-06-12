package com.miplano.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.miplano.data.local.MiPlanoDatabase
import com.miplano.data.model.Category
import com.miplano.data.model.Priority
import com.miplano.data.model.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class TaskRepository(private val db: MiPlanoDatabase) {

    private val queries get() = db.miPlanoQueries

    // ─── Tasks ───────────────────────────────────────────────────────────────

    fun getAllTasks(): Flow<List<Task>> =
        queries.getAllTasks()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun getTasksByDate(date: LocalDate): Flow<List<Task>> =
        queries.getTasksByDate(date.toString())
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun getTasksByDateRange(from: LocalDate, to: LocalDate): Flow<List<Task>> =
        queries.getTasksByDateRange(from.toString(), to.toString())
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun getTaskById(id: Long): Flow<Task?> =
        queries.getTaskById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun insertTask(task: Task) {
        val now = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .toString()
        queries.insertTask(
            title = task.title,
            description = task.description,
            date = task.date.toString(),
            startTime = task.startTime?.toString(),
            endTime = task.endTime?.toString(),
            priority = task.priority.value.toLong(),
            categoryId = task.categoryId,
            createdAt = now,
        )
    }

    fun updateTask(task: Task) {
        queries.updateTask(
            title = task.title,
            description = task.description,
            date = task.date.toString(),
            startTime = task.startTime?.toString(),
            endTime = task.endTime?.toString(),
            priority = task.priority.value.toLong(),
            categoryId = task.categoryId,
            id = task.id,
        )
    }

    fun toggleTaskCompleted(id: Long) {
        queries.toggleTaskCompleted(id)
    }

    fun deleteTask(id: Long) {
        queries.deleteTask(id)
    }

    fun getCompletedCount(): Flow<Long> =
        queries.getCompletedCount()
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it ?: 0L }

    fun getTotalCount(): Flow<Long> =
        queries.getTotalCount()
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it ?: 0L }

    // ─── Categories ──────────────────────────────────────────────────────────

    fun getAllCategories(): Flow<List<Category>> =
        queries.getAllCategories()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list ->
                list.map { Category(it.id, it.name, it.colorHex, it.icon) }
            }

    fun insertCategory(category: Category) {
        queries.insertCategory(category.name, category.colorHex, category.icon)
    }

    fun deleteCategory(id: Long) {
        queries.deleteCategory(id)
    }
}

// ─── Mapper ──────────────────────────────────────────────────────────────────

private fun com.miplano.data.local.TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    date = LocalDate.parse(date),
    startTime = startTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
    endTime = endTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
    priority = Priority.fromValue(priority.toInt()),
    categoryId = categoryId,
    isCompleted = isCompleted != 0L,
    createdAt = createdAt,
)
