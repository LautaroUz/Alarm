package com.example.alarm

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.alarm.audio.AlarmPlayer
import com.example.alarm.data.AlarmStorage
import com.example.alarm.model.Alarm
import com.example.alarm.scheduler.AlarmScheduler
import com.example.alarm.ui.AlarmConfigScreen
import com.example.alarm.ui.AlarmRingingFlow
import com.example.alarm.ui.MainScreen
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.mutableIntStateOf
import com.example.alarm.model.AppSettings
import com.example.alarm.ui.SettingsScreen

/**
 * The alarm currently open in the config screen: as it was when opened ([alarm]) and with the
 * unsaved edits ([draft]). Held here because the config screen leaves composition while an alarm
 * or a preview is ringing.
 */
private data class EditingAlarm(val alarm: Alarm, val isNew: Boolean, val draft: Alarm = alarm)

@Composable
fun AlarmApp(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    externalRingingAlarmId: Int? = null,
    onClearExternalRinging: () -> Unit = {}
) {
    val context = LocalContext.current
    val storage = remember { AlarmStorage(context) }
    val scheduler = remember { AlarmScheduler(context) }
    val player = remember { AlarmPlayer(context) }
    val notificationManager = remember {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    RequestNotificationPermissionEffect()

    val alarms = remember { mutableStateListOf<Alarm>().apply { addAll(storage.loadAlarms()) } }
    var editing by remember { mutableStateOf<EditingAlarm?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    // A preview rings a copy of the alarm being edited (it may be unsaved or even brand new),
    // so it is held by value rather than looked up by id. A real alarm always wins over a preview.
    var previewAlarm by remember { mutableStateOf<Alarm?>(null) }
    val externalAlarm = alarms.find { it.id == externalRingingAlarmId }
    val ringingAlarm = externalAlarm ?: previewAlarm
    val isPreview = externalAlarm == null && previewAlarm != null

    // ---- Alarm list mutations (each one persists and keeps the scheduler in sync) ----

    fun persistAndSync(updated: Alarm) {
        val index = alarms.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            alarms[index] = updated
            storage.saveAlarms(alarms)
            scheduler.schedule(updated)
        }
    }

    fun addAlarm(alarm: Alarm) {
        alarms.add(alarm)
        storage.saveAlarms(alarms)
        scheduler.schedule(alarm)
    }

    fun deleteAlarms(ids: Collection<Int>) {
        ids.forEach { scheduler.cancel(it) }
        alarms.removeAll { it.id in ids }
        storage.saveAlarms(alarms)
    }

    /**
     * Cleans up after custom ringtones that are no longer saved: releases their URI permission and
     * moves every alarm that used one back to the default sound.
     */
    fun forgetSounds(removedUris: Set<String>) {
        removedUris.forEach { uriString ->
            try {
                context.contentResolver.releasePersistableUriPermission(
                    Uri.parse(uriString),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Permission was already gone; nothing to release
            }
        }

        // The sound isn't part of the scheduled PendingIntent, so saving is enough
        alarms.forEachIndexed { index, alarm ->
            alarms[index] = alarm.withDefaultSoundIfUsing(removedUris)
        }
        storage.saveAlarms(alarms)

        // The original too, so that this doesn't count as an unsaved edit
        editing = editing?.let {
            it.copy(
                alarm = it.alarm.withDefaultSoundIfUsing(removedUris),
                draft = it.draft.withDefaultSoundIfUsing(removedUris)
            )
        }
    }

    fun removeCustomSound(uriString: String) {
        storage.removeCustomSound(uriString)
        forgetSounds(setOf(uriString))
    }

    fun clearCustomSounds() {
        val removedUris = storage.loadCustomSounds().mapNotNull { it.uriString }.toSet()
        storage.clearCustomSounds()
        forgetSounds(removedUris)
    }

    // ---- Ringing ----

    fun finishRinging(alarm: Alarm) {
        player.stop()
        notificationManager.cancel(alarm.id)
        previewAlarm = null
        onClearExternalRinging()
    }

    fun handleDismiss(alarm: Alarm) {
        if (!isPreview) { // Previewing must never change the real schedule
            if (alarm.activeDays.isEmpty()) {
                persistAndSync(alarm.copy(isEnabled = false))
            } else {
                scheduler.schedule(alarm)
            }
        }
        finishRinging(alarm)
    }

    fun handleSnooze(alarm: Alarm) {
        if (!isPreview) scheduler.scheduleSnooze(alarm)
        finishRinging(alarm)
    }

    // ---- Navigation ----

    val activeEditing = editing
    when {
        ringingAlarm != null -> AlarmRingingFlow(
            alarm = ringingAlarm,
            player = player,
            onDismiss = { handleDismiss(ringingAlarm) },
            onSnooze = { handleSnooze(ringingAlarm) }
        )

        activeEditing != null -> AlarmConfigScreen(
            alarm = activeEditing.alarm,
            draft = activeEditing.draft,
            onDraftChange = { draft -> editing = editing?.copy(draft = draft) },
            isNewAlarm = activeEditing.isNew,
            onUpdateAlarm = { updated ->
                persistAndSync(updated)
                editing = null
            },
            onDeleteAlarm = {
                deleteAlarms(listOf(activeEditing.alarm.id))
                editing = null
            },
            onCreateAlarm = { newAlarm ->
                addAlarm(newAlarm)
                editing = null
            },
            onTestAlarm = { alarmToPreview -> previewAlarm = alarmToPreview },
            onRemoveCustomSound = { uriString -> removeCustomSound(uriString) },
            onBack = { editing = null }
        )

        showSettings -> {
            var customSoundCount by remember { mutableIntStateOf(storage.loadCustomSounds().size) }
            SettingsScreen(
                settings = settings,
                customSoundCount = customSoundCount,
                onSettingsChange = onSettingsChange,
                onClearCustomSounds = {
                    clearCustomSounds()
                    customSoundCount = 0
                },
                onBack = { showSettings = false }
            )
        }

        else -> MainScreen(
            alarms = alarms,
            snoozes = storage.loadSnoozes(),
            onAddAlarm = {
                val nextId = (alarms.maxOfOrNull { it.id } ?: 0) + 1
                editing = EditingAlarm(Alarm(id = nextId, hour = 8, minute = 0), isNew = true)
            },
            onToggleAlarm = { alarm, isChecked -> persistAndSync(alarm.copy(isEnabled = isChecked)) },
            onDeleteAlarms = { ids -> deleteAlarms(ids) },
            onAlarmClick = { alarm -> editing = EditingAlarm(alarm, isNew = false) },
            onSettingsClick = { showSettings = true }
        )
    }
}

/** Asks for the notification permission on Android 13+ if it hasn't been granted yet. */
@Composable
private fun RequestNotificationPermissionEffect() {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
