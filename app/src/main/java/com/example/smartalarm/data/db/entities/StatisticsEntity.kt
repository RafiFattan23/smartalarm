package com.example.smartalarm.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "statistics")
data class StatisticsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val alarmId: Long,
    val triggeredAt: Long,
    val stoppedAt: Long? = null,
    val snoozedCount: Int = 0,
    val stopMethod: String = "unknown" // "button", "shake", "timeout"
)