package com.example.smartalarm.domain.usecase

import com.example.smartalarm.data.model.Alarm
import com.example.smartalarm.data.repository.AlarmRepository

class AddAlarmUseCase(private val repository: AlarmRepository) {
    suspend operator fun invoke(alarm: Alarm): Long {
        return repository.insertAlarm(alarm)
    }
}