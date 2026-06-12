package com.miplano.data.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class Task(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val date: LocalDate,
    val startTime: LocalTime? = null,
    val endTime: LocalTime? = null,
    val priority: Priority = Priority.MEDIUM,
    val categoryId: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: String = "",
)

enum class Priority(val value: Int, val label: String) {
    LOW(0, "Basse"),
    MEDIUM(1, "Moyenne"),
    HIGH(2, "Haute");

    companion object {
        fun fromValue(value: Int): Priority =
            entries.firstOrNull { it.value == value } ?: MEDIUM
    }
}

data class Category(
    val id: Long = 0,
    val name: String,
    val colorHex: String,
    val icon: String = "circle",
)
