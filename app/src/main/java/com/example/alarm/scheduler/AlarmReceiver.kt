package com.example.alarm.scheduler

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.alarm.MainActivity
import com.example.alarm.data.AlarmStorage

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val storage = AlarmStorage(context)
        val scheduler = AlarmScheduler(context)

        // Re-schedule all active alarms if the device just rebooted
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            storage.loadAlarms().filter { it.isEnabled }.forEach { alarm ->
                scheduler.restore(alarm)
            }
            return
        }

        val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, -1)
        if (alarmId == -1) return
        storage.clearSnooze(alarmId) // If this was a snooze, it is no longer pending

        val alarm = storage.loadAlarms().find { it.id == alarmId } ?: return

        // Briefly wake the CPU so the screen/activity launches reliably
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SimpleAlarm:AlarmWakeLock"
        )
        wakeLock.acquire(10_000L)

        // Intent to open MainActivity directly into the Ringing Screen
        val fullScreenIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            alarmId,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // High-priority full-screen notification (required by modern Android when in background)
        showFullScreenNotification(
            context = context,
            alarmId = alarmId,
            title = alarm.label.ifEmpty { "Alarm" },
            timeText = alarm.formattedTime(),
            fullScreenPendingIntent = fullScreenPendingIntent
        )

        // Also launch directly if allowed
        try {
            context.startActivity(fullScreenIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showFullScreenNotification(
        context: Context,
        alarmId: Int,
        title: String,
        timeText: String,
        fullScreenPendingIntent: PendingIntent
    ) {
        val channelId = "alarm_ringing_channel"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Active Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen alerts when an alarm goes off"
                setSound(null, null) // AlarmPlayer handles the audio loop
                enableVibration(false) // AlarmPlayer handles custom vibration patterns
            }
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText("Alarm at $timeText")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true)
            .build()

        manager.notify(alarmId, notification)
    }
}