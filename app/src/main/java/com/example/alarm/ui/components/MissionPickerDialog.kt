package com.example.alarm.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.alarm.model.MissionType

fun MissionType.icon(): ImageVector = when (this) {
    MissionType.NONE -> Icons.Default.NotificationsOff
    MissionType.MATH_EQUATION -> Icons.Default.Calculate
    MissionType.MEMORY_GRID -> Icons.Default.GridOn
    MissionType.SHAKE -> Icons.Default.Vibration
    MissionType.TYPING -> Icons.Default.Keyboard
}

fun MissionType.subtitle(): String = when (this) {
    MissionType.NONE -> "Dismiss with a single tap"
    MissionType.MATH_EQUATION -> "Solve arithmetic problems"
    MissionType.MEMORY_GRID -> "Memorize and tap lit squares"
    MissionType.SHAKE -> "Shake your phone vigorously"
    MissionType.TYPING -> "Type a wake-up phrase accurately"
}

@Composable
fun MissionPickerDialog(
    currentMission: MissionType,
    onDismiss: () -> Unit,
    onConfirm: (MissionType) -> Unit
) {
    var selectedMission by remember { mutableStateOf(currentMission) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Wake-Up Mission",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                ) {
                    items(MissionType.entries) { mission ->
                        val isSelected = mission == selectedMission
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMission = mission }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedMission = mission }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = mission.icon(),
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mission.displayName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                                Text(
                                    text = mission.subtitle(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = { onConfirm(selectedMission) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("OK", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}