package com.zyudev.mydaily.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import com.zyudev.mydaily.model.Task
import com.zyudev.mydaily.receiver.NotificationReceiver
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

fun scheduleTaskNotification(context: Context, task: Task, strings: AppStrings) {
    val appContext = context.applicationContext
    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(appContext, NotificationReceiver::class.java).apply {
        putExtra("title", task.title)
        putExtra("time", task.time)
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
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                        )
                    } else {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                        )
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }

                Toast.makeText(
                    context,
                    "${strings.notifScheduledToast} ${task.time}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    context,
                    strings.timePassedToast,
                    Toast.LENGTH_LONG
                ).show()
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
