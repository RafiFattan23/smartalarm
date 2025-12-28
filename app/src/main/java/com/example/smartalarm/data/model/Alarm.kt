package com.example.smartalarm.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Alarm(
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatDays: List<Int> = emptyList(),
    val ringtoneUri: String = "",
    val vibrate: Boolean = true,
    val shakeToStop: Boolean = false,
    val shakeIntensity: Int = 3,
    val gradualMode: Boolean = false,
    val snoozeEnabled: Boolean = true,
    val snoozeDuration: Int = 5,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {
    fun getTimeString(): String {
        return String.format("%02d:%02d", hour, minute)
    }

    fun getRepeatDaysString(): String {
        if (repeatDays.isEmpty()) return "Once"
        if (repeatDays.size == 7) return "Every day"

        val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        return repeatDays.sorted().joinToString(", ") { days[it] }
    }
}