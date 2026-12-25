package com.example.alarm.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alarm.model.Alarm
import com.example.alarm.ui.components.DeleteAlarmsDialog
import com.example.alarm.ui.components.AlarmCard
import com.example.alarm.ui.components.NextAlarmBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    alarms: List<Alarm>,
    snoozes: Map<Int, Long>,
    onAddAlarm: () -> Unit,
    onToggleAlarm: (Alarm, Boolean) -> Unit,
    onDeleteAlarms: (List<Int>) -> Unit,
    onAlarmClick: (Alarm) -> Unit,
    onSettingsClick: () -> Unit // <-- Added callback for settings
) {
    var selectedIds by remember { mutableStateOf(setOf<Int>()) }
    val isSelectionMode = selectedIds.isNotEmpty()
    var showDeleteDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = isSelectionMode) {
        selectedIds = emptySet()
    }

    if (showDeleteDialog) {
        DeleteAlarmsDialog(
            count = selectedIds.size,
            onCancel = { showDeleteDialog = false }, // The selection is kept
            onConfirm = {
                showDeleteDialog = false
                onDeleteAlarms(selectedIds.toList())
                selectedIds = emptySet()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSelectionMode) {
                        Text("${selectedIds.size} selected")
                    } else {
                        // Cog button + "Alarms" text blended into the top bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onSettingsClick,
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text("Alarms")
                        }
                    }
                },
                navigationIcon = {
                    if (isSelectionMode) {
                        IconButton(onClick = { selectedIds = emptySet() }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear selection")
                        }
                    }
                },
                actions = {
                    if (isSelectionMode) {
                        TextButton(onClick = {
                            selectedIds = if (selectedIds.size == alarms.size) {
                                emptySet()
                            } else {
                                alarms.map { it.id }.toSet()
                            }
                        }) {
                            Text(if (selectedIds.size == alarms.size) "Deselect All" else "Select All")
                        }
                        // Delete selected with red color
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete selected alarms")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (!isSelectionMode) {
                FloatingActionButton(
                    onClick = onAddAlarm,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Alarm")
                }
            }
        },
        content = { paddingValues ->
            if (alarms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No alarms yet. Tap + to add one.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 96.dp

                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "next_alarm_banner") {
                        NextAlarmBanner(alarms = alarms, snoozes = snoozes)
                    }
                    items(alarms, key = { it.id }) { alarm ->
                        val isSelected = selectedIds.contains(alarm.id)
                        AlarmCard(
                            alarm = alarm,
                            isSelected = isSelected,
                            isSelectionMode = isSelectionMode,
                            onToggle = { isChecked ->
                                onToggleAlarm(alarm, isChecked)
                            },
                            onClick = {
                                if (isSelectionMode) {
                                    selectedIds = if (isSelected) {
                                        selectedIds - alarm.id
                                    } else {
                                        selectedIds + alarm.id
                                    }
                                } else {
                                    onAlarmClick(alarm)
                                }
                            },
                            onLongClick = {
                                if (!isSelectionMode) {
                                    selectedIds = setOf(alarm.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    )
}