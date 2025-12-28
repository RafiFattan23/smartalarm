package com.example.smartalarm.data.model

data class ShakePattern(
    val shakeCount: Int = 0,
    val intensity: Float = 0f,
    val duration: Long = 0L
) {
    fun isValid(requiredIntensity: Int): Boolean {
        return shakeCount >= requiredIntensity && intensity >= requiredIntensity * 2f
    }
}