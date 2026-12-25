package com.example.alarm

import com.example.alarm.model.Alarm
import com.example.alarm.scheduler.nextRingMillis
import com.example.alarm.scheduler.nextTriggerMillis
import org.junit.Assert.assertEquals
import org.junit.Test

class NextRingTest {
    private val alarm = Alarm(id = 1, hour = 7, minute = 0)
    private val now = 1_800_000_000_000L

    @Test
    fun pendingSnooze_isTheNextRing() {
        assertEquals(now + 300_000L, alarm.nextRingMillis(now + 300_000L, now))
    }

    @Test
    fun elapsedOrMissingSnooze_usesTheRegularTime() {
        val regular = alarm.nextTriggerMillis(now)
        assertEquals(regular, alarm.nextRingMillis(now - 1, now))
        assertEquals(regular, alarm.nextRingMillis(null, now))
    }
}
