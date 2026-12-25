package com.example.alarm.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.alarm.model.VibrationMode

class AlarmPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun start(soundUriString: String?, vibrationMode: VibrationMode) {
        stop() // Ensure any previous playback is cleaned up
        startAudio(soundUriString)
        startVibration(vibrationMode)
    }

    private fun startAudio(soundUriString: String?) {
        // Empty string means the user explicitly picked "Silent"
        if (soundUriString == "") return

        val uri: Uri = if (soundUriString != null) {
            Uri.parse(soundUriString)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        } ?: return

        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, uri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startVibration(mode: VibrationMode) {
        if (mode == VibrationMode.OFF || vibrator == null || !vibrator.hasVibrator()) return

        val pattern = when (mode) {
            VibrationMode.OFF -> return
            VibrationMode.STANDARD -> longArrayOf(0, 500, 500)
            VibrationMode.HEARTBEAT -> longArrayOf(0, 150, 150, 150, 650)
            VibrationMode.STRONG -> longArrayOf(0, 1000, 300)
        }

        // Repeat from index 0 indefinitely until stop() is called
        val effect = VibrationEffect.createWaveform(pattern, 0)
        vibrator.vibrate(effect)
    }

    fun stop() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaPlayer = null
        }

        vibrator?.cancel()
    }
}