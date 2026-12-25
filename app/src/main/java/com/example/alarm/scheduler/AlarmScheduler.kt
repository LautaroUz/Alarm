package com.example.alarm.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.alarm.data.AlarmStorage
import com.example.alarm.model.Alarm

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private val storage = AlarmStorage(context)

    /** Registers the next regular occurrence, replacing any pending snooze. */
    fun schedule(alarm: Alarm) {
        storage.clearSnooze(alarm.id)
        if (!alarm.isEnabled) {
            cancel(alarm.id)
            return
        }

        val triggerMillis = alarm.nextTriggerMillis()
        scheduleExactAt(alarm.id, triggerMillis)
    }

    fun scheduleSnooze(alarm: Alarm) {
        if (alarm.snoozeMinutes <= 0) return
        val triggerMillis = System.currentTimeMillis() + (alarm.snoozeMinutes * 60_000L)
        storage.saveSnooze(alarm.id, triggerMillis)
        scheduleExactAt(alarm.id, triggerMillis)
    }

    /** Re-registers an alarm after a reboot, keeping a snooze that is still pending. */
    fun restore(alarm: Alarm) {
        val snoozedUntil = storage.loadSnoozes()[alarm.id]
        if (alarm.isEnabled && snoozedUntil != null && snoozedUntil > System.currentTimeMillis()) {
            scheduleExactAt(alarm.id, snoozedUntil)
        } else {
            schedule(alarm)
        }
    }

    private fun scheduleExactAt(alarmId: Int, triggerMillis: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = PendingIntent.getActivity(
            context,
            alarmId,
            context.packageManager.getLaunchIntentForPackage(context.packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // setAlarmClock wakes the device reliably even in Doze mode and shows the alarm icon in the status bar
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        } else {
            val info = AlarmManager.AlarmClockInfo(triggerMillis, showIntent)
            alarmManager.setAlarmClock(info, pendingIntent)
        }
    }

    fun cancel(alarmId: Int) {
        storage.clearSnooze(alarmId)
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    companion object {
        const val EXTRA_ALARM_ID = "extra_alarm_id"
    }
}