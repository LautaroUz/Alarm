package com.example.alarm.ui.components.missions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.alarm.model.Alarm
import com.example.alarm.model.MissionType

/**
 * Entry point for the wake-up mission shown after "Start Mission" on the ringing screen.
 * Picks the mission matching [Alarm.mission] and calls [onSolved] once it is completed.
 */
@Composable
fun MissionScreen(
    alarm: Alarm,
    onSolved: () -> Unit
) {
    when (alarm.mission) {
        MissionType.NONE -> {
            // Nothing to solve; shouldn't normally be reached, but never trap the user.
            LaunchedEffect(Unit) { onSolved() }
        }

        MissionType.MEMORY_GRID -> MissionScaffold(title = "Memory Grid") {
            MemoryGridMission(
                difficulty = alarm.missionDifficulty,
                onMissionComplete = onSolved
            )
        }

        MissionType.SHAKE -> MissionScaffold(title = "Shake It!") {
            ShakeMission(
                difficulty = alarm.missionDifficulty,
                onMissionComplete = onSolved
            )
        }

        MissionType.MATH_EQUATION -> MissionScaffold(title = "Solve the Math") {
            MathMission(
                difficulty = alarm.missionDifficulty,
                onMissionComplete = onSolved
            )
        }

        MissionType.TYPING -> MissionScaffold(title = "Type the Code") {
            TypingMission(
                difficulty = alarm.missionDifficulty,
                onMissionComplete = onSolved
            )
        }
    }
}
