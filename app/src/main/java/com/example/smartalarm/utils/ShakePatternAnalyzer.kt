package com.example.smartalarm.utils

import com.example.smartalarm.data.model.ShakePattern

object ShakePatternAnalyzer {

    fun isValidPattern(
        shakeCount: Int,
        intensity: Float,
        requiredIntensity: Int
    ): Boolean {
        val pattern = ShakePattern(
            shakeCount = shakeCount,
            intensity = intensity,
            duration = 0L
        )
        return pattern.isValid(requiredIntensity)
    }

    fun getProgressPercentage(
        currentShakes: Int,
        requiredIntensity: Int
    ): Int {
        return ((currentShakes.toFloat() / requiredIntensity) * 100).toInt()
            .coerceIn(0, 100)
    }

    fun getIntensityDescription(intensity: Int): String {
        return when (intensity) {
            1 -> "Very Light"
            2 -> "Light"
            3 -> "Medium"
            4 -> "Strong"
            5 -> "Very Strong"
            else -> "Unknown"
        }
    }
}