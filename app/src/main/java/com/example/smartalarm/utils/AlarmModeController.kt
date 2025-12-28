// utils/AlarmModeController.kt
package com.example.smartalarm.utils

import com.example.smartalarm.data.model.AlarmMode

object AlarmModeController {

    fun getVolumeForGradualMode(
        elapsedSeconds: Int,
        maxDurationSeconds: Int
    ): Float {
        if (elapsedSeconds >= maxDurationSeconds) return 1.0f

        val progress = elapsedSeconds.toFloat() / maxDurationSeconds
        return 0.1f + (progress * 0.9f)
    }

    fun shouldVibrate(mode: AlarmMode, elapsedSeconds: Int): Boolean {
        return when (mode) {
            AlarmMode.VIBRATE_ONLY -> true
            AlarmMode.SOUND_ONLY -> false
            AlarmMode.VIBRATE_THEN_SOUND -> elapsedSeconds < 30
            AlarmMode.GRADUAL -> true
        }
    }

    fun getModeDescription(mode: AlarmMode): String {
        return when (mode) {
            AlarmMode.VIBRATE_ONLY -> "Vibration only"
            AlarmMode.SOUND_ONLY -> "Sound only"
            AlarmMode.VIBRATE_THEN_SOUND -> "Vibrate first, then sound"
            AlarmMode.GRADUAL -> "Progressive volume increase"
        }
    }
}