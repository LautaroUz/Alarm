package com.example.alarm.ui.components

import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.alarm.data.AlarmStorage
import com.example.alarm.model.SoundOption
import com.example.alarm.model.DEFAULT_SOUND_NAME

@Composable
fun SoundPickerDialog(
    currentUriString: String?,
    currentSoundName: String,
    onDismiss: () -> Unit,
    onRemoveCustomSound: (uriString: String) -> Unit,
    onConfirm: (uriString: String?, title: String) -> Unit
) {
    val context = LocalContext.current
    val storage = remember { AlarmStorage(context) }

    val systemSounds = remember { loadSystemAlarmSounds(context) }
    var customSounds by remember { mutableStateOf(storage.loadCustomSounds()) }

    var selectedUri by remember { mutableStateOf(currentUriString) }
    var selectedTitle by remember { mutableStateOf(currentSoundName) }

    // Ensure legacy/unlisted custom URI on current alarm is still visible
    LaunchedEffect(Unit) {
        if (currentUriString != null &&
            systemSounds.none { it.uriString == currentUriString } &&
            customSounds.none { it.uriString == currentUriString }
        ) {
            val legacyOption = SoundOption(title = currentSoundName, uriString = currentUriString)
            storage.addCustomSound(legacyOption)
            customSounds = storage.loadCustomSounds()
        }
    }

    var activeRingtone by remember { mutableStateOf<Ringtone?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            activeRingtone?.stop()
        }
    }

    fun playPreview(uriStr: String?) {
        activeRingtone?.stop()
        val uri = uriStr?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        if (uri != null) {
            val ringtone = RingtoneManager.getRingtone(context, uri)
            activeRingtone = ringtone
            ringtone?.play()
        }
    }

    val customAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            val fileName = resolveDisplayName(context, uri)
            val newOption = SoundOption(title = fileName, uriString = uri.toString())
            storage.addCustomSound(newOption)
            customSounds = storage.loadCustomSounds()

            selectedUri = newOption.uriString
            selectedTitle = newOption.title
            playPreview(selectedUri)
        }
    }

    Dialog(onDismissRequest = {
        activeRingtone?.stop()
        onDismiss()
    }) {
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
                    text = "Alarm Sound",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                ) {
                    // System Alarm Ringtones
                    items(systemSounds) { option ->
                        val isSelected = option.uriString == selectedUri
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedUri = option.uriString
                                    selectedTitle = option.title
                                    playPreview(option.uriString)
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    selectedUri = option.uriString
                                    selectedTitle = option.title
                                    playPreview(option.uriString)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Saved Custom Ringtones Section
                    if (customSounds.isNotEmpty()) {
                        item {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "Custom",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        items(customSounds, key = { it.uriString ?: it.title }) { option ->
                            val isSelected = option.uriString == selectedUri
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedUri = option.uriString
                                        selectedTitle = option.title
                                        playPreview(option.uriString)
                                    }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            selectedUri = option.uriString
                                            selectedTitle = option.title
                                            playPreview(option.uriString)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = option.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val uriToRemove = option.uriString ?: return@IconButton
                                        if (selectedUri == uriToRemove) {
                                            activeRingtone?.stop()
                                            selectedUri = null
                                            selectedTitle = DEFAULT_SOUND_NAME
                                        }
                                        onRemoveCustomSound(uriToRemove)
                                        customSounds = storage.loadCustomSounds()
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove custom ringtone",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Add Custom Ringtone Action
                    item {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeRingtone?.stop()
                                    customAudioLauncher.launch(arrayOf("audio/*"))
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Add custom ringtone",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            activeRingtone?.stop()
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            activeRingtone?.stop()
                            onConfirm(selectedUri, selectedTitle)
                        },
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

private fun loadSystemAlarmSounds(context: Context): List<SoundOption> {
    val list = mutableListOf(
        SoundOption(title = DEFAULT_SOUND_NAME, uriString = null)
    )
    try {
        val manager = RingtoneManager(context).apply {
            setType(RingtoneManager.TYPE_ALARM)
        }
        val cursor = manager.cursor
        while (cursor != null && cursor.moveToNext()) {
            val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX) ?: "Unknown"
            val uri = manager.getRingtoneUri(cursor.position)?.toString()
            if (uri != null) {
                list.add(SoundOption(title = title, uriString = uri))
            }
        }
    } catch (_: Exception) {
    }
    return list
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    var name = "Custom Audio"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex != -1 && cursor.moveToFirst()) {
            name = cursor.getString(nameIndex) ?: name
        }
    }
    return name.substringBeforeLast('.')
}