package com.example.alarm.model

enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

/** User preferences that apply to the whole app. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)