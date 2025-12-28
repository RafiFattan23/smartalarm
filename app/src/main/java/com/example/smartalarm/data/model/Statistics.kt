package com.example.smartalarm.data.model

data class Statistics(
    val id: Long = 0,
    val alarmId: Long,
    val triggeredAt: Long,
    val stoppedAt: Long? = null,
    val snoozedCount: Int = 0,
    val stopMethod: String = "unknown"
) {
    fun getDurationMinutes(): Int {
        if (stoppedAt == null) return 0
        return ((stoppedAt - triggeredAt) / 60000).toInt()
    }
}