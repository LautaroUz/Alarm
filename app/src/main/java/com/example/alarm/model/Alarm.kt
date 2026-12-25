package com.example.alarm.model

/** Display name of the system default alarm sound (which is stored as a null URI). */
const val DEFAULT_SOUND_NAME = "Default Alarm"

enum class MissionType(
    val displayName: String,
    val hasDifficulty: Boolean
) {
    NONE("None", false),
    MATH_EQUATION("Math Equation", true),
    MEMORY_GRID("Memory Grid", true),
    SHAKE("Shake Phone", true),
    TYPING("Typing Challenge", true)
}

enum class MissionDifficulty(val displayName: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

enum class VibrationMode(val displayName: String) {
    OFF("Off"),
    STANDARD("Standard"),
    HEARTBEAT("Heartbeat"),
    STRONG("Strong")
}

data class Alarm(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val activeDays: Set<Int> = emptySet(),
    val mission: MissionType = MissionType.NONE,
    val missionDifficulty: MissionDifficulty = MissionDifficulty.EASY,
    val soundUri: String? = null,
    val soundName: String = DEFAULT_SOUND_NAME,
    val vibration: VibrationMode = VibrationMode.STANDARD,
    val snoozeMinutes: Int = 5
) {
    fun formattedTime(): String {
        return String.format("%02d:%02d", hour, minute)
    }

    /** This alarm with the default sound if its sound is one of [removedUris], otherwise unchanged. */
    fun withDefaultSoundIfUsing(removedUris: Set<String>): Alarm =
        if (soundUri != null && soundUri in removedUris) {
            copy(soundUri = null, soundName = DEFAULT_SOUND_NAME)
        } else {
            this
        }
}