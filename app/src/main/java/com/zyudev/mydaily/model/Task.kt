package com.zyudev.mydaily.model

import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val time: String,
    val title: String,
    val isCompleted: Boolean = false,
    val isFocusTask: Boolean = false,
    val focusGoalId: String? = null
)

fun isTaskTimePassed(taskDate: LocalDate, taskTimeStr: String): Boolean {
    val today = LocalDate.now()
    if (taskDate.isBefore(today)) return true
    if (taskDate.isAfter(today)) return false

    return try {
        val parts = taskTimeStr.split(":")
        if (parts.size >= 2) {
            val taskTime = LocalTime.of(parts[0].trim().toInt(), parts[1].trim().toInt())
            !LocalTime.now().isBefore(taskTime)
        } else {
            true
        }
    } catch (e: Exception) {
        true
    }
}

