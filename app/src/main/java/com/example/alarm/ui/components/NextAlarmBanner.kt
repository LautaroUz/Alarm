package com.example.alarm.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alarm.model.Alarm
import com.example.alarm.scheduler.nextRingMillis
import kotlinx.coroutines.delay
import java.util.Calendar

private const val MILLIS_PER_MINUTE = 60_000L

/**
 * Banner showing how long until the next enabled alarm rings, updated every minute.
 * Shows a muted "No upcoming alarms" state when every alarm is off.
 */
@Composable
fun NextAlarmBanner(alarms: List<Alarm>, snoozes: Map<Int, Long>) {
    // Ticks once per minute. The clock is checked every second (instead of sleeping for 60 s)
    // because coroutine delays don't count time spent in deep sleep, and the banner must be
    // correct as soon as the screen turns back on. The state only changes, and so only
    // recomposes, when the minute actually changes.
    val currentMinute by produceState(initialValue = System.currentTimeMillis() / MILLIS_PER_MINUTE) {
        while (true) {
            delay(1_000L)
            value = System.currentTimeMillis() / MILLIS_PER_MINUTE
        }
    }
    val nowMillis = currentMinute * MILLIS_PER_MINUTE

    val next = alarms
        .filter { it.isEnabled }
        .map { alarm -> alarm to alarm.nextRingMillis(snoozes[alarm.id], nowMillis) }
        .minByOrNull { (_, triggerMillis) -> triggerMillis }

    val hasUpcoming = next != null
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (hasUpcoming) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                tint = if (hasUpcoming) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column {
                if (next != null) {
                    val (alarm, triggerMillis) = next
                    val minutesLeft = (triggerMillis - nowMillis) / MILLIS_PER_MINUTE
                    Text(
                        text = "Next alarm ${formatTimeUntil(minutesLeft)}",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    // A snooze rings at a different time from the one the alarm is set to
                    val isSnoozed = triggerMillis == snoozes[alarm.id]
                    val ringTime = Calendar.getInstance().apply { timeInMillis = triggerMillis }
                    val timeText = alarm.copy(
                        hour = ringTime.get(Calendar.HOUR_OF_DAY),
                        minute = ringTime.get(Calendar.MINUTE)
                    ).formattedTime()
                    Text(
                        text = listOf(timeText, alarm.label, if (isSnoozed) "Snoozed" else "")
                            .filter { it.isNotEmpty() }
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                } else {
                    Text(
                        text = "No upcoming alarms",
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Formats a number of minutes as a short phrase:
 * "in 5 min", "in 7h 32m", "in 2d 3h".
 */
fun formatTimeUntil(totalMinutes: Long): String {
    val minutes = totalMinutes.coerceAtLeast(1L)
    val days = minutes / (24 * 60)
    val hours = (minutes / 60) % 24
    val mins = minutes % 60
    return when {
        days > 0 -> "in ${days}d" + if (hours > 0) " ${hours}h" else ""
        hours > 0 -> "in ${hours}h" + if (mins > 0) " ${mins}m" else ""
        else -> "in $mins min"
    }
}