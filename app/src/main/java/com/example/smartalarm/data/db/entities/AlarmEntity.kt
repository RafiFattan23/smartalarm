package com.example.smartalarm.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.smartalarm.data.db.Converters

@Entity(tableName = "alarms")
@TypeConverters(Converters::class)
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatDays: List<Int> = emptyList(), // 0=Sun, 1=Mon, ..., 6=Sat
    val ringtoneUri: String = "",
    val vibrate: Boolean = true,
    val shakeToStop: Boolean = false,
    val shakeIntensity: Int = 3, // 1-5
    val gradualMode: Boolean = false,
    val snoozeEnabled: Boolean = true,
    val snoozeDuration: Int = 5, // minutes
    val createdAt: Long = System.currentTimeMillis()
)