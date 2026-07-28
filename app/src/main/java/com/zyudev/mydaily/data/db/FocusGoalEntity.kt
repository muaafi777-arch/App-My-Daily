package com.zyudev.mydaily.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zyudev.mydaily.model.FocusGoal
import java.time.LocalDate

@Entity(tableName = "focus_goals")
data class FocusGoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val time: String,
    val targetDays: Int,
    val completedDays: Int,
    val startDate: LocalDate,
    val lastCompletedDate: LocalDate?,
    val completedDates: List<LocalDate>
) {
    fun toFocusGoal(): FocusGoal = FocusGoal(
        id = id,
        title = title,
        time = time,
        targetDays = targetDays,
        completedDays = completedDays,
        startDate = startDate,
        lastCompletedDate = lastCompletedDate,
        completedDates = completedDates
    )

    companion object {
        fun fromFocusGoal(goal: FocusGoal): FocusGoalEntity = FocusGoalEntity(
            id = goal.id,
            title = goal.title,
            time = goal.time,
            targetDays = goal.targetDays,
            completedDays = goal.completedDays,
            startDate = goal.startDate,
            lastCompletedDate = goal.lastCompletedDate,
            completedDates = goal.completedDates
        )
    }
}
