package com.zyudev.mydaily.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.zyudev.mydaily.MainActivity
import com.zyudev.mydaily.data.StorageManager
import com.zyudev.mydaily.data.getAppStrings
import com.zyudev.mydaily.data.scheduleTaskNotification
import com.zyudev.mydaily.data.scheduleFocusGoalNotifications
import com.zyudev.mydaily.model.AppLanguage

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val storageManager = StorageManager(context)

        // Respect notification enabled setting
        if (!storageManager.loadNotificationEnabled() && intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        // Reset & reschedule alarms when device reboots
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    if (storageManager.loadNotificationEnabled()) {
                        val langCode = storageManager.loadLanguage()
                        val strings = getAppStrings(AppLanguage.fromCode(langCode))
                        val tasks = storageManager.loadTasks()
                        tasks.filter { !it.isCompleted }.forEach { task ->
                            scheduleTaskNotification(context, task, strings, showToast = false)
                        }
                        
                        val focusGoals = storageManager.loadFocusGoals()
                        focusGoals.forEach { goal ->
                            scheduleFocusGoalNotifications(context, goal, strings, showToast = false)
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }

        val title = intent.getStringExtra("title") ?: "Jadwal"
        
        val langCode = storageManager.loadLanguage()
        val strings = getAppStrings(AppLanguage.fromCode(langCode))

        val notifTitle = "${strings.notifTitlePrefix} $title"
        val notifContent = strings.notifBodyContent

        // Intent untuk membuka aplikasi secara otomatis saat notifikasi ditekan
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            pendingIntentFlags
        )

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val selectedSound = storageManager.loadSelectedSound()
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val soundUri: Uri = if (selectedSound.rawFileName != null) {
            val resId = context.resources.getIdentifier(selectedSound.rawFileName, "raw", context.packageName)
            if (resId != 0) {
                Uri.parse("android.resource://${context.packageName}/$resId")
            } else {
                defaultSoundUri
            }
        } else {
            defaultSoundUri
        }

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .build()

        val channelId = "daily_schedule_channel_${selectedSound.id}"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pengingat Jadwal Harian",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat untuk kegiatan jadwal harian"
                enableVibration(true)
                enableLights(true)
                setSound(soundUri, audioAttributes)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(notifTitle)
            .setContentText(notifContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notifContent))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(soundUri)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        
        val focusGoalId = intent.getStringExtra("focusGoalId")
        if (focusGoalId != null) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val focusGoals = storageManager.loadFocusGoals()
                    val goal = focusGoals.find { it.id == focusGoalId }
                    if (goal != null) {
                        scheduleFocusGoalNotifications(context, goal, strings, showToast = false)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
