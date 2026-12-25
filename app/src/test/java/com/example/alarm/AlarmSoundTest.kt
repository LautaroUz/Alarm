package com.example.alarm

import com.example.alarm.model.Alarm
import com.example.alarm.model.DEFAULT_SOUND_NAME
import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmSoundTest {
    private val alarm = Alarm(id = 1, hour = 7, minute = 0, soundUri = "content://a", soundName = "A")

    @Test
    fun removedSound_fallsBackToDefault() {
        val result = alarm.withDefaultSoundIfUsing(setOf("content://a"))
        assertEquals(alarm.copy(soundUri = null, soundName = DEFAULT_SOUND_NAME), result)
    }

    @Test
    fun otherSound_isKept() {
        assertEquals(alarm, alarm.withDefaultSoundIfUsing(setOf("content://b")))
    }
}
