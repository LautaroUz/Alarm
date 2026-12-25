package com.example.alarm.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.model.Alarm
import com.example.alarm.ui.components.DeleteAlarmsDialog
import com.example.alarm.ui.components.FourDigitTimeWheelDialog
import com.example.alarm.ui.components.MissionPickerDialog
import com.example.alarm.ui.components.SoundPickerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmConfigScreen(
    alarm: Alarm,
    draft: Alarm,
    onDraftChange: (Alarm) -> Unit,
    isNewAlarm: Boolean = false,
    onUpdateAlarm: (Alarm) -> Unit,
    onDeleteAlarm: () -> Unit = {},
    onCreateAlarm: (Alarm) -> Unit = {},
    onTestAlarm: (Alarm) -> Unit = {},
    onRemoveCustomSound: (String) -> Unit,
    onBack: () -> Unit
) {
    val currentAlarm = draft
    // Derived from the data, so undoing an edit by hand also clears the "unsaved" state
    val hasChanges = currentAlarm != alarm

    fun edit(change: Alarm.() -> Alarm) {
        onDraftChange(currentAlarm.change())
    }

    var showTimePicker by remember { mutableStateOf(false) }
    var showSoundPicker by remember { mutableStateOf(false) }
    var showMissionPicker by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val handleBackAttempt = {
        if (hasChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    // Intercepts the hardware back button / gesture while there are unsaved edits
    BackHandler(enabled = hasChanges) { showDiscardDialog = true }

    if (showDiscardDialog) {
        DiscardChangesDialog(
            onCancel = { showDiscardDialog = false },
            onDiscard = {
                showDiscardDialog = false
                onBack()
            }
        )
    }

    if (showDeleteDialog) {
        DeleteAlarmsDialog(
            count = 1,
            onCancel = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                onDeleteAlarm()
            }
        )
    }

    if (showMissionPicker) {
        MissionPickerDialog(
            currentMission = currentAlarm.mission,
            onDismiss = { showMissionPicker = false },
            onConfirm = { chosenMission ->
                edit { copy(mission = chosenMission) }
                showMissionPicker = false
            }
        )
    }

    if (showSoundPicker) {
        SoundPickerDialog(
            currentUriString = currentAlarm.soundUri,
            currentSoundName = currentAlarm.soundName,
            onDismiss = { showSoundPicker = false },
            onRemoveCustomSound = onRemoveCustomSound,
            onConfirm = { newUri, newTitle ->
                edit { copy(soundUri = newUri, soundName = newTitle) }
                showSoundPicker = false
            }
        )
    }

    if (showTimePicker) {
        FourDigitTimeWheelDialog(
            initialHour = currentAlarm.hour,
            initialMinute = currentAlarm.minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { newHour, newMinute ->
                edit { copy(hour = newHour, minute = newMinute) }
                showTimePicker = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNewAlarm) "New Alarm" else "Edit Alarm") },
                navigationIcon = {
                    IconButton(onClick = handleBackAttempt) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (!isNewAlarm) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Alarm")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            // Only shown when there is something to save
            if (hasChanges || isNewAlarm) {
                SaveBar(
                    text = if (isNewAlarm) "Create alarm" else "Save changes",
                    onClick = {
                        if (isNewAlarm) onCreateAlarm(currentAlarm) else onUpdateAlarm(currentAlarm)
                    }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            AlarmNameField(
                label = currentAlarm.label,
                onLabelChange = { edit { copy(label = it) } }
            )

            TimeCard(alarm = currentAlarm, onClick = { showTimePicker = true })

            RepeatCard(
                activeDays = currentAlarm.activeDays,
                onActiveDaysChange = { edit { copy(activeDays = it) } }
            )

            MissionCard(
                mission = currentAlarm.mission,
                difficulty = currentAlarm.missionDifficulty,
                onMissionClick = { showMissionPicker = true },
                onDifficultyChange = { edit { copy(missionDifficulty = it) } }
            )

            SoundVibrationSnoozeCard(
                soundName = currentAlarm.soundName,
                vibration = currentAlarm.vibration,
                snoozeMinutes = currentAlarm.snoozeMinutes,
                onSoundClick = { showSoundPicker = true },
                onVibrationChange = { edit { copy(vibration = it) } },
                onSnoozeChange = { edit { copy(snoozeMinutes = it) } }
            )

            // Previews the alarm as currently edited, even if it hasn't been saved yet
            PreviewAlarmCard(onClick = { onTestAlarm(currentAlarm) })
        }
    }
}

@Composable
private fun SaveBar(text: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun DiscardChangesDialog(
    onCancel: () -> Unit,
    onDiscard: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(text = "Discard changes?", fontWeight = FontWeight.Bold) },
        text = { Text("You have unsaved changes. Are you sure you want to discard them?") },
        dismissButton = {
            OutlinedButton(onClick = onCancel, shape = RoundedCornerShape(12.dp)) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = onDiscard,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Discard", fontWeight = FontWeight.Bold)
            }
        }
    )
}
