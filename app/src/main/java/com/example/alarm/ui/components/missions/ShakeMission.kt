package com.example.alarm.ui.components.missions

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.model.MissionDifficulty
import kotlinx.coroutines.delay

private fun targetShakes(difficulty: MissionDifficulty): Int = when (difficulty) {
    MissionDifficulty.EASY -> 15
    MissionDifficulty.MEDIUM -> 30
    MissionDifficulty.HARD -> 50
}

/**
 * Shake mission: shake the phone [targetShakes] times, detected with the accelerometer.
 *
 * If the device has no accelerometer the mission falls back to tapping a button, so the user
 * can never get stuck unable to dismiss the alarm.
 */
@Composable
fun ShakeMission(
    difficulty: MissionDifficulty,
    onMissionComplete: () -> Unit
) {
    val context = LocalContext.current
    val target = remember(difficulty) { targetShakes(difficulty) }
    var shakeCount by remember(difficulty) { mutableIntStateOf(0) }
    val currentOnComplete by rememberUpdatedState(onMissionComplete)

    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    fun registerShake() {
        shakeCount = minOf(shakeCount + 1, target)
    }

    DisposableEffect(accelerometer) {
        if (accelerometer == null) {
            onDispose { }
        } else {
            val detector = ShakeDetector(onShake = ::registerShake)
            sensorManager.registerListener(detector, accelerometer, SensorManager.SENSOR_DELAY_GAME)
            onDispose { sensorManager.unregisterListener(detector) }
        }
    }

    LaunchedEffect(shakeCount) {
        if (shakeCount >= target) {
            delay(300L) // Let the full progress bar be seen before leaving
            currentOnComplete()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (accelerometer != null) "Shake your phone!" else "No motion sensor found — tap instead",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "$shakeCount",
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "of $target shakes",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            LinearProgressIndicator(
                progress = { shakeCount.toFloat() / target },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )

            if (accelerometer == null) {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = ::registerShake,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Tap", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
