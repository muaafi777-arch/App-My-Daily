package com.zyudev.mydaily.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zyudev.mydaily.model.Task
import java.time.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val date: LocalDate,
    val time: String,
    val title: String,
    val isCompleted: Boolean,
    val isFocusTask: Boolean = false,
    val focusGoalId: String? = null
) {
    fun toTask(): Task = Task(
        id = id,
        date = date,
        time = time,
        title = title,
        isCompleted = isCompleted,
        isFocusTask = isFocusTask,
        focusGoalId = focusGoalId
    )

    companion object {
        fun fromTask(task: Task): TaskEntity = TaskEntity(
            id = task.id,
            date = task.date,
            time = task.time,
            title = task.title,
            isCompleted = task.isCompleted,
            isFocusTask = task.isFocusTask,
            focusGoalId = task.focusGoalId
        )
    }
}
