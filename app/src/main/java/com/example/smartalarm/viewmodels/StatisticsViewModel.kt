package com.example.smartalarm.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.smartalarm.data.db.AlarmDatabase
import com.example.smartalarm.data.model.Statistics
import com.example.smartalarm.data.repository.StatisticsRepository
import com.example.smartalarm.domain.usecase.SaveStatisticsUseCase
import kotlinx.coroutines.launch

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AlarmDatabase.getDatabase(application)
    private val repository = StatisticsRepository(database.statisticsDao())

    private val saveStatisticsUseCase = SaveStatisticsUseCase(repository)

    val allStatistics: LiveData<List<Statistics>> = repository.allStatistics.asLiveData()

    private val _alarmStatistics = MutableLiveData<List<Statistics>>()
    val alarmStatistics: LiveData<List<Statistics>> = _alarmStatistics

    private val _summaryData = MutableLiveData<StatisticsSummary>()
    val summaryData: LiveData<StatisticsSummary> = _summaryData

    fun saveStatistics(stats: Statistics): Long {
        var id = 0L
        viewModelScope.launch {
            id = saveStatisticsUseCase(stats)
        }
        return id
    }

    fun updateStatistics(stats: Statistics) {
        viewModelScope.launch {
            saveStatisticsUseCase.update(stats)
        }
    }

    fun loadStatisticsForAlarm(alarmId: Long) {
        viewModelScope.launch {
            repository.getStatisticsByAlarmId(alarmId).asLiveData().observeForever {
                _alarmStatistics.value = it
            }
        }
    }

    fun loadStatisticsSince(startTime: Long) {
        viewModelScope.launch {
            repository.getStatisticsSince(startTime).asLiveData().observeForever { stats ->
                calculateSummary(stats)
            }
        }
    }

    private fun calculateSummary(statistics: List<Statistics>) {
        val totalAlarms = statistics.size
        val totalSnoozes = statistics.sumOf { it.snoozedCount }
        val shakeStops = statistics.count { it.stopMethod == "shake" }
        val avgDuration = if (statistics.isNotEmpty()) {
            statistics.mapNotNull { it.stoppedAt?.let { stop -> (stop - it.triggeredAt) / 60000 } }
                .average()
        } else 0.0

        _summaryData.value = StatisticsSummary(
            totalAlarms = totalAlarms,
            totalSnoozes = totalSnoozes,
            shakeStops = shakeStops,
            averageDurationMinutes = avgDuration.toInt()
        )
    }

    fun cleanOldStatistics(daysToKeep: Int = 30) {
        viewModelScope.launch {
            val cutoffTime = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
            repository.deleteOldStatistics(cutoffTime)
        }
    }

    data class StatisticsSummary(
        val totalAlarms: Int,
        val totalSnoozes: Int,
        val shakeStops: Int,
        val averageDurationMinutes: Int
    )
}