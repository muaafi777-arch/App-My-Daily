package com.zyudev.mydaily.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.model.FocusGoal
import com.zyudev.mydaily.receiver.NotificationReceiver
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

fun scheduleTaskNotification(context: Context, task: Task, strings: AppStrings, showToast: Boolean = true) {
    val appContext = context.applicationContext
    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(appContext, NotificationReceiver::class.java).apply {
        putExtra("title", task.title)
        putExtra("time", task.time)
        putExtra("taskId", task.id)
        if (task.isFocusTask && task.focusGoalId != null) {
            putExtra("focusGoalId", task.focusGoalId)
        }
    }

    val pendingIntent = PendingIntent.getBroadcast(
        appContext,
        task.id.hashCode(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    try {
        val timeParts = task.time.split(":")
        if (timeParts.size == 2) {
            val hour = timeParts[0].trim().toInt()
            val min = timeParts[1].trim().toInt()

            val targetDateTime = LocalDateTime.of(
                task.date,
                LocalTime.of(hour, min, 0)
            )
            val triggerTime = targetDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val currentTime = System.currentTimeMillis()

            if (triggerTime > currentTime) {
                // Safety check for Android 12+ (API 31+) Exact Alarm permissions
                val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    alarmManager.canScheduleExactAlarms()
                } else {
                    true
                }

                if (canExact) {
                    val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, pendingIntent)
                    alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                }

                if (showToast) {
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(
                            context,
                            "${strings.notifScheduledToast} ${task.time}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } else {
                if (showToast) {
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(
                            context,
                            strings.timePassedToast,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun cancelTaskNotification(context: Context, taskId: String) {
    val appContext = context.applicationContext
    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(appContext, NotificationReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        appContext,
        taskId.hashCode(),
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )
    pendingIntent?.let {
        alarmManager.cancel(it)
    }
}

fun scheduleFocusGoalNotifications(context: Context, goal: FocusGoal, strings: AppStrings, showToast: Boolean = true) {
    val endDate = goal.startDate.plusDays(goal.targetDays.toLong() - 1)
    
    val today = LocalDate.now()
    var curr = if (goal.startDate.isBefore(today)) today else goal.startDate

    var scheduled = false
    while (!curr.isAfter(endDate) && !scheduled) {
        if (!goal.isCompletedForDate(curr)) {
            val isPassed = curr == today && com.zyudev.mydaily.model.isTaskTimePassed(today, goal.time)
            if (!isPassed) {
                val virtualTask = Task(
                    id = "focus_${goal.id}_$curr",
                    date = curr,
                    time = goal.time,
                    title = goal.title,
                    isCompleted = false,
                    isFocusTask = true,
                    focusGoalId = goal.id
                )
                scheduleTaskNotification(context, virtualTask, strings, showToast = false)
                scheduled = true
            }
        }
        curr = curr.plusDays(1)
    }
    if (showToast && scheduled) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, "${strings.notifScheduledToast} ${goal.time}", Toast.LENGTH_SHORT).show()
        }
    }
}

fun cancelFocusGoalNotifications(context: Context, goal: FocusGoal) {
    val endDate = goal.startDate.plusDays(goal.targetDays.toLong() - 1)
    var curr = goal.startDate
    while (!curr.isAfter(endDate)) {
        cancelTaskNotification(context, "focus_${goal.id}_$curr")
        curr = curr.plusDays(1)
    }
}
