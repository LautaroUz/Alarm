package com.example.alarm.ui.components.missions

import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Turns raw accelerometer readings into discrete "shake" events.
 *
 * A shake is counted when the total acceleration exceeds [thresholdG] (in multiples of gravity;
 * a phone at rest reads ~1g), and at most once per [minIntervalMs] so that a single
 * swing doesn't count several times.
 */
class ShakeDetector(
    private val thresholdG: Float = 2.5f,
    private val minIntervalMs: Long = 250L,
    private val onShake: () -> Unit
) : SensorEventListener {

    private var lastShakeMs = 0L

    override fun onSensorChanged(event: SensorEvent) {
        val gX = event.values[0] / SensorManager.GRAVITY_EARTH
        val gY = event.values[1] / SensorManager.GRAVITY_EARTH
        val gZ = event.values[2] / SensorManager.GRAVITY_EARTH
        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

        if (gForce > thresholdG) {
            val nowMs = event.timestamp / 1_000_000L // nanoseconds -> milliseconds
            if (nowMs - lastShakeMs >= minIntervalMs) {
                lastShakeMs = nowMs
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) = Unit
}
