package com.example.smartalarm.domain.mapper

import com.example.smartalarm.data.db.entities.AlarmEntity
import com.example.smartalarm.data.db.entities.StatisticsEntity
import com.example.smartalarm.data.model.Alarm
import com.example.smartalarm.data.model.Statistics

object AlarmMapper {
    fun toEntity(alarm: Alarm): AlarmEntity {
        return AlarmEntity(
            id = alarm.id,
            hour = alarm.hour,
            minute = alarm.minute,
            label = alarm.label,
            isEnabled = alarm.isEnabled,
            repeatDays = alarm.repeatDays,
            ringtoneUri = alarm.ringtoneUri,
            vibrate = alarm.vibrate,
            shakeToStop = alarm.shakeToStop,
            shakeIntensity = alarm.shakeIntensity,
            gradualMode = alarm.gradualMode,
            snoozeEnabled = alarm.snoozeEnabled,
            snoozeDuration = alarm.snoozeDuration,
            createdAt = alarm.createdAt
        )
    }

    fun toDomain(entity: AlarmEntity): Alarm {
        return Alarm(
            id = entity.id,
            hour = entity.hour,
            minute = entity.minute,
            label = entity.label,
            isEnabled = entity.isEnabled,
            repeatDays = entity.repeatDays,
            ringtoneUri = entity.ringtoneUri,
            vibrate = entity.vibrate,
            shakeToStop = entity.shakeToStop,
            shakeIntensity = entity.shakeIntensity,
            gradualMode = entity.gradualMode,
            snoozeEnabled = entity.snoozeEnabled,
            snoozeDuration = entity.snoozeDuration,
            createdAt = entity.createdAt
        )
    }

    fun statisticsToEntity(stats: Statistics): StatisticsEntity {
        return StatisticsEntity(
            id = stats.id,
            alarmId = stats.alarmId,
            triggeredAt = stats.triggeredAt,
            stoppedAt = stats.stoppedAt,
            snoozedCount = stats.snoozedCount,
            stopMethod = stats.stopMethod
        )
    }

    fun statisticsToDomain(entity: StatisticsEntity): Statistics {
        return Statistics(
            id = entity.id,
            alarmId = entity.alarmId,
            triggeredAt = entity.triggeredAt,
            stoppedAt = entity.stoppedAt,
            snoozedCount = entity.snoozedCount,
            stopMethod = entity.stopMethod
        )
    }
}