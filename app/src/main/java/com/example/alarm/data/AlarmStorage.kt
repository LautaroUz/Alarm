package com.example.alarm.data

import android.content.Context
import com.example.alarm.model.Alarm
import com.example.alarm.model.MissionDifficulty
import com.example.alarm.model.MissionType
import com.example.alarm.model.SoundOption
import com.example.alarm.model.VibrationMode
import org.json.JSONArray
import org.json.JSONObject
import com.example.alarm.model.DEFAULT_SOUND_NAME

class AlarmStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ---------------------------------------------------------------- Alarms

    fun saveAlarms(alarms: List<Alarm>) {
        val array = JSONArray()
        alarms.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_ALARMS, array.toString()).apply()
    }

    fun loadAlarms(): List<Alarm> {
        val raw = prefs.getString(KEY_ALARMS, null) ?: return defaultSampleAlarms()
        return try {
            JSONArray(raw).mapObjects { it.toAlarm() }
        } catch (e: Exception) {
            e.printStackTrace()
            defaultSampleAlarms()
        }
    }

    private fun defaultSampleAlarms(): List<Alarm> = listOf(
        Alarm(id = 1, hour = 7, minute = 0, label = "Wake up", isEnabled = false, activeDays = setOf(1, 2, 3, 4, 5)),
        Alarm(id = 2, hour = 8, minute = 30, label = "Work", isEnabled = false)
    )

    // --------------------------------------------------------------- Snoozes

    /** Pending snoozes: alarm id to the time (epoch millis) it should ring again. */
    fun loadSnoozes(): Map<Int, Long> {
        val raw = prefs.getString(KEY_SNOOZES, null) ?: return emptyMap()
        return try {
            val json = JSONObject(raw)
            json.keys().asSequence().associate { it.toInt() to json.getLong(it) }
        } catch (_: Exception) {
            emptyMap() // Corrupted data: forget the snoozes
        }
    }

    fun saveSnooze(alarmId: Int, triggerMillis: Long) {
        saveSnoozes(loadSnoozes() + (alarmId to triggerMillis))
    }

    fun clearSnooze(alarmId: Int) {
        saveSnoozes(loadSnoozes() - alarmId)
    }

    private fun saveSnoozes(snoozes: Map<Int, Long>) {
        val json = JSONObject()
        snoozes.forEach { (id, triggerMillis) -> json.put(id.toString(), triggerMillis) }
        prefs.edit().putString(KEY_SNOOZES, json.toString()).apply()
    }

    // --------------------------------------------------------- Custom sounds

    fun loadCustomSounds(): List<SoundOption> {
        val raw = prefs.getString(KEY_CUSTOM_SOUNDS, null) ?: return emptyList()
        return try {
            JSONArray(raw).mapObjects {
                SoundOption(title = it.getString("title"), uriString = it.getString("uri"))
            }
        } catch (_: Exception) {
            emptyList() // Corrupted data: start over with an empty list
        }
    }

    fun addCustomSound(sound: SoundOption) {
        val uri = sound.uriString ?: return
        val current = loadCustomSounds()
        if (current.none { it.uriString == uri }) { // Avoid duplicates by URI
            saveCustomSounds(current + sound)
        }
    }

    fun removeCustomSound(uriString: String) {
        saveCustomSounds(loadCustomSounds().filterNot { it.uriString == uriString })
    }

    fun clearCustomSounds() {
        prefs.edit().remove(KEY_CUSTOM_SOUNDS).apply()
    }

    private fun saveCustomSounds(sounds: List<SoundOption>) {
        val array = JSONArray()
        sounds.forEach { sound ->
            val uri = sound.uriString ?: return@forEach
            array.put(JSONObject().put("title", sound.title).put("uri", uri))
        }
        prefs.edit().putString(KEY_CUSTOM_SOUNDS, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "simple_alarm_prefs"
        const val KEY_ALARMS = "alarms_json"
        const val KEY_CUSTOM_SOUNDS = "custom_sounds"
        const val KEY_SNOOZES = "snoozes_json"
    }
}

// ------------------------------------------------------------ JSON helpers

private fun Alarm.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("hour", hour)
    put("minute", minute)
    put("label", label)
    put("isEnabled", isEnabled)
    put("activeDays", JSONArray(activeDays.toList()))
    put("mission", mission.name)
    put("missionDifficulty", missionDifficulty.name)
    put("soundName", soundName)
    put("soundUri", soundUri ?: JSONObject.NULL)
    put("vibration", vibration.name)
    put("snoozeMinutes", snoozeMinutes)
}

private fun JSONObject.toAlarm(): Alarm = Alarm(
    id = getInt("id"),
    hour = getInt("hour"),
    minute = getInt("minute"),
    label = optString("label", ""),
    isEnabled = getBoolean("isEnabled"),
    activeDays = getJSONArray("activeDays").toIntSet(),
    mission = optEnum("mission", MissionType.NONE),
    missionDifficulty = optEnum("missionDifficulty", MissionDifficulty.EASY),
    soundName = optString("soundName", DEFAULT_SOUND_NAME),
    soundUri = if (isNull("soundUri")) null else getString("soundUri"),
    vibration = optEnum("vibration", VibrationMode.STANDARD),
    snoozeMinutes = optInt("snoozeMinutes", 5)
)

/** Reads an enum by name, falling back to [default] when the key is missing or the name is unknown. */
private inline fun <reified T : Enum<T>> JSONObject.optEnum(key: String, default: T): T =
    enumValues<T>().firstOrNull { it.name == optString(key, default.name) } ?: default

private fun JSONArray.toIntSet(): Set<Int> = (0 until length()).map { getInt(it) }.toSet()

private fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
    (0 until length()).map { transform(getJSONObject(it)) }
