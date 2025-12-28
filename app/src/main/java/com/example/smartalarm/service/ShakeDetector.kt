// service/ShakeDetector.kt
package com.example.smartalarm.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class ShakeDetector(
    context: Context,
    private val onShakeDetected: (shakeCount: Int, intensity: Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var shakeCount = 0
    private var lastShakeTime = 0L
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var shakeIntensity = 0f

    companion object {
        private const val SHAKE_THRESHOLD = 15f
        private const val SHAKE_TIMEOUT = 500L
        private const val SHAKE_RESET_TIMEOUT = 3000L
    }

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        reset()
    }

    private fun reset() {
        shakeCount = 0
        shakeIntensity = 0f
        lastShakeTime = 0L
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val currentTime = System.currentTimeMillis()

        if (lastShakeTime > 0 && currentTime - lastShakeTime > SHAKE_RESET_TIMEOUT) {
            reset()
        }

        val deltaX = x - lastX
        val deltaY = y - lastY
        val deltaZ = z - lastZ

        val acceleration = sqrt(
            deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ
        )

        if (acceleration > SHAKE_THRESHOLD) {
            if (currentTime - lastShakeTime > SHAKE_TIMEOUT) {
                shakeCount++
                shakeIntensity = maxOf(shakeIntensity, acceleration)
                lastShakeTime = currentTime

                onShakeDetected(shakeCount, shakeIntensity)
            }
        }

        lastX = x
        lastY = y
        lastZ = z
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed
    }
}