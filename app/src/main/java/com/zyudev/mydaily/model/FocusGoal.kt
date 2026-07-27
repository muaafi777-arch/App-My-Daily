package com.zyudev.mydaily.model

import java.time.LocalDate
import java.util.UUID

data class FocusGoal(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val time: String,
    val targetDays: Int,
    val completedDays: Int = 0,
    val startDate: LocalDate = LocalDate.now(),
    val lastCompletedDate: LocalDate? = null,
    val completedDates: List<LocalDate> = emptyList()
) {
    fun isCompletedForDate(date: LocalDate): Boolean {
        return completedDates.contains(date)
    }

    fun isGoalFinished(): Boolean {
        return completedDays >= targetDays
    }
}
