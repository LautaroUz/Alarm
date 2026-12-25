package com.example.alarm.scheduler

import com.example.alarm.model.Alarm
import java.util.Calendar

/**
 * The next moment (epoch millis, strictly after [nowMillis]) at which this alarm should ring.
 * Shared by the scheduler (what to register with AlarmManager) and the UI (countdown banner),
 * so both always agree.
 */
fun Alarm.nextTriggerMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val candidate = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    // If no specific days are selected, fire today if in the future, otherwise tomorrow
    if (activeDays.isEmpty()) {
        if (!candidate.after(now)) {
            candidate.add(Calendar.DAY_OF_YEAR, 1)
        }
        return candidate.timeInMillis
    }

    // Otherwise, find the soonest matching day of the week (0 = Sun .. 6 = Sat)
    // Note: Calendar.DAY_OF_WEEK uses 1 = Sun .. 7 = Sat
    for (daysAhead in 0..7) {
        val check = (candidate.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, daysAhead)
        }
        val dayIndex = check.get(Calendar.DAY_OF_WEEK) - 1
        if (dayIndex in activeDays && check.after(now)) {
            return check.timeInMillis
        }
    }

    return candidate.timeInMillis
}

/**
 * When this alarm will actually ring next: a pending snooze (which replaces the registered regular
 * occurrence) if [snoozedUntil] is still ahead, otherwise [nextTriggerMillis].
 */
fun Alarm.nextRingMillis(snoozedUntil: Long?, nowMillis: Long = System.currentTimeMillis()): Long =
    snoozedUntil?.takeIf { it > nowMillis } ?: nextTriggerMillis(nowMillis)
