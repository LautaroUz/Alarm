package com.example.alarm.model

/**
 * A selectable alarm sound. A null [uriString] means "use the system default alarm sound".
 */
data class SoundOption(
    val title: String,
    val uriString: String?
)
