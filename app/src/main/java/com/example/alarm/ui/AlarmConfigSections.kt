package com.example.alarm.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.model.Alarm
import com.example.alarm.model.MissionDifficulty
import com.example.alarm.model.MissionType
import com.example.alarm.model.VibrationMode
import com.example.alarm.ui.components.formatActiveDays
import com.example.alarm.ui.components.icon

/**
 * Building blocks of [AlarmConfigScreen]. Each section receives plain values and callbacks,
 * so the screen is the only place that knows how edits are applied to the alarm.
 */

private val DAY_LABELS = listOf("S", "M", "T", "W", "T", "F", "S")
private val SNOOZE_OPTIONS = listOf(0, 5, 10, 15, 30)

// ------------------------------------------------------------------ Sections

@Composable
internal fun AlarmNameField(
    label: String,
    onLabelChange: (String) -> Unit
) {
    OutlinedTextField(
        value = label,
        onValueChange = onLabelChange,
        placeholder = { Text("Write the alarm's name") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        trailingIcon = {
            if (label.isNotEmpty()) {
                IconButton(onClick = { onLabelChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear name",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    )
}

@Composable
internal fun TimeCard(
    alarm: Alarm,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = alarm.formattedTime(),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
internal fun RepeatCard(
    activeDays: Set<Int>,
    onActiveDaysChange: (Set<Int>) -> Unit
) {
    val allSelected = activeDays.size == 7

    SettingsCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatActiveDays(activeDays),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedButton(
                    onClick = { onActiveDaysChange(if (allSelected) emptySet() else (0..6).toSet()) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = if (allSelected) "Once" else "Every day",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DAY_LABELS.forEachIndexed { index, label ->
                    val isSelected = index in activeDays
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable {
                                onActiveDaysChange(if (isSelected) activeDays - index else activeDays + index)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MissionCard(
    mission: MissionType,
    difficulty: MissionDifficulty,
    onMissionClick: () -> Unit,
    onDifficultyChange: (MissionDifficulty) -> Unit
) {
    SettingsCard {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            NavigationRow(
                title = "Mission",
                value = mission.displayName,
                valueIcon = mission.icon(),
                onClick = onMissionClick
            )

            // Only missions that support difficulty levels show the selector
            if (mission.hasDifficulty) {
                CardDivider()
                ChipSelector(
                    title = "Difficulty",
                    options = MissionDifficulty.entries,
                    selected = difficulty,
                    label = { it.displayName },
                    onSelect = onDifficultyChange
                )
            }
        }
    }
}

@Composable
internal fun SoundVibrationSnoozeCard(
    soundName: String,
    vibration: VibrationMode,
    snoozeMinutes: Int,
    onSoundClick: () -> Unit,
    onVibrationChange: (VibrationMode) -> Unit,
    onSnoozeChange: (Int) -> Unit
) {
    SettingsCard {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            NavigationRow(title = "Sound", value = soundName, onClick = onSoundClick)
            CardDivider()
            ChipSelector(
                title = "Vibration",
                options = VibrationMode.entries,
                selected = vibration,
                label = { it.displayName },
                onSelect = onVibrationChange,
                labelSize = 11.sp
            )
            CardDivider()
            ChipSelector(
                title = "Snooze Duration",
                options = SNOOZE_OPTIONS,
                selected = snoozeMinutes,
                label = { if (it == 0) "Off" else "${it}m" },
                onSelect = onSnoozeChange,
                labelSize = 12.sp
            )
        }
    }
}

@Composable
internal fun PreviewAlarmCard(onClick: () -> Unit) {
    SettingsCard {
        NavigationRow(
            title = "Preview Alarm",
            leadingIcon = Icons.Default.Notifications,
            onClick = onClick
        )
    }
}