package com.example.smartalarm.data.repository

import com.example.smartalarm.data.db.StatisticsDao
import com.example.smartalarm.data.model.Statistics
import com.example.smartalarm.domain.mapper.AlarmMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StatisticsRepository(private val statisticsDao: StatisticsDao) {

    val allStatistics: Flow<List<Statistics>> = statisticsDao.getAllStatistics()
        .map { entities -> entities.map { AlarmMapper.statisticsToDomain(it) } }

    fun getStatisticsByAlarmId(alarmId: Long): Flow<List<Statistics>> {
        return statisticsDao.getStatisticsByAlarmId(alarmId)
            .map { entities -> entities.map { AlarmMapper.statisticsToDomain(it) } }
    }

    fun getStatisticsSince(startTime: Long): Flow<List<Statistics>> {
        return statisticsDao.getStatisticsSince(startTime)
            .map { entities -> entities.map { AlarmMapper.statisticsToDomain(it) } }
    }

    suspend fun insertStatistics(stats: Statistics): Long {
        return statisticsDao.insertStatistics(AlarmMapper.statisticsToEntity(stats))
    }

    suspend fun updateStatistics(stats: Statistics) {
        statisticsDao.updateStatistics(AlarmMapper.statisticsToEntity(stats))
    }

    suspend fun deleteOldStatistics(beforeTime: Long) {
        statisticsDao.deleteOldStatistics(beforeTime)
    }

    suspend fun getShakeStopCount(alarmId: Long): Int {
        return statisticsDao.getShakeStopCount(alarmId)
    }

    suspend fun getAverageSnoozedCount(alarmId: Long): Float {
        return statisticsDao.getAverageSnoozedCount(alarmId) ?: 0f
    }
}