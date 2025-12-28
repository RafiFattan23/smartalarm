package com.example.smartalarm.domain.usecase

import com.example.smartalarm.data.model.Alarm
import com.example.smartalarm.data.repository.AlarmRepository
import kotlinx.coroutines.flow.Flow

class GetAllAlarmsUseCase(private val repository: AlarmRepository) {
    operator fun invoke(): Flow<List<Alarm>> {
        return repository.allAlarms
    }

    fun getEnabled(): Flow<List<Alarm>> {
        return repository.enabledAlarms
    }
}