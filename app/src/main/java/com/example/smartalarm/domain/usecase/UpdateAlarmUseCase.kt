package com.example.smartalarm.domain.usecase

import com.example.smartalarm.data.model.Alarm
import com.example.smartalarm.data.repository.AlarmRepository

class UpdateAlarmUseCase(private val repository: AlarmRepository) {
    suspend operator fun invoke(alarm: Alarm) {
        repository.updateAlarm(alarm)
    }
}