// utils/TimeFormatter.kt
package com.example.smartalarm.utils

import java.text.SimpleDateFormat
import java.util.*

object TimeFormatter {

    private val timeFormat24 = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val timeFormat12 = SimpleDateFormat("hh:mm a", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    fun formatTime24(hour: Int, minute: Int): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        return timeFormat24.format(calendar.time)
    }

    fun formatTime12(hour: Int, minute: Int): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        return timeFormat12.format(calendar.time)
    }

    fun formatTimestamp(timestamp: Long, use24Hour: Boolean = true): String {
        val format = if (use24Hour) timeFormat24 else timeFormat12
        return format.format(Date(timestamp))
    }

    fun formatDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        return dateTimeFormat.format(Date(timestamp))
    }

    fun getTimeUntilAlarm(alarmHour: Int, alarmMinute: Int): String {
        val now = Calendar.getInstance()
        val alarm = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarmHour)
            set(Calendar.MINUTE, alarmMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (alarm.before(now)) {
            alarm.add(Calendar.DAY_OF_MONTH, 1)
        }

        val diffMillis = alarm.timeInMillis - now.timeInMillis
        val hours = (diffMillis / (1000 * 60 * 60)).toInt()
        val minutes = ((diffMillis / (1000 * 60)) % 60).toInt()

        return when {
            hours > 0 -> "$hours hr $minutes min"
            else -> "$minutes min"
        }
    }

    fun getDayName(dayIndex: Int): String {
        return when (dayIndex) {
            0 -> "Sunday"
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            6 -> "Saturday"
            else -> ""
        }
    }

    fun getDayShortName(dayIndex: Int): String {
        return when (dayIndex) {
            0 -> "Sun"
            1 -> "Mon"
            2 -> "Tue"
            3 -> "Wed"
            4 -> "Thu"
            5 -> "Fri"
            6 -> "Sat"
            else -> ""
        }
    }
}