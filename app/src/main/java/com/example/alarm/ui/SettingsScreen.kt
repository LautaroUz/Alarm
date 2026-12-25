package com.example.alarm.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alarm.model.AppSettings
import com.example.alarm.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    customSoundCount: Int,
    onSettingsChange: (AppSettings) -> Unit,
    onClearCustomSounds: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        ClearCustomSoundsDialog(
            count = customSoundCount,
            onCancel = { showClearDialog = false },
            onConfirm = {
                onClearCustomSounds()
                showClearDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader("Appearance")
            SettingsCard {
                ChipSelector(
                    title = "Theme",
                    options = ThemeMode.entries,
                    selected = settings.themeMode,
                    label = { it.displayName },
                    onSelect = { onSettingsChange(settings.copy(themeMode = it)) },
                    caption = if (settings.themeMode == ThemeMode.SYSTEM) {
                        "Follows your phone's dark mode setting"
                    } else null
                )
            }

            SectionHeader("Sounds")
            SettingsCard {
                ClearCustomSoundsRow(
                    count = customSoundCount,
                    onClick = { showClearDialog = true }
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
    )
}

@Composable
private fun ClearCustomSoundsRow(
    count: Int,
    onClick: () -> Unit
) {
    val isEnabled = count > 0
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isEnabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "Clear custom ringtones",
            fontWeight = FontWeight.Medium,
            color = if (isEnabled) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (isEnabled) "$count saved" else "No custom ringtones saved",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ClearCustomSoundsDialog(
    count: Int,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Clear custom ringtones?", fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "This removes $count saved ringtone${if (count == 1) "" else "s"} from the app. " +
                        "Alarms using them will switch to the default alarm sound. " +
                        "Your audio files themselves are not deleted."
            )
        },
        dismissButton = {
            OutlinedButton(onClick = onCancel, shape = RoundedCornerShape(12.dp)) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Clear", fontWeight = FontWeight.Bold)
            }
        }
    )
}