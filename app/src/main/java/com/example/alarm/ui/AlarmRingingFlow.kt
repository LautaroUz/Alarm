package com.example.alarm.ui

import android.content.pm.ActivityInfo
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.alarm.audio.AlarmPlayer
import com.example.alarm.model.Alarm
import com.example.alarm.ui.components.missions.MissionScreen

/**
 * Everything that happens while an alarm is going off: the ringing screen, and the wake-up
 * mission that follows when the user taps "Start Mission".
 *
 * - [onDismiss] is called when the alarm is dismissed (directly, or after the mission is solved).
 * - [onSnooze] is called when the user snoozes from the ringing screen.
 */
@Composable
fun AlarmRingingFlow(
    alarm: Alarm,
    player: AlarmPlayer,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    var isSolvingMission by remember(alarm.id) { mutableStateOf(false) }

    // No rotation while ringing or solving: it would recreate the Activity and drop this screen.
    // LOCKED keeps the current orientation, so applying it never causes a rotation itself.
    val activity = LocalActivity.current
    DisposableEffect(activity) {
        val previousOrientation = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LOCKED
        onDispose {
            if (previousOrientation != null) activity.requestedOrientation = previousOrientation
        }
    }

    // Sound and vibration play only on the ringing screen, not while the mission is being solved.
    DisposableEffect(alarm.id, isSolvingMission) {
        if (!isSolvingMission) {
            player.start(alarm.soundUri, alarm.vibration)
        }
        onDispose { player.stop() }
    }

    if (isSolvingMission) {
        MissionScreen(alarm = alarm, onSolved = onDismiss)
    } else {
        AlarmRingingScreen(
            alarm = alarm,
            onDismiss = onDismiss,
            onSnooze = onSnooze,
            onOpenMission = { isSolvingMission = true }
        )
    }
}
