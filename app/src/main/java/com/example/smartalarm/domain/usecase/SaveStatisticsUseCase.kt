package com.example.smartalarm.domain.usecase

import com.example.smartalarm.data.model.Statistics
import com.example.smartalarm.data.repository.StatisticsRepository

class SaveStatisticsUseCase(private val repository: StatisticsRepository) {
    suspend operator fun invoke(stats: Statistics): Long {
        return repository.insertStatistics(stats)
    }

    suspend fun update(stats: Statistics) {
        repository.updateStatistics(stats)
    }
}